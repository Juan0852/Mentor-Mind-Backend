package com.mentormind.backend.controllers;

import com.mentormind.backend.config.CustomUserDetails;
import com.mentormind.backend.dtos.friendshipDto.FriendListResponseDTO;
import com.mentormind.backend.dtos.friendshipDto.FriendshipResponseDTO;
import com.mentormind.backend.dtos.messageResponseDTO.ApiMessageResponseDTO;
import com.mentormind.backend.services.FriendshipService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/friendships")
public class FriendshipController {

    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @PostMapping("/{userId}")
    public ResponseEntity<FriendshipResponseDTO> sendFriendRequest(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        FriendshipResponseDTO response = friendshipService.sendFriendRequest(
                userDetails.getId(),
                userId
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<FriendshipResponseDTO> acceptFriendRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                friendshipService.acceptFriendRequest(id, userDetails.getId())
        );
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<FriendshipResponseDTO> rejectFriendRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                friendshipService.rejectFriendRequest(id, userDetails.getId())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiMessageResponseDTO> deleteFriendship(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        friendshipService.deleteFriendship(id, userDetails.getId());

        return ResponseEntity.ok(
                new ApiMessageResponseDTO("Amistad o solicitud eliminada correctamente")
        );
    }

    @GetMapping("/me")
    public ResponseEntity<List<FriendshipResponseDTO>> findMyFriends(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                friendshipService.findMyFriends(userDetails.getId())
        );
    }

    @GetMapping("/me/friends")
    public ResponseEntity<List<FriendListResponseDTO>> getMyFriends(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                friendshipService.getMyFriends(userDetails.getId())
        );
    }

    @GetMapping("/users/{id}/friends")
    public ResponseEntity<List<FriendListResponseDTO>> getFriendsOfUser(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                friendshipService.getFriendsOfUser(id)
        );
    }

    @GetMapping("/mutual/{id}")
    public ResponseEntity<List<FriendListResponseDTO>> getMutualFriends(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                friendshipService.getMutualFriends(userDetails.getId(), id)
        );
    }

    @GetMapping("/requests")
    public ResponseEntity<List<FriendshipResponseDTO>> findMyPendingRequests(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(
                friendshipService.findMyPendingRequests(userDetails.getId())
        );
    }
}
