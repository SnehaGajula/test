package com.taskmanagement.service;

import com.taskmanagement.dto.ApprovalRequest;
import com.taskmanagement.dto.CreateTaskRequest;
import com.taskmanagement.dto.TaskResponse;
import com.taskmanagement.model.entity.Task;
import com.taskmanagement.model.entity.User;
import com.taskmanagement.model.enums.Priority;
import com.taskmanagement.model.enums.Role;
import com.taskmanagement.model.enums.TaskStatus;
import com.taskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private TaskService taskService;

    private User testUser;
    private User managerUser;
    private User regularUser;
    private Task testTask;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setUsername("testuser");
        testUser.setRole(Role.USER);

        managerUser = new User();
        managerUser.setId(2L);
        managerUser.setName("Manager User");
        managerUser.setUsername("manager");
        managerUser.setRole(Role.MANAGER);

        regularUser = new User();
        regularUser.setId(3L);
        regularUser.setName("Regular User");
        regularUser.setUsername("regularuser");
        regularUser.setRole(Role.USER);

        testTask = new Task();
        testTask.setId(1L);
        testTask.setTitle("Test Task");
        testTask.setDescription("Test Description");
        testTask.setStatus(TaskStatus.PENDING);
        testTask.setPriority(Priority.MEDIUM);
        testTask.setAssignedUser(testUser);
        testTask.setScheduledDateTime(LocalDateTime.now().plusDays(1));
        testTask.setCreatedDate(LocalDateTime.now());
    }

    @Test
    void createTask_shouldSetDefaultStatusToPending() {
        // Arrange
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("New Task");
        request.setDescription("Description");
        request.setScheduledDateTime(LocalDateTime.now().plusDays(1));
        request.setPriority(Priority.HIGH);
        request.setAssignedUserId(1L);

        when(userService.findById(1L)).thenReturn(testUser);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(1L);
            task.setCreatedDate(LocalDateTime.now());
            return task;
        });

        // Act
        TaskResponse response = taskService.createTask(request);

        // Assert
        assertNotNull(response);
        assertEquals(TaskStatus.PENDING, response.getStatus());
        assertEquals("New Task", response.getTitle());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void approveTask_withManagerRole_shouldSucceed() {
        // Arrange
        setupSecurityContext(managerUser);
        when(userService.getCurrentUser()).thenReturn(managerUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApprovalRequest request = new ApprovalRequest();
        request.setDecision("APPROVE");
        request.setComment("Looks good");

        // Act
        TaskResponse response = taskService.approveOrRejectTask(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(TaskStatus.APPROVED, response.getStatus());
        assertEquals("Looks good", response.getApprovalComment());
        assertNotNull(response.getApprovedBy());
        assertEquals(managerUser.getId(), response.getApprovedBy().getId());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void approveTask_withAdminRole_shouldSucceed() {
        // Arrange
        User adminUser = new User();
        adminUser.setId(4L);
        adminUser.setName("Admin User");
        adminUser.setUsername("admin");
        adminUser.setRole(Role.ADMIN);

        setupSecurityContext(adminUser);
        when(userService.getCurrentUser()).thenReturn(adminUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApprovalRequest request = new ApprovalRequest();
        request.setDecision("APPROVE");

        // Act
        TaskResponse response = taskService.approveOrRejectTask(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(TaskStatus.APPROVED, response.getStatus());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void approveTask_withUserRole_shouldThrowAccessDeniedException() {
        // Arrange
        setupSecurityContext(regularUser);
        when(userService.getCurrentUser()).thenReturn(regularUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        ApprovalRequest request = new ApprovalRequest();
        request.setDecision("APPROVE");

        // Act & Assert
        assertThrows(AccessDeniedException.class, () -> {
            taskService.approveOrRejectTask(1L, request);
        });

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void rejectTask_withManagerRole_shouldSucceed() {
        // Arrange
        setupSecurityContext(managerUser);
        when(userService.getCurrentUser()).thenReturn(managerUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApprovalRequest request = new ApprovalRequest();
        request.setDecision("REJECT");
        request.setComment("Not approved");

        // Act
        TaskResponse response = taskService.approveOrRejectTask(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(TaskStatus.REJECTED, response.getStatus());
        assertEquals("Not approved", response.getApprovalComment());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void approveTask_whenTaskNotPending_shouldThrowIllegalStateException() {
        // Arrange
        testTask.setStatus(TaskStatus.APPROVED);
        setupSecurityContext(managerUser);
        when(userService.getCurrentUser()).thenReturn(managerUser);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        ApprovalRequest request = new ApprovalRequest();
        request.setDecision("APPROVE");

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            taskService.approveOrRejectTask(1L, request);
        });

        assertTrue(exception.getMessage().contains("Only PENDING tasks"));
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void approveTask_whenTaskNotFound_shouldThrowIllegalArgumentException() {
        // Arrange
        setupSecurityContext(managerUser);
        when(userService.getCurrentUser()).thenReturn(managerUser);
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        ApprovalRequest request = new ApprovalRequest();
        request.setDecision("APPROVE");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.approveOrRejectTask(999L, request);
        });

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void createTask_shouldPreserveAllFields() {
        // Arrange
        LocalDateTime scheduledTime = LocalDateTime.of(2026, 2, 15, 14, 30);
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Important Task");
        request.setDescription("Detailed description");
        request.setScheduledDateTime(scheduledTime);
        request.setPriority(Priority.HIGH);
        request.setAssignedUserId(1L);

        when(userService.findById(1L)).thenReturn(testUser);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(1L);
            task.setCreatedDate(LocalDateTime.now());
            return task;
        });

        // Act
        TaskResponse response = taskService.createTask(request);

        // Assert
        assertNotNull(response);
        assertEquals("Important Task", response.getTitle());
        assertEquals("Detailed description", response.getDescription());
        assertEquals(Priority.HIGH, response.getPriority());
        assertEquals(scheduledTime, response.getScheduledDateTime());
        assertEquals(TaskStatus.PENDING, response.getStatus());
    }

    private void setupSecurityContext(User user) {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(user.getUsername());
        SecurityContextHolder.setContext(securityContext);
    }
}
