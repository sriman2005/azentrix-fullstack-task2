package com.taskmanager.controller;

import com.taskmanager.dto.request.BoardRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.BoardDetailResponse;
import com.taskmanager.dto.response.BoardResponse;
import com.taskmanager.entity.User;
import com.taskmanager.service.BoardService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boards")
@CrossOrigin(origins = "http://localhost:5173")
public class BoardController {

    @Autowired
    private BoardService boardService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BoardResponse>>> getUserBoards(@AuthenticationPrincipal User user) {
        List<BoardResponse> boards = boardService.getUserBoards(user);
        return ResponseEntity.ok(ApiResponse.success(boards, "Boards fetched"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BoardResponse>> createBoard(@AuthenticationPrincipal User user, @Valid @RequestBody BoardRequest req) {
        BoardResponse board = boardService.createBoard(user, req);
        return ResponseEntity.ok(ApiResponse.success(board, "Board created"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BoardDetailResponse>> getBoardDetail(@PathVariable Long id, @AuthenticationPrincipal User user) {
        BoardDetailResponse board = boardService.getBoardDetail(id, user);
        return ResponseEntity.ok(ApiResponse.success(board, "Board detail fetched"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BoardResponse>> updateBoard(@PathVariable Long id, @AuthenticationPrincipal User user, @Valid @RequestBody BoardRequest req) {
        BoardResponse board = boardService.updateBoard(id, user, req);
        return ResponseEntity.ok(ApiResponse.success(board, "Board updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteBoard(@PathVariable Long id, @AuthenticationPrincipal User user) {
        boardService.deleteBoard(id, user);
        return ResponseEntity.ok(ApiResponse.success("Deleted", "Board deleted successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<BoardResponse>>> searchBoards(@RequestParam("q") String query, @AuthenticationPrincipal User user) {
        List<BoardResponse> boards = boardService.searchBoards(query, user);
        return ResponseEntity.ok(ApiResponse.success(boards, "Boards found"));
    }
}
