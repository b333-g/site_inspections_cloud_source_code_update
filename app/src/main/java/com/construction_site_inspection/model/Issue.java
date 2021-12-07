package com.construction_site_inspection.model;


import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Issue implements Serializable {

    private  int projectId;
    private  int issueId;

    @SerializedName("projectName")
    private String projectName;

    @SerializedName("issueTitle")
    private String issueTitle;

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


    @SerializedName("issueImageTwoName")
    private String issueImageTwoName;

    @SerializedName("issueImageThreeName")
    private String issueImageThreeName;

    @SerializedName("issueImageFourName")
    private String issueImageFourName;

    @SerializedName("issueImageFiveName")
    private String issueImageFiveName;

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

    @SerializedName("issueReference")
    private String issueReference;



    public String getIssueImageThreeName() {
        return issueImageThreeName;
    }

    public void setIssueImageThreeName(String issueImageThreeName) {
        this.issueImageThreeName = issueImageThreeName;
    }

    public String getIssueReference() {
        return issueReference;
    }

    public void setIssueReference(String issueReference) {
        this.issueReference = issueReference;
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

    @Override
    public String toString() {
        return  issueAssignTo ;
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
}
