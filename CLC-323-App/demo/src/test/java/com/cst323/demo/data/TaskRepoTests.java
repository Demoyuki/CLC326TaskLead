package com.cst323.demo.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.cst323.demo.data.entity.TaskEntity;
import com.cst323.demo.data.entity.UserEntity;

/**
 * Data layer tests (Technical Design, Table 5). They run on an in-memory H2
 * database (see src/test/resources/application.properties), and each test is
 * rolled back when it finishes.
 */
@SpringBootTest
@Transactional
class TaskRepoTests {

    @Autowired
    private TaskRepo taskRepo;

    @Autowired
    private UserRepo userRepo;

    private UserEntity saveUser(String email) {
        UserEntity user = new UserEntity();
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail(email);
        user.setRole("USER");
        user.setPassword("hash");
        user.setCreatedAt(LocalDateTime.now());
        return userRepo.saveAndFlush(user);
    }

    private TaskEntity saveTask(UserEntity owner, String title, String priority, LocalDate due) {
        TaskEntity task = new TaskEntity();
        task.setUserId(owner.getId());
        task.setTitle(title);
        task.setFullName("Test User");
        task.setDescription("Description for " + title);
        task.setPriority(priority);
        task.setDueDate(due);
        task.setStatus("Not Started");
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        return taskRepo.saveAndFlush(task);
    }

    // TC-DB-01 Create task
    @Test
    void savesValidTask() {
        UserEntity user = saveUser("a@test.com");
        TaskEntity saved = saveTask(user, "Write plan", "High", LocalDate.of(2026, 11, 30));

        assertTrue(saved.getId() > 0);
        assertEquals("Not Started", saved.getStatus());
        assertEquals(user.getId(), saved.getUserId());
    }

    // TC-DB-02 Edit task
    @Test
    void updatesTaskTitleWithoutAddingRow() {
        UserEntity user = saveUser("a@test.com");
        TaskEntity task = saveTask(user, "Old title", "Low", LocalDate.of(2026, 12, 1));

        TaskEntity loaded = taskRepo.findByIdAndUserId(task.getId(), user.getId()).orElseThrow();
        loaded.setTitle("New title");
        loaded.setStatus("In Progress");
        taskRepo.saveAndFlush(loaded);

        TaskEntity reloaded = taskRepo.findById(task.getId()).orElseThrow();
        assertEquals("New title", reloaded.getTitle());
        assertEquals("In Progress", reloaded.getStatus());
        assertEquals(1, taskRepo.count());
    }

    // TC-DB-03 Delete task
    @Test
    void deletesTask() {
        UserEntity user = saveUser("a@test.com");
        TaskEntity task = saveTask(user, "Delete me", "Low", LocalDate.of(2026, 12, 1));

        taskRepo.delete(task);
        taskRepo.flush();

        assertTrue(taskRepo.findById(task.getId()).isEmpty());
        assertEquals(0, taskRepo.count());
    }

    // TC-DB-05 View task list: only this user's tasks, earliest due date first
    @Test
    void listsOwnTasksInDueDateOrder() {
        UserEntity user = saveUser("a@test.com");
        UserEntity other = saveUser("b@test.com");
        saveTask(user, "Third", "Low", LocalDate.of(2026, 12, 20));
        saveTask(user, "First", "Low", LocalDate.of(2026, 12, 1));
        saveTask(user, "Second", "Low", LocalDate.of(2026, 12, 10));
        saveTask(other, "Not mine", "High", LocalDate.of(2026, 11, 1));

        List<TaskEntity> tasks = taskRepo.findByUserIdOrderByDueDateAsc(user.getId());

        assertEquals(3, tasks.size());
        assertEquals("First", tasks.get(0).getTitle());
        assertEquals("Second", tasks.get(1).getTitle());
        assertEquals("Third", tasks.get(2).getTitle());
    }

    // TC-DB-06 Sort by priority: High, Medium, Low
    @Test
    void sortsByPriorityHighMediumLow() {
        UserEntity user = saveUser("a@test.com");
        saveTask(user, "Low task", "Low", LocalDate.of(2026, 12, 1));
        saveTask(user, "High task", "High", LocalDate.of(2026, 12, 5));
        saveTask(user, "Medium task", "Medium", LocalDate.of(2026, 12, 3));

        List<TaskEntity> tasks = taskRepo.findByUserIdOrderByPriority(user.getId());

        assertEquals("High", tasks.get(0).getPriority());
        assertEquals("Medium", tasks.get(1).getPriority());
        assertEquals("Low", tasks.get(2).getPriority());
    }

    // TC-DB-07 Task ownership
    @Test
    void otherUserCannotFindTask() {
        UserEntity owner = saveUser("a@test.com");
        UserEntity other = saveUser("b@test.com");
        TaskEntity task = saveTask(owner, "Private", "High", LocalDate.of(2026, 12, 1));

        assertTrue(taskRepo.findByIdAndUserId(task.getId(), owner.getId()).isPresent());
        assertTrue(taskRepo.findByIdAndUserId(task.getId(), other.getId()).isEmpty());
    }

    // TC-DB-08 Register: duplicate email is refused by the unique constraint
    @Test
    void duplicateEmailIsRejected() {
        saveUser("same@test.com");

        assertThrows(DataIntegrityViolationException.class, () -> saveUser("same@test.com"));
    }

    // TC-DB-09 Log in: lookups by email
    @Test
    void findsUserByEmail() {
        saveUser("a@test.com");

        assertEquals("a@test.com", userRepo.findByEmail("a@test.com").getEmail());
        assertNull(userRepo.findByEmail("nobody@test.com"));
        assertTrue(userRepo.existsByEmail("a@test.com"));
        assertFalse(userRepo.existsByEmail("nobody@test.com"));
    }

    // TC-DB-10 Password hashing: stored value is a BCrypt hash
    @Test
    void storedPasswordIsBcryptHash() {
        String typed = "Secret123";
        UserEntity user = new UserEntity();
        user.setFirstName("Hash");
        user.setLastName("Test");
        user.setEmail("hash@test.com");
        user.setRole("USER");
        user.setPassword(new BCryptPasswordEncoder().encode(typed));
        user.setCreatedAt(LocalDateTime.now());
        userRepo.saveAndFlush(user);

        String stored = userRepo.findByEmail("hash@test.com").getPassword();
        assertFalse(stored.equals(typed));
        assertTrue(stored.startsWith("$2"));
    }
}
