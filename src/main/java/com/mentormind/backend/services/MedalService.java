package com.mentormind.backend.services;

import com.mentormind.backend.dtos.medalDto.MedalPendingDTO;
import com.mentormind.backend.dtos.medalDto.MedalProgressResponseDTO;
import com.mentormind.backend.dtos.medalDto.UserMedalResponseDTO;
import com.mentormind.backend.entities.enums.MedalCondition;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.medal.UserMedalEntity;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.MedalMapper;
import com.mentormind.backend.repositories.FriendshipRepository;
import com.mentormind.backend.repositories.UserRepository;
import com.mentormind.backend.repositories.course.CourseEnrollmentRepository;
import com.mentormind.backend.repositories.course.CourseRepository;
import com.mentormind.backend.repositories.medal.UserMedalRepository;
import com.mentormind.backend.repositories.post.PostRepository;
import com.mentormind.backend.repositories.post.PostStarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MedalService {

    private final UserMedalRepository userMedalRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostStarRepository postStarRepository;
    private final FriendshipRepository friendshipRepository;
    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;

    public MedalService(UserMedalRepository userMedalRepository,
                        UserRepository userRepository,
                        PostRepository postRepository,
                        PostStarRepository postStarRepository,
                        FriendshipRepository friendshipRepository,
                        CourseRepository courseRepository,
                        CourseEnrollmentRepository courseEnrollmentRepository) {
        this.userMedalRepository = userMedalRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.postStarRepository = postStarRepository;
        this.friendshipRepository = friendshipRepository;
        this.courseRepository = courseRepository;
        this.courseEnrollmentRepository = courseEnrollmentRepository;
    }

    @Transactional
    public void checkAndAwardMedals(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        for (MedalCondition condition : MedalCondition.values()) {
            if (!userMedalRepository.existsByUserIdAndMedalCondition(userId, condition)) {
                if (evaluateCondition(userId, condition)) {
                    awardMedal(user, condition);
                }
            }
        }
    }

    public List<UserMedalResponseDTO> getMyMedals(Long userId) {
        return userMedalRepository.findByUserId(userId).stream()
                .map(MedalMapper::toResponseDTO)
                .toList();
    }

    public MedalProgressResponseDTO getMedalProgress(Long userId) {
        List<UserMedalEntity> earnedEntities = userMedalRepository.findByUserId(userId);
        List<UserMedalResponseDTO> earnedMedals = earnedEntities.stream()
                .map(MedalMapper::toResponseDTO)
                .toList();

        List<MedalPendingDTO> pendingMedals = new ArrayList<>();
        for (MedalCondition condition : MedalCondition.values()) {
            boolean alreadyEarned = earnedEntities.stream()
                    .anyMatch(m -> m.getMedalCondition() == condition);
            if (!alreadyEarned) {
                double progress = calculateProgress(userId, condition);
                pendingMedals.add(new MedalPendingDTO(
                        condition.name(),
                        condition.getName(),
                        condition.getDescription(),
                        condition.getTier(),
                        progress
                ));
            }
        }

        return new MedalProgressResponseDTO(earnedMedals, pendingMedals);
    }

    private boolean evaluateCondition(Long userId, MedalCondition condition) {
        return switch (condition) {
            case FIRST_POST -> postRepository.countByAuthorIdAndState(userId, State.ACTIVATED) > 0;
            case FIVE_POSTS -> postRepository.countByAuthorIdAndState(userId, State.ACTIVATED) >= 5;
            case FIRST_FRIEND -> hasAcceptedFriendship(userId);
            case TEN_FRIENDS -> countAcceptedFriendships(userId) >= 10;
            case FIRST_COURSE_PUBLISHED -> courseRepository.existsByTeacherIdAndState(userId, State.ACTIVATED);
            case FIRST_COURSE_ENROLLED -> courseEnrollmentRepository.existsByStudentIdAndStatus(userId, com.mentormind.backend.entities.enums.CourseEnrollmentStatus.ACTIVE);
            case FIFTY_STARS -> postStarRepository.countByPostAuthorId(userId) >= 50;
        };
    }

    private double calculateProgress(Long userId, MedalCondition condition) {
        return switch (condition) {
            case FIRST_POST -> Math.min(postRepository.countByAuthorIdAndState(userId, State.ACTIVATED), 1) * 100.0;
            case FIVE_POSTS -> Math.min((double) postRepository.countByAuthorIdAndState(userId, State.ACTIVATED) / 5 * 100, 100.0);
            case FIRST_FRIEND -> hasAcceptedFriendship(userId) ? 100.0 : 0.0;
            case TEN_FRIENDS -> Math.min((double) countAcceptedFriendships(userId) / 10 * 100, 100.0);
            case FIRST_COURSE_PUBLISHED -> courseRepository.existsByTeacherIdAndState(userId, State.ACTIVATED) ? 100.0 : 0.0;
            case FIRST_COURSE_ENROLLED -> courseEnrollmentRepository.existsByStudentIdAndStatus(userId, com.mentormind.backend.entities.enums.CourseEnrollmentStatus.ACTIVE) ? 100.0 : 0.0;
            case FIFTY_STARS -> Math.min((double) postStarRepository.countByPostAuthorId(userId) / 50 * 100, 100.0);
        };
    }

    private void awardMedal(UserEntity user, MedalCondition condition) {
        UserMedalEntity medal = new UserMedalEntity();
        medal.setUser(user);
        medal.setMedalCondition(condition);
        medal.setAwardedAt(LocalDateTime.now());
        userMedalRepository.save(medal);
    }

    private boolean hasAcceptedFriendship(Long userId) {
        return !friendshipRepository.findByUserIdAndStatus(userId, com.mentormind.backend.entities.enums.FriendshipStatus.ACCEPTED).isEmpty();
    }

    private long countAcceptedFriendships(Long userId) {
        return friendshipRepository.findByUserIdAndStatus(userId, com.mentormind.backend.entities.enums.FriendshipStatus.ACCEPTED).size();
    }
}