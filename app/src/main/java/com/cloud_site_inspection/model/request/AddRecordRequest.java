package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

import java.util.Arrays;

public class AddRecordRequest{

    @SerializedName("u_id")
    private  int userId;

    @SerializedName("p_name")
    private String projectName;

    @SerializedName("project_code")
    private String projectCode;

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

    @SerializedName("image_name")
    private String imageName;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public byte[] getProjectImage() {
        return projectImage;
    }

    public void setProjectImage(byte[] projectImage) {
        this.projectImage = projectImage;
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

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    @Override
    public String toString() {
        return "AddRecordRequest{" +
                "userId=" + userId +
                ", projectName='" + projectName + '\'' +
                ", projectCode='" + projectCode + '\'' +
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
                ", imageName='" + imageName + '\'' +
                '}';
    }


}
