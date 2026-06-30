package com.taskmanager.service.impl;

import com.taskmanager.dto.request.CommentRequest;
import com.taskmanager.dto.response.CommentResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.Card;
import com.taskmanager.entity.Comment;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.CardRepository;
import com.taskmanager.repository.CommentRepository;
import com.taskmanager.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private CardRepository cardRepository;

    @Override
    public CommentResponse addComment(Long cardId, User user, CommentRequest req) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "id", cardId));
        
        Comment comment = new Comment();
        comment.setContent(req.getContent());
        comment.setCard(card);
        comment.setAuthor(user);
        
        return mapToResponse(commentRepository.save(comment));
    }

    @Override
    public CommentResponse updateComment(Long commentId, User user, CommentRequest req) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));
        
        comment.setContent(req.getContent());
        return mapToResponse(commentRepository.save(comment));
    }

    @Override
    public void deleteComment(Long commentId, User user) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));
        commentRepository.delete(comment);
    }

    @Override
    public List<CommentResponse> getComments(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "id", cardId));
        return commentRepository.findByCardOrderByCreatedAtDesc(card).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private CommentResponse mapToResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .author(mapUserToResponse(comment.getAuthor()))
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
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
