package no.usn.objekt2eksamen.server.dao;

import no.usn.objekt2eksamen.common.modell.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Kategoridao implements Dao<Kategori> {
    Connection connection;
    public Kategoridao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int add(Kategori kategori) {
        return -1;
    }

    @Override
    public void remove(Kategori kategori) {

    }

    @Override
    public Kategori get(int id) {
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM kategori WHERE kategori_id = ?");
            statement.setString(1, String.valueOf(id));
            ResultSet rs = statement.executeQuery();

            if(rs.next()){
                Kategori kategori = new Kategori();
                kategori.setKategoriId(rs.getInt("kategori_id"));
                kategori.setKategoriNavn(rs.getString("kategori_navn"));
                return kategori;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public List<Kategori> getAll() {
        try{
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM kategori");
            ResultSet rs = statement.executeQuery();
            List<Kategori> kategori = new ArrayList<>();

            while(rs.next()){
                Kategori kat = new Kategori();
                kat.setKategoriId(rs.getInt("kategori_id"));
                kat.setKategoriNavn(rs.getString("kategori_navn"));
                kategori.add(kat);
            }
            return kategori;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return List.of();
    }

    @Override
    public void update(Kategori kategori) {

    }

    public List<Kategori> getAllKategorier() {
        List<Kategori> kategoriList = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM kategori")) {
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Kategori kategori = new Kategori();
                kategori.setKategoriId(rs.getInt("kategori_id"));
                kategori.setKategoriNavn(rs.getString("kategori_navn"));
                kategoriList.add(kategori);
            }
        } catch (Exception e) {
            System.err.println("Error retrieving all categories: " + e.getMessage());
        }

        return kategoriList;
    }
}
