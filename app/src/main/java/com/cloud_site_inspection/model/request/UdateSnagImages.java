package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

public class UdateSnagImages {

    @SerializedName("image_id")
    private int imagId;

    @SerializedName("item_id")
    private int itemId;

    @SerializedName("images_data")
    private String imgData;

    public int getImagId() {
        return imagId;
    }

    public void setImagId(int imagId) {
        this.imagId = imagId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getImgData() {
        return imgData;
    }

    public void setImgData(String imgData) {
        this.imgData = imgData;
    }

    @Override
    public String toString() {
        return "UdateSnagImages{" +
                "imagId=" + imagId +
                ", itemId=" + itemId +
                ", imgData='" + imgData + '\'' +
                '}';
    }
}
