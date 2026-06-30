package com.taskmanager.dto.response;

import com.taskmanager.enums.BoardRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardMemberResponse {

    private Long id;
    private UserResponse user;
    private BoardRole role;
    private LocalDateTime joinedAt;
}
