package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.friendshipDto.FriendListResponseDTO;
import com.mentormind.backend.dtos.friendshipDto.FriendshipResponseDTO;
import com.mentormind.backend.entities.user.FriendshipEntity;
import com.mentormind.backend.entities.user.UserEntity;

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

    public static FriendListResponseDTO toFriendListResponseDTO(UserEntity friend) {
        if (friend == null) {
            return null;
        }

        return new FriendListResponseDTO(
                friend.getId(),
                friend.getUsername(),
                friend.getProfileImageUrl(),
                friend.getMedal(),
                friend.getRol()
        );
    }
}
