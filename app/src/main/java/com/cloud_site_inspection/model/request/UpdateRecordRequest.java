package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

public class UpdateRecordRequest {

    @SerializedName("user_id")
    private int userId;

    @SerializedName("project_id")
    private int projectId;

    @SerializedName("p_img")
    private String projectImageName;

    @SerializedName("create_date")
    private String date;

    @SerializedName("p_name")
    private String projectName;

    @SerializedName("p_desc")
    private String projectDis;

    @SerializedName("p_loca")
    private String projectLocation;

    @SerializedName("p_unix_time")
    private String time;

    @SerializedName("p_owner_name")
    private String ownername;

    @SerializedName("project_code")
    private String projectCode;

    @Override
    public String toString() {
        return "UpdateRecordRequest{" +
                "userId=" + userId +
                ", projectId=" + projectId +
                ", projectImageName='" + projectImageName + '\'' +
                ", date='" + date + '\'' +
                ", projectName='" + projectName + '\'' +
                ", projectDis='" + projectDis + '\'' +
                ", projectLocation='" + projectLocation + '\'' +
                ", time='" + time + '\'' +
                ", ownername='" + ownername + '\'' +
                ", projectCode='" + projectCode + '\'' +
                '}';
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectDis() {
        return projectDis;
    }

    public void setProjectDis(String projectDis) {
        this.projectDis = projectDis;
    }

    public String getProjectLocation() {
        return projectLocation;
    }

    public void setProjectLocation(String projectLocation) {
        this.projectLocation = projectLocation;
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

}
