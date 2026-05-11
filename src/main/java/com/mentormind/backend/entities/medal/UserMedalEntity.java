package com.mentormind.backend.entities.medal;

import com.mentormind.backend.entities.BaseEntity;
import com.mentormind.backend.entities.enums.MedalCondition;
import com.mentormind.backend.entities.user.UserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_medals", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "medal_condition"})
})
public class UserMedalEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "medal_condition", nullable = false, length = 50)
    private MedalCondition medalCondition;

    @Column(name = "awarded_at", nullable = false)
    private LocalDateTime awardedAt;

    public UserMedalEntity() {
    }

    public Long getId() { return id; }

    public UserEntity getUser() { return user; }
    public void setUser(UserEntity user) { this.user = user; }

    public MedalCondition getMedalCondition() { return medalCondition; }
    public void setMedalCondition(MedalCondition medalCondition) { this.medalCondition = medalCondition; }

    public LocalDateTime getAwardedAt() { return awardedAt; }
    public void setAwardedAt(LocalDateTime awardedAt) { this.awardedAt = awardedAt; }
}