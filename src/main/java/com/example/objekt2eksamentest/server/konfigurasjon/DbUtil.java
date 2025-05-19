package com.example.objekt2eksamentest.server.konfigurasjon;

import java.sql.*;

public class DbUtil {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/sakshåndtering";
    private static final String BRUKERNAVN = "root";
    private static final String PASSORD = "Nesehorn1"; // Sett mysql passordet ditt her
    

// Kobler til databasen
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(JDBC_URL, BRUKERNAVN, PASSORD);
        } catch (SQLException e) {
            throw new SQLException("Feil ved tilkobling til databasen: " + e.getMessage(), e);
        }
    } 
    // Oppretter databasen og tabellen hvis de ikke finnes
    public static void initDatabase() throws SQLException {
        try (Connection connection = DriverManager.getConnection(JDBC_URL, BRUKERNAVN, PASSORD);
            Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE DATABASE IF NOT EXISTS sakshåndtering");
                System.out.println("Database oppretta eller finnes fra før");
    }
try (Connection connection = getConnection();
        Statement statement = connection.createStatement()) {

            // Oppretter bruker tabbellen
            statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS bruker (" +
                "brukernavn VARCHAR(50) PRIMARY KEY," +
                "rolle ENUM('TESTER', 'UTVIKLER', 'LEDER') NOT NULL)" 
                );

            // Prioritet tabellen
            statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS prioritet (" +
                "prioritet_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "prioritet_navn VARCHAR(20) NOT NULL, "  +
                "prioritet_rekkefølge INT NOT NULL)"
            );

            // Kategori
            statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS kategori (" +
                "kategori_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "kategori_navn VARCHAR(20) NOT NULL)"
                );
            
            // Status
            statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS status (" +
                "status_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "status_navn VARCHAR(20) NOT NULL," +
                "status_kode VARCHAR(20) NOT NULL)"
            );

            // Saker
            statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS saker (" +
                "saks_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "tittel VARCHAR(20) NOT NULL, " +
                "beskrivelse TEXT NOT NULL, " +
                "prioritet_id INT NOT NULL, " +
                "kategori_id INT NOT NULL, " +
                "status_id INT NOT NULL, " +
                "reporter VARCHAR(20) NOT NULL, " +
                "mottaker VARCHAR(20) NOT NULL, " +
                "opprettet TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "oppdatert TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "utviklerkommentar TEXT, " +
                "testert_tilbakemedling TEXT, " +
                "FOREIGN KEY (reporter) REFERENCES bruker(brukernavn), " +
                "FOREIGN KEY (mottaker) REFERENCES bruker(brukernavn), " +
                "FOREIGN KEY (prioritet_id) REFERENCES prioritet(prioritet_id), " +
                "FOREIGN KEY (kategori_id) REFERENCES kategori(kategori_id), " +
                "FOREIGN KEY (status_id) REFERENCES status(status_id))"

                );
            System.out.println("Tabeller oppretta eller finnes fra før");
}
        // Legger inn data
        leggInnData();
}
    private static void leggInnData() {
        
    }
}