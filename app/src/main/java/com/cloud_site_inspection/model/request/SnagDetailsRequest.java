package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

public class SnagDetailsRequest {

    @SerializedName("item_id")
    private int itemId;

    @SerializedName("project_id")
    private int projectId;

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

    @Override
    public String toString() {
        return "SnagDetailsRequest{" +
                "itemId=" + itemId +
                ", projectId=" + projectId +
                '}';
    }
}
