package com.cloud_site_inspection.model.response;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class UserLoginData {
    @SerializedName("u_id")
    @Expose
    private String uId;
    @SerializedName("u_name")
    @Expose
    private String uName;
    @SerializedName("u_email")
    @Expose
    private String uEmail;
    @SerializedName("u_password")
    @Expose
    private String uPassword;
    @SerializedName("u_contact")
    @Expose
    private String uContact;
    @SerializedName("u_country")
    @Expose
    private String uCountry;
    @SerializedName("u_address")
    @Expose
    private String uAddress;
    @SerializedName("u_img")
    @Expose
    private String uImg;
    @SerializedName("u_img_url")
    @Expose
    private String uImgUrl;
    @SerializedName("u_time_zone")
    @Expose
    private String uTimeZone;
    @SerializedName("access_token")
    @Expose
    private String accessToken;
    @SerializedName("access_token_time")
    @Expose
    private String accessTokenTime;

    public String getUId() {
        return uId;
    }

    public void setUId(String uId) {
        this.uId = uId;
    }

    public String getUName() {
        return uName;
    }

    public void setUName(String uName) {
        this.uName = uName;
    }

    public String getUEmail() {
        return uEmail;
    }

    public void setUEmail(String uEmail) {
        this.uEmail = uEmail;
    }

    public String getUPassword() {
        return uPassword;
    }

    public void setUPassword(String uPassword) {
        this.uPassword = uPassword;
    }

    public String getUContact() {
        return uContact;
    }

    public void setUContact(String uContact) {
        this.uContact = uContact;
    }

    public String getUCountry() {
        return uCountry;
    }

    public void setUCountry(String uCountry) {
        this.uCountry = uCountry;
    }

    public String getUAddress() {
        return uAddress;
    }

    public void setUAddress(String uAddress) {
        this.uAddress = uAddress;
    }

    public Object getUImg() {
        return uImg;
    }

    public void setUImg(String uImg) {
        this.uImg = uImg;
    }

    public String getUImgUrl() {
        return uImgUrl;
    }

    public void setUImgUrl(String uImgUrl) {
        this.uImgUrl = uImgUrl;
    }

    public String getUTimeZone() {
        return uTimeZone;
    }

    public void setUTimeZone(String uTimeZone) {
        this.uTimeZone = uTimeZone;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getAccessTokenTime() {
        return accessTokenTime;
    }

    public void setAccessTokenTime(String accessTokenTime) {
        this.accessTokenTime = accessTokenTime;
    }
}
