/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.lab10;


import model.*;

import java.net.URL;
import java.util.ResourceBundle;
import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Dashboard FXML Controller class
 * @author daghankoc
 */
public class DashboardController implements Initializable {

    //header infos
    @FXML
    private Label usernameLabel;

    @FXML
    private Label roleLabel;

    
    //side navigator buttons
    @FXML
    private Button requestsButton;

    @FXML
    private Button deliveriesButton;
    
    @FXML
    private Button unitsButton;
    
    @FXML
    private Button logoutButton;
    
    
    //center area
    @FXML
    private StackPane contentArea;

    
    //logged in user
    private User user;

    public void setUser(User user) {

        //set the logged in user
        this.user = user;

        usernameLabel.setText("User: " + user.getFullName());
        roleLabel.setText(user.getRole());
        //roleLabel.setText(string);

        // Determine user permissions
        
        boolean canViewRequests = user.isAdmin() || user.isOwner() || user.isResident();
        boolean canViewDeliveries = user.isAdmin() || user.isSuper() || user.isOwner() || user.isResident();
        boolean canViewUnits = user.isAdmin() || user.isSuper();
        

        // Service Requests button
        requestsButton.setVisible(canViewRequests);
        requestsButton.setManaged(canViewRequests);

        // Deliveries button
        deliveriesButton.setVisible(canViewDeliveries);
        deliveriesButton.setManaged(canViewDeliveries);
        
        // Units button
        unitsButton.setVisible(canViewUnits);
        unitsButton.setManaged(canViewUnits);
        
        
        //initial center pane element
        if(canViewRequests){
            showRequests();
        } else if(canViewDeliveries){
            showDeliveries();
        } else if(canViewUnits){
            showUnits();
        } 
    }

    @FXML
    private void showRequests() {

       
        if (user == null || !(user.isAdmin() || user.isOwner() || user.isResident())) {
            return;
        }

        try {
            //load the service requests fxml
            FXMLLoader loader = new FXMLLoader(App.class.getResource("ServiceRequests.fxml"));

            Parent root = loader.load();

            ServiceRequestsController controller = loader.getController();

            controller.setUser(user);

            contentArea.getChildren().setAll(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showDeliveries() {

        //only the admin super residents can see it
        if (user == null || !(user.isAdmin() || user.isSuper() || user.isOwner() || user.isResident())) {
            return;
        }
        try {

            FXMLLoader loader = new FXMLLoader(App.class.getResource("Deliveries.fxml"));
            

            Parent root = loader.load();

            //get the controller of the fxml
            DeliveriesController controller = loader.getController();

            controller.setUser(user);

            //set the center content to the new fxml
            contentArea.getChildren().setAll(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void showUnits() {

        //only the admin or super user gets to the units
        if (!(user.isAdmin() || user.isSuper())) {
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader( App.class.getResource("Units.fxml"));

            Parent root = loader.load();

            //get the controller of the fxml
            UnitsController controller = loader.getController();

            //set the user for the units tab
            controller.setUser(user);

            //set the center content to the new fxml
            contentArea.getChildren().setAll(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleLogout() {

        //only if user available
        if (user == null) {
            return;
        }

        //clear user
        user = null;
        
        //go back to login
        try {

            //load the login screen
            FXMLLoader loader = new FXMLLoader( App.class.getResource("Login.fxml"));
            Parent root = loader.load();

           //stage config
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.setMinWidth(640);
            stage.setMinHeight(480);

            stage.setWidth(640);
            stage.setHeight(480);
            stage.centerOnScreen();
            stage.show();
    

        } catch (IOException e) {
            e.printStackTrace();
        }
        
        
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        //initial state
        requestsButton.setVisible(false);
        requestsButton.setManaged(false);
        deliveriesButton.setVisible(false);
        deliveriesButton.setManaged(false);
        unitsButton.setVisible(false);
        unitsButton.setManaged(false);
    }
}