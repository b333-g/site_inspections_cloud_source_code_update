package com.cloud_site_inspection.model;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Issue implements Serializable {

    private int projectId;
    private int issueId;

    @SerializedName("issueItemId")
    private String issueItemId;

    @SerializedName("projectName")
    private String projectName;

    @SerializedName("issueTitle")
    private String issueTitle;

    @SerializedName("ServerId")
    private String serverId;

    @SerializedName("snagStatus")
    private int snagStatus;

    @SerializedName("issueAssignTo")
    private String issueAssignTo;

    @SerializedName("issueStatus")
    private String issueStatus;

    @SerializedName("issueCategory")
    private String issueCategory;

    @SerializedName("issueDateRaised")
    private String issueDateRaised;

    @SerializedName("issueDateFix")
    private String issueDateFix;

    @SerializedName("issueDes")
    private String issueDes;

    @SerializedName("issueImageOneName")
    private String issueImageOneName;

    @SerializedName("issueImageOneId")
    private String issueImageOneId;

    @SerializedName("issueImageTwoName")
    private String issueImageTwoName;

    @SerializedName("issueImageTwoId")
    private String issueImageTwoId;

    @SerializedName("issueImageThreeName")
    private String issueImageThreeName;

    @SerializedName("issueImageThreeId")
    private String issueImageThreeId;

    @SerializedName("issueImageFourName")
    private String issueImageFourName;

    @SerializedName("issueImageFourId")
    private String issueImageFourId;

    @SerializedName("issueImageFiveName")
    private String issueImageFiveName;

    @SerializedName("issueImageFiveId")
    private String issueImageFiveId;

    @SerializedName("issueImagePathOne")
    private String issueImagePathOne;

    @SerializedName("issueImagePathTwo")
    private String issueImagePathTwo;

    @SerializedName("issueImagePathThree")
    private String issueImagePathThree;

    @SerializedName("issueImagePathFour")
    private String issueImagePathFour;

    @SerializedName("issueImagePathFive")
    private String issueImagePathFive;

    @SerializedName("issueOrderId")
    private int issueOrderId;

    public String getIssueItemId() {
        return issueItemId;
    }

    public void setIssueItemId(String issueItemId) {
        this.issueItemId = issueItemId;
    }

    public String getIssueImageOneId() {
        return issueImageOneId;
    }

    public void setIssueImageOneId(String issueImageOneId) {
        this.issueImageOneId = issueImageOneId;
    }

    public String getIssueImageTwoId() {
        return issueImageTwoId;
    }

    public void setIssueImageTwoId(String issueImageTwoId) {
        this.issueImageTwoId = issueImageTwoId;
    }

    public String getIssueImageThreeId() {
        return issueImageThreeId;
    }

    public void setIssueImageThreeId(String issueImageThreeId) {
        this.issueImageThreeId = issueImageThreeId;
    }

    public String getIssueImageFourId() {
        return issueImageFourId;
    }

    public void setIssueImageFourId(String issueImageFourId) {
        this.issueImageFourId = issueImageFourId;
    }

    public String getIssueImageFiveId() {
        return issueImageFiveId;
    }

    public void setIssueImageFiveId(String issueImageFiveId) {
        this.issueImageFiveId = issueImageFiveId;
    }

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    public int getSnagStatus() {
        return snagStatus;
    }

    public void setSnagStatus(int snagStatus) {
        this.snagStatus = snagStatus;
    }

    public String getIssueImageThreeName() {
        return issueImageThreeName;
    }

    public void setIssueImageThreeName(String issueImageThreeName) {
        this.issueImageThreeName = issueImageThreeName;
    }

    public String getIssueImageFourName() {
        return issueImageFourName;
    }

    public void setIssueImageFourName(String issueImageFourName) {
        this.issueImageFourName = issueImageFourName;
    }

    public String getIssueImageFiveName() {
        return issueImageFiveName;
    }

    public void setIssueImageFiveName(String issueImageFiveName) {
        this.issueImageFiveName = issueImageFiveName;
    }

    public String getIssueImagePathThree() {
        return issueImagePathThree;
    }

    public void setIssueImagePathThree(String issueImagePathThree) {
        this.issueImagePathThree = issueImagePathThree;
    }

    public String getIssueImagePathFour() {
        return issueImagePathFour;
    }

    public void setIssueImagePathFour(String issueImagePathFour) {
        this.issueImagePathFour = issueImagePathFour;
    }

    public String getIssueImagePathFive() {
        return issueImagePathFive;
    }

    public void setIssueImagePathFive(String issueImagePathFive) {
        this.issueImagePathFive = issueImagePathFive;
    }

    public String getIssueTitle() {
        return issueTitle;
    }

    public void setIssueTitle(String issueTitle) {
        this.issueTitle = issueTitle;
    }

    public String getIssueAssignTo() {
        return issueAssignTo;
    }

    public void setIssueAssignTo(String issueAssignTo) {
        this.issueAssignTo = issueAssignTo;
    }

    public String getIssueStatus() {
        return issueStatus;
    }

    public void setIssueStatus(String issueStatus) {
        this.issueStatus = issueStatus;
    }

    public String getIssueDateRaised() {
        return issueDateRaised;
    }

    public void setIssueDateRaised(String issueDateRaised) {
        this.issueDateRaised = issueDateRaised;
    }

    public String getIssueDateFix() {
        return issueDateFix;
    }

    public void setIssueDateFix(String issueDateFix) {
        this.issueDateFix = issueDateFix;
    }

    public String getIssueDes() {
        return issueDes;
    }

    public void setIssueDes(String issueDes) {
        this.issueDes = issueDes;
    }

    public String getIssueImageOneName() {
        return issueImageOneName;
    }

    public void setIssueImageOneName(String issueImageOneName) {
        this.issueImageOneName = issueImageOneName;
    }

    public String getIssueImageTwoName() {
        return issueImageTwoName;
    }

    public void setIssueImageTwoName(String issueImageTwoName) {
        this.issueImageTwoName = issueImageTwoName;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public int getIssueId() {
        return issueId;
    }

    public void setIssueId(int issueId) {
        this.issueId = issueId;
    }

    public String getIssueCategory() {
        return issueCategory;
    }

    public void setIssueCategory(String issueCategory) {
        this.issueCategory = issueCategory;
    }

    public String getIssueImagePathTwo() {
        return issueImagePathTwo;
    }

    public void setIssueImagePathTwo(String issueImagePathTwo) {
        this.issueImagePathTwo = issueImagePathTwo;
    }

    public String getIssueImagePathOne() {
        return issueImagePathOne;
    }

    public void setIssueImagePathOne(String issueImagePathOne) {
        this.issueImagePathOne = issueImagePathOne;
    }

    public int getIssueOrderId() {
        return issueOrderId;
    }

    public int setIssueOrderId(int issueOrderId) {
        this.issueOrderId = issueOrderId;
        return issueOrderId;
    }

    // Do not change otherwise issue occur in report generate
    @NonNull
    @Override
    public String toString() {
        return issueAssignTo;
    }


    public String toStringIssue() {
        return "Issue{" +
                "projectId=" + projectId +
                ", issueId='" + issueId + '\'' +
                ", issueItemId='" + issueItemId + '\'' +
                ", projectName='" + projectName + '\'' +
                ", issueTitle='" + issueTitle + '\'' +
                ", serverId='" + serverId + '\'' +
                ", snagStatus='" + snagStatus + '\'' +
                ", issueAssignTo='" + issueAssignTo + '\'' +
                ", issueStatus='" + issueStatus + '\'' +
                ", issueCategory='" + issueCategory + '\'' +
                ", issueDateRaised='" + issueDateRaised + '\'' +
                ", issueDateFix='" + issueDateFix + '\'' +
                ", issueDes='" + issueDes + '\'' +
                ", issueImageOneName='" + issueImageOneName + '\'' +
                ", issueImageOneId='" + issueImageOneId + '\'' +
                ", issueImageTwoName='" + issueImageTwoName + '\'' +
                ", issueImageTwoId='" + issueImageTwoId + '\'' +
                ", issueImageThreeName='" + issueImageThreeName + '\'' +
                ", issueImageThreeId=" + issueImageThreeId +
                ", issueImageFourName='" + issueImageFourName + '\'' +
                ", issueImageFourId='" + issueImageFourId + '\'' +
                ", issueImageFiveName='" + issueImageFiveName + '\'' +
                ", issueImageFiveId='" + issueImageFiveId + '\'' +
                ", issueImagePathOne='" + issueImagePathOne + '\'' +
                ", issueImagePathTwo='" + issueImagePathTwo + '\'' +
                ", issueImagePathThree='" + issueImagePathThree + '\'' +
                ", issueImagePathFour='" + issueImagePathFour + '\'' +
                ", issueImagePathFive=" + issueImagePathFive +
                ", issueOrderId='" + issueOrderId + '\'' +
                '}';
    }
}
