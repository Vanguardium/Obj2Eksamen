package no.usn.objekt2eksamen.server.modell;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SøkeParams implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Basic search fields
    private String prioritet; // Single priority as string
    private String meldtAv;  // Reporter name
    private Status status;   // Status object
    private Kategori kategori; // Category object
    private LocalDateTime fraDato; // From date
    private LocalDateTime tilDato; // To date
    
    // Additional fields from your earlier implementation
    private List<Sak.Prioritet> prioriteter = new ArrayList<>();
    private String reporter;
    private List<Integer> statuses = new ArrayList<>();
    private List<Integer> kategorier = new ArrayList<>();
    private String brukernavn;
    private LocalDateTime opprettet;
    private LocalDateTime oppdatert;
    
    // Default constructor
    public SøkeParams() {
    }
    
    // Constructor with all fields
    public SøkeParams(String prioritet, String meldtAv, Status status, 
                     Kategori kategori, LocalDateTime fraDato, LocalDateTime tilDato) {
        this.prioritet = prioritet;
        this.meldtAv = meldtAv;
        this.status = status;
        this.kategori = kategori;
        this.fraDato = fraDato;
        this.tilDato = tilDato;
    }
    
    // Alternative constructor matching previous implementation
    public SøkeParams(List<Sak.Prioritet> prioriteter, String reporter, String meldtAv, 
                     List<Integer> statuses, List<Integer> kategorier,
                     LocalDateTime fraDato, LocalDateTime tilDato) {
        this.prioriteter = prioriteter;
        this.reporter = reporter;
        this.meldtAv = meldtAv;
        this.statuses = statuses;
        this.kategorier = kategorier;
        this.fraDato = fraDato;
        this.tilDato = tilDato;
    }
    
    // Constructor for brukernavn
    public SøkeParams(String brukernavn) {
        this.brukernavn = brukernavn;
    }
    
    // Required getters and setters for searchSaker method
    public String getPrioritet() {
        return prioritet;
    }
    
    public void setPrioritet(String prioritet) {
        this.prioritet = prioritet;
    }
    
    public String getMeldtAv() {
        return meldtAv;
    }
    
    public void setMeldtAv(String meldtAv) {
        this.meldtAv = meldtAv;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public int getStatusId() {
        return status != null ? status.getStatusId() : 0;
    }
    
    public Kategori getKategori() {
        return kategori;
    }
    
    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }
    
    public LocalDateTime getFraDato() {
        return fraDato;
    }
    
    public void setFraDato(LocalDateTime fraDato) {
        this.fraDato = fraDato;
    }
    
    public LocalDateTime getTilDato() {
        return tilDato;
    }
    
    public void setTilDato(LocalDateTime tilDato) {
        this.tilDato = tilDato;
    }
    
    // Additional getters and setters for backward compatibility
    public List<Sak.Prioritet> getPriotriteter() {
        return prioriteter;
    }
    
    public void setPriotriteter(List<Sak.Prioritet> prioriteter) {
        this.prioriteter = prioriteter;
    }
    
    public String getReporter() {
        return reporter != null ? reporter : meldtAv;
    }
    
    public void setReporter(String reporter) {
        this.reporter = reporter;
    }
    
    public List<Integer> getStatuses() {
        return statuses;
    }
    
    public void setStatuses(List<Integer> statuses) {
        this.statuses = statuses;
    }
    
    public List<Integer> getKategorier() {
        return kategorier;
    }
    
    public void setKategorier(List<Integer> kategorier) {
        this.kategorier = kategorier;
    }
    
    public String getBrukernavn() {
        return brukernavn;
    }
    
    public void setBrukernavn(String brukernavn) {
        this.brukernavn = brukernavn;
    }
    
    public LocalDateTime getOpprettet() {
        return opprettet;
    }
    
    public void setOpprettet(LocalDateTime opprettet) {
        this.opprettet = opprettet;
    }
    
    public LocalDateTime getOppdatert() {
        return oppdatert;
    }
    
    public void setOppdatert(LocalDateTime oppdatert) {
        this.oppdatert = oppdatert;
    }
    
    public void addStatus(Integer statusId) {
        if (statuses == null) {
            statuses = new ArrayList<>();
        }
        statuses.add(statusId);
    }
    
    public void addKategori(Integer kategoriId) {
        if (kategorier == null) {
            kategorier = new ArrayList<>();
        }
        kategorier.add(kategoriId);
    }
    
    public void addPrioritet(Sak.Prioritet prioritet) {
        if (prioriteter == null) {
            prioriteter = new ArrayList<>();
        }
        prioriteter.add(prioritet);
    }
}
