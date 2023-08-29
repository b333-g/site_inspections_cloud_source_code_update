package com.construction_site_inspection.fragment;


import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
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
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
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
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.app.Activity.RESULT_OK;

public class AddNewIssueFragment extends BaseFragment {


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

    @BindView(R.id.horizontalMultipleImage)
    HorizontalScrollView horizontalMultipleImage;

    @BindView(R.id.llIssue_image1)
    LinearLayout llIssueImage1;

    @BindView(R.id.llIssue_image2)
    LinearLayout llIssueImage2;

    @BindView(R.id.imageView_CaptureIssueOneImgeByGallery)
    LinearLayout imageViewCaptureIssueOneByGallery;

    @BindView(R.id.imageView_CaptureIssueTwoImageByGallery)
    LinearLayout imageViewCaptureIssueTwoByGallery;

    @BindView(R.id.imageView_CaptureIssueOneImgeByCamera)
    LinearLayout imageViewCaptureIssueOneByCamera;

    @BindView(R.id.imageView_CaptureIssueTwoImageByCamera)
    LinearLayout imageViewCaptureIssueTwoByCamera;

    @BindView(R.id.imageView_ZoomIssueOneImage)
    LinearLayout imageViewZoomIssueOneImage;

    @BindView(R.id.imageView_ZoomIssueTwoImage)
    LinearLayout imageViewZoomIssueTwoImage;

    @BindView(R.id.imageView_EditIssueOneImage)
    LinearLayout imageViewEditIssueOneImage;

    @BindView(R.id.imageView_EditIssueTwoImage)
    LinearLayout imageViewEditIssueTwoImage;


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

    public static TextView textViewLableAddnewIssueCreateDate;
    public static TextView textViewLableAddnewIssueDueDate;
    public static TextView textViewLableAddnewIssueStatus;
    public static TextInputLayout inputTypeIssueTitleHint;
    public static TextInputLayout inputTypeIssueAssignHint;
    public static EditText editTextIssueTitleDefault;
    public static EditText editTextIssueDesDefault;
    public static AutoCompleteTextView autocompleteTextViewAssignTo;
    public static ImageView imageViewIssueImageOne;
    public static ImageView imageViewIssueImageTwo;
    public static ImageView imageViewIssueImageThree;
    public static ImageView imageViewIssueImageFour;
    public static ImageView imageViewIssueImageFive;


    @BindView(R.id.inputType_IssueAssignTo)
    TextInputLayout inputTypeIssueAssignTo;

    @BindView(R.id.inputTypeIssueDes)
    TextInputLayout inputTypeIssueDes;

    @BindView(R.id.errorIssueName)
    TextView errorIssueName;

    @BindView(R.id.errorIssueAssignTo)
    TextView errorIssueAssignTo;

    @BindView(R.id.textViewLabelPhoto1)
    TextView textViewLabelPhoto1;

    @BindView(R.id.textViewLabelPhoto2)
    TextView textViewLabelPhoto2;


    @BindView(R.id.errorIssueDis)
    TextView errorIssueDes;

    @BindView(R.id.ll_AddNewIssueProjectVise)
    LinearLayout addIssueProjectVise;

    @BindView(R.id.ll_AddNewIssueDb)
    LinearLayout llAddNewIssueDb;

    @BindView(R.id.ll_BackAddNewIssue)
    LinearLayout llBackAddNewIssue;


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
    public static String ADD_NEW_ISSUE = "ADD_NEW_ISSUE";
    Project projectInfo;
    public static Bitmap bitmapOne;
    public static Bitmap bitmapTwo;
    public static Bitmap bitmapThree;
    public static Bitmap bitmapFour;
    public static Bitmap bitmapFive;
    IssueStatusTypeAdapter issueStatusTypeAdapter;
    String issueType = "";
    String categoryType = "";
    String sig = "imagename_empty";
    static Uri path;
    Uri tempUriCameraImage;
    Bitmap bitmap;
    List<Project> projectInfoList = new ArrayList<>();
    List<ManageTag> manageTagList = new ArrayList<>();
    IssueProjectTypeAdapter issueProjectTypeAdapter;
    String projectId = "0";
    String projectName = "no_select";
    public static String issueInsert = "no";
    IssueManageTagAdapter issueManageTagAdapter;
    public static String zoom = "";

