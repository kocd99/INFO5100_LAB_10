/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author daghankoc
 */
public class Super extends User {

    //constructor
    public Super(int id, String fullName, String username) {
        super(id, fullName, username);
    }

    @Override
    public String getRole() {
        return "SUPER";
    }
    
    @Override
    public boolean isSuper() {
        return true;
    }
}
