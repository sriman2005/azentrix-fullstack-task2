package com.taskmanager.service;

import com.taskmanager.dto.request.BoardRequest;
import com.taskmanager.dto.response.BoardDetailResponse;
import com.taskmanager.dto.response.BoardResponse;
import com.taskmanager.entity.User;
import java.util.List;

public interface BoardService {
    BoardResponse createBoard(User user, BoardRequest req);
    BoardDetailResponse getBoardDetail(Long boardId, User user);
    List<BoardResponse> getUserBoards(User user);
    BoardResponse updateBoard(Long boardId, User user, BoardRequest req);
    void deleteBoard(Long boardId, User user);
    List<BoardResponse> searchBoards(String query, User user);
}
