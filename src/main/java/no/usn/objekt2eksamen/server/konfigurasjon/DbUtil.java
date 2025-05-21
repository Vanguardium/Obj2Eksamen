package no.usn.objekt2eksamen.server.konfigurasjon;

import java.sql.*;

public class DbUtil {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/sakshåndtering";
    private static final String JDBC_BASE_URL = "jdbc:mysql://localhost:3306/?user=root";
    private static final String BRUKERNAVN = "root";
    private static final String PASSORD = "40096886"; // Sett mysql passordet ditt her


    // Kobler til databasen
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(JDBC_URL, BRUKERNAVN, PASSORD);
        } catch (SQLException e) {
            throw new SQLException("Feil ved tilkobling til databasen: " + e.getMessage(), e);
        }
    }

//
//    public static Connection getBaseConnection() throws SQLException {
//        try {
//            return DriverManager.getConnection(JDBC_BASE_URL, BRUKERNAVN, PASSORD);
//        } catch (SQLException e) {
//            throw new SQLException("Feil ved tilkobling til databasen: " + e.getMessage(), e);
//        }
//    }
//
//    // Oppretter databasen og tabellene hvis de ikke finnes og hv
//    public static void initDatabase() throws SQLException {
//        try (Connection connection = getBaseConnection();
//             Statement statement = connection.createStatement()) {
//
//            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS sakshåndtering");
//            System.out.println("Database oppretta");
//        }
//        try (Connection connection = getConnection();
//             Statement statement = connection.createStatement()) {
//
//            // Oppretter bruker tabbellen
//            statement.executeUpdate(
//                    "CREATE TABLE IF NOT EXISTS bruker (" +
//                            "brukernavn VARCHAR(50) PRIMARY KEY," +
//                            "rolle ENUM('TESTER', 'UTVIKLER', 'LEDER') NOT NULL)"
//            );
//
//            // Kategori
//            statement.executeUpdate(
//                    "CREATE TABLE IF NOT EXISTS kategori (" +
//                            "kategori_id INT AUTO_INCREMENT PRIMARY KEY, " +
//                            "kategori_navn VARCHAR(30) NOT NULL UNIQUE)"
//            );
//
//            // Status
//            statement.executeUpdate(
//                    "CREATE TABLE IF NOT EXISTS status (" +
//                            "status_id INT AUTO_INCREMENT PRIMARY KEY, " +
//                            "status_navn VARCHAR(20) NOT NULL UNIQUE," +
//                            "status_kode VARCHAR(20) NOT NULL UNIQUE," +
//                            "status_beskrivelse TEXT)"
//            );
//
//            // Saker
//            statement.executeUpdate(
//                    "CREATE TABLE IF NOT EXISTS saker (" +
//                            "saks_id INT AUTO_INCREMENT PRIMARY KEY, " +
//                            "tittel VARCHAR(100) NOT NULL, " +
//                            "beskrivelse TEXT, " +
//                            "prioritet TEXT NOT NULL, " +
//                            "kategori_id INT NOT NULL, " +
//                            "status_id INT NOT NULL, " +
//                            "reporter VARCHAR(50) NOT NULL, " +
//                            "mottaker VARCHAR(50), " +
//                            "opprettet TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
//                            "oppdatert TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
//                            "utviklerkommentar TEXT, " +
//                            "tester_tilbakemelding TEXT, " +
//                            "FOREIGN KEY (reporter) REFERENCES bruker(brukernavn), " +
//                            "FOREIGN KEY (mottaker) REFERENCES bruker(brukernavn), " +
//                            "FOREIGN KEY (kategori_id) REFERENCES kategori(kategori_id), " +
//                            "FOREIGN KEY (status_id) REFERENCES status(status_id))"
//            );
//            // Bruker try catch for ikke få error når vi lager indexer
//            try {
//                statement.executeUpdate("CREATE INDEX idx_saker_reporter ON saker(reporter)");
//            } catch (SQLException e) {
//            }
//
//            try {
//                statement.executeUpdate("CREATE INDEX idx_saker_mottaker ON saker(mottaker)");
//            } catch (SQLException e) {
//            }
//
//            try {
//                statement.executeUpdate("CREATE INDEX idx_saker_status ON saker(status_id)");
//            } catch (SQLException e) {
//            }
//            try {
//                statement.executeUpdate("CREATE INDEX idx_saker_kategori ON saker(kategori_id)");
//            } catch (SQLException e) {
//            }
//
//
//            System.out.println("Tabeller opprettet eller finnes fra før");
//        }
//        // Legger inn data
//        leggInnData();
//    }
//
//    private static void leggInnData() {
//        // Status data
//        try (Connection connection = getConnection();
//             PreparedStatement statement = connection.prepareStatement(
//                     "INSERT IGNORE INTO status(status_navn, status_kode, status_beskrivelse) VALUES (?, ?, ?) "
//             )) {
//            String[][] statuser = {
//                    {"Innsendt", "SUBMITTED", "Opprettet og venter på tildeling."},
//                    {"Tildelt", "ASSIGNED", "Tildelt til en utvikler."},
//                    {"Pågår", "IN_PROGRESS", "Utvikleren jobber med det."},
//                    {"Rettet", "FIXED", "Utvikleren fullførte oppgaven."},
//                    {"Løst", "RESOLVED", "Testeren bekreftet rettelsen."},
//                    {"Test mislyktes", "TEST_FAILED", "Testeren avviste rettelsen."},
//                    {"Lukket", "CLOSED", "Ledere lukket saken."}
//            };
//            for (String[] status : statuser) {
//                statement.setString(1, status[0]);
//                statement.setString(2, status[1]);
//                statement.setString(3, status[2]);
//                statement.executeUpdate();
//            }
//            System.out.println("Status data lagt inn");
//        } catch (SQLException e) {
//            System.out.println("Feil ved innsetting av statusdata " + e.getMessage());
//        }
//        try (Connection connection = getConnection();
//             PreparedStatement statement = connection.prepareStatement(
//                     "INSERT IGNORE INTO kategori(kategori_navn) VALUES (?) "
//             )) {
//            String[] kategorier = {
//                    "UI-feil",
//                    "Backend-feil",
//                    "Funksjonsforespørsel",
//                    "Ytelsesforespørsel",
//                    "Sikkerhetsforespørsel",
//                    "Brukeropplevelse",
//
//            };
//            for (String kategori : kategorier) {
//                statement.setString(1, kategori);
//                statement.executeUpdate();
//            }
//            System.out.println("Kategori data lagt inn");
//        } catch (SQLException e) {
//            System.out.println("Feil ved innsetting av kategoridata " + e.getMessage());
//        }
//        // Bruker data
//        try (Connection connection = getConnection();
//             PreparedStatement statement = connection.prepareStatement(
//                     "INSERT IGNORE INTO bruker(brukernavn, rolle) VALUES (?, ?) "
//             )) {
//            String[][] brukere = {
//                    {"test", "TESTER"},
//                    {"utvikler", "UTVIKLER"},
//                    {"leder", "LEDER"}
//            };
//            for (String[] bruker : brukere) {
//                statement.setString(1, bruker[0]);
//                statement.setString(2, bruker[1]);
//                statement.executeUpdate();
//            }
//            System.out.println("Bruker data lagt inn");
//        } catch (SQLException e) {
//            System.out.println("Feil ved innsetting av brukerdata " + e.getMessage());
//        }
//    }
//
//    // Teste database tilkoblingen
//    public static boolean testTilkobling() {
//        try (Connection connection = getConnection()) {
//            if (connection != null) {
//                System.out.println("Tilkobling til databasen er vellykket!");
//                return true;
//            }
//        } catch (SQLException e) {
//            System.out.println("Feil ved tilkobling til databasen: " + e.getMessage());
//        }
//        return false;
//    }
//
//    public static void main(String[] args) {
//        try {
//            initDatabase();
//            testTilkobling();
//        } catch (SQLException e) {
//            System.out.println("Feil ved initialisering av databasen: " + e.getMessage());
//        }
//    }
}
