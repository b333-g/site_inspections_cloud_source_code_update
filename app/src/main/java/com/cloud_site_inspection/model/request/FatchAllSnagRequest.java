package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class FatchAllSnagRequest implements Serializable {

    @SerializedName("project_id")
    private int projectId;

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    @Override
    public String toString() {
        return "FatchAllSnagRequest{" +
                "projectId=" + projectId +
                '}';
    }
}
