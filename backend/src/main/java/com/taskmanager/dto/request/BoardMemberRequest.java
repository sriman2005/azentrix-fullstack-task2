package com.taskmanager.dto.request;

import com.taskmanager.enums.BoardRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoardMemberRequest {

    @NotNull
    private Long userId;

    @NotNull
    private BoardRole role;
}
