package no.usn.objekt2eksamen.common.modell;

import java.io.Serializable;

public class Kategori implements Serializable {
    private int kategoriId;
    private String kategoriNavn;

    public Kategori() {
    }

    public Kategori(int kategoriId, String kategoriNavn) {
        setKategoriId(kategoriId);
        setKategoriNavn(kategoriNavn);
    }

    //getters og setters
    public int getKategoriId() {
        return kategoriId;
    }
    public String getKategoriNavn() {
        return kategoriNavn;
    }
    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }
    public void setKategoriNavn(String kategoriNavn) {
        this.kategoriNavn = kategoriNavn;
    }

    @Override
    public String toString() {
        return "Kategori{" +
                "kategoriId=" + kategoriId +
                ", kategoriNavn='" + kategoriNavn + '\'' +
                '}';
    }
}
