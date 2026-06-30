package com.taskmanager.repository;

import com.taskmanager.entity.ActivityLog;
import com.taskmanager.entity.Board;
import com.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByBoardOrderByTimestampDesc(Board board);

    List<ActivityLog> findTop20ByBoardOrderByTimestampDesc(Board board);

    List<ActivityLog> findByUserOrderByTimestampDesc(User user);
}
