package com.taskmanager.service;

import com.taskmanager.dto.request.ColumnReorderRequest;
import com.taskmanager.dto.request.ColumnRequest;
import com.taskmanager.dto.response.ColumnResponse;
import com.taskmanager.entity.User;
import java.util.List;

public interface ColumnService {
    ColumnResponse createColumn(Long boardId, User user, ColumnRequest req);
    ColumnResponse updateColumn(Long columnId, User user, ColumnRequest req);
    void deleteColumn(Long columnId, User user);
    List<ColumnResponse> getColumns(Long boardId, User user);
    void reorderColumns(Long boardId, User user, ColumnReorderRequest req);
}
