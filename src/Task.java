import java.time.LocalDate;

public class Task {
    private int id;
    private String description;
    private String status;
    private LocalDate createdAt;
    private LocalDate updatedAt;

    public Task() {

    }

    public Task(int id, String description) {
        this.id = id;
        this.description = description;
        this.status = "todo";
        this.createdAt = LocalDate.now();
        this.updatedAt = LocalDate.now();
    }

    public int getId() {
        return this.id;
    }

    public String getDescription() {
        return this.description;
    }

    public LocalDate getCreatedAt() {
        return this.createdAt;
    }

    public LocalDate getUpdatedAt() {
        return this.updatedAt;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUpdatedAt(LocalDate updatedDate) {
        this.updatedAt = updatedDate;
    }

    public static Task toTask(String taskString) {
        Task task = new Task();
        String[] taskArr = taskString.replace("{", "").replace("}", "").split(",");
        for (int i = 0; i < taskArr.length; i++) {
            if (taskArr[i].split(":")[0].contains("id")) {
                task.id = Integer.valueOf(taskArr[i].split(":")[1].trim());
            } else if (taskArr[i].split(":")[0].contains("description")) {
                task.description = taskArr[i].split(":")[1].replace("\"", "").trim();
            } else if (taskArr[i].split(":")[0].contains("status")) {
                task.status = taskArr[i].split(":")[1].replace("\"", "").trim();
            } else if (taskArr[i].split(":")[0].contains("createdAt")) {
                task.createdAt = LocalDate.parse(taskArr[i].split(":")[1].replace("\"", "").trim());
            } else if (taskArr[i].split(":")[0].contains("updatedAt")) {
                task.updatedAt = LocalDate.parse(taskArr[i].split(":")[1].replace("\"", "").trim());
            }
        }
        return task;
    }

    public String toString() {
        return "{\n" +
                "\"id\": " + this.id + ",\n" +
                "\"description\": \"" + this.description + "\",\n" +
                "\"status\": \"" + this.status + "\",\n" +
                "\"createdAt\": \"" + this.createdAt + "\",\n" +
                "\"updatedAt\": \"" + this.updatedAt + "\"\n" +
                "}";
    }
}