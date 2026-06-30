package com.taskmanager.repository;

import com.taskmanager.entity.Board;
import com.taskmanager.entity.BoardMember;
import com.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoardMemberRepository extends JpaRepository<BoardMember, Long> {

    List<BoardMember> findByBoard(Board board);

    List<BoardMember> findByUser(User user);

    Optional<BoardMember> findByBoardAndUser(Board board, User user);

    boolean existsByBoardAndUser(Board board, User user);
}
