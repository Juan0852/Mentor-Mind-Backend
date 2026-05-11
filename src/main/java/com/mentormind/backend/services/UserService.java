package com.mentormind.backend.services;

import com.mentormind.backend.dtos.userDto.UpdateUserRequestDTO;
import com.mentormind.backend.dtos.userDto.UserMeResponseDTO;
import com.mentormind.backend.dtos.userDto.UserProfileResponseDTO;
import com.mentormind.backend.entities.enums.FriendshipStatus;
import com.mentormind.backend.entities.enums.PostCategory;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.user.FriendshipEntity;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.exceptions.BadRequestException;
import com.mentormind.backend.exceptions.DuplicateResourceException;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.UserMapper;
import com.mentormind.backend.repositories.FriendshipRepository;
import com.mentormind.backend.repositories.UserRepository;
import com.mentormind.backend.repositories.course.CourseRepository;
import com.mentormind.backend.repositories.post.PostRepository;
import com.mentormind.backend.repositories.post.PostStarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PostService postService;
    private final UserProgressService userProgressService;
    private final PostRepository postRepository;
    private final PostStarRepository postStarRepository;
    private final CourseRepository courseRepository;
    private final FriendshipRepository friendshipRepository;

    public UserService(UserRepository userRepository,
                       PostService postService,
                       UserProgressService userProgressService,
                       PostRepository postRepository,
                       PostStarRepository postStarRepository,
                       CourseRepository courseRepository,
                       FriendshipRepository friendshipRepository) {
        this.userRepository = userRepository;
        this.postService = postService;
        this.userProgressService = userProgressService;
        this.postRepository = postRepository;
        this.postStarRepository = postStarRepository;
        this.courseRepository = courseRepository;
        this.friendshipRepository = friendshipRepository;
    }

    @Transactional
    public void softDeleteUser(Long userId) {
        UserEntity user = userRepository
                .findByIdAndState(userId, State.ACTIVATED)
                .orElseThrow(() ->
                        new NotFoundException("Usuario no encontrado o ya desactivado"));

        user.setState(State.DESACTIVATED);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);

        postService.desactivarPostsDeUsuario(userId);
    }

    public UserMeResponseDTO getMe(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario", "id", id));

        if (user.getState() != State.ACTIVATED) {
            throw new BadRequestException("Usuario no activo");
        }

        Integer nextRankPoints = userProgressService.getNextRankThreshold(user.getMedal());
        Double progressToNextRank = userProgressService.getProgressToNextRank(user.getPuntuation(), user.getMedal());

        return UserMapper.toUserMeResponseDto(user, nextRankPoints, progressToNextRank);
    }

    public UserProfileResponseDTO getUserProfile(Long userId, Long authenticatedUserId) {
        UserEntity user = userRepository.findByIdAndState(userId, State.ACTIVATED)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con ID: " + userId));

        Integer nextRankPoints = userProgressService.getNextRankThreshold(user.getMedal());
        Double progressToNextRank = userProgressService.getProgressToNextRank(user.getPuntuation(), user.getMedal());

        Long postsCount = postRepository.countByAuthorIdAndState(userId, State.ACTIVATED);
        Long starsReceived = postStarRepository.countByPostAuthorId(userId);
        Long coursesPublished = courseRepository.countByTeacherIdAndState(userId, State.ACTIVATED);
        Long questionsCount = postRepository.countByAuthorIdAndCategoryAndState(userId, PostCategory.QUESTION, State.ACTIVATED);
        Long projectsCount = postRepository.countByAuthorIdAndCategoryAndState(userId, PostCategory.PROJECT, State.ACTIVATED);
        Long friendsCount = friendshipRepository.countByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED);

        Long mutualFriendsCount = 0L;
        if (authenticatedUserId != null && !authenticatedUserId.equals(userId)) {
            Set<Long> myFriendIds = friendshipRepository.findByUserIdAndStatus(authenticatedUserId, FriendshipStatus.ACCEPTED)
                    .stream()
                    .map(f -> extractFriendId(f, authenticatedUserId))
                    .collect(Collectors.toSet());
            Set<Long> theirFriendIds = friendshipRepository.findByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED)
                    .stream()
                    .map(f -> extractFriendId(f, userId))
                    .collect(Collectors.toSet());
            mutualFriendsCount = (long) myFriendIds.stream().filter(theirFriendIds::contains).count();
        }

        return UserMapper.toUserProfileResponseDto(
                user, nextRankPoints, progressToNextRank,
                postsCount, starsReceived, coursesPublished,
                questionsCount, projectsCount, friendsCount, mutualFriendsCount
        );
    }

    public UserMeResponseDTO updateUser(Long id, UpdateUserRequestDTO request) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario", "id", id));

        if (user.getState() != State.ACTIVATED) {
            throw new BadRequestException("Usuario no activo");
        }

        String requestedUsername = request.getUsername();
        String requestedProfileImageUrl = request.getProfileImageUrl();

        if (requestedUsername != null && requestedUsername.isBlank()) {
            throw new BadRequestException("El username no puede estar vacio");
        }

        if (requestedUsername != null && !requestedUsername.equals(user.getUsername())) {
            boolean usernameExists =
                    userRepository.existsByUsernameAndIdNot(requestedUsername, id);

            if (usernameExists) {
                throw new DuplicateResourceException("Ese username ya está en uso");
            }

            user.setUsername(requestedUsername);
        }

        if (requestedProfileImageUrl != null) {
            user.setProfileImageUrl(requestedProfileImageUrl);
        }

        if (request.getDescription() != null) {
            user.setDescription(request.getDescription());
        }

        UserEntity savedUser = userRepository.save(user);

        Integer nextRankPoints = userProgressService.getNextRankThreshold(savedUser.getMedal());
        Double progressToNextRank = userProgressService.getProgressToNextRank(savedUser.getPuntuation(), savedUser.getMedal());

        return UserMapper.toUserMeResponseDto(savedUser, nextRankPoints, progressToNextRank);
    }

    private Long extractFriendId(FriendshipEntity friendship, Long currentUserId) {
        if (friendship.getRequester().getId().equals(currentUserId)) {
            return friendship.getAddressee().getId();
        }
        return friendship.getRequester().getId();
    }
}