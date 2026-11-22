# Task Lead - Status, Ownership, and Priority Sort

Aligns the application with the Technical Design Document and the Milestone 2
requirements. The existing `Users` and `Task` tables are kept.

## Changes

- **Progress status.** Tasks have a status: Not Started, In Progress, or
  Completed (FR-02, FR-11). New dropdown on the create and edit forms and a
  Status column on the task list.
- **Task ownership.** `Task.user_id` records the owner. The task list, edit,
  and delete now work only on the signed-in user's own tasks, and another
  user's task returns "Task not found" (FR-01).
- **Sort by priority.** Sort control on the task list: High, then Medium, then
  Low, earliest due date first (FR-12). Default order is earliest due date.
- **Due date** is now a date only (`LocalDate`, date input), matching the
  `due_date` DATE column.
- **Validation.** Title may be up to 100 characters. Priority must be Low,
  Medium, or High. Status must be one of the three allowed values.
- **Registration.** A duplicate email now shows "An account with this email
  already exists." instead of a database error.
- **Confirm password.** Registration asks for the password twice and shows
  "Passwords do not match." if they differ.
- **Task details page.** A View button on each task opens a read-only page
  (`/Tasks/{id}`) with Edit and Back links.
- **Delete dialog.** Delete opens a Bootstrap confirmation dialog ("Delete
  Task?") instead of the browser pop-up.
- **Security.** CSRF protection is enabled (every form posts through
  `th:action`, which adds the token) and HTTP Basic login is removed.
- **Tests.** Added H2 as a test dependency and data layer tests for the task
  repository and task form validation (Technical Design, Table 5). Tests use
  an in-memory H2 database and do not need MySQL.
- **Cleanup.** `TaskService` maps entities to models by hand instead of with
  ModelMapper, because the entity now has both `id` and `userId`.

## Database migration (required)

Run `task_lead_migration.sql` once on every database (local and deployed)
before starting the updated application. It adds `Task.user_id` and
`Task.status`, gives existing tasks to the admin user (`user_id` 1), makes
`title` required (100 characters), and adds a foreign key and a status check.
Back up or test on a copy first.

## How to verify

1. Run the migration, start the application, and register two users.
2. Log in as the first user and create tasks with different priorities and
   statuses.
3. Choose Sort by Priority and confirm the order is High, Medium, Low.
4. Log in as the second user and confirm the first user's tasks are not shown.
5. Open `/Tasks/{id}/edit` with another user's task id and confirm it returns
   "Task not found".
6. Register the same email twice and confirm the message appears.
7. Register with two different passwords and confirm "Passwords do not match."
8. Click View on a task and confirm the details page, then Edit and Back.
9. Click Delete and confirm the dialog appears. Cancel keeps the task and
   Delete Task removes it.
10. Log out and log in again (confirms CSRF tokens are accepted on every form).
11. Run `mvnw test`.

## Not included (planned)

Role-based visibility for project managers (the `role` column exists but does
not change what a user can see).

## Note

The changes were written without a Maven build available. Build and run the
tests locally before merging.
