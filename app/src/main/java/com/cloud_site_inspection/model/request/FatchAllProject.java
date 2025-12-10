package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class FatchAllProject implements Serializable {

    @SerializedName("u_id")
    private String userId;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
