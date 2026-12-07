
package com.cst323.demo.business;

import com.cst323.demo.model.TaskModel;
import java.util.List;

public interface TaskServiceInterface {

    List<TaskModel> showAll(String sort, String direction);

    void createTask(TaskModel task);

    TaskModel getTask(long id);

    TaskModel getTaskForViewing(long id);

    boolean canEditTask(long taskId);

    void updateTask(long id, TaskModel task);

    void deleteTask(long id);
}
