package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class GoalController {

    @FXML private TextField txtDescription;
    @FXML private DatePicker dpTarget;
    @FXML private ListView<String> lvGoals;
    @FXML private Label lblMessage;

    private int userId;

    public void setUserId(int id) {
        this.userId = id;
        loadGoals();
    }

    @FXML
    void addGoal() {
        String desc = txtDescription.getText().trim();
        LocalDate date = dpTarget.getValue();
        if (desc.isEmpty() || date == null) {
            lblMessage.setText("Enter goal and date");
            return;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO goals(description,target_date,achieved,user_id) VALUES(?,?,0,?)")) {
            ps.setString(1, desc);
            ps.setString(2, date.toString());
            ps.setInt(3, userId);
            ps.executeUpdate();
            lblMessage.setText("Goal added.");
            loadGoals();
        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Error adding goal.");
        }
    }

    @FXML
    void markAchieved() {
        String sel = lvGoals.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        // format stored: id|desc|date|achieved
        if (!sel.contains("|")) return;
        int id = Integer.parseInt(sel.split("\\|")[0]);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE goals SET achieved=1 WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadGoals();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadGoals() {
        ObservableList<String> items = FXCollections.observableArrayList();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id,description,target_date,achieved FROM goals WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String desc = rs.getString("description");
                    String date = rs.getString("target_date");
                    boolean achieved = rs.getInt("achieved") == 1;
                    items.add(String.format("%d|%s|%s|%s", id, desc, date, achieved ? "DONE" : "PENDING"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        lvGoals.setItems(items);
    }
}
