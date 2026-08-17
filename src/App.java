import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class App {
    private final static String FILE_PATH = "/Users/macbookpro/BEUGRE/JAVA/formation/task-tracker/resources/tasks.txt";
    private final static String FILE_ID_PATH = "/Users/macbookpro/BEUGRE/JAVA/formation/task-tracker/resources/tasks_id.txt";

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.print("task-cli: ");
        mapAcction(scanner.nextLine());
        scanner.close();
    }

    public static void add(String action) {
        int lastId = (readFile(FILE_ID_PATH) == null) || (readFile(FILE_ID_PATH).equals("")) ? 0
                : Integer.valueOf(readFile(FILE_ID_PATH));
        Task task = new Task(lastId + 1, action.split("\"")[1]);
        try {
            saveInFile(new String[] { FILE_PATH, FILE_ID_PATH }, task, lastId + 1);
            System.out.println("Task added successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void update(String action) {
        String[] actionArr = action.split("\"");
        int taskIdToUpdate = Integer.valueOf(actionArr[0].split(" ")[1]);
        String newTask = actionArr[1];
        String[] tasksTextArr = readFile(FILE_PATH).split("},");
        String[] taskAndPosition = getTaskAndPositonInFile(tasksTextArr, taskIdToUpdate);
        Task task = Task.toTask(taskAndPosition[0]);
        task.setDescription(newTask);
        task.setUpdatedAt(LocalDate.now());
        tasksTextArr[Integer.valueOf(taskAndPosition[1])] = "\n" + task.toString();
        updateFile(FILE_PATH, String.join(",", tasksTextArr));
        System.out.println("Task updated successfully");
    }

    public static void delete(String action) {
        String[] actionArr = action.split(" ");
        int taskIdToDelete = Integer.valueOf(actionArr[1]);
        String[] tasksTextArr = readFile(FILE_PATH).split("},");
        String[] taskAndPosition = getTaskAndPositonInFile(tasksTextArr, taskIdToDelete);
        ArrayList<String> tasksTextArrList = new ArrayList<>(Arrays.asList(tasksTextArr));
        tasksTextArrList.remove(taskAndPosition[0]);
        updateFile(FILE_PATH, String.join(",", tasksTextArrList.toArray(new String[0])));
        System.out.println("Task deleted successfully");
    }

    public static void changeTaskStatus(String action, String status) {
        String[] actionArr = action.split(" ");
        int taskIdToMarkInProgress = Integer.valueOf(actionArr[1].trim());
        String[] tasksTextArr = readFile(FILE_PATH).split("},");
        String[] taskAndPosition = getTaskAndPositonInFile(tasksTextArr, taskIdToMarkInProgress);
        Task task = Task.toTask(taskAndPosition[0]);
        task.setStatus(status);
        task.setUpdatedAt(LocalDate.now());
        tasksTextArr[Integer.valueOf(taskAndPosition[1])] = "\n" + task.toString();
        updateFile(FILE_PATH, String.join(",", tasksTextArr));
        System.out.println("Task marked as " + status + " successfully");
    }

    public static void list(String action) {
        String status = action.split(" ").length == 2 ? action.split(" ")[1].trim() : null;
        String[] tasksTextArr = readFile(FILE_PATH).split("},");
        if (status == null)
            System.out.println(String.join(",", tasksTextArr));
        else {
            ArrayList<String> tasksTextFilterArr = new ArrayList<String>();
            for (int i = 0; i < tasksTextArr.length; i++) {
                if (i < tasksTextArr.length - 1)
                    tasksTextArr[i] = tasksTextArr[i] + "}";
                else if (i == tasksTextArr.length - 1)
                    tasksTextArr[i] = tasksTextArr[i];
                String[] line = tasksTextArr[i].split(",");
                for (int j = 0; j < line.length; j++) {
                    if (line[j].contains("status") && line[j].split(":")[1].trim().contains(status)) {
                        tasksTextFilterArr.add(tasksTextArr[i]);
                    }
                }
            }
            System.out.println(String.join(",", tasksTextFilterArr.toArray(new String[0])));
        }
    }

    public static void saveInFile(String[] filesPath, Task task, int id) {
        for (int i = 0; i < filesPath.length; i++) {
            checkFile(filesPath[i]);
            Path path = Path.of(filesPath[i]);
            try {
                if (i == 0)
                    Files.writeString(path, ",\n" + task.toString(), StandardOpenOption.APPEND);
                else if (i == 1)
                    Files.writeString(path, String.valueOf(id));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void updateFile(String filePath, String content) {
        Path path = Path.of(filePath);
        try {
            Files.writeString(path, content, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String readFile(String filePath) {
        checkFile(filePath);
        Path path = Path.of(filePath);
        try {
            return Files.readString(path);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String[] getTaskAndPositonInFile(String[] tasksTextArr, int taskId) {
        String task = null;
        int taskPosition = 0;
        for (int i = 0; i < tasksTextArr.length; i++) {
            if (i < tasksTextArr.length - 1)
                tasksTextArr[i] = tasksTextArr[i] + "}";
            else if (i == tasksTextArr.length - 1)
                tasksTextArr[i] = tasksTextArr[i];
            if (task == null) {
                String[] line = tasksTextArr[i].split(",");
                for (int j = 0; j < line.length; j++) {
                    if (line[j].contains("id"))
                        if (Integer.valueOf(line[j].split(":")[1].trim()) == taskId) {
                            task = tasksTextArr[i];
                            taskPosition = i;
                            break;
                        }
                }
            }
        }
        return new String[] { task, String.valueOf(taskPosition) };
    }

    public static void checkFile(String path) {
        File file = new File(path);
        try {
            if (!file.exists())
                file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void mapAcction(String action) {
        if (action.contains("add")) {
            add(action);
        } else if (action.contains("update")) {
            update(action);
        } else if (action.contains("delete")) {
            delete(action);
        } else if (action.contains("mark-in-progress")) {
            changeTaskStatus(action, "in-progress");
        } else if (action.contains("mark-done")) {
            changeTaskStatus(action, "done");
        } else if (action.contains("list")) {
            list(action);
        }
    }
}