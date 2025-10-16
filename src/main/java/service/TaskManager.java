package service;

import model.Task;
import util.GenId;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskManager {
    ArrayList<Task> taskList;

    public TaskManager() {
        taskList = new ArrayList<>();
    }

    public List<Task> getTaskList() {
        return taskList;
    }

    public Integer addTask(String taskName) {
        Integer taskId = GenId.setTaskId();
        taskList.add(new Task(taskId,taskName));
        return taskId;
    }

    public void removeTask(Integer taskId) {
        Task taskToDel = getTask(taskId);
        taskList.remove(taskToDel);
    }

    public Task updateTask(Task task) {
        Task oldTask = getTask(task.getTaskId());
        taskList.set(taskList.indexOf(oldTask), task);
        return taskList.get(taskList.indexOf(task));
    }

    public Task getTask(Integer taskId) {
        Optional<Task> t = taskList.stream()
                .filter(task -> task.getTaskId().equals(taskId))
                .findFirst();
        return t.get();
    }

}
