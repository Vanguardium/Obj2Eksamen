package no.usn.objekt2eksamen.server;

import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.server.dao.Kategoridao;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Bruker;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.Status;
import no.usn.objekt2eksamen.server.modell.SøkeParams;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
/*
 * MainDaoTester.java
 *
 * Testklasse for å teste DAO-ene i prosjektet.
 * burde egentlig vært unit tester, men det er for mye som må gjøres.
 *
 * @author [Sondre]
 * @version 1.0
 */
public class MainDaoTester {
    // TODO: Exception handling
    public static void main(String[] args) throws SQLException {
        Connection connection = DbUtil.getConnection();
        BrukerDao brukerDao = new BrukerDao(connection);
        Bruker bruker = brukerDao.getByUsername("leder");

        Statusdao statusDao = new Statusdao(connection);
        Status status = statusDao.get(1);

        Kategoridao kategoridao = new Kategoridao(connection);

        Sakdao sakDao = new Sakdao(connection, statusDao, kategoridao);
        Sak sak = sakDao.get(1);
        List<Sak> saker = sakDao.getAll();

        sakDao.updateStatusId(2,2);

        SøkeParams søkeParams = new SøkeParams(
                List.of(Sak.Prioritet.HØY, Sak.Prioritet.LAV),
                "tes",
                "utv",
                List.of(1, 2),
                List.of(1,2),
                LocalDateTime.parse("2025-04-20T10:43:20"),
                LocalDateTime.parse("2025-06-20T10:43:20"),
                LocalDateTime.parse("2025-04-20T10:43:20"),
                LocalDateTime.parse("2025-06-20T10:43:20")
        );
        List<Sak> sakerMedSøkeParams = sakDao.getMedSøkeParams(søkeParams);

//        Sak nySak = new Sak(
//                -1,
//                "Test-tittel",
//                "Test-beskrivelse",
//                Sak.Prioritet.HØY,
//                1,
//                1,
//                "tester",
//                "utvikler",
//                LocalDateTime.now(),
//                null,
//                null,
//                null);
//
//        int nySakId = sakDao.add(nySak);

        sakDao.updateUtviklerkommentar(3,"Testkommentar");
        sakDao.updateUtviklerkommentar(3,"Testkommentar 2");

        sakDao.updateTesterTilbakemelding(3,"Testkommentar");
        sakDao.updateMottaker(3, "utvikler2");

        sakDao.updateRepporter(3, "tester2");


        System.out.println(bruker);
        System.out.println(sak);
        System.out.println(status);
        //saker.forEach(System.out::println);
        System.out.println("-----------------");
        sakerMedSøkeParams.forEach(System.out::println);
        System.out.println("-----------------");
        //System.out.println(sakDao.get(nySakId));
        System.out.println(sakDao.get(3));
        System.out.println(statusDao.getAll());


        connection.close();
    }
}
