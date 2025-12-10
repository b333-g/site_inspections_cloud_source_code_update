package com.cloud_site_inspection.model.request;


import androidx.annotation.NonNull;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class SyncSnagRequest{

	@SerializedName("project_id")
	private int projectId;

	@SerializedName("snag_info")
	private List<SnagInfoItem> snagInfo;

	public void setProjectId(int projectId){
		this.projectId = projectId;
	}

	public int getProjectId(){
		return projectId;
	}

	public void setSnagInfo(List<SnagInfoItem> snagInfo){
		this.snagInfo = snagInfo;
	}

	public List<SnagInfoItem> getSnagInfo(){
		return snagInfo;
	}

	@NonNull
	@Override
 	public String toString(){
		return 
			"SyncSnagRequest{" +
			"project_id = '" + projectId + '\'' + 
			",snag_info = '" + snagInfo + '\'' + 
			"}";
		}
}