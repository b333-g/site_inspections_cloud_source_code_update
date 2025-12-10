package com.cloud_site_inspection.model.response;

import com.cloud_site_inspection.model.Response;
import com.cloud_site_inspection.model.request.SnagInfoItem;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;


public class SyncSnagReponse {

    @SerializedName("status")
    @Expose
    private String status;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("response")
    private List<SyncResponseItems> response;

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

    public void setResponse(List<SyncResponseItems> response){
        this.response = response;
    }

    public List<SyncResponseItems> getResponse(){
        return response;
    }

    @Override
    public String toString(){
        return
                "SyncSnagReponse{" +
                        "status = '" + status + '\'' +
                        ",message = '" + message + '\'' +
                        ",response = '" + response + '\'' +
                        "}";
    }



}
