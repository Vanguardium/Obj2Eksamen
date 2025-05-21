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
    Kategoridao kategoridao;

    public Sakdao(Connection connection, Statusdao statusdao, Kategoridao kategoridao) {
        this.connection = connection;
        this.statusdao = statusdao;
        this.kategoridao = kategoridao;
    }

    @Override
    public int add(Sak sak) {
        try {
            PreparedStatement statement = connection.prepareStatement("INSERT INTO saker (tittel, beskrivelse, prioritet, kategori_id, status_id, reporter, mottaker, opprettet, oppdatert, utviklerkommentar, tester_tilbakemelding) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?,?,?)", java.sql.Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, sak.getTittel());
            statement.setString(2, sak.getBeskrivelse());
            statement.setString(3, sak.getPrioritet().toString());
            statement.setInt(4, sak.getKategoriId());
            statement.setInt(5, sak.getStatusId());
            statement.setString(6, sak.getReporter());
            statement.setString(7, sak.getMotaker());
            statement.setTimestamp(8, java.sql.Timestamp.valueOf(sak.getOpprettet()));
            if (sak.getOppdatert() != null) {
                statement.setTimestamp(9, java.sql.Timestamp.valueOf(sak.getOppdatert()));
            } else {
                statement.setNull(9, java.sql.Types.TIMESTAMP);
            }
            statement.setString(10, sak.getUtviklerkommentar());
            statement.setString(11, sak.getTesterTilbakemelding());
            statement.executeUpdate();
            ResultSet rs = statement.getGeneratedKeys();
            if(rs.next()){
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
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

            StringBuilder stringBuilder = new StringBuilder();
            List<Object> params = new ArrayList<>();
            stringBuilder.append("SELECT * FROM saker WHERE ");

            //bruker Sjekk, hvilken rolle har brukeren?
            if (søkeParams.getMottaker() != null && !søkeParams.getMottaker().isEmpty()) {
                stringBuilder.append("mottaker LIKE ? AND ");
                params.add("%" + søkeParams.getMottaker() + "%");
            }

            if (søkeParams.getReporter() != null && !søkeParams.getReporter().isEmpty()) {
                stringBuilder.append("reporter LIKE ? AND ");
                params.add("%" + søkeParams.getReporter() + "%");
            }

            //prioritet filtrering
            List<Sak.Prioritet> prioriteter = søkeParams.getPriotriteter();
            if (prioriteter != null && !prioriteter.isEmpty()) {
                stringBuilder.append("prioritet IN (");
                for (int i = 0; i < prioriteter.size(); i++) {
                    stringBuilder.append(i > 0 ? ", ?" : "?");
                    params.add(prioriteter.get(i).toString());
                }
                stringBuilder.append(") AND ");
            }

            //Kategori filtrering
            List<Integer> kategorier = søkeParams.getKategorier();
            if(kategorier != null && !kategorier.isEmpty()){
                stringBuilder.append("kategori_id IN (");
                for (int i=0; i < kategorier.size(); i++){
                    stringBuilder.append(i> 0 ? ", ?" : "?");
                    params.add(kategorier.get(i));
                }
                stringBuilder.append(") AND ");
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
                stringBuilder.append("status_id IN (");
                for (int i=0; i < statuser.size(); i++){
                    stringBuilder.append(i> 0 ? ", ?" : "?");
                    params.add(statuser.get(i));
                }
                stringBuilder.append(") AND ");
            }

            if(søkeParams.getOpprettetStart() != null){
                stringBuilder.append("opprettet >= ? AND opprettet <= ? AND ");
                params.add(søkeParams.getOpprettetStart());
                params.add(søkeParams.getOpprettetSlutt());
            }
            if(søkeParams.getOppdatertStart() != null){
                stringBuilder.append("oppdatert >= ? AND oppdatert <= ? AND ");
                params.add(søkeParams.getOppdatertStart());
                params.add(søkeParams.getOppdatertSlutt());
            }

            //Fjerner siste AND
            if (stringBuilder.toString().endsWith(" AND ")) {
                stringBuilder.setLength(stringBuilder.length() - 5);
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

    public void updateUtviklerkommentar(int sakId, String utviklerkommentar) {
        try {
            PreparedStatement statement = connection.prepareStatement("UPDATE saker SET utviklerkommentar = ? WHERE saks_id = ?");
            statement.setString(1, utviklerkommentar);
            statement.setInt(2, sakId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTesterTilbakemelding(int sakId, String testerTilbakemelding) {
        try {
            PreparedStatement statement = connection.prepareStatement("UPDATE saker SET tester_tilbakemelding = ? WHERE saks_id = ?");
            statement.setString(1, testerTilbakemelding);
            statement.setInt(2, sakId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStatusId(int sakId, int statusId) {
        try {
            PreparedStatement statement = connection.prepareStatement("UPDATE saker SET status_id = ? WHERE saks_id = ?");
            statement.setInt(1, statusId);
            statement.setInt(2, sakId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateMottaker (int sakId, String mottaker) {
        try {
            PreparedStatement statement = connection.prepareStatement("UPDATE saker SET mottaker = ? WHERE saks_id = ?");
            statement.setString(1, mottaker);
            statement.setInt(2, sakId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateRepporter (int sakId, String reporter) {
        try {
            PreparedStatement statement = connection.prepareStatement("UPDATE saker SET reporter = ? WHERE saks_id = ?");
            statement.setString(1, reporter);
            statement.setInt(2, sakId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void tildelSakTilUtvikler(int sakId, String utvikler) {
        updateMottaker(sakId, utvikler);
        updateStatusId(sakId, 2);
    }

    private Sak mapSak(ResultSet rs) throws SQLException {
        Sak sak = new Sak();
        sak.setId(rs.getInt("saks_id"));
        sak.setTittel(rs.getString("tittel"));
        sak.setBeskrivelse(rs.getString("beskrivelse"));
        sak.setPrioritet(Sak.Prioritet.valueOf(rs.getString("prioritet")));
        int kategoriId = rs.getInt("kategori_id");
        if(kategoriId != 0) {
            sak.setKategori(kategoridao.get(kategoriId));
            sak.setKategoriId(kategoriId);
        }
        int statusId = rs.getInt("status_id");
        if(statusId != 0) {
            sak.setStatus(statusdao.get(statusId));
            sak.setStatusId(statusId);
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
