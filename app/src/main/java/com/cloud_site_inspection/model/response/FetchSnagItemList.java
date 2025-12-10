package com.cloud_site_inspection.model.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class FetchSnagItemList {

    @SerializedName("item_id")
    private String itemId;

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    @SerializedName("p_id")
    private String projectId;

    @SerializedName("snag_serverid")
    private String snagSerId;

    @SerializedName("p_name")
    private String pName;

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


    @SerializedName("item_imgs")
    private List<FetchSnagItemImg> itemImgs;


    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getSnagSerId() {
        return snagSerId;
    }

    public void setSnagSerId(String snagSerId) {
        this.snagSerId = snagSerId;
    }

    public String getpName() {
        return pName;
    }

    public void setpName(String pName) {
        this.pName = pName;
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

    public List<FetchSnagItemImg> getItemImgs() {
        return itemImgs;
    }

    public void setItemImgs(List<FetchSnagItemImg> itemImgs) {
        this.itemImgs = itemImgs;
    }
    @Override
    public String toString() {
        return "FetchSnagItemList{" +
                "itemId='" + itemId + '\'' +
                ", projectId='" + projectId + '\'' +
                ", snagSerId='" + snagSerId + '\'' +
                ", pName='" + pName + '\'' +
                ", raisedDate='" + raisedDate + '\'' +
                ", dueDate='" + dueDate + '\'' +
                ", assignTo='" + assignTo + '\'' +
                ", status='" + status + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", itemDesc='" + itemDesc + '\'' +
                ", itemUnixtime='" + itemUnixtime + '\'' +
                ", itemImgs=" + itemImgs +
                '}';
    }
}
