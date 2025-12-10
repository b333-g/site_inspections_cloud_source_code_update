package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class UpdateSnagRequest {

    @SerializedName("item_id")
    private int itemId;

    @SerializedName("project_id")
    private int projectId;

    @SerializedName("p_name")
    private String projectName;

    @SerializedName("raised_date")
    private String raisedDate;

    @SerializedName("due_date")
    private String dueDate;

    @SerializedName("assign_to")
    private String assignTo;

    @SerializedName("status")
    private String status;

    @SerializedName("title")
    private String title;

    @SerializedName("category")
    private String category;

    @SerializedName("item_desc")
    private String itemDesc;

    @SerializedName("item_unix_time")
    private String itemUnixtime;

    @SerializedName("images")
    private List<UdateSnagImages> images;

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getRaisedDate() {
        return raisedDate;
    }

    public void setRaisedDate(String raisedDate) {
        this.raisedDate = raisedDate;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getAssignTo() {
        return assignTo;
    }

    public void setAssignTo(String assignTo) {
        this.assignTo = assignTo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getItemDesc() {
        return itemDesc;
    }

    public void setItemDesc(String itemDesc) {
        this.itemDesc = itemDesc;
    }

    public String getItemUnixtime() {
        return itemUnixtime;
    }

    public void setItemUnixtime(String itemUnixtime) {
        this.itemUnixtime = itemUnixtime;
    }

    public List<UdateSnagImages> getImages() {
        return images;
    }

    public void setImages(List<UdateSnagImages> images) {
        this.images = images;
    }

    @Override
    public String toString() {
        return "UpdateSnagRequest{" +
                "itemId=" + itemId +
                ", projectId=" + projectId +
                ", projectName='" + projectName + '\'' +
                ", raisedDate='" + raisedDate + '\'' +
                ", dueDate='" + dueDate + '\'' +
                ", assignTo='" + assignTo + '\'' +
                ", status='" + status + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", itemDesc='" + itemDesc + '\'' +
                ", itemUnixtime='" + itemUnixtime + '\'' +
                ", images=" + images +
                '}';
    }
}
