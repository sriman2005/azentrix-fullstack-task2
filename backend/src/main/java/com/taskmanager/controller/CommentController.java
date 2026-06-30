package com.taskmanager.controller;

import com.taskmanager.dto.request.CommentRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.CommentResponse;
import com.taskmanager.entity.User;
import com.taskmanager.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping("/cards/{cardId}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getComments(@PathVariable Long cardId) {
        List<CommentResponse> comments = commentService.getComments(cardId);
        return ResponseEntity.ok(ApiResponse.success(comments, "Comments fetched"));
    }

    @PostMapping("/cards/{cardId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(@PathVariable Long cardId, @AuthenticationPrincipal User user, @Valid @RequestBody CommentRequest req) {
        CommentResponse comment = commentService.addComment(cardId, user, req);
        return ResponseEntity.ok(ApiResponse.success(comment, "Comment added"));
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(@PathVariable Long id, @AuthenticationPrincipal User user, @Valid @RequestBody CommentRequest req) {
        CommentResponse comment = commentService.updateComment(id, user, req);
        return ResponseEntity.ok(ApiResponse.success(comment, "Comment updated"));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<String>> deleteComment(@PathVariable Long id, @AuthenticationPrincipal User user) {
        commentService.deleteComment(id, user);
        return ResponseEntity.ok(ApiResponse.success("Deleted", "Comment deleted successfully"));
    }
}
