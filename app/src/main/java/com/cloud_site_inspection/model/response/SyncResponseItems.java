package com.cloud_site_inspection.model.response;

import com.google.gson.annotations.SerializedName;

public class SyncResponseItems {

    @SerializedName("Snag_id")
    private String snagId;

    @SerializedName("Project_id")
    private int projectId;

    @SerializedName("snag_server_id")
    private String snagServerid;

    public String getSnagId() {
        return snagId;
    }

    public void setSnagId(String snagId) {
        this.snagId = snagId;
    }

    public int getProjctId() {
        return projectId;
    }

    public void setProjctId(int projectId) {
        this.projectId = projectId;
    }

    public String getSnagServerid() {
        return snagServerid;
    }

    public void setSnagServerid(String snagServerid) {
        this.snagServerid = snagServerid;
    }



    @Override
    public String toString() {
        return "SyncResponseItems{" +
                "Snag_id:'" + snagId + '\'' +
                "Project_id:'" + projectId + '\'' +
                ",snag_server_id :'" + snagServerid + '\'' +
                '}';
    }

}
