package no.usn.objekt2eksamen.server.modell;

import java.util.List;

public class SøkeParams {

    private List<Sak.Prioritet> priotriteter;
    private String reporter;

    public SøkeParams(List<Sak.Prioritet> priotriteter, String reporter) {
        this.priotriteter = priotriteter;
        this.reporter = reporter;
    }

    public String getReporter() {
        return reporter;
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
