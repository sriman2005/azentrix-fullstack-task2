package com.taskmanager.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColumnReorderRequest {

    private List<ColumnPositionDto> columns;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ColumnPositionDto {

        private Long id;

        private Integer position;
    }
}
