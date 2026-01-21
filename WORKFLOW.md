# Workflow and RBAC Documentation

## System Overview

The Task and Booking Management System is a web-based application that implements a hierarchical approval workflow with role-based access control (RBAC). The system allows users to create tasks, and managers/admins to approve or reject them.

## User Roles

### 1. USER (Regular User)
**Capabilities:**
- Create new tasks
- View tasks assigned to them
- See their own statistics (pending, approved, rejected counts)
- Cannot approve or reject any tasks
- Cannot view tasks assigned to other users

**Access Restrictions:**
- REST API filters tasks automatically to show only their assigned tasks
- Dashboard shows only personal statistics
- Task list view restricted to their tasks only

### 2. MANAGER
**Capabilities:**
- All USER capabilities, plus:
- View all tasks in the system
- Approve or reject pending tasks
- Filter and sort all tasks
- See system-wide statistics
- Export all tasks to CSV

**Access Privileges:**
- Full visibility into all tasks regardless of assignment
- Authorization to change task status from PENDING to APPROVED/REJECTED
- Can add approval comments when processing tasks

### 3. ADMIN
**Capabilities:**
- All MANAGER capabilities
- Highest level of system access
- Same approval rights as MANAGER

**Note:** Current implementation treats ADMIN and MANAGER roles identically for approval purposes. Future enhancements could add ADMIN-only features like user management, system configuration, etc.

## Task Lifecycle

### Task States

```
┌─────────┐
│ PENDING │ ← Initial state (default)
└────┬────┘
     │
     ├──── MANAGER/ADMIN approves ──→ ┌──────────┐
     │                                 │ APPROVED │
     │                                 └──────────┘
     │
     └──── MANAGER/ADMIN rejects ──→ ┌──────────┐
                                      │ REJECTED │
                                      └──────────┘
```

### State Transition Rules

1. **Task Creation:**
   - Any authenticated user can create a task
   - Status is automatically set to `PENDING`
   - Must specify: title, scheduled date/time, priority, assigned user

2. **Approval/Rejection:**
   - Only MANAGER or ADMIN roles can change status
   - Can only transition from PENDING state
   - Once APPROVED or REJECTED, cannot be changed
   - Optional comment can be added during approval/rejection

3. **Immutability:**
   - Tasks in APPROVED or REJECTED state cannot be modified
   - Attempting to approve/reject non-PENDING tasks throws IllegalStateException

## Approval Workflow

### Step-by-Step Process

**1. Task Submission**
```
User → Creates Task → System validates → Status: PENDING
```
- User fills out task form with required fields
- System validates input (title, date/time, priority, assignee)
- Task is saved with PENDING status
- Creation timestamp is recorded

**2. Manager Review**
```
Manager → Views Task List → Filters for PENDING → Reviews Details
```
- Manager accesses task list view
- Can filter by status to see only PENDING tasks
- Reviews task details, priority, scheduled date
- Sees which user the task is assigned to

**3. Decision Making**
```
Manager → Decides → Clicks Approve/Reject → Adds Comment (optional)
```
- Manager clicks "Approve" or "Reject" button
- System prompts for optional comment
- Comment provides context for decision

**4. Processing**
```
System → Validates Role → Checks Status → Updates Task → Logs Notification
```
- System verifies user has MANAGER or ADMIN role
- Confirms task is in PENDING state
- Updates task status to APPROVED or REJECTED
- Records approver user ID
- Saves approval comment
- Updates timestamp
- Logs notification message

**5. Notification (Simulated)**
```
Console Log: "NOTIFY: Task {id} for {assignedUser} {approved|rejected} by {manager}"
```
- In production, this would trigger:
  - Email notification
  - In-app notification
  - SMS (if configured)
  - Webhook to external systems

### Example Notification Logs

```
NOTIFY: Task 5 for user1 approved by manager1
NOTIFY: Task 8 for user2 rejected by admin
NOTIFY: Task 12 for user1 approved by manager1
```

## Access Control Implementation

### Security Layers

**1. Authentication (Login Required)**
- All pages except /login require authentication
- Session-based authentication using Spring Security
- Sessions expire after 30 minutes of inactivity

**2. Authorization (Role-Based)**
- Implemented at service layer (business logic)
- Enforced at controller level (API endpoints)
- Users cannot bypass by manipulating URLs

**3. Data Filtering**
- Service layer automatically filters data based on role
- USER role: queries filtered by assigned_user_id
- MANAGER/ADMIN: no filtering applied

### Security Checks in Code

**Controller Level:**
```java
@PutMapping("/{id}/approve")
public ResponseEntity<TaskResponse> approveOrRejectTask(
    @PathVariable Long id,
    @Valid @RequestBody ApprovalRequest request) {
    // Delegates to service which performs role check
    TaskResponse response = taskService.approveOrRejectTask(id, request);
    return ResponseEntity.ok(response);
}
```

**Service Level:**
```java
public TaskResponse approveOrRejectTask(Long taskId, ApprovalRequest request) {
    User currentUser = userService.getCurrentUser();
    
    // Authorization check
    if (currentUser.getRole() != Role.MANAGER && 
        currentUser.getRole() != Role.ADMIN) {
        throw new AccessDeniedException("Only MANAGER or ADMIN can approve/reject tasks");
    }
    
    // State validation
    if (task.getStatus() != TaskStatus.PENDING) {
        throw new IllegalStateException("Only PENDING tasks can be approved or rejected");
    }
    
    // Process approval/rejection
    // ...
}
```

## Data Model

### Task Entity

