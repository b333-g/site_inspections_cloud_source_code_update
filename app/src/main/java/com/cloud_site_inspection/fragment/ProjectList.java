package com.cloud_site_inspection.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.activity.GenerateReport;
import com.cloud_site_inspection.adapter.IssueStatusTypeAdapter;
import com.cloud_site_inspection.adapter.ProjectListAdapter;
import com.cloud_site_inspection.api.CustomerDetailAPI;
import com.cloud_site_inspection.api.RetrofitUtil;
import com.cloud_site_inspection.api.SyncSnagApiClass;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.app.Root;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Issue;
import com.cloud_site_inspection.model.ManageStatus;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.model.request.AddRecordRequest;
import com.cloud_site_inspection.model.request.DeleteProjectRequest;
import com.cloud_site_inspection.model.request.FatchAllProject;
import com.cloud_site_inspection.model.request.FatchAllSnagRequest;
import com.cloud_site_inspection.model.request.ImagesItem;
import com.cloud_site_inspection.model.request.ProjectDetailsRequest;
import com.cloud_site_inspection.model.request.SnagDetailsRequest;
import com.cloud_site_inspection.model.request.SnagInfoItem;
import com.cloud_site_inspection.model.request.SyncSnagRequest;
import com.cloud_site_inspection.model.response.AddRecordResponse;
import com.cloud_site_inspection.model.response.DeleteProjectReponse;
import com.cloud_site_inspection.model.response.FetchAllSnagDataItem;
import com.cloud_site_inspection.model.response.FetchAllSnagResponse;
import com.cloud_site_inspection.model.response.FetchSnagItemImg;
import com.cloud_site_inspection.model.response.FetchSnagItemList;
import com.cloud_site_inspection.model.response.LoginResponse;
import com.cloud_site_inspection.model.response.ProjectDetailDataItem;
import com.cloud_site_inspection.model.response.ProjectDetailsResponse;
import com.cloud_site_inspection.model.response.Projects;
import com.cloud_site_inspection.model.response.SnagDetailDataItem;
import com.cloud_site_inspection.model.response.SnagDetailsItemImages;
import com.cloud_site_inspection.model.response.SnagDetailsResponse;
import com.cloud_site_inspection.model.response.SyncResponseItems;
import com.cloud_site_inspection.model.response.SyncSnagReponse;
import com.cloud_site_inspection.network.NetworkChangeReceiver;
import com.cloud_site_inspection.searchview.MaterialSearchView;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.NetworkCheck;
import com.cloud_site_inspection.util.UserPreferences;
import com.cloud_site_inspection.util.Util;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

