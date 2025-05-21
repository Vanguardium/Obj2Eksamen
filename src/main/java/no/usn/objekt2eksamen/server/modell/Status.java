package no.usn.objekt2eksamen.server.modell;

import java.io.Serializable;

public class Status implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int statusId;
    private String statusNavn;
    private String statusKode;

    public Status() {
    }

    public Status(int statusId, String statusNavn, String statusKode) {
        setStatusId(statusId);
        setStatusNavn(statusNavn);
        setStatusKode(statusKode);
    }

    //getters og setters
    public int getStatusId() {
        return statusId;
    }
    public String getStatusNavn() {
        return statusNavn;
    }
    public String getStatusKode() {
        return statusKode;
    }
    public void setStatusId(int statusId) {
        this.statusId = statusId;
    }
    public void setStatusNavn(String statusNavn) {
        this.statusNavn = statusNavn;
    }
    public void setStatusKode(String statusKode) {
        this.statusKode = statusKode;
    }

    @Override
    public String toString() {
        return "Status{" +
                "statusId=" + statusId +
                ", statusNavn='" + statusNavn + '\'' +
                ", statusKode='" + statusKode + '\'' +
                '}';
    }
}
