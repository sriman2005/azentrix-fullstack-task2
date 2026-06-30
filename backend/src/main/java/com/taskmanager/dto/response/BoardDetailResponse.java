package com.taskmanager.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardDetailResponse {

    private Long id;
    private String name;
    private String description;
    private UserResponse createdBy;
    private List<ColumnResponse> columns;
    private List<BoardMemberResponse> members;
    private LocalDateTime createdAt;
}
