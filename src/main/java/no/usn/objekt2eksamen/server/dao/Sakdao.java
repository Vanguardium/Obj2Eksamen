//TODO: Endre navn på alle dao klasser til Dao

package no.usn.objekt2eksamen.server.dao;

import no.usn.objekt2eksamen.server.modell.Sak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class Sakdao implements Dao<Sak> {
    Connection connection;
    public Sakdao(Connection connection) {
        this.connection = connection;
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
                Sak sak = new Sak();
                sak.setId(rs.getInt("saks_id"));
                sak.setTittel(rs.getString("tittel"));
                sak.setBeskrivelse(rs.getString("beskrivelse"));
                sak.setPrioritet(Sak.Prioritet.valueOf(rs.getString("prioritet")));
                sak.setKategoriId(rs.getInt("kategori_id"));
                sak.setStatusId(rs.getInt("status_id"));
                sak.setReporter(rs.getString("reporter"));
                sak.setMotaker(rs.getString("mottaker"));
                sak.setOpprettet(rs.getTimestamp("opprettet").toLocalDateTime());
                sak.setOppdatert(rs.getTimestamp("oppdatert") != null ?
                        rs.getTimestamp("oppdatert").toLocalDateTime() : null);
                sak.setUtviklerkommentar(rs.getString("utviklerkommentar"));
                sak.setTesterTilbakemelding(rs.getString("tester_tilbakemelding"));
                return sak;
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Sak> getAll() {
        return List.of();
    }

    @Override
    public void update(Sak sak) {

    }

}
