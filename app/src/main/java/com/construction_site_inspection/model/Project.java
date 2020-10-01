package com.construction_site_inspection.model;


import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Project implements Serializable {

    private  int projectId;

    @SerializedName("projectName")
    private String projectName;

    @SerializedName("projectLocation")
    private String projectLocation;

    @SerializedName("projectImage")
    private byte[] projectImage;

    @SerializedName("projectImageName")
    private String projectImageName;

    @SerializedName("projectImagePath")
    private String projectImagePath;


    @SerializedName("date")
    private String date;

    @SerializedName("id")
    private String projectSiteId;

    @SerializedName("dis")
    private String projectDis;

    @SerializedName("totalIssue")
    private String totalIssue;



    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectLocation() {
        return projectLocation;
    }

    public void setProjectLocation(String projectLocation) {
        this.projectLocation = projectLocation;
    }

    public byte[] getProjectImage() {
        return projectImage;
    }

    public void setProjectImage(byte[] projectImage) {
        this.projectImage = projectImage;
    }



    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getProjectImageName() {
        return projectImageName;
    }

    public void setProjectImageName(String projectImageName) {
        this.projectImageName = projectImageName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getProjectSiteId() {
        return projectSiteId;
    }

    public void setProjectSiteId(String projectSiteId) {
        this.projectSiteId = projectSiteId;
    }

    public String getProjectDis() {
        return projectDis;
    }

    public void setProjectDis(String projectDis) {
        this.projectDis = projectDis;
    }

    public String getProjectImagePath() {
        return projectImagePath;
    }

    public void setProjectImagePath(String projectImagePath) {
        this.projectImagePath = projectImagePath;
    }

    public String getTotalIssue() {
        return totalIssue;
    }

    public void setTotalIssue(String totalIssue) {
        this.totalIssue = totalIssue;
    }
}
