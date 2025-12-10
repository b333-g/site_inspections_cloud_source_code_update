package com.cloud_site_inspection.model.request;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class SnagInfoItem{

	@SerializedName("snag_serverid")
	private String snagServerid;

	@SerializedName("raised_date")
	private String raisedDate;

	@SerializedName("item_unix_time")
	private String itemUnixTime;

	@SerializedName("images")
	private List<ImagesItem> images;

	@SerializedName("item_desc")
	private String itemDesc;

	@SerializedName("p_name")
	private String pName;

	@SerializedName("assign_to")
	private String assignTo;

	@SerializedName("due_date")
	private String dueDate;

	@SerializedName("title")
	private String title;

	@SerializedName("category")
	private String category;

	@SerializedName("status")
	private String status;


	public void setSnagServerid(String snagServerid){
		this.snagServerid = snagServerid;
	}

	public String getSnagServerid(){
		return snagServerid;
	}

	public void setRaisedDate(String raisedDate){
		this.raisedDate = raisedDate;
	}

	public String getRaisedDate(){
		return raisedDate;
	}

	public void setItemUnixTime(String itemUnixTime){
		this.itemUnixTime = itemUnixTime;
	}

	public String getItemUnixTime(){
		return itemUnixTime;
	}

	public void setImages(List<ImagesItem> images){
		this.images = images;
	}

	public List<ImagesItem> getImages(){
		return images;
	}

	public void setItemDesc(String itemDesc){
		this.itemDesc = itemDesc;
	}

	public String getItemDesc(){
		return itemDesc;
	}

	public void setPName(String pName){
		this.pName = pName;
	}

	public String getPName(){
		return pName;
	}

	public void setAssignTo(String assignTo){
		this.assignTo = assignTo;
	}

	public String getAssignTo(){
		return assignTo;
	}

	public void setDueDate(String dueDate){
		this.dueDate = dueDate;
	}

	public String getDueDate(){
		return dueDate;
	}

	public void setTitle(String title){
		this.title = title;
	}

	public String getTitle(){
		return title;
	}

	public void setCategory(String category){
		this.category = category;
	}

	public String getCategory(){
		return category;
	}

	public void setStatus(String status){
		this.status = status;
	}

	public String getStatus(){
		return status;
	}

	@Override
 	public String toString(){
		return 
			"SnagInfoItem{" + 
			"snag_serverid = '" + snagServerid + '\'' + 
			",raised_date = '" + raisedDate + '\'' + 
			",item_unix_time = '" + itemUnixTime + '\'' + 
			",images = '" + images + '\'' + 
			",item_desc = '" + itemDesc + '\'' + 
			",p_name = '" + pName + '\'' + 
			",assign_to = '" + assignTo + '\'' + 
			",due_date = '" + dueDate + '\'' + 
			",title = '" + title + '\'' + 
			",category = '" + category + '\'' + 
			",status = '" + status + '\'' + 
			"}";
		}
}