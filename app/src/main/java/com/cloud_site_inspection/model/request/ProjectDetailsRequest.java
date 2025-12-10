package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class ProjectDetailsRequest implements Serializable {

    @SerializedName("project_id")
    private int projectId;

    @SerializedName("user_id")
    private int userId;

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "ProjectDetailsRequest{" +
                "projectId=" + projectId +
                ", userId=" + userId +
                '}';
    }
}
