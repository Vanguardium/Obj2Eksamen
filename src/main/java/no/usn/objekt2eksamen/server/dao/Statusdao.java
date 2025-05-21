package no.usn.objekt2eksamen.server.dao;

import no.usn.objekt2eksamen.server.modell.Status;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class Statusdao implements Dao<Status> {
    private Connection connection;

    public Statusdao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int add(Status status) {
        return -1;
    }

    @Override
    public void remove(Status status) {

    }

    @Override
    public Status get(int id) {
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM status WHERE status_id = ?");
            statement.setString(1, String.valueOf(id));
            ResultSet rs = statement.executeQuery();

            if(rs.next()){
                Status status = new Status();
                status.setStatusId(rs.getInt("status_id"));
                status.setStatusNavn(rs.getString("status_navn"));
                status.setStatusKode(rs.getString("status_kode"));
                return status;
            }
        }catch(Exception e){
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Status> getAll() {
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM status");
            ResultSet rs = statement.executeQuery();
            List<Status> status = new java.util.ArrayList<>();

            while(rs.next()){
                Status stat = new Status();
                stat.setStatusId(rs.getInt("status_id"));
                stat.setStatusNavn(rs.getString("status_navn"));
                stat.setStatusKode(rs.getString("status_kode"));
                status.add(stat);
            }
            return status;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Status status) {

    }
}
