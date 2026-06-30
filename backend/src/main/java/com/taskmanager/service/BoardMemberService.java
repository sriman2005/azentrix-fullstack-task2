package com.taskmanager.service;

import com.taskmanager.dto.request.BoardMemberRequest;
import com.taskmanager.dto.response.BoardMemberResponse;
import com.taskmanager.entity.User;
import java.util.List;

public interface BoardMemberService {
    BoardMemberResponse addMember(Long boardId, User currentUser, BoardMemberRequest req);
    BoardMemberResponse updateMemberRole(Long boardId, Long memberId, User currentUser, BoardMemberRequest req);
    void removeMember(Long boardId, Long memberId, User currentUser);
    List<BoardMemberResponse> getMembers(Long boardId, User user);
}
