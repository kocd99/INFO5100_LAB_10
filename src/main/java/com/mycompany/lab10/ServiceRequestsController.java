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

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

/**
 * Service Requests FXML Controller class
 *
 * @author daghankoc
 */
public class ServiceRequestsController implements Initializable {

    @FXML
    private VBox residentForm;

    @FXML
    private VBox adminActions;
    
    @FXML
    private Button approveButton;
    
    @FXML
    private Button rejectButton;
    
    @FXML
    private Button completeButton;

    @FXML
    private TextField titleField;

    @FXML
    private TextArea descriptionField;

    @FXML
    private TableView<ServiceRequest> servicesTable;

    @FXML
    private TableColumn<ServiceRequest, Integer> idCol;

    @FXML
    private TableColumn<ServiceRequest, Integer> unitNoCol;

    @FXML
    private TableColumn<ServiceRequest, String> titleCol;

    @FXML
    private TableColumn<ServiceRequest, String> descriptionCol;

    @FXML
    private TableColumn<ServiceRequest, String> statusCol;

    private User user;

    //set the logged in user
    public void setUser(User user) {

        this.user = user;

        boolean isOwner = user instanceof Owner;
        boolean isAdmin = user instanceof Admin;

        residentForm.setVisible(isOwner);
        residentForm.setManaged(isOwner);

        adminActions.setVisible(isAdmin);
        adminActions.setManaged(isAdmin);

        refresh();
    }


