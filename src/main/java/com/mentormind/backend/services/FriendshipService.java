package com.mentormind.backend.services;

import com.mentormind.backend.dtos.friendshipDto.FriendshipResponseDTO;
import com.mentormind.backend.entities.enums.FriendshipStatus;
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

@Service
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final UserProgressService userProgressService;

    public FriendshipService(FriendshipRepository friendshipRepository,
                             UserRepository userRepository,
                             UserProgressService userProgressService) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
        this.userProgressService = userProgressService;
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

        return FriendshipMapper.toFriendshipResponseDTO(friendshipRepository.save(friendship));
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
}
