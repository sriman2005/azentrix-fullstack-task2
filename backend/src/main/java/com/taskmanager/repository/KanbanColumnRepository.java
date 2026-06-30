package com.taskmanager.repository;

import com.taskmanager.entity.Board;
import com.taskmanager.entity.KanbanColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KanbanColumnRepository extends JpaRepository<KanbanColumn, Long> {

    List<KanbanColumn> findByBoardOrderByPositionAsc(Board board);

    int countByBoard(Board board);
}
