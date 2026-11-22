package com.cst323.demo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

/** TC-DB-04 Validation: a task form with missing or invalid values is rejected. */
class TaskModelValidationTests {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    private TaskModel validTask() {
        TaskModel task = new TaskModel();
        task.setTitle("Write plan");
        task.setDescription("Draft the test plan");
        task.setPriority("High");
        task.setFullName("Test User");
        task.setDueDate(LocalDate.of(2026, 11, 30));
        task.setStatus("In Progress");
        return task;
    }

    @Test
    void validTaskHasNoViolations() {
        assertTrue(validator.validate(validTask()).isEmpty());
    }

    @Test
    void newTaskDefaultsToNotStarted() {
        assertEquals("Not Started", new TaskModel().getStatus());
    }

    @Test
    void missingTitleIsRejected() {
        TaskModel task = validTask();
        task.setTitle(null);
        assertEquals(1, validator.validate(task).size());
    }

    @Test
    void missingDueDateIsRejected() {
        TaskModel task = validTask();
        task.setDueDate(null);
        assertEquals(1, validator.validate(task).size());
    }

    @Test
    void unknownPriorityIsRejected() {
        TaskModel task = validTask();
        task.setPriority("Urgent");
        Set<ConstraintViolation<TaskModel>> violations = validator.validate(task);
        assertEquals(1, violations.size());
    }

    @Test
    void unknownStatusIsRejected() {
        TaskModel task = validTask();
        task.setStatus("Done");
        assertEquals(1, validator.validate(task).size());
    }

    @Test
    void titleOver100CharactersIsRejected() {
        TaskModel task = validTask();
        task.setTitle("x".repeat(101));
        assertEquals(1, validator.validate(task).size());
    }
}
