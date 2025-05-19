package com.example.objekt2eksamentest.server.modell;

public class Status {
    private int statusId;
    private String statusNavn;
    private int statusKode;

    public Status() {
    }

    public Status(int statusId, String statusNavn, int statusKode) {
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
    public int getStatusKode() {
        return statusKode;
    }
    public void setStatusId(int statusId) {
        this.statusId = statusId;
    }
    public void setStatusNavn(String statusNavn) {
        this.statusNavn = statusNavn;
    }
    public void setStatusKode(int statusKode) {
        this.statusKode = statusKode;
    }

    @Override
    public String toString() {
        return statusNavn;
    }
}
