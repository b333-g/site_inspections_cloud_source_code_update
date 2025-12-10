package com.cloud_site_inspection.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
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
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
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

import com.cloud_site_inspection.R;
import com.cloud_site_inspection.activity.IssueImageEdit;
import com.cloud_site_inspection.adapter.IssueListAdapterForAllIssue;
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
import com.cloud_site_inspection.model.request.ImagesItem;
import com.cloud_site_inspection.model.request.SnagDetailsRequest;
import com.cloud_site_inspection.model.request.SnagInfoItem;
import com.cloud_site_inspection.model.request.SyncSnagRequest;
import com.cloud_site_inspection.model.response.SnagDetailDataItem;
import com.cloud_site_inspection.model.response.SnagDetailsItemImages;
import com.cloud_site_inspection.model.response.SnagDetailsResponse;
import com.cloud_site_inspection.model.response.SyncResponseItems;
import com.cloud_site_inspection.model.response.SyncSnagReponse;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.NetworkCheck;
import com.cloud_site_inspection.util.Util;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

import static android.app.Activity.RESULT_OK;
import static com.cloud_site_inspection.util.Util.getBase64images;
import static com.cloud_site_inspection.util.Util.storeImage;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class AddNewIssueFragment extends BaseFragment {
    private static final String TAG = AddNewIssueFragment.class.getSimpleName();
    private static final int PERMISSION_REQUEST_CODE = 1;
    // @BindView(R.id.imageView_IssueImageOne)
    // @BindView(R.id.imageView_IssueImageTwo)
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
    public static CustomView customView = null;
    public static String captureType = "";
    public static String issueImageOneName = "issueImageOne";
    public static String issueImageTwoName = "issueImageTwo";
    public static String issueImageThreeName = "issueImageThree";
    public static String issueImageFourName = "issueImageFour";
    public static String issueImageFiveName = "issueImageFive";
    public static String ADD_NEW_ISSUE = "ADD_NEW_ISSUE";
    public static Bitmap bitmapOne;
    public static Bitmap bitmapTwo;
    public static Bitmap bitmapThree;
    public static Bitmap bitmapFour;
    public static Bitmap bitmapFive;
    public static String issueInsert = "no";
    public static String zoom = "";
    static Uri path;
    public GeneralCustomization mGeneralCustomization;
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

    //    @BindView(R.id.llImageLabel)
//    LinearLayout llImageLabel;
    @BindView(R.id.spinner_AddIssueProjectVise)
    Spinner spinnerAddIssueProjectVise;
    @BindView(R.id.inputType_IssueTitle)
    TextInputLayout inputTypeIssueTitle;
    @BindView(R.id.textViewAddnewIssueTitle)
    TextView textViewAddnewIssueTitle;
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

    String mSelectedTime = "";
    String mSelectedTimeToSend = "";
    IssueStatusTypeAdapter issueStatusTypeAdapter;
    String issueType = "";
    String categoryType = "";
    List<Project> projectInfoList = new ArrayList<>();
    List<ManageTag> manageTagList = new ArrayList<>();
    IssueProjectTypeAdapter issueProjectTypeAdapter;
    String projectId = "0";
    String newProjectId;
    String projectName = "no_select";
    IssueManageTagAdapter issueManageTagAdapter;
    String serverIdRandom;
    String serverId = "";
    List<SyncResponseItems> addServerSnagDataList;
    IssueListAdapterForAllIssue issueListAdapter;
    View view;
    TextView textViewIssueTitleCount, textViewIssueDesCount;
    private Project mProjectInfo;
    private int REQUEST_CAMERA = 0, SELECT_FILE = 1;
    private Context mContext;

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        if (container != null) {
            view = LayoutInflater.from(container.getContext())
                    .inflate(R.layout.add_new_issue, container, false);
        }
        // Util.hideSoftKeyBoard(getActivity(),view);
        ButterKnife.bind(this, view);
        mGeneralCustomization = new GeneralCustomization();
        mGeneralCustomization = Util.getIssueLable(getActivity());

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
    public void onAttach(Context context) {
        super.onAttach(context);
        mContext = context;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        Bundle bundle = getArguments();
        if (bundle != null) {
            String from = bundle.getString("from");
            if (from != null) {
                LogUtil.printLog(TAG, "from" + from);
                addIssueProjectVise.setVisibility(View.VISIBLE);
                if (from.equals("ProjectDetailFragment")) {
                    if (bundle.getSerializable(ADD_NEW_ISSUE) != null) {
                        mProjectInfo = (Project) bundle.getSerializable(ADD_NEW_ISSUE);
                    }
                }
                setItemInProjectViseSpinner(spinnerAddIssueProjectVise, from);
                setItemInIssueTypeSpinner();
                setItemInIssueCategoryTypeSpinner();
            }
        }

        issueListAdapter = new IssueListAdapterForAllIssue(mContext);

        String issueCreationDate = Util.getCurrentDate(mGeneralCustomization.getLabelDateFormat());
        textViewIssueDateRaised.setText(issueCreationDate);
        String issueFixDate = Util.getDateAfterCurrentDate(mGeneralCustomization.getLabelDateFormat());
        textViewIssueDateFix.setText(issueFixDate);
        textViewIssueTitleCount = view.findViewById(R.id.textView_CountIssueTitle);
        textViewIssueDesCount = view.findViewById(R.id.textView_CountIssueDes);

        descriptionChCount(editTextIssueDesDefault);
        issueTitleChCount(editTextIssueTitleDefault);

        editTextIssueTitleDefault.addTextChangedListener(new MyTextWatcher(editTextIssueTitleDefault));
        // editTextIssueAssignTo.addTextChangedListener(new MyTextWatcher(editTextIssueAssignTo));
        editTextIssueDesDefault.addTextChangedListener(new MyTextWatcher(editTextIssueDesDefault));
        autocompleteTextViewAssignTo.setThreshold(1);
        setItemInAutoCompleteTextView(autocompleteTextViewAssignTo);
        //requestPermission();
        serverIdRandom = getSaltString();
    }

    protected String getSaltString() {
        String SALT_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder salt = new StringBuilder();
        Random rnd = new Random();
        while (salt.length() < 7) { // length of the random string.
            int index = (int) (rnd.nextFloat() * SALT_CHARS.length());
            salt.append(SALT_CHARS.charAt(index));
        }
        return salt.toString();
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
                textViewIssueDesCount.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    editTextIssueDescription.setGravity(Gravity.START | Gravity.TOP);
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
                textViewIssueTitleCount.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    editTextIssueTitle.setGravity(Gravity.START | Gravity.TOP);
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

    private void setItemInProjectViseSpinner(final Spinner spinnerIssueProjectVise, String from) {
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
                mProjectInfo = projectInfoList.get(i);
                projectName = mProjectInfo.getProjectName();
                projectId = String.valueOf(mProjectInfo.getProjectId());
                newProjectId = mProjectInfo.getNewProjectId();
                LogUtil.printLog(TAG, "SelectedProjectId" + projectId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        if (from.equalsIgnoreCase("ProjectDetailFragment")) {
            for (int i = 0; i < projectInfoList.size(); i++) {
                Project project = projectInfoList.get(i);
                if (project.getProjectName().equalsIgnoreCase(mProjectInfo.getProjectName())) {
                    spinnerIssueProjectVise.setSelection(i);
                    break;
                }
            }
        } else if (from.equalsIgnoreCase("FragmentIssue")) {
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
        LogUtil.printLog(TAG, "manage tag " + manageTagList.size());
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
                LogUtil.printLog(TAG, "" + projectId);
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
        LogUtil.printLog(TAG, "manage tag " + manageTagList.size());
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
                LogUtil.printLog(TAG, "" + projectId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    public void setItemInIssueTypeSpinner() {
        List<ManageStatus> list = LocalDatabase.getInstance().getStatus();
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
                LogUtil.printLog(TAG, "" + issueType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    public void updateItemInIssueTypeSpinner() {
        List<ManageStatus> list = LocalDatabase.getInstance().getStatus();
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
                LogUtil.printLog(TAG, "" + issueType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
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
            mGeneralCustomization = new GeneralCustomization();
            mGeneralCustomization = Util.getIssueLable(requireActivity());

            textViewLableAddnewIssueCreateDate.setEllipsize(TextUtils.TruncateAt.END);
            textViewLableAddnewIssueCreateDate.setSingleLine(true);

            textViewLableAddnewIssueDueDate.setEllipsize(TextUtils.TruncateAt.END);
            textViewLableAddnewIssueDueDate.setSingleLine(true);

            textViewLableAddnewIssueCreateDate.setText(mGeneralCustomization.getLabelRasidDate());
            textViewLableAddnewIssueDueDate.setText(mGeneralCustomization.getLabelDueDate());

            inputTypeIssueTitleHint.setHint(mGeneralCustomization.getLabelIssueLabel() + " title");
            inputTypeIssueAssignHint.setHint(mGeneralCustomization.getLabelAssignTo());
            String addNewIssueStatus = mGeneralCustomization.getLabelIssueLabel() + " Status";
            textViewLableAddnewIssueStatus.setText(addNewIssueStatus);

            editTextIssueTitleDefault.setText(mGeneralCustomization.getDefaultIssueTitle());
            editTextIssueDesDefault.setText(mGeneralCustomization.getDefaultDescription());
            String addNewIssueTitle = "Add new " + mGeneralCustomization.getLabelIssueLabel();
            textViewAddnewIssueTitle.setText(addNewIssueTitle);

            autocompleteTextViewAssignTo.setText(mGeneralCustomization.getDefaultAssignTo());

            String addImageSingleOrMultiple = mGeneralCustomization.getAddSingleImage();

            if (addImageSingleOrMultiple.equalsIgnoreCase("false")) {
                LogUtil.printLog(TAG, "add single image");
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
                LogUtil.printLog(TAG, "add multiple image");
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

        storeIssueInfoInDB();
    }

    private boolean validateIssueName() {
        if (editTextIssueTitle.getText().toString().trim().isEmpty()) {
            errorIssueName.setText(getString(R.string.err_msg_issue_title));
            //requestFocus(editTextIssueTitle);
            editTextIssueTitle.setGravity(Gravity.START);
            return false;
        } else {
            errorIssueName.setText("");
            editTextIssueTitle.setGravity(Gravity.START);
            inputTypeIssueTitle.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validateIssueAssignTo() {
        if (autocompleteTextViewAssignTo.getText().toString().trim().isEmpty()) {
            // errorIssueAssignTo.setText(getString(R.string.err_msg_issue_assign_tp));
            // requestFocus(autocompleteTextViewAssignTo);
            autocompleteTextViewAssignTo.setGravity(Gravity.START);

            return false;
        } else {
            errorIssueAssignTo.setText("");
            autocompleteTextViewAssignTo.setGravity(Gravity.START);
            inputTypeIssueAssignTo.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validateIssueDes() {
        if (editTextIssueDescription.getText().toString().trim().isEmpty()) {
            //errorIssueDes.setText(getString(R.string.err_msg_issue_des));
            // requestFocus(editTextIssueDescription);
            editTextIssueDescription.setGravity(Gravity.START);
            return false;
        } else {
            errorIssueDes.setText("");
            editTextIssueDescription.setGravity(Gravity.START);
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
                    LogUtil.printLog(TAG, "raisd");
                    setIssueRaisedDate("create");
                    break;

                case R.id.editText_IssueDateFix:
                    LogUtil.printLog(TAG, "rix");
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
                        Toast.makeText(requireActivity(), R.string.fourth, Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueOneImage:
                    LogUtil.printLog(TAG, "ZoomIssueOneImage");
                    zoom = "zoomImage1";
                    if (!issueImageOneName.equals("issueImageOne")) {
                        if (getFragmentManager() != null) {
                            FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                            ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                            DFragment frag1 = new DFragment();
                            frag1.show(ft1, "txn_tag");
                        }
                    } else {
                        Toast.makeText(getActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueTwoImage:
                    LogUtil.printLog(TAG, "ZoomIssueTwoImage");
                    zoom = "zoomImage2";
                    if (!issueImageTwoName.equals("issueImageTwo")) {
                        if (getFragmentManager() != null) {
                            FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                            ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                            DFragment frag1 = new DFragment();
                            frag1.show(ft1, "txn_tag");
                        }
                    } else {
                        Toast.makeText(getActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueThreeImage:
                    LogUtil.printLog(TAG, "ZoomIssueTwoImage");
                    zoom = "zoomImage3";
                    if (!issueImageThreeName.equals("issueImageThree")) {
                        if (getFragmentManager() != null) {
                            FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                            ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                            DFragment frag1 = new DFragment();
                            frag1.show(ft1, "txn_tag");
                        }
                    } else {
                        Toast.makeText(getActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueFourImage:
                    LogUtil.printLog(TAG, "ZoomIssueTwoImage");
                    zoom = "zoomImage4";
                    if (!issueImageFourName.equals("issueImageFour")) {
                        if (getFragmentManager() != null) {
                            FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                            ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                            DFragment frag1 = new DFragment();
                            frag1.show(ft1, "txn_tag");
                        }
                    } else {
                        Toast.makeText(getActivity(), "No Image Available", Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.imageView_ZoomIssueFiveImage:
                    LogUtil.printLog(TAG, "ZoomIssueTwoImage");
                    zoom = "zoomImage5";
                    if (!issueImageFiveName.equals("issueImageFive")) {
                        if (getFragmentManager() != null) {
                            FragmentTransaction ft1 = getFragmentManager().beginTransaction();
                            ft1.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
                            DFragment frag1 = new DFragment();
                            frag1.show(ft1, "txn_tag");
                        }
                    } else {
                        Toast.makeText(mContext, "No Image Available", Toast.LENGTH_SHORT).show();
                    }
                    break;

                case R.id.ll_AddNewIssueDb:
                    Util.hideSoftKeyBoard(requireActivity(), view);
                    submitForm();
                    break;

                case R.id.ll_BackAddNewIssue:
                    Util.hideSoftKeyBoard(getActivity(), view);
                    if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        requireActivity().getSupportFragmentManager().popBackStackImmediate();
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (requireActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                   /* || requireActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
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
        requireActivity().startActivity(myIntent);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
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
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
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
            requireActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    private void setIssueRaisedDate(final String dateType) {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance((view, year, monthOfYear, dayOfMonth) -> {
            mSelectedTime = mSelectedTime + year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
            mSelectedTimeToSend = mSelectedTime;
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, monthOfYear, dayOfMonth);
            // selecteddate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
            String date = Util.changeDatePickerDateFormat(calendar.getTime(), mGeneralCustomization.getLabelDateFormat());

            if (dateType.equals("create")) {
                textViewIssueDateRaised.setText(date);
            }
            if (dateType.equals("fix")) {
                textViewIssueDateFix.setText(date);
            }
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        //  dpd.setMaxDate(now);
        try {
            dpd.show(requireActivity().getFragmentManager(), "Datepickerdialog");
        } catch (Exception e) {
            Toast.makeText(getContext(), "" + e.toString(), Toast.LENGTH_LONG).show();
        }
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

    public void storeIssueInfoInDB() {
        //long unixTime = System.currentTimeMillis() / 1000L;
        String title = editTextIssueTitle.getText().toString();
        String issueTitle = title.replaceAll("/", "");
        String issueAssignTo = autocompleteTextViewAssignTo.getText().toString();
        String issueStatus = issueType;
        String issueCategory = categoryType;
        String issueDateRaised = textViewIssueDateRaised.getText().toString();
        String issueDateRaisedDMYFormat = Util.convertDateDDMMYY(mGeneralCustomization.getLabelDateFormat(), issueDateRaised);
        String issueDateFix = textViewIssueDateFix.getText().toString();
        String issueDateFixDMYFormat = Util.convertDateDDMMYY(mGeneralCustomization.getLabelDateFormat(), issueDateFix);
        String issueDis = editTextIssueDescription.getText().toString();

        new InsertIssueInfoTask().execute("add_issue", issueTitle, issueAssignTo, issueStatus, issueCategory, issueDateRaisedDMYFormat, issueDateFixDMYFormat, issueDis, serverIdRandom);
    }

    private void setSyncSnagApi(Issue issue) {
        if (issue != null) {
            long unixTime = System.currentTimeMillis() / 1000L;
            SnagInfoItem mSnagInfo = new SnagInfoItem();
            mSnagInfo.setPName(issue.getProjectName());
            String[] parts = issue.getIssueDateRaised().split("-");
            String ddR = parts[0];
            String mmR = parts[1];
            String yyyyR = parts[2]; //2020/02/12
            String DateR = yyyyR + "-" + mmR + "-" + ddR;
            mSnagInfo.setRaisedDate(DateR);
            String[] partsf = issue.getIssueDateFix().split("-");
            String ddF = partsf[0];
            String mmF = partsf[1];
            String yyyyF = partsf[2]; //2020/02/12
            String DateF = yyyyF+ "-" + mmF + "-" + ddF;
            mSnagInfo.setDueDate(DateF);
            mSnagInfo.setAssignTo(issue.getIssueAssignTo());
            mSnagInfo.setStatus(issue.getIssueStatus());
            mSnagInfo.setTitle(issue.getIssueTitle());
            mSnagInfo.setCategory(issue.getIssueCategory());
            mSnagInfo.setItemDesc(issue.getIssueDes());
            mSnagInfo.setItemUnixTime(String.valueOf(unixTime));
            mSnagInfo.setSnagServerid(issue.getServerId());
            serverId = issue.getServerId();

            List<ImagesItem> imagesList = new ArrayList<>();
            String imageOne = getBase64images(issue.getIssueImagePathOne() + "/" + issue.getIssueImageOneName());
            String imageTwo = getBase64images(issue.getIssueImagePathTwo() + "/" + issue.getIssueImageTwoName());
            String imageThree = getBase64images(issue.getIssueImagePathThree() + "/" + issue.getIssueImageThreeName());
            String imageFour = getBase64images(issue.getIssueImagePathFive() + "/" + issue.getIssueImageFourName());
            String imageFive = getBase64images(issue.getIssueImagePathFive() + "/" + issue.getIssueImageFiveName());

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
            mSyncSnagRequest.setProjectId((issue.getProjectId()));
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
                            Toast.makeText(mContext, addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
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
                                    String[] parts = obj.getRaisedDate().split("-");
                                    String yyyyR = parts[0];
                                    String mmR = parts[1];
                                    String ddR= parts[2]; //2020/02/12
                                    String DateR = ddR + "-" + mmR + "-" + yyyyR ;
                                    issue.setIssueDateRaised(DateR);

                                    String[] partF = obj.getDueDate().split("-");
                                    String yyyyF = partF[0];
                                    String mmF = partF[1];
                                    String ddF= partF[2]; //2020/02/12
                                    String DateF = ddF + "-" + mmF + "-" + yyyyF ;
                                    issue.setIssueDateFix(DateF);

                                   // issue.setIssueDateRaised(DateR);
                                    //issue.setIssueDateFix(DateF);
                                    issue.setIssueDes(obj.getItemDesc());
                                    issue.setIssueItemId(obj.getItemId());
                                    issue.setServerId(obj.getSnagServerId());
                                    issue.setSnagStatus(1);
                                    List<SnagDetailsItemImages> itemImgList = obj.getItemImagesList();
                                    for (int k = 0; k < itemImgList.size(); k++) {
                                        if (k == 0) {
                                            issue.setIssueImageOneName(itemImgList.get(k).getImgName());
                                            issue.setIssueImagePathOne(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageOneId(itemImgList.get(k).getImgId());
                                        }

                                        if (k == 1) {
                                            issue.setIssueImageTwoName(itemImgList.get(k).getImgName());
                                            issue.setIssueImagePathTwo(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageTwoId(itemImgList.get(k).getImgId());
                                        }

                                        if (k == 2) {
                                            issue.setIssueImageThreeName(itemImgList.get(k).getImgName());
                                            issue.setIssueImagePathThree(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageThreeId(itemImgList.get(k).getImgId());
                                        }

                                        if (k == 3) {
                                            issue.setIssueImageFourName(itemImgList.get(k).getImgName());
                                            issue.setIssueImagePathFour(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageFourId(itemImgList.get(k).getImgId());
                                        }

                                        if (k == 4) {
                                            issue.setIssueImageFiveName(itemImgList.get(k).getImgName());
                                            issue.setIssueImagePathFive(itemImgList.get(k).getImgUrl());
                                            issue.setIssueImageFiveId(itemImgList.get(k).getImgId());
                                        }
                                    }
                                    LocalDatabase.getInstance().addProjectIssue(issue);
                                }
                            }
                            Toast.makeText(mContext, "server: " + addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<SnagDetailsResponse> call, @NonNull Throwable t) {
                    // dismissProgressDialog();
                    Toast.makeText(mContext, "Please try again later.", Toast.LENGTH_SHORT).show();
                }
            });
        }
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
            imageViewZoom = rootView.findViewById(R.id.imageView_Zoom);
            llRemoveDialog = rootView.findViewById(R.id.ll_RemoveDialog);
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
            llRemoveDialog.setOnClickListener(v -> {
                zoom = "";
                dismiss();
            });
            return rootView;
        }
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

    @SuppressLint("StaticFieldLeak")
    private class InsertIssueInfoTask extends AsyncTask<String, Void, String> {
        Issue mIssue = new Issue();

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
                mIssue.setIssueTitle(params[1]);
                mIssue.setIssueAssignTo(params[2]);
                mIssue.setIssueStatus(params[3]);
                mIssue.setIssueCategory(params[4]);
                mIssue.setIssueDateRaised(params[5]);
                mIssue.setIssueDateFix(params[6]);
                mIssue.setIssueDes(params[7]);
                mIssue.setServerId(params[8]);
                mIssue.setSnagStatus(0);

                List<Project> proList = LocalDatabase.getInstance().getProjectById(mProjectInfo.getProjectId());
                if (proList.size() > 0) {
                    if (proList.get(0).getNewProjectId() != null) {
                        if (!proList.get(0).getNewProjectId().equals("0")) {
                            mIssue.setProjectId(Integer.parseInt(proList.get(0).getNewProjectId()));
                        }
                    } else {
                        mIssue.setProjectId((mProjectInfo.getProjectId()));
                    }
                }
                mIssue.setProjectName(mProjectInfo.getProjectName());


                if (bitmapOne != null && !issueImageOneName.equals("issueImageOne")) {
                    mIssue.setIssueImageOneName(issueImageOneName);
                    // Get image storage path
                    String imageStorePath = Util.getImageStorePath(requireActivity(), mGeneralCustomization.getInternalPath(), issueImageOneName);
                    File dir = new File(imageStorePath);
                    mIssue.setIssueImagePathOne(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageOneName, bitmapOne);
                }

                if (bitmapTwo != null && !issueImageTwoName.equals("issueImageTwo")) {
                    mIssue.setIssueImageTwoName(issueImageTwoName);
                    String imageStorePath = Util.getImageStorePath(getActivity(), mGeneralCustomization.getInternalPath(), issueImageTwoName);
                    File dir = new File(imageStorePath);
                    mIssue.setIssueImagePathTwo(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageTwoName, bitmapTwo);
                }

                if (bitmapThree != null && !issueImageThreeName.equals("issueImageThree")) {
                    mIssue.setIssueImageThreeName(issueImageThreeName);
                    String imageStorePath = Util.getImageStorePath(getActivity(), mGeneralCustomization.getInternalPath(), issueImageThreeName);
                    File dir = new File(imageStorePath);
                    mIssue.setIssueImagePathThree(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageThreeName, bitmapThree);
                }

                if (bitmapFour != null && !issueImageFourName.equals("issueImageFour")) {
                    mIssue.setIssueImageFourName(issueImageFourName);
                    String imageStorePath = Util.getImageStorePath(getActivity(), mGeneralCustomization.getInternalPath(), issueImageFourName);
                    File dir = new File(imageStorePath);
                    mIssue.setIssueImagePathFour(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageFourName, bitmapFour);
                }

                if (bitmapFive != null && !issueImageFiveName.equals("issueImageFive")) {
                    mIssue.setIssueImageFiveName(issueImageFiveName);
                    String imageStorePath = Util.getImageStorePath(getActivity(), mGeneralCustomization.getInternalPath(), issueImageFiveName);
                    File dir = new File(imageStorePath);
                    mIssue.setIssueImagePathFive(imageStorePath);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    storeImage(dir, issueImageFiveName, bitmapFive);
                }

                try {
                    int issueOrderId = LocalDatabase.getInstance().getMaxIssueOrderId(mProjectInfo.getProjectId());
                    //LogUtil.printLog(TAG, "max order id " + issueOrderId);
                    issueOrderId = issueOrderId + 1;
                    //LogUtil.printLog(TAG, "max order id +1 " + issueOrderId);
                    mIssue.setIssueOrderId(issueOrderId);

                    LocalDatabase.getInstance().addProjectIssue(mIssue);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return "Issue inserted";
        }



        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            Toast.makeText(requireContext(), "" + getString(R.string.successfully_inserted), Toast.LENGTH_LONG).show();
            if (NetworkCheck.isInternetAvailable(requireActivity())) {
                setSyncSnagApi(mIssue);
            }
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

            FragmentManager fm1 = requireActivity().getSupportFragmentManager();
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
            dismissProgressDialog();
            Util.deleteTempFile(requireActivity());

            if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                requireActivity().getSupportFragmentManager().popBackStackImmediate();
            }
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
            dismissProgressDialog();
        }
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
}