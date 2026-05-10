package com.mentormind.backend.dtos.courseDto;

import com.mentormind.backend.dtos.userDto.UserSummaryResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CourseSummaryResponseDTO {

    private final Long id;
    private final String title;
    private final String imageUrl;
    private final BigDecimal price;
    private final LocalDateTime nextClassStart;
    private final String nextClassTitle;
    private final UserSummaryResponseDTO teacher;
    private final Long enrollmentCount;

    public CourseSummaryResponseDTO(Long id,
                                      String title,
                                      String imageUrl,
                                      BigDecimal price,
                                      LocalDateTime nextClassStart,
                                      String nextClassTitle,
                                      UserSummaryResponseDTO teacher,
                                      Long enrollmentCount) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.price = price;
        this.nextClassStart = nextClassStart;
        this.nextClassTitle = nextClassTitle;
        this.teacher = teacher;
        this.enrollmentCount = enrollmentCount;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getPrice() { return price; }
    public LocalDateTime getNextClassStart() { return nextClassStart; }
    public String getNextClassTitle() { return nextClassTitle; }
    public UserSummaryResponseDTO getTeacher() { return teacher; }
    public Long getEnrollmentCount() { return enrollmentCount; }
}