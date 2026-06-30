package com.taskmanager.service;

import com.taskmanager.dto.response.ActivityLogResponse;
import com.taskmanager.entity.Board;
import com.taskmanager.entity.User;
import java.util.List;

public interface ActivityLogService {
    void logActivity(User user, Board board, String action, String entityType, Long entityId, String details);
    List<ActivityLogResponse> getBoardActivities(Long boardId, User user);
    List<ActivityLogResponse> getRecentBoardActivities(Long boardId, User user);
}
