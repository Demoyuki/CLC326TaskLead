package com.cst323.demo.business;

import com.cst323.demo.data.entity.TaskEntity;
import com.cst323.demo.model.TaskModel;
import org.springframework.scheduling.config.Task;

import java.util.List;

public interface TaskServiceInterface {
    // sort = "priority" for High-Medium-Low order, anything else for due date order
    public List<TaskModel> showAll(String sort);
    public void createTask(TaskModel task);
    TaskModel getTask(long id);
    void updateTask(long id, TaskModel task);
    void deleteTask(long id);
}
