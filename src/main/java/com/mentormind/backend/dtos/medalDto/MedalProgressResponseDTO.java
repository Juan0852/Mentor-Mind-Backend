package com.mentormind.backend.dtos.medalDto;

import java.util.List;

public class MedalProgressResponseDTO {

    private final List<UserMedalResponseDTO> earnedMedals;
    private final List<MedalPendingDTO> pendingMedals;

    public MedalProgressResponseDTO(List<UserMedalResponseDTO> earnedMedals,
                                     List<MedalPendingDTO> pendingMedals) {
        this.earnedMedals = earnedMedals;
        this.pendingMedals = pendingMedals;
    }

    public List<UserMedalResponseDTO> getEarnedMedals() { return earnedMedals; }
    public List<MedalPendingDTO> getPendingMedals() { return pendingMedals; }
}