    @Override
    public void initialize(URL url, ResourceBundle rb) {

        //fill the table cols
        idCol.setCellValueFactory( new PropertyValueFactory<>("id"));
        unitNoCol.setCellValueFactory(new PropertyValueFactory<>("unitNumber"));        titleCol.setCellValueFactory( new PropertyValueFactory<>("title"));
        descriptionCol.setCellValueFactory( new PropertyValueFactory<>("description"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        residentForm.setVisible(false);
        residentForm.setManaged(false);

        adminActions.setVisible(false);
        adminActions.setManaged(false);

        // Populate fields when a row is selected
        servicesTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldValue, selected) -> {

            if (selected != null) {
                titleField.setText(selected.getTitle());
                descriptionField.setText(selected.getDescription());
            }
        });
    }

   
    //creating/adding a new service request
    @FXML
    private void handleAdd() {

        //check if the user is owner
        if (!user.isOwner()) {
            return;
        }
        Owner owner = (Owner) user;

        //validate the fields
        if (!validateFields()) {
            return;
        }

        //sql statement
        String sql = "INSERT INTO service_requests (unit_id, title, description) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            //fill the sql statement
            ps.setInt(1, owner.getUnitId());
            ps.setString(2, titleField.getText().trim());
            ps.setString(3, descriptionField.getText().trim());

            //exec sql
            ps.executeUpdate();

            //refresh to show the new one
            refresh();
            handleClear();

            //show confirmation
            showAlert("Service request submitted.", Alert.AlertType.CONFIRMATION);

        } catch (SQLException e) {
            showAlert(e.getMessage(),Alert.AlertType.ERROR);
        }
    }

    //refresh the table data for admin or owner user only
    @FXML
    private void refresh() {

        //clear the current table
        servicesTable.getItems().clear();

        //build sql depending on the user type
        String sql;
        if (user.isAdmin()) {
            sql = "SELECT * FROM service_requests ORDER BY request_id DESC";
        } else if (user.isOwner() || user.isResident()) {
            sql = "SELECT * FROM service_requests WHERE unit_id = ? ORDER BY request_id DESC";
        } else {
            return;
        }

        //populate the table
        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (user.isOwner()) {
                ps.setInt(1, ((Owner) user).getUnitId());
            } else if (user.isResident()) {
                ps.setInt(1, ((Tenant) user).getUnitId());
            }

            try (ResultSet results = ps.executeQuery()) {
                
                //loop the results until done and create a service request for each one
                while (results.next()) {

                    ServiceRequest request = new ServiceRequest(results.getInt("request_id"), new Unit (results.getInt("unit_id"),results.getString("unit_id")),
                            results.getString("title"),
                            results.getString("description"),
                            results.getString("status")
                    );
                    
                    //add to the table
                    servicesTable.getItems().add(request);
                }
            }
        } catch (SQLException e) {
            showAlert(e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    //update the 
    @FXML
    private void handleUpdate() {

        //user is an owner
        if (!user.isOwner()) {
            return;
        }
        Owner owner = (Owner) user;

        //get the selected item
        ServiceRequest selected = servicesTable.getSelectionModel().getSelectedItem();

        //none selected handling
        if (selected == null) {
            showAlert("Please select a service request.", Alert.AlertType.INFORMATION);
            return;
        }

        //validate the fields
        if (!validateFields()) {
            return;
        }

        //sql statement to fill
        String sql = "UPDATE service_requests SET title = ?, description = ? WHERE request_id = ? AND unit_id = ? AND status = 'PENDING'";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill in the sql
            ps.setString(1, titleField.getText().trim());
            ps.setString(2, descriptionField.getText().trim());
            ps.setInt(3, selected.getId());
            ps.setInt(4, owner.getUnitId());

            //exec sql
            int rows = ps.executeUpdate();

            //
            if (rows > 0) {

                refresh();
                handleClear();

                showAlert("Service request updated.", Alert.AlertType.CONFIRMATION);
            } else {

                showAlert("Only your unit's pending requests can be updated.", Alert.AlertType.ERROR);
            }

        } catch (SQLException e) {

            showAlert(e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    //delete for owner
    @FXML
    private void handleDelete() {

        //check if user is owner
        if (!user.isOwner()) {
            return;
        }
        Owner owner = (Owner) user;

        //get the selected service
        ServiceRequest selected = servicesTable.getSelectionModel().getSelectedItem();
        
        //if not service is selected
        if (selected == null) {
            showAlert("Please select a service request.", Alert.AlertType.ERROR);
            return;
        }
        

        //sql
        String sql = "DELETE FROM service_requests WHERE request_id = ? AND unit_id = ? AND status = 'PENDING'";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill the sql
            ps.setInt(1, selected.getId());
            ps.setInt(2, owner.getUnitId());

            //exec sql
            int rows = ps.executeUpdate();

            
            if (rows > 0) {
                //refresh after deletion
                refresh();
                handleClear();

                //show alert for deletion
                showAlert("Service request deleted.", Alert.AlertType.CONFIRMATION);
            } else {
                showAlert("Only your unit's pending requests can be deleted", Alert.AlertType.ERROR);
            }

        } catch (SQLException e) {
            showAlert(e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    //FXML handlers for the admin action buttons
    @FXML
    private void handleApprove() {
        changeStatus("APPROVED", "PENDING");
    }

    @FXML
    private void handleReject() {
        changeStatus("REJECTED", "PENDING");
    }

    @FXML
    private void handleComplete() {
        changeStatus("COMPLETED", "APPROVED");
    }

    //changing status method for the handling of status by the FXML methods
    private void changeStatus(String newStatus,String oldStatus) {

        //check if user is admin
        if (!user.isAdmin()) {
            return;
        }

        //get the selected request
        ServiceRequest selected = servicesTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Please select a service request.", Alert.AlertType.ERROR);
            return;
        }

        //sql to fill
        String sql = "UPDATE service_requests SET status = ? WHERE request_id = ? AND status = ?";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill the sql
            ps.setString(1, newStatus);
            ps.setInt(2, selected.getId());
            ps.setString(3, oldStatus);

            //exec sql
            int rows = ps.executeUpdate();

            if (rows > 0) {

                //refresh the service requests
                refresh();
                handleClear();

                //show confirmation
                showAlert("Request status: " + newStatus,Alert.AlertType.INFORMATION);
            } else {

                showAlert("Invalid status change.", Alert.AlertType.ERROR);
            }

        } catch (SQLException e) {
            showAlert(e.getMessage(),Alert.AlertType.ERROR);
        }
    }

    //clearing fields
    @FXML
    private void handleClear() {

        //clear selected and fields
        servicesTable.getSelectionModel().clearSelection();
        titleField.clear();
        descriptionField.clear();
    }

    
    //validation
    private boolean validateFields() {

        if (titleField.getText().trim().isEmpty() || descriptionField.getText().trim().isEmpty()) {
            //show error 
            showAlert("Please complete all fields.", Alert.AlertType.ERROR);
            return false;
        }

        if (titleField.getText().trim().length() > 100) {
            //show error for longer than  100
            showAlert("Title cannot exceed 100 characters.", Alert.AlertType.ERROR);
            return false;
        }

        //validated
        return true;
    }

    //alert
    private void showAlert(String message, Alert.AlertType at) {

        //creating the alert
        Alert alert = new Alert(at);
        
        //writing the alert
        alert.setTitle("Service Requests");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
