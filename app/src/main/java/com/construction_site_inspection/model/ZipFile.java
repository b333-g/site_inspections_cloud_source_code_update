package com.construction_site_inspection.model;


public class ZipFile {

    private String zipFileName;
    private int zipId;
    private String zipProjectId;
    private String zipFilePath;
    private String zipFileDate;

    public String getZipFileName() {
        return zipFileName;
    }

    public void setZipFileName(String zipFileName) {
        this.zipFileName = zipFileName;
    }

    public int getZipId() {
        return zipId;
    }

    public void setZipId(int zipId) {
        this.zipId = zipId;
    }

    public String getZipProjectId() {
        return zipProjectId;
    }

    public void setZipProjectId(String zipProjectId) {
        this.zipProjectId = zipProjectId;
    }

    public String getZipFilePath() {
        return zipFilePath;
    }

    public void setZipFilePath(String zipFilePath) {
        this.zipFilePath = zipFilePath;
    }

    public String getZipFileDate() {
        return zipFileDate;
    }

    public void setZipFileDate(String zipFileDate) {
        this.zipFileDate = zipFileDate;
    }
}
