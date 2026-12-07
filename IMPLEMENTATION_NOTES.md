# Task Lead implementation updates

This revision addresses the reported password, login, task persistence, project-manager visibility, and task sorting issues.

## Changes

- Registration passwords now require 8 to 32 characters on both the server and the registration form.
- Registration validates email format and permitted role values, normalizes email addresses, and continues to store BCrypt hashes.
- Failed sign-ins return to the login page with one generic “Check your email address and password” message. Email lookups are normalized to lowercase.
- Task form validation rejects blank titles, descriptions, and assignee names, and enforces the 100-character title limit and allowed priority/status values.
- Project managers (`PROJECT_MANAGER`) see all tasks and can open task details. Team members continue to see only their own tasks. Edit and delete remain limited to the task owner.
- Task lists now support sorting by due date and priority in both ascending and descending order. The first click selects ascending order, while clicking the active sorting option again toggles to descending order.
- Sorting buttons now visually indicate the active option with an arrow showing the current sorting direction.
- Both project managers and team members use the same sorting logic. Priority sorting follows High, Medium, and Low, while due date sorting follows chronological order.
- The local JDBC URL defaults to port 8889 to match the phpMyAdmin server shown in the supplied screenshot. The database password remains environment-configured.

## Database update

Run `task_lead_accuracy_and_manager.sql` once in phpMyAdmin against `clc323_task_manager` if the existing `Task.title` column is still shorter than 100 characters. This script only changes the title column width; it does not delete task data.