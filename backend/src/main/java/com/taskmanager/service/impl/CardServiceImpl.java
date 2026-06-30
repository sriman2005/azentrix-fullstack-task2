package com.taskmanager.service.impl;

import com.taskmanager.dto.request.CardMoveRequest;
import com.taskmanager.dto.request.CardRequest;
import com.taskmanager.dto.response.CardDetailResponse;
import com.taskmanager.dto.response.CardSummaryResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.Card;
import com.taskmanager.entity.KanbanColumn;
import com.taskmanager.entity.User;
import com.taskmanager.enums.Priority;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.CardRepository;
import com.taskmanager.repository.KanbanColumnRepository;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CardServiceImpl implements CardService {

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private KanbanColumnRepository columnRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public CardSummaryResponse createCard(Long columnId, User user, CardRequest req) {
        KanbanColumn column = columnRepository.findById(columnId)
                .orElseThrow(() -> new ResourceNotFoundException("Column", "id", columnId));
        
        Card card = new Card();
        card.setTitle(req.getTitle());
        card.setDescription(req.getDescription());
        card.setPriority(req.getPriority());
        card.setDueDate(req.getDueDate());
        card.setLabels(req.getLabels());
        card.setColumn(column);
        card.setCreatedBy(user);
        
        if (req.getAssigneeId() != null) {
            User assignee = userRepository.findById(req.getAssigneeId()).orElse(null);
            card.setAssignee(assignee);
        }
        
        List<Card> existingCards = cardRepository.findByColumnOrderByPositionAsc(column);
        card.setPosition(existingCards.size());
        
        card = cardRepository.save(card);
        broadcastUpdate(column.getBoard().getId(), "CARD_CREATED", mapToSummaryResponse(card));
        return mapToSummaryResponse(card);
    }

    @Override
    public CardDetailResponse getCard(Long cardId, User user) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "id", cardId));
        return mapToDetailResponse(card);
    }

    @Override
    public CardSummaryResponse updateCard(Long cardId, User user, CardRequest req) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "id", cardId));
        
        verifyCardPermission(card, user);

        card.setTitle(req.getTitle());
        card.setDescription(req.getDescription());
        card.setPriority(req.getPriority());
        card.setDueDate(req.getDueDate());
        card.setLabels(req.getLabels());
        
        if (req.getAssigneeId() != null) {
            User assignee = userRepository.findById(req.getAssigneeId()).orElse(null);
            card.setAssignee(assignee);
        } else {
            card.setAssignee(null);
        }
        
        card = cardRepository.save(card);
        broadcastUpdate(card.getColumn().getBoard().getId(), "CARD_UPDATED", mapToSummaryResponse(card));
        return mapToSummaryResponse(card);
    }

    @Override
    public void deleteCard(Long cardId, User user) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "id", cardId));
        
        verifyCardPermission(card, user);
        
        Long boardId = card.getColumn().getBoard().getId();
        cardRepository.delete(card);
        broadcastUpdate(boardId, "CARD_DELETED", cardId);
    }

    @Override
    public CardSummaryResponse moveCard(Long cardId, User user, CardMoveRequest req) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "id", cardId));
        
        verifyCardPermission(card, user);
        
        KanbanColumn targetColumn = columnRepository.findById(req.getTargetColumnId())
                .orElseThrow(() -> new ResourceNotFoundException("Column", "id", req.getTargetColumnId()));
        
        card.setColumn(targetColumn);
        card.setPosition(req.getNewPosition());
        card = cardRepository.save(card);
        
        broadcastUpdate(targetColumn.getBoard().getId(), "CARD_MOVED", mapToSummaryResponse(card));
        return mapToSummaryResponse(card);
    }

    @Override
    public List<CardSummaryResponse> searchCards(Long boardId, User user, String query) {
        // Simple search for now
        return cardRepository.findAll().stream()
                .filter(c -> c.getColumn().getBoard().getId().equals(boardId))
                .filter(c -> c.getTitle().toLowerCase().contains(query.toLowerCase()))
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CardSummaryResponse> filterCards(Long boardId, User user, Priority priority, Long assigneeId, LocalDate dueDateBefore, LocalDate dueDateAfter, String sortBy, String sortDir) {
        return cardRepository.findAll().stream()
                .filter(c -> c.getColumn().getBoard().getId().equals(boardId))
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());
    }

    private void verifyCardPermission(Card card, User user) {
        if (user.getRole() == com.taskmanager.enums.Role.ROLE_ADMIN) return;
        boolean isCreator = card.getCreatedBy() != null && card.getCreatedBy().getId().equals(user.getId());
        boolean isAssignee = card.getAssignee() != null && card.getAssignee().getId().equals(user.getId());
        if (!isCreator && !isAssignee) {
            throw new com.taskmanager.exception.UnauthorizedException("Members can only manage their own cards");
        }
    }

    private CardSummaryResponse mapToSummaryResponse(Card card) {
        return CardSummaryResponse.builder()
                .id(card.getId())
                .title(card.getTitle())
                .description(card.getDescription())
                .position(card.getPosition())
                .priority(card.getPriority())
                .dueDate(card.getDueDate())
                .labels(card.getLabels())
                .assignee(card.getAssignee() != null ? mapUserToResponse(card.getAssignee()) : null)
                .commentCount(card.getComments() != null ? card.getComments().size() : 0)
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }

    private CardDetailResponse mapToDetailResponse(Card card) {
        return CardDetailResponse.builder() // Would need to set specific fields, simplified here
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

    private void broadcastUpdate(Long boardId, String type, Object data) {
        java.util.Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("type", type);
        payload.put("data", data);
        messagingTemplate.convertAndSend("/topic/board/" + boardId, payload);
    }
}
