package com.mentormind.backend.mappers;

import com.mentormind.backend.dtos.medalDto.UserMedalResponseDTO;
import com.mentormind.backend.entities.enums.MedalCondition;
import com.mentormind.backend.entities.medal.UserMedalEntity;

public final class MedalMapper {

    private MedalMapper() {
    }

    public static UserMedalResponseDTO toResponseDTO(UserMedalEntity userMedal) {
        MedalCondition condition = userMedal.getMedalCondition();

        return new UserMedalResponseDTO(
                condition.name(),
                condition.getName(),
                condition.getDescription(),
                condition.getTier(),
                userMedal.getAwardedAt()
        );
    }

    public static UserMedalResponseDTO toResponseDTOFromCondition(MedalCondition condition) {
        return new UserMedalResponseDTO(
                condition.name(),
                condition.getName(),
                condition.getDescription(),
                condition.getTier(),
                null
        );
    }
}