| Field              | Type         | Description                                    |
|--------------------|--------------|------------------------------------------------|
| id                 | Long         | Primary key                                    |
| title              | String       | Task title (required)                          |
| description        | String       | Detailed description                           |
| status             | TaskStatus   | PENDING, APPROVED, or REJECTED                 |
| priority           | Priority     | LOW, MEDIUM, or HIGH                           |
| assignedUser       | User         | User to whom task is assigned (foreign key)    |
| scheduledDateTime  | LocalDateTime| When the task is scheduled to occur (required) |
| createdDate        | LocalDateTime| When task was created (auto-generated)         |
| updatedDate        | LocalDateTime| Last modification time (auto-updated)          |
| approvalComment    | String       | Comment added during approval/rejection        |
| approvedBy         | User         | User who approved/rejected (foreign key)       |

### User Entity

| Field        | Type   | Description                      |
|--------------|--------|----------------------------------|
| id           | Long   | Primary key                      |
| name         | String | Display name                     |
| username     | String | Login username (unique)          |
| passwordHash | String | BCrypt hashed password           |
| role         | Role   | USER, MANAGER, or ADMIN          |

## Priority Handling

Priorities have numeric ordering for sorting:

| Priority | Order Value | Display        |
|----------|-------------|----------------|
| HIGH     | 3           | Red badge      |
| MEDIUM   | 2           | Yellow badge   |
| LOW      | 1           | Gray badge     |

When sorting by priority descending, order is: HIGH → MEDIUM → LOW

## API Authorization Matrix

| Endpoint                  | USER | MANAGER | ADMIN |
|---------------------------|------|---------|-------|
| POST /tasks               | ✓    | ✓       | ✓     |
| GET /tasks                | ✓*   | ✓       | ✓     |
| GET /tasks/{id}           | ✓**  | ✓       | ✓     |
| PUT /tasks/{id}/approve   | ✗    | ✓       | ✓     |
| GET /tasks/export.csv     | ✓*   | ✓       | ✓     |
| GET /users                | ✓    | ✓       | ✓     |
| GET /users/current        | ✓    | ✓       | ✓     |
| GET /dashboard/stats      | ✓*** | ✓       | ✓     |

**Legend:**
- ✓ = Allowed
- ✗ = Denied (403 Forbidden)
- ✓* = Allowed but filtered to own tasks only
- ✓** = Allowed only for own tasks
- ✓*** = Allowed but only shows personal stats

## Error Handling

### Common Error Responses

**403 Forbidden - Insufficient Permissions**
```json
{
  "status": 403,
  "message": "Only MANAGER or ADMIN can approve/reject tasks",
  "timestamp": "2026-01-21T10:30:00"
}
```

**409 Conflict - Invalid State Transition**
```json
{
  "status": 409,
  "message": "Only PENDING tasks can be approved or rejected. Current status: APPROVED",
  "timestamp": "2026-01-21T10:30:00"
}
```

**400 Bad Request - Validation Error**
```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "title": "Title is required",
    "scheduledDateTime": "Scheduled date/time is required"
  },
  "timestamp": "2026-01-21T10:30:00"
}
```

## Frontend Implementation

### Access Control in UI

**1. Conditional Rendering**
- Approve/Reject buttons only shown to MANAGER/ADMIN
- "All Pending Tasks" stat only shown to MANAGER/ADMIN
- Action buttons disabled for non-PENDING tasks

**2. Client-Side Validation**
- Prevents invalid form submissions
- Checks required fields before API call
- Provides immediate feedback to users

**3. Session Management**
- 401 responses redirect to login page
- Session cookies secured with HttpOnly flag
- Automatic logout on session expiration

### User Experience Flow

**USER Journey:**
```
Login → Dashboard (own stats) → Create Task → View My Tasks → Logout
```

**MANAGER Journey:**
```
Login → Dashboard (all stats) → View All Tasks → 
Filter Pending → Approve/Reject → Add Comment → Logout
```

## Best Practices Implemented

1. **Separation of Concerns**
   - Controllers handle HTTP requests/responses
   - Services contain business logic and authorization
   - Repositories handle data access

2. **Defense in Depth**
   - Multiple security layers (authentication, authorization, validation)
   - Role checks at service layer (cannot be bypassed)
   - Input validation at DTO level

3. **Fail-Safe Defaults**
   - New tasks default to PENDING status
   - Missing priority defaults to MEDIUM
   - Access denied by default unless explicitly permitted

4. **Audit Trail**
   - Tracks who approved/rejected each task
   - Records timestamps for all changes
   - Logs all approval/rejection actions

5. **Immutability Where Appropriate**
   - Approved/rejected tasks cannot be modified
   - Created timestamps cannot be changed
   - Role assignments persist throughout session

## Future Enhancements

1. **Email Notifications**
   - Real email sending instead of console logs
   - Template-based notification system
   - Configurable notification preferences

2. **Task Comments/Discussion**
   - Allow multiple comments per task
   - Thread-based discussions
   - @mentions for user notifications

3. **Task Delegation**
   - MANAGER can reassign tasks
   - Support for task escalation
   - Task ownership transfer

4. **Advanced Reporting**
   - Approval rates by manager
   - Average approval time
   - Task completion statistics
   - Export to PDF/Excel

5. **Approval Workflows**
   - Multi-level approval chains
   - Conditional approval routing
   - Parallel approval paths
   - Escalation rules

6. **User Management (ADMIN only)**
   - Create/edit/disable users
   - Reset passwords
   - Assign roles
   - View audit logs

## Conclusion

This system implements a straightforward yet robust approval workflow with clear role separation and comprehensive access control. The architecture supports future enhancements while maintaining security and data integrity at every level.
