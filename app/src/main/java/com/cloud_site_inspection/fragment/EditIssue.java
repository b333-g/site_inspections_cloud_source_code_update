package com.cloud_site_inspection.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.activity.IssueImageEdit;
import com.cloud_site_inspection.adapter.IssueManageTagAdapter;
import com.cloud_site_inspection.adapter.IssueProjectTypeAdapter;
import com.cloud_site_inspection.adapter.IssueStatusTypeAdapter;
import com.cloud_site_inspection.api.CustomerDetailAPI;
import com.cloud_site_inspection.api.RetrofitUtil;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.custom_view.CustomView;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Issue;
import com.cloud_site_inspection.model.ManageStatus;
import com.cloud_site_inspection.model.ManageTag;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.model.request.UdateSnagImages;
import com.cloud_site_inspection.model.request.UpdateSnagRequest;
import com.cloud_site_inspection.model.response.LoginResponse;
import com.cloud_site_inspection.model.response.UpdateSnagReponse;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.NetworkCheck;
import com.cloud_site_inspection.util.UserPreferences;
import com.cloud_site_inspection.util.Util;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

import static android.app.Activity.RESULT_OK;
import static android.content.Context.MODE_APPEND;
import static com.cloud_site_inspection.util.Util.getBase64images;
import static com.cloud_site_inspection.util.Util.isEmptyString;
import static com.cloud_site_inspection.util.Util.storeImage;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class EditIssue extends BaseFragment {
    private static final int PERMISSION_REQUEST_CODE = 1;
    // @BindView(R.id.imageView_IssueImageOne)
    // @BindView(R.id.imageView_IssueImageTwo)
    public static TextView textViewLableAddnewIssueCreateDate;
    public static ImageView imageViewIssueImageOneEdit;
    public static ImageView imageViewIssueImageOneOneEdit;
    public static ImageView imageViewIssueImageTwoEdit;
    public static ImageView imageViewIssueImageThreeEdit;
    public static ImageView imageViewIssueImageFourEdit;
    public static ImageView imageViewIssueImageFiveEdit;
    public static CustomView customView = null;
    public static String captureType = "";
    public static String issueImageOneName = "issueImageOne";
    public static String issueImageTwoName = "issueImageTwo";
    public static String issueImageThreeName = "issueImageThree";
    public static String issueImageFourName = "issueImageFour";
    public static String issueImageFiveName = "issueImageFive";
    public static Bitmap bitmapOne;
    public static Bitmap bitmapTwo;
    public static Bitmap bitmapThree;
    public static Bitmap bitmapFour;
    public static Bitmap bitmapFive;
    public static String issueInsert = "no";
    public static String EDIT_ISSUE = "edit_issue";
    static TextView textViewLableAddnewIssueDueDate;
    static TextView textViewLableAddnewIssueStatus;
    static TextInputLayout inputTypeIssueTitleHint;
    static TextInputLayout inputTypeIssueAssignHint;
    static EditText editTextIssueTitleDefault;
    static EditText editTextIssueDesDefault;
    static AutoCompleteTextView autocompleteTextViewAssignTo;
    static Uri path;
    static GeneralCustomization settingGenCus;
    public Toolbar toolbar;
    @BindView(R.id.root_layoutAddNewIssue)
    LinearLayout rootLayout;
    @BindView(R.id.editText_IssueTitle)
    EditText editTextIssueTitle;
    @BindView(R.id.editText_IssueDateRaised)
    TextView textViewIssueDateRaised;
    @BindView(R.id.editText_IssueDateFix)
    TextView textViewIssueDateFix;
    @BindView(R.id.editText_IssueDescription)
    EditText editTextIssueDescription;
    @BindView(R.id.imageView_CaptureIssueOneImgeByGallery)
    LinearLayout imageViewCaptureIssueOneByGallery;
    @BindView(R.id.imageView_CaptureIssueTwoImageByGallery)
    LinearLayout imageViewCaptureIssueTwoByGallery;
    @BindView(R.id.imageView_CaptureIssueOneImgeByCamera)
    LinearLayout imageViewCaptureIssueOneByCamera;
    @BindView(R.id.imageView_CaptureIssueTwoImageByCamera)
    LinearLayout imageViewCaptureIssueTwoByCamera;
    @BindView(R.id.horizontalMultipleImage)
    HorizontalScrollView horizontalMultipleImage;
    @BindView(R.id.spinner_IssueStatus)
    Spinner spinnerIssueStatus;
    @BindView(R.id.spinner_IssueCategory)
    Spinner spinnerIssueCategory;
    @BindView(R.id.spinner_AddIssueProjectVise)
    Spinner spinnerAddIssueProjectVise;
    @BindView(R.id.inputType_IssueTitle)
    TextInputLayout inputTypeIssueTitle;
    @BindView(R.id.textViewAddnewIssueTitle)
    TextView textViewAddnewIssueTitle;
    //    @BindView(R.id.llImageLabel)
//    LinearLayout llImageLabel;
    @BindView(R.id.linearimageupload1)
    LinearLayout linearimageupload1;
    @BindView(R.id.linearimageupload2)
    LinearLayout linearimageupload2;
    @BindView(R.id.linearimageupload3)
    LinearLayout linearimageupload3;
    @BindView(R.id.linearimageupload4)
    LinearLayout linearimageupload4;
    @BindView(R.id.linearimageupload5)
    LinearLayout linearimageupload5;
    @BindView(R.id.onemorelayout)
    LinearLayout onemorelayout;
    @BindView(R.id.inputType_IssueAssignTo)
    TextInputLayout inputTypeIssueAssignTo;
    @BindView(R.id.inputTypeIssueDes)
    TextInputLayout inputTypeIssueDes;
    @BindView(R.id.errorIssueName)
    TextView errorIssueName;
    @BindView(R.id.errorIssueAssignTo)
    TextView errorIssueAssignTo;
    @BindView(R.id.errorIssueDis)
    TextView errorIssueDes;
    @BindView(R.id.ll_AddNewIssueProjectVise)
    LinearLayout addIssueProjectVise;
    @BindView(R.id.ll_AddNewIssueDb)
    LinearLayout llAddNewIssueDb;
    @BindView(R.id.ll_BackAddNewIssue)
    LinearLayout llBackAddNewIssue;
    @BindView(R.id.llIssue_image1)
    LinearLayout llIssueImage1;
    @BindView(R.id.llIssue_image2)
    LinearLayout llIssueImage2;
    @BindView(R.id.textViewLabelPhoto1)
    TextView textViewLabelPhoto1;
    @BindView(R.id.textViewLabelPhoto2)
    TextView textViewLabelPhoto2;
    String selectedtimetosend = "";
    IssueStatusTypeAdapter issueStatusTypeAdapter;
    String issueType = "";
    String categoryType = "";
    List<Project> projectInfoList = new ArrayList<>();
    List<ManageTag> manageTagList = new ArrayList<>();
    IssueProjectTypeAdapter issueProjectTypeAdapter;
    String projectId = "0";
    String projectName = "no_select";
    IssueManageTagAdapter issueManageTagAdapter;
    Issue issueInfo;
    Issue issueInfoId;
    View view;
    TextView textViewIssueTitleCount, textViewIssueDesCount;
    String dbImageFileNameOne = "";
    String dbImageFileNameTwo = "";
    String dbImageFileNameThree = "";
    String dbImageFileNameFour = "";
    String dbImageFileNameFive = "";
    String issueCategory = "";
    String issueStatus = "";
    String serverId;
    SharedPreferences mSharedPreferences;
    int deleteOne = 0, deleteTwo = 0, deleteThree = 0, deleteFour = 0, deleteFive = 0;
    private int REQUEST_CAMERA = 0, SELECT_FILE = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.edit_issue, container, false);

        ButterKnife.bind(this, view);
        //  Util.hideSoftKeyBoard(requireActivity(),view);
        // Util.hideSoftKeyBoard(requireActivity());
        settingGenCus = new GeneralCustomization();
        settingGenCus = Util.getIssueLable(requireActivity());

        imageViewIssueImageOneEdit = (ImageView) view.findViewById(R.id.imageView_IssueImageOne);
        imageViewIssueImageTwoEdit = (ImageView) view.findViewById(R.id.imageView_IssueImageTwo);
        imageViewIssueImageThreeEdit = (ImageView) view.findViewById(R.id.imageView_IssueImageThree);
        imageViewIssueImageFourEdit = (ImageView) view.findViewById(R.id.imageView_IssueImageFour);
        imageViewIssueImageFiveEdit = (ImageView) view.findViewById(R.id.imageView_IssueImageFive);

        // Setting change label
        textViewLableAddnewIssueCreateDate = (TextView) view.findViewById(R.id.textViewLableAddnewIssueCreateDate);
        textViewLableAddnewIssueDueDate = (TextView) view.findViewById(R.id.textViewLableAddnewIssueDueDate);
        textViewLableAddnewIssueStatus = (TextView) view.findViewById(R.id.textViewLabelAddNewIssueStatus);
        textViewLableAddnewIssueStatus = (TextView) view.findViewById(R.id.textViewLabelAddNewIssueStatus);
        inputTypeIssueTitleHint = (TextInputLayout) view.findViewById(R.id.inputType_IssueTitle);
        inputTypeIssueAssignHint = (TextInputLayout) view.findViewById(R.id.inputType_IssueAssignTo);
        editTextIssueTitleDefault = (EditText) view.findViewById(R.id.editText_IssueTitle);
        editTextIssueDesDefault = (EditText) view.findViewById(R.id.editText_IssueDescription);
        autocompleteTextViewAssignTo = (AutoCompleteTextView) view.findViewById(R.id.autocompleteTextViewAssignTo);

        return view;
    }

    @SuppressLint("WrongConstant")
    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Util.hideKeyBoard(requireActivity());

        Bundle bundle = getArguments();
        if (bundle != null) {
            issueInfoId = (Issue) bundle.getSerializable(EDIT_ISSUE);
            if (issueInfoId != null) {
                try {
                    issueInfo = LocalDatabase.getInstance().getIssueByIssueId(issueInfoId.getIssueId());
                    if (!(issueInfo == null)) {
                        LogUtil.printLog("data", "issue id = " + issueInfo.getIssueId() + " project id = " + issueInfo.getProjectId());
                        showIssueDetail(issueInfo);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        mSharedPreferences = requireActivity().getSharedPreferences("SnagGlideBitmap", MODE_APPEND);

        setItemInProjectViseSpinner(spinnerAddIssueProjectVise);
        autocompleteTextViewAssignTo.setThreshold(1);
        setItemInAutoCompleteTextView(autocompleteTextViewAssignTo);
        textViewIssueTitleCount = (TextView) view.findViewById(R.id.textView_CountIssueTitle);
        textViewIssueDesCount = (TextView) view.findViewById(R.id.textView_CountIssueDes);
        descriptionChCount(editTextIssueDescription);
        issueTitleChCount(editTextIssueTitle);
        editTextIssueTitle.addTextChangedListener(new MyTextWatcher(editTextIssueTitle));
        autocompleteTextViewAssignTo.addTextChangedListener(new MyTextWatcher(autocompleteTextViewAssignTo));
        editTextIssueDescription.addTextChangedListener(new MyTextWatcher(editTextIssueDescription));
        //requestPermission();
        // fatchSnagFromServer();
    }

    public String convertToBase64(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream);
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT);
    }

    private void updateProjectApi(Issue issue) {
        Issue issueList = LocalDatabase.getInstance().getIssueByIssueId(issue.getIssueId());
        List<Project> proList = LocalDatabase.getInstance().getProjectById(issue.getProjectId());

        // long numberRandom = (long) Math.floor(Math.random() * 9_000_00L) + 1_000_00L;
        long unixTime = System.currentTimeMillis() / 1000L;
        final UpdateSnagRequest mProject = new UpdateSnagRequest();
        LoginResponse userInfo = UserPreferences.getLoginedUser();

        if (issueList != null) {
            if (issueList.getIssueItemId() != null) {
                // if (issueList.get(0).getIssueItemId().equalsIgnoreCase("0")){
                mProject.setItemId(Integer.parseInt(issueList.getIssueItemId()));
                //}
            }
        } else {
            mProject.setItemId(issue.getIssueId());
        }
        // mProject.set("data:image/jpeg;base64,"+encImage);

        if (proList.size() > 0) {
            if (proList.get(0).getNewProjectId() != null) {
                //if ((proList.get(0).getNewProjectId() != null) || proList.get(0).getNewProjectId().equalsIgnoreCase("0")) {
                mProject.setProjectId(Integer.parseInt(proList.get(0).getNewProjectId()));
                //}
            }
        } else {
            mProject.setProjectId(issue.getProjectId());
        }

        mProject.setProjectName(issue.getProjectName());
        String[] parts = issue.getIssueDateFix().split("-");
        String ddR = parts[0];
        String mmR = parts[1];
        String yyyyR = parts[2]; //2020/02/12
        String DateF = yyyyR + "-" + mmR + "-" + ddR;
        mProject.setDueDate(DateF);

        String[] parts1 = issue.getIssueDateRaised().split("-");
        String ddA = parts1[0];
        String mmA = parts1[1];
        String yyyyA = parts1[2]; //2020/02/12
        String DateA = yyyyA + "-" + mmA + "-" + ddA;
        mProject.setRaisedDate(DateA);
        mProject.setAssignTo(issue.getIssueAssignTo());
        mProject.setAssignTo(issue.getIssueAssignTo());
        mProject.setStatus(issue.getIssueStatus());
        mProject.setTitle(issue.getIssueTitle());
        mProject.setCategory(issue.getIssueCategory());
        mProject.setItemDesc(issue.getIssueDes());
        mProject.setItemUnixtime(String.valueOf(unixTime));
        serverId = issue.getServerId();
        // snagInfoList.add(mSnaginfo);

        String imageOne = getBase64images(issue.getIssueImagePathOne() + "/" + issue.getIssueImageOneName());
        String imageTwo = getBase64images(issue.getIssueImagePathTwo() + "/" + issue.getIssueImageTwoName());
        String imageThree = getBase64images(issue.getIssueImagePathThree() + "/" + issue.getIssueImageThreeName());
        String imageFour = getBase64images(issue.getIssueImagePathFive() + "/" + issue.getIssueImageFourName());
        String imageFive = getBase64images(issue.getIssueImagePathFive() + "/" + issue.getIssueImageFiveName());

        List<UdateSnagImages> imagesList = new ArrayList<>();

        if (!isEmptyString(issue.getIssueImagePathOne())) {
            // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathOne()+"/")+obj.getIssueImageOneName());
            // mImages.setImagesData("data:image/jpeg;base64,"+imageOne);

            if (!imageViewIssueImageOneEdit.equals(R.drawable.no_image)) {
                String str = issue.getIssueImagePathOne().substring(0, 4);
                if (str.equals("http")) {

                    UdateSnagImages mImages = new UdateSnagImages();
                    Bitmap bitmap = imageViewToBitmap(imageViewIssueImageOneEdit);
                    mImages.setImgData("data:image/jpeg;base64," + convertToBase64(bitmap));
                    if (issue.getIssueImageOneId() != null) {
                        mImages.setImagId(Integer.parseInt(issue.getIssueImageOneId()));
                    }
                    mImages.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImages);
                } else {
                    UdateSnagImages mImages = new UdateSnagImages();
                    mImages.setImgData("data:image/jpeg;base64," + imageOne);
                    if (issue.getIssueImageOneId() != null) {
                        mImages.setImagId(Integer.parseInt(issue.getIssueImageOneId()));
                    }
                    mImages.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImages);
                }
            }
        }

        if (!isEmptyString(issue.getIssueImagePathTwo())) {
            // if(!issue.getIssueImagePathTwo().isEmpty()) {
            if (!imageViewIssueImageTwoEdit.equals(R.drawable.no_image)) {
                // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathTwo()+"/")+obj.getIssueImageTwoName());
                String str = issue.getIssueImagePathTwo().substring(0, 4);
                if (str.equals("http")) {
                    UdateSnagImages mImagesOne = new UdateSnagImages();
                    Bitmap bitmap = imageViewToBitmap(imageViewIssueImageTwoEdit);
                    mImagesOne.setImgData("data:image/jpeg;base64," + convertToBase64(bitmap));
                    if (issue.getIssueImageTwoId() != null) {
                        mImagesOne.setImagId(Integer.parseInt(issue.getIssueImageTwoId()));
                    }
                    mImagesOne.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImagesOne);
                } else {
                    UdateSnagImages mImagesOne = new UdateSnagImages();
                    mImagesOne.setImgData("data:image/jpeg;base64," + imageTwo);
                    if (issue.getIssueImageTwoId() != null) {
                        mImagesOne.setImagId(Integer.parseInt(issue.getIssueImageTwoId()));
                    }
                    mImagesOne.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImagesOne);
                }
            }
        }

        if (!isEmptyString(issue.getIssueImagePathThree())) {
            if (!imageViewIssueImageThreeEdit.equals(R.drawable.no_image)) {
                //  if(!issue.getIssueImagePathThree().isEmpty()) {
                // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathThree()+"/")+obj.getIssueImageThreeName());
                String str = issue.getIssueImagePathThree().substring(0, 4);
                if (str.equals("http")) {

                    UdateSnagImages mImagesTwo = new UdateSnagImages();
                    Bitmap bitmap = imageViewToBitmap(imageViewIssueImageThreeEdit);
                    mImagesTwo.setImgData("data:image/jpeg;base64," + convertToBase64(bitmap));
                    if (issue.getIssueImageThreeId() != null) {
                        mImagesTwo.setImagId(Integer.parseInt(issue.getIssueImageThreeId()));
                    }
                    mImagesTwo.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImagesTwo);
                } else {
                    UdateSnagImages mImagesTwo = new UdateSnagImages();
                    mImagesTwo.setImgData("data:image/jpeg;base64," + imageThree);
                    if (issue.getIssueImageThreeId() != null) {
                        mImagesTwo.setImagId(Integer.parseInt(issue.getIssueImageThreeId()));
                    }
                    mImagesTwo.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImagesTwo);
                }
            }
        }

        if (!isEmptyString(issue.getIssueImagePathFour())) {
            //  if (!issue.getIssueImagePathFour().isEmpty()) {
            // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathFive()+"/")+obj.getIssueImageFourName());
            if (!imageViewIssueImageFourEdit.equals(R.drawable.no_image)) {
                String str = issue.getIssueImagePathFour().substring(0, 4);
                if (str.equals("http")) {
                    UdateSnagImages mImagesThree = new UdateSnagImages();
                    Bitmap bitmap = imageViewToBitmap(imageViewIssueImageFourEdit);
                    mImagesThree.setImgData("data:image/jpeg;base64," + convertToBase64(bitmap));
                    if (issue.getIssueImageFourId() != null) {
                        mImagesThree.setImagId(Integer.parseInt(issue.getIssueImageFourId()));
                    }
                    mImagesThree.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImagesThree);
                } else {
                    UdateSnagImages mImagesThree = new UdateSnagImages();
                    mImagesThree.setImgData("data:image/jpeg;base64," + imageFour);
                    if (issue.getIssueImageFourId() != null) {
                        mImagesThree.setImagId(Integer.parseInt(issue.getIssueImageFourId()));
                    }
                    mImagesThree.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImagesThree);
                }
            }
        }

        if (!isEmptyString(issue.getIssueImagePathFive())) {
            //  if(!issue.getIssueImagePathFive().isEmpty()) {
            // mImages.setImagesData("data:image/jpeg;base64,"+getBase64images(obj.getIssueImagePathFive()+"/")+obj.getIssueImageFiveName());
            if (!imageViewIssueImageFiveEdit.equals(R.drawable.no_image)) {
                String str = issue.getIssueImagePathFive().substring(0, 4);
                if (str.equals("http")) {
                    UdateSnagImages mImagesFour = new UdateSnagImages();
                    Bitmap bitmap = imageViewToBitmap(imageViewIssueImageFiveEdit);
                    mImagesFour.setImgData("data:image/jpeg;base64," + convertToBase64(bitmap));
                    if (!isEmptyString(issue.getIssueImageFiveId())) {
                        mImagesFour.setImagId(Integer.parseInt(issue.getIssueImageFiveId()));
                    }
                    mImagesFour.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImagesFour);
                } else {
                    UdateSnagImages mImagesFour = new UdateSnagImages();
                    mImagesFour.setImgData("data:image/jpeg;base64," + imageFive);
                    if (!isEmptyString(issue.getIssueImageFiveId())) {
                        mImagesFour.setImagId(Integer.parseInt(issue.getIssueImageFiveId()));
                    }
                    mImagesFour.setItemId(Integer.parseInt(issue.getIssueItemId()));
                    imagesList.add(mImagesFour);
                }
            }
        }

        mProject.setImages(imagesList);

        String json = new Gson().toJson(mProject);
        LogUtil.printLog("SnagUpdateCall", "SnagUpdate: " + json);
        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<UpdateSnagReponse> call = customerDetailAPI.updateSnag(mProject);
        call.enqueue(new Callback<UpdateSnagReponse>() {
            @Override
            public void onResponse(@NonNull Call<UpdateSnagReponse> call, @NonNull retrofit2.Response<UpdateSnagReponse> response) {
                try {
                    //dismissProgressDialog();
                    if (response.body() != null) {
                        UpdateSnagReponse addRecordResponse = response.body();
                        if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            LocalDatabase.getInstance().updateSnagSyncStatus(serverId, 1);
                        }
                        Toast.makeText(requireContext(), addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateSnagReponse> call, @NonNull Throwable t) {
                // dismissProgressDialog();
                LogUtil.printLog("FailSnagUpdateCallResponse", "FailSnagUpdateCallResponse" + t.getMessage());
                Toast.makeText(requireContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void showSnakeBar(String message) {
        Snackbar.make(requireActivity().findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
    }

    private void showIssueDetail(Issue issueInfo) {
        issueCategory = issueInfo.getIssueCategory();
        issueStatus = issueInfo.getIssueStatus();
        // LogUtil.printLog("data","loc"+projectInfo.getProjectLocation());
        // String projectCreationDate= Util.getDate(obj.getLabelDateFormat(),projectInfo.getDate());
        String issueCreationDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), issueInfo.getIssueDateRaised());
        String issueDueDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), issueInfo.getIssueDateFix());

        editTextIssueTitle.setText(issueInfo.getIssueTitle());
        editTextIssueDescription.setText(issueInfo.getIssueDes());
        textViewIssueDateRaised.setText(issueCreationDate);
        textViewIssueDateFix.setText(issueDueDate);

        //

        // edit.setText(issueInfo.getIssueAssignTo());
        //

        autocompleteTextViewAssignTo.setText(issueInfo.getIssueAssignTo());
        setItemInIssueTypeSpinner();
        setItemInIssueCategoryTypeSpinner();
        /*Bitmap bitmap=getImageFileFromSDCard(issueInfo.getIssueImageOneName());
        imageViewIssueImageOne.setImageBitmap(bitmap);
        Bitmap bitmap1=getImageFileFromSDCard(issueInfo.getIssueImageTwoName());
        imageViewIssueImageTwo.setImageBitmap(bitmap1);
    */
        dbImageFileNameOne = issueInfo.getIssueImageOneName();
        dbImageFileNameTwo = issueInfo.getIssueImageTwoName();
        dbImageFileNameThree = issueInfo.getIssueImageThreeName();
        dbImageFileNameFour = issueInfo.getIssueImageFourName();
        dbImageFileNameFive = issueInfo.getIssueImageFiveName();

        String pathOne = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
        LogUtil.printLog("data", "image path 1 edit issue " + pathOne);

        //   if(!(issueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne"))){

        if (issueInfo.getIssueImagePathOne() != null) {
            String str = issueInfo.getIssueImagePathOne().substring(0, 4);
            if (str.equals("http")) {
                Glide.with(requireContext())
                        .load(issueInfo.getIssueImagePathOne())
                        .placeholder(R.drawable.no_image)
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .into(imageViewIssueImageOneEdit);
            } else {
                Bitmap bitmap = Util.getImageFileFromSDCard(pathOne);
                imageViewIssueImageOneEdit.setImageBitmap(bitmap);
            }
        }

        String pathTwo = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
        LogUtil.printLog("data", "image path 2 edit issue " + pathTwo);
        //  if(!(issueInfo.getIssueImageTwoName() .equalsIgnoreCase("issueImageTwo"))){
        if (issueInfo.getIssueImagePathTwo() != null) {
            String str = issueInfo.getIssueImagePathTwo().substring(0, 4);
            if (str.equals("http")) {
                Glide.with(requireContext())
                        .load(issueInfo.getIssueImagePathTwo())
                        .placeholder(R.drawable.no_image)
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .into(imageViewIssueImageTwoEdit);
            } else {
                Bitmap bitmap = Util.getImageFileFromSDCard(pathTwo);
                imageViewIssueImageTwoEdit.setImageBitmap(bitmap);
            }
        }

        String pathThree = issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName();
        LogUtil.printLog("data", "image path 2 edit issue " + pathTwo);
        // if(!(issueInfo.getIssueImageThreeName() .equalsIgnoreCase("issueImageThree"))){

        if (issueInfo.getIssueImagePathThree() != null) {
            String str = issueInfo.getIssueImagePathThree().substring(0, 4);
            if (str.equals("http")) {
                Glide.with(requireContext())
                        .load(issueInfo.getIssueImagePathThree())
                        .placeholder(R.drawable.no_image)
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .into(imageViewIssueImageThreeEdit);
            } else {
                Bitmap bitmap = Util.getImageFileFromSDCard(pathThree);
                imageViewIssueImageThreeEdit.setImageBitmap(bitmap);
            }
        }

        String pathFour = issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName();
        LogUtil.printLog("data", "image path 2 edit issue " + pathTwo);
        // if(!(issueInfo.getIssueImageFourName() .equalsIgnoreCase("issueImageFour"))){
        if (issueInfo.getIssueImagePathFour() != null) {
            String str = issueInfo.getIssueImagePathFour().substring(0, 4);
            if (str.equals("http")) {
                Glide.with(requireContext())
                        .load(issueInfo.getIssueImagePathFour())
                        .placeholder(R.drawable.no_image)
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .into(imageViewIssueImageFourEdit);
            } else {
                Bitmap bitmap = Util.getImageFileFromSDCard(pathFour);
                imageViewIssueImageFourEdit.setImageBitmap(bitmap);
            }
        }

        String pathFive = issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName();
        LogUtil.printLog("data", "image path 2 edit issue " + pathTwo);
        //if(!(issueInfo.getIssueImageFiveName() .equalsIgnoreCase("issueImageFive"))){
        if (issueInfo.getIssueImagePathFive() != null) {
            String str = issueInfo.getIssueImagePathFive().substring(0, 4);
            if (str.equals("http")) {
                Glide.with(requireContext())
                        .load(issueInfo.getIssueImagePathFive())
                        .placeholder(R.drawable.no_image)
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .into(imageViewIssueImageFiveEdit);
            } else {
                Bitmap bitmap = Util.getImageFileFromSDCard(pathFive);
                imageViewIssueImageFiveEdit.setImageBitmap(bitmap);
            }
        }
    }

    private void descriptionChCount(final EditText editTextIssueDescription) {
        editTextIssueDescription.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constant.charCount)});
        editTextIssueDescription.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = editTextIssueDescription.length();
                String charCount = String.valueOf(length);
                LogUtil.printLog("count", "" + charCount);
                textViewIssueDesCount.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    editTextIssueDescription.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    editTextIssueDescription.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewIssueDesCount.setTextColor(Color.parseColor("#FF0000"));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void issueTitleChCount(final EditText editTextIssueTitle) {

        editTextIssueTitle.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constant.charCountProjectName)});
        editTextIssueTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = editTextIssueTitle.length();
                String charCount = String.valueOf(length);
                LogUtil.printLog("count", "" + charCount);
                textViewIssueTitleCount.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    editTextIssueTitle.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    editTextIssueTitle.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewIssueTitleCount.setTextColor(Color.parseColor("#FF0000"));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void setItemInAutoCompleteTextView(AutoCompleteTextView autoCompleteTextViewAssignTo) {
        List<Issue> assignToList = LocalDatabase.getInstance().getAssignToFromIssueTable();
        if (assignToList != null && !assignToList.isEmpty()) {
            autoCompleteTextViewAssignTo.setAdapter(new ArrayAdapter<>(requireActivity(), android.R.layout.simple_list_item_1, assignToList));
            autoCompleteTextViewAssignTo.setOnItemClickListener((parent, view, position, id) -> {
                Issue assignTo = (Issue) parent.getItemAtPosition(position);
                LogUtil.printLog("setting", "" + assignTo.getIssueAssignTo());
                //assignToStr=assignTo.getIssueAssignTo();
                InputMethodManager in = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                in.hideSoftInputFromWindow(view.getApplicationWindowToken(), 0);
            });
        }
    }

    private void setItemInProjectViseSpinner(final Spinner spinnerIssueProjectVise) {
        Project obj = new Project();
        obj.setProjectName(getString(R.string.select_project));
        projectInfoList = LocalDatabase.getInstance().getProject();
        projectInfoList.add(0, obj);
        if (projectInfoList != null && !projectInfoList.isEmpty()) {
            issueProjectTypeAdapter = new IssueProjectTypeAdapter(requireActivity(),
                    R.layout.spinner_row_issue_type, R.id.textView_IssueType, projectInfoList);
        }
        spinnerIssueProjectVise.setAdapter(issueProjectTypeAdapter);
        spinnerIssueProjectVise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // projectName = spinnerIssueProjectVise.getSelectedItem().toString();

                Project projectInfo = projectInfoList.get(i);
                projectName = projectInfo.getProjectName();
                projectId = String.valueOf(projectInfo.getProjectId());
                LogUtil.printLog("data", "project id " + projectId + " " + projectName);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        if (issueInfo.getProjectName() != null) {
            if (!issueInfo.getProjectName().equalsIgnoreCase("")) {
                for (int i = 0; i < projectInfoList.size(); i++) {
                    Project project = projectInfoList.get(i);
                    if (project.getProjectId() == issueInfo.getProjectId()) {
                        spinnerIssueProjectVise.setSelection(i);
                        break;
                    }
                }
            }
        }
    }

    public void setItemInIssueCategoryTypeSpinner() {
        ManageTag obj = new ManageTag();
        obj.setName(getString(R.string.cat_other));

        ManageTag objNot = new ManageTag();
        objNot.setName(getString(R.string.notApplicable));
        manageTagList = LocalDatabase.getInstance().getTag();
        manageTagList.add(0, objNot);
        manageTagList.add(manageTagList.size(), obj);
        LogUtil.printLog("data", "manage tag " + manageTagList.size());

        if (manageTagList != null && !manageTagList.isEmpty()) {
            issueManageTagAdapter = new IssueManageTagAdapter(requireActivity(),
                    R.layout.spinner_row_manage_tag, R.id.textView_ManageTagType, manageTagList);
        }

        spinnerIssueCategory.setAdapter(issueManageTagAdapter);
        spinnerIssueCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // projectName = spinnerIssueProjectVise.getSelectedItem().toString();
                ManageTag type;
                type = manageTagList.get(i);
                categoryType = type.getName();
                LogUtil.printLog("data", "" + projectId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        if (!issueCategory.equalsIgnoreCase("")) {
            for (int i = 0; i < manageTagList.size(); i++) {
                ManageTag tag = manageTagList.get(i);
                if (tag.getName().equalsIgnoreCase(issueCategory)) {
                    // spinnerState.setSelection(i);
                    //  LogUtil.printLog("setting","match = "+i+" "+obj.getText().toString()+" == "+state);
                    //position=i;
                    spinnerIssueCategory.setSelection(i);
                    break;
                }
            }
        }

    }

    public void setItemInIssueTypeSpinner() {
        List<ManageStatus> list;
        list = LocalDatabase.getInstance().getStatus();

        issueStatusTypeAdapter = new IssueStatusTypeAdapter(requireActivity(),
                R.layout.spinner_row_issue_type, R.id.textView_IssueType, list);
        spinnerIssueStatus.setAdapter(issueStatusTypeAdapter);
        final List<ManageStatus> finalList = list;
        spinnerIssueStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                issueType = spinnerIssueStatus.getSelectedItem().toString();
                ManageStatus type;
                type = finalList.get(i);
                issueType = type.getName();
                LogUtil.printLog("data", "" + issueType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        if (!issueStatus.equalsIgnoreCase("")) {
            for (int i = 0; i < list.size(); i++) {
                ManageStatus obj = list.get(i);
                if (obj.getName().equalsIgnoreCase(issueStatus)) {
                    // spinnerState.setSelection(i);
                    //  LogUtil.printLog("setting","match = "+i+" "+obj.getText().toString()+" == "+state);
                    //position=i;
                    spinnerIssueStatus.setSelection(i);
                    break;
                }
            }
        }
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        // requireActivity().getMenuInflater().inflate(R.menu.menu_add_new_issue, menu);
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
       /* menu.clear();    //remove all items
        requireActivity().getMenuInflater().inflate(R.menu.menu_add_new_issue, menu);
        // Set title bar
        ((MainActivity) requireActivity()).setActionBarTitle(getString(R.string.add_new_issue));
        ((AppCompatActivity) requireActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ((AppCompatActivity) requireActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
*/
        try {
            settingGenCus = new GeneralCustomization();
            settingGenCus = Util.getIssueLable(requireActivity());
            textViewLableAddnewIssueCreateDate.setEllipsize(TextUtils.TruncateAt.END);
            textViewLableAddnewIssueCreateDate.setSingleLine(true);
            textViewLableAddnewIssueDueDate.setEllipsize(TextUtils.TruncateAt.END);
            textViewLableAddnewIssueDueDate.setSingleLine(true);
            textViewLableAddnewIssueCreateDate.setText(settingGenCus.getLabelRasidDate());
            textViewLableAddnewIssueDueDate.setText(settingGenCus.getLabelDueDate());
            inputTypeIssueAssignHint.setHint(settingGenCus.getLabelAssignTo());
            String addNewIssueStatus = settingGenCus.getLabelIssueLabel() + " Status";
            textViewLableAddnewIssueStatus.setText(addNewIssueStatus);
            String addNewIssueTitle = "Edit " + settingGenCus.getLabelIssueLabel();
            textViewAddnewIssueTitle.setText(addNewIssueTitle);

            String issueCreationDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), issueInfo.getIssueDateRaised());
            String issueDueDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), issueInfo.getIssueDateFix());

            textViewIssueDateRaised.setText(issueCreationDate);
            textViewIssueDateFix.setText(issueDueDate);

            String addImageSingleOrMultiple = settingGenCus.getAddSingleImage();
            if (addImageSingleOrMultiple.equalsIgnoreCase("false")) {
                LogUtil.printLog("data", "add single image");
                // LinearLayout llMain= (LinearLayout)view.findViewById(R.id.ll_MainIssueImageLayout);
                linearimageupload1.setVisibility(View.VISIBLE);
                textViewLabelPhoto1.setVisibility(View.GONE);
                linearimageupload2.setVisibility(View.GONE);
                linearimageupload3.setVisibility(View.GONE);
                linearimageupload4.setVisibility(View.GONE);
                linearimageupload5.setVisibility(View.GONE);
                //  onemorelayout.setHorizontalGravity(Gravity.CENTER);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.MATCH_PARENT);
                params.gravity = Gravity.CENTER_HORIZONTAL;
                onemorelayout.setLayoutParams(params);

            } else {
                LogUtil.printLog("data", "add multiple image");
                linearimageupload1.setVisibility(View.VISIBLE);
                textViewLabelPhoto1.setVisibility(View.VISIBLE);
                linearimageupload2.setVisibility(View.VISIBLE);
                linearimageupload3.setVisibility(View.VISIBLE);
                linearimageupload4.setVisibility(View.VISIBLE);
                linearimageupload5.setVisibility(View.VISIBLE);
                // onemorelayout.setHorizontalGravity(Gravity.START);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.MATCH_PARENT);
                params.gravity = Gravity.START;
                onemorelayout.setLayoutParams(params);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        if (item.getItemId() == R.id.menu_add_issue_db) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Validating form
     */
    private void submitForm() {
        if (!validateIssueName()) {
            return;
        }
        /*if (!validateIssueAssignTo()) {
            return;
        }
        if (!validateIssueDes()) {
            return;
        }*/


        //Toast.makeText(requireActivity(), "Thank You!", Toast.LENGTH_SHORT).show();
        String title = editTextIssueTitle.getText().toString();
        String issueTitle = title.replaceAll("/", "");
        String issueAssignTo = autocompleteTextViewAssignTo.getText().toString();
        String issueStatus = issueType;
        String issueCategory = categoryType;
        //  String issueDateRaised=issueInfo.getIssueDateRaised();
        //  String issueDateFix=issueInfo.getIssueDateFix();
        String issueDis = editTextIssueDescription.getText().toString();
        String issueDateRaised = textViewIssueDateRaised.getText().toString();
        String issueDateRaisedDMYFormat = Util.convertDateDDMMYY(settingGenCus.getLabelDateFormat(), issueDateRaised);
        String issueDateFix = textViewIssueDateFix.getText().toString();
        String issueDateFixDMYFormat = Util.convertDateDDMMYY(settingGenCus.getLabelDateFormat(), issueDateFix);
        new InsertIssueInfoTask().execute("edit_issue", issueTitle, issueAssignTo, issueStatus, issueCategory, issueDateRaisedDMYFormat, issueDateFixDMYFormat, issueDis);
    }

    private boolean validateIssueName() {
        if (editTextIssueTitle.getText().toString().trim().isEmpty()) {
            errorIssueName.setText(getString(R.string.err_msg_issue_title));
            // requestFocus(editTextIssueTitle);
            editTextIssueTitle.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorIssueName.setText("");
            inputTypeIssueTitle.setErrorEnabled(false);
            editTextIssueTitle.setGravity(Gravity.LEFT);
        }

        return true;
    }

    private boolean validateIssueAssignTo() {
        if (autocompleteTextViewAssignTo.getText().toString().trim().isEmpty()) {
            // errorIssueAssignTo.setText(getString(R.string.err_msg_issue_assign_tp));
            // requestFocus(autocompleteTextViewAssignTo);
            autocompleteTextViewAssignTo.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorIssueAssignTo.setText("");
            inputTypeIssueAssignTo.setErrorEnabled(false);
            autocompleteTextViewAssignTo.setGravity(Gravity.LEFT);
        }

        return true;
    }

    private boolean validateIssueDes() {
        if (editTextIssueDescription.getText().toString().trim().isEmpty()) {
            // errorIssueDes.setText(getString(R.string.err_msg_issue_des));
            // requestFocus(editTextIssueDescription);
            editTextIssueDescription.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorIssueDes.setText("");
            inputTypeIssueDes.setErrorEnabled(false);
            editTextIssueDescription.setGravity(Gravity.LEFT);
        }

        return true;
    }

    private Bitmap imageViewToBitmap(ImageView view) {
        return ((BitmapDrawable) view.getDrawable()).getBitmap();
    }

    @OnClick({R.id.editText_IssueDateRaised, R.id.editText_IssueDateFix,
            R.id.imageView_CaptureIssueOneImgeByGallery,
            R.id.imageView_CaptureIssueTwoImageByGallery, R.id.imageView_CaptureIssueThreeImgeByGallery,
            R.id.imageView_CaptureIssueFourImgeByGallery, R.id.imageView_CaptureIssueFiveImgeByGallery,

            R.id.imageView_CaptureIssueOneImgeByCamera,
            R.id.imageView_CaptureIssueTwoImageByCamera, R.id.imageView_CaptureIssueThreeImgeByCamera,
            R.id.imageView_CaptureIssueFourImgeByCamera, R.id.imageView_CaptureIssueFiveImgeByCamera,

            R.id.imageView_DeleteIssueOneImage,
            R.id.imageView_DeleteIssueTwoImage, R.id.imageView_DeleteIssueThreeImage,
            R.id.imageView_DeleteIssueFourImage, R.id.imageView_DeleteIssueFiveImage,

            R.id.imageView_EditIssueOneImage,
            R.id.imageView_EditIssueTwoImage, R.id.imageView_EditIssueThreeImage,
            R.id.imageView_EditIssueFourImage, R.id.imageView_EditIssueFiveImage,

            R.id.ll_AddNewIssueDb, R.id.ll_BackAddNewIssue})
    public void onClick(View view) {
        try {

            switch (view.getId()) {
                case R.id.editText_IssueDateRaised:
                    LogUtil.printLog("data", "raisd");
                    setIssueRaisedDate("create");
                    break;

                case R.id.editText_IssueDateFix:
                    LogUtil.printLog("data", "rix");
                    setIssueRaisedDate("fix");
                    break;

                case R.id.imageView_CaptureIssueOneImgeByGallery:
                    captureType = "CaptureIssueOneByGallery";
                    Util.hideSoftKeyBoard(requireActivity(), view);

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();
                    } else {
                        loadProjectImage();
                    }
                    break;

                case R.id.imageView_CaptureIssueTwoImageByGallery:
                    //Util.hideSoftKeyBoard(requireActivity(),view);
                    captureType = "CaptureIssueTwoByGallery";
                    if (!issueImageOneName.equalsIgnoreCase("issueImageOne") || !dbImageFileNameOne.equalsIgnoreCase("issueImageOne")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(requireActivity(), R.string.first, Toast.LENGTH_SHORT).show();
                    }

                    break;

                case R.id.imageView_CaptureIssueThreeImgeByGallery:
                    //Util.hideSoftKeyBoard(requireActivity(),view);
                    captureType = "CaptureIssueThreeByGallery";
                    if (!issueImageTwoName.equalsIgnoreCase("issueImageTwo") || !dbImageFileNameTwo.equalsIgnoreCase("issueImageTwo")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(requireActivity(), R.string.second, Toast.LENGTH_SHORT).show();
                    }

                    break;

                case R.id.imageView_CaptureIssueFourImgeByGallery:
                    //Util.hideSoftKeyBoard(requireActivity(),view);
                    captureType = "CaptureIssueFourByGallery";
                    if (!issueImageThreeName.equalsIgnoreCase("issueImageThree") || !dbImageFileNameThree.equalsIgnoreCase("issueImageThree")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(requireActivity(), R.string.third, Toast.LENGTH_SHORT).show();
                    }

                    break;

                case R.id.imageView_CaptureIssueFiveImgeByGallery:
                    //Util.hideSoftKeyBoard(requireActivity(),view);
                    captureType = "CaptureIssueFiveByGallery";
                    if (!issueImageFourName.equalsIgnoreCase("issueImageFour") || !dbImageFileNameFour.equalsIgnoreCase("issueImageFour")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(requireActivity(), R.string.fourth, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_CaptureIssueOneImgeByCamera:
                    // Util.hideSoftKeyBoard(requireActivity(),view);

                    captureType = "CaptureIssueOneByCamera";
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();
                    } else {
                        loadProjectImage();
                    }
                    break;


                case R.id.imageView_CaptureIssueTwoImageByCamera:
                    // Util.hideKeyBoard(requireActivity());
                    captureType = "CaptureIssueTwoByCamera";

                    if (!issueImageOneName.equalsIgnoreCase("issueImageOne") ||
                            !dbImageFileNameOne.equalsIgnoreCase("issueImageOne")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(requireActivity(), R.string.first, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_CaptureIssueThreeImgeByCamera:
                    // Util.hideKeyBoard(requireActivity());
                    captureType = "CaptureIssueThreeByCamera";

                    if (!issueImageTwoName.equalsIgnoreCase("issueImageTwo") ||
                            !dbImageFileNameTwo.equalsIgnoreCase("issueImageTwo")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(requireActivity(), R.string.second, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_CaptureIssueFourImgeByCamera:
                    // Util.hideKeyBoard(requireActivity());
                    captureType = "CaptureIssueFourByCamera";

                    if (!issueImageThreeName.equalsIgnoreCase("issueImageThree") ||
                            !dbImageFileNameThree.equalsIgnoreCase("issueImageThree")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(requireActivity(), R.string.third, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_CaptureIssueFiveImgeByCamera:
                    // Util.hideKeyBoard(requireActivity());
                    captureType = "CaptureIssueFiveByCamera";

                    if (!issueImageFourName.equalsIgnoreCase("issueImageFour") ||
                            !dbImageFileNameFour.equalsIgnoreCase("issueImageFour")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(requireActivity(), R.string.fourth, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.ll_AddNewIssueDb:
                    // Util.hideSoftKeyBoard(requireActivity(),view);
                    submitForm();
                    break;

                case R.id.ll_BackAddNewIssue:
                    //  Util.hideSoftKeyBoard(requireActivity(),view);
                    if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        requireActivity().getSupportFragmentManager().popBackStackImmediate();
                    }
                    break;

                case R.id.imageView_DeleteIssueOneImage:
                    deleteIssueImage1();
                    break;


                case R.id.imageView_DeleteIssueTwoImage:
                    deleteIssueImage2();
                    break;

                case R.id.imageView_DeleteIssueThreeImage:
                    deleteIssueImage3();
                    break;

                case R.id.imageView_DeleteIssueFourImage:
                    deleteIssueImage4();
                    break;

                case R.id.imageView_DeleteIssueFiveImage:
                    deleteIssueImage5();
                    break;

                case R.id.imageView_EditIssueOneImage:
                    LogUtil.printLog("data", "EditIssueOneImage");
                    captureType = "NoCaptureType";
                    if (dbImageFileNameOne.equalsIgnoreCase("issueImageOne") && issueImageOneName.equalsIgnoreCase("issueImageOne")) {
                        Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    } else {
                        Intent myIntent = new Intent(requireActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image1");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameOne);
                        String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), dbImageFileNameOne);
                        myIntent.putExtra("filePath", imageStorePath);
                        requireActivity().startActivity(myIntent);
                        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }
                    break;

                case R.id.imageView_EditIssueTwoImage:
                    LogUtil.printLog("data", "EditIssueTwoImage");
                    captureType = "NoCaptureType";
                    LogUtil.printLog("data", "EditIssueTwoImage" + dbImageFileNameTwo + " " + issueImageTwoName);
                    if (dbImageFileNameTwo.equalsIgnoreCase("issueImageTwo") && issueImageTwoName.equalsIgnoreCase("issueImageTwo")) {
                        Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    } else {
                        Intent myIntent = new Intent(requireActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image2");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameTwo);
                        String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), dbImageFileNameTwo);
                        myIntent.putExtra("filePath", imageStorePath);
                        requireActivity().startActivity(myIntent);
                        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }
                    break;

                case R.id.imageView_EditIssueThreeImage:
                    LogUtil.printLog("data", "EditIssueTwoImage");
                    captureType = "NoCaptureType";
                    LogUtil.printLog("data", "EditIssueTwoImage" + dbImageFileNameTwo + " " + issueImageTwoName);
                    if (dbImageFileNameThree.equalsIgnoreCase("issueImageThree") && issueImageThreeName.equalsIgnoreCase("issueImageThree")) {
                        Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    } else {
                        Intent myIntent = new Intent(requireActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image3");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameThree);
                        String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), dbImageFileNameThree);
                        myIntent.putExtra("filePath", imageStorePath);
                        requireActivity().startActivity(myIntent);
                        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }
                    break;

                case R.id.imageView_EditIssueFourImage:
                    LogUtil.printLog("data", "EditIssueTwoImage");
                    captureType = "NoCaptureType";
                    LogUtil.printLog("data", "EditIssueTwoImage" + dbImageFileNameTwo + " " + issueImageTwoName);
                    if (dbImageFileNameFour.equalsIgnoreCase("issueImageFour") && issueImageFourName.equalsIgnoreCase("issueImageFour")) {
                        Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    } else {
                        Intent myIntent = new Intent(requireActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image4");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameFour);
                        String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), dbImageFileNameFour);
                        myIntent.putExtra("filePath", imageStorePath);

                        requireActivity().startActivity(myIntent);
                        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }
                    break;

                case R.id.imageView_EditIssueFiveImage:
                    LogUtil.printLog("data", "EditIssueTwoImage");
                    captureType = "NoCaptureType";
                    LogUtil.printLog("data", "EditIssueTwoImage" + dbImageFileNameTwo + " " + issueImageTwoName);
                    if (dbImageFileNameFive.equalsIgnoreCase("issueImageFive") && issueImageFiveName.equalsIgnoreCase("issueImageFive")) {
                        Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    } else {
                        Intent myIntent = new Intent(requireActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image5");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameFive);
                        String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), dbImageFileNameFive);
                        myIntent.putExtra("filePath", imageStorePath);

                        requireActivity().startActivity(myIntent);
                        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteIssueImage1() {
        LogUtil.printLog("data", "deleteIssueImage1 " + dbImageFileNameOne);
        if (!dbImageFileNameOne.isEmpty() && !dbImageFileNameOne.equalsIgnoreCase("issueImageOne")) {
            Issue obj = new Issue();
            obj.setIssueId(issueInfo.getIssueId());
            obj.setIssueImageOneName("issueImageOne");
            LocalDatabase.getInstance().deleteIssueOneImage(obj);
            imageViewIssueImageOneEdit.setImageResource(R.drawable.no_image);
            String deleteImageOne = issueInfo.getIssueImagePathOne() + "/" + dbImageFileNameOne;
            LogUtil.printLog("data", "image path " + path);
            deleteOldImageFile(deleteImageOne);
            dbImageFileNameOne = "issueImageOne";
            issueImageOneName = "issueImageOne";
            deleteOne = 1;
        } else {
            if (!issueImageOneName.equalsIgnoreCase("issueImageOne")) {
                LogUtil.printLog("data", "delete local image" + issueImageOneName);
                imageViewIssueImageOneEdit.setImageResource(R.drawable.no_image);
                issueImageOneName = "issueImageOne";
                deleteOne = 1;
            } else {
                Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteIssueImage2() {
        if (!dbImageFileNameTwo.isEmpty() && !dbImageFileNameTwo.equalsIgnoreCase("issueImageTwo")) {
            Issue obj = new Issue();
            obj.setIssueId(issueInfo.getIssueId());
            obj.setIssueImageTwoName("issueImageTwo");
            LocalDatabase.getInstance().deleteIssueTwoImage(obj);
            imageViewIssueImageTwoEdit.setImageResource(R.drawable.no_image);
            String deleteImageTwo = issueInfo.getIssueImagePathTwo() + "/" + dbImageFileNameTwo;
            LogUtil.printLog("data", "image path " + path);
            deleteOldImageFile(deleteImageTwo);
            dbImageFileNameTwo = "issueImageTwo";
            issueImageTwoName = "issueImageTwo";
            deleteTwo = 1;
        } else {
            if (!issueImageTwoName.equalsIgnoreCase("issueImageTwo")) {
                LogUtil.printLog("data", "delete local image" + issueImageOneName);
                imageViewIssueImageTwoEdit.setImageResource(R.drawable.no_image);
                issueImageTwoName = "issueImageTwo";
                deleteTwo = 1;
            } else {
                Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteIssueImage3() {
        if (!dbImageFileNameThree.isEmpty() && !dbImageFileNameThree.equalsIgnoreCase("issueImageThree")) {
            Issue obj = new Issue();
            obj.setIssueId(issueInfo.getIssueId());
            obj.setIssueImageThreeName("issueImageThree");
            LocalDatabase.getInstance().deleteIssueThreeImage(obj);
            imageViewIssueImageThreeEdit.setImageResource(R.drawable.no_image);
            String deleteImageThree = issueInfo.getIssueImagePathThree() + "/" + dbImageFileNameThree;
            LogUtil.printLog("data", "image path " + path);
            deleteOldImageFile(deleteImageThree);
            dbImageFileNameThree = "issueImageThree";
            issueImageThreeName = "issueImageThree";
            deleteThree = 1;
        } else {
            if (!issueImageThreeName.equalsIgnoreCase("issueImageThree")) {
                LogUtil.printLog("data", "delete local image" + issueImageThreeName);
                imageViewIssueImageThreeEdit.setImageResource(R.drawable.no_image);
                issueImageThreeName = "issueImageThree";
                deleteThree = 1;
            } else {
                Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteIssueImage4() {
        if (!dbImageFileNameFour.isEmpty() && !dbImageFileNameFour.equalsIgnoreCase("issueImageFour")) {
            Issue obj = new Issue();
            obj.setIssueId(issueInfo.getIssueId());
            obj.setIssueImageFourName("issueImageFour");
            LocalDatabase.getInstance().deleteIssueFourImage(obj);
            imageViewIssueImageFourEdit.setImageResource(R.drawable.no_image);
            String deleteImageFour = issueInfo.getIssueImagePathFour() + "/" + dbImageFileNameFour;
            LogUtil.printLog("data", "image path " + path);
            deleteOldImageFile(deleteImageFour);
            dbImageFileNameFour = "issueImageFour";
            issueImageFourName = "issueImageFour";
            deleteFour = 1;
        } else {
            if (!issueImageFourName.equalsIgnoreCase("issueImageFour")) {
                LogUtil.printLog("data", "delete local image" + issueImageFourName);
                imageViewIssueImageFourEdit.setImageResource(R.drawable.no_image);
                issueImageFourName = "issueImageFour";
                deleteFour = 1;
            } else {
                Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteIssueImage5() {
        if (!dbImageFileNameFive.isEmpty() && !dbImageFileNameFive.equalsIgnoreCase("issueImageFive")) {
            Issue obj = new Issue();
            obj.setIssueId(issueInfo.getIssueId());
            obj.setIssueImageFourName("issueImageFive");
            LocalDatabase.getInstance().deleteIssueFiveImage(obj);
            imageViewIssueImageFiveEdit.setImageResource(R.drawable.no_image);
            String deleteImageFive = issueInfo.getIssueImagePathFive() + "/" + dbImageFileNameFive;
            LogUtil.printLog("data", "image path " + path);
            deleteOldImageFile(deleteImageFive);
            dbImageFileNameFive = "issueImageFive";
            issueImageFiveName = "issueImageFive";
            deleteFive = 1;
        } else {
            if (!issueImageFiveName.equalsIgnoreCase("issueImageFive")) {
                LogUtil.printLog("data", "delete local image" + issueImageFiveName);
                imageViewIssueImageFiveEdit.setImageResource(R.drawable.no_image);
                issueImageFiveName = "issueImageFive";
                deleteFive = 1;
            } else {
                Toast.makeText(requireActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
            }
        }
    }

    //Run time permission
    // is a public method that is used to request permissions. We can ask for multiple permissions by passing a string array of permissions.
    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (requireActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    /*|| requireActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || requireActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED*/) {

                requestPermissions(new String[]{
                                Manifest.permission.CAMERA,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                Manifest.permission.READ_EXTERNAL_STORAGE,
                        },
                        PERMISSION_REQUEST_CODE);
                //loadProjectImage();
            } else {
                loadProjectImage();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                    grantResults[2] == PackageManager.PERMISSION_GRANTED) {
                loadProjectImage();
            }
        }
    }

    private void loadProjectImage() {
        if (captureType.equals("CaptureIssueOneByGallery") ||
                captureType.equals("CaptureIssueTwoByGallery") ||
                captureType.equals("CaptureIssueThreeByGallery") ||
                captureType.equals("CaptureIssueFourByGallery") ||
                captureType.equals("CaptureIssueFiveByGallery")) {
            galleryIntent();
        }


        if (captureType.equals("CaptureIssueOneByCamera") ||
                captureType.equals("CaptureIssueTwoByCamera") ||
                captureType.equals("CaptureIssueThreeByCamera") ||
                captureType.equals("CaptureIssueFourByCamera") ||
                captureType.equals("CaptureIssueFiveByCamera")) {
            cameraIntent();
        }
    }

    private void galleryIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, "Select File"), SELECT_FILE);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void cameraIntent() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        path = Util.getOutputPhotoFile(requireActivity());//Uri.fromFile(getOutputPhotoFile());
        intent.putExtra(MediaStore.EXTRA_OUTPUT, path);
        startActivityForResult(intent, REQUEST_CAMERA);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == SELECT_FILE) {
                if (data != null) {
                    onSelectFromGalleryResult(data);
                }
            }
            if (requestCode == REQUEST_CAMERA) {
                // CropImage();
                onCaptureImageResult(data);
            }


        }
    }

    private void onSelectFromGalleryResult(Intent data) {
       /* Bitmap bitMap = null;
        if (data != null) {
            try {
                bitMap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), data.getData());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }*/
        path = data.getData();
        Intent myIntent = new Intent(requireActivity(), IssueImageEdit.class);
        myIntent.putExtra("image_path", path.toString());
        myIntent.putExtra("from", "EditIssueDetail");
        requireActivity().startActivity(myIntent);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        // showIssueImageEditDialog();
        // CropImage.activity(path).start(requireContext(), this);
        // showImagePreview(bitMap);
    }

    private void onCaptureImageResult(Intent data) {
        Intent myIntent = new Intent(requireActivity(), IssueImageEdit.class);
        myIntent.putExtra("image_path", path.toString());
        myIntent.putExtra("from", "EditIssueDetail");
        startActivity(myIntent);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);


        // showIssueImageEditDialog();
        // CropImage.activity(path).start(requireContext(), this);

    }

    private Bitmap getScaledBitmap(Bitmap b, int reqWidth, int reqHeight) {
        int bWidth = b.getWidth();
        int bHeight = b.getHeight();

        int nWidth = bWidth;
        int nHeight = bHeight;

        if (nWidth > reqWidth) {
            int ratio = bWidth / reqWidth;
            if (ratio > 0) {
                nWidth = reqWidth;
                nHeight = bHeight / ratio;
            }
        }

        if (nHeight > reqHeight) {
            int ratio = bHeight / reqHeight;
            if (ratio > 0) {
                nHeight = reqHeight;
                nWidth = bWidth / ratio;
            }
        }

        return Bitmap.createScaledBitmap(b, nWidth, nHeight, true);
    }

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            requireActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    private void setIssueRaisedDate(final String dateType) {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance((view, year, monthOfYear, dayOfMonth) -> {
            String selectedTime = dayOfMonth + "-" + (monthOfYear + 1) + "-" + year;
            selectedtimetosend = selectedTime;
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, monthOfYear, dayOfMonth);
            // selectedDate = dayOfMonth + "-" + (monthOfYear + 1) + "-" + year;
            String date = Util.changeDatePickerDateFormat(calendar.getTime(), settingGenCus.getLabelDateFormat());

            if (dateType.equals("create")) {
                issueInfo.setIssueDateRaised(selectedTime);
                textViewIssueDateRaised.setText(date);
            }
            if (dateType.equals("fix")) {
                issueInfo.setIssueDateFix(selectedTime);
                textViewIssueDateFix.setText(date);
            }
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        // dpd.setMaxDate(now);
        try {
            final Activity activity = (Activity) requireContext();
            dpd.show(activity.getFragmentManager(), "DatePickerDialog");

        } catch (Exception e) {
            Toast.makeText(requireContext(), "" + e.toString(), Toast.LENGTH_LONG).show();
        }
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

    @Override
    public void onStart() {
        super.onStart();
        //EventBus.getDefault().register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        //  EventBus.getDefault().unregister(this);
    }

    private class MyTextWatcher implements TextWatcher {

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
                case R.id.editText_IssueTitle:
                    validateIssueName();
                    break;

                case R.id.autocompleteTextViewAssignTo:
                    // validateIssueAssignTo();
                    break;

                case R.id.editText_IssueDescription:
                    //validateIssueDes();
                    break;
            }
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class InsertIssueInfoTask extends AsyncTask<String, Void, String> {
        InsertIssueInfoTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("edit_issue")) {

                Issue obj = new Issue();
                obj.setIssueTitle(params[1]);
                obj.setIssueAssignTo(params[2]);
                obj.setIssueStatus(params[3]);
                obj.setIssueCategory(params[4]);
                obj.setIssueDateRaised(params[5]);
                obj.setIssueDateFix(params[6]);
                obj.setIssueDes(params[7]);
                // obj.setIssueImageOneName(issueImageOneName);
                // obj.setIssueImageTwoName(issueImageTwoName);
                obj.setProjectId(issueInfo.getProjectId());

                Issue issuesObj = LocalDatabase.getInstance().getIssueByIssueId(issueInfo.getIssueId());
                obj.setProjectName(projectName);
                obj.setIssueId(issueInfo.getIssueId());
                obj.setServerId(issuesObj.getServerId());
                obj.setSnagStatus(0);
                obj.setIssueItemId(issueInfo.getIssueItemId());
                obj.setIssueImageOneId(issueInfo.getIssueImageOneId());
                obj.setIssueImageTwoId(issueInfo.getIssueImageTwoId());
                obj.setIssueImageThreeId(issueInfo.getIssueImageThreeId());
                obj.setIssueImageFourId(issueInfo.getIssueImageFourId());
                obj.setIssueImageFiveId(issueInfo.getIssueImageFiveId());
                //obj.setIssueImageOneName();


                LogUtil.printLog("data", "issueImageOneName = " + issueImageOneName);
                LogUtil.printLog("data", "issueImageTwoName = " + issueImageTwoName);

                if (!issueImageOneName.isEmpty() && !issueImageOneName.equalsIgnoreCase("issueImageOne")) {
                    //   File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    // Get image storage path
                    String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), issueImageOneName);
                    LogUtil.printLog("data", "" + imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    obj.setIssueImagePathOne(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageOneName, bitmapOne);
                    obj.setIssueImageOneName(issueImageOneName);

                    String deleteImageOne = issueInfo.getIssueImagePathOne() + "/" + dbImageFileNameOne;
                    LogUtil.printLog("data", "image path " + path);
                    deleteOldImageFile(deleteImageOne);
                } else {
                    obj.setIssueImageOneName(dbImageFileNameOne);
                    obj.setIssueImagePathOne(issueInfo.getIssueImagePathOne());
                }

                if (!issueImageTwoName.isEmpty() && !issueImageTwoName.equalsIgnoreCase("issueImageTwo")) {
                    LogUtil.printLog("data", "enter in issue image two " + issueImageTwoName);
                    //    File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), issueImageTwoName);
                    LogUtil.printLog("data", "" + imageStorePath);
                    obj.setIssueImagePathTwo(imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageTwoName, bitmapTwo);

                    obj.setIssueImageTwoName(issueImageTwoName);
                    String deleteImageTwo = issueInfo.getIssueImagePathTwo() + "/" + dbImageFileNameTwo;
                    LogUtil.printLog("data", "image path " + path);
                    deleteOldImageFile(deleteImageTwo);

                } else {
                    obj.setIssueImageTwoName(dbImageFileNameTwo);
                    obj.setIssueImagePathTwo(issueInfo.getIssueImagePathTwo());
                }

                if (!issueImageThreeName.isEmpty() && !issueImageThreeName.equalsIgnoreCase("issueImageThree")) {
                    LogUtil.printLog("data", "enter in issue image two " + issueImageThreeName);
                    //    File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), issueImageThreeName);
                    LogUtil.printLog("data", "" + imageStorePath);
                    obj.setIssueImagePathThree(imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageThreeName, bitmapThree);

                    obj.setIssueImageThreeName(issueImageThreeName);
                    String deleteImageThree = issueInfo.getIssueImagePathThree() + "/" + dbImageFileNameThree;
                    LogUtil.printLog("data", "image path " + path);
                    deleteOldImageFile(deleteImageThree);

                } else {
                    obj.setIssueImageThreeName(dbImageFileNameThree);
                    obj.setIssueImagePathThree(issueInfo.getIssueImagePathThree());
                }

                if (!issueImageFourName.isEmpty() && !issueImageFourName.equalsIgnoreCase("issueImageFour")) {
                    LogUtil.printLog("data", "enter in issue image two " + issueImageFourName);
                    //    File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), issueImageFourName);
                    LogUtil.printLog("data", "" + imageStorePath);
                    obj.setIssueImagePathFour(imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageFourName, bitmapFour);

                    obj.setIssueImageFourName(issueImageFourName);
                    String deleteImageFour = issueInfo.getIssueImagePathFour() + "/" + dbImageFileNameFour;
                    LogUtil.printLog("data", "image path " + path);
                    deleteOldImageFile(deleteImageFour);

                } else {
                    obj.setIssueImageFourName(dbImageFileNameFour);
                    obj.setIssueImagePathFour(issueInfo.getIssueImagePathFour());
                }

                if (!issueImageFiveName.isEmpty() && !issueImageFiveName.equalsIgnoreCase("issueImageFive")) {
                    LogUtil.printLog("data", "enter in issue image two " + issueImageFiveName);
                    //    File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    String imageStorePath = Util.getImageStorePath(requireActivity(), settingGenCus.getInternalPath(), issueImageFiveName);
                    LogUtil.printLog("data", "" + imageStorePath);
                    obj.setIssueImagePathFive(imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageFiveName, bitmapFive);

                    obj.setIssueImageFiveName(issueImageFiveName);
                    String deleteImageFive = issueInfo.getIssueImagePathFive() + "/" + dbImageFileNameFive;
                    LogUtil.printLog("data", "image path " + path);
                    deleteOldImageFile(deleteImageFive);
                } else {
                    obj.setIssueImageFiveName(dbImageFileNameFive);
                    obj.setIssueImagePathFive(issueInfo.getIssueImagePathFive());
                }

                LocalDatabase.getInstance().editProjectIssueInfo(obj);
                if (NetworkCheck.isInternetAvailable(requireActivity())) {
                    updateProjectApi(obj);
                } else {
                    showSnakeBar(getString(R.string.check_internet_Server));
                }

                EditIssue.issueImageOneName = "";
                EditIssue.issueImageTwoName = "";
                EditIssue.issueImageThreeName = "";
                EditIssue.issueImageFourName = "";
                EditIssue.issueImageFiveName = "";
            }
            return "Issue inserted";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            dismissProgressDialog();
            Util.hideKeyBoard(requireActivity());
            //  Util.showSnackBar(rootLayout, getString(R.string.successfully_inserted));
            Toast.makeText(requireActivity(), "" + getString(R.string.successfully_inserted), Toast.LENGTH_LONG).show();
            if (getFragmentManager() != null) {
                Fragment fragment = getFragmentManager().findFragmentByTag("project_detail");
                if (fragment instanceof ProjectDetailFragment) {
                    ((ProjectDetailFragment) fragment).notifyFr();
                }
            }

            FragmentManager fm = requireActivity().getSupportFragmentManager();
            if (fm != null) {
                List<Fragment> fragments = fm.getFragments();
                for (int i = 0; i < fragments.size() - 1; i++) {
                    Fragment obj = fragments.get(i);

                    if (obj != null) {
                        if (obj instanceof FragmentIssue) {
                            // do something
                            ((FragmentIssue) obj).getIssueInfoListFromDatabase();
                            break;
                        }
                    }
                }
            }
            issueInsert = "yes";
            Util.hideSoftKeyBoard(requireActivity(), getView());
            Util.deleteTempFile(requireActivity());
            if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                requireActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }
    }
}