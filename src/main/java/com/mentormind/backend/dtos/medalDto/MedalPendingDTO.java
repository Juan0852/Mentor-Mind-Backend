package com.mentormind.backend.dtos.medalDto;

import com.mentormind.backend.entities.enums.Medal;

public class MedalPendingDTO {

    private final String condition;
    private final String name;
    private final String description;
    private final Medal tier;
    private final Double progress;

    public MedalPendingDTO(String condition, String name, String description, Medal tier, Double progress) {
        this.condition = condition;
        this.name = name;
        this.description = description;
        this.tier = tier;
        this.progress = progress;
    }

    public String getCondition() { return condition; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Medal getTier() { return tier; }
    public Double getProgress() { return progress; }
}