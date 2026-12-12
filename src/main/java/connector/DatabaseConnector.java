
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to
 * change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this
 * template
 */
package connector;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author daghankoc
 */
public class DatabaseConnector {

    //db creddentials
    static final String DB_URL = "jdbc:mysql://localhost:3306/lab10";
    static final String DB_USERNAME = "root";
    static final String DB_PASSWORD = "password123";
    
    //connection returned
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }

}
