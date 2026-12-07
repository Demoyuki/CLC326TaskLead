package com.cst323.demo.data;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cst323.demo.data.entity.TaskEntity;

public interface TaskRepo extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findByUserId(long userId);
    // Only this user's tasks, earliest due date first.
    List<TaskEntity> findByUserIdOrderByDueDateAsc(long userId);

    // One task, only if it belongs to this user.
    Optional<TaskEntity> findByIdAndUserId(long id, long userId);

    // This user's tasks: High, then Medium, then Low; earliest due date first.
    @Query("SELECT t FROM TaskEntity t WHERE t.userId = :userId "
            + "ORDER BY CASE t.priority WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 ELSE 3 END, "
            + "t.dueDate ASC")
    List<TaskEntity> findByUserIdOrderByPriority(@Param("userId") long userId);
}
