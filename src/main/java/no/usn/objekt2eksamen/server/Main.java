package no.usn.objekt2eksamen.server;

import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Bruker;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    // TODO: Exception handling
    public static void main(String[] args) throws SQLException {
        Connection connection = DbUtil.getConnection();
        BrukerDao brukerDao = new BrukerDao(connection);
        Bruker bruker = brukerDao.getByUsername("leder1");
        System.out.println(bruker);
        connection.close();
    }
}
