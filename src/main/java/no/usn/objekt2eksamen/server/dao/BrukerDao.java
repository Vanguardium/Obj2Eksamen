package no.usn.objekt2eksamen.server.dao;

import no.usn.objekt2eksamen.common.modell.Bruker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BrukerDao implements Dao<Bruker> {
    private Connection connection ;

    public BrukerDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int add(Bruker bruker) {
        return -1;
    }

    @Override
    public void remove(Bruker bruker) {

    }

    @Override
    public Bruker get(int id){
        return null; //vi har ingen id i bruker
    }


    public Bruker getByUsername(String brukernavn){
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM bruker WHERE brukernavn = ?");
            statement.setString(1, brukernavn);
            ResultSet rs = statement.executeQuery();

            if(rs.next()){
                Bruker bruker = new Bruker();
                bruker.setBrukernavn(rs.getString("brukernavn"));
                bruker.setRolle(String.valueOf(Bruker.Rolle.valueOf(rs.getString("rolle"))));
                return bruker;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }



    @Override
    public List<Bruker> getAll() {
        List<Bruker> brukere = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM bruker");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Bruker bruker = new Bruker();
                bruker.setBrukernavn(rs.getString("brukernavn"));
                bruker.setRolle(String.valueOf(Bruker.Rolle.valueOf(rs.getString("rolle"))));
                brukere.add(bruker);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return brukere;
    }

    @Override
    public void update(Bruker bruker) {

    }


}
