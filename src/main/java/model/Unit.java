/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;


import java.util.ArrayList;
import java.util.List;
import java.util.Collections;


/**
 * Unit Class
 * @author daghankoc
 */
public class Unit {

    private int unitId;
    private String unitNumber;

    //owner of the unit
    private Owner owner;
    
    //tenants of the apartment
    private ArrayList<Tenant> tenants;

    //constructor
    public Unit(int unitId, String unitNumber) {
        this.unitId = unitId;
        this.unitNumber = unitNumber;
        this.tenants = new ArrayList<>();
    }

    //getter
    public int getUnitId() {
        return unitId;
    }

    public String getUnitNumber() {
        return unitNumber;
    }

    public Owner getOwner() {
        return owner;
    }
    
    public String getOwnerName() {

        if (owner == null) {
            return "No owner";
        }

        return owner.getFullName();
    }
    
    //setter
    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    //tenant controls
    public void addTenant(Tenant tenant) {
        tenants.add(tenant);
    }

    public void removeTenant(Tenant tenant) {
        tenants.remove(tenant);
    }
    
    public List<Tenant> getTenants() {
        return Collections.unmodifiableList(tenants);
    }
    
    public int getTenantCount() {
        return tenants.size();
    }

    @Override
    public String toString() {
        return unitNumber;
    }
}