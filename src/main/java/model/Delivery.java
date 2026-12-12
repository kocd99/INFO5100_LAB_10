/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.*;

import connector.DatabaseConnector;

/**
 *
 * @author daghankoc
 */
public class Delivery {

    private int id;
    private Unit unit;
    private String courier;
    private String description;
    private String status;

    public Delivery(int id, Unit unit, String courier, String description, String status) {
        this.id = id;
        this.unit = unit;
        this.courier = courier;
        this.description = description;
        this.status = status;
    }

    //getters
    public int getId() {
        return id;
    }

    public Unit getUnit() {
        return unit;
    }

    public String getCourier() {
        return courier;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }
    
    public Boolean markPickup(){
        //sql to mark pickup
        String sql = "UPDATE deliveries SET status = 'PICKED_UP', picked_up_at = CURRENT_TIMESTAMP WHERE delivery_id = ? AND status = 'RECEIVED'";

        try (Connection con = DatabaseConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            //fill sql
            ps.setInt(1, this.getId());

            //exec sql
            int rows = ps.executeUpdate();
            

            if (rows > 0) {
                return true;
            } else {
                return false;
            }

        } catch (SQLException e) {
            return false;
        }
    }
}
