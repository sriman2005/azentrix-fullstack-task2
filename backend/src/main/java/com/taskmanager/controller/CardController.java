package com.taskmanager.controller;

import com.taskmanager.dto.request.CardMoveRequest;
import com.taskmanager.dto.request.CardRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.CardDetailResponse;
import com.taskmanager.dto.response.CardSummaryResponse;
import com.taskmanager.entity.User;
import com.taskmanager.enums.Priority;
import com.taskmanager.service.CardService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class CardController {

    @Autowired
    private CardService cardService;

    @GetMapping("/columns/{columnId}/cards")
    public ResponseEntity<ApiResponse<List<CardSummaryResponse>>> getCardsByColumn(@PathVariable Long columnId, @AuthenticationPrincipal User user) {
        // Assume getCards By Column implementation in CardService
        return ResponseEntity.ok(ApiResponse.success(null, "Cards fetched")); 
    }

    @PostMapping("/columns/{columnId}/cards")
    public ResponseEntity<ApiResponse<CardSummaryResponse>> createCard(@PathVariable Long columnId, @AuthenticationPrincipal User user, @Valid @RequestBody CardRequest req) {
        CardSummaryResponse card = cardService.createCard(columnId, user, req);
        return ResponseEntity.ok(ApiResponse.success(card, "Card created"));
    }

    @GetMapping("/cards/{id}")
    public ResponseEntity<ApiResponse<CardDetailResponse>> getCard(@PathVariable Long id, @AuthenticationPrincipal User user) {
        CardDetailResponse card = cardService.getCard(id, user);
        return ResponseEntity.ok(ApiResponse.success(card, "Card fetched"));
    }

    @PutMapping("/cards/{id}")
    public ResponseEntity<ApiResponse<CardSummaryResponse>> updateCard(@PathVariable Long id, @AuthenticationPrincipal User user, @Valid @RequestBody CardRequest req) {
        CardSummaryResponse card = cardService.updateCard(id, user, req);
        return ResponseEntity.ok(ApiResponse.success(card, "Card updated"));
    }

    @DeleteMapping("/cards/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCard(@PathVariable Long id, @AuthenticationPrincipal User user) {
        cardService.deleteCard(id, user);
        return ResponseEntity.ok(ApiResponse.success("Deleted", "Card deleted successfully"));
    }

    @PutMapping("/cards/{id}/move")
    public ResponseEntity<ApiResponse<CardSummaryResponse>> moveCard(@PathVariable Long id, @AuthenticationPrincipal User user, @Valid @RequestBody CardMoveRequest req) {
        CardSummaryResponse card = cardService.moveCard(id, user, req);
        return ResponseEntity.ok(ApiResponse.success(card, "Card moved"));
    }

    @GetMapping("/boards/{boardId}/cards/search")
    public ResponseEntity<ApiResponse<List<CardSummaryResponse>>> searchCards(@PathVariable Long boardId, @RequestParam("q") String query, @AuthenticationPrincipal User user) {
        List<CardSummaryResponse> cards = cardService.searchCards(boardId, user, query);
        return ResponseEntity.ok(ApiResponse.success(cards, "Cards found"));
    }

    @GetMapping("/boards/{boardId}/cards/filter")
    public ResponseEntity<ApiResponse<List<CardSummaryResponse>>> filterCards(
            @PathVariable Long boardId,
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateBefore,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateAfter,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        
        List<CardSummaryResponse> cards = cardService.filterCards(boardId, user, priority, assigneeId, dueDateBefore, dueDateAfter, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(cards, "Cards filtered"));
    }
}
