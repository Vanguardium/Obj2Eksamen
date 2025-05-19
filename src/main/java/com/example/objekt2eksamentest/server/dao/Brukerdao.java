package com.example.objekt2eksamentest.server.dao;

import com.example.objekt2eksamentest.server.konfigurasjon.DbUtil;
import com.example.objekt2eksamentest.server.modell.Bruker;
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Brukerdao implements Dao<Bruker> {
    private Connection connection;

    public Brukerdao(){
        try {
            connection = DriverManager.getConnection(
                DbUtil.getDbUrl(),
                DbUtil.getDbUser(),
                DbUtil.getDbPassword()
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void add(Bruker bruker) {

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
