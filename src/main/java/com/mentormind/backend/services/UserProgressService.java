package com.mentormind.backend.services;

import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.exceptions.BadRequestException;
import com.mentormind.backend.exceptions.NotFoundException;
import com.mentormind.backend.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class UserProgressService {

    private static final int INITIAL_PUNTUATION = 0;
    private static final int CREATE_POST_REWARD = 10;
    private static final int ACCEPTED_FRIENDSHIP_REWARD = 15;
    private static final int COURSE_PURCHASE_STUDENT_REWARD = 20;
    private static final int COURSE_PURCHASE_TEACHER_REWARD = 50;

    private final UserRepository userRepository;
    private final Map<Integer, MedalLevel> medalLevels = createMedalLevels();

    public UserProgressService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void initializeProgress(UserEntity user) {
        user.setPuntuation(INITIAL_PUNTUATION);
        user.setMedal(resolveMedal(INITIAL_PUNTUATION));
    }

    @Transactional
    public void rewardPostCreation(Long userId) {
        addPuntuation(userId, CREATE_POST_REWARD);
    }

    @Transactional
    public void rewardAcceptedFriendship(Long requesterId, Long addresseeId) {
        addPuntuation(requesterId, ACCEPTED_FRIENDSHIP_REWARD);
        addPuntuation(addresseeId, ACCEPTED_FRIENDSHIP_REWARD);
    }

    @Transactional
    public void rewardCoursePurchase(Long studentId, Long teacherId) {
        addPuntuation(studentId, COURSE_PURCHASE_STUDENT_REWARD);
        addPuntuation(teacherId, COURSE_PURCHASE_TEACHER_REWARD);
    }

    @Transactional
    public void updatePuntuation(Long userId, Integer puntuation) {
        if (puntuation == null || puntuation < 0) {
            throw new BadRequestException("La puntuacion no puede ser nula o negativa");
        }

        UserEntity user = findUserById(userId);
        user.setPuntuation(puntuation);
        user.setMedal(resolveMedal(puntuation));
    }

    public Medal resolveMedal(Integer puntuation) {
        int safePuntuation = puntuation == null ? INITIAL_PUNTUATION : Math.max(puntuation, INITIAL_PUNTUATION);
        Medal resolvedMedal = Medal.BRONCE;

        for (MedalLevel level : medalLevels.values()) {
            if (safePuntuation >= level.requiredPuntuation()) {
                resolvedMedal = level.medal();
            }
        }

        return resolvedMedal;
    }

    public Integer getNextRankThreshold(Medal currentMedal) {
        Medal[] order = {Medal.BRONCE, Medal.PLATA, Medal.ORO, Medal.PLATINO, Medal.ESMERALDA, Medal.RUBI, Medal.DIAMANTE};
        for (int i = 0; i < order.length - 1; i++) {
            if (order[i] == currentMedal) {
                return medalLevels.get(i + 2).requiredPuntuation();
            }
        }
        return null;
    }

    public Double getProgressToNextRank(Integer puntuation, Medal currentMedal) {
        Integer nextThreshold = getNextRankThreshold(currentMedal);
        if (nextThreshold == null) {
            return 100.0;
        }

        int currentThreshold = getCurrentThreshold(currentMedal);
        int safePuntuation = puntuation == null ? INITIAL_PUNTUATION : Math.max(puntuation, INITIAL_PUNTUATION);
        double progress = ((double) (safePuntuation - currentThreshold) / (nextThreshold - currentThreshold)) * 100.0;
        return Math.min(Math.max(progress, 0.0), 100.0);
    }

    private int getCurrentThreshold(Medal medal) {
        for (MedalLevel level : medalLevels.values()) {
            if (level.medal() == medal) {
                return level.requiredPuntuation();
            }
        }
        return 0;
    }

    private void addPuntuation(Long userId, int reward) {
        UserEntity user = findUserById(userId);
        int currentPuntuation = user.getPuntuation() == null ? INITIAL_PUNTUATION : user.getPuntuation();
        int updatedPuntuation = currentPuntuation + reward;

        user.setPuntuation(updatedPuntuation);
        user.setMedal(resolveMedal(updatedPuntuation));
    }

    private UserEntity findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
    }

    private Map<Integer, MedalLevel> createMedalLevels() {
        Map<Integer, MedalLevel> levels = new LinkedHashMap<>();
        levels.put(1, new MedalLevel(Medal.BRONCE, 0));
        levels.put(2, new MedalLevel(Medal.PLATA, 50));
        levels.put(3, new MedalLevel(Medal.ORO, 150));
        levels.put(4, new MedalLevel(Medal.PLATINO, 300));
        levels.put(5, new MedalLevel(Medal.ESMERALDA, 600));
        levels.put(6, new MedalLevel(Medal.RUBI, 1000));
        levels.put(7, new MedalLevel(Medal.DIAMANTE, 1500));
        return levels;
    }

    private record MedalLevel(Medal medal, int requiredPuntuation) {
    }
}
