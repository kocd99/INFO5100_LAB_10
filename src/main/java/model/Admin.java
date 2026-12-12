/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Admin class
 * @author daghankoc
 */
public class Admin extends User {

    public Admin(int id, String fullName, String username) {
        super(id, fullName, username);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
    
    @Override
    public boolean isAdmin() {
        return true;
    }
}