package com.cloud_site_inspection.model.response;

import com.cloud_site_inspection.model.request.ImagesItem;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProjectDetailDataItem {

    @SerializedName("p_id")
    private String projectId;

    @SerializedName("u_id")
    private String userId;

    @SerializedName("p_img")
    private String projectImage;

    @SerializedName("p_img_url")
    private String projectImgurl;

    @SerializedName("create_date")
    private String createDate;

    @SerializedName("p_name")
    private String projectName;

    @SerializedName("total_snag")
    private String totalSnag;

    @SerializedName("p_desc")
    private String projectDes;

    @SerializedName("p_loca")
    private String projectLoc;

    @SerializedName("p_unix_time")
    private String projectUnixtime;

    @SerializedName("p_owner_name")
    private String projectOwner;

    @SerializedName("p_status")
    private String status;

    @SerializedName("server_id")
    private String serverId;

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProjectImage() {
        return projectImage;
    }

    public void setProjectImage(String projectImage) {
        this.projectImage = projectImage;
    }

    public String getProjectImgurl() {
        return projectImgurl;
    }

    public void setProjectImgurl(String projectImgurl) {
        this.projectImgurl = projectImgurl;
    }

    public String getCreateDate() {
        return createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getTotalSnag() {
        return totalSnag;
    }

    public void setTotalSnag(String totalSnag) {
        this.totalSnag = totalSnag;
    }

    public String getProjectDes() {
        return projectDes;
    }

    public void setProjectDes(String projectDes) {
        this.projectDes = projectDes;
    }

    public String getProjectLoc() {
        return projectLoc;
    }

    public void setProjectLoc(String projectLoc) {
        this.projectLoc = projectLoc;
    }

    public String getProjectUnixtime() {
        return projectUnixtime;
    }

    public void setProjectUnixtime(String projectUnixtime) {
        this.projectUnixtime = projectUnixtime;
    }

    public String getProjectOwner() {
        return projectOwner;
    }

    public void setProjectOwner(String projectOwner) {
        this.projectOwner = projectOwner;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    @Override
    public String toString(){
        return
                "SnagInfoItem{" +
                        "p_id = '" + projectId + '\'' +
                        ",u_id = '" + userId + '\'' +
                        ",p_img = '" + projectImage + '\'' +
                        ",p_img_url = '" + projectImgurl + '\'' +
                        ",create_date = '" + createDate + '\'' +
                        ",p_name = '" + projectName + '\'' +
                        ",total_snag = '" + totalSnag + '\'' +
                        ",p_desc = '" + projectDes + '\'' +
                        ",p_loca = '" + projectLoc + '\'' +
                        ",p_unix_time = '" + projectUnixtime + '\'' +
                        ",p_owner_name = '" + projectOwner + '\'' +
                        ",p_status = '" + status + '\'' +
                        ",server_id = '" + serverId + '\'' +
                        "}";
    }
}
