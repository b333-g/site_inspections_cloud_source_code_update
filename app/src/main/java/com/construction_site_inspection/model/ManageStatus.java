package com.construction_site_inspection.model;


public class ManageStatus {
    private int id;
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ManageStatus(String name) {
        this.name = name;
    }

    public ManageStatus() {
    }
}
