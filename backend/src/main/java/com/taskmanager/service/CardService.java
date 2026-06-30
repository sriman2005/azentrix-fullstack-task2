package com.taskmanager.service;

import com.taskmanager.dto.request.CardMoveRequest;
import com.taskmanager.dto.request.CardRequest;
import com.taskmanager.dto.response.CardDetailResponse;
import com.taskmanager.dto.response.CardSummaryResponse;
import com.taskmanager.entity.User;
import com.taskmanager.enums.Priority;
import java.time.LocalDate;
import java.util.List;

public interface CardService {
    CardSummaryResponse createCard(Long columnId, User user, CardRequest req);
    CardDetailResponse getCard(Long cardId, User user);
    CardSummaryResponse updateCard(Long cardId, User user, CardRequest req);
    void deleteCard(Long cardId, User user);
    CardSummaryResponse moveCard(Long cardId, User user, CardMoveRequest req);
    List<CardSummaryResponse> searchCards(Long boardId, User user, String query);
    List<CardSummaryResponse> filterCards(Long boardId, User user, Priority priority, Long assigneeId, LocalDate dueDateBefore, LocalDate dueDateAfter, String sortBy, String sortDir);
}
