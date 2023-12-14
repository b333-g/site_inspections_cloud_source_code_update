package com.construction_site_inspection.fragment;


import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.textfield.TextInputLayout;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.appcompat.widget.Toolbar;

import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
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

import com.construction_site_inspection.R;
import com.construction_site_inspection.activity.IssueImageEdit;
import com.construction_site_inspection.adapter.IssueManageTagAdapter;
import com.construction_site_inspection.adapter.IssueProjectTypeAdapter;
import com.construction_site_inspection.adapter.IssueStatusTypeAdapter;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.custom_view.CustomView;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.ManageStatus;
import com.construction_site_inspection.model.ManageTag;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.util.Util;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.app.Activity.RESULT_OK;

public class EditIssue extends BaseFragment {


    @BindView(R.id.root_layoutAddNewIssue)
    LinearLayout rootLayout;

    // @BindView(R.id.imageView_IssueImageOne)


    // @BindView(R.id.imageView_IssueImageTwo)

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

    @BindView(R.id.editText_IssueReference)
    EditText editTextIssueReference;

    public static TextView textViewLableAddnewIssueCreateDate;
    static TextView textViewLableAddnewIssueDueDate;
    static TextView textViewLableAddnewIssueStatus;
    static TextInputLayout inputTypeIssueTitleHint;
    static TextInputLayout inputTypeIssueAssignHint;
    static EditText editTextIssueTitleDefault;
    static EditText editTextIssueDesDefault;
    static AutoCompleteTextView autocompleteTextViewAssignTo;
    public static ImageView imageViewIssueImageOneEdit;
    public static ImageView imageViewIssueImageOneOneEdit;
    public static ImageView imageViewIssueImageTwoEdit;
    public static ImageView imageViewIssueImageThreeEdit;
    public static ImageView imageViewIssueImageFourEdit;
    public static ImageView imageViewIssueImageFiveEdit;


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

//    @BindView(R.id.llImageLabel)
//    LinearLayout llImageLabel;

    public static CustomView customView = null;


    String userImageUrl = "";
    private int REQUEST_CAMERA = 0, SELECT_FILE = 1;
    public static String captureType = "";
    private static final int PERMISSION_REQUEST_CODE = 1;
    private static final int PERMISSION_REQUEST_CODE_33 = 2;
    String selectedtime = "";
    String selectedtimetosend = "";
    String selecteddate = "";
    public Toolbar toolbar;
    public static String issueImageOneName = "issueImageOne";
    public static String issueImageTwoName = "issueImageTwo";
    public static String issueImageThreeName = "issueImageThree";
    public static String issueImageFourName = "issueImageFour";
    public static String issueImageFiveName = "issueImageFive";
    Project projectInfo;
    public static Bitmap bitmapOne;
    public static Bitmap bitmapTwo;
    public static Bitmap bitmapThree;
    public static Bitmap bitmapFour;
    public static Bitmap bitmapFive;
    IssueStatusTypeAdapter issueStatusTypeAdapter;
    String issueType = "";
    String categoryType = "";

    static Uri path;

    List<Project> projectInfoList = new ArrayList<>();
    List<ManageTag> manageTagList = new ArrayList<>();
    IssueProjectTypeAdapter issueProjectTypeAdapter;
    String projectId = "0";
    String projectName = "no_select";
    public static String issueInsert = "no";
    IssueManageTagAdapter issueManageTagAdapter;
    Issue issueInfo;
    Issue issueInfoId;
    static GeneralCustomization settingGenCus;
    View view;
    TextView textViewIssueTitleCount, textViewIssueDesCount;
    public static String EDIT_ISSUE = "edit_issue";
    String dbImageFileNameOne = "";
    String dbImageFileNameTwo = "";
    String dbImageFileNameThree = "";
    String dbImageFileNameFour = "";
    String dbImageFileNameFive = "";
    String issueCategory = "";
    String issueStatus = "";

