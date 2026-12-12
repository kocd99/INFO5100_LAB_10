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

    private User user;

    //set the logged in user
    public void setUser(User user) {
        this.user = user;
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

        //add a listener to run showResidents everytime an item is selected
        unitsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            showResidents(selected);
        });
    }


    @FXML
    private void refresh() {

        //clear the current units data
        unitsTable.getItems().clear();
        residentsArea.clear();

        selectedUnitLabel.setText("Select a unit");

        //check if user is admin or super
        if (!(user instanceof Admin || user instanceof Super)) {
            return;
        }

        try {
            //actual loading of the unit data
            unitsTable.getItems().setAll(loadUnits(null).values());
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    // LOAD UNIT OBJECTS FROM MYSQL
    // null = all units
    static Map<Integer, Unit> loadUnits(Integer unitId) throws SQLException {

        Map<Integer, Unit> units = new LinkedHashMap<>();

        String sql = "SELECT u.unit_id, u.unit_number, usr.user_id, usr.full_name, usr.username, usr.role FROM units u "
                + "LEFT JOIN users usr "
                + "ON u.unit_id = usr.unit_id AND usr.role IN ('OWNER', 'TENANT') ";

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

                    if ("OWNER".equals(role)) {    
                        
                        Owner owner = new Owner(rs.getInt("user_id"),rs.getString("full_name"),rs.getString("username"),unit);
                        unit.setOwner(owner);
                        
                    } else if ("TENANT".equals(role)) {

                        Tenant tenant = new Tenant(rs.getInt("user_id"), rs.getString("full_name"), rs.getString("username"),unit);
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

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}