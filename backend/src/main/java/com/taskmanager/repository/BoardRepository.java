package com.taskmanager.repository;

import com.taskmanager.entity.Board;
import com.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {

    List<Board> findByCreatedBy(User user);

    @Query("SELECT DISTINCT b FROM Board b JOIN b.members m WHERE m.user = :user")
    List<Board> findBoardsByMember(@Param("user") User user);

    List<Board> findByNameContainingIgnoreCase(String name);
}