    TextView textViewCountIssueReferenceNo;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.edit_issue, container, false);

        ButterKnife.bind(this, view);
        //  Util.hideSoftKeyBoard(getActivity(),view);
        // Util.hideSoftKeyBoard(getActivity());
        settingGenCus = new GeneralCustomization();
        settingGenCus = Util.getIssueLable(getActivity());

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


        //-------------------------

        // changeLabelAndValueAcordingToSettings();
        return view;
    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Util.hideKeyBoard(getActivity());

        Bundle bundle = getArguments();
        if (bundle != null) {
            issueInfoId = (Issue) bundle.getSerializable(EDIT_ISSUE);

            try {

                issueInfo = LocalDatabase.getInstance().getIssueByIssueId(issueInfoId.getIssueId());
                if (!(issueInfo == null)) {
                    Log.d("data", "issue id = " + issueInfo.getIssueId()
                            + " project id = " + issueInfo.getProjectId()+ " issueStatus = " + issueInfo.getIssueStatus());
                    showIssueDetail(issueInfo);
                }
            } catch (Exception e) {
            }
        }
        setItemInProjectViseSpinner(spinnerAddIssueProjectVise);
        autocompleteTextViewAssignTo.setThreshold(1);
        setItemInAutoCompleteTextView(autocompleteTextViewAssignTo);
        textViewIssueTitleCount = (TextView) view.findViewById(R.id.textView_CountIssueTitle);
        textViewIssueDesCount = (TextView) view.findViewById(R.id.textView_CountIssueDes);
        textViewCountIssueReferenceNo = (TextView) view.findViewById(R.id.textView_CountIssueReferenceNo);


        descriptionChCount(editTextIssueDescription);
        issueTitleChCount(editTextIssueTitle);
        issueReferenceNoChCount(editTextIssueReference);
        editTextIssueTitle.addTextChangedListener(new MyTextWatcher(editTextIssueTitle));
        autocompleteTextViewAssignTo.addTextChangedListener(new MyTextWatcher(autocompleteTextViewAssignTo));
        editTextIssueDescription.addTextChangedListener(new MyTextWatcher(editTextIssueDescription));
        //requestPermission();
    }


    private void showIssueDetail(Issue issueInfo) {
        issueCategory = issueInfo.getIssueCategory();
        issueStatus = issueInfo.getIssueStatus();
        // Log.d("data","loc"+projectInfo.getProjectLocation());
        // String projectCreationDate= Util.getDate(obj.getLabelDateFormat(),projectInfo.getDate());
        String issueCreationDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), issueInfo.getIssueDateRaised());
        String issueDueDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), issueInfo.getIssueDateFix());

        editTextIssueTitle.setText(issueInfo.getIssueTitle());
        editTextIssueDescription.setText(issueInfo.getIssueDes());
        textViewIssueDateRaised.setText(issueCreationDate);
        textViewIssueDateFix.setText(issueDueDate);
        if(!Util.isEmptyString(issueInfo.getIssueReference())){
            editTextIssueReference.setText(issueInfo.getIssueReference());   //add by megha
        }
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
        Log.d("data", "image path 1 edit issue " + pathOne);

        if (!(issueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne"))) {
            File file = new File(pathOne);
            Bitmap bitmap = getImageFileFromSDCard(file);
            imageViewIssueImageOneEdit.setImageBitmap(bitmap);
           /* Glide.with(getActivity())// Download image from server set into categoryImage view
                    .load(file)
                    .placeholder(R.drawable.no_image)
                    .into(imageViewIssueImageOne);*/


        }

        String pathTwo = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
        Log.d("data", "image path 2 edit issue " + pathTwo);
        if (!(issueInfo.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo"))) {
            File file = new File(pathTwo);

            Bitmap bitmap = getImageFileFromSDCard(file);
            imageViewIssueImageTwoEdit.setImageBitmap(bitmap);
            /*Glide.with(getActivity())// Download image from server set into categoryImage view
                    .load(fileTow)
                    .placeholder(R.drawable.no_image)
                    .into(imageViewIssueImageTwo);*/

        }

        String pathThree = issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName();
        Log.d("data", "image path 2 edit issue " + pathTwo);
        if (!(issueInfo.getIssueImageThreeName().equalsIgnoreCase("issueImageThree"))) {
            File file = new File(pathThree);

            Bitmap bitmap = getImageFileFromSDCard(file);
            imageViewIssueImageThreeEdit.setImageBitmap(bitmap);
            /*Glide.with(getActivity())// Download image from server set into categoryImage view
                    .load(fileTow)
                    .placeholder(R.drawable.no_image)
                    .into(imageViewIssueImageTwo);*/

        }

        String pathFour = issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName();
        Log.d("data", "image path 2 edit issue " + pathTwo);
        if (!(issueInfo.getIssueImageFourName().equalsIgnoreCase("issueImageFour"))) {
            File file = new File(pathFour);

            Bitmap bitmap = getImageFileFromSDCard(file);
            imageViewIssueImageFourEdit.setImageBitmap(bitmap);
            /*Glide.with(getActivity())// Download image from server set into categoryImage view
                    .load(fileTow)
                    .placeholder(R.drawable.no_image)
                    .into(imageViewIssueImageTwo);*/

        }

        String pathFive = issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName();
        Log.d("data", "image path 2 edit issue " + pathTwo);
        if (!(issueInfo.getIssueImageFiveName().equalsIgnoreCase("issueImageFive"))) {
            File file = new File(pathFive);

            Bitmap bitmap = getImageFileFromSDCard(file);
            imageViewIssueImageFiveEdit.setImageBitmap(bitmap);
            /*Glide.with(getActivity())// Download image from server set into categoryImage view
                    .load(fileTow)
                    .placeholder(R.drawable.no_image)
                    .into(imageViewIssueImageTwo);*/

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
                Log.e("count", "" + charCount);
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

                } else {
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }


    private Bitmap getImageFileFromSDCard(File filePath) {
        Bitmap bitmap = null;
        File file = new File(String.valueOf(filePath));
        try {
            FileInputStream fis = new FileInputStream(file);
            bitmap = BitmapFactory.decodeStream(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return bitmap;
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
                Log.e("count", "" + charCount);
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
                } else {
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });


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
                    Log.d("setting", "" + assignTo.getIssueAssignTo());
                    //assignToStr=assignTo.getIssueAssignTo();
                    InputMethodManager in = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                    in.hideSoftInputFromWindow(view.getApplicationWindowToken(), 0);

                }
            });

        }
    }


    private void setItemInProjectViseSpinner(final Spinner spinnerIssueProjectVise) {
        Project obj = new Project();
        obj.setProjectName(getString(R.string.select_project));
        projectInfoList = LocalDatabase.getInstance().getProject();
        projectInfoList.add(0, obj);
        if (projectInfoList != null && !projectInfoList.isEmpty()) {
            issueProjectTypeAdapter = new IssueProjectTypeAdapter(getActivity(),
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
                Log.d("data", "project id " + projectId + " " + projectName);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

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

    public void setItemInIssueCategoryTypeSpinner() {

        ManageTag obj = new ManageTag();
        obj.setName(getString(R.string.cat_other));

        ManageTag objNot = new ManageTag();
        objNot.setName(getString(R.string.notApplicable));
        manageTagList = LocalDatabase.getInstance().getTag();
        manageTagList.add(0, objNot);
        manageTagList.add(manageTagList.size(), obj);
        Log.d("data", "manage tag " + manageTagList.size());

        if (manageTagList != null && !manageTagList.isEmpty()) {
            issueManageTagAdapter = new IssueManageTagAdapter(getActivity(),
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
                Log.d("data", "" + projectId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        if (!issueCategory.equalsIgnoreCase("")) {
            for (int i = 0; i < manageTagList.size(); i++) {
                ManageTag tag = manageTagList.get(i);
                if (tag.getName().toString().equalsIgnoreCase(issueCategory)) {
                    // spinnerState.setSelection(i);
                    //  Log.d("setting","match = "+i+" "+obj.getText().toString()+" == "+state);
                    //position=i;
                    spinnerIssueCategory.setSelection(i);
                    break;
                }
            }
        }

    }

    public void setItemInIssueTypeSpinner() {

        List<ManageStatus> list = new ArrayList<>();
        list = LocalDatabase.getInstance().getStatus();


        issueStatusTypeAdapter = new IssueStatusTypeAdapter(getActivity(),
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
                Log.d("data", "" + issueType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        if (!issueStatus.equalsIgnoreCase("")) {
            for (int i = 0; i < list.size(); i++) {
                ManageStatus obj = list.get(i);
                if (obj.getName().toString().equalsIgnoreCase(issueStatus)) {
                    // spinnerState.setSelection(i);
                    //  Log.d("setting","match = "+i+" "+obj.getText().toString()+" == "+state);
                    //position=i;
                    spinnerIssueStatus.setSelection(i);
                    break;
                }
            }
        }


    }

    public void setImageOnImageView(Bitmap bitmap) {
        Log.d("data", "imgae url " + bitmap.getByteCount());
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


    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        // getActivity().getMenuInflater().inflate(R.menu.menu_add_new_issue, menu);
    }


    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
       /* menu.clear();    //remove all items
        getActivity().getMenuInflater().inflate(R.menu.menu_add_new_issue, menu);
        // Set title bar
        ((MainActivity) getActivity()).setActionBarTitle(getString(R.string.add_new_issue));
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
*/


        try {
            settingGenCus = new GeneralCustomization();
            settingGenCus = Util.getIssueLable(getActivity());
            textViewLableAddnewIssueCreateDate.setEllipsize(TextUtils.TruncateAt.END);
            textViewLableAddnewIssueCreateDate.setSingleLine(true);
            textViewLableAddnewIssueDueDate.setEllipsize(TextUtils.TruncateAt.END);
            textViewLableAddnewIssueDueDate.setSingleLine(true);
       /*textViewLableAddnewIssueCreateDate.setText(settingGenCus.getLabelRasidDate());
       textViewLableAddnewIssueDueDate.setText(settingGenCus.getLabelDueDate());
       inputTypeIssueAssignHint.setHint(settingGenCus.getLabelAssignTo());
       textViewLableAddnewIssueStatus.setText(settingGenCus.getLabelIssueLabel()+" Status");
       textViewAddnewIssueTitle.setText("Edit "+settingGenCus.getLabelIssueLabel());
*/
            textViewLableAddnewIssueCreateDate.setText(getString(R.string.raised_date));
            textViewLableAddnewIssueDueDate.setText(getString(R.string.due_date));
            inputTypeIssueAssignHint.setHint(getString(R.string.Assign_to));
            String addNewIssueStatus = getString(R.string.snag) + " " + getString(R.string.status);
            textViewLableAddnewIssueStatus.setText(addNewIssueStatus);
            String addNewIssueTitle = getString(R.string.edit) + " " + getString(R.string.snag);
            textViewAddnewIssueTitle.setText(addNewIssueTitle);

            String issueCreationDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), issueInfo.getIssueDateRaised());
            String issueDueDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), issueInfo.getIssueDateFix());

            textViewIssueDateRaised.setText(issueCreationDate);
            textViewIssueDateFix.setText(issueDueDate);

            String addImageSingleOrMultiple = settingGenCus.getAddSingleImage();
            if (addImageSingleOrMultiple.equalsIgnoreCase("false")) {
                Log.d("data", "add single image");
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
                Log.d("data", "add multiple image");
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

        }

    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        switch (item.getItemId()) {
            case R.id.menu_add_issue_db:


                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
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


        //Toast.makeText(getActivity(), "Thank You!", Toast.LENGTH_SHORT).show();
        String title = editTextIssueTitle.getText().toString().trim();
        String issueTitle = title.replaceAll("/", "");
        String issueAssignTo = autocompleteTextViewAssignTo.getText().toString();
        String issueStatus = issueType;
        String issueCategory = categoryType;
        //  String issueDateRaised=issueInfo.getIssueDateRaised();
        //  String issueDateFix=issueInfo.getIssueDateFix();
        String issueDis = editTextIssueDescription.getText().toString().trim();
        String issueDateRaised = textViewIssueDateRaised.getText().toString();
        String issueDateRaisedDMYFormat = Util.convertDateDDMMYY(settingGenCus.getLabelDateFormat(), issueDateRaised);
        String issueDateFix = textViewIssueDateFix.getText().toString().trim();
        String issueDateFixDMYFormat = Util.convertDateDDMMYY(settingGenCus.getLabelDateFormat(), issueDateFix);
        String issueReferenceNumber = editTextIssueReference.getText().toString().trim();
        new InsertIssueInfoTask().execute("edit_issue", issueTitle, issueAssignTo, issueStatus, issueCategory, issueDateRaisedDMYFormat, issueDateFixDMYFormat, issueDis, issueReferenceNumber);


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
                    Log.d("data", "raisd");
                    setIssueRaisedDate("create");
                    break;

                case R.id.editText_IssueDateFix:
                    Log.d("data", "rix");
                    setIssueRaisedDate("fix");
                    break;

                case R.id.imageView_CaptureIssueOneImgeByGallery:
                    captureType = "CaptureIssueOneByGallery";
                    Util.hideSoftKeyBoard(getActivity(), view);

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();
                    } else {
                        loadProjectImage();
                    }
                    break;


                case R.id.imageView_CaptureIssueTwoImageByGallery:
                    //Util.hideSoftKeyBoard(getActivity(),view);

                    captureType = "CaptureIssueTwoByGallery";
                    if (!issueImageOneName.equalsIgnoreCase("issueImageOne") || !dbImageFileNameOne.equalsIgnoreCase("issueImageOne")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }

                    } else {
                        Toast.makeText(getActivity(), R.string.first, Toast.LENGTH_SHORT).show();

                    }

                    break;

                case R.id.imageView_CaptureIssueThreeImgeByGallery:
                    //Util.hideSoftKeyBoard(getActivity(),view);

                    captureType = "CaptureIssueThreeByGallery";
                    if (!issueImageTwoName.equalsIgnoreCase("issueImageTwo") || !dbImageFileNameTwo.equalsIgnoreCase("issueImageTwo")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }

                    } else {
                        Toast.makeText(getActivity(), R.string.second, Toast.LENGTH_SHORT).show();

                    }

                    break;

                case R.id.imageView_CaptureIssueFourImgeByGallery:
                    //Util.hideSoftKeyBoard(getActivity(),view);

                    captureType = "CaptureIssueFourByGallery";
                    if (!issueImageThreeName.equalsIgnoreCase("issueImageThree") || !dbImageFileNameThree.equalsIgnoreCase("issueImageThree")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }

                    } else {
                        Toast.makeText(getActivity(), R.string.third, Toast.LENGTH_SHORT).show();

                    }

                    break;

                case R.id.imageView_CaptureIssueFiveImgeByGallery:
                    //Util.hideSoftKeyBoard(getActivity(),view);

                    captureType = "CaptureIssueFiveByGallery";
                    if (!issueImageFourName.equalsIgnoreCase("issueImageFour") || !dbImageFileNameFour.equalsIgnoreCase("issueImageFour")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }

                    } else {
                        Toast.makeText(getActivity(), R.string.fourth, Toast.LENGTH_SHORT).show();

                    }

                    break;

                case R.id.imageView_CaptureIssueOneImgeByCamera:
                    // Util.hideSoftKeyBoard(getActivity(),view);

                    captureType = "CaptureIssueOneByCamera";
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();
                    } else {
                        loadProjectImage();
                    }
                    break;


                case R.id.imageView_CaptureIssueTwoImageByCamera:
                    // Util.hideKeyBoard(getActivity());
                    captureType = "CaptureIssueTwoByCamera";

                    if (!issueImageOneName.equalsIgnoreCase("issueImageOne") || !dbImageFileNameOne.equalsIgnoreCase("issueImageOne")) {

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(getActivity(), R.string.first, Toast.LENGTH_SHORT).show();

                    }
                    break;

                case R.id.imageView_CaptureIssueThreeImgeByCamera:
                    // Util.hideKeyBoard(getActivity());
                    captureType = "CaptureIssueThreeByCamera";

                    if (!issueImageTwoName.equalsIgnoreCase("issueImageTwo") || !dbImageFileNameTwo.equalsIgnoreCase("issueImageTwo")) {

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(getActivity(), R.string.second, Toast.LENGTH_SHORT).show();

                    }
                    break;

                case R.id.imageView_CaptureIssueFourImgeByCamera:
                    // Util.hideKeyBoard(getActivity());
                    captureType = "CaptureIssueFourByCamera";

                    if (!issueImageThreeName.equalsIgnoreCase("issueImageThree") || !dbImageFileNameThree.equalsIgnoreCase("issueImageThree")) {

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(getActivity(), R.string.third, Toast.LENGTH_SHORT).show();

                    }
                    break;

                case R.id.imageView_CaptureIssueFiveImgeByCamera:
                    // Util.hideKeyBoard(getActivity());
                    captureType = "CaptureIssueFiveByCamera";

                    if (!issueImageFourName.equalsIgnoreCase("issueImageFour") || !dbImageFileNameFour.equalsIgnoreCase("issueImageFour")) {

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }
                    } else {
                        Toast.makeText(getActivity(), R.string.fourth, Toast.LENGTH_SHORT).show();

                    }
                    break;

                case R.id.ll_AddNewIssueDb:
                    // Util.hideSoftKeyBoard(getActivity(),view);
                    submitForm();
                    break;


                case R.id.ll_BackAddNewIssue:
                    //  Util.hideSoftKeyBoard(getActivity(),view);
                    if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        getActivity().getSupportFragmentManager().popBackStackImmediate();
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
                    Log.d("data", "EditIssueOneImage");
                    captureType = "NoCaptureType";
                    if (dbImageFileNameOne.equalsIgnoreCase("issueImageOne") && issueImageOneName.equalsIgnoreCase("issueImageOne")) {
                        Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

                    } else {
                        Intent myIntent = new Intent(getActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image1");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameOne);
                        String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), dbImageFileNameOne);
                        myIntent.putExtra("filePath", imageStorePath);

                        getActivity().startActivity(myIntent);
                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

                    }
                    break;


                case R.id.imageView_EditIssueTwoImage:
                    Log.d("data", "EditIssueTwoImage");
                    captureType = "NoCaptureType";
                    Log.d("data", "EditIssueTwoImage" + dbImageFileNameTwo + " " + issueImageTwoName);
                    if (dbImageFileNameTwo.equalsIgnoreCase("issueImageTwo") && issueImageTwoName.equalsIgnoreCase("issueImageTwo")) {
                        Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

                    } else {
                        Intent myIntent = new Intent(getActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image2");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameTwo);
                        String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), dbImageFileNameTwo);
                        myIntent.putExtra("filePath", imageStorePath);

                        getActivity().startActivity(myIntent);
                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

                    }
                    break;

                case R.id.imageView_EditIssueThreeImage:
                    Log.d("data", "EditIssueTwoImage");
                    captureType = "NoCaptureType";
                    Log.d("data", "EditIssueTwoImage" + dbImageFileNameTwo + " " + issueImageTwoName);
                    if (dbImageFileNameThree.equalsIgnoreCase("issueImageThree") && issueImageThreeName.equalsIgnoreCase("issueImageThree")) {
                        Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

                    } else {
                        Intent myIntent = new Intent(getActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image3");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameThree);
                        String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), dbImageFileNameThree);
                        myIntent.putExtra("filePath", imageStorePath);

                        getActivity().startActivity(myIntent);
                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

                    }
                    break;

                case R.id.imageView_EditIssueFourImage:
                    Log.d("data", "EditIssueTwoImage");
                    captureType = "NoCaptureType";
                    Log.d("data", "EditIssueTwoImage" + dbImageFileNameTwo + " " + issueImageTwoName);
                    if (dbImageFileNameFour.equalsIgnoreCase("issueImageFour") && issueImageFourName.equalsIgnoreCase("issueImageFour")) {
                        Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

                    } else {
                        Intent myIntent = new Intent(getActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image4");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameFour);
                        String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), dbImageFileNameFour);
                        myIntent.putExtra("filePath", imageStorePath);

                        getActivity().startActivity(myIntent);
                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

                    }
                    break;

                case R.id.imageView_EditIssueFiveImage:
                    Log.d("data", "EditIssueTwoImage");
                    captureType = "NoCaptureType";
                    Log.d("data", "EditIssueTwoImage" + dbImageFileNameTwo + " " + issueImageTwoName);
                    if (dbImageFileNameFive.equalsIgnoreCase("issueImageFive") && issueImageFiveName.equalsIgnoreCase("issueImageFive")) {
                        Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

                    } else {
                        Intent myIntent = new Intent(getActivity(), IssueImageEdit.class);
                        myIntent.putExtra("from", "EditIssueDetail");
                        myIntent.putExtra("image", "image5");
                        myIntent.putExtra("edit", "yes");
                        myIntent.putExtra("image_path", "no_image_path");
                        myIntent.putExtra("name", dbImageFileNameFive);
                        String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), dbImageFileNameFive);
                        myIntent.putExtra("filePath", imageStorePath);

                        getActivity().startActivity(myIntent);
                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

                    }
                    break;


            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteIssueImage1() {
        Log.d("data", "deleteIssueImage1 " + dbImageFileNameOne);

        if (!dbImageFileNameOne.isEmpty() && !dbImageFileNameOne.equalsIgnoreCase("issueImageOne")) {

            Issue obj = new Issue();
            obj.setIssueId(issueInfo.getIssueId());
            obj.setIssueImageOneName("issueImageOne");
            LocalDatabase.getInstance().deleteIssueOneImage(obj);
            imageViewIssueImageOneEdit.setImageResource(R.drawable.no_image);
            String deleteImageOne = issueInfo.getIssueImagePathOne() + "/" + dbImageFileNameOne;
            Log.d("data", "image path " + path);
            deleteOldImageFile(deleteImageOne);
            dbImageFileNameOne = "issueImageOne";
            issueImageOneName = "issueImageOne";
        } else {

            if (!issueImageOneName.equalsIgnoreCase("issueImageOne")) {
                Log.d("data", "delete local image" + issueImageOneName);
                imageViewIssueImageOneEdit.setImageResource(R.drawable.no_image);
                issueImageOneName = "issueImageOne";
            } else {
                Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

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
            Log.d("data", "image path " + path);
            deleteOldImageFile(deleteImageTwo);
            dbImageFileNameTwo = "issueImageTwo";
            issueImageTwoName = "issueImageTwo";
        } else {

            if (!issueImageTwoName.equalsIgnoreCase("issueImageTwo")) {
                Log.d("data", "delete local image" + issueImageOneName);
                imageViewIssueImageTwoEdit.setImageResource(R.drawable.no_image);
                issueImageTwoName = "issueImageTwo";
            } else {
                Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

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
            Log.d("data", "image path " + path);
            deleteOldImageFile(deleteImageThree);
            dbImageFileNameThree = "issueImageThree";
            issueImageThreeName = "issueImageThree";
        } else {

            if (!issueImageThreeName.equalsIgnoreCase("issueImageThree")) {
                Log.d("data", "delete local image" + issueImageThreeName);
                imageViewIssueImageThreeEdit.setImageResource(R.drawable.no_image);
                issueImageThreeName = "issueImageThree";
            } else {
                Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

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
            Log.d("data", "image path " + path);
            deleteOldImageFile(deleteImageFour);
            dbImageFileNameFour = "issueImageFour";
            issueImageFourName = "issueImageFour";
        } else {

            if (!issueImageFourName.equalsIgnoreCase("issueImageFour")) {
                Log.d("data", "delete local image" + issueImageFourName);
                imageViewIssueImageFourEdit.setImageResource(R.drawable.no_image);
                issueImageFourName = "issueImageFour";
            } else {
                Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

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
            Log.d("data", "image path " + path);
            deleteOldImageFile(deleteImageFive);
            dbImageFileNameFive = "issueImageFive";
            issueImageFiveName = "issueImageFive";
        } else {

            if (!issueImageFiveName.equalsIgnoreCase("issueImageFive")) {
                Log.d("data", "delete local image" + issueImageFiveName);
                imageViewIssueImageFiveEdit.setImageResource(R.drawable.no_image);
                issueImageFiveName = "issueImageFive";
            } else {
                Toast.makeText(getActivity(), getString(R.string.no_image_available), Toast.LENGTH_SHORT).show();

            }
        }
    }

    //Run time permission
    // is a public method that is used to request permissions. We can ask for multiple permissions by passing a string array of permissions.
   /* private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (getActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || getActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || getActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]
                                {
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
        switch (requestCode) {
            case PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 &&

                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[2] == PackageManager.PERMISSION_GRANTED) {
                    loadProjectImage();

                } else {
                }
                break;
        }
    }
*/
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
                    loadProjectImage();
                }

            } catch (Exception e) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivityForResult(intent, 2296);
                e.printStackTrace();
            }
        } else*/
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions((Activity) getContext(), new String[]
                                {
                                        Manifest.permission.CAMERA,
                                        Manifest.permission.READ_MEDIA_IMAGES,
                                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        Manifest.permission.READ_EXTERNAL_STORAGE,
                                },
                        PERMISSION_REQUEST_CODE_33);
            //    loadProjectImage();

            } else {
                loadProjectImage();
            }

        } else {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (getActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        || getActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                        || getActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                    requestPermissions(new String[]
                                    {
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                            Manifest.permission.READ_EXTERNAL_STORAGE,
                                    },
                            PERMISSION_REQUEST_CODE);


                    // loadProjectImage();
                } else {
                    loadProjectImage();
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        switch (requestCode) {
            case PERMISSION_REQUEST_CODE_33:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[2] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[3] == PackageManager.PERMISSION_GRANTED) {
                    loadProjectImage();

                } else {
                }
                break;
            case PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[2] == PackageManager.PERMISSION_GRANTED) {
                    loadProjectImage();

                } else {
                }
                break;
            case 2296:
                requestPermission();
                break;
        }
    }

    private void loadProjectImage() {
        if (captureType.equals("CaptureIssueOneByGallery")) {
            galleryIntent();
        }

        if (captureType.equals("CaptureIssueOneOneByGallery")) {
            galleryIntent();
        }

        if (captureType.equals("CaptureIssueTwoByGallery")) {
            galleryIntent();
        }

        if (captureType.equals("CaptureIssueThreeByGallery")) {
            galleryIntent();
        }

        if (captureType.equals("CaptureIssueFourByGallery")) {
            galleryIntent();
        }

        if (captureType.equals("CaptureIssueFiveByGallery")) {
            galleryIntent();
        }


        if (captureType.equals("CaptureIssueOneByCamera")) {
            cameraIntent();
        }

        if (captureType.equals("CaptureIssueOneOneByCamera")) {
            cameraIntent();
        }

        if (captureType.equals("CaptureIssueTwoByCamera")) {
            cameraIntent();
        }

        if (captureType.equals("CaptureIssueThreeByCamera")) {
            cameraIntent();
        }

        if (captureType.equals("CaptureIssueFourByCamera")) {
            cameraIntent();
        }

        if (captureType.equals("CaptureIssueFiveByCamera")) {
            cameraIntent();
        }

    }

    private void galleryIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, getString(R.string.select_file)), SELECT_FILE);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void cameraIntent() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        path = Util.getOutputPhotoFile(getActivity());//Uri.fromFile(getOutputPhotoFile());
        intent.putExtra(MediaStore.EXTRA_OUTPUT, path);
        startActivityForResult(intent, REQUEST_CAMERA);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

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
                bitMap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), data.getData());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }*/
        path = data.getData();
        Intent myIntent = new Intent(getActivity(), IssueImageEdit.class);
        myIntent.putExtra("image_path", path.toString());
        myIntent.putExtra("from", "EditIssueDetail");
        getActivity().startActivity(myIntent);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        // showIssueImageEditDialog();
        // CropImage.activity(path).start(getContext(), this);
        // showImagePreview(bitMap);
    }


    private void onCaptureImageResult(Intent data) {
        Intent myIntent = new Intent(getActivity(), IssueImageEdit.class);
        myIntent.putExtra("image_path", path.toString());
        myIntent.putExtra("from", "EditIssueDetail");
        startActivity(myIntent);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);


        // showIssueImageEditDialog();
        // CropImage.activity(path).start(getContext(), this);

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
            getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }


    private void setIssueRaisedDate(final String dateType) {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance(new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
                String selectedtime = dayOfMonth + "-" + (monthOfYear + 1) + "-" + year;
                selectedtimetosend = selectedtime;
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, monthOfYear, dayOfMonth);
                // selecteddate = dayOfMonth + "-" + (monthOfYear + 1) + "-" + year;
                String date = Util.changeDatePickerDateFormat(calendar.getTime(), settingGenCus.getLabelDateFormat());

                if (dateType.equals("create")) {
                    issueInfo.setIssueDateRaised(selectedtime);
                    textViewIssueDateRaised.setText(date);
                }
                if (dateType.equals("fix")) {
                    issueInfo.setIssueDateFix(selectedtime);
                    textViewIssueDateFix.setText(date);
                }


            }
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        // dpd.setMaxDate(now);
        try {
            final Activity activity = (Activity) getContext();
            dpd.show(activity.getFragmentManager(), "Datepickerdialog");

        } catch (Exception e) {
            Toast.makeText(getContext(), "" + e.toString(), Toast.LENGTH_LONG).show();
        }
    }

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
                obj.setIssueReference(params[8]);
                // obj.setIssueImageOneName(issueImageOneName);
                // obj.setIssueImageTwoName(issueImageTwoName);
                obj.setProjectId(Integer.parseInt(projectId));
                obj.setProjectName(projectName);
                obj.setIssueId(issueInfo.getIssueId());

                Log.d("data", "issueImageOneName = " + issueImageOneName);
                Log.d("data", "issueImageTwoName = " + issueImageTwoName);

                if (!issueImageOneName.isEmpty() && !issueImageOneName.equalsIgnoreCase("issueImageOne")) {
                    //   File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    // Get image storage path
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageOneName);
                    Log.d("data", "" + imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    obj.setIssueImagePathOne(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageOne(dir);
                    } else {
                        storeImageOne(dir);
                    }
                    obj.setIssueImageOneName(issueImageOneName);

                    String deleteImageOne = issueInfo.getIssueImagePathOne() + "/" + dbImageFileNameOne;
                    Log.d("data", "image path " + path);
                    deleteOldImageFile(deleteImageOne);
                } else {
                    obj.setIssueImageOneName(dbImageFileNameOne);
                    obj.setIssueImagePathOne(issueInfo.getIssueImagePathOne());

                }


                if (!issueImageTwoName.isEmpty() && !issueImageTwoName.equalsIgnoreCase("issueImageTwo")) {
                    Log.d("data", "enter in issue image two " + issueImageTwoName);
                    //    File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageTwoName);
                    Log.d("data", "" + imageStorePath);
                    obj.setIssueImagePathTwo(imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageTwo(dir);
                    } else {
                        storeImageTwo(dir);
                    }

                    obj.setIssueImageTwoName(issueImageTwoName);
                    String deleteImageTwo = issueInfo.getIssueImagePathTwo() + "/" + dbImageFileNameTwo;
                    Log.d("data", "image path " + path);
                    deleteOldImageFile(deleteImageTwo);

                } else {
                    obj.setIssueImageTwoName(dbImageFileNameTwo);
                    obj.setIssueImagePathTwo(issueInfo.getIssueImagePathTwo());
                }

                if (!issueImageThreeName.isEmpty() && !issueImageThreeName.equalsIgnoreCase("issueImageThree")) {
                    Log.d("data", "enter in issue image two " + issueImageThreeName);
                    //    File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageThreeName);
                    Log.d("data", "" + imageStorePath);
                    obj.setIssueImagePathThree(imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageThree(dir);
                    } else {
                        storeImageThree(dir);
                    }

                    obj.setIssueImageThreeName(issueImageThreeName);
                    String deleteImageThree = issueInfo.getIssueImagePathThree() + "/" + dbImageFileNameThree;
                    Log.d("data", "image path " + path);
                    deleteOldImageFile(deleteImageThree);

                } else {
                    obj.setIssueImageThreeName(dbImageFileNameThree);
                    obj.setIssueImagePathThree(issueInfo.getIssueImagePathThree());
                }

                if (!issueImageFourName.isEmpty() && !issueImageFourName.equalsIgnoreCase("issueImageFour")) {
                    Log.d("data", "enter in issue image two " + issueImageFourName);
                    //    File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageFourName);
                    Log.d("data", "" + imageStorePath);
                    obj.setIssueImagePathFour(imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageFour(dir);
                    } else {
                        storeImageFour(dir);
                    }

                    obj.setIssueImageFourName(issueImageFourName);
                    String deleteImageFour = issueInfo.getIssueImagePathFour() + "/" + dbImageFileNameFour;
                    Log.d("data", "image path " + path);
                    deleteOldImageFile(deleteImageFour);

                } else {
                    obj.setIssueImageFourName(dbImageFileNameFour);
                    obj.setIssueImagePathFour(issueInfo.getIssueImagePathFour());
                }

                if (!issueImageFiveName.isEmpty() && !issueImageFiveName.equalsIgnoreCase("issueImageFive")) {
                    Log.d("data", "enter in issue image two " + issueImageFiveName);
                    //    File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageFiveName);
                    Log.d("data", "" + imageStorePath);
                    obj.setIssueImagePathFive(imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageFive(dir);
                    } else {
                        storeImageFive(dir);
                    }

                    obj.setIssueImageFiveName(issueImageFiveName);
                    String deleteImageFive = issueInfo.getIssueImagePathFive() + "/" + dbImageFileNameFive;
                    Log.d("data", "image path " + path);
                    deleteOldImageFile(deleteImageFive);

                } else {
                    obj.setIssueImageFiveName(dbImageFileNameFive);
                    obj.setIssueImagePathFive(issueInfo.getIssueImagePathFive());
                }


                LocalDatabase.getInstance().editProjectIssueInfo(obj);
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
            Util.hideKeyBoard(getActivity());
            //  Util.showSnackBar(rootLayout, getString(R.string.successfully_inserted));
            Toast.makeText(getActivity(), "" + getString(R.string.successfully_inserted), Toast.LENGTH_LONG).show();
            Fragment fragment = getFragmentManager().findFragmentByTag("project_detail");
            if (fragment instanceof ProjectDetailFragment) {
                ((ProjectDetailFragment) fragment).notifyFr("hello");
            }
            FragmentManager fm = getActivity().getSupportFragmentManager();
            if (fm != null) {
                List<Fragment> fragments = fm.getFragments();
                for (int i = 0; i < fragments.size() - 1; i++) {
                    Fragment obj = fragments.get(i);

                    if (obj != null) {
                        // found the current fragment
                        // if you want to check for specific fragment class
                        if (obj instanceof FragmentIssue) {
                            // do something
                            ((FragmentIssue) obj).getIssueInfoListFromDatabase();

                            break;
                        }

                    }
                }
            }
            issueInsert = "yes";
            Util.hideSoftKeyBoard(getActivity(), getView());
            deleteTempFile();
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }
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


    private void deleteTempFile() {
        String tempUri = Util.getTempUri(getActivity());
        try {
            File dir = new File(tempUri);
            if (dir.isDirectory()) {
                String[] children = dir.list();
                for (int i = 0; i < children.length; i++) {
                    new File(dir, children[i]).delete();
                }
            }
        } catch (Exception e) {

        }
    }


    private void storeImageOne(File dir) {
        Bitmap bitMap = null;
        OutputStream output;
        // Create a name for the saved image
        File file = new File(dir, issueImageOneName);
        try {
            float MAX_IMAGE_SIZE = 800;
            output = new FileOutputStream(file);
            if (bitmapOne.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapOne, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapOne.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }
            output.flush();
            output.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }


    private void storeImageTwo(File dir) {
        Bitmap bitMap = null;
        OutputStream output;
        // Create a name for the saved image
        File file = new File(dir, issueImageTwoName);
        try {
            float MAX_IMAGE_SIZE = 800;
            output = new FileOutputStream(file);
            if (bitmapTwo.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapTwo, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapTwo.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }
            output.flush();
            output.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    private void storeImageThree(File dir) {
        Bitmap bitMap = null;
        OutputStream output;
        // Create a name for the saved image
        File file = new File(dir, issueImageThreeName);
        try {
            float MAX_IMAGE_SIZE = 800;
            output = new FileOutputStream(file);
            if (bitmapThree.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapThree, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapThree.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }
            output.flush();
            output.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    private void storeImageFour(File dir) {
        Bitmap bitMap = null;
        OutputStream output;
        // Create a name for the saved image
        File file = new File(dir, issueImageFourName);
        try {
            float MAX_IMAGE_SIZE = 800;
            output = new FileOutputStream(file);
            if (bitmapFour.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapFour, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapFour.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }
            output.flush();
            output.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    private void storeImageFive(File dir) {
        Bitmap bitMap = null;
        OutputStream output;
        // Create a name for the saved image
        File file = new File(dir, issueImageFiveName);
        try {
            float MAX_IMAGE_SIZE = 800;
            output = new FileOutputStream(file);
            if (bitmapFive.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapFive, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapFive.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }
            output.flush();
            output.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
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

    //add by megha
    private void issueReferenceNoChCount(final EditText editTextIssueTitle) {

        editTextIssueReference.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constant.charCountRefrenceNumber)});
        editTextIssueReference.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = editTextIssueReference.length();
                String charCount = String.valueOf(length);
                Log.e("count", "" + charCount);
                textViewCountIssueReferenceNo.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    editTextIssueTitle.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    editTextIssueTitle.setGravity(Gravity.LEFT);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCountRefrenceNumber) {
                    textViewCountIssueReferenceNo.setTextColor(Color.parseColor("#FF0000"));
                } else {
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

}
