package com.construction_site_inspection.model;

/**
 * Created by neha on 10/4/18.
 */

public class ManageTag {
    public ManageTag() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ManageTag(String name) {
        this.name = name;
    }

    private String name;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    private int id;
}
