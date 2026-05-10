package com.mentormind.backend.services;

import com.mentormind.backend.dtos.friendshipDto.FriendListResponseDTO;
import com.mentormind.backend.dtos.friendshipDto.FriendshipResponseDTO;
import com.mentormind.backend.entities.enums.FriendshipStatus;
import com.mentormind.backend.entities.enums.NotificationType;
import com.mentormind.backend.entities.enums.State;
import com.mentormind.backend.entities.user.FriendshipEntity;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.exceptions.BadRequestException;
import com.mentormind.backend.exceptions.ForbiddenActionException;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.mappers.FriendshipMapper;
import com.mentormind.backend.repositories.FriendshipRepository;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final UserProgressService userProgressService;
    private final NotificationService notificationService;
    private final MedalService medalService;

    public FriendshipService(FriendshipRepository friendshipRepository,
                             UserRepository userRepository,
                             UserProgressService userProgressService,
                             NotificationService notificationService,
                             MedalService medalService) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
        this.userProgressService = userProgressService;
        this.notificationService = notificationService;
        this.medalService = medalService;
    }

    @Transactional
    public FriendshipResponseDTO sendFriendRequest(Long requesterId, Long addresseeId) {
        if (requesterId.equals(addresseeId)) {
            throw new BadRequestException("No puedes enviarte una solicitud a ti mismo");
        }

        UserEntity requester = findActiveUser(requesterId);
        UserEntity addressee = findActiveUser(addresseeId);

        friendshipRepository.findBetweenUsers(requesterId, addresseeId)
                .ifPresent(friendship -> {
                    throw new BadRequestException("Ya existe una solicitud o amistad entre estos usuarios");
                });

        FriendshipEntity friendship = new FriendshipEntity();
        friendship.setRequester(requester);
        friendship.setAddressee(addressee);
        friendship.setStatus(FriendshipStatus.PENDING);

        FriendshipResponseDTO response = FriendshipMapper.toFriendshipResponseDTO(friendshipRepository.save(friendship));

        notificationService.createNotification(
                addresseeId,
                NotificationType.FRIEND_REQUEST,
                "Nueva solicitud de amistad",
                requester.getUsername() + " te ha enviado una solicitud de amistad",
                friendship.getId()
        );

        return response;
    }

    @Transactional
    public FriendshipResponseDTO acceptFriendRequest(Long friendshipId, Long authenticatedUserId) {
        FriendshipEntity friendship = findFriendship(friendshipId);

        if (!friendship.getAddressee().getId().equals(authenticatedUserId)) {
            throw new ForbiddenActionException("Solo el destinatario puede aceptar la solicitud");
        }

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new BadRequestException("Solo se pueden aceptar solicitudes pendientes");
        }

        validateFriendshipUsersAreActive(friendship);

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        userProgressService.rewardAcceptedFriendship(
                friendship.getRequester().getId(),
                friendship.getAddressee().getId()
        );

        notificationService.createNotification(
                friendship.getRequester().getId(),
                NotificationType.FRIEND_ACCEPTED,
                "Solicitud de amistad aceptada",
                friendship.getAddressee().getUsername() + " ha aceptado tu solicitud de amistad",
                friendship.getId()
        );

        medalService.checkAndAwardMedals(friendship.getRequester().getId());
        medalService.checkAndAwardMedals(friendship.getAddressee().getId());

        return FriendshipMapper.toFriendshipResponseDTO(friendship);
    }

    @Transactional
    public FriendshipResponseDTO rejectFriendRequest(Long friendshipId, Long authenticatedUserId) {
        FriendshipEntity friendship = findFriendship(friendshipId);

        if (!friendship.getAddressee().getId().equals(authenticatedUserId)) {
            throw new ForbiddenActionException("Solo el destinatario puede rechazar la solicitud");
        }

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new BadRequestException("Solo se pueden rechazar solicitudes pendientes");
        }

        friendship.setStatus(FriendshipStatus.REJECTED);

        return FriendshipMapper.toFriendshipResponseDTO(friendship);
    }

    @Transactional
    public void deleteFriendship(Long friendshipId, Long authenticatedUserId) {
        FriendshipEntity friendship = findFriendship(friendshipId);

        if (!isFriendshipParticipant(friendship, authenticatedUserId)) {
            throw new ForbiddenActionException("Solo los participantes pueden eliminar esta amistad");
        }

        friendshipRepository.delete(friendship);
    }

    public List<FriendshipResponseDTO> findMyFriends(Long authenticatedUserId) {
        return friendshipRepository
                .findByUserIdAndStatus(authenticatedUserId, FriendshipStatus.ACCEPTED)
                .stream()
                .map(FriendshipMapper::toFriendshipResponseDTO)
                .toList();
    }

    public List<FriendshipResponseDTO> findMyPendingRequests(Long authenticatedUserId) {
        return friendshipRepository
                .findByAddresseeIdAndStatus(authenticatedUserId, FriendshipStatus.PENDING)
                .stream()
                .map(FriendshipMapper::toFriendshipResponseDTO)
                .toList();
    }

    public List<FriendListResponseDTO> getMyFriends(Long authenticatedUserId) {
        return getFriendsOfUser(authenticatedUserId);
    }

    public List<FriendListResponseDTO> getFriendsOfUser(Long userId) {
        findActiveUser(userId);
        return friendshipRepository
                .findByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED)
                .stream()
                .map(f -> extractFriend(f, userId))
                .map(FriendshipMapper::toFriendListResponseDTO)
                .toList();
    }

    public List<FriendListResponseDTO> getMutualFriends(Long authenticatedUserId, Long otherUserId) {
        findActiveUser(otherUserId);

        if (authenticatedUserId.equals(otherUserId)) {
            return getMyFriends(authenticatedUserId);
        }

        List<FriendshipEntity> myFriendships = friendshipRepository
                .findByUserIdAndStatus(authenticatedUserId, FriendshipStatus.ACCEPTED);
        List<FriendshipEntity> otherFriendships = friendshipRepository
                .findByUserIdAndStatus(otherUserId, FriendshipStatus.ACCEPTED);

        Set<Long> otherFriendIds = otherFriendships.stream()
                .map(f -> extractFriendId(f, otherUserId))
                .collect(Collectors.toSet());

        return myFriendships.stream()
                .map(f -> extractFriend(f, authenticatedUserId))
                .filter(f -> otherFriendIds.contains(f.getId()))
                .map(FriendshipMapper::toFriendListResponseDTO)
                .toList();
    }

    private FriendshipEntity findFriendship(Long friendshipId) {
        if (friendshipId == null) {
            throw new BadRequestException("El id de la amistad no puede ser nulo");
        }

        return friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new NotFoundException("Solicitud o amistad no encontrada"));
    }

    private UserEntity findActiveUser(Long userId) {
        if (userId == null) {
            throw new BadRequestException("El id del usuario no puede ser nulo");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        if (user.getState() != State.ACTIVATED) {
            throw new BadRequestException("El usuario no esta activo");
        }

        return user;
    }

    private void validateFriendshipUsersAreActive(FriendshipEntity friendship) {
        if (friendship.getRequester().getState() != State.ACTIVATED
                || friendship.getAddressee().getState() != State.ACTIVATED) {
            throw new BadRequestException("Ambos usuarios deben estar activos para aceptar una amistad");
        }
    }

    private boolean isFriendshipParticipant(FriendshipEntity friendship, Long userId) {
        return friendship.getRequester().getId().equals(userId)
                || friendship.getAddressee().getId().equals(userId);
    }

    private UserEntity extractFriend(FriendshipEntity friendship, Long currentUserId) {
        if (friendship.getRequester().getId().equals(currentUserId)) {
            return friendship.getAddressee();
        }
        return friendship.getRequester();
    }

    private Long extractFriendId(FriendshipEntity friendship, Long currentUserId) {
        if (friendship.getRequester().getId().equals(currentUserId)) {
            return friendship.getAddressee().getId();
        }
        return friendship.getRequester().getId();
    }
}
