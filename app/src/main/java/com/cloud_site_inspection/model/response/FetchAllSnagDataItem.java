package com.cloud_site_inspection.model.response;

import com.cloud_site_inspection.model.request.ImagesItem;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.util.List;


public class FetchAllSnagDataItem {

    @SerializedName("items_list")
    private List<FetchSnagItemList> fetchSnagItemLists;

    public List<FetchSnagItemList> getFetchSnagItemLists() {
        return fetchSnagItemLists;
    }

    public void setFetchSnagItemLists(List<FetchSnagItemList> fetchSnagItemLists) {
        this.fetchSnagItemLists = fetchSnagItemLists;
    }

    @Override
    public String toString() {
        return "FetchAllSnagDataItem{" +
                "fetchSnagItemLists=" + fetchSnagItemLists +
                '}';
    }
}
