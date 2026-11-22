-- Task Lead migration: adds progress status and task ownership.
-- Run ONCE on the clc323_task_manager database (local, test, and deployed)
-- after clc323_task_manager.sql and before starting the updated application.
-- Requires the starting admin account (user_id 1) from clc323_task_manager.sql.
-- Test it on a copy of your database first.

USE clc323_task_manager;

-- 1. New columns. user_id starts as NULL so existing rows can be filled in.
ALTER TABLE `Task`
  ADD COLUMN `user_id` bigint NULL AFTER `task_id`,
  ADD COLUMN `status` varchar(15) NOT NULL DEFAULT 'Not Started' AFTER `due_date`;

-- 2. Existing tasks have no owner: give them to the admin user (user_id 1).
UPDATE `Task` SET `user_id` = 1 WHERE `user_id` IS NULL;

-- 3. Title becomes required and longer (was varchar(20), nullable).
UPDATE `Task` SET `title` = 'Untitled' WHERE `title` IS NULL;

-- 4. Lock in the new rules.
ALTER TABLE `Task`
  MODIFY `user_id` bigint NOT NULL,
  MODIFY `title` varchar(100) NOT NULL,
  ADD INDEX `idx_task_user` (`user_id`),
  ADD CONSTRAINT `fk_task_user` FOREIGN KEY (`user_id`)
      REFERENCES `Users` (`user_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `ck_task_status`
      CHECK (`status` IN ('Not Started', 'In Progress', 'Completed'));
