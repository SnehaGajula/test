package com.taskmanagement.service;

import com.taskmanagement.dto.ApprovalRequest;
import com.taskmanagement.dto.CreateTaskRequest;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.dto.UserResponse;
import com.taskmanagement.model.entity.Task;
import com.taskmanagement.model.entity.User;
import com.taskmanagement.model.enums.Priority;
import com.taskmanagement.model.enums.Role;
import com.taskmanagement.model.enums.TaskStatus;
import com.taskmanagement.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        User assignedUser = userService.findById(request.getAssignedUserId());
        
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setScheduledDateTime(request.getScheduledDateTime());
        task.setPriority(request.getPriority());
        task.setAssignedUser(assignedUser);
        task.setStatus(TaskStatus.PENDING); // Default status

        Task savedTask = taskRepository.save(task);
        log.info("Task created: id={}, title={}, assignedTo={}", 
                savedTask.getId(), savedTask.getTitle(), assignedUser.getUsername());
        
        return mapToTaskResponse(savedTask);
    }

    public List<TaskResponse> getTasks(TaskStatus status, String sortBy, String sortDir, Long assignedUserId) {
        User currentUser = userService.getCurrentUser();
        List<Task> tasks;

        // Access control: USER can only see their own tasks
        if (currentUser.getRole() == Role.USER) {
            if (status != null) {
                tasks = taskRepository.findByAssignedUserAndStatus(currentUser, status);
            } else {
                tasks = taskRepository.findByAssignedUser(currentUser);
            }
        } else {
            // MANAGER and ADMIN can see all tasks
            if (assignedUserId != null) {
                User assignedUser = userService.findById(assignedUserId);
                if (status != null) {
                    tasks = taskRepository.findByAssignedUserAndStatus(assignedUser, status);
                } else {
                    tasks = taskRepository.findByAssignedUser(assignedUser);
                }
            } else if (status != null) {
                tasks = taskRepository.findByStatus(status);
            } else {
                tasks = taskRepository.findAll();
            }
        }

        // Sorting
        if (sortBy != null) {
            Comparator<Task> comparator = getComparator(sortBy);
            if ("desc".equalsIgnoreCase(sortDir)) {
                comparator = comparator.reversed();
            }
            tasks = tasks.stream().sorted(comparator).collect(Collectors.toList());
        }

        return tasks.stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }

    private Comparator<Task> getComparator(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "priority" -> Comparator.comparing(task -> task.getPriority().getOrder(), Comparator.reverseOrder());
            case "datetime", "scheduleddatetime" -> Comparator.comparing(Task::getScheduledDateTime);
            case "createddate" -> Comparator.comparing(Task::getCreatedDate);
            default -> Comparator.comparing(Task::getId);
        };
    }

    @Transactional
    public TaskResponse approveOrRejectTask(Long taskId, ApprovalRequest request) {
        User currentUser = userService.getCurrentUser();
        
        // Check if user has approval permissions
        if (currentUser.getRole() != Role.MANAGER && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only MANAGER or ADMIN can approve/reject tasks");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));

        // Validate status transition
        if (task.getStatus() != TaskStatus.PENDING) {
            throw new IllegalStateException("Only PENDING tasks can be approved or rejected. Current status: " + task.getStatus());
        }

        // Update task status
        TaskStatus newStatus = "APPROVE".equals(request.getDecision()) ? TaskStatus.APPROVED : TaskStatus.REJECTED;
        task.setStatus(newStatus);
        task.setApprovalComment(request.getComment());
        task.setApprovedBy(currentUser);

        Task savedTask = taskRepository.save(task);

        // Notification simulation
        log.info("NOTIFY: Task {} for {} {} by {}",
                savedTask.getId(),
                savedTask.getAssignedUser().getUsername(),
                newStatus == TaskStatus.APPROVED ? "approved" : "rejected",
                currentUser.getUsername());

        return mapToTaskResponse(savedTask);
    }

    public TaskResponse getTaskById(Long taskId) {
        User currentUser = userService.getCurrentUser();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));

        // Access control: USER can only see their own tasks
        if (currentUser.getRole() == Role.USER && !task.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You can only view your own tasks");
        }

        return mapToTaskResponse(task);
    }

    public long countPendingTasksForUser(User user) {
        return taskRepository.countByAssignedUserAndStatus(user, TaskStatus.PENDING);
    }

    public long countApprovedTasksForUser(User user) {
        return taskRepository.countByAssignedUserAndStatus(user, TaskStatus.APPROVED);
    }

    public long countRejectedTasksForUser(User user) {
        return taskRepository.countByAssignedUserAndStatus(user, TaskStatus.REJECTED);
    }

    public long countPendingTasksForAll() {
        return taskRepository.countByStatus(TaskStatus.PENDING);
    }

    private TaskResponse mapToTaskResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        response.setScheduledDateTime(task.getScheduledDateTime());
        response.setCreatedDate(task.getCreatedDate());
        response.setUpdatedDate(task.getUpdatedDate());
        response.setApprovalComment(task.getApprovalComment());
        
        if (task.getAssignedUser() != null) {
            response.setAssignedUser(userService.mapToUserResponse(task.getAssignedUser()));
        }
        
        if (task.getApprovedBy() != null) {
            response.setApprovedBy(userService.mapToUserResponse(task.getApprovedBy()));
        }
        
        return response;
    }
}
