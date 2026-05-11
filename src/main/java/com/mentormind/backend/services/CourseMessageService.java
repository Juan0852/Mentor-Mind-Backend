package com.mentormind.backend.services;

import com.mentormind.backend.dtos.courseDto.CourseMessageResponseDTO;
import com.mentormind.backend.dtos.courseDto.CreateCourseMessageRequestDTO;
import com.mentormind.backend.entities.course.CourseEntity;
import com.mentormind.backend.entities.course.CourseMessageEntity;
import com.mentormind.backend.entities.enums.CourseMessageState;
import com.mentormind.backend.entities.enums.NotificationType;
import com.mentormind.backend.entities.enums.Rol;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.exceptions.BadRequestException;
import com.mentormind.backend.exceptions.ForbiddenActionException;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.CourseMessageMapper;
import com.mentormind.backend.repositories.UserRepository;
import com.mentormind.backend.repositories.course.CourseEnrollmentRepository;
import com.mentormind.backend.repositories.course.CourseMessageRepository;
import com.mentormind.backend.repositories.course.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseMessageService {

    private final CourseMessageRepository courseMessageRepository;
    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public CourseMessageService(CourseMessageRepository courseMessageRepository,
                                 CourseRepository courseRepository,
                                 CourseEnrollmentRepository courseEnrollmentRepository,
                                 UserRepository userRepository,
                                 NotificationService notificationService) {
        this.courseMessageRepository = courseMessageRepository;
        this.courseRepository = courseRepository;
        this.courseEnrollmentRepository = courseEnrollmentRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public Page<CourseMessageResponseDTO> getMessagesByCourse(Long courseId, Long userId, Pageable pageable) {
        CourseEntity course = findActiveCourse(courseId);
        validateCanAccessCourse(course, userId);

        return courseMessageRepository.findByCourseIdAndStateOrderByCreatedAtAsc(courseId, CourseMessageState.ACTIVE, pageable)
                .map(CourseMessageMapper::toResponseDTO);
    }

    @Transactional
    public CourseMessageResponseDTO sendMessage(Long courseId, Long authorId, CreateCourseMessageRequestDTO dto) {
        if (dto == null) {
            throw new BadRequestException("El DTO no puede ser nulo");
        }

        CourseEntity course = findActiveCourse(courseId);
        UserEntity author = findActiveUser(authorId);
        validateCanAccessCourse(course, authorId);

        CourseMessageEntity message = new CourseMessageEntity();
        message.setCourse(course);
        message.setAuthor(author);
        message.setContent(dto.getContent());
        message.setIsPinned(false);
        message.setState(CourseMessageState.ACTIVE);

        CourseMessageEntity saved = courseMessageRepository.save(message);

        if (!course.getTeacher().getId().equals(authorId)) {
            notificationService.createNotification(
                    course.getTeacher().getId(),
                    NotificationType.NEW_COURSE_MESSAGE,
                    "Nuevo mensaje en tu curso",
                    author.getUsername() + " ha enviado un mensaje en tu curso \"" + course.getTitle() + "\"",
                    course.getId()
            );
        }

        return CourseMessageMapper.toResponseDTO(saved);
    }

    @Transactional
    public void deleteMessage(Long courseId, Long messageId, Long userId) {
        CourseEntity course = findActiveCourse(courseId);
        CourseMessageEntity message = courseMessageRepository.findByIdAndState(messageId, CourseMessageState.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Mensaje no encontrado con ID: " + messageId));

        if (!message.getCourse().getId().equals(courseId)) {
            throw new BadRequestException("El mensaje no pertenece a este curso");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        boolean isAuthor = message.getAuthor().getId().equals(userId);
        boolean isTeacher = course.getTeacher().getId().equals(userId);
        boolean isAdmin = user.getRol() == Rol.ADMIN;

        if (!isAuthor && !isTeacher && !isAdmin) {
            throw new ForbiddenActionException("No tienes permiso para eliminar este mensaje");
        }

        message.setState(CourseMessageState.DELETED);
        message.setDeletedAt(java.time.LocalDateTime.now());
        courseMessageRepository.save(message);
    }

    @Transactional
    public CourseMessageResponseDTO togglePinMessage(Long courseId, Long messageId, Long userId) {
        CourseEntity course = findActiveCourse(courseId);
        CourseMessageEntity message = courseMessageRepository.findByIdAndState(messageId, CourseMessageState.ACTIVE)
                .orElseThrow(() -> new NotFoundException("Mensaje no encontrado con ID: " + messageId));

        if (!message.getCourse().getId().equals(courseId)) {
            throw new BadRequestException("El mensaje no pertenece a este curso");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        boolean isTeacher = course.getTeacher().getId().equals(userId);
        boolean isAdmin = user.getRol() == Rol.ADMIN;

        if (!isTeacher && !isAdmin) {
            throw new ForbiddenActionException("Solo el profesor del curso puede fijar mensajes");
        }

        message.setIsPinned(!message.getIsPinned());
        CourseMessageEntity saved = courseMessageRepository.save(message);
        return CourseMessageMapper.toResponseDTO(saved);
    }

    public List<CourseMessageResponseDTO> getPinnedMessages(Long courseId, Long userId) {
        CourseEntity course = findActiveCourse(courseId);
        validateCanAccessCourse(course, userId);

        return courseMessageRepository.findByCourseIdAndIsPinnedTrueAndStateOrderByCreatedAtAsc(courseId, CourseMessageState.ACTIVE)
                .stream()
                .map(CourseMessageMapper::toResponseDTO)
                .toList();
    }

    private void validateCanAccessCourse(CourseEntity course, Long userId) {
        boolean isTeacher = course.getTeacher().getId().equals(userId);
        boolean isEnrolled = courseEnrollmentRepository.existsByCourseIdAndStudentId(course.getId(), userId);

        if (!isTeacher && !isEnrolled) {
            throw new ForbiddenActionException("Solo los inscritos o el profesor pueden acceder a los mensajes del curso");
        }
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