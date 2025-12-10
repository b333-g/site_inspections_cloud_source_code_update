package com.cloud_site_inspection.api;

import com.cloud_site_inspection.model.request.AddRecordRequest;
import com.cloud_site_inspection.model.request.DeleteProjectRequest;
import com.cloud_site_inspection.model.request.DeleteSnagRequest;
import com.cloud_site_inspection.model.request.FatchAllProject;
import com.cloud_site_inspection.model.request.FatchAllSnagRequest;
import com.cloud_site_inspection.model.request.LoginRequest;
import com.cloud_site_inspection.model.request.ProjectDetailsRequest;
import com.cloud_site_inspection.model.request.SnagDetailsRequest;
import com.cloud_site_inspection.model.request.SyncSnagRequest;
import com.cloud_site_inspection.model.request.UpdateRecordRequest;
import com.cloud_site_inspection.model.request.UpdateSnagRequest;
import com.cloud_site_inspection.model.response.AddRecordResponse;
import com.cloud_site_inspection.model.response.DeleteProjectReponse;
import com.cloud_site_inspection.model.response.DeleteSnagReponse;
import com.cloud_site_inspection.model.response.FetchAllSnagResponse;
import com.cloud_site_inspection.model.response.LoginResponse;
import com.cloud_site_inspection.model.response.ProjectDetailsResponse;
import com.cloud_site_inspection.model.response.Projects;
import com.cloud_site_inspection.model.response.SnagDetailsResponse;
import com.cloud_site_inspection.model.response.SyncSnagReponse;
import com.cloud_site_inspection.model.response.UpdateRecordResponse;
import com.cloud_site_inspection.model.response.UpdateSnagReponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface CustomerDetailAPI {

    @POST("login")
    Call<LoginResponse> getLoginResponse(@Body LoginRequest login);

    @POST("all_projects")
    Call<Projects> getAllProject(@Body FatchAllProject user);

    @POST("add_project")
    Call<AddRecordResponse> setProjectOnServer(@Body AddRecordRequest obj);

    @POST("sync_snag_info")
    Call<SyncSnagReponse> setProjectSyncSnag(@Body SyncSnagRequest obj);

    @POST("project_details")
    Call<ProjectDetailsResponse> getProjetDetails(@Body ProjectDetailsRequest obj);

    @POST("snag_details")
    Call<SnagDetailsResponse> getSnagDetails(@Body SnagDetailsRequest obj);

    @POST("delete_project")
    Call<DeleteProjectReponse> deleteProjectOnServer(@Body DeleteProjectRequest obj);

    @POST("snag_list")
    Call<FetchAllSnagResponse> getSnagListFromServer(@Body FatchAllSnagRequest obj);

    @POST("delete_snag")
    Call<DeleteSnagReponse> deleteSnagOnServer(@Body DeleteSnagRequest obj);

    @POST("update_project")
    Call<UpdateRecordResponse> updateProject(@Body UpdateRecordRequest obj);

    @POST("update_snag")
    Call<UpdateSnagReponse> updateSnag(@Body UpdateSnagRequest obj);

    //https://mysiteinspections.com/rest/update_snag


    //delete_project

//    @POST("delete_project")
//    Call<Response> deleteProjectOnServer(@Body Project deleteProject);
//
//    @POST("edit_project")
//    Call<Project> editProjectOnServer(@Body Project obj);
}
