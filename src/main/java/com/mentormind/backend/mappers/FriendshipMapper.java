package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.friendshipDto.FriendshipResponseDTO;
import com.mentormind.backend.entities.user.FriendshipEntity;

public final class FriendshipMapper {

    private FriendshipMapper() {
    }

    public static FriendshipResponseDTO toFriendshipResponseDTO(FriendshipEntity friendship) {
        return new FriendshipResponseDTO(
                friendship.getId(),
                friendship.getStatus(),
                UserMapper.toUserSummaryResponseDto(friendship.getRequester()),
                UserMapper.toUserSummaryResponseDto(friendship.getAddressee()),
                friendship.getCreatedAt(),
                friendship.getUpdatedAt()
        );
    }
}
