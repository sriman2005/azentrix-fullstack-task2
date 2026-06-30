package com.taskmanager.dto.request;

import com.taskmanager.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardRequest {

    @NotBlank
    private String title;

    private String description;

    private Priority priority;

    private LocalDate dueDate;

    private String labels;

    private Long assigneeId;
}
