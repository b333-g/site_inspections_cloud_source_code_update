package com.construction_site_inspection.fragment;


import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.construction_site_inspection.searchview.MaterialSearchView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;

import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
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
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.construction_site_inspection.adapter.IssueStatusTypeAdapter;
import com.construction_site_inspection.model.ManageStatus;
import com.construction_site_inspection.util.UserPreferences;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;
import com.construction_site_inspection.R;
import com.construction_site_inspection.activity.GenerateReport;
import com.construction_site_inspection.activity.MainActivity;
import com.construction_site_inspection.adapter.ProjectListAdapter;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.util.Util;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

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


public class ProjectList extends BaseFragment {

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

    private MaterialSearchView searchView;
    private SharedPreferences.Editor editor;
    private List<Project> projectInfoList = new ArrayList<>();
    private List<Issue> issueInfoList = new ArrayList<>();
    boolean isVisited = false;
    public Toolbar toolbar;
    View view;
    Point p;
    PopupWindow popup;
    GeneralCustomization generalCustomization;
    private ActionBar actionBar;
    private String currentQuery;
    public static String deleteProject = "no";
    int count;
    int newCount;
    Project copyProjectInfo;
    int lastId = 0;
    int projectId;
    String projectName;
    String zipFilePath = "";
    String zipFileName = "";
    private static final int BUFFER_SIZE = 4096;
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
    final Handler handler = new Handler();
    private AlertDialog alert;
    private Activity activity;
    private Context context;
    boolean isPermissionOn = false;
    private static final int PERMISSION_REQUEST_CODE = 111;
    private int value = 0;

    private boolean is_language_choose;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Util.hideKeyBoard(getActivity());

