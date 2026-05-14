
package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import util.DBConnection;
import util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMessage;

    @FXML
    void login(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Enter username & password");
            return;
        }

        if (!ValidationUtil.isValidUsername(username) || !ValidationUtil.isValidPassword(password)) {
            lblMessage.setText("Invalid username or password format");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id FROM users WHERE LOWER(username)=LOWER(?) AND password=?")) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("id");

                    // Load Dashboard and pass userId
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
                    Parent root = loader.load();
                    DashboardController dashboardController = loader.getController();
                    dashboardController.setCurrentUserId(userId);

                    Stage stage = (Stage) txtUsername.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle("FitTrack Dashboard");

                } else {
                    lblMessage.setText("Invalid credentials");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Error during login");
        }
    }

    @FXML
    void register(ActionEvent event) {
        TextInputDialog td = new TextInputDialog();
        td.setTitle("Register");
        td.setHeaderText("Create new user - format: username,password,weight(cm),height(cm)");
        td.setContentText("Enter: username,password,weight,height");

        td.showAndWait().ifPresent(input -> {
            String[] parts = input.split(",");
            if (parts.length < 4) {
                lblMessage.setText("Invalid format");
                return;
            }

            String newUser = parts[0].trim();
            String newPass = parts[1].trim();
            double weight, height;

            try {
                weight = Double.parseDouble(parts[2].trim());
                height = Double.parseDouble(parts[3].trim());
            } catch (NumberFormatException e) {
                lblMessage.setText("Weight and height must be numbers");
                return;
            }

            if (!ValidationUtil.isValidUsername(newUser) || !ValidationUtil.isValidPassword(newPass)) {
                lblMessage.setText("Invalid username or password format");
                return;
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO users(username, password, weight, height) VALUES (?, ?, ?, ?)")) {

                ps.setString(1, newUser);
                ps.setString(2, newPass);
                ps.setDouble(3, weight);
                ps.setDouble(4, height);
                ps.executeUpdate();

                lblMessage.setText("Registered successfully! You can now login.");

            } catch (Exception e) {
                e.printStackTrace();
                lblMessage.setText("Registration failed. Username may already exist.");
            }
        });
    }
}
