package com.example.objekt2eksamentest.server.konfigurasjon;

import java.sql.*;

public class DbUtil {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/sakshåndtering";
    private static final String BRUKERNAVN = "root";
    private static final String PASSORD = ""; // Sett mysql passordet ditt her
    


    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(JDBC_URL, BRUKERNAVN, PASSORD);
        } catch (SQLException e) {
            throw new SQLException("Feil ved tilkobling til databasen: " + e.getMessage(), e);
        }
    } 
}
