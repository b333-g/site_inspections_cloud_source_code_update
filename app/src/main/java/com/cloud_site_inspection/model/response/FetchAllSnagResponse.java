package com.cloud_site_inspection.model.response;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FetchAllSnagResponse {


    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private FetchAllSnagDataItem data;

    @Override
    public String toString() {
        return "FetchAllSnagResponse{" +
                "status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public FetchAllSnagDataItem getData() {
        return data;
    }

    public void setData(FetchAllSnagDataItem data) {
        this.data = data;
    }
}
