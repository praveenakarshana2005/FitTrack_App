package controller;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import util.DBConnection;
import util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class ProgressController {

    @FXML private DatePicker dpDate;
    @FXML private TextField txtWeight;
    @FXML private TextField txtBodyFat;
    @FXML private Label lblMessage;
    @FXML private LineChart<String, Number> lineChart;

    private int userId;

    // Set the current user ID from the main dashboard or login
    public void setUserId(int id) {
        this.userId = id;
        dpDate.setValue(LocalDate.now());
        loadProgressChart();
    }

    // Save progress to database
    @FXML
    void saveProgress() {
        // Validate weight
        if (!ValidationUtil.isPositiveNumber(txtWeight.getText())) {
            lblMessage.setText("Enter valid weight.");
            return;
        }
        double weight = Double.parseDouble(txtWeight.getText());

        // Validate body fat (optional)
        double bodyfat = 0;
        if (ValidationUtil.isPositiveNumber(txtBodyFat.getText()))
            bodyfat = Double.parseDouble(txtBodyFat.getText());

        LocalDate date = dpDate.getValue();

        // Insert into DB
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO progress(weight, bodyfat, date, user_id) VALUES(?, ?, ?, ?)")) {

            ps.setDouble(1, weight);
            ps.setDouble(2, bodyfat);
            ps.setString(3, date.toString());
            ps.setInt(4, userId);
            ps.executeUpdate();

            lblMessage.setText("✅ Progress saved.");
            txtWeight.clear();
            txtBodyFat.clear();
            dpDate.setValue(LocalDate.now());

            // Refresh chart
            loadProgressChart();

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("❌ Error saving progress.");
        }
    }

    // Load the progress chart
    private void loadProgressChart() {
        lineChart.getData().clear();
        XYChart.Series<String, Number> weightSeries = new XYChart.Series<>();
        XYChart.Series<String, Number> bodyFatSeries = new XYChart.Series<>();
        weightSeries.setName("Weight");
        bodyFatSeries.setName("Body Fat %");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT date, weight, bodyfat FROM progress WHERE user_id=? ORDER BY date")) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String dateStr = rs.getString("date");
                    double weight = rs.getDouble("weight");
                    double bodyFat = rs.getDouble("bodyfat");

                    weightSeries.getData().add(new XYChart.Data<>(dateStr, weight));
                    bodyFatSeries.getData().add(new XYChart.Data<>(dateStr, bodyFat));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        lineChart.getData().addAll(weightSeries, bodyFatSeries);
    }
}
