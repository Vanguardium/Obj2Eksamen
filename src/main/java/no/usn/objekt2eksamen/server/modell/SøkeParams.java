package no.usn.objekt2eksamen.server.modell;

import java.time.LocalDateTime;
import java.util.List;

public class SøkeParams {

    private List<Sak.Prioritet> priotriteter;
    private String reporter;
    private String brukernavn;
    private List<Integer> kategorier;
    private List<Integer> status;
    private LocalDateTime opprettet;
    private LocalDateTime oppdatert;

    public SøkeParams() {
    }

    public SøkeParams(List<Sak.Prioritet> priotriteter, String reporter, String brukernavn, List<Integer> kategorier,
            List<Integer> status, LocalDateTime opprettet, LocalDateTime oppdatert) {
        this.priotriteter = priotriteter;
        this.reporter = reporter;
        this.brukernavn = brukernavn;
        this.kategorier = kategorier;
        this.status = status;
        this.opprettet = opprettet;
        this.oppdatert = oppdatert;

    }

    public List<Integer> getKategorier() {
        return kategorier;
    }

    public void setKategorier(List<Integer> kategorier) {
        this.kategorier = kategorier;
    }

    public List<Integer> getStatus() {
        return status;
    }

    public void setStatus(List<Integer> status) {
        this.status = status;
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

    public String getReporter() {
        return reporter;
    }

    public String getBrukernavn() {
        return brukernavn;
    }

    public void setBrukernavn(String brukernavn) {
        this.brukernavn = brukernavn;
    }

    public void setReporter(String reporter) {
        this.reporter = reporter;
    }

    public List<Sak.Prioritet> getPriotriteter() {
        return priotriteter;
    }

    public void setPriotriteter(List<Sak.Prioritet> priotriteter) {
        this.priotriteter = priotriteter;
    }
}
