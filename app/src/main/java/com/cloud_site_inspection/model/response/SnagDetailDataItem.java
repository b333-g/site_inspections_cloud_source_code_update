package com.cloud_site_inspection.model.response;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SnagDetailDataItem {

    @SerializedName("item_id")
    @Expose
    private String itemId;

    @SerializedName("p_id")
    @Expose
    private String projectId;

    @SerializedName("snag_serverid")
    @Expose
    private String snagServerId;

    @SerializedName("p_name")
    @Expose
    private String projectName;

    @SerializedName("raised_date")
    @Expose
    private String raisedDate;

    @SerializedName("due_date")
    @Expose
    private String dueDate;

    @SerializedName("assign_to")
    @Expose
    private String assignTo;

    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("title")
    @Expose
    private String title;

    @SerializedName("category")
    @Expose
    private String category;

    @SerializedName("item_desc")
    @Expose
    private String itemDesc;

    @SerializedName("item_unix_time")
    @Expose
    private String itemUnixTime;

    @SerializedName("item_imgs")
    @Expose
    private List<SnagDetailsItemImages> itemImagesList;

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getSnagServerId() {
        return snagServerId;
    }

    public void setSnagServerId(String snagServerId) {
        this.snagServerId = snagServerId;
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

    public String getItemUnixTime() {
        return itemUnixTime;
    }

    public void setItemUnixTime(String itemUnixTime) {
        this.itemUnixTime = itemUnixTime;
    }

    public List<SnagDetailsItemImages> getItemImagesList() {
        return itemImagesList;
    }

    public void setItemImagesList(List<SnagDetailsItemImages> itemImagesList) {
        this.itemImagesList = itemImagesList;
    }

    @Override
    public String toString() {
        return "SnagDetailDataItem{" +
                "itemId='" + itemId + '\'' +
                ", projectId='" + projectId + '\'' +
                ", snagServerId='" + snagServerId + '\'' +
                ", projectName='" + projectName + '\'' +
                ", raisedDate='" + raisedDate + '\'' +
                ", dueDate='" + dueDate + '\'' +
                ", assignTo='" + assignTo + '\'' +
                ", status='" + status + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", itemDesc='" + itemDesc + '\'' +
                ", itemUnixTime='" + itemUnixTime + '\'' +
                ", itemImagesList=" + itemImagesList +
                '}';
    }
}
