package no.usn.objekt2eksamen.common.modell;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class SøkeParams implements Serializable {

    private List<Sak.Prioritet> priotriteter;
    private String reporter;
    private String mottaker;
    private List<Integer> kategorier;
    private List<Integer> status;
    private LocalDateTime opprettetStart;
    private LocalDateTime opprettetSlutt;
    private LocalDateTime oppdatertStart;
    private LocalDateTime oppdatertSlutt;

    public SøkeParams() {
    }

    public SøkeParams(List<Sak.Prioritet> priotriteter, String reporter, String mottaker, List<Integer> kategorier,
                      List<Integer> status, LocalDateTime opprettetStart, LocalDateTime opprettetSlutt, LocalDateTime oppdatertStart, LocalDateTime oppdatertSlutt) {
        this.priotriteter = priotriteter;
        this.reporter = reporter;
        this.mottaker = mottaker;
        this.kategorier = kategorier;
        this.status = status;
        this.opprettetStart = opprettetStart;
        this.opprettetSlutt = opprettetSlutt;
        this.oppdatertStart = oppdatertStart;
        this.oppdatertSlutt = oppdatertSlutt;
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

    public LocalDateTime getOpprettetStart() {
        return opprettetStart;
    }

    public void setOpprettetStart(LocalDateTime opprettetStart) {
        this.opprettetStart = opprettetStart;
    }

    public LocalDateTime getOppdatertStart() {
        return oppdatertStart;
    }

    public void setOppdatertStart(LocalDateTime oppdatertStart) {
        this.oppdatertStart = oppdatertStart;
    }

    public String getReporter() {
        return reporter;
    }

    public String getMottaker() {
        return mottaker;
    }

    public void setMottaker(String mottaker) {
        this.mottaker = mottaker;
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

    public LocalDateTime getOpprettetSlutt() {
        return opprettetSlutt;
    }

    public void setOpprettetSlutt(LocalDateTime opprettetSlutt) {
        this.opprettetSlutt = opprettetSlutt;
    }

    public LocalDateTime getOppdatertSlutt() {
        return oppdatertSlutt;
    }

    public void setOppdatertSlutt(LocalDateTime oppdatertSlutt) {
        this.oppdatertSlutt = oppdatertSlutt;
    }
}
