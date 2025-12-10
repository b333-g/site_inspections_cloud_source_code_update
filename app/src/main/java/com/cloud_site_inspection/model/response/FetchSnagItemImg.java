package com.cloud_site_inspection.model.response;

import com.google.gson.annotations.SerializedName;

public class FetchSnagItemImg {

    @SerializedName("image_id")
    private String imageId;

    @SerializedName("img_name")
    private String imgName;

    @SerializedName("img_url")
    private String imgUrl;

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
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
        return "FetchSnagItemImg{" +
                "imageId='" + imageId + '\'' +
                ", imgName='" + imgName + '\'' +
                ", imgUrl='" + imgUrl + '\'' +
                '}';
    }
}
