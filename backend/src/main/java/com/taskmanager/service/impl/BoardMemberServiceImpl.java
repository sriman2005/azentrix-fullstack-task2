package com.taskmanager.service.impl;

import com.taskmanager.dto.request.BoardMemberRequest;
import com.taskmanager.dto.response.BoardMemberResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.Board;
import com.taskmanager.entity.BoardMember;
import com.taskmanager.entity.User;
import com.taskmanager.enums.BoardRole;
import com.taskmanager.exception.DuplicateResourceException;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.exception.UnauthorizedException;
import com.taskmanager.repository.BoardMemberRepository;
import com.taskmanager.repository.BoardRepository;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.BoardMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BoardMemberServiceImpl implements BoardMemberService {

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private BoardMemberRepository boardMemberRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public BoardMemberResponse addMember(Long boardId, User currentUser, BoardMemberRequest req) {
        Board board = getBoardAndVerifyOwnerOrAdmin(boardId, currentUser);
        User newMemberUser = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", req.getUserId()));

        if (boardMemberRepository.existsByBoardAndUser(board, newMemberUser)) {
            throw new DuplicateResourceException("User is already a member of this board");
        }

        BoardMember member = new BoardMember();
        member.setBoard(board);
        member.setUser(newMemberUser);
        member.setRole(req.getRole() != null ? req.getRole() : BoardRole.VIEWER);

        return mapToResponse(boardMemberRepository.save(member));
    }

    @Override
    public BoardMemberResponse updateMemberRole(Long boardId, Long memberId, User currentUser, BoardMemberRequest req) {
        Board board = getBoardAndVerifyOwnerOrAdmin(boardId, currentUser);
        BoardMember member = boardMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("BoardMember", "id", memberId));
        
        if (!member.getBoard().getId().equals(boardId)) {
            throw new ResourceNotFoundException("BoardMember", "boardId", boardId);
        }
        
        member.setRole(req.getRole());
        return mapToResponse(boardMemberRepository.save(member));
    }

    @Override
    public void removeMember(Long boardId, Long memberId, User currentUser) {
        Board board = getBoardAndVerifyOwnerOrAdmin(boardId, currentUser);
        BoardMember member = boardMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("BoardMember", "id", memberId));
        
        if (!member.getBoard().getId().equals(boardId)) {
            throw new ResourceNotFoundException("BoardMember", "boardId", boardId);
        }
        
        if (member.getUser().getId().equals(board.getCreatedBy().getId())) {
            throw new UnauthorizedException("Cannot remove the creator of the board");
        }
        
        boardMemberRepository.delete(member);
    }

    @Override
    public List<BoardMemberResponse> getMembers(Long boardId, User user) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", "id", boardId));
        if (!boardMemberRepository.existsByBoardAndUser(board, user)) {
            throw new UnauthorizedException("You do not have access to this board");
        }
        return boardMemberRepository.findByBoard(board).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Board getBoardAndVerifyOwnerOrAdmin(Long boardId, User user) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", "id", boardId));
        BoardMember member = boardMemberRepository.findByBoardAndUser(board, user)
                .orElseThrow(() -> new UnauthorizedException("You do not have access to this board"));
        if (member.getRole() == BoardRole.VIEWER) {
            throw new UnauthorizedException("You do not have permission to manage members");
        }
        return board;
    }

    private BoardMemberResponse mapToResponse(BoardMember member) {
        return BoardMemberResponse.builder()
                .id(member.getId())
                .user(mapUserToResponse(member.getUser()))
                .role(member.getRole())
                .joinedAt(member.getJoinedAt())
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
