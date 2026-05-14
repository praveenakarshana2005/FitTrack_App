package util;

import models.Workout;
import models.Progress;
import models.Goal;

import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FileHandler {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Export workouts to CSV
    public static void exportWorkouts(List<Workout> workouts, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("ID,Exercise,Category,Duration (min),Calories,Date,User ID");
            writer.newLine();

            for (Workout w : workouts) {
                writer.write(String.format("%d,%s,%s,%d,%d,%s,%d",
                        w.getId(),
                        w.getExercise(),
                        w.getCategory(),
                        w.getDuration(),
                        w.getCalories(),
                        w.getDate().format(formatter),
                        w.getUserId()));
                writer.newLine();
            }

            System.out.println("✅ Workouts exported to " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Export progress to CSV
    public static void exportProgress(List<Progress> progressList, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("ID,Weight,BodyFat,Date,User ID");
            writer.newLine();

            for (Progress p : progressList) {
                writer.write(String.format("%d,%.2f,%.2f,%s,%d",
                        p.getId(),
                        p.getWeight(),
                        p.getBodyFat(),
                        p.getDate().format(formatter),
                        p.getUserId()));
                writer.newLine();
            }

            System.out.println("✅ Progress exported to " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Export goals to CSV
    public static void exportGoals(List<Goal> goals, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("ID,Description,Target Date,Achieved,User ID");
            writer.newLine();

            for (Goal g : goals) {
                writer.write(String.format("%d,%s,%s,%b,%d",
                        g.getId(),
                        g.getDescription(),
                        g.getTargetDate().format(formatter),
                        g.isAchieved(),
                        g.getUserId()));
                writer.newLine();
            }

            System.out.println("✅ Goals exported to " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Read a file line by line (optional utility)
    public static void readFile(String filePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
