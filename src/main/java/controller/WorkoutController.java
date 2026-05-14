package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import models.Workout;
import util.DBConnection;
import util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class WorkoutController {

    @FXML private TextField txtExercise;
    @FXML private TextField txtCategory;
    @FXML private TextField txtDuration;
    @FXML private TextField txtCalories;
    @FXML private DatePicker datePicker;
    @FXML private Label lblMessage;

    private int userId;

    public void setUserId(int id) {
        this.userId = id;
        datePicker.setValue(LocalDate.now());
    }

    @FXML
    void save() {
        String ex = txtExercise.getText().trim();
        String cat = txtCategory.getText().trim();
        String dur = txtDuration.getText().trim();
        String cal = txtCalories.getText().trim();
        LocalDate d = datePicker.getValue();

        if (!ValidationUtil.isNotEmpty(ex) || !ValidationUtil.isPositiveNumber(dur) || !ValidationUtil.isPositiveNumber(cal) || d == null) {
            lblMessage.setText("Please enter valid values.");
            return;
        }

        int duration = Integer.parseInt(dur);
        int calories = Integer.parseInt(cal);
        Workout w = new Workout(ex, cat, duration, calories, d, userId);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO workouts(exercise,category,duration,calories,date,user_id) VALUES(?,?,?,?,?,?)")) {
            ps.setString(1, w.getExercise());
            ps.setString(2, w.getCategory());
            ps.setInt(3, w.getDuration());
            ps.setInt(4, w.getCalories());
            ps.setString(5, w.getDate().toString());
            ps.setInt(6, w.getUserId());
            ps.executeUpdate();
            lblMessage.setText("Saved.");
            clearForm();
        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Error saving workout.");
        }
    }

    private void clearForm() {
        txtExercise.clear();
        txtCategory.clear();
        txtDuration.clear();
        txtCalories.clear();
        datePicker.setValue(LocalDate.now());
    }

    @FXML
    void cancel() {
        // close window
        txtExercise.getScene().getWindow().hide();
    }
}
