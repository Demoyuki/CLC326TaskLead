package com.cst323.demo.business;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cst323.demo.data.TaskRepo;
import com.cst323.demo.data.UserRepo;
import com.cst323.demo.data.entity.TaskEntity;
import com.cst323.demo.data.entity.UserEntity;
import com.cst323.demo.model.TaskModel;

@Service
public class TaskService implements TaskServiceInterface {

    private static final String DEFAULT_STATUS = "Not Started";

    @Autowired
    private TaskRepo repo;

    @Autowired
    private UserRepo userRepo;

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    /**
     * The id of the signed-in user. Spring Security stores the email as the
     * user name, so the account is found by email. The id always comes from
     * the login session, never from the page address or from form fields.
     */
    private long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not signed in");
        }
        UserEntity user = userRepo.findByEmail(auth.getName());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found");
        }
        return user.getId();
    }

    /** Finds a task only if it belongs to the signed-in user. */
    private TaskEntity findOwnedTask(long id) {
        return repo.findByIdAndUserId(id, currentUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found"));
    }

    private TaskModel toModel(TaskEntity entity) {
        TaskModel model = new TaskModel();
        model.setId(entity.getId());
        model.setTitle(entity.getTitle());
        model.setFullName(entity.getFullName());
        model.setDescription(entity.getDescription());
        model.setPriority(entity.getPriority());
        model.setDueDate(entity.getDueDate());
        model.setStatus(entity.getStatus());
        return model;
    }

    @Override
    public List<TaskModel> showAll(String sort) {
        log.info("Entering showAll method");

        long userId = currentUserId();
        List<TaskEntity> tasks = "priority".equalsIgnoreCase(sort)
                ? repo.findByUserIdOrderByPriority(userId)
                : repo.findByUserIdOrderByDueDateAsc(userId);

        List<TaskModel> displayList = new ArrayList<>();
        tasks.forEach(item -> displayList.add(toModel(item)));

        log.info("Exiting showAll method");
        return displayList;
    }

    @Override
    public void createTask(TaskModel task) {
        log.info("Entering createTask method");

        TaskEntity entity = new TaskEntity();

        entity.setUserId(currentUserId());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setDescription(task.getDescription());
        entity.setDueDate(task.getDueDate());
        entity.setFullName(task.getFullName());
        entity.setPriority(task.getPriority());
        entity.setStatus(task.getStatus() != null ? task.getStatus() : DEFAULT_STATUS);
        entity.setTitle(task.getTitle());

        repo.save(entity);

        log.info("Exiting createTask method");
    }

    @Override
    public TaskModel getTask(long id) {
        log.info("Entering getTask for id={}", id);

        TaskEntity entity = findOwnedTask(id);

        log.info("Exiting getTask for id={}", id);
        return toModel(entity);
    }

    @Override
    public void updateTask(long id, TaskModel task) {
        log.info("Entering updateTask for id={}", id);

        TaskEntity entity = findOwnedTask(id);

        entity.setTitle(task.getTitle());
        entity.setDescription(task.getDescription());
        entity.setFullName(task.getFullName());
        entity.setPriority(task.getPriority());
        entity.setDueDate(task.getDueDate());
        entity.setStatus(task.getStatus() != null ? task.getStatus() : entity.getStatus());
        entity.setUpdatedAt(LocalDateTime.now());

        repo.save(entity);

        log.info("Exiting updateTask for id={}", id);
    }

    @Override
    public void deleteTask(long id) {
        log.info("Entering deleteTask for id={}", id);

        TaskEntity entity = findOwnedTask(id);
        repo.delete(entity);

        log.info("Exiting deleteTask for id={}", id);
    }
}
