/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author daghankoc
 */
public class Owner extends User {

    private Unit unit;

    public Owner(int id, String fullName, String username, Unit unit) {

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
        return "OWNER";
    }

    @Override
    public boolean isResident() {
        return true;
    }
    
    @Override
    public boolean isOwner() {
        return true;
    }
}