    static GeneralCustomization settingGenCus;
    View view;
    TextView textViewIssueTitleCount, textViewIssueDesCount;
    TextView textViewCountIssueReferenceNo;

    @Nullable
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Util.hideSoftKeyBoard(getActivity());
    }


    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.add_new_issue, container, false);
        // Util.hideSoftKeyBoard(getActivity(),view);
        ButterKnife.bind(this, view);
        settingGenCus = new GeneralCustomization();
        settingGenCus = Util.getIssueLable(getActivity());

        imageViewIssueImageOne = view.findViewById(R.id.imageView_IssueImageOne);
        imageViewIssueImageTwo = view.findViewById(R.id.imageView_IssueImageTwo);
        imageViewIssueImageThree = view.findViewById(R.id.imageView_IssueImageThree);
        imageViewIssueImageFour = view.findViewById(R.id.imageView_IssueImageFour);
        imageViewIssueImageFive = view.findViewById(R.id.imageView_IssueImageFive);

        // Setting change label
        textViewLableAddnewIssueCreateDate = view.findViewById(R.id.textViewLableAddnewIssueCreateDate);
        textViewLableAddnewIssueDueDate = view.findViewById(R.id.textViewLableAddnewIssueDueDate);
        textViewLableAddnewIssueStatus = view.findViewById(R.id.textViewLabelAddNewIssueStatus);
        textViewLableAddnewIssueStatus = view.findViewById(R.id.textViewLabelAddNewIssueStatus);
        inputTypeIssueTitleHint = view.findViewById(R.id.inputType_IssueTitle);
        inputTypeIssueAssignHint = view.findViewById(R.id.inputType_IssueAssignTo);
        editTextIssueTitleDefault = view.findViewById(R.id.editText_IssueTitle);
        editTextIssueDesDefault = view.findViewById(R.id.editText_IssueDescription);
        autocompleteTextViewAssignTo = view.findViewById(R.id.autocompleteTextViewAssignTo);

        /*textViewLableAddnewIssueCreateDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLableAddnewIssueCreateDate.setSingleLine(true);

        textViewLableAddnewIssueDueDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLableAddnewIssueDueDate.setSingleLine(true);

        textViewLableAddnewIssueCreateDate.setText(settingGenCus.getLabelRasidDate());
        textViewLableAddnewIssueDueDate.setText(settingGenCus.getLabelDueDate());

        inputTypeIssueTitleHint.setHint(settingGenCus.getLabelIssueLabel()+" title");
        inputTypeIssueAssignHint.setHint(settingGenCus.getLabelAssignTo());
        textViewLableAddnewIssueStatus.setText(settingGenCus.getLabelIssueLabel()+" Status");

        editTextIssueTitleDefault.setText(settingGenCus.getDefaultIssueTitle());
        editTextIssueDesDefault.setText(settingGenCus.getDefaultDescription());
        textViewAddnewIssueTitle.setText("Add new "+settingGenCus.getLabelIssueLabel());

        autocompleteTextViewAssignTo.setText(settingGenCus.getDefaultAssignTo());*/
        //-------------------------

        // changeLabelAndValueAcordingToSettings();

        return view;
    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        Bundle bundle = getArguments();
        String from = "";
        if (bundle != null) {
            from = bundle.getString("from");

            if (from.equals("FragmentIssue")) {
                Log.d("data", "from" + from);
                addIssueProjectVise.setVisibility(View.VISIBLE);
            }
            if (from.equals("ProjectDetailFragment")) {
                addIssueProjectVise.setVisibility(View.VISIBLE);
                projectInfo = (Project) bundle.getSerializable(ADD_NEW_ISSUE);
                Log.d("data", "from" + from);
            }
        }
        setItemInProjectViseSpinner(spinnerAddIssueProjectVise, from);
        setItemInIssueTypeSpinner();
        setItemInIssueCategoryTypeSpinner();

        String issueCreationDate = Util.getCurrentDate(settingGenCus.getLabelDateFormat());
        textViewIssueDateRaised.setText(issueCreationDate);
        String issueFixDate = Util.getDateAfterCurrentDate(settingGenCus.getLabelDateFormat());
        textViewIssueDateFix.setText(issueFixDate);
        textViewIssueTitleCount = (TextView) view.findViewById(R.id.textView_CountIssueTitle);
        textViewIssueDesCount = (TextView) view.findViewById(R.id.textView_CountIssueDes);
        textViewCountIssueReferenceNo = (TextView) view.findViewById(R.id.textView_CountIssueReferenceNo);

        descriptionChCount(editTextIssueDesDefault);
        issueTitleChCount(editTextIssueTitleDefault);
        issueReferenceNoChCount(editTextIssueReference);
        editTextIssueTitleDefault.addTextChangedListener(new MyTextWatcher(editTextIssueTitleDefault));
        // editTextIssueAssignTo.addTextChangedListener(new MyTextWatcher(editTextIssueAssignTo));
        editTextIssueDesDefault.addTextChangedListener(new MyTextWatcher(editTextIssueDesDefault));
        autocompleteTextViewAssignTo.setThreshold(1);
        setItemInAutoCompleteTextView(autocompleteTextViewAssignTo);
        //requestPermission();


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


    private void setItemInProjectViseSpinner(final Spinner spinnerIssueProjectVise, String from) {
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

                projectInfo = projectInfoList.get(i);
                projectName = projectInfo.getProjectName();
                projectId = String.valueOf(projectInfo.getProjectId());
                Log.d("data", "" + projectId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        if (from.equalsIgnoreCase("ProjectDetailFragment")) {
            for (int i = 0; i < projectInfoList.size(); i++) {
                Project project = projectInfoList.get(i);
                if (project.getProjectName().toString().equalsIgnoreCase(projectInfo.getProjectName())) {
                    spinnerIssueProjectVise.setSelection(i);
                    break;
                }
            }
        }


        if (from.equalsIgnoreCase("FragmentIssue")) {
            if (projectInfoList.size() == 1) {
                spinnerIssueProjectVise.setEnabled(false);
                spinnerIssueProjectVise.setClickable(false);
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
    }


    public void updateItemInIssueCategoryTypeSpinner() {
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
        issueManageTagAdapter.notifyDataSetChanged();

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
    }

    public void updateItemInIssueTypeSpinner() {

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
                    validateIssueAssignTo();
                    break;

                case R.id.editText_IssueDescription:
                    validateIssueDes();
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
        try {

            Log.d("data", "addnew issue onPrepareOptionsMenu");
            settingGenCus = new GeneralCustomization();
            settingGenCus = Util.getIssueLable(getActivity());

            textViewLableAddnewIssueCreateDate.setEllipsize(TextUtils.TruncateAt.END);
            textViewLableAddnewIssueCreateDate.setSingleLine(true);

            textViewLableAddnewIssueDueDate.setEllipsize(TextUtils.TruncateAt.END);
            textViewLableAddnewIssueDueDate.setSingleLine(true);

//            textViewLableAddnewIssueCreateDate.setText(settingGenCus.getLabelRasidDate());
            textViewLableAddnewIssueCreateDate.setText(R.string.raised_date);
//            textViewLableAddnewIssueDueDate.setText(settingGenCus.getLabelDueDate());
            textViewLableAddnewIssueDueDate.setText(R.string.due_date);

//            inputTypeIssueTitleHint.setHint(settingGenCus.getLabelIssueLabel() + " title");
            inputTypeIssueTitleHint.setHint(getString(R.string.snag) + " " + getString(R.string.title));
//            inputTypeIssueAssignHint.setHint(settingGenCus.getLabelAssignTo());
            inputTypeIssueAssignHint.setHint(getString(R.string.Assign_to_general));
//            textViewLableAddnewIssueStatus.setText(settingGenCus.getLabelIssueLabel() + " Status");
            textViewLableAddnewIssueStatus.setText(getString(R.string.snag) + " " + getString(R.string.status));

            editTextIssueTitleDefault.setText(settingGenCus.getDefaultIssueTitle());
            editTextIssueDesDefault.setText(settingGenCus.getDefaultDescription());
//            textViewAddnewIssueTitle.setText("Add new " + settingGenCus.getLabelIssueLabel());
            textViewAddnewIssueTitle.setText(getString(R.string.add_new) + " " + getString(R.string.snag));

            autocompleteTextViewAssignTo.setText(settingGenCus.getDefaultAssignTo());

            String addImageSingleOrMultiple = settingGenCus.getAddSingleImage();
            Log.d("data", "add image" + addImageSingleOrMultiple);

            if (addImageSingleOrMultiple.equalsIgnoreCase("false")) {
                Log.d("data", "add single image");
                // LinearLayout llMain= (LinearLayout)view.findViewById(R.id.ll_MainIssueImageLayout);

                linearimageupload1.setVisibility(View.VISIBLE);
                textViewLabelPhoto1.setVisibility(View.GONE);
                linearimageupload2.setVisibility(View.GONE);
                linearimageupload3.setVisibility(View.GONE);
                linearimageupload4.setVisibility(View.GONE);
                linearimageupload5.setVisibility(View.GONE);
//                onemorelayout.setGravity(Gravity.CENTER_HORIZONTAL);
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(300, FrameLayout.LayoutParams.MATCH_PARENT);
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
                // onemorelayout.setGravity(Gravity.START);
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
        String issueAssignTo = autocompleteTextViewAssignTo.getText().toString().trim();
        String issueStatus = issueType;
        String issueCategory = categoryType;
        String issueDateRaised = textViewIssueDateRaised.getText().toString().trim();
        String issueDateRaisedDMYFormat = Util.convertDateDDMMYY(settingGenCus.getLabelDateFormat(), issueDateRaised);
        String issueDateFix = textViewIssueDateFix.getText().toString();
        String issueDateFixDMYFormat = Util.convertDateDDMMYY(settingGenCus.getLabelDateFormat(), issueDateFix);
        String issueDis = editTextIssueDescription.getText().toString().trim();
        String issueReferenceNumber = editTextIssueReference.getText().toString().trim();
        new InsertIssueInfoTask().execute("add_issue", issueTitle, issueAssignTo, issueStatus, issueCategory, issueDateRaisedDMYFormat, issueDateFixDMYFormat, issueDis, issueReferenceNumber);


    }


    private boolean validateIssueName() {
        if (editTextIssueTitle.getText().toString().trim().isEmpty()) {
            errorIssueName.setText(getString(R.string.err_msg_issue_title));
            //requestFocus(editTextIssueTitle);
            editTextIssueTitle.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorIssueName.setText("");
            editTextIssueTitle.setGravity(Gravity.LEFT);
            inputTypeIssueTitle.setErrorEnabled(false);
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
            autocompleteTextViewAssignTo.setGravity(Gravity.LEFT);
            inputTypeIssueAssignTo.setErrorEnabled(false);
        }

        return true;
    }


    private boolean validateIssueDes() {
        if (editTextIssueDescription.getText().toString().trim().isEmpty()) {
            //errorIssueDes.setText(getString(R.string.err_msg_issue_des));
            // requestFocus(editTextIssueDescription);
            editTextIssueDescription.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorIssueDes.setText("");
            editTextIssueDescription.setGravity(Gravity.LEFT);
            inputTypeIssueDes.setErrorEnabled(false);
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

            R.id.imageView_ZoomIssueOneImage,
            R.id.imageView_ZoomIssueTwoImage, R.id.imageView_ZoomIssueThreeImage,
            R.id.imageView_ZoomIssueFourImage, R.id.imageView_ZoomIssueFiveImage,

            R.id.ll_AddNewIssueDb, R.id.ll_BackAddNewIssue,
            R.id.imageView_EditIssueOneImage,
            R.id.imageView_EditIssueTwoImage})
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
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueTwoByGallery";
                    if (!issueImageOneName.equalsIgnoreCase("issueImageOne")) {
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
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueThreeByGallery";
                    if (!issueImageTwoName.equalsIgnoreCase("issueImageTwo")) {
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
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueFourByGallery";
                    if (!issueImageThreeName.equalsIgnoreCase("issueImageThree")) {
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
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueFiveByGallery";
                    if (!issueImageFourName.equalsIgnoreCase("issueImageFour")) {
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
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueOneByCamera";
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();
                    } else {
                        loadProjectImage();
                    }
                    break;


                case R.id.imageView_CaptureIssueTwoImageByCamera:
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueTwoByCamera";
                    if (!issueImageOneName.equalsIgnoreCase("issueImageOne")) {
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
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueThreeByCamera";
                    if (!issueImageTwoName.equalsIgnoreCase("issueImageTwo")) {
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
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueFourByCamera";
                    if (!issueImageThreeName.equalsIgnoreCase("issueImageThree")) {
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
                    Util.hideSoftKeyBoard(getActivity(), view);
                    captureType = "CaptureIssueFiveByCamera";
                    if (!issueImageFourName.equalsIgnoreCase("issueImageFour")) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermission();
                        } else {
                            loadProjectImage();
                        }

                    } else {
                        Toast.makeText(getActivity(), R.string.fourth, Toast.LENGTH_SHORT).show();

                    }

                    break;

                case R.id.imageView_ZoomIssueOneImage:
                    Log.d("data", "ZoomIssueOneImage");
                    zoom = "zoomImage1";
                    if (!issueImageOneName.equals("issueImageOne")) {
                        FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                        ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                        DFragment frag1 = new DFragment();
                        frag1.show(ft1, "txn_tag");
                    } else {
                        Toast.makeText(getActivity(), R.string.no_image_available, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueTwoImage:
                    Log.d("data", "ZoomIssueTwoImage");
                    zoom = "zoomImage2";
                    if (!issueImageTwoName.equals("issueImageTwo")) {
                        FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                        ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                        DFragment frag1 = new DFragment();
                        frag1.show(ft1, "txn_tag");
                    } else {
                        Toast.makeText(getActivity(), R.string.no_image_available, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueThreeImage:
                    Log.d("data", "ZoomIssueTwoImage");
                    zoom = "zoomImage3";
                    if (!issueImageThreeName.equals("issueImageThree")) {
                        FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                        ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                        DFragment frag1 = new DFragment();
                        frag1.show(ft1, "txn_tag");
                    } else {
                        Toast.makeText(getActivity(), R.string.no_image_available, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueFourImage:
                    Log.d("data", "ZoomIssueTwoImage");
                    zoom = "zoomImage4";
                    if (!issueImageFourName.equals("issueImageFour")) {
                        FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                        ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                        DFragment frag1 = new DFragment();
                        frag1.show(ft1, "txn_tag");
                    } else {
                        Toast.makeText(getActivity(), R.string.no_image_available, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueFiveImage:
                    Log.d("data", "ZoomIssueTwoImage");
                    zoom = "zoomImage5";
                    if (!issueImageFiveName.equals("issueImageFive")) {
                        FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                        ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                        DFragment frag1 = new DFragment();
                        frag1.show(ft1, "txn_tag");
                    } else {
                        Toast.makeText(getActivity(), R.string.no_image_available, Toast.LENGTH_SHORT).show();
                    }
                    break;


                case R.id.ll_AddNewIssueDb:
                    Util.hideSoftKeyBoard(getActivity(), view);
                    submitForm();
                    break;

                case R.id.ll_BackAddNewIssue:
                    Util.hideSoftKeyBoard(getActivity(), view);
                    if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        getActivity().getSupportFragmentManager().popBackStackImmediate();
                    }
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //Run time permission
    // is a public method that is used to request permissions. We can ask for multiple permissions by passing a string array of permissions.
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
                loadProjectImage();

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
        /*Bitmap bitMap = null;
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
        myIntent.putExtra("from", "AddNewissueFragment");
        myIntent.putExtra("edit", "no");
        getActivity().startActivity(myIntent);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        // showIssueImageEditDialog();
        // CropImage.activity(path).start(getContext(), this);
        // showImagePreview(bitMap);
    }


    private void onCaptureImageResult(Intent data) {
        Intent myIntent = new Intent(getActivity(), IssueImageEdit.class);
        myIntent.putExtra("image_path", path.toString());
        myIntent.putExtra("from", "AddNewissueFragment");
        myIntent.putExtra("image", "image");
        myIntent.putExtra("edit", "no");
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
                String date = Util.changeDatePickerDateFormat(calendar.getTime(), settingGenCus.getLabelDateFormat());


                if (dateType.equals("create")) {
                    textViewIssueDateRaised.setText(date);
                }
                if (dateType.equals("fix")) {
                    textViewIssueDateFix.setText(date);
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
            if (val.equals("add_issue")) {
                Issue obj = new Issue();
                obj.setIssueTitle(params[1]);
                obj.setIssueAssignTo(params[2]);
                obj.setIssueStatus(params[3]);
                obj.setIssueCategory(params[4]);
                obj.setIssueDateRaised(params[5]);
                obj.setIssueDateFix(params[6]);
                obj.setIssueDes(params[7]);
                obj.setIssueReference(params[8]); // change by megha
                obj.setProjectId(projectInfo.getProjectId());
                obj.setProjectName(projectInfo.getProjectName());
                obj.setIssueImageOneName(issueImageOneName);
                obj.setIssueImageTwoName(issueImageTwoName);
                obj.setIssueImageThreeName(issueImageThreeName);
                obj.setIssueImageFourName(issueImageFourName);
                obj.setIssueImageFiveName(issueImageFiveName);


                if (!issueImageOneName.equals("issueImageOne")) {
                    // Get image storage path
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageOneName);
                    Log.d("data", "imageStorePath" + imageStorePath);
                    File dir = new File(imageStorePath);
                    // File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    System.out.println(dir.toString());
                    obj.setIssueImagePathOne(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageOne(dir);
                    } else {
                        storeImageOne(dir);
                    }
                }


                if (!issueImageTwoName.equals("issueImageTwo")) {
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageTwoName);
                    Log.d("data", "imageStorePath" + imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    obj.setIssueImagePathTwo(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageTwo(dir);
                    } else {
                        storeImageTwo(dir);
                    }
                }

                if (!issueImageThreeName.equals("issueImageThree")) {
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageThreeName);
                    Log.d("data", "imageStorePath" + imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    obj.setIssueImagePathThree(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageThree(dir);
                    } else {
                        storeImageThree(dir);
                    }
                }

                if (!issueImageFourName.equals("issueImageFour")) {
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageFourName);
                    Log.d("data", "imageStorePath" + imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    obj.setIssueImagePathFour(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageFour(dir);
                    } else {
                        storeImageFour(dir);
                    }
                }

                if (!issueImageFiveName.equals("issueImageFive")) {
                    String imageStorePath = Util.getImageStorePath(getActivity(), settingGenCus.getInternalPath(), issueImageFiveName);
                    Log.d("data", "imageStorePath" + imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    obj.setIssueImagePathFive(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                        storeImageFive(dir);
                    } else {
                        storeImageFive(dir);
                    }
                }


                try {
                    int issueOrderId = LocalDatabase.getInstance().getMaxIssueOrderId(projectInfo.getProjectId());
                    Log.d("data", "max order id " + issueOrderId);
                    issueOrderId = issueOrderId + 1;
                    Log.d("data", "max order id +1 " + issueOrderId);
                    obj.setIssueOrderId(issueOrderId);

                } catch (Exception e) {

                }
                LocalDatabase.getInstance().addProjectIssue(obj);
                clearData();


            }
            return "Issue inserted";
        }


        protected void onPostExecute(String result) {
            super.onPostExecute(result);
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


            FragmentManager fm1 = getActivity().getSupportFragmentManager();
            if (fm1 != null) {
                List<Fragment> fragments = fm1.getFragments();
                for (int i = 0; i < fragments.size() - 1; i++) {
                    Fragment frag = fragments.get(i);
                    if (frag != null) {
                        // found the current fragment
                        // if you want to check for specific fragment class
                        if (frag instanceof ProjectList) {
                            // do something
                            ((ProjectList) frag).getProjectListFromDatabase();
                            break;
                        }

                    }
                }
            }

            issueInsert = "yes";
            issueImageOneName = "issueImageOne";
            issueImageTwoName = "issueImageTwo";
            dismissProgressDialog();

            deleteTempFile();

            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();

            }
        }
    }

    private void clearData() {
        issueImageOneName = "issueImageOne";
        issueImageTwoName = "issueImageTwo";
        issueImageThreeName = "issueImageThree";
        issueImageFourName = "issueImageFour";
        issueImageFiveName = "issueImageFive";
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
            // Compress into png format image from 0% - 100%
            if (bitmapTwo.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapTwo, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapTwo.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }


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
            // Compress into png format image from 0% - 100%
            if (bitmapThree.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapThree, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapThree.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }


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
            // Compress into png format image from 0% - 100%
            if (bitmapFour.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapFour, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapFour.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }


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
            // Compress into png format image from 0% - 100%
            if (bitmapFive.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmapFive, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmapFive.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }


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
        /*Util.hideSoftKeyBoard(getActivity(), editTextIssueTitle);
        Util.hideSoftKeyBoard(getActivity(), editTextIssueTitleDefault);
        Util.hideSoftKeyBoard(getActivity(), editTextIssueDescription);
        Util.hideSoftKeyBoard(getActivity(), editTextIssueDesDefault);*/
        //  EventBus.getDefault().unregister(this);
    }

    @Override
    public void onDestroy() {

        AddNewIssueFragment.issueImageOneName = "issueImageOne";
        AddNewIssueFragment.bitmapOne = null;

        AddNewIssueFragment.issueImageTwoName = "issueImageTwo";
        AddNewIssueFragment.bitmapTwo = null;

        AddNewIssueFragment.issueImageThreeName = "issueImageThree";
        AddNewIssueFragment.bitmapThree = null;

        AddNewIssueFragment.issueImageFourName = "issueImageFour";
        AddNewIssueFragment.bitmapFour = null;

        AddNewIssueFragment.issueImageFiveName = "issueImageFive";
        AddNewIssueFragment.bitmapFive = null;
        super.onDestroy();
    }


    @SuppressLint("ValidFragment")
    public static class DFragment extends DialogFragment {
        ImageView imageViewZoom;
        LinearLayout llRemoveDialog;
        Bitmap bitmap;

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            View rootView = inflater.inflate(R.layout.zoom_image, container, false);
            getDialog().setTitle("DialogFragment Tutorial");
            imageViewZoom = (ImageView) rootView.findViewById(R.id.imageView_Zoom);
            llRemoveDialog = (LinearLayout) rootView.findViewById(R.id.ll_RemoveDialog);
            if (zoom.equalsIgnoreCase("zoomImage1")) {
                bitmap = ((BitmapDrawable) imageViewIssueImageOne.getDrawable()).getBitmap();
            }
            if (zoom.equalsIgnoreCase("zoomImage2")) {
                bitmap = ((BitmapDrawable) imageViewIssueImageTwo.getDrawable()).getBitmap();
            }
            if (zoom.equalsIgnoreCase("zoomImage3")) {
                bitmap = ((BitmapDrawable) imageViewIssueImageThree.getDrawable()).getBitmap();
            }
            if (zoom.equalsIgnoreCase("zoomImage4")) {
                bitmap = ((BitmapDrawable) imageViewIssueImageFour.getDrawable()).getBitmap();
            }
            if (zoom.equalsIgnoreCase("zoomImage5")) {
                bitmap = ((BitmapDrawable) imageViewIssueImageFive.getDrawable()).getBitmap();
            }
            imageViewZoom.setImageBitmap(bitmap);
            llRemoveDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    zoom = "";
                    dismiss();

                }
            });
            return rootView;
        }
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
