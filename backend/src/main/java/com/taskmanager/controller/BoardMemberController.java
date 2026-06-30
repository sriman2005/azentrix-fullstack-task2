package com.taskmanager.controller;

import com.taskmanager.dto.request.BoardMemberRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.BoardMemberResponse;
import com.taskmanager.entity.User;
import com.taskmanager.service.BoardMemberService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boards/{boardId}/members")
@CrossOrigin(origins = "http://localhost:5173")
public class BoardMemberController {

    @Autowired
    private BoardMemberService boardMemberService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BoardMemberResponse>>> getMembers(@PathVariable Long boardId, @AuthenticationPrincipal User user) {
        List<BoardMemberResponse> members = boardMemberService.getMembers(boardId, user);
        return ResponseEntity.ok(ApiResponse.success(members, "Members fetched"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BoardMemberResponse>> addMember(@PathVariable Long boardId, @AuthenticationPrincipal User user, @Valid @RequestBody BoardMemberRequest req) {
        BoardMemberResponse member = boardMemberService.addMember(boardId, user, req);
        return ResponseEntity.ok(ApiResponse.success(member, "Member added"));
    }

    @PutMapping("/{memberId}")
    public ResponseEntity<ApiResponse<BoardMemberResponse>> updateMemberRole(@PathVariable Long boardId, @PathVariable Long memberId, @AuthenticationPrincipal User user, @Valid @RequestBody BoardMemberRequest req) {
        BoardMemberResponse member = boardMemberService.updateMemberRole(boardId, memberId, user, req);
        return ResponseEntity.ok(ApiResponse.success(member, "Member role updated"));
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<ApiResponse<String>> removeMember(@PathVariable Long boardId, @PathVariable Long memberId, @AuthenticationPrincipal User user) {
        boardMemberService.removeMember(boardId, memberId, user);
        return ResponseEntity.ok(ApiResponse.success("Removed", "Member removed successfully"));
    }
}
