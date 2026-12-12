/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author daghankoc
 */
public class Tenant extends User {

    //every tenant has a unit
    private Unit unit;

    //constructor
    public Tenant(int id, String fullName, String username, Unit unit) {

        super(id, fullName, username);
        this.unit = unit;
    }

    public Unit getUnit() {
        return unit;
    }

    public int getUnitId() {
        return unit.getUnitId();
    }

    @Override
    public String getRole() {
        return "TENANT";
    }

    @Override
    public boolean isResident() {
        return true;
    }
}