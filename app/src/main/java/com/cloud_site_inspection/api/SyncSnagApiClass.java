package com.cloud_site_inspection.api;

import android.content.Context;
import android.os.AsyncTask;
import android.widget.Toast;

import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.Issue;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.model.request.FatchAllSnagRequest;
import com.cloud_site_inspection.model.request.ImagesItem;
import com.cloud_site_inspection.model.request.SnagInfoItem;
import com.cloud_site_inspection.model.request.SyncSnagRequest;
import com.cloud_site_inspection.model.response.FetchAllSnagDataItem;
import com.cloud_site_inspection.model.response.FetchAllSnagResponse;
import com.cloud_site_inspection.model.response.FetchSnagItemImg;
import com.cloud_site_inspection.model.response.FetchSnagItemList;
import com.cloud_site_inspection.model.response.SyncResponseItems;
import com.cloud_site_inspection.model.response.SyncSnagReponse;
import com.cloud_site_inspection.util.LogUtil;
import com.google.gson.Gson;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

import static com.cloud_site_inspection.util.Util.getBase64images;

import androidx.annotation.NonNull;

public class SyncSnagApiClass {

    static String serverId;

    public static void setSyncSnagApi(Issue obj, final Context context) {
        long unixTime = System.currentTimeMillis() / 1000L;
        SyncSnagRequest mProject = new SyncSnagRequest();
        mProject.setProjectId(obj.getProjectId());
        List<SnagInfoItem> snagInfoList = new ArrayList<>();
        SnagInfoItem mSnaginfo = new SnagInfoItem();
        mSnaginfo.setPName(obj.getProjectName());
        String[] parts = obj.getIssueDateRaised().split("-");
        String ddR = parts[0];
        String mmR = parts[1];
        String yyyyR = parts[2]; //2020/02/12
        String DateR = yyyyR + "-" + mmR + "-" + ddR;
        mSnaginfo.setRaisedDate(DateR);
        //String[] partsf = obj.getIssueDateFix().split("-");
        //String ddF = partsf[0];
        //String mmF = partsf[1];
        //String yyyyF = partsf[2]; //2020/02/12
        String DateF = yyyyR + "-" + mmR + "-" + ddR;
        mSnaginfo.setDueDate(DateF);
        mSnaginfo.setAssignTo(obj.getIssueAssignTo());
        mSnaginfo.setStatus(obj.getIssueStatus());
        mSnaginfo.setTitle(obj.getIssueTitle());
        mSnaginfo.setCategory(obj.getIssueCategory());
        mSnaginfo.setSnagServerid(obj.getServerId());
        mSnaginfo.setItemDesc(obj.getIssueDes());
        mSnaginfo.setItemUnixTime(String.valueOf(unixTime));
        serverId = obj.getServerId();
        snagInfoList.add(mSnaginfo);
        List<ImagesItem> imagesList = new ArrayList<>();
        ImagesItem mImages = new ImagesItem();

        if (!obj.getIssueImageOneName().equals("issueImageOne")) {
            mImages.setImagesData("," + getBase64images(obj.getIssueImagePathOne() + "/") + obj.getIssueImageOneName());
        }

        if (!obj.getIssueImageTwoName().equals("issueImageTwo")) {
            mImages.setImagesData("," + getBase64images(obj.getIssueImagePathTwo() + "/") + obj.getIssueImageTwoName());
        }

        if (!obj.getIssueImageThreeName().equals("issueImageThree")) {
            mImages.setImagesData("," + getBase64images(obj.getIssueImagePathThree() + "/") + obj.getIssueImageThreeName());
        }

        if (!obj.getIssueImageFourName().equals("issueImageFour")) {
            mImages.setImagesData("," + getBase64images(obj.getIssueImagePathFive() + "/") + obj.getIssueImageFourName());
        }

        if (!obj.getIssueImageFourName().equals("issueImageFive")) {
            mImages.setImagesData("," + getBase64images(obj.getIssueImagePathFive() + "/") + obj.getIssueImageFiveName());
        }

        imagesList.add(mImages);
        mSnaginfo.setImages(imagesList);
        snagInfoList.add(mSnaginfo);
        mProject.setSnagInfo(snagInfoList);
        /*String json = new Gson().toJson(mProject);
        LogUtil.printLog("syncSnagreq", "syncSnag: " + json);*/

        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<SyncSnagReponse> call = customerDetailAPI.setProjectSyncSnag(mProject);
        call.enqueue(new Callback<SyncSnagReponse>() {
            @Override
            public void onResponse(@NonNull Call<SyncSnagReponse> call, @NonNull retrofit2.Response<SyncSnagReponse> response) {
                try {
                    //dismissProgressDialog();
                    if (response.body() != null) {
                        SyncSnagReponse addRecordResponse = response.body();
                        Toast.makeText(context, addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            LocalDatabase.getInstance().updateSnagSyncStatus(serverId, 1);
                            List<SyncResponseItems> resData = addRecordResponse.getResponse();
                            for (int i = 0; i < resData.size(); i++) {
                                LocalDatabase.getInstance().updateSnagData(
                                        serverId, resData.get(i).getSnagId(),
                                        String.valueOf(resData.get(i).getProjctId()),
                                        resData.get(i).getSnagServerid()
                                );
                            }
                        } else {
                            LocalDatabase.getInstance().updateSnagSyncStatus(serverId, 0);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<SyncSnagReponse> call, @NonNull Throwable t) {
                // dismissProgressDialog();
                Toast.makeText(context, "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static void fetchSnagFromServer(List<Project> projectInfoList, Context context) {
        if (projectInfoList != null) {
            for (int i = 0; i < projectInfoList.size(); i++) {
                if ((projectInfoList.get(i).getNewProjectId() != null) || projectInfoList.get(i).getNewProjectId().equalsIgnoreCase("0")) {
                    new fetchSnagTask().execute(projectInfoList.get(i).getNewProjectId());
                }
            }
        }
        LogUtil.printLog("proInfoDataForSnag---", projectInfoList);
        // LogUtil.printLog("serverSnagList---", serverSnagList);
    }

  /*  public static class fetchSnagTask extends AsyncTask<String, Void, String> {
        // List<FetchSnagItemList> lisRes = new ArrayList<>();

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            //showProgressDialog();
        }

        @Override
        protected String doInBackground(@NotNull String... params) {
            // showProgressDialog();

            // new fethSnagTask().execute(projectInfoList.get(i).getNewProjectId());
            FatchAllSnagRequest user = new FatchAllSnagRequest();
            user.setProjectId(Integer.parseInt(params[0]));
            String json = new Gson().toJson(user);
            LogUtil.printLog("data", "Fatch all project by user id: " + json);
            Retrofit retrofit = RetrofitUtil.getSimpleApi();
            CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
            Call<FetchAllSnagResponse> call = customerDetailAPI.getSnagListFromServer(user);
            call.enqueue(new Callback<FetchAllSnagResponse>() {
                @Override
                public void onResponse(@NonNull Call<FetchAllSnagResponse> call, @NonNull retrofit2.Response<FetchAllSnagResponse> response) {
                    try {
                        if (response.body() != null) {
                            //  dismissProgressDialog();
                            FetchAllSnagResponse objRes = response.body();
                            LogUtil.printLog("syncSnagResponse", "fetchsnag " + objRes);
                            if (Integer.parseInt(objRes.getStatus()) == 200) {
                                LogUtil.printLog("syncSnagResponse", "fetchsnag " + objRes.getStatus());
                                FetchAllSnagDataItem dataItem = objRes.getData();
                                LogUtil.printLog("syncSnagResponse", "fetchsnag " + dataItem);
                                List<FetchSnagItemList> serverSnagList = dataItem.getFetchSnagItemLists();
                                // SnagAddUpdateInDb(itemLists);
                                LogUtil.printLog("syncSnagResponse", "fetchsnag " + dataItem.getFetchSnagItemLists());
                                //List<Issue> issueLocData = LocalDatabase.getInstance().getAllIssue();
                                //List<Project> mGetProInfo = LocalDatabase.getInstance().getProject();
                                if (serverSnagList != null) {
                                    Issue issue = new Issue();
                                    for (int i = 0; i < serverSnagList.size(); i++) {
                                        issue.setProjectId(Integer.parseInt((serverSnagList.get(i).getProjectId())));
                                        issue.setIssueTitle(serverSnagList.get(i).getTitle());
                                        issue.setIssueAssignTo(serverSnagList.get(i).getAssignTo());
                                        issue.setIssueStatus(serverSnagList.get(i).getStatus());
                                        issue.setIssueCategory(serverSnagList.get(i).getCategory());
                                        issue.setIssueDateRaised(serverSnagList.get(i).getRaisedDate());
                                        issue.setIssueDateFix(serverSnagList.get(i).getDueDate());
                                        issue.setIssueDes(serverSnagList.get(i).getItemDesc());
                                        issue.setIssueItemId(serverSnagList.get(i).getItemId());
                                        issue.setServerId(serverSnagList.get(i).getSnagSerId());
                                        issue.setSnagStatus(1);
                                        List<FetchSnagItemList> itemList = objRes.getData().getFetchSnagItemLists();
                                        LogUtil.printLog("syncSnagResponse", "itemlist " + dataItem.getFetchSnagItemLists());
                                        List<FetchSnagItemImg> itemImgList = itemList.get(i).getItemImgs();
                                        LogUtil.printLog("syncSnagResponse", "itemlist " + itemList.get(i).getItemImgs());
                                        // List<FetchSnagItemImg> kjnj = itemImgList.

                                        // String noImage = "noImage";


                                        // for(int j=0;j<itemImgList.size();j++){

                                        ///data/user/0/com.construction_site_inspection_cloud/app_imageDir


                                        *//*issue.setIssueImageOneName("issueImageOne");
                                        issue.setIssueImagePathOne("");

                                        issue.setIssueImageTwoName("issueImageTwo");
                                        issue.setIssueImagePathTwo("");

                                        issue.setIssueImageThreeName("issueImageThree");
                                        issue.setIssueImagePathThree("");

                                        issue.setIssueImageFourName("issueImageFour");
                                        issue.setIssueImagePathFour("");

                                        issue.setIssueImageFiveName("issueImageFive");
                                        issue.setIssueImagePathFive("");*//*
                                        *//*for(int k=0;k<itemImgList.size();k++){
                                            if(k==0) {
                        issue.setIssueImageOneName(itemImgList.get(k).getImgName());
                        issue.setIssueImagePathOne(itemImgList.get(k).getImgUrl());
                        issue.setIssueImageOneId(itemImgList.get(k).getImageId());
                    }


                    if(k==1) {
                        issue.setIssueImageTwoName(itemImgList.get(k).getImgName());
                        issue.setIssueImagePathTwo(itemImgList.get(k).getImgUrl());
                        issue.setIssueImageTwoId(itemImgList.get(k).getImageId());
                    }

                    if(k==2) {
                        issue.setIssueImageThreeName(itemImgList.get(k).getImgName());
                        issue.setIssueImagePathThree(itemImgList.get(k).getImgUrl());
                        issue.setIssueImageThreeId(itemImgList.get(k).getImageId());
                    }


                    if(k==3) {
                        issue.setIssueImageFourName(itemImgList.get(k).getImgName());
                        issue.setIssueImagePathFour(itemImgList.get(k).getImgUrl());
                        issue.setIssueImageFourId(itemImgList.get(k).getImageId());
                    }

                    if(k==4) {
                        issue.setIssueImageFiveName(itemImgList.get(k).getImgName());
                        issue.setIssueImagePathFive(itemImgList.get(k).getImgUrl());
                        issue.setIssueImageFiveId(itemImgList.get(k).getImageId());
                    }

                }*//*


                                        for (int k = 0; k < itemImgList.size(); k++) {
                                            if (k == 0) {
                                                if (!itemImgList.get(k).getImgName().equals("0item1591932840.jpg")) {
                                                    issue.setIssueImageOneName(itemImgList.get(k).getImgName());
                                                }

                                                issue.setIssueImagePathOne(itemImgList.get(k).getImgUrl());
                                                issue.setIssueImageOneId(itemImgList.get(k).getImageId());
                                                //issue.setIssueImageOneName(itemImgList.get(k).getImgName());
                                            }


                                            if (k == 1) {
                                                if (!itemImgList.get(k).getImgName().equals("1item1591932539.jpg")) {
                                                    issue.setIssueImageTwoName(itemImgList.get(k).getImgName());
                                                }
                                                issue.setIssueImagePathTwo(itemImgList.get(k).getImgUrl());
                                                issue.setIssueImageTwoId(itemImgList.get(k).getImageId());
                                                //  issue.setIssueImageTwoName(itemImgList.get(k).getImgName());
                                            }

                                            if (k == 2) {
                                                if (!itemImgList.get(k).getImgName().equals("2item1591932539.jpg")) {
                                                    issue.setIssueImageThreeName(itemImgList.get(k).getImgName());
                                                }
                                                issue.setIssueImagePathThree(itemImgList.get(k).getImgUrl());
                                                issue.setIssueImageThreeId(itemImgList.get(k).getImageId());
                                                // issue.setIssueImageThreeName(itemImgList.get(k).getImgName());
                                            }

                                            if (k == 3) {
                                                if (!itemImgList.get(k).getImgName().equals("3item1591932539.jpg")) {
                                                    issue.setIssueImageFourName(itemImgList.get(k).getImgName());
                                                }
                                                issue.setIssueImagePathFour(itemImgList.get(k).getImgUrl());
                                                issue.setIssueImageFourId(itemImgList.get(k).getImageId());
                                                // issue.setIssueImageFourName(itemImgList.get(k).getImgName());
                                            }

                                            if (k == 4) {
                                                if (!itemImgList.get(k).getImgName().equals("4item1591932539.jpg")) {
                                                    issue.setIssueImageFiveName(itemImgList.get(k).getImgName());
                                                }
                                                issue.setIssueImagePathFive(itemImgList.get(k).getImgUrl());
                                                issue.setIssueImageFiveId(itemImgList.get(k).getImageId());
                                                issue.setIssueImageFiveName(itemImgList.get(k).getImgName());
                                            }

                                        }

                                        LocalDatabase.getInstance().addProjectIssue(issue);
                                        LogUtil.printLog("insertSnag", "insertSnag " + serverSnagList.get(i));

                                        // }
                                    }
                                }

                                LogUtil.printLog("syncSnagResponseServerList", "fetchsnag " + serverSnagList);
                                //  serverSnagList = dataItem.getFetchSnagItemLists();
                                LogUtil.printLog("syncSnagResponse", "fetchsnag " + dataItem.getFetchSnagItemLists());
                                // LogUtil.printLog("syncSnagResponse", "fetchsnag " + response.body());


                            }
                            //showSnakeBar(msg);
                        } *//*else {
                            //setError(inputMobileLayout, getString(R.string.invalid_phone_number));
                            //Util.showToastMessage(LoginActivity.this, getString(R.string.invalid_phone_number));
                        }*//*
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<FetchAllSnagResponse> call, @NonNull Throwable t) {
                    // dismissProgressDialog();
                    LogUtil.printLog("failurSnagmsg", "failurSnagmsg " + t.getMessage());
                    //  Toast.makeText(context, "Please try again later.", Toast.LENGTH_SHORT).show();
                }
            });

            // fatchSnagFromServerApi());
            return "added snags";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            //  Toast.makeText(context,"snag added to Db",Toast.LENGTH_SHORT).show();
            LogUtil.printLog("data", "onPostExecute");
            //          List<Issue> issueInfoListIssue = LocalDatabase.getInstance().getAllIssue();
//            issueListAdapter.setIssueInfoList(issueInfoListIssue, generalCustomization);
            //        issueListAdapter.notifyDataSetChanged();
            // getIssueInfoListFromDatabase();
            //dismissProgressDialog();

            //updateProjectIssueCount(copyIssueInfo.getProjectId());
        }
    }*/

    public static class fetchSnagTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(@NotNull String... params) {
            try {
                FatchAllSnagRequest user = new FatchAllSnagRequest();
                user.setProjectId(Integer.parseInt(params[0]));
                Retrofit retrofit = RetrofitUtil.getSimpleApi();
                CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
                Call<FetchAllSnagResponse> call = customerDetailAPI.getSnagListFromServer(user);

                // synchronous network call (since we're already in background)
                retrofit2.Response<FetchAllSnagResponse> response = call.execute();
                if (response != null && response.body() != null) {
                    FetchAllSnagResponse objRes = response.body();
                    if (objRes.getStatus() != null && Integer.parseInt(objRes.getStatus()) == 200) {
                        FetchAllSnagDataItem dataItem = objRes.getData();
                        List<FetchSnagItemList> serverSnagList = dataItem == null ? null : dataItem.getFetchSnagItemLists();
                        if (serverSnagList != null) {
                            for (FetchSnagItemList serverItem : serverSnagList) {
                                if (serverItem == null) continue;

                                Issue issue = new Issue(); // new object per item
                                try {
                                    issue.setProjectId(Integer.parseInt(serverItem.getProjectId()));
                                } catch (NumberFormatException e) {
                                    // fallback or skip
                                    issue.setProjectId(0);
                                }
                                issue.setIssueTitle(serverItem.getTitle());
                                issue.setIssueAssignTo(serverItem.getAssignTo());
                                issue.setIssueStatus(serverItem.getStatus());
                                issue.setIssueCategory(serverItem.getCategory());
                                issue.setIssueDateRaised(serverItem.getRaisedDate());
                                issue.setIssueDateFix(serverItem.getDueDate());
                                issue.setIssueDes(serverItem.getItemDesc());
                                issue.setIssueItemId(serverItem.getItemId());
                                issue.setServerId(serverItem.getSnagSerId());
                                issue.setSnagStatus(1);

                                List<FetchSnagItemImg> itemImgList = serverItem.getItemImgs();
                                if (itemImgList != null) {
                                    for (int k = 0; k < itemImgList.size() && k < 5; k++) {
                                        FetchSnagItemImg img = itemImgList.get(k);
                                        if (img == null) continue;
                                        String imgName = img.getImgName();
                                        String imgUrl = img.getImgUrl();
                                        String imageId = img.getImageId();

                                        // skip placeholder names safely (null check)
                                        boolean isPlaceholder = false;
                                        if (imgName != null) {
                                            isPlaceholder = imgName.startsWith(k + "item") && imgName.contains("159193");
                                        }

                                        switch (k) {
                                            case 0:
                                                if (!isPlaceholder) issue.setIssueImageOneName(imgName);
                                                issue.setIssueImagePathOne(imgUrl);
                                                issue.setIssueImageOneId(imageId);
                                                break;
                                            case 1:
                                                if (!isPlaceholder) issue.setIssueImageTwoName(imgName);
                                                issue.setIssueImagePathTwo(imgUrl);
                                                issue.setIssueImageTwoId(imageId);
                                                break;
                                            case 2:
                                                if (!isPlaceholder) issue.setIssueImageThreeName(imgName);
                                                issue.setIssueImagePathThree(imgUrl);
                                                issue.setIssueImageThreeId(imageId);
                                                break;
                                            case 3:
                                                if (!isPlaceholder) issue.setIssueImageFourName(imgName);
                                                issue.setIssueImagePathFour(imgUrl);
                                                issue.setIssueImageFourId(imageId);
                                                break;
                                            case 4:
                                                if (!isPlaceholder) issue.setIssueImageFiveName(imgName);
                                                issue.setIssueImagePathFive(imgUrl);
                                                issue.setIssueImageFiveId(imageId);
                                                break;
                                        }
                                    }
                                }

                                // Insert into DB - still in background thread (do not block UI)
                                LocalDatabase.getInstance().addProjectIssue(issue);
                            }
                        }
                    }
                }
                return "added snags";
            } catch (Exception e) {
                e.printStackTrace();
                return "error";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            LogUtil.printLog("data", "onPostExecute result: " + result);
            // refresh UI if needed (this runs on UI thread)
        }
    }

}