//TODO: Endre navn på alle dao klasser til Dao
//Sondre
package no.usn.objekt2eksamen.server.dao;

import no.usn.objekt2eksamen.server.modell.Bruker;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.SøkeParams;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Sakdao implements Dao<Sak> {
    Connection connection;
    Statusdao statusdao;

    public Sakdao(Connection connection, Statusdao statusdao) {
        this.connection = connection;
        this.statusdao = statusdao;
    }

    @Override
    public void add(Sak sak) {

    }

    @Override
    public void remove(Sak sak) {

    }

    @Override
    public Sak get(int id) {
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM saker WHERE saks_id = ?");
            statement.setString(1, String.valueOf(id));
            ResultSet rs = statement.executeQuery();

            if(rs.next()){
                return mapSak(rs);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Sak> getAll() {
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM saker");
            ResultSet rs = statement.executeQuery();
            List<Sak> saker = new ArrayList<>();

            while(rs.next()){
                saker.add(mapSak(rs));
            }
            return saker;
        }catch (Exception e){
            e.printStackTrace();
        }
        return List.of();
    }

    /* Denne metoden lager en liste av saker basert på parameterne satt inn.
    * Den virker ved å slå sammen sql-spørringene med StringBuilder og Stringbuilder.append*/
    public List<Sak> getMedSøkeParams(SøkeParams søkeParams) {
        try {
            BrukerDao brukerDao = new BrukerDao(connection);
            List<Bruker> allebrukere = brukerDao.getAll();

            Bruker innloggetBruker = null;
            for (Bruker b : allebrukere) {
                if (b.getBrukernavn().equals(søkeParams.getBrukernavn())) {
                    innloggetBruker = b;
                    break;
                }
            }

            StringBuilder stringBuilder = new StringBuilder();
            List<Object> params = new ArrayList<>();

            if (innloggetBruker == null) {
                stringBuilder = new StringBuilder("SELECT * FROM saker WHERE 1=1");
            }else{
                Bruker.Rolle rolle;
            try {
                rolle = Bruker.Rolle.valueOf(innloggetBruker.getRolle());
            } catch (IllegalArgumentException e) {
                return getAll();
            }

            stringBuilder.append("SELECT * FROM saker WHERE ");

            //bruker Sjekk, hvilken rolle har brukeren?
            if (rolle == Bruker.Rolle.UTVIKLER) {
                stringBuilder.append("mottaker = ?");
                params.add(innloggetBruker.getBrukernavn());
            } else if (rolle == Bruker.Rolle.TESTER) {
                stringBuilder.append("(status_id = (SELECT status_id FROM status WHERE status_kode = 'FIXED') OR reporter = ?)");
                params.add(innloggetBruker.getBrukernavn());
            } else { // LEDER
                stringBuilder.append("(mottaker IS NULL OR status_id IN (SELECT status_id FROM status WHERE status_kode IN ('TEST_FAILED', 'RESOLVED')))");
            }

            //prioritet filtrering
            List<Sak.Prioritet> prioriteter = søkeParams.getPriotriteter();
            if (prioriteter != null && !prioriteter.isEmpty()) {
                stringBuilder.append(" AND prioritet IN (");
                for (int i = 0; i < prioriteter.size(); i++) {
                    stringBuilder.append(i > 0 ? ", ?" : "?");
                    params.add(prioriteter.get(i).toString());
                }
                stringBuilder.append(")");
            }

            //Kategori filtrering
            List<Integer> kategorier = søkeParams.getKategorier();
            if(kategorier != null && !kategorier.isEmpty()){
                stringBuilder.append(" AND kategorier_id IN (");
                for (int i=0; i < kategorier.size(); i++){
                    stringBuilder.append(i> 0 ? ", ?" : "?");
                    params.add(kategorier.get(i));
                }
                stringBuilder.append(")");
            }

            //Status filtrering
            List<Integer> statuser;
            Object statusObj = søkeParams.getStatus();
            if (statusObj instanceof List) {
                statuser = (List<Integer>) statusObj;
            } else if (statusObj instanceof Integer) {
                statuser = new ArrayList<>();
                statuser.add((Integer) statusObj);
            } else {
                statuser = null;
            }
            if(statuser != null && !statuser.isEmpty()){
                stringBuilder.append(" AND status_id IN (");
                for (int i=0; i < statuser.size(); i++){
                    stringBuilder.append(i> 0 ? ", ?" : "?");
                    params.add(statuser.get(i));
                }
                stringBuilder.append(")");
            }

            //reporter
            if (søkeParams.getReporter() != null && !søkeParams.getReporter().isEmpty()) {
                stringBuilder.append(" AND reporter LIKE ?");
                params.add("%" + søkeParams.getReporter() + "%");
            }


            if(søkeParams.getOpprettet() != null){
                stringBuilder.append(" AND opprettet >= ?");}
                params.add(søkeParams.getOpprettet());
            }
            if(søkeParams.getOppdatert() != null){
                stringBuilder.append(" AND oppdatert <= ?");
                params.add(søkeParams.getOppdatert());
            }

            return executeQuery(stringBuilder.toString(), params);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return List.of();
    }

    private List<Sak> executeQuery(String stringBuilder, List<Object> params) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(stringBuilder);

        for (int i = 0; i < params.size(); i++) {
            Object param = params.get(i);
            if (param instanceof LocalDateTime){
                statement.setTimestamp(i + 1, java.sql.Timestamp.valueOf((LocalDateTime) param));
            } else if (param instanceof Integer){
                statement.setInt(i + 1, (Integer) param);
            } else {
                statement.setString(i + 1, param.toString());
            }
        }

        ResultSet rs = statement.executeQuery();
        List<Sak> saker = new ArrayList<>();

        while (rs.next()) {
            saker.add(mapSak(rs));
        }
        return saker;
    }

    @Override
    public void update(Sak sak) {

    }

    private Sak mapSak(ResultSet rs) throws SQLException {
        Sak sak = new Sak();
        sak.setId(rs.getInt("saks_id"));
        sak.setTittel(rs.getString("tittel"));
        sak.setBeskrivelse(rs.getString("beskrivelse"));
        sak.setPrioritet(Sak.Prioritet.valueOf(rs.getString("prioritet")));
        sak.setKategoriId(rs.getInt("kategori_id"));
        int statusId = rs.getInt("status_id");
        sak.setStatusId(statusId);
        if(statusId != 0) {
            sak.setStatus(statusdao.get(statusId));
        }
        sak.setReporter(rs.getString("reporter"));
        sak.setMotaker(rs.getString("mottaker"));
        sak.setOpprettet(rs.getTimestamp("opprettet").toLocalDateTime());
        sak.setOppdatert(rs.getTimestamp("oppdatert") != null ?
                rs.getTimestamp("oppdatert").toLocalDateTime() : null);
        sak.setUtviklerkommentar(rs.getString("utviklerkommentar"));
        sak.setTesterTilbakemelding(rs.getString("tester_tilbakemelding"));
        return sak;
    }
}
