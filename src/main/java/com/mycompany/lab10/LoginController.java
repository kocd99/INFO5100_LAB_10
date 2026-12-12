/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.lab10;

import model.*;
import java.net.URL;
import java.util.ResourceBundle;
import connector.DatabaseConnector;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Button;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.sql.*;
import javafx.scene.control.Alert;

/**
 * Login FXML Controller class
 *
 * @author daghankoc
 */
public class LoginController implements Initializable {

    @FXML
    private TextField username;

    @FXML
    private PasswordField password;

    @FXML
    private Button loginButton;


    @FXML
    private void handleLogin() {

        String username = this.username.getText();
        String password = this.password.getText();

        //validation
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }

        try {
            User user = login(username, password);
            if (user != null) {
                System.out.println(user.getFullName());
                System.out.println(user.getRole());
                loadDashboard(user);
            } else {
                System.out.println("error signing in");
                showError("error signing in");
            }
        } catch (SQLException e) {
            System.out.println("Database connection error:" + e.getMessage());
            showError("Error Signing in");
        }
    }

    public User login(String username, String password) throws SQLException {

        //login sql
        String sql = "SELECT * FROM users WHERE username = ? AND password = BINARY ?";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill sql
            ps.setString(1, username);
            ps.setString(2, password);

            //exec sql
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int id = rs.getInt("user_id");
                String name = rs.getString("full_name");
                String dbUsername = rs.getString("username");
                String role = rs.getString("role");
                int unitId = rs.getInt("unit_id");

                switch (role) {

                    case "SUPER":
                        return new Super(id, name, dbUsername);

                    case "ADMIN":
                        return new Admin(id, name, dbUsername);

                    case "OWNER":
                    case "TENANT":

                        Unit unit = UnitsController.loadUnits(unitId).get(unitId);

                        if (unit == null) {
                            throw new SQLException("Unit not found.");
                        }

                        if (role.equals("OWNER")) {
                            Owner owner = unit.getOwner();
                            if (owner != null && owner.getId() == id) {
                                return owner;
                            }
                        } else {
                            for (Tenant tenant : unit.getTenants()) {
                                if (tenant.getId() == id) {
                                    return tenant;
                                }
                            }
                        }

                        return null;

                    default:
                        return null;
                }
            }
        }

        return null;
    }
    
    private void loadDashboard(User user) {
        try {
            
            //load the dashboard screen
            FXMLLoader loader = new FXMLLoader( App.class.getResource("Dashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setUser(user);

            Stage stage = (Stage) loginButton.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setMinWidth(1000);
            stage.setMinHeight(650);

            stage.setWidth(1100);
            stage.setHeight(750);
            stage.setTitle("Condo Management - Dashboard");
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            showError("Unable to load dashboard");
        }
    }


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
    }
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