        editor = Root.getDefaultAppSharedPreferences(getActivity()).edit();
        editor.putString(Constant.TAP_TARGET, "status");
        editor.commit();
        Util.hideKeyBoard(getActivity());
        is_language_choose = UserPreferences.getBooleanValue(Constant.IS_LANGUAGE_CHOOSE, false);
        if (is_language_choose) {
            Util.setAppLocale(UserPreferences.getKeyLanguageCode(), getActivity());
        }
        //showProgressDialog();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.project_list, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(), view);
        toolbar = (Toolbar) view.findViewById(R.id.toolbar);
        SharedPreferences sharedPref = getActivity().getSharedPreferences("SINGLE_TAP_TARGET", Context.MODE_PRIVATE);
        final SharedPreferences.Editor editor = sharedPref.edit();
        boolean isSingleTapFinished = sharedPref.getBoolean("isFinished", false);
        ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);

        searchView = view.findViewById(R.id.search_view);

        setupSearch();
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        actionBar = ((AppCompatActivity) getActivity()).getSupportActionBar();
        generalCustomization = new GeneralCustomization();
        generalCustomization = Util.getIssueLable(getActivity());

        initAdapter();

        projectListRecycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0)
                    fabAddNewProject.hide();
                else if (dy < 0)
                    fabAddNewProject.show();
            }
        });


        String mimetype = MimeTypeMap.getSingleton().getMimeTypeFromExtension("zip");
        //Log.d("data", "mimetype = " + mimetype);


        if (getActivity().getIntent().getData() != null) {
            showProgressDialog();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();

                    } else {
                        addShareProject();
                    }

                }
            }, 3000);
        }

   /*     if (getActivity().getIntent().getData() != null) {
            showProgressDialog();
            String b = getActivity().getIntent().getData().getPath();
            //Log.d("data","mimetype = "+b);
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

    private void addShareProject() {
        new AddShareProjectIssueInfoListTask().execute();
    }


    private class AddShareProjectIssueInfoListTask extends AsyncTask<Void, Void, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // showProgressDialog();
        }

        @Override
        protected String doInBackground(Void... voids) {
          /*  File downloadDir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS).getAbsolutePath());*/
            File downloadDir;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                downloadDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString());
            } else {
                downloadDir = new File(Environment.getExternalStorageDirectory().toString() + "/Download/");
            }

            if (!downloadDir.exists()) {
                //Log.d("dataa", "mimetype = " + b);
                downloadDir.mkdir();
                getFilesFromDir(downloadDir);
                unzipFile(zipFilePath, zipFileName);

            } else {
                ///storage/emulated/0/Download/Project_Test Copy_20221012T173439.zip
                //Log.d("dataaa", "mimetype = " + downloadDir);
                getFilesFromDir(downloadDir);
                unzipFile(zipFilePath, zipFileName);

            }

            return "add";
        }

        protected void onPostExecute(String add) {
            //Log.d("pro", "onPostExecute");
            getProjectListFromDatabase();
            dismissProgressDialog();
        }
    }

    private void unzipFile(String path, String name) {
        String zipFilePath = path;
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
        //Log.d("data", "delete zip -- " + zipFilePath);
        File file = new File(zipFilePath);
        boolean deleted = file.delete();

        //deleteUnZipFile(file);
    }
    private void ensureZipPathSafety(final File outputFile, final String destDirectory) throws Exception {
        String destDirCanonicalPath = (new File(destDirectory)).getCanonicalPath();
        String outputFileCanonicalPath = outputFile.getCanonicalPath();
        if (!outputFileCanonicalPath.startsWith(destDirCanonicalPath)) {
            throw new Exception(String.format("Found Zip Path Traversal Vulnerability with %s", outputFileCanonicalPath + " & " + destDirCanonicalPath));
        }
    }
    public void copyZip(String zipFilePath, String unzipLocation) throws Exception {
        //Log.d("data", "start copy " + zipFilePath + " " + unzipLocation);
        FileInputStream fis = new FileInputStream(zipFilePath);
        FileOutputStream fos = new FileOutputStream(unzipLocation);

        try {
            byte[] buf = new byte[1024];
            int count = 0;
            // write remaining byte into the temp file
            while ((count = fis.read(buf)) != -1) {
                // decrypt the byte before writing
                for (int i = 0; i < count; i++) {
                    buf[i] ^= 56;
                }
                // end
                fos.write(buf, 0, count);
                //Log.d("data", "copy zip" + fos.toString());
            }
        } catch (Exception e) {
            throw e;
        } finally {
            if (fis != null) fis.close();
            if (fos != null) fos.close();
        }


    }

    public void unzip(String zipFilePath, String destDirectory) throws IOException {
        File destDir = new File(destDirectory);
        if (!destDir.exists()) {
            //Log.d("dataaa", "start copy " + zipFilePath + "Hello" + destDirectory);
            destDir.mkdir();
        }
        ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipFilePath));
        ZipEntry entry = zipIn.getNextEntry();
        // iterates over entries in the zip file
        String imageStorePath = Util.getImageStorePath(getActivity(), generalCustomization.getInternalPath(), "imageFileName");
        //Log.d("data", "image store path " + imageStorePath);

        while (entry != null) {
            String filePath = destDirectory + File.separator + entry.getName();
            if (!entry.isDirectory()) {
                // if the entry is a file, extracts it
                //Log.d("data", "if the entry is a file");
                //Log.d("data", "file " + entry.getName() + " " + filePath);

                try {
                    ensureZipPathSafety(new File(filePath), destDirectory);
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }

                extractFile(zipIn, filePath, entry.getName());
                if (entry.getName().toString().equalsIgnoreCase("project.json")) {
                    //Log.d("nameoffilejson", "file " + entry.getName());

                    try {
                        JSONArray jArray = new JSONArray(readJsonProject(entry.getName(), filePath));
                        for (int i = 0; i < jArray.length(); ++i) {
                            String projectName = jArray.getJSONObject(i).getString("projectName");
                            String createionDate = jArray.getJSONObject(i).getString("date");
                            String discription = jArray.getJSONObject(i).getString("dis");
                            String projectImageName = jArray.getJSONObject(i).getString("projectImageName");
                            // String projectImagePath = jArray.getJSONObject(i).getString("projectImagePath");
                            String projectLocation = jArray.getJSONObject(i).getString("projectLocation");
                            String siteId = jArray.getJSONObject(i).getString("id");
                            Project obj = new Project();
                            obj.setProjectName(projectName);
                            obj.setProjectImageName(projectImageName);
                            obj.setDate(createionDate);
                            obj.setProjectLocation(projectLocation);
                            obj.setProjectSiteId(siteId);
                            obj.setProjectDis(discription);
                            obj.setProjectImagePath(imageStorePath);


                            int projectId = LocalDatabase.getInstance().checkProjectCodeAndReturnId(siteId);
                            //Log.d("test1", "projectid = " + projectId);



                            if (projectId == 0) {
                                LocalDatabase.getInstance().addProjectInfo(obj);
                                try {
                                    Thread.sleep(1000);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                                zipProjectLastId = LocalDatabase.getInstance().checkProjectCodeAndReturnId(siteId);
                                //Log.d("data", "no exist zipProjectLastId = " + zipProjectLastId);
                                //Log.d("AllIdInfo", "" + zipProjectLastId + "projectId" + projectId + "siteId" + siteId);
                                //Log.d("test1", "if = " + projectId);

                            } else {
                                zipProjectLastId = projectId;
                                //Log.d("data", "exist zipProjectLastId = " + zipProjectLastId);
                                //Log.d("AllIdInfoooo", "" + zipProjectLastId + "projectId" + projectId + "siteId" + siteId);
                                //Log.d("test1", "else if = " + projectId);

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

                        //Log.d("datatest1", "" + zipProjectLastId);

                        try {
                            String issueImageThreeName = "issueImageThree";
                            String issueImageFourName = "issueImageFour";
                            String issueImageFiveName = "issueImageFive";
                            JSONArray jArray = new JSONArray(readJsonProject("issue.json", filePath));
                            //Log.d("datatest2", "issue json" + jArray.length());

                            for (int i = 0; i < jArray.length(); ++i) {
                                String assignTo = jArray.getJSONObject(i).getString("issueAssignTo");
                                String issueCategory = jArray.getJSONObject(i).getString("issueCategory");
                                String issueDateFix = jArray.getJSONObject(i).getString("issueDateFix");
                                String issueDateRaised = jArray.getJSONObject(i).getString("issueDateRaised");
                                String issueDes = jArray.getJSONObject(i).getString("issueDes");
                                String issueId = jArray.getJSONObject(i).getString("issueId");
                                String projectId = jArray.getJSONObject(i).getString("projectId");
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
                                String refrenceNumber = jArray.getJSONObject(i).getString("issueReference");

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
                                    Log.e("datatest2", " " + projectId + "siteiD" + zipProjectLastId);
                                    obj.setProjectId(zipProjectLastId);
                                    obj.setProjectName(projectName);
                                    obj.setIssueImagePathOne(imageStorePath);
                                    obj.setIssueImagePathTwo(imageStorePath);
                                    obj.setIssueImagePathThree(imageStorePath);
                                    obj.setIssueImagePathFour(imageStorePath);
                                    obj.setIssueImagePathFive(imageStorePath);
                                    if(refrenceNumber!=null){
                                        obj.setIssueReference(refrenceNumber);
                                    }else{
                                        obj.setIssueReference("");
                                    }

                                Log.d("-------------------- ","start");
                                Log.d("issueTitle ",obj.getIssueTitle());
                                Log.d("assignTo ",obj.getIssueAssignTo());
                                Log.d("issueStatus ",obj.getIssueStatus());
                                Log.d("issueCategory ",obj.getIssueCategory());
                                Log.d("issueDateRaised ",obj.getIssueDateRaised());
                                Log.d("issueDateFix ",obj.getIssueDateFix());
                                Log.d("issueDes ",obj.getIssueDes());
                                Log.d("issueImageOneName ",obj.getIssueImageOneName());
                                Log.d("issueImageTwoName ",obj.getIssueImageTwoName());
                                Log.d("issueImageThreeName ",obj.getIssueImageThreeName());
                                Log.d("issueImageFourName ",obj.getIssueImageFourName());
                                Log.d("issueImageFiveName ",obj.getIssueImageFiveName());
                                Log.d("projectId ", String.valueOf(obj.getProjectId()));
                                Log.d("projectName ",obj.getProjectName());
                                Log.d("imageStorePath1 ",obj.getIssueImagePathOne());
                                Log.d("imageStorePath2 ",obj.getIssueImagePathTwo());
                                Log.d("imageStorePath3 ",obj.getIssueImagePathThree());
                                Log.d("imageStorePath4 ",obj.getIssueImagePathFour());
                                Log.d("imageStorePath5 ",obj.getIssueImagePathFive());
                                Log.d("refrenceNumber ",obj.getIssueReference());
                                Log.d("-------------------- ","end");
                               //-------------------------------------------------------

                                    LocalDatabase.getInstance().addProjectIssue(obj);

                                    try {
                                        Thread.sleep(1000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }

                                    //   zipProjectLastId=   LocalDatabase.getInstance().getLastId();
                                    //  //Log.d("data", "zipProjectLastId = "+zipProjectLastId);

                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }

                if (entry.getName().toString().equalsIgnoreCase("issue.json")) {
                    //Log.d("nameoffilejson", "file " + entry.getName());
                    if (zipProjectLastId == 123) {
                        value = 1;
                    } else {
                        try {
                            String issueImageThreeName = "issueImageThree";
                            String issueImageFourName = "issueImageFour";
                            String issueImageFiveName = "issueImageFive";
                            JSONArray jArray = new JSONArray(readJsonProject(entry.getName(), filePath));
                            //Log.d("datatest2", "issue json" + jArray.length());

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

                                String issueId = jArray.getJSONObject(i).getString("issueId");
                                String projectId = jArray.getJSONObject(i).getString("projectId");
                                String refrenceNumber = jArray.getJSONObject(i).getString("issueReference");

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
                                    Log.e("datatest2", " " + projectId + "siteiD" + zipProjectLastId);
                                    obj.setProjectId(zipProjectLastId);
                                    obj.setProjectName(projectName);
                                    obj.setIssueImagePathOne(imageStorePath);
                                    obj.setIssueImagePathTwo(imageStorePath);
                                    obj.setIssueImagePathThree(imageStorePath);
                                    obj.setIssueImagePathFour(imageStorePath);
                                    obj.setIssueImagePathFive(imageStorePath);
                                    obj.setIssueReference(refrenceNumber);

                                    LocalDatabase.getInstance().addProjectIssue(obj);

                                    try {
                                        Thread.sleep(1000);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }

                                    //   zipProjectLastId=   LocalDatabase.getInstance().getLastId();
                                    //  //Log.d("data", "zipProjectLastId = "+zipProjectLastId);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();

                        }

                    }
                    // continue;
                }


                if (entry.getName().toString().endsWith(".jpg")) {
                    //Log.d("nameoffilejson", "file " + entry.getName());

                    //Log.d("data", "end with jpg" + entry.getName().toString());

                    //Log.d("data", "" + imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());


                    File sourceFilePath = new File(filePath);
                    File destFilePath = new File(imageStorePath, entry.getName());

                    //Log.d("data", "source file path " + sourceFilePath);
                    //Log.d("data", "destFilePath  " + destFilePath);

                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeZipFileImage(sourceFilePath, destFilePath);
                    } else {
                        storeZipFileImage(sourceFilePath, destFilePath);
                    }

                }

            } else {
                // if the entry is a directory, make the directory
                //Log.d("data", "if the entry is a directory");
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
                for (int i = 0; i < list.length; i++) {
                    File entry = new File(directory, list[i]);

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
        int read = 0;
        while ((read = zipIn.read(bytesIn)) != -1) {
            bos.write(bytesIn, 0, read);
        }
        bos.close();
    }


    public void getFilesFromDir(File filesFromSD) {
        File[] listAllFiles = filesFromSD.listFiles();

        if (listAllFiles != null && listAllFiles.length > 0) {
            for (File currentFile : listAllFiles) {
                Log.d("currentFile", " " +currentFile);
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
            //Log.d("data", "setUserVisibleHint" + isVisited);
            if (SettingGeneralCustomization.settingChangeProjectList == true) {
                // //Log.d("data","update my animal list");
                generalCustomization = new GeneralCustomization();
                generalCustomization = Util.getIssueLable(getActivity());

                getProjectListFromDatabase();
                SettingGeneralCustomization.settingChangeProjectList = false;
                //MyAnimalDetail.update="no";
            }
        } else if (isVisited) {
            // this fragment is already in front of user
            // //Log.d("data","no call");
            isVisited = false;
            //Log.d("data", "setUserVisibleHint" + isVisited);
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
        //Log.d("data", "processQuery " + query);
        currentQuery = query;
        ArrayList<Project> result = new ArrayList<>();

        // case insensitive search
        for (Project project : projectInfoList) {
            if (project.getProjectName().toLowerCase().contains(query.toLowerCase())) {
                result.add(project);
                //Log.d("data", "processQuery " + project.getProjectName());
            }
        }
        projectListAdapter.setProjectInfoList(result, generalCustomization);
        projectListAdapter.notifyDataSetChanged();
    }


    @Override
    public void onResume() {
        super.onResume();

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        //Unregister receiver on destroy

    }


    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        //Util.hideSoftKeyBoard(getActivity());
        menu.clear();
        actionBar.setHomeButtonEnabled(false); // disable the button
        actionBar.setDisplayHomeAsUpEnabled(false); // remove the left caret
        actionBar.setDisplayShowHomeEnabled(false); // remove the icon
        getActivity().getMenuInflater().inflate(R.menu.menu_search_project, menu);
        // Set title bar
        searchView.setMenuItem(menu.findItem(R.id.action_search));
        setupSearch();
    }

    private void initAdapter() {
        layoutManager = new LinearLayoutManager(getActivity());
        projectListRecycler.setLayoutManager(layoutManager);
        projectListRecycler.setNestedScrollingEnabled(false);
        projectListAdapter = new ProjectListAdapter(getActivity());
        projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
        projectListRecycler.setAdapter(projectListAdapter);

        getProjectListFromDatabase();

        projectListAdapter.setListener(new ProjectListAdapter.ProjectListListener() {
            @Override
            public void projectEditDelete(Project projectInfo, LinearLayout llConextMenu, int position) {
                //  showContextMenu(projectInfo, llConextMenu, position);
                showdialog(projectInfo, llConextMenu, position);
            }

            @Override
            public void itemClick(int position, View view, List<Project> projectInfoList) {

            }

            @Override
            public void projectDetail(Project project) {
                //Log.d("data", "click");

                Util.hideKeyBoard(getActivity());
                ProjectDetailFragment editProject = new ProjectDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(ProjectDetailFragment.PROJECT_DETAIL, project);
                editProject.setArguments(bundle);
                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                        editProject, Constant.TAG_PROJECT_DETAIL);

                // dismissProgressDialog();

            }
        });
        //  dismissProgressDialog();

    }

    private void showContextMenu(final Project projectInfo, LinearLayout llConextMenu, final int position) {
        int[] location = new int[2];
        llConextMenu.getLocationOnScreen(location);
        //Initialize the Point with x, and y positions
        p = new Point();
        p.x = location[0];
        p.y = location[1];

        if (popup == null) {
            showPopup(getActivity(), p, projectInfo, position);

        } else {
            showPopup(getActivity(), p, projectInfo, position);
        }


    }

    private void showdialog(final Project projectInfo, LinearLayout llConextMenu, final int position) {
        LinearLayout llPopUp1, llPopUp2, llPopUp3, llPopUp4, llPopUp5, removediaolg;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LinearLayout viewGroup = activity.findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) activity
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = null;
        if (layoutInflater != null) {
            layout = layoutInflater.inflate(R.layout.custom_pop_up_menu_project2, viewGroup);
            builder.setView(layout);
            llPopUp1 = layout.findViewById(R.id.llOnePopup);
            llPopUp2 = layout.findViewById(R.id.llTwoPopup);
            llPopUp3 = layout.findViewById(R.id.llThreePopup);
            llPopUp4 = layout.findViewById(R.id.llFourPopup);
            llPopUp5 = layout.findViewById(R.id.llFivePopup);

            if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.R){
               // llPopUp5.setVisibility(View.VISIBLE);
            } else{
                llPopUp5.setVisibility(View.VISIBLE);
            }
            removediaolg = layout.findViewById(R.id.removediaolg);
            llPopUp1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                    EditProjectFragment editProject = new EditProjectFragment();
                    Bundle bundle = new Bundle();
                    bundle.putSerializable(EditProjectFragment.EDIT_PROJECT, projectInfo);
                    editProject.setArguments(bundle);

                    Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                            editProject, Constant.TAG_EDIT_PROJECT);


                }
            });


            llPopUp2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    showConfirmDialog(projectInfo, position);
                    alert.dismiss();
                    //Util.hideSoftKeyBoard(getActivity(),view);


                }
            });


            llPopUp3.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    count = LocalDatabase.getInstance().getPdfReportCount();
                    Intent myIntent = new Intent(getActivity(), GenerateReport.class);
                    myIntent.putExtra("from", "project_list");
                    myIntent.putExtra("projectName", projectInfo.getProjectName());
                    startActivityForResult(myIntent, 100);
                    alert.dismiss();

                }
            });

            llPopUp4.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    copyProjectInfo = new Project();
                    copyProjectInfo = projectInfo;
                    alert.dismiss();
                    showConfirmDialogForCopy(projectInfo, position);
                    //  copyWholeProject();
                }
            });


            llPopUp5.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                    showZipFilterDialog(projectInfo);
                }
            });


            removediaolg.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                }
            });
        }


        //Creating dialog box
        alert = builder.create();
        alert.show();

    }

    private void showPopup(FragmentActivity context, Point p, final Project projectInfo, final int position) {
        int popupWidth = 430;
        LinearLayout llPopUp1, llPopUp2, llPopUp3, llPopUp4, llPopUp5;
        // Inflate the popup_layout.xml
        LinearLayout viewGroup = (LinearLayout) context.findViewById(R.id.popup);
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
        llPopUp1 = (LinearLayout) layout.findViewById(R.id.llOnePopup);
        llPopUp2 = (LinearLayout) layout.findViewById(R.id.llTwoPopup);
        llPopUp3 = (LinearLayout) layout.findViewById(R.id.llThreePopup);
        llPopUp4 = (LinearLayout) layout.findViewById(R.id.llFourPopup);
        llPopUp5 = (LinearLayout) layout.findViewById(R.id.llFivePopup);
        llPopUp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                EditProjectFragment editProject = new EditProjectFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditProjectFragment.EDIT_PROJECT, projectInfo);
                editProject.setArguments(bundle);

                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                        editProject, Constant.TAG_EDIT_PROJECT);


            }
        });


        llPopUp2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                showConfirmDialog(projectInfo, position);
                popup.dismiss();
                //Util.hideSoftKeyBoard(getActivity(),view);
            }
        });
        llPopUp3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                count = LocalDatabase.getInstance().getPdfReportCount();
                Intent myIntent = new Intent(getActivity(), GenerateReport.class);
                myIntent.putExtra("from", "project_list");
                myIntent.putExtra("projectName", projectInfo.getProjectName());
                startActivityForResult(myIntent, 100);
                popup.dismiss();

            }
        });
        llPopUp4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyProjectInfo = new Project();
                copyProjectInfo = projectInfo;
                popup.dismiss();
                showConfirmDialogForCopy(projectInfo, position);
                //  copyWholeProject();
            }
        });
        llPopUp5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                showZipFilterDialog(projectInfo);
            }
        });
    }


    private void showZipFilterDialog(final Project projectInfo) {
        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.filter_dialog_for_gen_project_zip);
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogFullScreen;
        dialog.show();
        LinearLayout ll_AdvanceDialogDismiss = (LinearLayout) dialog.findViewById(R.id.ll_AdvanceDialogDismiss);
        ll_AdvanceDialogDismiss.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        TextView textViewProjectName = (TextView) dialog.findViewById(R.id.textView_ZipProjectName);
        final TextView textViewStartDate = (TextView) dialog.findViewById(R.id.textView_StartDate);
        final TextView textViewEndDate = (TextView) dialog.findViewById(R.id.textView_EndDate);
        TextView textViewLabelStatus = (TextView) dialog.findViewById(R.id.textViewLabelAdvanceSearchIssueStatus);
        //  textViewLabelIssue.setText(obj.getLabelIssueLabel());
        textViewLabelStatus.setText(generalCustomization.getLabelIssueLabel() + " " + getString(R.string.status));
        TextView textViewLabelAssignTo = (TextView) dialog.findViewById(R.id.textViewLabelAdvanceSearchAssignTo);
        textViewLabelAssignTo.setText(generalCustomization.getLabelAssignTo());
        Spinner spinnerIssueStatus = (Spinner) dialog.findViewById(R.id.spinner_ZipProjectStatus);
        AutoCompleteTextView autoCompleteTextViewAssignTo = (AutoCompleteTextView) dialog.findViewById(R.id.autocompleteTextView_AssignTo);
        autoCompleteTextViewAssignTo.setThreshold(1);
        textViewProjectName.setText(projectInfo.getProjectName());
        setAdvanceSearchSpinner(autoCompleteTextViewAssignTo, spinnerIssueStatus);
        textViewStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setIssueRaisedDate("start", textViewStartDate);
            }
        });


        textViewEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setIssueRaisedDate("end", textViewEndDate);
            }
        });
        Button buttonYes = (Button) dialog.findViewById(R.id.btn_GenerateZip);
        buttonYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                Util.hideSoftKeyBoard(getActivity());
                projectId = projectInfo.getProjectId();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                String timeStamp = dateFormat.format(new Date());
                projectName = "Project_" + projectInfo.getProjectName() + "_" + timeStamp;
                generateZipFile(projectInfo.getProjectId());

            }
        });
    }

    private void setIssueRaisedDate(final String dateType, final TextView textView) {

        Calendar calendar = Calendar.getInstance();
        int Year = calendar.get(Calendar.YEAR);
        int Month = calendar.get(Calendar.MONTH);
        int Day = calendar.get(Calendar.DAY_OF_MONTH);

        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance(new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
                selectedtime = selectedtime + year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
                selectedtimetosend = selectedtime;
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, monthOfYear, dayOfMonth);
                // selecteddate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
                String date = Util.changeDatePickerDateFormat(calendar.getTime(), generalCustomization.getLabelDateFormat());


                if (dateType.equals("start")) {
                    textView.setText(date);
                    startDate = Util.convertDateDDMMYY(generalCustomization.getLabelDateFormat(), textView.getText().toString());
                    //Log.d("data", "start date " + calendar.getTime() + " " + startDate);
                }
                if (dateType.equals("end")) {
                    textView.setText(date);
                    endDate = Util.convertDateDDMMYY(generalCustomization.getLabelDateFormat(), textView.getText().toString());
                    //Log.d("data", "end date " + calendar.getTime() + " " + endDate);
                }
            }
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        //  dpd.setMaxDate(now);
        try {
            final Activity activity = (Activity) getContext();
            dpd.show(activity.getFragmentManager(), "Datepickerdialog");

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
        //Log.d("data", "manage tag " + manageStatusList.size());
        if (manageStatusList != null && !manageStatusList.isEmpty()) {
            issueStatusTypeAdapter = new IssueStatusTypeAdapter(getActivity(),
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
                //Log.d("data", "status " + statusType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        for (int i = 0; i < manageStatusList.size(); i++) {
            ManageStatus type;
            type = manageStatusList.get(i);
            if (type.getName().toString().equalsIgnoreCase(getString(R.string.All))) {
                spinnerIssueStatus.setSelection(i);
                break;
            }
        }

    }

    private void setItemInAutoCompleteTextView(AutoCompleteTextView autoCompleteTextViewAssignTo) {
        List<Issue> assignToList = new ArrayList<>();
        assignToList = LocalDatabase.getInstance().getAssignToFromIssueTable();
        if (assignToList != null && !assignToList.isEmpty()) {
            autoCompleteTextViewAssignTo.setAdapter(new ArrayAdapter<Issue>(getActivity(), android.R.layout.simple_list_item_1, assignToList));
            autoCompleteTextViewAssignTo.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Issue assignTo = (Issue) parent.getItemAtPosition(position);
                    //Log.d("setting", "" + assignTo.getIssueAssignTo());
                    assignToStr = assignTo.getIssueAssignTo();
                    InputMethodManager in = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                    in.hideSoftInputFromWindow(view.getApplicationWindowToken(), 0);

                }
            });

        }
    }

    private void generateZipFile(int projectId) {
        createJsonFileForProject(projectId);
    }

    private void createJsonFileForProject(int projectId) {

//        File root = new File(Environment.getExternalStorageDirectory() + "/Temp/");
        File root = new File(getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Temp/");
        File project = new File(root.getAbsolutePath() + "/project");

        try {
            if (root.exists() == false) {
                root.mkdirs();
            }
            if (project.exists() == false) {
                project.mkdirs();
                storeData();
            } else {
                storeData();
            }
        } catch (Exception e) {
            e.printStackTrace();

        }


    }

    private void storeData() {
        new GenerateZipTask().execute("zip");

    }

    private void showConfirmDialogForCopy(final Project projectInfo, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.AlertDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        builder.setMessage(getString(R.string.confirm_copy_msg) + " project " + projectInfo.getProjectName() + "?");
        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // positive button logic
                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        dialog.dismiss();
                        showCopyProjectDialog(projectInfo);
                    }
                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dialog.dismiss();
                        // Util.hideKeyBoard(getActivity());
                    }
                });

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();

    }

    private void showCopyProjectDialog(Project projectInfo) {

        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.copy_project_dialog);
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogFullScreen;
        dialog.show();

        editTextProjectName = (EditText) dialog.findViewById(R.id.editText_CopyProjectName);
        editTextProjectCode = (EditText) dialog.findViewById(R.id.editText_CopyProjectSiteId);
        textViewProjectCreationDate = (TextView) dialog.findViewById(R.id.textView_CopyProjectCreationDate);
        errorProjectName = (TextView) dialog.findViewById(R.id.errorProjectName);
        errorProjectCode = (TextView) dialog.findViewById(R.id.errorProjectCode);
        inputTypeProjectName = (TextInputLayout) dialog.findViewById(R.id.inputTypeProjectName);
        inputTypeProjectCode = (TextInputLayout) dialog.findViewById(R.id.inputTypeSiteId);
        textViewCountProjectName = (TextView) dialog.findViewById(R.id.textView_CountProjectName);
        textViewCountProjectCode = (TextView) dialog.findViewById(R.id.textView_CountProjectCode);

        editTextProjectName.setText(projectInfo.getProjectName());
        editTextProjectCode.setText(projectInfo.getProjectSiteId());
        textViewProjectCreationDate.setText(projectInfo.getDate());
        editTextProjectName.addTextChangedListener(new MyTextWatcher(editTextProjectName));
        editTextProjectCode.addTextChangedListener(new MyTextWatcher(editTextProjectCode));
        projectNameChCount(editTextProjectName);
        projectCodeChCount(editTextProjectCode);

        textViewProjectCreationDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setIssueRaisedDate("end", textViewProjectCreationDate);
            }
        });
        Button buttonYes = (Button) dialog.findViewById(R.id.btn_CopyProject);
        buttonYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitForm(dialog);

            }
        });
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
                Log.e("count", "" + charCount);
                textViewCountProjectName.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    editTextProjectName.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    editTextProjectName.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewCountProjectName.setTextColor(Color.parseColor("#FF0000"));
                } else {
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
                Log.e("count", "" + charCount);
                textViewCountProjectCode.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    projectCode.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    projectCode.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewCountProjectCode.setTextColor(Color.parseColor("#FF0000"));

                } else {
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

        boolean val = uniqueProjectCode();
        if (val == true) {

        } else {
            Toast.makeText(getActivity(), "" + getString(R.string.successfully_updated), Toast.LENGTH_SHORT).show();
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
            editTextProjectName.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectName.setText("");
            inputTypeProjectName.setErrorEnabled(false);
            editTextProjectName.setGravity(Gravity.LEFT);
        }

        return true;
    }

    private boolean uniqueProjectCode() {
        boolean codeExist = LocalDatabase.getInstance().checkProjectCode(editTextProjectCode.getText().toString());
        if (codeExist == true) {
            errorProjectCode.setText(getString(R.string.err_msg_project_code_exist));
            // requestFocus(editTextProjectSiteId);
            editTextProjectCode.setGravity(Gravity.LEFT);
            return true;
        } else {
            errorProjectCode.setText("");
            inputTypeProjectCode.setErrorEnabled(false);
            editTextProjectCode.setGravity(Gravity.LEFT);
            return false;
        }
    }


    private boolean validateProjectCode() {
        if (editTextProjectCode.getText().toString().isEmpty()) {
            errorProjectCode.setText(getString(R.string.err_msg_project_code));
            //  requestFocus(editTextProjectSiteId);
            editTextProjectCode.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectCode.setText("");
            inputTypeProjectCode.setErrorEnabled(false);
            editTextProjectCode.setGravity(Gravity.LEFT);
        }

        return true;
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


    private void copyWholeProject() {
        new CopyProjectIssueInfoTask().execute("copy_issue");

    }


    private class CopyProjectIssueInfoTask extends AsyncTask<String, Void, String> {
        CopyProjectIssueInfoTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            //Log.d("data", "onPreExecute");
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("copy_issue")) {
                //Log.d("data", "doInBackground");
                Project projectObj = new Project();
                projectObj.setProjectName(copyProjectInfo.getProjectName() + " Copy");
                projectObj.setProjectSiteId(copyProjectInfo.getProjectSiteId());
                projectObj.setProjectLocation(copyProjectInfo.getProjectLocation());
                projectObj.setDate(copyProjectInfo.getDate());
                projectObj.setProjectDis(copyProjectInfo.getProjectDis());

                if (!copyProjectInfo.getProjectImageName().isEmpty()) {
                    if (copyProjectInfo.getProjectImageName().equalsIgnoreCase("projectImage")) {
                        projectObj.setProjectImageName("projectImage");
                        //    //Log.d("data", "copy image1= "+copyIssueInfo.getIssueImageOneName());

                    } else {
                        // //Log.d("data", "copy image1= "+copyIssueInfo.getIssueImageOneName());
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                        String timeStamp = dateFormat.format(new Date());
                        String imageFileNameOne = "picture_" + timeStamp + ".jpg";
                        projectObj.setProjectImageName(imageFileNameOne);

                        String imageStorePathOne = Util.getImageStorePath(getActivity(), generalCustomization.getInternalPath(), imageFileNameOne);
                        //Log.d("data", "imageStorePath" + imageStorePathOne);
                        projectObj.setProjectImagePath(imageStorePathOne);
                        File sourceFilePath = new File(copyProjectInfo.getProjectImagePath(), copyProjectInfo.getProjectImageName());
                        File destFilePath = new File(imageStorePathOne, imageFileNameOne);
                        try {
                            copyImageProject(sourceFilePath, destFilePath);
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
                LocalDatabase.getInstance().addProjectInfo(projectObj);
            }
            return "project copyed";
        }


        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            //Log.d("data", "onPostExecute");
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
            //Log.d("data", "onPostExecute last id " + lastId);

            //getIssueInfoListFromDatabase();
            //updateProjectIssueCount(copyIssueInfo.getProjectId());

            //   copyIssue();
            new CopyIssueInfoTask().execute("copy_issue");
        }

    }

    private void copyImageProject(File sourceFile, File destFile) {
        try {

            if (!sourceFile.exists()) {
                return;
            }

            FileChannel source = null;
            FileChannel destination = null;
            source = new FileInputStream(sourceFile).getChannel();
            destination = new FileOutputStream(destFile).getChannel();
            if (destination != null && source != null) {
                destination.transferFrom(source, 0, source.size());
            }
            if (source != null) {
                source.close();
            }
            if (destination != null) {
                destination.close();
            }

        } catch (Exception e) {

        }
    }

    private void copyIssue() {
        new CopyIssueInfoTask().execute("copy_issue");
    }


    private class CopyIssueInfoTask extends AsyncTask<String, Void, String> {
        CopyIssueInfoTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            //Log.d("data", "onPreExecute");
            //showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];

            if (val.equals("copy_issue")) {
                //Log.d("data", "doInBackground");
                issueInfoList = new ArrayList<>();
                issueInfoList = LocalDatabase.getInstance().getIssue(copyProjectInfo.getProjectId());
                //Log.d("data", "doInBackground issue info list " + issueInfoList.size());
                Issue issueObj = null, copyIssueInfo;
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
                            //Log.d("data", "copy image1= " + copyIssueInfo.getIssueImageOneName());

                        } else {
                            //Log.d("data", "copy image1= " + copyIssueInfo.getIssueImageOneName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameOne = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageOneName(imageFileNameOne);

                            String imageStorePathOne = Util.getImageStorePath(getActivity(), generalCustomization.getInternalPath(), imageFileNameOne);
                            //Log.d("data", "imageStorePath" + imageStorePathOne);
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
                            //Log.d("data", "copy image2= " + copyIssueInfo.getIssueImageTwoName());

                        } else {
                            //Log.d("data", "copy image2= " + copyIssueInfo.getIssueImageTwoName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameTwo = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageTwoName(imageFileNameTwo);

                            String imageStorePathTwo = Util.getImageStorePath(getActivity(), generalCustomization.getInternalPath(), imageFileNameTwo);
                            //Log.d("data", "imageStorePath" + imageStorePathTwo);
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
                            //Log.d("data", "copy image3= " + copyIssueInfo.getIssueImageThreeName());

                        } else {
                            //Log.d("data", "copy image2= " + copyIssueInfo.getIssueImageThreeName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameThree = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageThreeName(imageFileNameThree);

                            String imageStorePathThree = Util.getImageStorePath(getActivity(), generalCustomization.getInternalPath(), imageFileNameThree);
                            //Log.d("data", "imageStorePath" + imageStorePathThree);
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
                            //Log.d("data", "copy image4= " + copyIssueInfo.getIssueImageFourName());

                        } else {
                            //Log.d("data", "copy image2= " + copyIssueInfo.getIssueImageFourName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameFour = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageFourName(imageFileNameFour);

                            String imageStorePathFour = Util.getImageStorePath(getActivity(), generalCustomization.getInternalPath(), imageFileNameFour);
                            //Log.d("data", "imageStorePath" + imageStorePathFour);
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
                            //Log.d("data", "copy image5= " + copyIssueInfo.getIssueImageFiveName());

                        } else {
                            //Log.d("data", "copy image5= " + copyIssueInfo.getIssueImageFiveName());
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileNameFive = "picture_" + timeStamp + ".jpg";
                            issueObj.setIssueImageFiveName(imageFileNameFive);

                            String imageStorePathFive = Util.getImageStorePath(getActivity(), generalCustomization.getInternalPath(), imageFileNameFive);
                            //Log.d("data", "imageStorePath" + imageStorePathFive);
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
            //Log.d("data", "onPostExecute successfully copy whole issue ");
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

    private void getIssueInfoListFromDatabase() {
        FragmentManager fm1 = getActivity().getSupportFragmentManager();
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

            FileChannel source = null;
            FileChannel destination = null;
            source = new FileInputStream(sourceFile).getChannel();
            destination = new FileOutputStream(destFile).getChannel();
            if (destination != null && source != null) {
                destination.transferFrom(source, 0, source.size());
            }
            if (source != null) {
                source.close();
            }
            if (destination != null) {
                destination.close();
            }

        } catch (Exception e) {

        }


    }


    private void showConfirmDialog(final Project projectInfo, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.AlertDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        /*builder.setMessage(getString(R.string.confirm_delete_msg) + " project " + projectInfo.getProjectName() + "?" +
                "\n" + "" + getString(R.string.all_the_issue));
      */
        builder.setMessage(getString(R.string.confirm_delete_msg) + " project " + projectInfo.getProjectName() + "?");

        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // positive button logic

                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        LocalDatabase.getInstance().deleteProjectInfo(projectInfo.getProjectId());
                        dialog.dismiss();
                        projectInfoList.remove(position);
                        projectListRecycler.removeViewAt(position);
                        projectListAdapter.notifyItemRemoved(position);
                        projectListAdapter.notifyItemRangeChanged(position, projectInfoList.size());
                        String path = projectInfo.getProjectImagePath() + "/" + projectInfo.getProjectImageName();
                        //Log.d("data", "image path " + path);
                        deleteOldImageFile(path);
                        String projectId = String.valueOf(projectInfo.getProjectId());
                        new DeleteAllIssuesThatIsRelatedToThisProjectInfoTask().execute("delete_issue", projectId);

                    }
                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dialog.dismiss();
                        // Util.hideKeyBoard(getActivity());
                    }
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

        }

    }

    public void upDateTotalIssueCount(int projectId) {

        new updateProjectListTask().execute("update_list");


    }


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
                            //Log.d("data", "image path " + pathOne);
                            deleteOldImageFile(pathOne);
                        }

                        // delete issue image Two
                        String pathTwo = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
                        if (!pathTwo.isEmpty()) {
                            //Log.d("data", "image path " + pathTwo);
                            deleteOldImageFile(pathTwo);
                        }


                    } catch (Exception e) {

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
            Toast.makeText(getActivity(), "" + getString(R.string.successfully_deleted), Toast.LENGTH_LONG).show();
            if (projectInfoList.size() == 0 || projectInfoList.isEmpty()) {
                rlEmpty.setVisibility(View.VISIBLE);
                projectListRecycler.setVisibility(View.GONE);
            } else {

            }


        }
    }


    public void getProjectListFromDatabase() {
        try {
            projectInfoList = LocalDatabase.getInstance().getProject();
            if (projectInfoList != null && !projectInfoList.isEmpty()) {
                projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
                projectListRecycler.setVisibility(View.VISIBLE);
                rlEmpty.setVisibility(View.GONE);
                projectListAdapter.notifyDataSetChanged();

            } else {
                rlEmpty.setVisibility(View.VISIBLE);
                projectListRecycler.setVisibility(View.GONE);
            }
            //new ProjectInfoListTask().execute();
            dismissProgressDialog();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getProjectTotalIssueCount(int projectId) {
        int issueCount = LocalDatabase.getInstance().getIssueCount(projectId);

    }


    /*@OnClick(R.id.button_AddNewProject)
    public void onButtonClick(View view) {
       // startActivity(new Intent(getActivity(), AddNewProject.class));

        AddNewProject addNewProject = new AddNewProject();
        Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                addNewProject, Constant.TAG_ADD_NEW_PROJECT);
    }
*/

    @OnClick(R.id.fab_AddNewProject)
    public void fabAdd(View view) {
        AddNewProject addNewProject = new AddNewProject();
        Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                addNewProject, Constant.TAG_ADD_NEW_PROJECT);

    }

    @Override
    public void onDestroyView() {
        // TODO Auto-generated method stub
        // Toast.makeText(getActivity(), "FRAGMENT: onDestroyView", Toast.LENGTH_SHORT).show();
        super.onDestroyView();
    }

    private class ProjectInfoListTask extends AsyncTask<Void, Void, List<Project>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
            //Log.d("data", "show progress");
        }

        @Override
        protected List<Project> doInBackground(Void... voids) {
            projectInfoList = LocalDatabase.getInstance().getProject();
            //Log.d("data", "doInBackground" + projectInfoList.size());
            return projectInfoList;
        }


        protected void onPostExecute(List<Project> projectInfoList) {
            //Log.d("data", "" + projectInfoList.size());
            super.onPostExecute(projectInfoList);

            if (projectInfoList != null && !projectInfoList.isEmpty()) {
                // rlEmpty.setVisibility(View.GONE);
                projectListAdapter.setProjectInfoList(projectInfoList, generalCustomization);
                projectListAdapter.notifyDataSetChanged();

            } else {
                // rlEmpty.setVisibility(View.VISIBLE);
                // projectListAdapter.notifyDataSetChanged();
                //Util.showSnackBar(rootLayout, message);
            }

            dismissProgressDialog();
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            Util.hideSoftKeyBoard(getActivity(), view);
            newCount = LocalDatabase.getInstance().getPdfReportCount();
            if (count < newCount) {
                showDialog();
            } else {

            }
            //         Toast.makeText(getActivity(), "Report is successfully generated", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDialog() {
        FragmentManager fm = getActivity().getSupportFragmentManager();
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

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.AlertDialogTheme);
        //builder.setTitle(getActivity().getString(R.string.dialog_title));
        builder.setMessage(getActivity().getString(R.string.go_to_report));

        String positiveText = getActivity().getString(R.string.Ok);
        builder.setPositiveButton(positiveText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // positive button logic
                        TabLayout tabs = (TabLayout) ((MainActivity) getActivity()).findViewById(R.id.home_tab_layout);
                        tabs.getTabAt(2).select();

                    }
                });

        /*String negativeText = getActivity().getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dia//Log.dismiss();
                        // Util.hideKeyBoard(getActivity());
                    }
                });*/

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();


    }




 /*   public void showProgress() {
       view.findViewById(R.id.progress_bar).setVisibility(View.VISIBLE);
    }

    public void hideProgress() {
        view. findViewById(R.id.progress_bar).setVisibility(View.GONE);
    }*/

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
//                File root = new File(Environment.getExternalStorageDirectory() + "/Temp/");
                File root = new File(activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Temp/");
                File project = new File(root.getAbsolutePath() + "/project"); // it is my sub folder directory .. it can vary..
                projectInfo = new ArrayList<>();
                issueInfo = new ArrayList<>();
                //Log.d("data", "project id " + projectId + " " + statusType);
                projectInfo = LocalDatabase.getInstance().getProjectById(projectId);
                issueInfo = LocalDatabase.getInstance().getIssueListForGenZipFile(projectId, assignToStr, startDate, endDate, statusType);

                //Log.d("data", "project info size " + projectInfo.size());
                //Log.d("data", "issue info size " + issueInfo.size());

                Issue obj;
                for (int i = 0; i < issueInfo.size(); i++) {
                    obj = issueInfo.get(i);
                    //Log.d("data", "filter --- " + obj.getIssueDateRaised());
                }

                if (!projectInfo.isEmpty()) {
                    Gson gson = new GsonBuilder().create();
                    JsonArray projectJsonArray = gson.toJsonTree(projectInfo).getAsJsonArray();
                    String s = projectJsonArray.toString();
                    //Log.d("data", "json " + s);
                    String fileName = "project.json";
                    try {
                        FileWriter file = new FileWriter(project + "/" + fileName);
                        file.write(s);
                        file.flush();
                        file.close();
                    } catch (IOException e) {
                        Log.e("TAG", "Error in Writing: " + e.getLocalizedMessage());
                    }
                }

                Project projectObj;
                for (int i = 0; i < projectInfo.size(); i++) {
                    // projectObj = new Project();
                    projectObj = projectInfo.get(i);
                    if (!(projectObj.getProjectImageName().isEmpty()) && !(projectObj.getProjectImageName() == null)) {
                        if (projectObj.getProjectImageName().equalsIgnoreCase("projectImage")) {

                        } else {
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
                    //Log.d("data", "json " + s);
                    String fileName = "issue.json";

                    try {
                        FileWriter file = new FileWriter(project + "/" + fileName);
                        file.write(s);
                        file.flush();
                        file.close();
                    } catch (IOException e) {
                        Log.e("TAG", "Error in Writing: " + e.getLocalizedMessage());
                    }
                }


                Issue issueObj;
                for (int i = 0; i < issueInfo.size(); i++) {
                    issueObj = issueInfo.get(i);
                    if (!issueObj.getIssueImageOneName().isEmpty()) {
                        if (issueObj.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
                            issueObj.setIssueImageOneName("issueImageOne");
                            // //Log.d("data", "copy image1= "+copyIssueInfo.getIssueImageOneName());

                        } else {
                            //Log.d("data", "copy image1= " + issueObj.getIssueImageOneName());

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
                            //Log.d("data", "copy image2= " + issueObj.getIssueImageTwoName());

                        } else {
                            //Log.d("data", "copy image2= " + issueObj.getIssueImageTwoName());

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
                            //Log.d("data", "copy image2= " + issueObj.getIssueImageThreeName());

                        } else {
                            //Log.d("data", "copy image3= " + issueObj.getIssueImageThreeName());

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
                            //Log.d("data", "copy image2= " + issueObj.getIssueImageFourName());

                        } else {
                            //Log.d("data", "copy image3= " + issueObj.getIssueImageFourName());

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
                            //Log.d("data", "copy image2= " + issueObj.getIssueImageFiveName());

                        } else {
                            //Log.d("data", "copy image3= " + issueObj.getIssueImageFiveName());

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

            //Log.d("data", "check");
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
            String timeStamp = dateFormat.format(new Date());
            String zipFileName = projectName + ".zip";
//            String zipFilePath = Environment.getExternalStorageDirectory() + "/Temp/" + projectName + ".zip";
            String zipFilePath = activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Temp/" + projectName + ".zip";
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
            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                    zipFileFragment, Constant.TAG_PROJECT_ZIP);

            // File file = new File(Environment.getExternalStorageDirectory() + "/Temp/archive.zip");
            // shareFile(file);

        }
    }

    private void storeZipFileNameInDB(int projectId, String zipFileName, String zipFilePath, String timeStamp) {
        LocalDatabase.getInstance().insertZipFileName(projectId, zipFileName, zipFilePath, timeStamp);
    }


    private void shareFile(File file) {
        //Log.d("data", "gmail " + file);
        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
        // File filePath = new File(String.valueOf(file));
        //Uri uri = Uri.fromFile(file).normalizeScheme();
        Uri uri = FileProvider.getUriForFile(getActivity(), getActivity().getPackageName() + ".provider", file);
        sharingIntent.setType("*/*");
        sharingIntent.putExtra(Intent.EXTRA_STREAM, uri);

        getActivity().startActivity(Intent.createChooser(sharingIntent, "Share file using"));
    }

    private void createZip() {

//        File root = new File(Environment.getExternalStorageDirectory() + "/Temp/");
        File root = new File(activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Temp/");
//        File des = new File(Environment.getExternalStorageDirectory() + "/Temp/" + projectName + ".zip");
        File des = new File(activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Temp/" + projectName + ".zip");
        String desti = des.getAbsolutePath().toString();
        try {
//            FileOutputStream fos = new FileOutputStream(Environment.getExternalStorageDirectory() + "/Temp/" + projectName + ".zip");
            FileOutputStream fos = new FileOutputStream(activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Temp/" + projectName + ".zip");
            ZipOutputStream zos = new ZipOutputStream(fos);
            File srcFile = new File(root.getAbsolutePath() + "/project");
            String src = srcFile.getAbsolutePath().toString();

            addDirToArchive(zos, srcFile);

            // close the ZipOutputStream
            zos.close();
        } catch (IOException ioe) {
            System.out.println("Error creating zip file: " + ioe);
        }


        File projectDir = new File(root.getAbsolutePath() + "/project"); // it is my sub folder directory .. it can vary..
       // deleteUnZipFile(projectDir);
    }


    private static void addDirToArchive(ZipOutputStream zos, File srcFile) {
        File[] files = srcFile.listFiles();
        System.out.println("Adding directory: " + srcFile.getName());
        for (int i = 0; i < files.length; i++) {
            // if the file is directory, use recursion
            if (files[i].isDirectory()) {
                addDirToArchive(zos, files[i]);
                continue;
            }
            try {
                System.out.println("tAdding file: " + files[i].getName());
                // create byte buffer
                byte[] buffer = new byte[1024];
                FileInputStream fis = new FileInputStream(files[i]);
                zos.putNextEntry(new ZipEntry(files[i].getName()));
                int count = 0;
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
    public void onAttach(Context context) {
        super.onAttach(context);
        this.activity = (Activity) context;
        this.context = context;
    }

    private void requestPermission() {
       /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                if (!Environment.isExternalStorageManager()) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    intent.addCategory("android.intent.category.DEFAULT");
                    intent.setData(Uri.parse(String.format("package:%s", getActivity().getApplicationContext().getPackageName())));
                    startActivityForResult(intent, 2296);
                } else if (getActivity().checkSelfPermission( Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        || getActivity().checkSelfPermission( Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                        || getActivity().checkSelfPermission( Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                    requestPermissions(new String[]
                                    {
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                            Manifest.permission.READ_EXTERNAL_STORAGE,
                                    },
                            PERMISSION_REQUEST_CODE);


                    // loadProjectImage();
                } else {
                    addShareProject();
                }

            } catch (Exception e) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivityForResult(intent, 2296);
                e.printStackTrace();
            }
        } else*/ if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (getActivity().checkSelfPermission( Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || getActivity().checkSelfPermission( Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || getActivity().checkSelfPermission( Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]
                                {
                                        Manifest.permission.CAMERA,
                                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        Manifest.permission.READ_EXTERNAL_STORAGE,
                                },
                        PERMISSION_REQUEST_CODE);


                // loadProjectImage();
            } else {
                addShareProject();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        switch (requestCode) {
            case PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 &&
                        grantResults[0]== PackageManager.PERMISSION_GRANTED &&
                        grantResults[1]== PackageManager.PERMISSION_GRANTED &&
                        grantResults[2]== PackageManager.PERMISSION_GRANTED) {
                    addShareProject();

                } else {
                }
                break;
            case 2296:
                requestPermission();
                break;
        }
    }

   /* private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (getActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || getActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]
                                {
                                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        Manifest.permission.READ_EXTERNAL_STORAGE,
                                },
                        PERMISSION_REQUEST_CODE);


            } else {
                addShareProject();
            }

        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        switch (requestCode) {
            case PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                    addShareProject();

                } else {
                    Toast.makeText(activity, getString(R.string.permission_is_required_for_import_the_project), Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }*/
}


