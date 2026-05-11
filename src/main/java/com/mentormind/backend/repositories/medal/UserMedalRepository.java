package com.mentormind.backend.repositories.medal;

import com.mentormind.backend.entities.enums.MedalCondition;
import com.mentormind.backend.entities.medal.UserMedalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserMedalRepository extends JpaRepository<UserMedalEntity, Long> {

    List<UserMedalEntity> findByUserId(Long userId);

    boolean existsByUserIdAndMedalCondition(Long userId, MedalCondition medalCondition);
}