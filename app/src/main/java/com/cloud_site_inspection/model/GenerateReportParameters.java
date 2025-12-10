package com.cloud_site_inspection.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Date;

/**
 * Created by neha on 18/4/18.
 */

public class GenerateReportParameters {
    String projectName;
    String reportType;
    String issueStatus;
    String imageType;
    String assignTo;
    Date reportDate;
    private int projectId;

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getIssueStatus() {
        return issueStatus;
    }

    public void setIssueStatus(String issueStatus) {
        this.issueStatus = issueStatus;
    }

    public String getImageType() {
        return imageType;
    }

    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    public String getAssignTo() {
        return assignTo;
    }

    public void setAssignTo(String assignTo) {
        this.assignTo = assignTo;
    }

    public Date getReportDate() {
        return reportDate;
    }

    public void setReportDate(Date reportDate) {
        this.reportDate = reportDate;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    @NonNull
    @Override
    public String toString() {
        return "GenerateReportParameters{" +
                "projectId=" + projectId +
                ", projectName='" + projectName + '\'' +
                ", reportType='" + reportType + '\'' +
                ", issueStatus='" + issueStatus + '\'' +
                ", imageType='" + imageType + '\'' +
                ", assignTo='" + assignTo + '\'' +
                ", reportDate='" + reportDate + '\'' +
                '}';
    }
}
