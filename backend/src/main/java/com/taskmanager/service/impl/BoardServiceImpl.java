package com.taskmanager.service.impl;

import com.taskmanager.dto.request.BoardRequest;
import com.taskmanager.dto.response.*;
import com.taskmanager.entity.*;
import com.taskmanager.enums.BoardRole;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.exception.UnauthorizedException;
import com.taskmanager.repository.BoardMemberRepository;
import com.taskmanager.repository.BoardRepository;
import com.taskmanager.repository.KanbanColumnRepository;
import com.taskmanager.service.BoardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BoardServiceImpl implements BoardService {

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private BoardMemberRepository boardMemberRepository;

    @Autowired
    private KanbanColumnRepository columnRepository;

    @Override
    public BoardResponse createBoard(User user, BoardRequest req) {
        Board board = new Board();
        board.setName(req.getName());
        board.setDescription(req.getDescription());
        board.setCreatedBy(user);
        
        board = boardRepository.save(board);

        BoardMember member = new BoardMember();
        member.setBoard(board);
        member.setUser(user);
        member.setRole(BoardRole.OWNER);
        boardMemberRepository.save(member);

        String[] defaultColumns = {"To Do", "In Progress", "Done"};
        for (int i = 0; i < defaultColumns.length; i++) {
            KanbanColumn col = new KanbanColumn();
            col.setBoard(board);
            col.setName(defaultColumns[i]);
            col.setPosition(i);
            columnRepository.save(col);
        }

        return mapToResponse(board);
    }

    @Override
    public BoardDetailResponse getBoardDetail(Long boardId, User user) {
        Board board = getBoardAndVerifyAccess(boardId, user);
        return mapToDetailResponse(board);
    }

    @Override
    public List<BoardResponse> getUserBoards(User user) {
        return boardRepository.findBoardsByMember(user).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BoardResponse updateBoard(Long boardId, User user, BoardRequest req) {
        Board board = getBoardAndVerifyAccess(boardId, user);
        board.setName(req.getName());
        board.setDescription(req.getDescription());
        return mapToResponse(boardRepository.save(board));
    }

    @Override
    public void deleteBoard(Long boardId, User user) {
        Board board = getBoardAndVerifyOwner(boardId, user);
        boardRepository.delete(board);
    }

    @Override
    public List<BoardResponse> searchBoards(String query, User user) {
        return boardRepository.findBoardsByMember(user).stream()
                .filter(b -> b.getName().toLowerCase().contains(query.toLowerCase()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Board getBoardAndVerifyAccess(Long boardId, User user) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", "id", boardId));
        if (user.getRole() == com.taskmanager.enums.Role.ROLE_ADMIN) return board;
        
        if (!boardMemberRepository.existsByBoardAndUser(board, user)) {
            throw new UnauthorizedException("You do not have access to this board");
        }
        return board;
    }

    private Board getBoardAndVerifyOwner(Long boardId, User user) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", "id", boardId));
        if (user.getRole() == com.taskmanager.enums.Role.ROLE_ADMIN) return board;

        BoardMember member = boardMemberRepository.findByBoardAndUser(board, user)
                .orElseThrow(() -> new UnauthorizedException("You do not have access to this board"));
        if (member.getRole() != BoardRole.OWNER) {
            throw new UnauthorizedException("Only the owner can perform this action");
        }
        return board;
    }

    private BoardResponse mapToResponse(Board board) {
        return BoardResponse.builder()
                .id(board.getId())
                .name(board.getName())
                .description(board.getDescription())
                .createdBy(mapUserToResponse(board.getCreatedBy()))
                .memberCount(board.getMembers() != null ? board.getMembers().size() : 0)
                .createdAt(board.getCreatedAt())
                .build();
    }

    private BoardDetailResponse mapToDetailResponse(Board board) {
        return BoardDetailResponse.builder()
                .id(board.getId())
                .name(board.getName())
                .description(board.getDescription())
                .createdBy(mapUserToResponse(board.getCreatedBy()))
                .createdAt(board.getCreatedAt())
                .columns(new ArrayList<>())
                .members(new ArrayList<>())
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
