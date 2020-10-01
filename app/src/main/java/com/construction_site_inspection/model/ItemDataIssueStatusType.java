package com.construction_site_inspection.model;


public class ItemDataIssueStatusType {

    String text;
    private String tagId;
    public ItemDataIssueStatusType(String text){
        this.text=text;
    }

    public String getText(){
        return text;
    }

    public String getTagId() {
        return tagId;
    }

    public void setTagId(String tagId) {
        this.tagId = tagId;
    }
}
