package com.mentormind.backend.dtos.medalDto;

import com.mentormind.backend.entities.enums.Medal;

import java.time.LocalDateTime;

public class UserMedalResponseDTO {

    private final String condition;
    private final String name;
    private final String description;
    private final Medal tier;
    private final LocalDateTime awardedAt;

    public UserMedalResponseDTO(String condition,
                                 String name,
                                 String description,
                                 Medal tier,
                                 LocalDateTime awardedAt) {
        this.condition = condition;
        this.name = name;
        this.description = description;
        this.tier = tier;
        this.awardedAt = awardedAt;
    }

    public String getCondition() { return condition; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Medal getTier() { return tier; }
    public LocalDateTime getAwardedAt() { return awardedAt; }
}