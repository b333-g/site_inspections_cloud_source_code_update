package com.cloud_site_inspection.model;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.Arrays;

public class Project implements Serializable {

    @SerializedName("PSql_id")
    private  int projectId;

    @SerializedName("p_id")
    private String newProjectId;

    @SerializedName("p_name")
    private String projectName;

    @SerializedName("p_loca")
    private String projectLocation;

    @SerializedName("projectImage")
    private byte[] projectImage;

    @SerializedName("p_img")
    private String projectImageName;

    @SerializedName("p_img_url")
    private String projectImagePath;

    @SerializedName("create_date")
    private String date;

    @SerializedName("id")
    private String projectSiteId;

    @SerializedName("p_desc")
    private String projectDis;

    /*@SerializedName("totalIssue")
    private String totalIssue;
*/
    @SerializedName("p_unix_time")
    private String time;

    @SerializedName("p_owner_name")
    private String ownername;

    @SerializedName("server_id")
    private String serverId;

    @SerializedName("syncStatus")
    private int syncStatus;

    @SerializedName("totalSnags")
    private String totalSnags;

    public String getTotalSnags() {
        return totalSnags;
    }

    public void setTotalSnags(String totalSnags) {
        this.totalSnags = totalSnags;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getOwnername() {
        return ownername;
    }

    public void setOwnername(String ownername) {
        this.ownername = ownername;
    }


    public String getProjectLocation() {
        return projectLocation;
    }

    public void setProjectLocation(String projectLocation) {
        this.projectLocation = projectLocation;
    }

    public String getNewProjectId() {
        return newProjectId;
    }

    public void setNewProjectId(String newProjectId) {
        this.newProjectId = newProjectId;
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

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    public int getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(int syncStatus) {
        this.syncStatus = syncStatus;
    }


    /*public String getTotalIssue() {
        return totalIssue;
    }

    public void setTotalIssue(String totalIssue) {
        this.totalIssue = totalIssue;
    }*/

    @NonNull
    @Override
    public String toString() {
        return "Project{" +
                "projectId=" + projectId +
                ", newProjectId='" + newProjectId + '\'' +
                ", projectName='" + projectName + '\'' +
                ", projectLocation='" + projectLocation + '\'' +
                ", projectImage=" + Arrays.toString(projectImage) +
                ", projectImageName='" + projectImageName + '\'' +
                ", projectImagePath='" + projectImagePath + '\'' +
                ", date='" + date + '\'' +
                ", projectSiteId='" + projectSiteId + '\'' +
                ", projectDis='" + projectDis + '\'' +
                ", time='" + time + '\'' +
                ", ownername='" + ownername + '\'' +
                ", serverId='" + serverId + '\'' +
                ", syncStatus=" + syncStatus +
                ", totalSnags='" + totalSnags + '\'' +
                '}';
    }
}
