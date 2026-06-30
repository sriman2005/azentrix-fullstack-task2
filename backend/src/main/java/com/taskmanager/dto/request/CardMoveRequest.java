package com.taskmanager.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardMoveRequest {

    @NotNull
    private Long targetColumnId;

    @NotNull
    private Integer newPosition;
}
