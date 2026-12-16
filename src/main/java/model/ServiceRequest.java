/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author daghankoc
 */
public class ServiceRequest {

    private int id;
    private Unit unit;
    private String title;
    private String description;
    private String status;

    public ServiceRequest(int id, Unit unit, String title, String description, String status) {
        this.id = id;
        this.unit = unit;
        this.title = title;
        this.description = description;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public Unit getUnit() {
        return unit;
    }

    public String getUnitNumber() {
        return unit.getUnitNumber();
    }
    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }
}