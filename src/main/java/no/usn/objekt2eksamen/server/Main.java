package no.usn.objekt2eksamen.server;

import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Bruker;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.Status;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    // TODO: Exception handling
    public static void main(String[] args) throws SQLException {
        Connection connection = DbUtil.getConnection();
        BrukerDao brukerDao = new BrukerDao(connection);
        Bruker bruker = brukerDao.getByUsername("leder1");

        Sakdao sakDao = new Sakdao(connection);
        Sak sak = sakDao.get(1);

        Statusdao statusDao = new Statusdao(connection);
        Status status = statusDao.get(1);


        System.out.println(bruker + " " + sak + " " + status);
        connection.close();
    }
}
