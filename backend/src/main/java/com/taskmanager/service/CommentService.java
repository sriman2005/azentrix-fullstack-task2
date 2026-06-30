package com.taskmanager.service;

import com.taskmanager.dto.request.CommentRequest;
import com.taskmanager.dto.response.CommentResponse;
import com.taskmanager.entity.User;
import java.util.List;

public interface CommentService {
    CommentResponse addComment(Long cardId, User user, CommentRequest req);
    CommentResponse updateComment(Long commentId, User user, CommentRequest req);
    void deleteComment(Long commentId, User user);
    List<CommentResponse> getComments(Long cardId);
}
