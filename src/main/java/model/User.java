/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author daghankoc
 */
public abstract class User {

    private int id;
    private String fullName;
    private String username;

    public User(int id, String fullName, String username) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public abstract String getRole();

    public boolean isResident() {
        return false;
    }
    
    public boolean isSuper() {
        return false;
    }
    
    public boolean isAdmin() {
        return false;
    }

    public boolean isOwner() {
        return false;
    }
}