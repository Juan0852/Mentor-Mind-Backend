package com.mentormind.backend.dtos.userDto;

import com.mentormind.backend.entities.enums.Medal;
import com.mentormind.backend.entities.enums.ProgrammingLanguage;
import com.mentormind.backend.entities.enums.Rol;

import java.util.List;

public class UserProfileResponseDTO {

    private final Long id;
    private final String username;
    private final String profileImageUrl;
    private final String description;
    private final Integer puntuation;
    private final Rol rol;
    private final Medal medal;
    private final Integer nextRankPoints;
    private final Double progressToNextRank;
    private final List<ProgrammingLanguage> programmingLanguages;
    private final Long postsCount;
    private final Long starsReceived;
    private final Long coursesPublished;
    private final Long questionsCount;
    private final Long projectsCount;
    private final Long friendsCount;
    private final Long mutualFriendsCount;

    public UserProfileResponseDTO(Long id,
                                   String username,
                                   String profileImageUrl,
                                   String description,
                                   Integer puntuation,
                                   Rol rol,
                                   Medal medal,
                                   Integer nextRankPoints,
                                   Double progressToNextRank,
                                   List<ProgrammingLanguage> programmingLanguages,
                                   Long postsCount,
                                   Long starsReceived,
                                   Long coursesPublished,
                                   Long questionsCount,
                                   Long projectsCount,
                                   Long friendsCount,
                                   Long mutualFriendsCount) {
        this.id = id;
        this.username = username;
        this.profileImageUrl = profileImageUrl;
        this.description = description;
        this.puntuation = puntuation;
        this.rol = rol;
        this.medal = medal;
        this.nextRankPoints = nextRankPoints;
        this.progressToNextRank = progressToNextRank;
        this.programmingLanguages = programmingLanguages == null
                ? List.of()
                : List.copyOf(programmingLanguages);
        this.postsCount = postsCount;
        this.starsReceived = starsReceived;
        this.coursesPublished = coursesPublished;
        this.questionsCount = questionsCount;
        this.projectsCount = projectsCount;
        this.friendsCount = friendsCount;
        this.mutualFriendsCount = mutualFriendsCount;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public String getDescription() { return description; }
    public Integer getPuntuation() { return puntuation; }
    public Rol getRol() { return rol; }
    public Medal getMedal() { return medal; }
    public Integer getNextRankPoints() { return nextRankPoints; }
    public Double getProgressToNextRank() { return progressToNextRank; }
    public List<ProgrammingLanguage> getProgrammingLanguages() { return programmingLanguages; }
    public Long getPostsCount() { return postsCount; }
    public Long getStarsReceived() { return starsReceived; }
    public Long getCoursesPublished() { return coursesPublished; }
    public Long getQuestionsCount() { return questionsCount; }
    public Long getProjectsCount() { return projectsCount; }
    public Long getFriendsCount() { return friendsCount; }
    public Long getMutualFriendsCount() { return mutualFriendsCount; }
}