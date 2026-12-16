/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lab10;

import connector.DatabaseConnector;
import model.*;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.LinkedHashMap;
import java.util.Map;
import java.sql.*;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

/**
 *
 * @author daghankoc
 */
public class UnitsController implements Initializable {

    @FXML
    private TableView<Unit> unitsTable;

    @FXML
    private TableColumn<Unit, Integer> unitIdCol;

    @FXML
    private TableColumn<Unit, String> unitNumberCol;

    @FXML
    private TableColumn<Unit, String> ownerCol;

    @FXML
    private TableColumn<Unit, Integer> tenantCountCol;

    @FXML
    private Label selectedUnitLabel;

    @FXML
    private TextArea residentsArea;

    @FXML
    private VBox ownerForm;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button addOwnerButton;
    
    @FXML
    private Button addSuperButton;

    private User user;

    //set the logged in user
    public void setUser(User user) {
        this.user = user;

        //only show the form to admins
        ownerForm.setVisible(user.isAdmin());
        ownerForm.setManaged(user.isAdmin());

        refresh();
    }
    
    

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        //setting the cols for the table
        unitIdCol.setCellValueFactory( new PropertyValueFactory<>("unitId"));
        unitNumberCol.setCellValueFactory( new PropertyValueFactory<>("unitNumber"));
        ownerCol.setCellValueFactory( new PropertyValueFactory<>("ownerName"));
        tenantCountCol.setCellValueFactory( new PropertyValueFactory<>("tenantCount"));

        //set the resident area uneditable
        residentsArea.setEditable(false);

        ownerForm.setVisible(false);
        ownerForm.setManaged(false);
        addOwnerButton.setDisable(true);

        //add a listener to run showResidents everytime an item is selected
        unitsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {

            showResidents(selected);

            //only enable if the selected unit has no owner
            addOwnerButton.setDisable(user == null || !user.isAdmin() || selected == null || selected.getOwner() != null);
        });
    }

    @FXML
    private void refresh() {

        //clear the current units data
        unitsTable.getItems().clear();
        residentsArea.clear();

        selectedUnitLabel.setText("Select a unit");

        //check if user is admin or super
        if (user == null || !(user.isAdmin() || user.isSuper())) {
            return;
        }

        
        try {
            //actual loading of the unit data
            unitsTable.getItems().setAll(loadUnits(null).values());
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    //load units
    static Map<Integer, Unit> loadUnits(Integer unitId) throws SQLException {

        Map<Integer, Unit> units = new LinkedHashMap<>();

        String sql = "SELECT u.unit_id, u.unit_number, usr.user_id, usr.full_name, usr.username, usr.role FROM units u LEFT JOIN users usr ON u.unit_id = usr.unit_id AND usr.role IN ('OWNER', 'TENANT') ";

        //add unit id if provided
        if (unitId != null) {
            sql += "WHERE u.unit_id = ? ";
        }

        sql += "ORDER BY u.unit_number, usr.user_id";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (unitId != null) {
                ps.setInt(1, unitId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int id = rs.getInt("unit_id");

                    Unit unit = units.get(id);

                    if (unit == null) {
                        unit = new Unit(id,rs.getString("unit_number"));
                        units.put(id, unit);
                    }

                    String role = rs.getString("role");

                    //populate the table accordingly
                    if ("OWNER".equals(role)) {

                        Owner owner = new Owner(rs.getInt("user_id"),rs.getString("full_name"),rs.getString("username"),unit);
                        unit.setOwner(owner);

                    } else if ("TENANT".equals(role)) {

                        Tenant tenant = new Tenant(rs.getInt("user_id"),rs.getString("full_name"),rs.getString("username"),unit);
                        unit.addTenant(tenant);
                    }
                }
            }
        }

        return units;
    }

    //show the residents of the selected unit
    private void showResidents(Unit unit) {

        //clear from the before if already chosen
        residentsArea.clear();

        if (unit == null) {
            selectedUnitLabel.setText("Select a unit");
            return;
        }

        //fill the resident detail
        selectedUnitLabel.setText("Residents - Unit " + unit.getUnitNumber());
        residentsArea.appendText("Owner: " + unit.getOwnerName() + "\n\n");
        residentsArea.appendText("Tenants:\n");

        if (unit.getTenants().isEmpty()) {
            residentsArea.appendText("No tenants.");
        } else {
            for (Tenant tenant : unit.getTenants()) {
                residentsArea.appendText(tenant.getFullName() + "\n");
            }
        }
    }

    //add owner to selected unit
    @FXML
    private void handleAddOwner() {

        //check if allowed
        if (user == null || !user.isAdmin()) {
            return;
        }

        Unit selected = unitsTable.getSelectionModel().getSelectedItem();

        //check selected unit
        if (selected == null) {
            showError("Please select a unit.");
            return;
        }

        if (selected.getOwner() != null) {
            showError("Unit already has an owner.");
            return;
        }

        createUser("OWNER", selected.getUnitId());
    }

    //add new super
    @FXML
    private void handleAddSuper() {

        //check if allowed
        if (user == null || !user.isAdmin()) {
            return;
        }

        createUser("SUPER", null);
    }

    //create new user with the correct role
    private void createUser(String role, Integer unitId) {

        String name = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        //check fields
        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showError("Please complete all fields.");
            return;
        }

        String sql = "INSERT INTO users (full_name, username, password, role, unit_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill sql
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setObject(5, unitId, Types.INTEGER);

            ps.executeUpdate();

            fullNameField.clear();
            usernameField.clear();
            passwordField.clear();

            refresh();

            new Alert(Alert.AlertType.INFORMATION, "User created successfully.").showAndWait();

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    //showing error function
    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}