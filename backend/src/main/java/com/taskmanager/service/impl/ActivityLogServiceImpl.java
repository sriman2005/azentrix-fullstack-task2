package com.taskmanager.service.impl;

import com.taskmanager.dto.response.ActivityLogResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.ActivityLog;
import com.taskmanager.entity.Board;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ActivityLogRepository;
import com.taskmanager.repository.BoardRepository;
import com.taskmanager.service.ActivityLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityLogServiceImpl implements ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private BoardRepository boardRepository;

    @Override
    public void logActivity(User user, Board board, String action, String entityType, Long entityId, String details) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setBoard(board);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details);
        activityLogRepository.save(log);
    }

    @Override
    public List<ActivityLogResponse> getBoardActivities(Long boardId, User user) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", "id", boardId));
        return activityLogRepository.findByBoardOrderByTimestampDesc(board).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ActivityLogResponse> getRecentBoardActivities(Long boardId, User user) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", "id", boardId));
        return activityLogRepository.findTop20ByBoardOrderByTimestampDesc(board).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ActivityLogResponse mapToResponse(ActivityLog log) {
        return ActivityLogResponse.builder()
                .id(log.getId())
                .action(log.getAction())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .user(log.getUser() != null ? mapUserToResponse(log.getUser()) : null)
                .details(log.getDetails())
                .timestamp(log.getTimestamp())
                .build();
    }

    private UserResponse mapUserToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
