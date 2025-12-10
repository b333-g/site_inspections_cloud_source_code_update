package com.cloud_site_inspection.model.response;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SnagDetailsItemImages {

    @SerializedName("img_id")
    @Expose
    private String imgId;

    @SerializedName("item_id")
    @Expose
    private String itemId;

    @SerializedName("img_name")
    @Expose
    private String imgName;

    @SerializedName("img_url")
    @Expose
    private String imgUrl;

    public String getImgId() {
        return imgId;
    }

    public void setImgId(String imgId) {
        this.imgId = imgId;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getImgName() {
        return imgName;
    }

    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    @Override
    public String toString() {
        return "SnagDetailsItemImages{" +
                "imgId='" + imgId + '\'' +
                ", itemId='" + itemId + '\'' +
                ", imgName='" + imgName + '\'' +
                ", imgUrl='" + imgUrl + '\'' +
                '}';
    }
}
