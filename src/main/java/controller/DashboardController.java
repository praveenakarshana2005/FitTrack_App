package controller;

import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardController {

    @FXML private Label lblWelcome;
    @FXML private BarChart<String, Number> workoutChart;
    @FXML private Label lblBMI;
    @FXML private Button btnAddWorkout;

    private int currentUserId;

    public void setCurrentUserId(int id) {
        this.currentUserId = id;
        loadUserData();
        loadChart();
    }

    // Load user info and BMI
    private void loadUserData() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT username, weight, height FROM users WHERE id=?")) {

            ps.setInt(1, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String username = rs.getString("username");
                    double weight = rs.getDouble("weight");
                    double height = rs.getDouble("height");

                    lblWelcome.setText("Welcome, " + username + "!");
                    double bmi = (height > 0) ? weight / Math.pow(height / 100.0, 2) : 0;
                    lblBMI.setText(String.format("BMI: %.1f (W: %.1f kg, H: %.1f cm)", bmi, weight, height));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Load calories chart for last 7 days
    private void loadChart() {
        workoutChart.getData().clear();

        // Initialize last 7 days map
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            map.put(d.toString(), 0);
        }

        // Fetch data from MySQL
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT date, SUM(calories) AS total " +
                             "FROM workouts " +
                             "WHERE user_id=? AND date >= CURDATE() - INTERVAL 6 DAY " +
                             "GROUP BY date")) {

            ps.setInt(1, currentUserId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String date = rs.getString("date");
                    int total = rs.getInt("total");
                    if (date != null) map.put(date, total);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Add data to chart
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Calories (Last 7 Days)");

        map.forEach((date, total) -> {
            String displayDate = (date != null && date.length() >= 5) ? date.substring(5) : date;
            series.getData().add(new XYChart.Data<>(displayDate, total));
        });

        workoutChart.getData().add(series);
    }

    // Open Add Workout window
    @FXML
    void openAddWorkout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/addWorkout.fxml"));
            Parent root = loader.load();
            WorkoutController wc = loader.getController();
            wc.setUserId(currentUserId);

            Stage stage = new Stage();
            stage.setTitle("Add Workout");
            stage.setScene(new Scene(root));
            stage.initOwner(lblWelcome.getScene().getWindow());
            stage.showAndWait();

            // Refresh chart after adding
            loadChart();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Open Progress window
    @FXML
    void openProgress() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/progress.fxml"));
            Parent root = loader.load();
            ProgressController pc = loader.getController();
            pc.setUserId(currentUserId);

            Stage stage = new Stage();
            stage.setTitle("Progress");
            stage.setScene(new Scene(root));
            stage.initOwner(lblWelcome.getScene().getWindow());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Open Goals window
    @FXML
    void openGoals() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/goals.fxml"));
            Parent root = loader.load();
            GoalController gc = loader.getController();
            gc.setUserId(currentUserId);

            Stage stage = new Stage();
            stage.setTitle("Goals");
            stage.setScene(new Scene(root));
            stage.initOwner(lblWelcome.getScene().getWindow());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
