package com.cloud_site_inspection.model.request;

import com.google.gson.annotations.SerializedName;

public class ImagesItem{

	@SerializedName("images_data")
	private String imagesData;

	public void setImagesData(String imagesData){
		this.imagesData = imagesData;
	}

	public String getImagesData(){
		return imagesData;
	}

	@Override
 	public String toString(){
		return 
			"ImagesItem{" + 
			"images_data = '" + imagesData + '\'' + 
			"}";
		}
}