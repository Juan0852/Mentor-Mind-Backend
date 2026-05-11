package com.mentormind.backend.services;

import com.mentormind.backend.dtos.courseDto.CourseEnrollmentResponseDTO;
import com.mentormind.backend.dtos.courseDto.CourseResponseDTO;
import com.mentormind.backend.dtos.courseDto.CourseSummaryResponseDTO;
import com.mentormind.backend.dtos.courseDto.CreateCourseRequestDTO;
import com.mentormind.backend.dtos.courseDto.CreateCourseRequestDTO.CourseClassRequestDTO;
import com.mentormind.backend.dtos.courseDto.UpdateCourseRequestDTO;
import com.mentormind.backend.entities.course.CourseClassEntity;
import com.mentormind.backend.entities.course.CourseEnrollmentEntity;
import com.mentormind.backend.entities.course.CourseEntity;
import com.mentormind.backend.entities.enums.CourseClassType;
import com.mentormind.backend.entities.enums.CourseEnrollmentStatus;
import com.mentormind.backend.entities.enums.NotificationType;
import com.mentormind.backend.entities.enums.PostType;
import com.mentormind.backend.entities.enums.Rol;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.post.PostEntity;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.exceptions.BadRequestException;
import com.mentormind.backend.exceptions.ForbiddenActionException;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.CourseClassMapper;
import com.mentormind.backend.mappers.CourseEnrollmentMapper;
import com.mentormind.backend.mappers.CourseMapper;
import com.mentormind.backend.repositories.UserRepository;
import com.mentormind.backend.repositories.course.CourseClassRepository;
import com.mentormind.backend.repositories.course.CourseEnrollmentRepository;
import com.mentormind.backend.repositories.course.CourseRepository;
import com.mentormind.backend.repositories.post.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseClassRepository courseClassRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final NotificationService notificationService;
    private final MedalService medalService;

    public CourseService(CourseRepository courseRepository,
                         CourseClassRepository courseClassRepository,
                         CourseEnrollmentRepository courseEnrollmentRepository,
                         UserRepository userRepository,
                         PostRepository postRepository,
                         NotificationService notificationService,
                         MedalService medalService) {
        this.courseRepository = courseRepository;
        this.courseClassRepository = courseClassRepository;
        this.courseEnrollmentRepository = courseEnrollmentRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.notificationService = notificationService;
        this.medalService = medalService;
    }

    public Page<CourseSummaryResponseDTO> getCourseCatalog(Pageable pageable) {
        return courseRepository.findByState(State.ACTIVATED, pageable)
                .map(course -> {
                    Long enrollmentCount = courseEnrollmentRepository.countByCourseId(course.getId());
                    LocalDateTime nextStart = calculateNextClassStart(course);
                    String nextTitle = getNextClassTitle(course);
                    return CourseMapper.toSummaryResponseDTO(course, enrollmentCount, nextStart, nextTitle);
                });
    }

    public CourseResponseDTO getCourseById(Long courseId) {
        CourseEntity course = findActiveCourse(courseId);
        Long enrollmentCount = courseEnrollmentRepository.countByCourseId(courseId);
        LocalDateTime nextStart = calculateNextClassStart(course);
        String nextTitle = getNextClassTitle(course);
        return CourseMapper.toResponseDTO(course, enrollmentCount, nextStart, nextTitle);
    }

    @Transactional
    public CourseResponseDTO createCourse(CreateCourseRequestDTO dto, Long teacherId) {
        UserEntity teacher = findActiveUser(teacherId);

        if (teacher.getRol() != Rol.TEACHER) {
            throw new ForbiddenActionException("Solo los profesores pueden crear cursos");
        }

        if (dto.getPrice() == null) {
            throw new BadRequestException("El precio es obligatorio para un curso");
        }

        if (dto.getMaxParticipants() != null && dto.getMaxParticipants() > 10) {
            throw new BadRequestException("El maximo de participantes no puede superar 10");
        }

        CourseEntity course = CourseMapper.toEntity(dto);
        course.setTeacher(teacher);

        CourseEntity savedCourse = courseRepository.save(course);

        if (dto.getClasses() != null) {
            for (CourseClassRequestDTO classDto : dto.getClasses()) {
                CourseClassEntity classEntity = CourseClassMapper.toEntity(classDto, savedCourse);
                courseClassRepository.save(classEntity);
            }
        }

        savedCourse = courseRepository.findById(savedCourse.getId())
                .orElseThrow(() -> new NotFoundException("Curso no encontrado despues de crear"));

        PostEntity post = new PostEntity();
        post.setPostType(PostType.COURSE_ANNOUNCEMENT);
        post.setTitle(savedCourse.getTitle());
        post.setDescription(savedCourse.getDescription());
        post.setImageUrl(savedCourse.getImageUrl());
        post.setPrice(savedCourse.getPrice());
        post.setAuthor(teacher);
        post.setCourse(savedCourse);
        post.setState(State.ACTIVATED);
        postRepository.save(post);

        medalService.checkAndAwardMedals(teacherId);

        Long enrollmentCount = courseEnrollmentRepository.countByCourseId(savedCourse.getId());
        LocalDateTime nextStart = calculateNextClassStart(savedCourse);
        String nextTitle = getNextClassTitle(savedCourse);

        return CourseMapper.toResponseDTO(savedCourse, enrollmentCount, nextStart, nextTitle);
    }

    @Transactional
    public CourseResponseDTO updateCourse(UpdateCourseRequestDTO dto, Long courseId, Long teacherId) {
        CourseEntity course = findActiveCourse(courseId);

        if (!course.getTeacher().getId().equals(teacherId)) {
            throw new ForbiddenActionException("Solo el profesor duenio puede editar el curso");
        }

        if (dto.getTitle() != null) {
            course.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            course.setDescription(dto.getDescription());
        }
        if (dto.getImageUrl() != null) {
            course.setImageUrl(dto.getImageUrl());
        }
        if (dto.getPrice() != null) {
            course.setPrice(dto.getPrice());
        }
        if (dto.getMaxParticipants() != null) {
            if (dto.getMaxParticipants() > 10) {
                throw new BadRequestException("El maximo de participantes no puede superar 10");
            }
            course.setMaxParticipants(dto.getMaxParticipants());
        }

        if (dto.getClasses() != null) {
            course.getClasses().clear();
            courseRepository.save(course);

            for (CourseClassRequestDTO classDto : dto.getClasses()) {
                CourseClassEntity classEntity = CourseClassMapper.toEntity(classDto, course);
                courseClassRepository.save(classEntity);
            }
        }

        CourseEntity updatedCourse = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Curso no encontrado despues de actualizar"));
        Long enrollmentCount = courseEnrollmentRepository.countByCourseId(updatedCourse.getId());
        LocalDateTime nextStart = calculateNextClassStart(updatedCourse);
        String nextTitle = getNextClassTitle(updatedCourse);

        return CourseMapper.toResponseDTO(updatedCourse, enrollmentCount, nextStart, nextTitle);
    }

    @Transactional
    public void softDeleteCourse(Long courseId, Long teacherId) {
        CourseEntity course = findActiveCourse(courseId);

        if (!course.getTeacher().getId().equals(teacherId)) {
            throw new ForbiddenActionException("Solo el profesor duenio puede eliminar el curso");
        }

        course.setState(State.DESACTIVATED);
        courseRepository.save(course);
    }

    @Transactional
    public CourseEnrollmentResponseDTO enrollInCourse(Long courseId, Long studentId) {
        CourseEntity course = findActiveCourse(courseId);
        UserEntity student = findActiveUser(studentId);

        if (student.getRol() != Rol.STUDENT) {
            throw new BadRequestException("Solo los estudiantes pueden inscribirse en cursos");
        }

        if (course.getTeacher().getId().equals(studentId)) {
            throw new BadRequestException("No puedes inscribirte en tu propio curso");
        }

        if (courseEnrollmentRepository.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw new BadRequestException("Ya estas inscrito en este curso");
        }

        if (course.getMaxParticipants() != null) {
            Long currentCount = courseEnrollmentRepository.countByCourseId(courseId);
            if (currentCount >= course.getMaxParticipants()) {
                throw new BadRequestException("El curso ya no tiene cupos disponibles");
            }
        }

        CourseEnrollmentEntity enrollment = new CourseEnrollmentEntity();
        enrollment.setCourse(course);
        enrollment.setStudent(student);
        enrollment.setStatus(CourseEnrollmentStatus.ACTIVE);

        CourseEnrollmentEntity saved = courseEnrollmentRepository.save(enrollment);

        notificationService.createNotification(
                course.getTeacher().getId(),
                NotificationType.COURSE_ENROLLMENT,
                "Nuevo estudiante inscrito",
                student.getUsername() + " se ha inscrito en tu curso \"" + course.getTitle() + "\"",
                course.getId()
        );

        medalService.checkAndAwardMedals(studentId);

        CourseSummaryResponseDTO courseSummary = CourseMapper.toSummaryResponseDTO(
                course,
                courseEnrollmentRepository.countByCourseId(courseId),
                calculateNextClassStart(course),
                getNextClassTitle(course)
        );

        return CourseEnrollmentMapper.toResponseDTO(saved, courseSummary);
    }

    @Transactional
    public void cancelEnrollment(Long courseId, Long studentId) {
        CourseEnrollmentEntity enrollment = courseEnrollmentRepository
                .findByCourseIdAndStatus(courseId, CourseEnrollmentStatus.ACTIVE)
                .stream()
                .filter(e -> e.getStudent().getId().equals(studentId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Inscripcion no encontrada"));

        enrollment.setStatus(CourseEnrollmentStatus.CANCELLED);
        courseEnrollmentRepository.save(enrollment);
    }

    public List<CourseSummaryResponseDTO> getCoursesByTeacher(Long teacherId) {
        findActiveUser(teacherId);
        return courseRepository.findByTeacherIdAndState(teacherId, State.ACTIVATED, Pageable.unpaged())
                .stream()
                .map(course -> {
                    Long count = courseEnrollmentRepository.countByCourseId(course.getId());
                    return CourseMapper.toSummaryResponseDTO(course, count, calculateNextClassStart(course), getNextClassTitle(course));
                })
                .toList();
    }

    public List<CourseEnrollmentResponseDTO> getMyEnrollments(Long studentId) {
        return courseEnrollmentRepository.findByStudentIdAndStatus(studentId, CourseEnrollmentStatus.ACTIVE)
                .stream()
                .map(enrollment -> {
                    CourseSummaryResponseDTO courseSummary = CourseMapper.toSummaryResponseDTO(
                            enrollment.getCourse(),
                            courseEnrollmentRepository.countByCourseId(enrollment.getCourse().getId()),
                            calculateNextClassStart(enrollment.getCourse()),
                            getNextClassTitle(enrollment.getCourse())
                    );
                    return CourseEnrollmentMapper.toResponseDTO(enrollment, courseSummary);
                })
                .toList();
    }

    public boolean isUserEnrolled(Long courseId, Long userId) {
        return courseEnrollmentRepository.existsByCourseIdAndStudentId(courseId, userId);
    }

    LocalDateTime calculateNextClassStart(CourseEntity course) {
        if (course.getClasses() == null || course.getClasses().isEmpty()) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextClass = null;

        for (CourseClassEntity classEntity : course.getClasses()) {
            LocalDateTime candidate = nextOccurrence(classEntity.getRunDay(), classEntity.getStartTime());
            if (nextClass == null || candidate.isBefore(nextClass)) {
                nextClass = candidate;
            }
        }

        return nextClass;
    }

    String getNextClassTitle(CourseEntity course) {
        if (course.getClasses() == null || course.getClasses().isEmpty()) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextTime = null;
        String nextTitle = null;

        for (CourseClassEntity classEntity : course.getClasses()) {
            LocalDateTime candidate = nextOccurrence(classEntity.getRunDay(), classEntity.getStartTime());
            if (nextTime == null || candidate.isBefore(nextTime)) {
                nextTime = candidate;
                nextTitle = classEntity.getTitle();
            }
        }

        return nextTitle;
    }

    private LocalDateTime nextOccurrence(DayOfWeek dayOfWeek, LocalTime startTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sameDayThisWeek = now.with(dayOfWeek).with(startTime);

        if (sameDayThisWeek.isAfter(now)) {
            return sameDayThisWeek;
        }
        return sameDayThisWeek.plusWeeks(1);
    }

    private CourseEntity findActiveCourse(Long courseId) {
        if (courseId == null) {
            throw new BadRequestException("El id del curso no puede ser nulo");
        }
        return courseRepository.findByIdAndState(courseId, State.ACTIVATED)
                .orElseThrow(() -> new NotFoundException("Curso no encontrado con ID: " + courseId));
    }

    private UserEntity findActiveUser(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));
        if (user.getState() != State.ACTIVATED) {
            throw new BadRequestException("El usuario no esta activo");
        }
        return user;
    }
}