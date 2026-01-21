package com.taskmanagement.repository;

import com.taskmanagement.model.entity.Task;
import com.taskmanagement.model.entity.User;
import com.taskmanagement.model.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    List<Task> findByAssignedUser(User user);
    
    List<Task> findByAssignedUserAndStatus(User user, TaskStatus status);
    
    List<Task> findByStatus(TaskStatus status);
    
    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignedUser = :user AND t.status = :status")
    long countByAssignedUserAndStatus(@Param("user") User user, @Param("status") TaskStatus status);
    
    @Query("SELECT COUNT(t) FROM Task t WHERE t.status = :status")
    long countByStatus(@Param("status") TaskStatus status);
}
