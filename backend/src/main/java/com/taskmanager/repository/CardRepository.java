package com.taskmanager.repository;

import com.taskmanager.entity.Board;
import com.taskmanager.entity.Card;
import com.taskmanager.entity.KanbanColumn;
import com.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByColumnOrderByPositionAsc(KanbanColumn column);

    List<Card> findByAssignee(User user);

    @Query("SELECT c FROM Card c WHERE c.column.board = :board AND (LOWER(c.title) LIKE LOWER(CONCAT('%',:query,'%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%',:query,'%')))")
    List<Card> searchCards(@Param("board") Board board, @Param("query") String query);

    @Query("SELECT c FROM Card c WHERE c.column.board = :board")
    List<Card> findByBoard(@Param("board") Board board);
}
