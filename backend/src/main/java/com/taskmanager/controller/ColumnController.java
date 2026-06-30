package com.taskmanager.controller;

import com.taskmanager.dto.request.ColumnReorderRequest;
import com.taskmanager.dto.request.ColumnRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.ColumnResponse;
import com.taskmanager.entity.User;
import com.taskmanager.service.ColumnService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ColumnController {

    @Autowired
    private ColumnService columnService;

    @GetMapping("/boards/{boardId}/columns")
    public ResponseEntity<ApiResponse<List<ColumnResponse>>> getColumns(@PathVariable Long boardId, @AuthenticationPrincipal User user) {
        List<ColumnResponse> columns = columnService.getColumns(boardId, user);
        return ResponseEntity.ok(ApiResponse.success(columns, "Columns fetched"));
    }

    @PostMapping("/boards/{boardId}/columns")
    public ResponseEntity<ApiResponse<ColumnResponse>> createColumn(@PathVariable Long boardId, @AuthenticationPrincipal User user, @Valid @RequestBody ColumnRequest req) {
        ColumnResponse column = columnService.createColumn(boardId, user, req);
        return ResponseEntity.ok(ApiResponse.success(column, "Column created"));
    }

    @PutMapping("/columns/{id}")
    public ResponseEntity<ApiResponse<ColumnResponse>> updateColumn(@PathVariable Long id, @AuthenticationPrincipal User user, @Valid @RequestBody ColumnRequest req) {
        ColumnResponse column = columnService.updateColumn(id, user, req);
        return ResponseEntity.ok(ApiResponse.success(column, "Column updated"));
    }

    @DeleteMapping("/columns/{id}")
    public ResponseEntity<ApiResponse<String>> deleteColumn(@PathVariable Long id, @AuthenticationPrincipal User user) {
        columnService.deleteColumn(id, user);
        return ResponseEntity.ok(ApiResponse.success("Deleted", "Column deleted successfully"));
    }

    @PutMapping("/boards/{boardId}/columns/reorder")
    public ResponseEntity<ApiResponse<String>> reorderColumns(@PathVariable Long boardId, @AuthenticationPrincipal User user, @Valid @RequestBody ColumnReorderRequest req) {
        columnService.reorderColumns(boardId, user, req);
        return ResponseEntity.ok(ApiResponse.success("Reordered", "Columns reordered successfully"));
    }
}
