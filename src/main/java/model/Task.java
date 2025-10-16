package model;

public class Task {
    private Integer taskId;
    private String taskName;

    public Task(Integer taskId, String taskName) {
        this.taskId = validateInteger(taskId);
        this.taskName = validateString(taskName);
    }

    public Integer validateInteger(Integer taskId) throws RuntimeException {
        if (taskId == null) {
            throw new RuntimeException();
        } else {
            return taskId;
        }
    }

    public String validateString(String taskName) throws RuntimeException {
        if (taskName.isEmpty()) {
            throw new RuntimeException();
        } else  {
            return taskName;
        }
    }

    public Integer getTaskId() {
        return taskId;
    }

    public String getTaskName() {
        return taskName;
    }

}
