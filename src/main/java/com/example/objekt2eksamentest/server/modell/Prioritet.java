package com.example.objekt2eksamentest.server.modell;

public class Prioritet {
    private int prioritetId;
    private String prioritetNavn;
    private int prioritetRekkefolge;

    public Prioritet() {
    }

    public Prioritet(int prioritetId, String prioritetNavn, int prioritetRekkefolge) {
        setPriotitetId(prioritetId);
        setPrioritetNavn(prioritetNavn);
        setPrioritetRekkefolge(prioritetRekkefolge);
    }

    //getters og setters
    public int getPrioritetId() {
        return prioritetId;
    }
    public String getPrioritetNavn() {
        return prioritetNavn;
    }
    public int getPrioritetRekkefolge() {
        return prioritetRekkefolge;
    }
    public void setPriotitetId(int prioritetId) {
        this.prioritetId = prioritetId;
    }
    public void setPrioritetNavn(String prioritetNavn) {
        this.prioritetNavn = prioritetNavn;
    }
    public void setPrioritetRekkefolge(int prioritetRekkefolge) {
        this.prioritetRekkefolge = prioritetRekkefolge;
    }

    @Override
    public String toString(){
        return prioritetNavn;
    }

}
