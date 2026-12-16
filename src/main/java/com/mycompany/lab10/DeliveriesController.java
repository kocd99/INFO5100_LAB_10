/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.lab10;

import connector.DatabaseConnector;
import model.*;

import java.net.URL;
import java.util.ResourceBundle;
import java.sql.*;
import java.time.LocalDateTime;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author daghankoc
 */
public class DeliveriesController implements Initializable {

    @FXML
    private VBox superForm;

    @FXML
    private TextField unitNoField;

    @FXML
    private TextField courierField;

    @FXML
    private TextField descriptionField;

    @FXML
    private TableView<Delivery> deliveryTable;

    @FXML
    private TableColumn<Delivery, Integer> idCol;

    @FXML
    private TableColumn<Delivery, Integer> unitNoCol;

    @FXML
    private TableColumn<Delivery, String> courierCol;

    @FXML
    private TableColumn<Delivery, String> descriptionCol;

    @FXML
    private TableColumn<Delivery, String> statusCol;
    
    @FXML
    private TableColumn<Delivery, LocalDateTime> receivedAtCol;

    @FXML
    private TableColumn<Delivery, LocalDateTime> pickedUpAtCol;

    private User user;

    // Receive the logged-in user from DashboardController

    public void setUser(User user) {

        this.user = user;
        
        handleClear();

        boolean isSuper = user instanceof Super;

        superForm.setVisible(isSuper);
        superForm.setManaged(isSuper);

        refresh();
    }

    // INITIALIZE TABLE COLUMNS

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        //table cols
        idCol.setCellValueFactory( new PropertyValueFactory<>("id"));
        unitNoCol.setCellValueFactory( new PropertyValueFactory<>("unitId"));
        courierCol.setCellValueFactory( new PropertyValueFactory<>("courier"));
        descriptionCol.setCellValueFactory( new PropertyValueFactory<>("description"));
        statusCol.setCellValueFactory( new PropertyValueFactory<>("status"));
        receivedAtCol.setCellValueFactory( new PropertyValueFactory<>("receivedAt"));
        pickedUpAtCol.setCellValueFactory( new PropertyValueFactory<>("pickedUpAt"));

        superForm.setVisible(false);
        superForm.setManaged(false);

        // Populate fields when a deliveryTable row is selected
        deliveryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {

            //if user is super fill the fields
            if (user instanceof Super) {
                unitNoField.setText(String.valueOf(selected.getUnit().getUnitId()));
                unitNoField.setEditable(false);
                courierField.setText(selected.getCourier());
                descriptionField.setText(selected.getDescription());
            }
        });
    }

    //create delivery
    @FXML
    private void handleAdd() {

        //if user is super 
        if (!user.isSuper()) {
            return;
        }

        //validate fields
        if (!validateFields()) {
            return;
        }

        String sql = "INSERT INTO deliveries (unit_id, courier, description, received_at) SELECT unit_id, ?, ?, CURRENT_TIMESTAMP FROM units WHERE unit_id = ?";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            
            //fill the sql
            ps.setString(1, courierField.getText());
            ps.setString(2, descriptionField.getText());
            ps.setInt(3, Integer.parseInt(unitNoField.getText().trim()));
            
            

            //exec sql
            int rows = ps.executeUpdate();

            if (rows > 0) {

                //refresh after add
                refresh();
                handleClear();

                showAlert("Delivery registered.");

            } else {

                showError("Unit ID does not exist.");
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    
    //refresh the deliveries
    @FXML
    private void refresh() {

        if (user == null) {
            return;
        }

        //create the sql accordingly
        String sql;
        if (user.isAdmin() || user.isSuper()) {
            sql = "SELECT * FROM deliveries ORDER BY delivery_id DESC";
        } else if (user.isOwner() || user.isResident()) {
            sql = "SELECT * FROM deliveries WHERE unit_id = ? ORDER BY delivery_id DESC";
        } else {
            return;
        }

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill the sql accordingly
            if (user.isOwner()) {
                ps.setInt(1, ((Owner) user).getUnitId());
            } else if (user.isResident()) {
                ps.setInt(1, ((Tenant) user).getUnitId());
            }

            //exec sql
            ResultSet rs = ps.executeQuery();
            
            //clear the table
            deliveryTable.getItems().clear();

            //go thru the results until the end
            while (rs.next()) {
                
                //create a delivery request for each one
                Delivery delivery = new Delivery(
                        rs.getInt("delivery_id"),
                        new Unit (rs.getInt("unit_id"), rs.getString("unit_id") ),
                        rs.getString("courier"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getObject("received_at", LocalDateTime.class),
                        rs.getObject("picked_up_at", LocalDateTime.class)
                );

                //add to the table
                deliveryTable.getItems().add(delivery);
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    // UPDATE DELIVERY
    @FXML
    private void handleUpdate() {

        //check if user is super
        if (!user.isSuper()) {
            return;
        }

        //get the selected delivery error if not selected one
        Delivery selected = deliveryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a delivery.");
            return;
        }
        
        //validate the update fields
        if (!validateFields()) {
            return;
        }

        //sql
        String sql = "UPDATE deliveries SET courier = ?, description = ? WHERE delivery_id = ? AND status = 'RECEIVED'";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill the sql
            ps.setString(1, courierField.getText());
            ps.setString(2, descriptionField.getText());
            ps.setInt(3, selected.getId());

            //exec sql
            int rows = ps.executeUpdate();

            if (rows > 0) {

                refresh();
                handleClear();

                showAlert("Delivery updated.");

            } else {
                showError("Collected deliveries cannot be updated.");
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }


    @FXML
    private void handleDelete() {

        //if user is super
        if (!user.isSuper()) {
            return;
        }

        //selected delivery
        Delivery selected = deliveryTable.getSelectionModel().getSelectedItem();
        //if null alert user
        if (selected == null) {
            showError("Please select a delivery.");
            return;
        }

        //sql for deletion
        String sql = "DELETE FROM deliveries WHERE delivery_id = ? AND status = 'RECEIVED'";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill the sql
            ps.setInt(1, selected.getId());

            //exec sql
            int rows = ps.executeUpdate();

            if (rows > 0) {

                refresh();
                handleClear();

                showAlert("Delivery deleted.");
            } else {
                showError("Collected deliveries cannot be deleted.");
            }
        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    
    //mark delivery as picked up
    @FXML
    private void handlePickedUp() {

        //check if user is super
        if (!user.isSuper()) {
            return;
        }

        //get the selected delivery
        Delivery selected = deliveryTable.getSelectionModel().getSelectedItem();

        //if not selected
        if (selected == null) {
            showError("Please select a delivery.");
            return;
        }
        
        //mark pick up
        try {
            if(selected.markPickup()){
                //clear after pickup
                refresh();
                handleClear();
                showAlert("Delivery marked as picked up.");
            } else {
                showError("Delivery has already been picked up.");
            }
        } catch (Exception e){
            showError(e.getMessage());
        }
        
    }

    //clear fields and selection
    @FXML
    private void handleClear() {

        //clear fields
        unitNoField.clear();
        courierField.clear();
        descriptionField.clear();
        unitNoField.setEditable(true);

        
        //clear table selection
        deliveryTable.getSelectionModel().clearSelection();
    }


    private boolean validateFields() {

        //check fields
        if (unitNoField.getText().trim().isEmpty() || courierField.getText().trim().isEmpty() || descriptionField.getText().trim().isEmpty()) {
            
            showError("Please complete all fields.");

            return false;
        }

        return true;
    }

    // SUCCESS MESSAGE

    private void showAlert(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Deliveries");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ERROR MESSAGE

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}