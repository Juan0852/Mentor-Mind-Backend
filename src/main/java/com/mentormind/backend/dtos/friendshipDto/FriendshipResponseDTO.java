package com.mentormind.backend.dtos.friendshipDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;
import com.mentormind.backend.entities.enums.FriendshipStatus;

import java.time.LocalDateTime;

/**
 * FRIENDSHIP RESPONSE DTO
 * -----------------------------------------------------------------------------
 * Representa una solicitud o relacion de amistad entre dos usuarios.
 *
 * Lineamiento:
 * - Es un ResponseDTO, por lo tanto es inmutable.
 * - Se construye con constructor completo.
 * - Expone solo getters.
 * - No tiene constructor vacio ni setters.
 */
public class FriendshipResponseDTO {

    private final Long id;
    private final FriendshipStatus status;
    private final UserSummaryResponseDTO requester;
    private final UserSummaryResponseDTO addressee;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public FriendshipResponseDTO(Long id,
                                 FriendshipStatus status,
                                 UserSummaryResponseDTO requester,
                                 UserSummaryResponseDTO addressee,
                                 LocalDateTime createdAt,
                                 LocalDateTime updatedAt) {
        this.id = id;
        this.status = status;
        this.requester = requester;
        this.addressee = addressee;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public FriendshipStatus getStatus() {
        return status;
    }

    public UserSummaryResponseDTO getRequester() {
        return requester;
    }

    public UserSummaryResponseDTO getAddressee() {
        return addressee;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
