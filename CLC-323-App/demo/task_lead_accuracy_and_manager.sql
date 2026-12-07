-- Run once against clc323_task_manager after task_lead_migration.sql.
-- This aligns the live schema with TaskModel and the technical design.
USE clc323_task_manager;
ALTER TABLE `Task` MODIFY COLUMN `title` varchar(100) NOT NULL;
