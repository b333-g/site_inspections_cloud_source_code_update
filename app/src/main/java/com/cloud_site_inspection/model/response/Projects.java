package com.cloud_site_inspection.model.response;

import com.cloud_site_inspection.model.Response;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;


public class Projects extends Response {

    @SerializedName("data")
    private Data getDataList;

    public Data getGetDataList() {
        return getDataList;
    }

    public void setGetDataList(Data getDataList) {
        this.getDataList = getDataList;
    }


    public class Data implements Serializable {

        @SerializedName("project_list")
        private List<ProjectInfo> projectInfoList;


        public List<ProjectInfo> getProjectInfoList() {
            return projectInfoList;
        }

        public void setProjectInfoList(List<ProjectInfo> projectInfoList) {
            this.projectInfoList = projectInfoList;
        }
    }


    public class ProjectInfo implements Serializable {

        @SerializedName("p_id")
        private String projectId;

        @SerializedName("u_id")
        private String userId;

        @SerializedName("project_code")
        private String projectCode;

        public String getProjectCode() {
            return projectCode;
        }

        public void setProjectCode(String projectCode) {
            this.projectCode = projectCode;
        }

        @SerializedName("p_site_id")
        private String projectSiteId;

        @SerializedName("p_img")
        private String projectImageName;

        @SerializedName("p_img_url")
        private String projectImagePath;

        @SerializedName("create_date")
        private String date;

        @SerializedName("p_name")
        private String projectName;

        @SerializedName("p_status")
        private String projectStatus;

        @SerializedName("server_id")
        private String serverId;

        @SerializedName("total_snag")
        private String totalIssue;

        @SerializedName("p_desc")
        private String projectDis;

        @SerializedName("p_loca")
        private String projectLocation;

        @SerializedName("p_s_map_img")
        private String siteMapImageName;

        @SerializedName("p_owner_name")
        private String homeOwner;

        @SerializedName("projectImage")
        private byte[] projectImage;

        @SerializedName("siteMapImage")
        private byte[] siteMapImage;

        @SerializedName("p_s_map_img_url")
        private String siteMapImagePath;

        @SerializedName("muniId")
        private String muniId;

        @SerializedName("muniName")
        private String muniName;

        @SerializedName("p_unix_time")
        private String projectCurrentTime;

        @SerializedName("permit")
        private String permit;

        @SerializedName("strSelectedCategoryId")
        private  String strSelectedCategoryId;



        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getProjectName() {
            return projectName;
        }

        public void setProjectName(String projectName) {
            this.projectName = projectName;
        }

        public String getProjectLocation() {
            return projectLocation;
        }

        public void setProjectLocation(String projectLocation) {
            this.projectLocation = projectLocation;
        }

        public byte[] getProjectImage() {
            return projectImage;
        }

        public void setProjectImage(byte[] projectImage) {
            this.projectImage = projectImage;
        }

        public byte[] getSiteMapImage() {
            return siteMapImage;
        }

        public void setSiteMapImage(byte[] siteMapImage) {
            this.siteMapImage = siteMapImage;
        }

        public String getProjectImageName() {
            return projectImageName;
        }

        public void setProjectImageName(String projectImageName) {
            this.projectImageName = projectImageName;
        }

        public String getProjectImagePath() {
            return projectImagePath;
        }

        public void setProjectImagePath(String projectImagePath) {
            this.projectImagePath = projectImagePath;
        }

        public String getSiteMapImageName() {
            return siteMapImageName;
        }

        public void setSiteMapImageName(String siteMapImageName) {
            this.siteMapImageName = siteMapImageName;
        }

        public String getSiteMapImagePath() {
            return siteMapImagePath;
        }

        public void setSiteMapImagePath(String siteMapImagePath) {
            this.siteMapImagePath = siteMapImagePath;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getProjectSiteId() {
            return projectSiteId;
        }

        public void setProjectSiteId(String projectSiteId) {
            this.projectSiteId = projectSiteId;
        }

        public String getProjectDis() {
            return projectDis;
        }

        public void setProjectDis(String projectDis) {
            this.projectDis = projectDis;
        }

        public String getTotalIssue() {
            return totalIssue;
        }

        public void setTotalIssue(String totalIssue) {
            this.totalIssue = totalIssue;
        }

        public String getMuniId() {
            return muniId;
        }

        public void setMuniId(String muniId) {
            this.muniId = muniId;
        }

        public String getMuniName() {
            return muniName;
        }

        public void setMuniName(String muniName) {
            this.muniName = muniName;
        }

        public String getHomeOwner() {
            return homeOwner;
        }

        public void setHomeOwner(String homeOwner) {
            this.homeOwner = homeOwner;
        }

        public String getProjectCurrentTime() {
            return projectCurrentTime;
        }

        public void setProjectCurrentTime(String projectCurrentTime) {
            this.projectCurrentTime = projectCurrentTime;
        }

        public String getProjectStatus() {
            return projectStatus;
        }

        public void setProjectStatus(String projectStatus) {
            this.projectStatus = projectStatus;
        }

        public String getServerId() {
            return serverId;
        }

        public void setServerId(String serverId) {
            this.serverId = serverId;
        }

        public String getPermit() {
            return permit;
        }

        public void setPermit(String permit) {
            this.permit = permit;
        }

        public String getStrSelectedCategoryId() {
            return strSelectedCategoryId;
        }

        public void setStrSelectedCategoryId(String strSelectedCategoryId) {
            this.strSelectedCategoryId = strSelectedCategoryId;
        }



        @Override
        public String toString() {
            return "data{" +
                    "p_id:'" + projectId + '\'' +
                    "u_id:'" + userId + '\'' +
                    ",p_site_id :'" + projectSiteId + '\'' +
                    ",p_image :'" + projectImageName + '\'' +
                    ",p_image_url :'" + projectImagePath + '\'' +
                    ",create_date:'" + date + '\'' +
                    ",p_name:'" + projectName + '\'' +
                    ",total_snag:'" + totalIssue + '\'' +
                    ",p_description:'" + projectDis + '\'' +
                    ",p_location:'" + projectLocation + '\'' +
                    ",p_current_time:'" + projectCurrentTime + '\'' +
                    ",p_site_map_image:'" + siteMapImageName + '\'' +
                    ",p_owner_name:'" + homeOwner + '\'' +
                    '}';
        }

        public String getProjectId() {
            return projectId;
        }

        public void setProjectId(String projectId) {
            this.projectId = projectId;
        }
    }
}