import static com.cloud_site_inspection.util.Util.getBase64images;
import static com.cloud_site_inspection.util.Util.storeImage;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class ProjectList extends BaseFragment {

    private static final String TAG = ProjectList.class.getSimpleName();
    private static final int BUFFER_SIZE = 4096;
    private static final int PERMISSION_REQUEST_CODE = 111;
    public static String deleteProject = "no";
    static int projectIdAdp;
    static String serverIdAdp;
    private static Context context;
    final Handler handler = new Handler();
    public Toolbar toolbar;
    @BindView(R.id.root_layout)
    LinearLayout rootLayout;
    /* @BindView(R.id.button_AddNewProject)
     Button buttonAddNewProject;
 */
    @BindView(R.id.projectlist_Recycler)
    FastScrollRecyclerView projectListRecycler;
    @BindView(R.id.layout_empty)
    RelativeLayout rlEmpty;
    LinearLayoutManager layoutManager;
    ProjectListAdapter projectListAdapter;
    IssueStatusTypeAdapter issueStatusTypeAdapter;
    @BindView(R.id.fab_AddNewProject)
    FloatingActionButton fabAddNewProject;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout refreshLayout;
    boolean isVisited = false;
    View view;
    Point p;
    PopupWindow popup;
    GeneralCustomization generalCustomization;
    int count;
    int newCount;
    Project copyProjectInfo;
    int lastId = 0;
    int projectId;
    String projectName;
    String zipFilePath = "";
    String zipFileName = "";
    int zipProjectLastId = 123;
    String assignToStr = "";
    String selectedtime = "";
    String selectedtimetosend = "";
    String startDate = "";
    String endDate = "";
    String statusType = "";
    List<ManageStatus> manageStatusList = new ArrayList<>();
    List<Project> projectInfo;
    List<Issue> issueInfo;
    EditText editTextProjectName;
    EditText editTextProjectCode;
    TextView textViewProjectCreationDate, errorProjectName, errorProjectCode, textViewCountProjectName, textViewCountProjectCode;
    TextInputLayout inputTypeProjectName, inputTypeProjectCode;
    String serverId, proCode;
    int val;
    NetworkChangeReceiver mNetworkReceiver;
    List<SyncResponseItems> addServerSnagDataList;
    List<Issue> listIssueOffline = new ArrayList<>();
    private MaterialSearchView searchView;
    private List<Project> projectInfoList = new ArrayList<>();
    private List<Issue> issueInfoList = new ArrayList<>();
    private ActionBar actionBar;
    private String currentQuery;
    private AlertDialog alert;
    private Activity activity;
    private Context mContext;
    private int value = 0;
    private List<Projects.ProjectInfo> serverProjectList;
    private Bitmap mProjectCopyImageBitmap = null;

    public static void AddRecordForAdapter(Project mProjectList) {
        //long numberRandom = (long) Math.floor(Math.random() * 9_000_00L) + 1_000_00L;
        long unixTime = System.currentTimeMillis() / 1000L;
        if (mProjectList.getSyncStatus() == 0) {
            final AddRecordRequest mProject = new AddRecordRequest();
            LoginResponse userInfo = UserPreferences.getLoginedUser();
            mProject.setUserId(Integer.parseInt(userInfo.getData().getUId()));
            if (!(mProjectList.getProjectImageName().equals("projectImage"))) {
                mProject.setProjectImageName("data:image/jpeg;base64," + getBase64images(mProjectList.getProjectImagePath() + "/" + mProjectList.getProjectImageName()));
            }
            mProject.setDate(mProjectList.getDate());
            mProject.setProjectName(mProjectList.getProjectName());
            mProject.setProjectDis(mProjectList.getProjectDis());
            mProject.setProjectLocation(mProjectList.getProjectLocation());
            mProject.setTime(String.valueOf(unixTime));
            mProject.setOwnername("test");
            mProject.setServerId(String.valueOf(mProjectList.getServerId()));
            mProject.setImageName(mProjectList.getProjectImageName());
            mProject.setProjectCode(mProjectList.getProjectSiteId());
            projectIdAdp = mProjectList.getProjectId();
            serverIdAdp = mProjectList.getServerId();

            String json = new Gson().toJson(mProject);
            LogUtil.printLog("ProjectAddCall", "ProjectAdd: " + json);
            Retrofit retrofit = RetrofitUtil.getSimpleApi();
            CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
            Call<AddRecordResponse> call = customerDetailAPI.setProjectOnServer(mProject);
            call.enqueue(new Callback<AddRecordResponse>() {
                @Override
                public void onResponse(@NonNull Call<AddRecordResponse> call, @NonNull retrofit2.Response<AddRecordResponse> response) {
                    try {
                        //dismissProgressDialog();
                        if (response.body() != null) {
                            AddRecordResponse addRecordResponse = response.body();
                            Toast.makeText(context, addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                                LocalDatabase.getInstance().updateSyncStatus(serverIdAdp, 1);
                                LocalDatabase.getInstance().updateProjectId(serverIdAdp, addRecordResponse.getP_id());
                                List<Issue> issueData = LocalDatabase.getInstance().getIssue(projectIdAdp);
                                for (int i = 0; i < issueData.size(); i++) {
                                    SyncSnagApiClass.setSyncSnagApi(issueData.get(i), context);
                                }
                            } else {
                                LocalDatabase.getInstance().updateSyncStatus(serverIdAdp, 0);
                            }
                        } /*else {
                        setError(inputMobileLayout, getString(R.string.invalid_phone_number));
                        Util.showToastMessage(LoginActivity.this, getString(R.string.api_not_responding));
                    }*/
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<AddRecordResponse> call, @NonNull Throwable t) {
                    // dismissProgressDialog();
                    Toast.makeText(context, "Please try again later.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private static void addDirToArchive(ZipOutputStream zos, File srcFile) {
        File[] files = srcFile.listFiles();
        System.out.println("Adding directory: " + srcFile.getName());
        for (File file : files) {
            // if the file is directory, use recursion
            if (file.isDirectory()) {
                addDirToArchive(zos, file);
                continue;
            }
            try {
                System.out.println("tAdding file: " + file.getName());
                // create byte buffer
                byte[] buffer = new byte[1024];
                FileInputStream fis = new FileInputStream(file);
                zos.putNextEntry(new ZipEntry(file.getName()));
                int count;
                while ((count = fis.read(buffer)) > 0) {
                    /*for (int j = 0; j < count; j++) {
                        buffer[j] ^= 56;
                    }*/
                    zos.write(buffer, 0, count);
                    //  ZipArchive zipArchive = new ZipArchive();
                    // zipArchive.zip(src,desti,"12345");
                }
                zos.closeEntry();
                // close the InputStream
                fis.close();
            } catch (IOException ioe) {
                System.out.println("IOException :" + ioe);
            }
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Util.hideKeyBoard(requireActivity());

        SharedPreferences.Editor editor = Root.getDefaultAppSharedPreferences(requireActivity()).edit();
        editor.putString(Constant.TAP_TARGET, "status");
        editor.apply();
        Util.hideKeyBoard(requireActivity());

        /*if (ActivityCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(context, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, EXTERNAL_STORAGE_PERMISSION);
        }*/
        //showProgressDialog();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        if (container != null) {
            view = LayoutInflater.from(container.getContext()).inflate(R.layout.project_list, container, false);
        }
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(requireActivity(), view);
        toolbar = view.findViewById(R.id.toolbar);
        //SharedPreferences sharedPref = requireActivity().getSharedPreferences("SINGLE_TAP_TARGET", Context.MODE_PRIVATE);
        ((AppCompatActivity) requireActivity()).setSupportActionBar(toolbar);

        mNetworkReceiver = new NetworkChangeReceiver();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.registerReceiver(mNetworkReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        }

        searchView = view.findViewById(R.id.search_view);
        setupSearch();

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        actionBar = ((AppCompatActivity) requireActivity()).getSupportActionBar();
        generalCustomization = new GeneralCustomization();
        generalCustomization = Util.getIssueLable(requireActivity());

        initAdapter();
        //createOnLineDir();
        fetchProject();
        SyncDbProject();
        SyncDbProjectSnags();
        swipeToRefresh();
        //fetchSnagFromServer();

        projectListRecycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0)
                    fabAddNewProject.hide();
                else if (dy < 0)
                    fabAddNewProject.show();
            }
        });

        projectListRecycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                int topRowVerticalPosition =
                        recyclerView.getChildCount() == 0 ? 0 : recyclerView.getChildAt(0).getTop();
                refreshLayout.setEnabled(topRowVerticalPosition >= 0);
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }
        });


        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension("zip");
        LogUtil.printLog(TAG, "mimeType = " + mimeType);

        if (requireActivity().getIntent().getData() != null) {
            showProgressDialog();
            handler.postDelayed(() -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    requestPermission();
                } else {
                    addShareProject();
                }
            }, 3000);
        }

   /*     if (requireActivity().getIntent().getData() != null) {
            showProgressDialog();
            String b = requireActivity().getIntent().getData().getPath();
            LogUtil.printLog(TAG,"mimetype = "+b);
            File downloadDir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS).getAbsolutePath());

            if(!downloadDir.exists()){
                downloadDir.mkdir();
                getFilesFromDir(downloadDir);
                unzipFile(zipFilePath,zipFileName);

            }else{
                getFilesFromDir(downloadDir);
                unzipFile(zipFilePath,zipFileName);
            }
              dismissProgressDialog();
        }*/
    }

    private void createOnLineDir() {
        File onLineDir = new File(Environment.getExternalStorageDirectory(), Constant.MAIN_DIRECTRY + "/" + Constant.SUB_DIRECTRY);
        if (!onLineDir.exists()) {
            onLineDir.mkdirs();
        }
    }

    private void fetchSnagDataFun() {
        if (projectInfoList != null) {
            for (int i = 0; i < projectInfoList.size(); i++) {
                List<Project> proList = LocalDatabase.getInstance().getProjectById(projectInfoList.get(i).getProjectId());
                if (proList.size() > 0 && (proList.get(0).getNewProjectId() != null)) {
                    new fetchSnagTask().execute(proList.get(0).getNewProjectId());
                    LogUtil.printLog("proinfoDataforsnag---", proList);
                }
            }
        }
    }

    public void setNetworkStatus(Boolean value) {
        LogUtil.printLog("setNetworkStatus", "value " + value);
        if (value) {
            getSyncDbProjectFun();
            getSyncDbSnagsFun();
        }
    }

    private void fetchProject() {
        if (NetworkCheck.isInternetAvailable(requireActivity())) {
            LoginResponse userInfo = UserPreferences.getLoginedUser();
            // val=1;
            fetchProjectFromServer(userInfo.getData().getUId());
        } else {
            showSnakeBar(getString(R.string.check_internet));
        }
    }
    // fetching new project

    private void getSyncDbProjectFun() {
        List<Project> listProject = LocalDatabase.getInstance().getProject();
        for (int i = 0; i < listProject.size(); i++) {
            if (listProject.get(i).getSyncStatus() == 0) {
                AddRecordApi(listProject.get(i));
            }
        }
    }

    private void SyncDbProject() {
        if (NetworkCheck.isInternetAvailable(requireActivity())) {
            getSyncDbProjectFun();
        } else {
            showSnakeBar(getString(R.string.check_internet));
        }
    }

    private void getSyncDbSnagsFun() {
        listIssueOffline = LocalDatabase.getInstance().getAllIssue();
        new setOfflineSyncSnagApiListTask().execute();
    }

    private void SyncDbProjectSnags() {
        if (NetworkCheck.isInternetAvailable(requireActivity())) {
            getSyncDbSnagsFun();
        } else {
            showSnakeBar(getString(R.string.check_internet));
        }
    }

    private void AddRecordApi(Project obj) {
        long unixTime = System.currentTimeMillis() / 1000L;
        final AddRecordRequest mProject = new AddRecordRequest();
        LoginResponse userInfo = UserPreferences.getLoginedUser();
        mProject.setUserId(Integer.parseInt(userInfo.getData().getUId()));
        mProject.setProjectImageName("data:image/jpeg;base64," + getBase64images(obj.getProjectImagePath() + "/" + obj.getProjectImageName()));
        mProject.setDate(obj.getDate());
        mProject.setProjectName(obj.getProjectName());
        mProject.setProjectDis(obj.getProjectDis());
        mProject.setProjectLocation(obj.getProjectLocation());
        mProject.setTime(String.valueOf(unixTime));
        mProject.setOwnername("test");
        mProject.setServerId(obj.getServerId());
        mProject.setImageName(obj.getProjectImageName());
        mProject.setProjectCode(obj.getProjectSiteId());
        serverId = obj.getServerId();
        proCode = obj.getProjectSiteId();

        String json = new Gson().toJson(mProject);
        LogUtil.printLog("ProjectAddCall", "ProjectAdd: " + json);
        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<AddRecordResponse> call = customerDetailAPI.setProjectOnServer(mProject);
        call.enqueue(new Callback<AddRecordResponse>() {
            @Override
            public void onResponse(@NonNull Call<AddRecordResponse> call, @NonNull retrofit2.Response<AddRecordResponse> response) {
                try {
                    //dismissProgressDialog();
                    if (response.body() != null) {
                        AddRecordResponse addRecordResponse = response.body();
                        if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            LocalDatabase.getInstance().updateSyncStatus(serverId, 1);
                            if (addRecordResponse.getP_id() != null) {
                                LocalDatabase.getInstance().updateProjectId(serverId, addRecordResponse.getP_id());
                                new projectDetailApiTask().execute(addRecordResponse.getP_id(), proCode);
                            }
                            //                            snagSyncList = LocalDatabase.getInstance().getIssue(Integer.parseInt(addRecordResponse.getP_id()));
                        } else {
                            LocalDatabase.getInstance().updateSyncStatus(serverId, 0);
                        }
                        Toast.makeText(context, addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AddRecordResponse> call, @NonNull Throwable t) {
                // dismissProgressDialog();
                Toast.makeText(context, "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void ProjectDetailsApi(String projectId, final String proCode) {
        if (projectId != null) {
            // List<Project> proList = LocalDatabase.getInstance().getProjectIdbyId(Integer.parseInt(projectId));

            final ProjectDetailsRequest mProject = new ProjectDetailsRequest();
            LoginResponse userInfo = UserPreferences.getLoginedUser();
            mProject.setUserId(Integer.parseInt(userInfo.getData().getUId()));
            mProject.setProjectId(Integer.parseInt(projectId));
            /*String json = new Gson().toJson(mProject);
            LogUtil.printLog("ProjectDetailsApiReq", "ProjectDetailsApiReq: " + json);*/
            Retrofit retrofit = RetrofitUtil.getSimpleApi();
            CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
            Call<ProjectDetailsResponse> call = customerDetailAPI.getProjetDetails(mProject);
            call.enqueue(new Callback<ProjectDetailsResponse>() {
                @Override
                public void onResponse(@NonNull Call<ProjectDetailsResponse> call, @NonNull retrofit2.Response<ProjectDetailsResponse> response) {
                    try {
                        //dismissProgressDialog();
                        if (response.body() != null) {
                            ProjectDetailsResponse addRecordResponse = response.body();
                            if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                                ProjectDetailDataItem obj = addRecordResponse.getData();
                                if (obj != null) {
                                    Project projectDetails = new Project();
                                    projectDetails.setNewProjectId(obj.getProjectId());
                                    projectDetails.setProjectImageName(obj.getProjectImage());
                                    projectDetails.setProjectName(obj.getProjectName());
                                    projectDetails.setTotalSnags(obj.getTotalSnag());
                                    projectDetails.setProjectImagePath(obj.getProjectImgurl());
                                    projectDetails.setDate(obj.getCreateDate());
                                    projectDetails.setProjectDis(obj.getProjectDes());
                                    projectDetails.setProjectSiteId(proCode);
                                    projectDetails.setProjectLocation(obj.getProjectLoc());
                                    projectDetails.setOwnername(obj.getProjectOwner());
                                    projectDetails.setSyncStatus(Integer.parseInt(obj.getStatus()));
                                    projectDetails.setServerId(obj.getServerId());
                                    projectDetails.setNewProjectId(obj.getProjectId());
                                    ///  projectDetails.setProjectSiteId(obj.getproje);
                                    LocalDatabase.getInstance().updateFetchRecord(projectDetails);
                                }
                            }
                            Toast.makeText(context, "server: " + addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ProjectDetailsResponse> call, @NonNull Throwable t) {
                    // dismissProgressDialog();
                    Toast.makeText(getContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setSyncSnagApiForOffline(Issue obj) {
        if (obj != null) {
            long unixTime = System.currentTimeMillis() / 1000L;
            SnagInfoItem mSnagInfo = new SnagInfoItem();
            mSnagInfo.setPName(obj.getProjectName());
            String[] parts = obj.getIssueDateRaised().split("-");
            String ddR = parts[0];
            String mmR = parts[1];
            String yyyyR = parts[2]; //2020/02/12
            String DateR = yyyyR + "-" + mmR + "-" + ddR;
            mSnagInfo.setRaisedDate(DateR);
            String[] partsf = obj.getIssueDateFix().split("-");
            String ddF = partsf[0];
            String mmF = partsf[1];
            String yyyyF = partsf[2]; //2020/02/12
            String DateF = yyyyF + "-" + mmF + "-" + ddF;
            mSnagInfo.setDueDate(DateF);
            mSnagInfo.setAssignTo(obj.getIssueAssignTo());
            mSnagInfo.setStatus(obj.getIssueStatus());
            mSnagInfo.setTitle(obj.getIssueTitle());
            mSnagInfo.setCategory(obj.getIssueCategory());
            mSnagInfo.setItemDesc(obj.getIssueDes());
            mSnagInfo.setItemUnixTime(String.valueOf(unixTime));
            mSnagInfo.setSnagServerid(obj.getServerId());
            serverId = obj.getServerId();

            List<ImagesItem> imagesList = new ArrayList<>();
            String imageOne = getBase64images(obj.getIssueImagePathOne() + "/" + obj.getIssueImageOneName());
            String imageTwo = getBase64images(obj.getIssueImagePathTwo() + "/" + obj.getIssueImageTwoName());
            String imageThree = getBase64images(obj.getIssueImagePathThree() + "/" + obj.getIssueImageThreeName());
            String imageFour = getBase64images(obj.getIssueImagePathFive() + "/" + obj.getIssueImageFourName());
            String imageFive = getBase64images(obj.getIssueImagePathFive() + "/" + obj.getIssueImageFiveName());

            if (!imageOne.isEmpty()) {
                ImagesItem mImages = new ImagesItem();
                mImages.setImagesData("data:image/jpeg;base64," + imageOne);
                imagesList.add(mImages);
            }

            if (!imageTwo.isEmpty()) {
                ImagesItem mImagesOne = new ImagesItem();
                mImagesOne.setImagesData("data:image/jpeg;base64," + imageTwo);
                imagesList.add(mImagesOne);
            }

            if (!imageThree.isEmpty()) {
                ImagesItem mImagesTwo = new ImagesItem();
                mImagesTwo.setImagesData("data:image/jpeg;base64," + imageThree);
                imagesList.add(mImagesTwo);
            }

            if (!imageFour.isEmpty()) {
                ImagesItem mImagesThree = new ImagesItem();
                mImagesThree.setImagesData("data:image/jpeg;base64," + imageFour);
                imagesList.add(mImagesThree);
            }

            if (!imageFive.isEmpty()) {
                ImagesItem mImagesFour = new ImagesItem();
                mImagesFour.setImagesData("data:image/jpeg;base64," + imageFive);
                imagesList.add(mImagesFour);
            }

            mSnagInfo.setImages(imagesList);

            List<SnagInfoItem> snagInfoList = new ArrayList<>();
            snagInfoList.add(mSnagInfo);

            SyncSnagRequest mSyncSnagRequest = new SyncSnagRequest();
            mSyncSnagRequest.setProjectId((obj.getProjectId()));
            mSyncSnagRequest.setSnagInfo(snagInfoList);

            /*String json = new Gson().toJson(mSyncSnagRequest);
            LogUtil.printLog("syncSnagreq", "syncSnag: " + json);*/

            Retrofit retrofit = RetrofitUtil.getSimpleApi();
            CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
            Call<SyncSnagReponse> call = customerDetailAPI.setProjectSyncSnag(mSyncSnagRequest);
            call.enqueue(new Callback<SyncSnagReponse>() {
                @Override
                public void onResponse(@NonNull Call<SyncSnagReponse> call, @NonNull retrofit2.Response<SyncSnagReponse> response) {
                    try {
                        //dismissProgressDialog();
                        if (response.body() != null) {
                            SyncSnagReponse addRecordResponse = response.body();
                            if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                                LocalDatabase.getInstance().updateSnagSyncStatus(serverId, 1);
                                List<SyncResponseItems> resData = addRecordResponse.getResponse();
                                for (int i = 0; i < resData.size(); i++) {
                                    LocalDatabase.getInstance().updateSnagData(
                                            serverId, resData.get(i).getSnagId(),
                                            String.valueOf(resData.get(i).getProjctId()),
                                            resData.get(i).getSnagServerid());
                                }
                                addServerSnagDataList = resData;
                                new AddServerIssueInfoTask().execute();
                            } else {
                                LocalDatabase.getInstance().updateSnagSyncStatus(serverId, 0);
                            }
                            Toast.makeText(requireContext(), addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<SyncSnagReponse> call, @NonNull Throwable t) {
                    // dismissProgressDialog();
                    //Toast.makeText(getContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void SnagDetailsApi(String itemId, String projectId) {
        if ((itemId != null) && (projectId != null)) {
            SnagDetailsRequest mProject = new SnagDetailsRequest();
            mProject.setItemId(Integer.parseInt(itemId));
            mProject.setProjectId(Integer.parseInt(projectId));
            String json = new Gson().toJson(mProject);
            LogUtil.printLog("ProjectDetailsApiReq", "ProjectDetailsApiReq: " + json);
            Retrofit retrofit = RetrofitUtil.getSimpleApi();
            CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
            Call<SnagDetailsResponse> call = customerDetailAPI.getSnagDetails(mProject);
            call.enqueue(new Callback<SnagDetailsResponse>() {
                @Override
                public void onResponse(@NonNull Call<SnagDetailsResponse> call, @NonNull retrofit2.Response<SnagDetailsResponse> response) {
                    try {
                        //dismissProgressDialog();
                        if (response.body() != null) {
                            SnagDetailsResponse addRecordResponse = response.body();
                            // Toast.makeText(getContext(),statusAddRec, Toast.LENGTH_SHORT).show();
                            if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                                SnagDetailDataItem obj = addRecordResponse.getData();
                                if (obj != null) {
                                    Issue issue = new Issue();
                                    issue.setIssueItemId(obj.getItemId());
                                    issue.setProjectId(Integer.parseInt((obj.getProjectId())));
                                    issue.setIssueTitle(obj.getTitle());
                                    issue.setProjectName(obj.getProjectName());
                                    issue.setIssueAssignTo(obj.getAssignTo());
                                    issue.setIssueStatus(obj.getStatus());
                                    issue.setIssueCategory(obj.getCategory());
                                    // issue.setIssueDateRaised(obj.getRaisedDate());
                                    //issue.setIssueDateFix(obj.getDueDate());

                                    String[] parts = obj.getRaisedDate().split("-");
                                    String yyyyR = parts[0];
                                    String mmR = parts[1];
                                    String ddR = parts[2]; //2020/02/12
                                    String DateR = ddR + "-" + mmR + "-" + yyyyR;
                                    issue.setIssueDateRaised(DateR);

                                    String[] partF = obj.getDueDate().split("-");
                                    String yyyyF = partF[0];
                                    String mmF = partF[1];
                                    String ddF = partF[2]; //2020/02/12
                                    String DateF = ddF + "-" + mmF + "-" + yyyyF;
                                    issue.setIssueDateFix(DateF);

                                    issue.setIssueDes(obj.getItemDesc());
                                    issue.setIssueItemId(obj.getItemId());
                                    issue.setServerId(obj.getSnagServerId());
                                    issue.setSnagStatus(1);

                                    List<SnagDetailsItemImages> itemImgList = obj.getItemImagesList();
                                    LogUtil.printLog("syncSnagResponse", "itemlist " + obj.getItemImagesList());
                                    //SnagDetailsItemImages itemImgList = itemList.get;
                                    // LogUtil.printLog("syncSnagResponse", "itemlist " + itemList.get(i).getItemImgs());

                                    for (int k = 0; k < itemImgList.size(); k++) {
                                        if (k == 0) {
                                            if (!itemImgList.get(k).getImgName().equals("0item1591932840.jpg")) {
                                                issue.setIssueImageOneName(itemImgList.get(k).getImgName());
                                            }
                                            issue.setIssueImagePathOne(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageOneId(itemImgList.get(k).getImgId());
                                            //issue.setIssueImageOneName(itemImgList.get(k).getImgName());
                                        }

                                        if (k == 1) {
                                            if (!itemImgList.get(k).getImgName().equals("1item1591932539.jpg")) {
                                                issue.setIssueImageTwoName(itemImgList.get(k).getImgName());
                                            }
                                            issue.setIssueImagePathTwo(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageTwoId(itemImgList.get(k).getImgId());
                                            //  issue.setIssueImageTwoName(itemImgList.get(k).getImgName());
                                        }

                                        if (k == 2) {
                                            if (!itemImgList.get(k).getImgName().equals("2item1591932539.jpg")) {
                                                issue.setIssueImageThreeName(itemImgList.get(k).getImgName());
                                            }
                                            issue.setIssueImagePathThree(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageThreeId(itemImgList.get(k).getImgId());
                                            // issue.setIssueImageThreeName(itemImgList.get(k).getImgName());
                                        }

                                        if (k == 3) {
                                            if (!itemImgList.get(k).getImgName().equals("3item1591932539.jpg")) {
                                                issue.setIssueImageFourName(itemImgList.get(k).getImgName());
                                            }
                                            issue.setIssueImagePathFour(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageFourId(itemImgList.get(k).getImgId());
                                            // issue.setIssueImageFourName(itemImgList.get(k).getImgName());
                                        }

                                        if (k == 4) {
                                            if (!itemImgList.get(k).getImgName().equals("4item1591932539.jpg")) {
                                                issue.setIssueImageFiveName(itemImgList.get(k).getImgName());
                                            }
                                            issue.setIssueImagePathFive(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageFiveId(itemImgList.get(k).getImgId());
                                            issue.setIssueImageFiveName(itemImgList.get(k).getImgName());
                                        }
                                    }
                                    LocalDatabase.getInstance().addProjectIssue(issue);
                                    //  LogUtil.printLog("insertSnag", "insertSnag " + serverSnagList.get(i));
                                }
                                // Toast.makeText(getContext(),addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                            Toast.makeText(requireContext(), "server: " + addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        } /*else {
                            setError(inputMobileLayout, getString(R.string.invalid_phone_number));
                            Util.showToastMessage(LoginActivity.this, getString(R.string.api_not_responding));
                        }*/
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<SnagDetailsResponse> call, @NonNull Throwable t) {
                    // dismissProgressDialog();
                    Toast.makeText(getContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void fetchProjectFromServer(String userId) {
        LogUtil.printLog("userId---", userId);

        showProgressDialog();
        final FatchAllProject user = new FatchAllProject();
        user.setUserId(userId);

        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<Projects> call = customerDetailAPI.getAllProject(user);
        call.enqueue(new Callback<Projects>() {
            @Override
            public void onResponse(@NonNull Call<Projects> call, @NonNull retrofit2.Response<Projects> response) {
                try {
                    if (response.body() != null) {
                        dismissProgressDialog();
                        Projects allProject = response.body();
                        if (allProject.getStatus().equals(Constant.SUCCESS)) {
                            if (allProject.getGetDataList() != null) {
                                serverProjectList = allProject.getGetDataList().getProjectInfoList();
                                if (serverProjectList != null && serverProjectList.size() > 0) {
                                    projectAddUpdateInDb(serverProjectList);
                                }
                            }
                        } else if (allProject.getStatus().equals("500")) {
                            showSnakeBar(allProject.getMessage());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Projects> call, @NonNull Throwable t) {
                dismissProgressDialog();
                Toast.makeText(requireActivity(), "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateLastSyncTime() {
//        long millies = Util.getUtcTime();
//        UserPreferences.setLastSyncTime(millies);
    }

    private void projectAddUpdateInDb(List<Projects.ProjectInfo> projectList) {
        new updateDatabaseProjectListTask().execute(projectList);
    }

    private void addShareProject() {
        new AddShareProjectIssueInfoListTask().execute();
    }

    private void unzipFile(String zipFilePath, String name) {
        File dir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + "/" + "unzip");
        String destDirectory = dir.toString();
        try {
            //copyZip(zipFilePath,destDirectory);
            unzip(zipFilePath, destDirectory);
        } catch (Exception ex) {
            // some errors occurred
            ex.printStackTrace();
        }
        LogUtil.printLog(TAG, "delete zip -- " + zipFilePath);
        File file = new File(zipFilePath);
        file.delete();
        //deleteUnZipFile(file);
    }

    public void copyZip(String zipFilePath, String unzipLocation) throws Exception {
        LogUtil.printLog(TAG, "start copy " + zipFilePath + " " + unzipLocation);
        FileInputStream fis = new FileInputStream(zipFilePath);
        FileOutputStream fos = new FileOutputStream(unzipLocation);

        try {
            byte[] buf = new byte[1024];
            int count;
            // write remaining byte into the temp file
            while ((count = fis.read(buf)) != -1) {
                // decrypt the byte before writing
                for (int i = 0; i < count; i++) {
                    buf[i] ^= 56;
                }
                // end
                fos.write(buf, 0, count);
                LogUtil.printLog(TAG, "copy zip" + fos.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            fis.close();
            fos.close();
        }
    }

    public void unzip(String zipFilePath, String destDirectory) throws IOException {
        File destDir = new File(destDirectory);
        if (!destDir.exists()) {
            LogUtil.printLog("dataaa", "start copy " + zipFilePath + "Hello" + destDirectory);
            destDir.mkdir();
        }
        ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipFilePath));
        ZipEntry entry = zipIn.getNextEntry();
        // iterates over entries in the zip file
        String imageStorePath = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), "imageFileName");
        LogUtil.printLog(TAG, "image store path " + imageStorePath);

        while (entry != null) {
            String filePath = destDirectory + File.separator + entry.getName();
            if (!entry.isDirectory()) {
                // if the entry is a file, extracts it
                LogUtil.printLog(TAG, "file " + entry.getName() + " " + filePath);
                extractFile(zipIn, filePath, entry.getName());
                if (entry.getName().equalsIgnoreCase("project.json")) {
                    LogUtil.printLog("nameoffilejson", "file " + entry.getName());

                    try {
                        JSONArray jArray = new JSONArray(readJsonProject(entry.getName(), filePath));
                        for (int i = 0; i < jArray.length(); ++i) {
                            String projectName = jArray.getJSONObject(i).getString("projectName");
                            String creationDate = jArray.getJSONObject(i).getString("date");
                            String description = jArray.getJSONObject(i).getString("dis");
                            String projectImageName = jArray.getJSONObject(i).getString("projectImageName");
                            // String projectImagePath = jArray.getJSONObject(i).getString("projectImagePath");
                            String projectLocation = jArray.getJSONObject(i).getString("projectLocation");
                            String siteId = jArray.getJSONObject(i).getString("id");
                            Project obj = new Project();
                            obj.setProjectName(projectName);
                            obj.setProjectImageName(projectImageName);
                            obj.setDate(creationDate);
                            obj.setProjectLocation(projectLocation);
                            obj.setProjectSiteId(siteId);
                            obj.setProjectDis(description);
                            obj.setProjectImagePath(imageStorePath);

                            int projectId = LocalDatabase.getInstance().checkProjectCodeAndReturnId(siteId);

                            if (projectId == 0) {
                                LocalDatabase.getInstance().addProjectInfo(obj);
                                try {
                                    Thread.sleep(1000);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                                zipProjectLastId = LocalDatabase.getInstance().checkProjectCodeAndReturnId(siteId);
                                LogUtil.printLog(TAG, "no exist zipProjectLastId = " + zipProjectLastId);
                                LogUtil.printLog("AllIdInfo", "" + zipProjectLastId + "projectId" + projectId + "siteId" + siteId);
                            } else {
                                zipProjectLastId = projectId;
                                LogUtil.printLog(TAG, "exist zipProjectLastId = " + zipProjectLastId);
                                LogUtil.printLog("AllIdInfoooo", "" + zipProjectLastId + "projectId" + projectId + "siteId" + siteId);
                            }

                            try {
                                Thread.sleep(1500);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    if (value == 1) {
                        try {
                            String issueImageThreeName = "issueImageThree";
                            String issueImageFourName = "issueImageFour";
                            String issueImageFiveName = "issueImageFive";
                            JSONArray jArray = new JSONArray(readJsonProject("issue.json", filePath));
                            for (int i = 0; i < jArray.length(); ++i) {
                                String assignTo = jArray.getJSONObject(i).getString("issueAssignTo");
                                String issueCategory = jArray.getJSONObject(i).getString("issueCategory");
                                String issueDateFix = jArray.getJSONObject(i).getString("issueDateFix");
                                String issueDateRaised = jArray.getJSONObject(i).getString("issueDateRaised");
                                String issueDes = jArray.getJSONObject(i).getString("issueDes");
                                String issueImageOneName = jArray.getJSONObject(i).getString("issueImageOneName");
                                // String issueImagePathOne = jArray.getJSONObject(i).getString("issueImagePathOne");
                                String issueImageTwoName = jArray.getJSONObject(i).getString("issueImageTwoName");
                                // String issueImagePathTwo = jArray.getJSONObject(i).getString("issueImagePathTwo");
                                if (jArray.getJSONObject(i).has("issueImageThreeName")) {
                                    issueImageThreeName = jArray.getJSONObject(i).getString("issueImageThreeName");
                                }
//                            // String issueImagePathThree = jArray.getJSONObject(i).getString("issueImagePathThree");
                                if (jArray.getJSONObject(i).has("issueImageFourName")) {
                                    issueImageFourName = jArray.getJSONObject(i).getString("issueImageFourName");
                                }
//                            // String issueImagePathFour = jArray.getJSONObject(i).getString("issueImagePathFour");
                                if (jArray.getJSONObject(i).has("issueImageFiveName")) {
                                    issueImageFiveName = jArray.getJSONObject(i).getString("issueImageFiveName");
                                }
//                            // String issueImagePathFive = jArray.getJSONObject(i).getString("issueImagePathFive");
                                String issueStatus = jArray.getJSONObject(i).getString("issueStatus");
                                String issueTitle = jArray.getJSONObject(i).getString("issueTitle");
                                String projectName = jArray.getJSONObject(i).getString("projectName");

                                Issue obj = new Issue();
                                obj.setIssueTitle(issueTitle);
                                obj.setIssueAssignTo(assignTo);
                                obj.setIssueStatus(issueStatus);
                                obj.setIssueCategory(issueCategory);
                                obj.setIssueDateRaised(issueDateRaised);
                                obj.setIssueDateFix(issueDateFix);
                                obj.setIssueDes(issueDes);
                                obj.setIssueImageOneName(issueImageOneName);
                                obj.setIssueImageTwoName(issueImageTwoName);
                                obj.setIssueImageThreeName(issueImageThreeName);
                                obj.setIssueImageFourName(issueImageFourName);
                                obj.setIssueImageFiveName(issueImageFiveName);
                                LogUtil.printLog("data_test2", " " + projectId + "siteID" + zipProjectLastId);
                                obj.setProjectId(zipProjectLastId);
                                obj.setProjectName(projectName);
                                obj.setIssueImagePathOne(imageStorePath);
                                obj.setIssueImagePathTwo(imageStorePath);
                                obj.setIssueImagePathThree(imageStorePath);
                                obj.setIssueImagePathFour(imageStorePath);
                                obj.setIssueImagePathFive(imageStorePath);

                                LocalDatabase.getInstance().addProjectIssue(obj);

                                try {
                                    Thread.sleep(1000);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }

                                //   zipProjectLastId=   LocalDatabase.getInstance().getLastId();
                                //  LogUtil.printLog(TAG, "zipProjectLastId = "+zipProjectLastId);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }

                if (entry.getName().equalsIgnoreCase("issue.json")) {
                    LogUtil.printLog("name_offline_json", "file " + entry.getName());
                    if (zipProjectLastId == 123) {
                        value = 1;
                    } else {
                        try {
                            String issueImageThreeName = "issueImageThree";
                            String issueImageFourName = "issueImageFour";
                            String issueImageFiveName = "issueImageFive";
                            JSONArray jArray = new JSONArray(readJsonProject(entry.getName(), filePath));
                            LogUtil.printLog("data_test2", "issue json" + jArray.length());

                            for (int i = 0; i < jArray.length(); ++i) {
                                String assignTo = jArray.getJSONObject(i).getString("issueAssignTo");
                                String issueCategory = jArray.getJSONObject(i).getString("issueCategory");
                                String issueDateFix = jArray.getJSONObject(i).getString("issueDateFix");
                                String issueDateRaised = jArray.getJSONObject(i).getString("issueDateRaised");
                                String issueDes = jArray.getJSONObject(i).getString("issueDes");
                                String issueImageOneName = jArray.getJSONObject(i).getString("issueImageOneName");
                                // String issueImagePathOne = jArray.getJSONObject(i).getString("issueImagePathOne");
                                String issueImageTwoName = jArray.getJSONObject(i).getString("issueImageTwoName");
                                // String issueImagePathTwo = jArray.getJSONObject(i).getString("issueImagePathTwo");
                                if (jArray.getJSONObject(i).has("issueImageThreeName")) {
                                    issueImageThreeName = jArray.getJSONObject(i).getString("issueImageThreeName");
                                }
//                            // String issueImagePathThree = jArray.getJSONObject(i).getString("issueImagePathThree");
                                if (jArray.getJSONObject(i).has("issueImageFourName")) {
                                    issueImageFourName = jArray.getJSONObject(i).getString("issueImageFourName");
                                }
//                            // String issueImagePathFour = jArray.getJSONObject(i).getString("issueImagePathFour");
                                if (jArray.getJSONObject(i).has("issueImageFiveName")) {
                                    issueImageFiveName = jArray.getJSONObject(i).getString("issueImageFiveName");
                                }
//                            // String issueImagePathFive = jArray.getJSONObject(i).getString("issueImagePathFive");
                                String issueStatus = jArray.getJSONObject(i).getString("issueStatus");
                                String issueTitle = jArray.getJSONObject(i).getString("issueTitle");
                                String projectName = jArray.getJSONObject(i).getString("projectName");

                                Issue obj = new Issue();
                                obj.setIssueTitle(issueTitle);
                                obj.setIssueAssignTo(assignTo);
                                obj.setIssueStatus(issueStatus);
                                obj.setIssueCategory(issueCategory);
                                obj.setIssueDateRaised(issueDateRaised);
                                obj.setIssueDateFix(issueDateFix);
                                obj.setIssueDes(issueDes);
                                obj.setIssueImageOneName(issueImageOneName);
                                obj.setIssueImageTwoName(issueImageTwoName);
                                obj.setIssueImageThreeName(issueImageThreeName);
                                obj.setIssueImageFourName(issueImageFourName);
                                obj.setIssueImageFiveName(issueImageFiveName);
                                LogUtil.printLog("data_test2", " " + projectId + "siteID" + zipProjectLastId);
                                obj.setProjectId(zipProjectLastId);
                                obj.setProjectName(projectName);
                                obj.setIssueImagePathOne(imageStorePath);
                                obj.setIssueImagePathTwo(imageStorePath);
                                obj.setIssueImagePathThree(imageStorePath);
                                obj.setIssueImagePathFour(imageStorePath);
                                obj.setIssueImagePathFive(imageStorePath);

                                LocalDatabase.getInstance().addProjectIssue(obj);

                                try {
                                    Thread.sleep(1000);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                                //   zipProjectLastId=   LocalDatabase.getInstance().getLastId();
                                //  LogUtil.printLog(TAG, "zipProjectLastId = "+zipProjectLastId);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    // continue;
                }

                if (entry.getName().endsWith(".jpg")) {
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());

                    File sourceFilePath = new File(filePath);
                    File destFilePath = new File(imageStorePath, entry.getName());

                    LogUtil.printLog(TAG, "source file path " + sourceFilePath);
                    LogUtil.printLog(TAG, "destFilePath  " + destFilePath);

                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeZipFileImage(sourceFilePath, destFilePath);
                }
            } else {
                // if the entry is a directory, make the directory
                LogUtil.printLog(TAG, "if the entry is a directory");
                File dir = new File(filePath);
                dir.mkdir();
            }
            zipIn.closeEntry();
            entry = zipIn.getNextEntry();
        }
        zipIn.close();
        File dir = new File(destDirectory);
        deleteUnZipFile(dir);
        getIssueInfoListFromDatabase();
    }

    private boolean deleteUnZipFile(File directory) {
        try {
                /*if (dir.isDirectory())
                {
                    String[] children = dir.list();
                    for (int i = 0; i < children.length; i++)
                    {
                        new File(dir, children[i]).delete();
                    }

                    dir.delete();
                }*/

            if (directory == null)
                return false;
            if (!directory.exists())
                return true;
            if (!directory.isDirectory())
                return false;

            String[] list = directory.list();

            // Some JVMs return null for File.list() when the
            // directory is empty.
            if (list != null) {
                for (String s : list) {
                    File entry = new File(directory, s);

                    //        System.out.println("\tremoving entry " + entry);

                    if (entry.isDirectory()) {
                        if (!deleteUnZipFile(entry))
                            return false;
                    } else {
                        if (!entry.delete())
                            return false;
                    }
                }
            }
            return directory.delete();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void storeZipFileImage(File sourceFilePath, File destFilePath) {
        try {
            copyImageProject(sourceFilePath, destFilePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

   /* private void getSnagObj(FetchSnagItemList lists1){
        lists = lists1;
        serverSnagList.add(lists);
    }*/

    private String readJsonProject(String fileName, String filePath) {

        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + "/" + "unzip",
                fileName); //path to your file assuming its in root of SD card

        String content = "";
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            try {
                StringBuilder sb = new StringBuilder();
                String line = br.readLine();

                while (line != null) {
                    sb.append(line);
                    line = br.readLine();
                }
                content = sb.toString();
            } finally {
                br.close();
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException io) {
            io.printStackTrace();
        }
        return content;
    }


    /**
     * Extracts a zip entry (file entry)
     *
     * @param fileName
     * @param zipIn
     * @param filePath @throws IOException
     */
    private void extractFile(ZipInputStream zipIn, String filePath, String fileName) throws IOException {
        BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath));
        byte[] bytesIn = new byte[BUFFER_SIZE];
        int read;
        while ((read = zipIn.read(bytesIn)) != -1) {
            bos.write(bytesIn, 0, read);
        }
        bos.close();
    }

    public void getFilesFromDir(File filesFromSD) {
        File[] listAllFiles = filesFromSD.listFiles();

        if (listAllFiles != null && listAllFiles.length > 0) {
            for (File currentFile : listAllFiles) {
                if (currentFile.isDirectory()) {
                    getFilesFromDir(currentFile);
                } else {
                    if (currentFile.getName().endsWith(".zip") && currentFile.getName().startsWith("Project_")) {

                        if (!currentFile.getName().equalsIgnoreCase("")) {
                            // File absolute path
                            zipFilePath = currentFile.getAbsolutePath();
                            // File Name
                            zipFileName = currentFile.getName();
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && !isVisited) {
            isVisited = true;
            if (SettingGeneralCustomization.settingChangeProjectList) {
                // LogUtil.printLog(TAG,"update my animal list");
                generalCustomization = new GeneralCustomization();
                generalCustomization = Util.getIssueLable(requireActivity());

                getProjectListFromDatabase();
                SettingGeneralCustomization.settingChangeProjectList = false;
                //MyAnimalDetail.update="no";
            }
        } else if (isVisited) {
            // this fragment is already in front of user
            // LogUtil.printLog(TAG,"no call");
            isVisited = false;
        }
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new MaterialSearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                processQuery(text);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                processQuery(text);
                return true;
            }
        });

        searchView.setOnSearchViewListener(new MaterialSearchView.SearchViewListener() {
            @Override
            public void onSearchViewShown() {
                searchView.setQuery(currentQuery, false);
            }

            @Override
            public void onSearchViewClosed() {
                currentQuery = "";
                projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
            }
        });
    }

    private void processQuery(String query) {
        LogUtil.printLog(TAG, "processQuery " + query);
        currentQuery = query;
        ArrayList<Project> result = new ArrayList<>();

        // case insensitive search
        for (Project project : projectInfoList) {
            if (project.getProjectName().toLowerCase().contains(query.toLowerCase())) {
                result.add(project);
                LogUtil.printLog(TAG, "processQuery " + project.getProjectName());
            }
        }
        projectListAdapter.setProjectInfoList(result, generalCustomization);
        projectListAdapter.notifyDataSetChanged();
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        //Util.hideSoftKeyBoard(requireActivity());
        menu.clear();
        actionBar.setHomeButtonEnabled(false); // disable the button
        actionBar.setDisplayHomeAsUpEnabled(false); // remove the left caret
        actionBar.setDisplayShowHomeEnabled(false); // remove the icon
        requireActivity().getMenuInflater().inflate(R.menu.menu_search_project, menu);
        // Set title bar
        searchView.setMenuItem(menu.findItem(R.id.action_search));
        setupSearch();
    }

    private void initAdapter() {
        layoutManager = new LinearLayoutManager(requireActivity());
        projectListRecycler.setLayoutManager(layoutManager);
        projectListRecycler.setNestedScrollingEnabled(false);
        projectListAdapter = new ProjectListAdapter(requireActivity());
        projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
        projectListRecycler.setAdapter(projectListAdapter);
        // issueListAdapter = new IssueListAdapterForAllIssue(requireActivity());

        getProjectListFromDatabase();

        projectListAdapter.setListener(new ProjectListAdapter.ProjectListListener() {
            @Override
            public void projectEditDelete(Project projectInfo, int position, Bitmap bitmap) {
                //  showContextMenu(projectInfo, llContextMenu, position);
                mProjectCopyImageBitmap = bitmap;
                showDialog(projectInfo, position);
            }

            @Override
            public void projectSync(Project project) {
                AddRecordForAdapter(project);
            }

            @Override
            public void projectDetail(Project project) {
                Util.hideKeyBoard(requireActivity());
                ProjectDetailFragment editProject = new ProjectDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(ProjectDetailFragment.PROJECT_DETAIL, project);
                editProject.setArguments(bundle);
                Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                        editProject, Constant.TAG_PROJECT_DETAIL);

                // dismissProgressDialog();
            }
        });
        //  dismissProgressDialog();
    }

    private void generateZipFile(int projectId) {
        createJsonFileForProject(projectId);
    }

    private void createJsonFileForProject(int projectId) {

        File root = new File(Environment.getExternalStorageDirectory() + "/Temp/");
        File project = new File(root.getAbsolutePath() + "/project");

        try {
            if (!root.exists()) {
                root.mkdirs();
            }

            if (!project.exists()) {
                project.mkdirs();
            }

            storeData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void storeData() {
        new GenerateZipTask().execute("zip");
    }

    private void showConfirmDialogForCopy(final Project projectInfo, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity(), R.style.MyDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        builder.setMessage(getString(R.string.confirm_copy_msg) + " project " + projectInfo.getProjectName() + "?");
        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                (dialog, which) -> {
                    // positive button logic
                    requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    dialog.dismiss();
                    showCopyProjectDialog(projectInfo);
                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                (dialog, which) -> {
                    // negative button logic
                    dialog.dismiss();
                    // Util.hideKeyBoard(requireActivity());
                });

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();
    }

    private void showCopyProjectDialog(Project projectInfo) {

        final Dialog dialog = new Dialog(requireActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.copy_project_dialog);
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogFullScreen;
        dialog.show();

        editTextProjectName = dialog.findViewById(R.id.editText_CopyProjectName);
        editTextProjectCode = dialog.findViewById(R.id.editText_CopyProjectSiteId);
        textViewProjectCreationDate = dialog.findViewById(R.id.textView_CopyProjectCreationDate);
        errorProjectName = dialog.findViewById(R.id.errorProjectName);
        errorProjectCode = dialog.findViewById(R.id.errorProjectCode);
        inputTypeProjectName = dialog.findViewById(R.id.inputTypeProjectName);
        inputTypeProjectCode = dialog.findViewById(R.id.inputTypeSiteId);
        textViewCountProjectName = dialog.findViewById(R.id.textView_CountProjectName);
        textViewCountProjectCode = dialog.findViewById(R.id.textView_CountProjectCode);

        editTextProjectName.setText(projectInfo.getProjectName());
        editTextProjectCode.setText(projectInfo.getProjectSiteId());
        textViewProjectCreationDate.setText(projectInfo.getDate());
        editTextProjectName.addTextChangedListener(new MyTextWatcher(editTextProjectName));
        editTextProjectCode.addTextChangedListener(new MyTextWatcher(editTextProjectCode));
        projectNameChCount(editTextProjectName);
        projectCodeChCount(editTextProjectCode);

        textViewProjectCreationDate.setOnClickListener(v -> setIssueRaisedDate("end", textViewProjectCreationDate));
        dialog.findViewById(R.id.btn_CopyProject).setOnClickListener(v -> submitForm(dialog));
    }

    private void projectNameChCount(final EditText editTextProjectName) {
        editTextProjectName.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constant.charCountProjectName)});
        editTextProjectName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = editTextProjectName.length();
                String charCount = String.valueOf(length);
                LogUtil.printLog("count", "" + charCount);
                textViewCountProjectName.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    editTextProjectName.setGravity(Gravity.START | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    editTextProjectName.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewCountProjectName.setTextColor(Color.parseColor("#FF0000"));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void projectCodeChCount(final EditText projectCode) {

        projectCode.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constant.charCountProjectCode)});
        projectCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = projectCode.length();
                String charCount = String.valueOf(length);
                LogUtil.printLog("count", "" + charCount);
                textViewCountProjectCode.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    projectCode.setGravity(Gravity.START | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    projectCode.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewCountProjectCode.setTextColor(Color.parseColor("#FF0000"));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void submitForm(Dialog dialog) {
        if (!validateProjectName()) {
            return;
        }

        if (!validateProjectCode()) {
            return;
        }

        if (!uniqueProjectCode()) {
            Toast.makeText(requireActivity(), "" + getString(R.string.successfully_updated), Toast.LENGTH_SHORT).show();
            // storeProjectInfoInDB();
            dialog.dismiss();
            copyProjectInfo.setProjectName(editTextProjectName.getText().toString());
            copyProjectInfo.setProjectSiteId(editTextProjectCode.getText().toString());
            copyProjectInfo.setDate(textViewProjectCreationDate.getText().toString());
            copyWholeProject();
        }
    }

    private boolean validateProjectName() {
        if (editTextProjectName.getText().toString().trim().isEmpty()) {
            errorProjectName.setText(getString(R.string.err_msg_project_name));
            editTextProjectName.setGravity(Gravity.START);
            return false;
        } else {
            errorProjectName.setText("");
            inputTypeProjectName.setErrorEnabled(false);
            editTextProjectName.setGravity(Gravity.START);
        }
        return true;
    }

    private boolean uniqueProjectCode() {
        boolean codeExist = LocalDatabase.getInstance().checkProjectCode(editTextProjectCode.getText().toString());
        if (codeExist) {
            errorProjectCode.setText(getString(R.string.err_msg_project_code_exist));
            // requestFocus(editTextProjectSiteId);
            editTextProjectCode.setGravity(Gravity.START);
            return true;
        } else {
            errorProjectCode.setText("");
            inputTypeProjectCode.setErrorEnabled(false);
            editTextProjectCode.setGravity(Gravity.START);
            return false;
        }
    }

    private boolean validateProjectCode() {
        if (editTextProjectCode.getText().toString().isEmpty()) {
            errorProjectCode.setText(getString(R.string.err_msg_project_code));
            //  requestFocus(editTextProjectSiteId);
            editTextProjectCode.setGravity(Gravity.START);
            return false;
        } else {
            errorProjectCode.setText("");
            inputTypeProjectCode.setErrorEnabled(false);
            editTextProjectCode.setGravity(Gravity.START);
        }
        return true;
    }

    private void copyWholeProject() {
        new CopyProjectIssueInfoTask().execute("copy_issue");
    }

    private void copyImageProject(File sourceFile, File destFile) {
        try {
            if (!sourceFile.exists()) {
                return;
            }

            FileChannel source = new FileInputStream(sourceFile).getChannel();
            FileChannel destination = new FileOutputStream(destFile).getChannel();
            if (destination != null && source != null) {
                destination.transferFrom(source, 0, source.size());
                source.close();
                destination.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void copyIssue() {
        new CopyIssueInfoTask().execute("copy_issue");
    }

    private void getIssueInfoListFromDatabase() {
        FragmentManager fm1 = requireActivity().getSupportFragmentManager();
        if (fm1 != null) {
            List<Fragment> fragments = fm1.getFragments();
            for (int i = 0; i < fragments.size() - 1; i++) {
                Fragment frag = fragments.get(i);
                if (frag != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if (frag instanceof FragmentIssue) {
                        // do something
                        ((FragmentIssue) frag).getIssueInfoListFromDatabase();
                        break;
                    }
                }
            }
        }
    }

    private void copyImage(File sourceFile, File destFile) throws IOException {
        try {
            if (!sourceFile.exists()) {
                return;
            }

            FileChannel source = new FileInputStream(sourceFile).getChannel();
            FileChannel destination = new FileOutputStream(destFile).getChannel();
            if (destination != null && source != null) {
                destination.transferFrom(source, 0, source.size());
                source.close();
                destination.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* Delete Project API Call */
    private void deleteProjectApi(int projectId) {
        final DeleteProjectRequest mProject = new DeleteProjectRequest();
        LoginResponse userInfo = UserPreferences.getLoginedUser();
        mProject.setUserId(Integer.parseInt(userInfo.getData().getUId()));
        mProject.setProjectId(projectId);
        /*String json = new Gson().toJson(mProject);
        LogUtil.printLog("ProjectDelete", "Projectdelete: " + json);*/
        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<DeleteProjectReponse> call = customerDetailAPI.deleteProjectOnServer(mProject);
        call.enqueue(new Callback<DeleteProjectReponse>() {
            @Override
            public void onResponse(@NonNull Call<DeleteProjectReponse> call, @NonNull retrofit2.Response<DeleteProjectReponse> response) {
                try {
                    //dismissProgressDialog();
                    if (response.body() != null) {
                        DeleteProjectReponse addRecordResponse = response.body();
                        /*if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            // Toast.makeText(getContext(),addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        } */
                        Toast.makeText(requireContext(), "server: " + addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<DeleteProjectReponse> call, @NonNull Throwable t) {
                // dismissProgressDialog();
                Toast.makeText(requireContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showConfirmDialog(final Project projectInfo, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity(), R.style.MyDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        /*builder.setMessage(getString(R.string.confirm_delete_msg) + " project " + projectInfo.getProjectName() + "?" +
                "\n" + "" + getString(R.string.all_the_issue));
      */
        builder.setMessage(getString(R.string.confirm_delete_msg) + " project " + projectInfo.getProjectName() + "?");

        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                (dialog, which) -> {
                    requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    if (NetworkCheck.isInternetAvailable(requireActivity())) {
                        if (projectInfo.getSyncStatus() == 1) {
                            List<Project> proList = LocalDatabase.getInstance().getProjectIdbyId(projectInfo.getProjectId());
                            if (proList.size() == 1) {
                                if (proList.get(0).getNewProjectId().equalsIgnoreCase("0") || proList.get(0).getNewProjectId() != null) {
                                    deleteProjectApi(Integer.parseInt(proList.get(0).getNewProjectId()));
                                }
                            }
                        }
                    } else {
                        showSnakeBar(getString(R.string.check_internet_Server));
                    }

                    LocalDatabase.getInstance().deleteProjectInfo(projectInfo.getProjectId());
                    dialog.dismiss();
                    projectInfoList.remove(position);
                    projectListRecycler.removeViewAt(position);
                    projectListAdapter.notifyItemRemoved(position);
                    projectListAdapter.notifyItemRangeChanged(position, projectInfoList.size());
                    String path = projectInfo.getProjectImagePath() + "/" + projectInfo.getProjectImageName();
                    deleteOldImageFile(path);
                    String projectId = String.valueOf(projectInfo.getProjectId());
                    new DeleteAllIssuesThatIsRelatedToThisProjectInfoTask().execute("delete_issue", projectId);
                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                (dialog, which) -> {
                    // negative button logic
                    dialog.dismiss();
                    // Util.hideKeyBoard(requireActivity());
                });

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();
    }

    private void deleteOldImageFile(String file) {
        try {
            File f = new File(file);
            if (f.exists()) {
                f.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void upDateTotalIssueCount(int projectId) {
        new updateProjectListTask().execute("update_list");
    }

    public void getProjectListFromDatabase() {
        projectInfoList = LocalDatabase.getInstance().getProject();
        if (projectInfoList != null && !projectInfoList.isEmpty()) {
            projectListRecycler.setVisibility(View.VISIBLE);
            rlEmpty.setVisibility(View.GONE);
            projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
            projectListAdapter.notifyDataSetChanged();

        } else {
            rlEmpty.setVisibility(View.VISIBLE);
            projectListRecycler.setVisibility(View.GONE);
        }
        //new ProjectInfoListTask().execute();
        dismissProgressDialog();
    }

    public void getProjectTotalIssueCount(int projectId) {
        int issueCount = LocalDatabase.getInstance().getIssueCount(projectId);
    }

    @OnClick(R.id.fab_AddNewProject)
    public void fabAdd(View view) {
        AddNewProject addNewProject = new AddNewProject();
        Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(),
                R.id.root_fragment_project_list,
                addNewProject, Constant.TAG_ADD_NEW_PROJECT);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            Util.hideSoftKeyBoard(requireActivity(), view);
            newCount = LocalDatabase.getInstance().getPdfReportCount();
            if (count < newCount) {
                showDialog();
            }
            //         Toast.makeText(requireActivity(), "Report is successfully generated", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDialog() {
        FragmentManager fm = requireActivity().getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for (int i = 0; i < fragments.size() - 1; i++) {
                Fragment fragment = fragments.get(i);
                if (fragment != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if (fragment instanceof ReportFragment) {
                        // do something
                        ((ReportFragment) fragment).reloadListView();
                        break;
                    }
                }
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity(), R.style.MyDialogTheme);
        //builder.setTitle(requireActivity().getString(R.string.dialog_title));
        builder.setMessage(requireActivity().getString(R.string.go_to_report));

        String positiveText = requireActivity().getString(R.string.Ok);
        builder.setPositiveButton(positiveText,
                (dialog, which) -> {
                    // positive button logic
                    TabLayout tabs = requireActivity().findViewById(R.id.home_tab_layout);
                    tabs.getTabAt(2).select();
                });

        /*String negativeText = requireActivity().getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dialog.dismiss();
                        // Util.hideKeyBoard(requireActivity());
                    }
                });*/

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();
    }

    private void storeZipFileNameInDB(int projectId, String zipFileName, String zipFilePath, String timeStamp) {
        LocalDatabase.getInstance().insertZipFileName(projectId, zipFileName, zipFilePath, timeStamp);
    }

    private void shareFile(File file) {
        LogUtil.printLog(TAG, "gmail " + file);
        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
        // File filePath = new File(String.valueOf(file));
        //Uri uri = Uri.fromFile(file).normalizeScheme();
        Uri uri = FileProvider.getUriForFile(requireActivity(), requireActivity().getPackageName() + ".provider", file);
        sharingIntent.setType("*/*");
        sharingIntent.putExtra(Intent.EXTRA_STREAM, uri);

        requireActivity().startActivity(Intent.createChooser(sharingIntent, "Share file using"));
    }

    private void createZip() {
        File root = new File(Environment.getExternalStorageDirectory() + "/Temp/");
        File des = new File(Environment.getExternalStorageDirectory() + "/Temp/" + projectName + ".zip");
        try {
            FileOutputStream fos = new FileOutputStream(Environment.getExternalStorageDirectory() + "/Temp/" + projectName + ".zip");
            ZipOutputStream zos = new ZipOutputStream(fos);
            File srcFile = new File(root.getAbsolutePath() + "/project");
            String src = srcFile.getAbsolutePath();

            addDirToArchive(zos, srcFile);

            // close the ZipOutputStream
            zos.close();
        } catch (IOException ioe) {
            System.out.println("Error creating zip file: " + ioe);
        }

        File projectDir = new File(root.getAbsolutePath() + "/project"); // it is my sub folder directory .. it can vary..
        deleteUnZipFile(projectDir);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.activity = (Activity) context;
        ProjectList.context = context;
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (requireActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                    requireActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,}, PERMISSION_REQUEST_CODE);
            } else {
                addShareProject();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                addShareProject();

            } else {
                Toast.makeText(activity, "Permission Is required for import the project", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // refresh the project list
    private void swipeToRefresh() {
        refreshLayout.setOnRefreshListener(() -> {
            if (NetworkCheck.isInternetAvailable(requireActivity())) {
                LoginResponse userInfo = UserPreferences.getLoginedUser();
                val = 2;
                fetchProjectFromServer(userInfo.getData().getUId());
                // SyncDbProject();
            } else {
                showSnakeBar(getString(R.string.check_internet));
            }
            refreshLayout.setRefreshing(false);
        });
    }

    public void showSnakeBar(String message) {
        Snackbar.make(requireActivity().findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
    }

    private void showContextMenu(final Project projectInfo, LinearLayout llContextMenu, final int position) {
        int[] location = new int[2];
        llContextMenu.getLocationOnScreen(location);
        //Initialize the Point with x, and y positions
        p = new Point();
        p.x = location[0];
        p.y = location[1];

        showPopup(requireActivity(), p, projectInfo, position);
    }

    private void showDialog(final Project projectInfo, final int position) {
        LinearLayout llEdit, llDelete, llReport, llCopy, llSave, removeDialog;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LinearLayout viewGroup = activity.findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) activity
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout;
        if (layoutInflater != null) {
            layout = layoutInflater.inflate(R.layout.custom_pop_up_menu_project2, viewGroup);
            builder.setView(layout);
            llEdit = layout.findViewById(R.id.llOnePopup);
            llDelete = layout.findViewById(R.id.llTwoPopup);
            llReport = layout.findViewById(R.id.llThreePopup);
            llCopy = layout.findViewById(R.id.llFourPopup);
            llSave = layout.findViewById(R.id.llFivePopup);
            removeDialog = layout.findViewById(R.id.removediaolg);

            llEdit.setOnClickListener(view -> {
                alert.dismiss();
                EditProjectFragment editProject = new EditProjectFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditProjectFragment.EDIT_PROJECT, projectInfo);
                editProject.setArguments(bundle);

                Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                        editProject, Constant.TAG_EDIT_PROJECT);
            });


            llDelete.setOnClickListener(view -> {
                showConfirmDialog(projectInfo, position);
                alert.dismiss();
                //Util.hideSoftKeyBoard(requireActivity(),view);
            });

            llReport.setOnClickListener(view -> {
                count = LocalDatabase.getInstance().getPdfReportCount();
                Intent myIntent = new Intent(requireActivity(), GenerateReport.class);
                myIntent.putExtra("from", "project_list");
                myIntent.putExtra("projectName", projectInfo.getProjectName());
                startActivityForResult(myIntent, 100);
                alert.dismiss();
            });

            llCopy.setOnClickListener(view -> {
                copyProjectInfo = new Project();
                copyProjectInfo = projectInfo;
                alert.dismiss();
                showConfirmDialogForCopy(projectInfo, position);
                //  copyWholeProject();
            });

            llSave.setOnClickListener(view -> {
                alert.dismiss();
                showZipFilterDialog(projectInfo);
            });

            removeDialog.setOnClickListener(view -> alert.dismiss());
        }

        //Creating dialog box
        alert = builder.create();
        alert.show();
    }

    /*@OnClick(R.id.button_AddNewProject)
    public void onButtonClick(View view) {
       // startActivity(new Intent(requireActivity(), AddNewProject.class));

        AddNewProject addNewProject = new AddNewProject();
        Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                addNewProject, Constant.TAG_ADD_NEW_PROJECT);
    }
*/

    private void showPopup(FragmentActivity context, Point p, final Project projectInfo, final int position) {
        int popupWidth = 430;
        LinearLayout llPopUp1, llPopUp2, llPopUp3, llPopUp4, llPopUp5;
        // Inflate the popup_layout.xml
        LinearLayout viewGroup = context.findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = layoutInflater.inflate(R.layout.custom_pop_up_menu_project, viewGroup);

        // Creating the PopupWindow
        popup = new PopupWindow(context);
        popup.setContentView(layout);
        popup.setWidth(popupWidth);
        // popup.setHeight(popupHeight);
        // popup.setFocusable(true);
        popup.setOutsideTouchable(true);
        // Some offset to align the popup a bit to the right, and a bit down, relative to button's position.
        int OFFSET_X = 30;
        int OFFSET_Y = 30;

        // Clear the default translucent background
        popup.setBackgroundDrawable(new BitmapDrawable());

        // Displaying the popup at the specified location, + offsets.
        popup.showAtLocation(layout, Gravity.NO_GRAVITY, p.x + OFFSET_X, p.y + OFFSET_Y);
        llPopUp1 = layout.findViewById(R.id.llOnePopup);
        llPopUp2 = layout.findViewById(R.id.llTwoPopup);
        llPopUp3 = layout.findViewById(R.id.llThreePopup);
        llPopUp4 = layout.findViewById(R.id.llFourPopup);
        llPopUp5 = layout.findViewById(R.id.llFivePopup);
        llPopUp1.setOnClickListener(view -> {
            popup.dismiss();
            EditProjectFragment editProject = new EditProjectFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable(EditProjectFragment.EDIT_PROJECT, projectInfo);
            editProject.setArguments(bundle);

            Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                    editProject, Constant.TAG_EDIT_PROJECT);
        });

        llPopUp2.setOnClickListener(view -> {
            showConfirmDialog(projectInfo, position);
            popup.dismiss();
            //Util.hideSoftKeyBoard(requireActivity(),view);
        });

        llPopUp3.setOnClickListener(view -> {
            count = LocalDatabase.getInstance().getPdfReportCount();
            Intent myIntent = new Intent(requireActivity(), GenerateReport.class);
            myIntent.putExtra("from", "project_list");
            myIntent.putExtra("projectName", projectInfo.getProjectName());
            startActivityForResult(myIntent, 100);
            popup.dismiss();
        });

        llPopUp4.setOnClickListener(view -> {
            copyProjectInfo = new Project();
            copyProjectInfo = projectInfo;
            popup.dismiss();
            showConfirmDialogForCopy(projectInfo, position);
            //  copyWholeProject();
        });

        llPopUp5.setOnClickListener(view -> {
            popup.dismiss();
            showZipFilterDialog(projectInfo);
        });
    }

    private void showZipFilterDialog(final Project projectInfo) {
        final Dialog dialog = new Dialog(requireActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.filter_dialog_for_gen_project_zip);
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogFullScreen;
        dialog.show();
        LinearLayout ll_AdvanceDialogDismiss = dialog.findViewById(R.id.ll_AdvanceDialogDismiss);
        ll_AdvanceDialogDismiss.setOnClickListener(view -> dialog.dismiss());

        TextView textViewProjectName = dialog.findViewById(R.id.textView_ZipProjectName);
        final TextView textViewStartDate = dialog.findViewById(R.id.textView_StartDate);
        final TextView textViewEndDate = dialog.findViewById(R.id.textView_EndDate);
        TextView textViewLabelStatus = dialog.findViewById(R.id.textViewLabelAdvanceSearchIssueStatus);
        //  textViewLabelIssue.setText(obj.getLabelIssueLabel());
        String status = generalCustomization.getLabelIssueLabel() + " Status";
        textViewLabelStatus.setText(status);
        TextView textViewLabelAssignTo = dialog.findViewById(R.id.textViewLabelAdvanceSearchAssignTo);
        textViewLabelAssignTo.setText(generalCustomization.getLabelAssignTo());
        Spinner spinnerIssueStatus = dialog.findViewById(R.id.spinner_ZipProjectStatus);
        AutoCompleteTextView autoCompleteTextViewAssignTo = dialog.findViewById(R.id.autocompleteTextView_AssignTo);
        autoCompleteTextViewAssignTo.setThreshold(1);
        textViewProjectName.setText(projectInfo.getProjectName());
        setAdvanceSearchSpinner(autoCompleteTextViewAssignTo, spinnerIssueStatus);

        textViewStartDate.setOnClickListener(v -> setIssueRaisedDate("start", textViewStartDate));

        textViewEndDate.setOnClickListener(v -> setIssueRaisedDate("end", textViewEndDate));

        dialog.findViewById(R.id.btn_GenerateZip).setOnClickListener(v -> {
            dialog.dismiss();
            Util.hideSoftKeyBoard(requireActivity());
            projectId = projectInfo.getProjectId();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
            String timeStamp = dateFormat.format(new Date());
            projectName = "Project_" + projectInfo.getProjectName() + "_" + timeStamp;
            generateZipFile(projectInfo.getProjectId());
        });
    }

    private void setIssueRaisedDate(final String dateType, final TextView textView) {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance((view, year, monthOfYear, dayOfMonth) -> {
            selectedtime = selectedtime + year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
            selectedtimetosend = selectedtime;
            Calendar calendar1 = Calendar.getInstance();
            calendar1.set(year, monthOfYear, dayOfMonth);
            // selecteddate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
            String date = Util.changeDatePickerDateFormat(calendar1.getTime(), generalCustomization.getLabelDateFormat());

            if (dateType.equals("start")) {
                textView.setText(date);
                startDate = Util.convertDateDDMMYY(generalCustomization.getLabelDateFormat(), textView.getText().toString());
                LogUtil.printLog(TAG, "start date " + calendar1.getTime() + " " + startDate);
            }

            if (dateType.equals("end")) {
                textView.setText(date);
                endDate = Util.convertDateDDMMYY(generalCustomization.getLabelDateFormat(), textView.getText().toString());
                LogUtil.printLog(TAG, "end date " + calendar1.getTime() + " " + endDate);
            }
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        //  dpd.setMaxDate(now);
        try {
            dpd.show(requireActivity().getFragmentManager(), "DatePickerDialog");
        } catch (Exception e) {
            Toast.makeText(getContext(), "" + e.toString(), Toast.LENGTH_LONG).show();
        }
    }

    private void setAdvanceSearchSpinner(AutoCompleteTextView autoCompleteTextViewAssignTo, Spinner spinnerIssueStatus) {
        setItemInAutoCompleteTextView(autoCompleteTextViewAssignTo);
        setItemInIssueTypeSpinner(spinnerIssueStatus);
    }

    private void setItemInIssueTypeSpinner(final Spinner spinnerIssueStatus) {
        ManageStatus obj = new ManageStatus();
        obj.setName(getString(R.string.all));
        ManageStatus objNot = new ManageStatus();
        objNot.setName(getString(R.string.please_select));
        manageStatusList = LocalDatabase.getInstance().getStatus();
        manageStatusList.add(0, objNot);
        manageStatusList.add(manageStatusList.size(), obj);
        LogUtil.printLog(TAG, "manage tag " + manageStatusList.size());
        if (manageStatusList != null && !manageStatusList.isEmpty()) {
            issueStatusTypeAdapter = new IssueStatusTypeAdapter(requireActivity(),
                    R.layout.spinner_row_issue_type, R.id.textView_IssueType, manageStatusList);
        }
        spinnerIssueStatus.setAdapter(issueStatusTypeAdapter);
        issueStatusTypeAdapter.notifyDataSetChanged();

        spinnerIssueStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // projectName = spinnerIssueProjectVise.getSelectedItem().toString();
                ManageStatus type;
                type = manageStatusList.get(i);
                statusType = type.getName();
                LogUtil.printLog(TAG, "status " + statusType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        for (int i = 0; i < manageStatusList.size(); i++) {
            ManageStatus type;
            type = manageStatusList.get(i);
            if (type.getName().equalsIgnoreCase(getString(R.string.All))) {
                spinnerIssueStatus.setSelection(i);
                break;
            }
        }
    }

 /*   public void showProgress() {
       view.findViewById(R.id.progress_bar).setVisibility(View.VISIBLE);
    }

    public void hideProgress() {
        view. findViewById(R.id.progress_bar).setVisibility(View.GONE);
    }*/

    private void setItemInAutoCompleteTextView(AutoCompleteTextView autoCompleteTextViewAssignTo) {
        List<Issue> assignToList;
        assignToList = LocalDatabase.getInstance().getAssignToFromIssueTable();
        if (assignToList != null && !assignToList.isEmpty()) {
            autoCompleteTextViewAssignTo.setAdapter(new ArrayAdapter<>(requireActivity(), android.R.layout.simple_list_item_1, assignToList));
            autoCompleteTextViewAssignTo.setOnItemClickListener((parent, view, position, id) -> {
                Issue assignTo = (Issue) parent.getItemAtPosition(position);
                LogUtil.printLog("setting", "" + assignTo.getIssueAssignTo());
                assignToStr = assignTo.getIssueAssignTo();
                InputMethodManager in = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                in.hideSoftInputFromWindow(view.getApplicationWindowToken(), 0);
            });
        }
    }

   /* @SuppressLint("StaticFieldLeak")
    public class fetchSnagTask extends AsyncTask<String, Void, String> {
        // List<FetchSnagItemList> lisRes = new ArrayList<>();

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(@NotNull String... params) {
            showProgressDialog();

            // new fethSnagTask().execute(projectInfoList.get(i).getNewProjectId());
            FatchAllSnagRequest user = new FatchAllSnagRequest();
            user.setProjectId(Integer.parseInt(params[0]));
            String json = new Gson().toJson(user);
            LogUtil.printLog(TAG, "Fatch all project by user id: " + json);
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
                            if (Integer.parseInt(objRes.getStatus()) == 200) {
                                if (objRes.getData() != null) {
                                    FetchAllSnagDataItem dataItem = objRes.getData();
                                    List<FetchSnagItemList> serverSnagList = dataItem.getFetchSnagItemLists();
                                    // SnagAddUpdateInDb(itemLists);
                                    //List<Issue> issueLocData = LocalDatabase.getInstance().getAllIssue();
                                    //List<Project> mGetProInfo = LocalDatabase.getInstance().getProject();
                                    if (serverSnagList != null) {
                                        for (int i = 0; i < serverSnagList.size(); i++) {
                                            Issue issue = new Issue();
                                            issue.setProjectId(Integer.parseInt((serverSnagList.get(i).getProjectId())));
                                            issue.setIssueTitle(serverSnagList.get(i).getTitle());
                                            issue.setIssueAssignTo(serverSnagList.get(i).getAssignTo());
                                            issue.setIssueStatus(serverSnagList.get(i).getStatus());
                                            issue.setIssueCategory(serverSnagList.get(i).getCategory());
                                            String[] parts = serverSnagList.get(i).getRaisedDate().split("-");
                                            String yyyyR = parts[0];
                                            String mmR = parts[1];
                                            String ddR = parts[2]; //2020/02/12
                                            String DateR = ddR + "-" + mmR + "-" + yyyyR;
                                            issue.setIssueDateRaised(DateR);

                                            String[] partF = serverSnagList.get(i).getDueDate().split("-");
                                            String yyyyF = partF[0];
                                            String mmF = partF[1];
                                            String ddF = partF[2]; //2020/02/12
                                            String DateF = ddF + "-" + mmF + "-" + yyyyF;
                                            issue.setIssueDateFix(DateF);
                                            issue.setIssueDes(serverSnagList.get(i).getItemDesc());
                                            issue.setIssueItemId(serverSnagList.get(i).getItemId());
                                            issue.setServerId(serverSnagList.get(i).getSnagSerId());
                                            issue.setSnagStatus(1);
                                            List<FetchSnagItemList> itemList = objRes.getData().getFetchSnagItemLists();
                                            List<FetchSnagItemImg> itemImgList = itemList.get(i).getItemImgs();
                                            if (itemImgList != null) {
                                                LogUtil.printLog(TAG, itemImgList.size());
                                                for (int k = 0; k < itemImgList.size(); k++) {
                                                    if (k == 0) {
                                                        issue.setIssueImageOneName(itemImgList.get(k).getImgName());
                                                        issue.setIssueImagePathOne(itemImgList.get(k).getImgUrl());
                                                        issue.setIssueImageOneId(itemImgList.get(k).getImageId());
                                                    }

                                                    if (k == 1) {
                                                        issue.setIssueImageTwoName(itemImgList.get(k).getImgName());
                                                        issue.setIssueImagePathTwo(itemImgList.get(k).getImgUrl());
                                                        issue.setIssueImageTwoId(itemImgList.get(k).getImageId());
                                                    }

                                                    if (k == 2) {
                                                        issue.setIssueImageThreeName(itemImgList.get(k).getImgName());
                                                        issue.setIssueImagePathThree(itemImgList.get(k).getImgUrl());
                                                        issue.setIssueImageThreeId(itemImgList.get(k).getImageId());
                                                    }

                                                    if (k == 3) {
                                                        issue.setIssueImageFourName(itemImgList.get(k).getImgName());
                                                        issue.setIssueImagePathFour(itemImgList.get(k).getImgUrl());
                                                        issue.setIssueImageFourId(itemImgList.get(k).getImageId());
                                                    }

                                                    if (k == 4) {
                                                        issue.setIssueImageFiveName(itemImgList.get(k).getImgName());
                                                        issue.setIssueImagePathFive(itemImgList.get(k).getImgUrl());
                                                        issue.setIssueImageFiveId(itemImgList.get(k).getImageId());
                                                    }
                                                }
                                            }
                                            LocalDatabase.getInstance().addProjectIssue(issue);
                                            LogUtil.printLog("insertSnag", "insertSnag " + serverSnagList.get(i));
                                        }
                                    }
                                    LogUtil.printLog("syncSnagResponseServerList", "fetchsnag " + serverSnagList);
                                    LogUtil.printLog("syncSnagResponse", "fetchsnag " + dataItem.getFetchSnagItemLists());
                                }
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
                    Toast.makeText(context, "Please try again later.", Toast.LENGTH_SHORT).show();
                }
            });

            // fatchSnagFromServerApi());
            return "added snags";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            //  Toast.makeText(context,"snag added to Db",Toast.LENGTH_SHORT).show();
            LogUtil.printLog(TAG, "onPostExecute");
            //          List<Issue> issueInfoListIssue = LocalDatabase.getInstance().getAllIssue();
//            issueListAdapter.setIssueInfoList(issueInfoListIssue, generalCustomization);
            //        issueListAdapter.notifyDataSetChanged();
            getIssueInfoListFromDatabase();
            dismissProgressDialog();

            //updateProjectIssueCount(copyIssueInfo.getProjectId());
        }
    }*/
   public class fetchSnagTask extends AsyncTask<String, Void, String> {

       @Override
       protected void onPreExecute() {
           super.onPreExecute();
           showProgressDialog();
       }

       @Override
       protected String doInBackground(@NotNull String... params) {

           try {
               int projectId = Integer.parseInt(params[0]);

               FatchAllSnagRequest user = new FatchAllSnagRequest();
               user.setProjectId(projectId);

               Retrofit retrofit = RetrofitUtil.getSimpleApi();
               CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);

               Call<FetchAllSnagResponse> call = customerDetailAPI.getSnagListFromServer(user);

               retrofit2.Response<FetchAllSnagResponse> response = call.execute();

               if (response.isSuccessful() && response.body() != null) {

                   FetchAllSnagResponse objRes = response.body();

                   if (Integer.parseInt(objRes.getStatus()) == 200 &&
                           objRes.getData() != null &&
                           objRes.getData().getFetchSnagItemLists() != null) {

                       List<FetchSnagItemList> serverSnagList =
                               objRes.getData().getFetchSnagItemLists();

                       for (int i = 0; i < serverSnagList.size(); i++) {

                           FetchSnagItemList item = serverSnagList.get(i);

                           Issue issue = new Issue();
                           issue.setProjectId(Integer.parseInt(item.getProjectId()));
                           issue.setIssueTitle(item.getTitle());
                           issue.setIssueAssignTo(item.getAssignTo());
                           issue.setIssueStatus(item.getStatus());
                           issue.setIssueCategory(item.getCategory());
                           issue.setIssueDes(item.getItemDesc());
                           issue.setIssueItemId(item.getItemId());
                           issue.setServerId(item.getSnagSerId());
                           issue.setSnagStatus(1);

                           // Convert Raised Date
                           if (item.getRaisedDate() != null) {
                               String[] parts = item.getRaisedDate().split("/");
                               if (parts.length == 3) {
                                   issue.setIssueDateRaised(parts[2] + "-" + parts[1] + "-" + parts[0]);
                               }
                           }

                           // Convert Due Date
                           if (item.getDueDate() != null) {
                               String[] parts = item.getDueDate().split("/parmar_roshan");
                               if (parts.length == 3) {
                                   issue.setIssueDateFix(parts[2] + "-" + parts[1] + "-" + parts[0]);
                               }
                           }

                           // Add Image Data
                           List<FetchSnagItemImg> itemImgList = item.getItemImgs();
                           if (itemImgList != null) {
                               for (int k = 0; k < itemImgList.size(); k++) {
                                   FetchSnagItemImg img = itemImgList.get(k);

                                   switch (k) {
                                       case 0:
                                           issue.setIssueImageOneName(img.getImgName());
                                           issue.setIssueImagePathOne(img.getImgUrl());
                                           issue.setIssueImageOneId(img.getImageId());
                                           break;

                                       case 1:
                                           issue.setIssueImageTwoName(img.getImgName());
                                           issue.setIssueImagePathTwo(img.getImgUrl());
                                           issue.setIssueImageTwoId(img.getImageId());
                                           break;

                                       case 2:
                                           issue.setIssueImageThreeName(img.getImgName());
                                           issue.setIssueImagePathThree(img.getImgUrl());
                                           issue.setIssueImageThreeId(img.getImageId());
                                           break;

                                       case 3:
                                           issue.setIssueImageFourName(img.getImgName());
                                           issue.setIssueImagePathFour(img.getImgUrl());
                                           issue.setIssueImageFourId(img.getImageId());
                                           break;

                                       case 4:
                                           issue.setIssueImageFiveName(img.getImgName());
                                           issue.setIssueImagePathFive(img.getImgUrl());
                                           issue.setIssueImageFiveId(img.getImageId());
                                           break;
                                   }
                               }
                           }

                           LocalDatabase.getInstance().addProjectIssue(issue);
                       }

                   }
               }

           } catch (Exception e) {
               e.printStackTrace();
           }

           return "added snags";
       }

       @Override
       protected void onPostExecute(String result) {
           super.onPostExecute(result);
           //  Toast.makeText(context,"snag added to Db",Toast.LENGTH_SHORT).show();
           LogUtil.printLog(TAG, "onPostExecute");
           //          List<Issue> issueInfoListIssue = LocalDatabase.getInstance().getAllIssue();
//            issueListAdapter.setIssueInfoList(issueInfoListIssue, generalCustomization);
           //        issueListAdapter.notifyDataSetChanged();
           getIssueInfoListFromDatabase();
           dismissProgressDialog();

           //updateProjectIssueCount(copyIssueInfo.getProjectId());
       }
   }

    @SuppressLint("StaticFieldLeak")
    private class fatchSnagFromServerTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(@NotNull String... params) {

            List<Project> proData = LocalDatabase.getInstance().getProject();
            if (proData != null) {
                for (int i = 0; i < proData.size(); i++) {
                    if (proData.get(i).getNewProjectId() != null) {
                        //fatchSnagFromServerApi(Integer.parseInt(proData.get(i).getNewProjectId()));
                    }
                }
            }
            return "issue list";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
           /* LogUtil.printLog(TAG, "onPostExecute");
            issueListAdapter.setIssueInfoList(issueInfoList, obj);
            issueListAdapter.notifyDataSetChanged();
            getIssueInfoListFromDatabase();
            updateProjectIssueCount(copyIssueInfo.getProjectId());
            dismissProgressDialog();*/

        }
    }

    @SuppressLint("StaticFieldLeak")
    public class projectDetailApiTask extends AsyncTask<String, Void, String> {
        // List<FetchSnagItemList> lisRes = new ArrayList<>();

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(@NotNull String... params) {
            showProgressDialog();
            ProjectDetailsApi(params[0], params[1]);
            return "added snags";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            //  Toast.makeText(context,"snag added to Db",Toast.LENGTH_SHORT).show();
            // LogUtil.printLog(TAG, "onPostExecute");
            //          List<Issue> issueInfoListIssue = LocalDatabase.getInstance().getAllIssue();
//            issueListAdapter.setIssueInfoList(issueInfoListIssue, generalCustomization);
            //        issueListAdapter.notifyDataSetChanged();
            // getIssueInfoListFromDatabase();
            dismissProgressDialog();
            //updateProjectIssueCount(copyIssueInfo.getProjectId());
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class setOfflineSyncSnagApiListTask extends AsyncTask<Issue, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(Issue... params) {
            // List<Project> mGetProInfo = LocalDatabase.getInstance().getProject();
            for (int i = 0; i < listIssueOffline.size(); i++) {
                if (listIssueOffline.get(i).getSnagStatus() == 0) {
                    setSyncSnagApiForOffline(listIssueOffline.get(i));
                    //new setOfflineSyncSnagApiListTask().execute(listIssueOffline.get(i));
                }
            }
            // setSyncSnagApiForOffline(params[0]);
            return "snag inserted";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            listIssueOffline = new ArrayList<>();
            listIssueOffline = LocalDatabase.getInstance().getAllIssue();

            dismissProgressDialog();
            //refreshLayout.setRefreshing(false);
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class AddServerIssueInfoTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            for (int i = 0; i < addServerSnagDataList.size(); i++) {
                SnagDetailsApi(addServerSnagDataList.get(i).getSnagId(), String.valueOf(addServerSnagDataList.get(i).getProjctId()));
            }
            return "Issue inserted";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            //  Util.showSnackBar(rootLayout, getString(R.string.successfully_inserted));
            //  Toast.makeText(requireActivity(), "" + getString(R.string.successfully_inserted), Toast.LENGTH_LONG).show();
            //List<Issue> issueInfoListIssue = LocalDatabase.getInstance().getAllIssue();
            //issueListAdapter.setIssueInfoList(issueInfoListIssue, settingGenCus);
            //issueListAdapter.notifyDataSetChanged();
            //getIssueInfoListFromDatabase();
            dismissProgressDialog();
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class updateDatabaseProjectListTask extends AsyncTask<List<Projects.ProjectInfo>, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(List<Projects.ProjectInfo>... params) {

            List<Project> mGetProInfo = LocalDatabase.getInstance().getProject();
            for (int i = 0; i < serverProjectList.size(); i++) {
                // fatchSnagFromServerApi(Integer.parseInt(serverProjectList.get(i).getProjectId()));
                Project obj = new Project();

                //new Connecting().execute(serverProjectList.get(i).getProjectImagePath());
                // String imagePath = imageDownload(serverProjectList.get(i).getProjectImagePath(),serverProjectList.get(i).getProjectImageName());
                //  LogUtil.printLog("imagePath", "imagePath" + imagePath);
                // downloadImageFromUrl(serverProjectList.get(i).getProjectImagePath(),serverProjectList.get(i).getProjectImageName());
                obj.setProjectName(serverProjectList.get(i).getProjectName());
                obj.setProjectImageName(serverProjectList.get(i).getProjectImageName()); //projectImageName
                String[] parts = serverProjectList.get(i).getDate().split("/");
                //  LoginResponse sub = new LoginResponse();

                    String yyyy = parts[0];
                    String mm = parts[1];
                    String dd = parts[2];
                    //String Date = yyyy + "-" + mm + "-" + dd;
                    String Date = dd + "-" + mm + "-" + yyyy;
                    obj.setDate(Date);
                //2020/02/12

                obj.setProjectLocation(serverProjectList.get(i).getProjectLocation());
                obj.setProjectDis(serverProjectList.get(i).getProjectDis());
                obj.setProjectImagePath(serverProjectList.get(i).getProjectImagePath());//pathImageProject
                obj.setOwnername(serverProjectList.get(i).getHomeOwner());
                obj.setServerId(serverProjectList.get(i).getServerId()); //server id
                obj.setSyncStatus(Integer.parseInt(serverProjectList.get(i).getProjectStatus()));
                obj.setTotalSnags(serverProjectList.get(i).getTotalIssue());///
                obj.setNewProjectId(serverProjectList.get(i).getProjectId());
                obj.setProjectSiteId(serverProjectList.get(i).getProjectCode());

                if ((mGetProInfo.size() > 0)) {
                    for (int j = 0; j < mGetProInfo.size(); j++) {
                        if (serverProjectList.get(i).getServerId().equals(mGetProInfo.get(j).getServerId())) {
                            LocalDatabase.getInstance().updateFetchRecord(obj);
                        } else {
                            LocalDatabase.getInstance().addProjectInfo(obj);
                        }
                    }
                } else {
                    LocalDatabase.getInstance().addProjectInfo(obj);
                }
            }
            return "Project inserted";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            // snagVal = 2;

            if (projectInfoList.size() > 0) {
                projectInfoList.clear();
            }
            projectInfoList = LocalDatabase.getInstance().getProject();
            if (projectInfoList != null && !projectInfoList.isEmpty()) {
                projectListRecycler.setVisibility(View.VISIBLE);
                rlEmpty.setVisibility(View.GONE);
                projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
                projectListAdapter.notifyDataSetChanged();
                //projctImage

            } else {
                rlEmpty.setVisibility(View.VISIBLE);
                projectListRecycler.setVisibility(View.GONE);
            }
            updateLastSyncTime();
            fetchSnagDataFun();
            dismissProgressDialog();
            refreshLayout.setRefreshing(false);
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class AddShareProjectIssueInfoListTask extends AsyncTask<Void, Void, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // showProgressDialog();
        }

        @Override
        protected String doInBackground(Void... voids) {
            String b = requireActivity().getIntent().getData().getPath();
            LogUtil.printLog(TAG, "mimetype = " + b);
            File downloadDir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS).getAbsolutePath());

            if (!downloadDir.exists()) {
                LogUtil.printLog("dataa", "mimetype = " + b);
                downloadDir.mkdir();
            } else {
                LogUtil.printLog("dataaa", "mimetype = " + downloadDir);
            }
            getFilesFromDir(downloadDir);
            unzipFile(zipFilePath, zipFileName);
            return "add";
        }

        protected void onPostExecute(String add) {
            LogUtil.printLog("pro", "onPostExecute");
            getProjectListFromDatabase();
            dismissProgressDialog();
        }
    }

    public class MyTextWatcher implements TextWatcher {

        private View view;

        private MyTextWatcher(View view) {
            this.view = view;
        }

        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        public void afterTextChanged(Editable editable) {
            switch (view.getId()) {
                case R.id.editText_CopyProjectName:
                    validateProjectName();
                    break;

                case R.id.editText_CopyProjectSiteId:
                    validateProjectCode();
                    break;
            }
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class CopyProjectIssueInfoTask extends AsyncTask<String, Void, String> {
        CopyProjectIssueInfoTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            LogUtil.printLog(TAG, "onPreExecute");
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("copy_issue")) {
                LogUtil.printLog(TAG, "copyProjectInfo :- " + copyProjectInfo.toString());
                /*{
                  "create_date": "",( Option available )
                  "image_name": "",(Change)
                  "p_owner_name": "",(Same)
                  "project_code": "",( Option available )
                  "p_desc": "",(Same)
                  "p_img": "data:image/jpeg;base64",(Same)
                  "p_loca": "",(Same)
                  "p_name": "",( Option available )
                  "server_id": "",( New Generate)
                  "p_unix_time": "",( New Generate)
                  "u_id": 39 (Same)
                }*/
                // Get image storage path
                String imageFileName = Util.getImageName();
                String imageStorePath = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), imageFileName);
                /*if (mProjectCopyImageBitmap != null) {
                    File dir = new File(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, imageFileName, mProjectCopyImageBitmap);
                    mProjectCopyImageBitmap = null;
                }*/

                // copy image from server
                if (copyProjectInfo.getProjectImagePath().contains("http")) {
                    Glide.with(requireContext())
                            .asBitmap()
                            .load(copyProjectInfo.getProjectImagePath())
                            .into(new CustomTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                    File dir = new File(imageStorePath);
                                    if (!dir.exists()) {
                                        dir.mkdirs();
                                    }
                                    storeImage(dir, imageFileName, resource);
                                }

                                @Override
                                public void onLoadCleared(@Nullable Drawable placeholder) {

                                }
                            });
                } else {
                    // Copy image when file is available in local
                    File sourceFilePathFive = new File(copyProjectInfo.getProjectImagePath(), copyProjectInfo.getProjectImageName());
                    File destFilePathFive = new File(imageStorePath, imageFileName);
                    try {
                        copyImage(sourceFilePathFive, destFilePathFive);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                Project projectObj = new Project();
                projectObj.setProjectName(copyProjectInfo.getProjectName() + " Copy");
                projectObj.setDate(copyProjectInfo.getDate());
                projectObj.setProjectDis(copyProjectInfo.getProjectDis());
                projectObj.setProjectLocation(copyProjectInfo.getProjectLocation());
                projectObj.setOwnername("test");
                projectObj.setProjectSiteId(copyProjectInfo.getProjectSiteId());//ProjectCode
                projectObj.setSyncStatus(0);
                projectObj.setServerId(Util.getSaltString());//Server Random ID
                projectObj.setProjectImageName(imageFileName);
                projectObj.setProjectImagePath(imageStorePath);

                LogUtil.printLog(TAG, "projectObj:- " + projectObj.toString());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                LocalDatabase.getInstance().addProjectInfo(projectObj);

                if (NetworkCheck.isInternetAvailable(context)) {
                    AddRecordApi(projectObj);
                }
            }
            return "project copied";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            LogUtil.printLog(TAG, "onPostExecute");
            projectInfoList = new ArrayList<>();
            projectInfoList = LocalDatabase.getInstance().getProject();
            if (projectInfoList != null && !projectInfoList.isEmpty()) {
                projectListRecycler.setVisibility(View.VISIBLE);
                rlEmpty.setVisibility(View.GONE);
                projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
                projectListAdapter.notifyDataSetChanged();
            } else {
                rlEmpty.setVisibility(View.VISIBLE);
                projectListRecycler.setVisibility(View.GONE);
            }

            lastId = LocalDatabase.getInstance().getLastId();
            LogUtil.printLog(TAG, "onPostExecute last id " + lastId);

            //getIssueInfoListFromDatabase();
            //updateProjectIssueCount(copyIssueInfo.getProjectId());

            //   copyIssue();
            new CopyIssueInfoTask().execute("copy_issue");
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class CopyIssueInfoTask extends AsyncTask<String, Void, String> {
        CopyIssueInfoTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            LogUtil.printLog(TAG, "onPreExecute");
            //showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];

            if (val.equals("copy_issue")) {
                LogUtil.printLog(TAG, "doInBackground");
                issueInfoList = new ArrayList<>();
                issueInfoList = LocalDatabase.getInstance().getIssue(copyProjectInfo.getProjectId());
                LogUtil.printLog(TAG, "doInBackground issue info list " + issueInfoList.size());
                Issue issueObj, copyIssueInfo;
                for (int i = 0; i < issueInfoList.size(); i++) {
                    issueObj = new Issue();
                    copyIssueInfo = new Issue();
                    copyIssueInfo = issueInfoList.get(i);
                    issueObj.setIssueTitle(copyIssueInfo.getIssueTitle());
                    issueObj.setIssueAssignTo(copyIssueInfo.getIssueAssignTo());
                    issueObj.setIssueStatus(copyIssueInfo.getIssueStatus());
                    issueObj.setIssueCategory(copyIssueInfo.getIssueCategory());
                    issueObj.setIssueDateRaised(copyIssueInfo.getIssueDateRaised());
                    issueObj.setIssueDateFix(copyIssueInfo.getIssueDateFix());
                    issueObj.setIssueDes(copyIssueInfo.getIssueDes());
                    issueObj.setProjectId(lastId);
                    issueObj.setProjectName(copyIssueInfo.getProjectName());


                    if (copyIssueInfo.getIssueImageOneName() != null) {
                        if (copyIssueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
                            issueObj.setIssueImageOneName("issueImageOne");
                            LogUtil.printLog(TAG, "copy image1= " + copyIssueInfo.getIssueImageOneName());

                        } else {
                            LogUtil.printLog(TAG, "copy image1= " + copyIssueInfo.getIssueImageOneName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameOne = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageOneName(imageFileNameOne);

                            String imageStorePathOne = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), imageFileNameOne);
                            LogUtil.printLog(TAG, "imageStorePath" + imageStorePathOne);
                            issueObj.setIssueImagePathOne(imageStorePathOne);
                            File sourceFilePathOne = new File(copyIssueInfo.getIssueImagePathOne(), copyIssueInfo.getIssueImageOneName());
                            File destFilePathOne = new File(imageStorePathOne, imageFileNameOne);
                            try {
                                copyImage(sourceFilePathOne, destFilePathOne);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    if (copyIssueInfo.getIssueImageTwoName() != null) {
                        if (copyIssueInfo.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
                            issueObj.setIssueImageTwoName("issueImageTwo");
                            LogUtil.printLog(TAG, "copy image2= " + copyIssueInfo.getIssueImageTwoName());
                        } else {
                            LogUtil.printLog(TAG, "copy image2= " + copyIssueInfo.getIssueImageTwoName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameTwo = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageTwoName(imageFileNameTwo);

                            String imageStorePathTwo = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), imageFileNameTwo);
                            LogUtil.printLog(TAG, "imageStorePath" + imageStorePathTwo);
                            issueObj.setIssueImagePathTwo(imageStorePathTwo);
                            File sourceFilePathTwo = new File(copyIssueInfo.getIssueImagePathTwo(), copyIssueInfo.getIssueImageTwoName());
                            File destFilePathTwo = new File(imageStorePathTwo, imageFileNameTwo);
                            try {
                                copyImage(sourceFilePathTwo, destFilePathTwo);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    if (copyIssueInfo.getIssueImageThreeName() != null) {
                        if (copyIssueInfo.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                            issueObj.setIssueImageThreeName("issueImageThree");
                            LogUtil.printLog(TAG, "copy image3= " + copyIssueInfo.getIssueImageThreeName());
                        } else {
                            LogUtil.printLog(TAG, "copy image2= " + copyIssueInfo.getIssueImageThreeName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameThree = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageThreeName(imageFileNameThree);

                            String imageStorePathThree = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), imageFileNameThree);
                            LogUtil.printLog(TAG, "imageStorePath" + imageStorePathThree);
                            issueObj.setIssueImagePathThree(imageStorePathThree);
                            File sourceFilePathThree = new File(copyIssueInfo.getIssueImagePathThree(), copyIssueInfo.getIssueImageThreeName());
                            File destFilePathThree = new File(imageStorePathThree, imageFileNameThree);
                            try {
                                copyImage(sourceFilePathThree, destFilePathThree);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    if (copyIssueInfo.getIssueImageFourName() != null) {
                        if (copyIssueInfo.getIssueImageFourName().equalsIgnoreCase("issueImageFour")) {
                            issueObj.setIssueImageFourName("issueImageFour");
                            LogUtil.printLog(TAG, "copy image4= " + copyIssueInfo.getIssueImageFourName());

                        } else {
                            LogUtil.printLog(TAG, "copy image2= " + copyIssueInfo.getIssueImageFourName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameFour = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageFourName(imageFileNameFour);

                            String imageStorePathFour = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), imageFileNameFour);
                            LogUtil.printLog(TAG, "imageStorePath" + imageStorePathFour);
                            issueObj.setIssueImagePathFour(imageStorePathFour);
                            File sourceFilePathFour = new File(copyIssueInfo.getIssueImagePathFour(), copyIssueInfo.getIssueImageFourName());
                            File destFilePathFour = new File(imageStorePathFour, imageFileNameFour);
                            try {
                                copyImage(sourceFilePathFour, destFilePathFour);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    if (copyIssueInfo.getIssueImageFiveName() != null) {
                        if (copyIssueInfo.getIssueImageFiveName().equalsIgnoreCase("issueImageFive")) {
                            issueObj.setIssueImageFiveName("issueImageFive");
                            LogUtil.printLog(TAG, "copy image5= " + copyIssueInfo.getIssueImageFiveName());

                        } else {
                            LogUtil.printLog(TAG, "copy image5= " + copyIssueInfo.getIssueImageFiveName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameFive = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageFiveName(imageFileNameFive);

                            String imageStorePathFive = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), imageFileNameFive);
                            LogUtil.printLog(TAG, "imageStorePath" + imageStorePathFive);
                            issueObj.setIssueImagePathFive(imageStorePathFive);
                            File sourceFilePathFive = new File(copyIssueInfo.getIssueImagePathFive(), copyIssueInfo.getIssueImageFiveName());
                            File destFilePathFive = new File(imageStorePathFive, imageFileNameFive);
                            try {
                                copyImage(sourceFilePathFive, destFilePathFive);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    LocalDatabase.getInstance().addProjectIssue(issueObj);

                }
            }
            return "Issue copyed";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            LogUtil.printLog(TAG, "onPostExecute successfully copy whole issue ");
           /* issueListAdapter.setIssueInfoList(issueInfoList, obj);
            issueListAdapter.notifyDataSetChanged();
            getIssueInfoListFromDatabase();
            updateProjectIssueCount(copyIssueInfo.getProjectId());
           */
            getProjectListFromDatabase();
            getIssueInfoListFromDatabase();
            dismissProgressDialog();
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class updateProjectListTask extends AsyncTask<String, Void, String> {
        updateProjectListTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("update_list")) {

                getProjectListFromDatabase();
            }

            return "Issue inserted";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            dismissProgressDialog();
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class DeleteAllIssuesThatIsRelatedToThisProjectInfoTask extends AsyncTask<String, Void, String> {
        DeleteAllIssuesThatIsRelatedToThisProjectInfoTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("delete_issue")) {
                int projectId = Integer.parseInt(params[1]);
                issueInfoList = LocalDatabase.getInstance().getIssue(projectId);
                Issue issueInfo;
                for (int i = 0; i < issueInfoList.size(); i++) {
                    issueInfo = issueInfoList.get(i);
                    try {
                        // delete issue image one
                        String pathOne = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
                        if (!pathOne.isEmpty()) {
                            LogUtil.printLog(TAG, "image path " + pathOne);
                            deleteOldImageFile(pathOne);
                        }

                        // delete issue image Two
                        String pathTwo = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
                        if (!pathTwo.isEmpty()) {
                            LogUtil.printLog(TAG, "image path " + pathTwo);
                            deleteOldImageFile(pathTwo);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                LocalDatabase.getInstance().deleteAllIssue(projectId);
            }
            deleteProject = "yes";
            return "Issue inserted";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            dismissProgressDialog();
            //  Util.showSnackBar(rootLayout, getString(R.string.successfully_inserted));
            Toast.makeText(requireActivity(), "" + getString(R.string.successfully_deleted), Toast.LENGTH_LONG).show();
            if (projectInfoList.size() == 0) {
                rlEmpty.setVisibility(View.VISIBLE);
                projectListRecycler.setVisibility(View.GONE);
            }
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class ProjectInfoListTask extends AsyncTask<Void, Void, List<Project>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
            LogUtil.printLog(TAG, "show progress");
        }

        @Override
        protected List<Project> doInBackground(Void... voids) {
            projectInfoList = LocalDatabase.getInstance().getProject();
            LogUtil.printLog(TAG, "doInBackground" + projectInfoList.size());
            return projectInfoList;
        }


        protected void onPostExecute(List<Project> projectInfoList) {
            LogUtil.printLog(TAG, "" + projectInfoList.size());
            super.onPostExecute(projectInfoList);

            if (!projectInfoList.isEmpty()) {
                // rlEmpty.setVisibility(View.GONE);
                projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
                projectListAdapter.notifyDataSetChanged();

            } /*else {
                 rlEmpty.setVisibility(View.VISIBLE);
                 projectListAdapter.notifyDataSetChanged();
                Util.showSnackBar(rootLayout, message);
            }*/
            dismissProgressDialog();
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class GenerateZipTask extends AsyncTask<String, Void, String> {
        GenerateZipTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("zip")) {
                File root = new File(Environment.getExternalStorageDirectory() + "/Temp/");
                File project = new File(root.getAbsolutePath() + "/project"); // it is my sub folder directory .. it can vary..
                projectInfo = new ArrayList<>();
                issueInfo = new ArrayList<>();
                LogUtil.printLog(TAG, "project id " + projectId + " " + statusType);
                projectInfo = LocalDatabase.getInstance().getProjectById(projectId);
                issueInfo = LocalDatabase.getInstance().getIssueListForGenZipFile(projectId, assignToStr, startDate, endDate, statusType);

                LogUtil.printLog(TAG, "project info size " + projectInfo.size());
                LogUtil.printLog(TAG, "issue info size " + issueInfo.size());

                Issue obj;
                for (int i = 0; i < issueInfo.size(); i++) {
                    obj = issueInfo.get(i);
                    LogUtil.printLog(TAG, "filter --- " + obj.getIssueDateRaised());
                }

                if (!projectInfo.isEmpty()) {
                    Gson gson = new GsonBuilder().create();
                    JsonArray projectJsonArray = gson.toJsonTree(projectInfo).getAsJsonArray();
                    String s = projectJsonArray.toString();
                    LogUtil.printLog(TAG, "json " + s);
                    String fileName = "project.json";
                    try {
                        FileWriter file = new FileWriter(project + "/" + fileName);
                        file.write(s);
                        file.flush();
                        file.close();
                    } catch (IOException e) {
                        LogUtil.printLog("TAG", "Error in Writing: " + e.getLocalizedMessage());
                    }
                }

                Project projectObj;
                for (int i = 0; i < projectInfo.size(); i++) {
                    // projectObj = new Project();
                    projectObj = projectInfo.get(i);
                    if (!(projectObj.getProjectImageName().isEmpty()) && !(projectObj.getProjectImageName() == null)) {
                        if (!projectObj.getProjectImageName().equalsIgnoreCase("projectImage")) {
                            File sourceFilePathOne = new File(projectObj.getProjectImagePath(), projectObj.getProjectImageName());
                            File destFilePathOne = new File(root.getAbsolutePath() + "/project/", projectObj.getProjectImageName());
                            try {
                                copyImage(sourceFilePathOne, destFilePathOne);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }

                if (!issueInfo.isEmpty()) {
                    Gson gson = new GsonBuilder().create();
                    JsonArray projectJsonArray = gson.toJsonTree(issueInfo).getAsJsonArray();
                    String s = projectJsonArray.toString();
                    LogUtil.printLog(TAG, "json " + s);
                    String fileName = "issue.json";

                    try {
                        FileWriter file = new FileWriter(project + "/" + fileName);
                        file.write(s);
                        file.flush();
                        file.close();
                    } catch (IOException e) {
                        LogUtil.printLog("TAG", "Error in Writing: " + e.getLocalizedMessage());
                    }
                }

                Issue issueObj;
                for (int i = 0; i < issueInfo.size(); i++) {
                    issueObj = issueInfo.get(i);
                    if (!issueObj.getIssueImageOneName().isEmpty()) {
                        if (issueObj.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
                            issueObj.setIssueImageOneName("issueImageOne");
                            // LogUtil.printLog(TAG, "copy image1= "+copyIssueInfo.getIssueImageOneName());

                        } else {
                            LogUtil.printLog(TAG, "copy image1= " + issueObj.getIssueImageOneName());

                            File sourceFilePathOne = new File(issueObj.getIssueImagePathOne(), issueObj.getIssueImageOneName());
                            File destFilePathOne = new File(root.getAbsolutePath() + "/project/", issueObj.getIssueImageOneName());
                            try {
                                copyImage(sourceFilePathOne, destFilePathOne);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }


                    if (!issueObj.getIssueImageTwoName().isEmpty()) {
                        if (issueObj.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
                            issueObj.setIssueImageTwoName("issueImageTwo");
                            LogUtil.printLog(TAG, "copy image2= " + issueObj.getIssueImageTwoName());

                        } else {
                            LogUtil.printLog(TAG, "copy image2= " + issueObj.getIssueImageTwoName());

                            File sourceFilePathTwo = new File(issueObj.getIssueImagePathTwo(), issueObj.getIssueImageTwoName());
                            File destFilePathTwo = new File(root.getAbsolutePath() + "/project/", issueObj.getIssueImageTwoName());
                            try {
                                copyImage(sourceFilePathTwo, destFilePathTwo);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                        }
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    if (!issueObj.getIssueImageThreeName().isEmpty()) {
                        if (issueObj.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                            issueObj.setIssueImageThreeName("issueImageThree");
                            LogUtil.printLog(TAG, "copy image2= " + issueObj.getIssueImageThreeName());

                        } else {
                            LogUtil.printLog(TAG, "copy image3= " + issueObj.getIssueImageThreeName());

                            File sourceFilePathThree = new File(issueObj.getIssueImagePathThree(), issueObj.getIssueImageThreeName());
                            File destFilePathThree = new File(root.getAbsolutePath() + "/project/", issueObj.getIssueImageThreeName());
                            try {
                                copyImage(sourceFilePathThree, destFilePathThree);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                        }
                    }

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    if (!issueObj.getIssueImageFourName().isEmpty()) {
                        if (issueObj.getIssueImageFourName().equalsIgnoreCase("issueImageFour")) {
                            issueObj.setIssueImageFourName("issueImageFour");
                            LogUtil.printLog(TAG, "copy image2= " + issueObj.getIssueImageFourName());

                        } else {
                            LogUtil.printLog(TAG, "copy image3= " + issueObj.getIssueImageFourName());

                            File sourceFilePathFour = new File(issueObj.getIssueImagePathFour(), issueObj.getIssueImageFourName());
                            File destFilePathFour = new File(root.getAbsolutePath() + "/project/", issueObj.getIssueImageFourName());
                            try {
                                copyImage(sourceFilePathFour, destFilePathFour);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    if (!issueObj.getIssueImageFiveName().isEmpty()) {
                        if (issueObj.getIssueImageFiveName().equalsIgnoreCase("issueImageFive")) {
                            issueObj.setIssueImageFiveName("issueImageFive");
                            LogUtil.printLog(TAG, "copy image2= " + issueObj.getIssueImageFiveName());

                        } else {
                            LogUtil.printLog(TAG, "copy image3= " + issueObj.getIssueImageFiveName());

                            File sourceFilePathFive = new File(issueObj.getIssueImagePathThree(), issueObj.getIssueImageFiveName());
                            File destFilePathFive = new File(root.getAbsolutePath() + "/project/", issueObj.getIssueImageFiveName());
                            try {
                                copyImage(sourceFilePathFive, destFilePathFive);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                        }
                    }
                }
                createZip();
            }
            return "zip";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            LogUtil.printLog(TAG, "check");
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
            String timeStamp = dateFormat.format(new Date());
            String zipFileName = projectName + ".zip";
            String zipFilePath = Environment.getExternalStorageDirectory() + "/Temp/" + projectName + ".zip";
            storeZipFileNameInDB(projectId, zipFileName, zipFilePath, timeStamp);
            assignToStr = "";
            startDate = "";
            endDate = "";
            statusType = "";
            dismissProgressDialog();

            ZipFileFragment zipFileFragment = new ZipFileFragment();
            //  Bundle bundle = new Bundle();
            // bundle.putSerializable(ProjectDetailFragment.PROJECT_DETAIL, project);
            //editProject.setArguments(bundle);
            Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                    zipFileFragment, Constant.TAG_PROJECT_ZIP);

            // File file = new File(Environment.getExternalStorageDirectory() + "/Temp/archive.zip");
            // shareFile(file);
        }
    }

    /*@SuppressLint("StaticFieldLeak")
    private class setSyncSnagApiListTask extends AsyncTask<List<Issue>, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(List<Issue>... params) {
            // List<Project> mGetProInfo = LocalDatabase.getInstance().getProject();
            for (int i = 0; i < snagSyncList.size(); i++) {
                setSyncSnagApi(snagSyncList.get(i));
            }
            return "snag inserted";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            dismissProgressDialog();
            //refreshLayout.setRefreshing(false);
        }
    }

        private void setSyncSnagApi(Issue obj) {
        long unixTime = System.currentTimeMillis() / 1000L;
        SyncSnagRequest mProject = new SyncSnagRequest();
        mProject.setProjectId(obj.getProjectId());

        List<SnagInfoItem> snagInfoList = new ArrayList<>();

        SnagInfoItem mSnagInfo = new SnagInfoItem();
        mSnagInfo.setPName(obj.getProjectName());
        String[] parts = obj.getIssueDateRaised().split("-");
        String ddR = parts[0];
        String mmR = parts[1];
        String yyyyR = parts[2]; //2020/02/12
        String DateR = yyyyR + "-" + mmR + "-" + ddR;
        mSnagInfo.setRaisedDate(DateR);
        //String[] partsf = obj.getIssueDateFix().split("-");
        //String ddF = partsf[0];
        //String mmF = partsf[1];
        //String yyyyF = partsf[2]; //2020/02/12
        String DateF = yyyyR + "-" + mmR + "-" + ddR;
        mSnagInfo.setDueDate(DateF);
        mSnagInfo.setAssignTo(obj.getIssueAssignTo());
        mSnagInfo.setStatus(obj.getIssueStatus());
        mSnagInfo.setTitle(obj.getIssueTitle());
        mSnagInfo.setCategory(obj.getIssueCategory());
        mSnagInfo.setItemDesc(obj.getIssueDes());
        mSnagInfo.setItemUnixTime(String.valueOf(unixTime));
        mSnagInfo.setSnagServerid(obj.getServerId());
        serverId = obj.getServerId();

        List<ImagesItem> imagesList = new ArrayList<>();

        String imageOne = getBase64images(obj.getIssueImagePathOne() + "/" + obj.getIssueImageOneName());
        String imageTwo = getBase64images(obj.getIssueImagePathTwo() + "/" + obj.getIssueImageTwoName());
        String imageThree = getBase64images(obj.getIssueImagePathThree() + "/" + obj.getIssueImageThreeName());
        String imageFour = getBase64images(obj.getIssueImagePathFive() + "/" + obj.getIssueImageFourName());
        String imageFive = getBase64images(obj.getIssueImagePathFive() + "/" + obj.getIssueImageFiveName());

        if (!(obj.getIssueImageOneName().equals("issueImageOne"))) {
            // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathOne()+"/")+obj.getIssueImageOneName());
            // mImages.setImagesData("data:image/jpeg;base64,"+imageOne);
            ImagesItem mImages = new ImagesItem();
            mImages.setImagesData("data:image/jpeg;base64," + imageOne);
            imagesList.add(mImages);
        }

        if (!(obj.getIssueImageTwoName().equals("issueImageTwo"))) {
            // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathTwo()+"/")+obj.getIssueImageTwoName());
            ImagesItem mImagesOne = new ImagesItem();
            mImagesOne.setImagesData("data:image/jpeg;base64," + imageTwo);
            imagesList.add(mImagesOne);
        }

        if (!(obj.getIssueImageThreeName().equals("issueImageThree"))) {
            // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathThree()+"/")+obj.getIssueImageThreeName());
            ImagesItem mImagesTwo = new ImagesItem();
            mImagesTwo.setImagesData("data:image/jpeg;base64," + imageThree);
            imagesList.add(mImagesTwo);
        }

        if (!(obj.getIssueImageFourName().equals("issueImageFour"))) {
            // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathFive()+"/")+obj.getIssueImageFourName());
            ImagesItem mImagesThree = new ImagesItem();
            mImagesThree.setImagesData("data:image/jpeg;base64," + imageFour);
            imagesList.add(mImagesThree);
        }

        if (!(obj.getIssueImageFiveName().equals("issueImageFive"))) {
            // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathFive()+"/")+obj.getIssueImageFiveName());
            ImagesItem mImagesFour = new ImagesItem();
            mImagesFour.setImagesData("data:image/jpeg;base64," + imageFive);
            imagesList.add(mImagesFour);
        }

        mSnagInfo.setImages(imagesList);
        snagInfoList.add(mSnagInfo);
        List<SnagInfoItem> snagInfoListItemList = new ArrayList<>();
        snagInfoListItemList.add(snagInfoList.get(1));
        mProject.setSnagInfo(snagInfoListItemList);

        //String json = new Gson().toJson(mProject);
        //LogUtil.printLog("syncSnagreq", "syncSnag: " + json);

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
                        if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            LocalDatabase.getInstance().updateSnagSyncStatus(serverId, 1);
                            List<SyncResponseItems> resData = addRecordResponse.getResponse();
                            if (resData != null) {
                                for (int i = 0; i < resData.size(); i++) {
                                    LocalDatabase.getInstance().updateSnagData(
                                            serverId, resData.get(i).getSnagId(),
                                            String.valueOf(resData.get(i).getProjctId()),
                                            resData.get(i).getSnagServerid()
                                    );
                                }
                                addServerSnagDataList = resData;
                                new AddServerIssueInfoTask().execute();
                            }
                        } else {
                            LocalDatabase.getInstance().updateSnagSyncStatus(serverId, 0);
                        }
                        Toast.makeText(getContext(), addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<SyncSnagReponse> call, @NonNull Throwable t) {
                // dismissProgressDialog();
                Toast.makeText(getContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }
    */

    /*public static void setSyncIconForProject(){
       List<Project> ProjetListForSyc = LocalDatabase.getInstance().getProject();
           if(ProjetListForSyc.size()>0)
         {
           List<Issue> issueList = LocalDatabase.getInstance().getIssue(Project.get(position).getProjectId());
           Boolean snagStatus = false;

             for (int i = 0; i < ProjetListForSyc.size(); i++){


             }

                 if (Project.get(position).getSyncStatus() == 1) {
               for (int i = 0; i < issueList.size(); i++) {
                   if (issueList.get(i).getSnagStatus() == 0) {
                       snagStatus = true;
                   }
               }

               if (snagStatus) {

                   viewHolder.imgSync.setVisibility(View.VISIBLE);
               } else {
                   viewHolder.imgSync.setVisibility(View.GONE);
               }

           }


           if (Project.get(position).getSyncStatus() == 0) {
               //  viewHolder.imgAsync.setVisibility(View.VISIBLE);
               viewHolder.imgSync.setVisibility(View.VISIBLE);
               // notifyDataSetChanged();

           }

           //((ProjectList) context).refreshList();
       }
   }*/

      /* private void  SnagAddUpdateInDb(List<FetchSnagItemList> issueData) {
        new updateDatabaseSnagListTask().execute(issueData);
    }*/

   /* private class updateDatabaseSnagListTask extends AsyncTask<List<FetchSnagItemList>, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(@NotNull List<FetchSnagItemList>... params) {
            List<Issue> issueLocData = LocalDatabase.getInstance().getAllIssue();
            //List<Project> mGetProInfo = LocalDatabase.getInstance().getProject();

                Issue issue = new Issue();
                if (serverSnagList != null) {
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
                        // List<FetchSnagItemImg> itemImgList = serverSnagList.get(i).get();
                        String noImage = "noImage";
                        issue.setIssueImageOneName(noImage);
                        issue.setIssueImagePathOne(noImage);
                        issue.setIssueImageTwoName(noImage);
                        issue.setIssueImagePathTwo(noImage);
                        issue.setIssueImageThreeName(noImage);
                        issue.setIssueImagePathThree(noImage);
                        issue.setIssueImageFourName(noImage);
                        issue.setIssueImagePathFour(noImage);
                        issue.setIssueImageFiveName(noImage);
                        issue.setIssueImagePathFive(noImage);

               *//* for(int j=0;j<itemImgList.size();j++){
                    if(itemImgList.size()>=0) {
                        issue.setIssueImageOneName(itemImgList.get(j).getImgName());
                        issue.setIssueImagePathOne(itemImgList.get(j).getImgUrl());
                    }
                    if(itemImgList.size()>=1) {
                        issue.setIssueImageTwoName(itemImgList.get(j).getImgName());
                        issue.setIssueImagePathTwo(itemImgList.get(j).getImgUrl());
                    }

                    if(itemImgList.size()>=2) {
                        issue.setIssueImageThreeName(itemImgList.get(j).getImgName());
                        issue.setIssueImagePathThree(itemImgList.get(j).getImgUrl());
                    }

                    if(itemImgList.size()>=3) {
                        issue.setIssueImageFourName(itemImgList.get(j).getImgName());
                        issue.setIssueImagePathFour(itemImgList.get(j).getImgUrl());
                    }

                    if(itemImgList.size()>=4) {
                        issue.setIssueImageFiveName(itemImgList.get(j).getImgName());
                        issue.setIssueImagePathFive(itemImgList.get(j).getImgUrl());
                    }

                }*//*

                        if ((issueLocData.size() > 0)) {
                            for (int j = 0; j < issueLocData.size(); j++) {
                                if (serverSnagList.get(i).getSnagSerId().equals(issueLocData.get(j).getServerId())) {
                                    LocalDatabase.getInstance().updateFetchIssue(issue);
                                    LogUtil.printLog("updateSnag", "updateSnag " + serverSnagList.get(i));

                                }
                            }
                        } else {

                            LocalDatabase.getInstance().addProjectIssue(issue);
                            LogUtil.printLog("insertSnag", "insertSnag " + serverSnagList.get(i));

                        }

                    }

                }


            return "issue list";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            Toast.makeText(context,"snag added to Db",Toast.LENGTH_SHORT).show();
            LogUtil.printLog(TAG, "onPostExecute");
            issueListAdapter.setIssueInfoList(issueInfoList, generalCustomization);
            issueListAdapter.notifyDataSetChanged();
            getIssueInfoListFromDatabase();
           // updateProjectIssueCount(copyIssueInfo.getProjectId());

            dismissProgressDialog();

        }
    }
*/
}
