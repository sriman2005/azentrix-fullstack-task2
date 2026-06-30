package com.taskmanager.dto.response;

import com.taskmanager.enums.Priority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CardSummaryResponse {

    private Long id;
    private String title;
    private String description;
    private Integer position;
    private Priority priority;
    private LocalDate dueDate;
    private String labels;
    private UserResponse assignee;
    private int commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
