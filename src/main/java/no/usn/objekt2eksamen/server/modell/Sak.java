package no.usn.objekt2eksamen.server.modell;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Sak implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int sakId;
    private String tittel;
    private String beskrivelse;
    private int kategoriId;
    private int statusId;
    private String reporter;
    private String motaker;
    private LocalDateTime opprettet;
    private LocalDateTime oppdatert;
    private String utviklerkommentar;
    private String testerTilbakemelding;

    //inkluderer disse for UI
    private Prioritet prioritet;
    private Kategori kategori;
    private Status status;

    public Sak() {
    }

    public Sak(int sakId, String tittel, String beskrivelse, Prioritet prioritet, int kategoriId, int statusId,
            String reporter, String motaker, LocalDateTime opprettet, LocalDateTime oppdatert,
            String utviklerkommentar, String testerTilbakemelding) {
        setId(sakId);
        setTittel(tittel);
        setBeskrivelse(beskrivelse);
        setPrioritet(prioritet);
        setKategoriId(kategoriId);
        setStatusId(statusId);
        setReporter(reporter);
        setMotaker(motaker);
        setOpprettet(opprettet);
        setOppdatert(oppdatert);
        setUtviklerkommentar(utviklerkommentar);
        setTesterTilbakemelding(testerTilbakemelding);
    }

    public enum Prioritet implements Serializable {
        HØY,
        MIDDELS,
        LAV
    }

    //getters og setters
    public int getId() {
        return sakId;
    }
    public String getTittel() {
        return tittel;
    }
    public String getBeskrivelse() {
        return beskrivelse;
    }
    public int getKategoriId() {
        return kategoriId;
    }
    public int getStatusId() {
        return statusId;
    }
    public String getReporter() {
        return reporter;
    }
    public String getMotaker() {
        return motaker;
    }
    public LocalDateTime getOpprettet() {
        return opprettet;
    }
    public LocalDateTime getOppdatert() {
        return oppdatert;
    }
    public String getUtviklerkommentar() {
        return utviklerkommentar;
    }
    public String getTesterTilbakemelding() {
        return testerTilbakemelding;
    }

    public void setId(int sakId) {
        this.sakId = sakId;
    }
    public void setTittel(String tittel) {
        this.tittel = tittel;
    }
    public void setBeskrivelse(String beskrivelse) {
        this.beskrivelse = beskrivelse;
    }
    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }
    public void setStatusId(int statusId) {
        this.statusId = statusId;
    }
    public void setReporter(String reporter) {
        this.reporter = reporter;
    }
    public void setMotaker(String motaker) {
        this.motaker = motaker;
    }
    public void setOpprettet(LocalDateTime opprettet) {
        this.opprettet = opprettet;
    }
    public void setOppdatert(LocalDateTime oppdatert) {
        this.oppdatert = oppdatert;
    }
    public void setUtviklerkommentar(String utviklerkommentar) {
        this.utviklerkommentar = utviklerkommentar;
    }
    public void setTesterTilbakemelding(String testerTilbakemelding) {
        this.testerTilbakemelding = testerTilbakemelding;
    }
    public Prioritet getPrioritet() {
        return prioritet;
    }
    public void setPrioritet(Prioritet prioritet) {
        this.prioritet = prioritet;
    }
    public Kategori getKategori() {
        return kategori;
    }
    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }
    public Status getStatus() {
        return status;
    }
    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Sak{" +
                "sakId=" + sakId +
                ", tittel='" + tittel + '\'' +
                ", beskrivelse='" + beskrivelse + '\'' +
                ", prioritet=" + prioritet +
                ", kategoriId=" + kategoriId +
                ", kategori='" + kategori + '\'' +
                ", statusId=" + statusId +
                ", status=" + status +
                ", reporter='" + reporter + '\'' +
                ", mottaker='" + motaker + '\'' +
                ", opprettet=" + opprettet +
                ", oppdatert=" + oppdatert +
                ", utviklerkommentar='" + utviklerkommentar + '\'' +
                ", testerTilbakemelding='" + testerTilbakemelding + '\'' +
                '}';
    }
    
}
