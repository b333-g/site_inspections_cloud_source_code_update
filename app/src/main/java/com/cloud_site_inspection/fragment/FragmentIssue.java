package com.cloud_site_inspection.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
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
import com.cloud_site_inspection.adapter.IssueAssignToAdapter;
import com.cloud_site_inspection.adapter.IssueListAdapterForAllIssue;
import com.cloud_site_inspection.adapter.IssueManageTagAdapter;
import com.cloud_site_inspection.adapter.IssueProjectTypeAdapter;
import com.cloud_site_inspection.adapter.IssueSearchTypeAdapter;
import com.cloud_site_inspection.adapter.IssueStatusTypeAdapter;
import com.cloud_site_inspection.api.CustomerDetailAPI;
import com.cloud_site_inspection.api.RetrofitUtil;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.app.Root;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Issue;
import com.cloud_site_inspection.model.ManageStatus;
import com.cloud_site_inspection.model.ManageTag;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.model.request.DeleteSnagRequest;
import com.cloud_site_inspection.model.response.DeleteSnagReponse;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.NetworkCheck;
import com.cloud_site_inspection.util.Util;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

import static com.cloud_site_inspection.util.Util.copyImage;
import static com.cloud_site_inspection.util.Util.getImageName;
import static com.cloud_site_inspection.util.Util.storeImage;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class FragmentIssue extends BaseFragment {

    private static final String TAG = FragmentIssue.class.getSimpleName();

    @BindView(R.id.textViewIssueListTitle)
    public TextView textViewIssueListTitle;

    @BindView(R.id.root_layout_issue)
    LinearLayout rootLayout;

    @BindView(R.id.ll_SearchIssueList)
    LinearLayout llSearchIssueList;

    @BindView(R.id.issuelist_RecyclerIssue)
    FastScrollRecyclerView issueListRecyclerIssue;

    @BindView(R.id.layout_empty)
    RelativeLayout rlEmpty;

    @BindView(R.id.fab_AddNewIssue_IssueList)
    FloatingActionButton fabAddNewIssue;

    @BindView(R.id.fab_BackToIssueList)
    FloatingActionButton fabBackToIssueList;

    @BindView(R.id.text_empty)
    TextView text_empty;

    LinearLayoutManager layoutManager;
    IssueListAdapterForAllIssue issueListAdapter;
    List<Project> projectInfoList = new ArrayList<>();
    List<Issue> issueNameList = new ArrayList<>();
    List<ManageTag> manageTagList = new ArrayList<>();
    List<ManageStatus> manageStatusList = new ArrayList<>();
    View view;
    boolean isVisited = false;
    IssueStatusTypeAdapter issueStatusTypeAdapter;
    IssueProjectTypeAdapter issueProjectTypeAdapter;
    IssueAssignToAdapter issueAssignToAdapter;
    IssueSearchTypeAdapter issueSearchTypeAdapter;
    IssueManageTagAdapter issueManageTagAdapter;
    String statusType = "";
    int projectId = 0;
    String projectName = "";
    String categoryType = "";
    Point point;
    PopupWindow popup;
    GeneralCustomization mGeneralCustomization;
    String assignToStr = "";
    String issueId = "";
    Issue copyIssueInfo;
    AutoCompleteTextView autoCompleteTextViewAssignTo;
    private List<Issue> mIssueInfoList = new ArrayList<>();
    private List<Issue> mFilteredIssueInfoList = new ArrayList<>();
    private AlertDialog mAlertDialog;
    private Activity mActivity;
    private Context mContext;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());

        SharedPreferences.Editor editor = Root.getDefaultAppSharedPreferences(requireActivity()).edit();
        editor.putString(Constant.TAP_TARGET_ISSUE, "status");
        editor.apply();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        if (container != null) {
            view = LayoutInflater.from(container.getContext())
                    .inflate(R.layout.issue_list, container, false);
        }
        ButterKnife.bind(this, view);
        // Util.hideKeyBoard(getActivity());
        Util.hideSoftKeyBoard(getActivity(), view);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mGeneralCustomization = new GeneralCustomization();
        mGeneralCustomization = Util.getIssueLable(getActivity());
        textViewIssueListTitle.setText(mGeneralCustomization.getLabelIssueLabelPlural());
        initAdapter();
        // fatchSnagFromServer();

        issueListRecyclerIssue.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0)
                    fabAddNewIssue.hide();
                else if (dy < 0)
                    fabAddNewIssue.show();
            }
        });
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && !isVisited) {
            isVisited = true;
            if (AddNewIssueFragment.issueInsert.equalsIgnoreCase("yes") ||
                    SettingGeneralCustomization.settingChangeIssueList ||
                    ProjectList.deleteProject.equalsIgnoreCase("yes")) {
                mGeneralCustomization = new GeneralCustomization();
                mGeneralCustomization = Util.getIssueLable(getActivity());
                getIssueInfoListFromDatabase();
                AddNewIssueFragment.issueInsert = "no";
                SettingGeneralCustomization.settingChangeIssueList = false;
                ProjectList.deleteProject = "no";
                //MyAnimalDetail.update="no";
            }
        } else if (isVisited) {
            isVisited = false;
        }
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        LogUtil.printLog(TAG, "Fragment issue screen call");
        Util.hideSoftKeyBoard(requireActivity());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        int id = item.getItemId();
        if (id == R.id.action_menu_addvance_search_issue) {
            Toast.makeText(mContext, "advance search", Toast.LENGTH_SHORT).show();
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAdvanceSearchDialog() {
        final Dialog dialog = new Dialog(requireActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.issue_advance_search_dialog);
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogFullScreen;
        dialog.show();
        LinearLayout ll_AdvanceDialogDismiss = dialog.findViewById(R.id.ll_AdvanceDialogDismiss);
        ll_AdvanceDialogDismiss.setOnClickListener(view -> dialog.dismiss());

        // TextView textViewLabelIssue=(TextView)dialog.findViewById(R.id.textViewLabelAdvanceSearchIssue);
        TextView textViewLabelStatus = dialog.findViewById(R.id.textViewLabelAdvanceSearchIssueStatus);
        TextView textViewLabelAssignTo = dialog.findViewById(R.id.textViewLabelAdvanceSearchAssignTo);

        //  textViewLabelIssue.setText(obj.getLabelIssueLabel());
        String status = mGeneralCustomization.getLabelIssueLabel() + " Status";
        textViewLabelStatus.setText(status);
        textViewLabelAssignTo.setText(mGeneralCustomization.getLabelAssignTo());
        // Spinner spinnerIssue=(Spinner)dialog.findViewById(R.id.spinner_SearchIssueVise);
        Spinner spinnerIssueStatus = dialog.findViewById(R.id.spinner_SearchIssueStatus);
        Spinner spinnerIssueProjectVise = dialog.findViewById(R.id.spinner_SearchIssueProjectVise);
        Spinner spinnerIssueCategoryVise = dialog.findViewById(R.id.spinner_SearchIssueCategoryVise);
        //Spinner spinnerAssignToVise=(Spinner)dialog.findViewById(R.id.spinner_SearchIssueAssignToVise);
        autoCompleteTextViewAssignTo = dialog.findViewById(R.id.autocompleteTextView_AssignTo);
        autoCompleteTextViewAssignTo.setThreshold(1);

        setAdvanceSearchSpinner(spinnerIssueStatus, spinnerIssueProjectVise, spinnerIssueCategoryVise, autoCompleteTextViewAssignTo);

        Button buttonYes = dialog.findViewById(R.id.btn_AdvanceSearch);
        buttonYes.setOnClickListener(v -> {
            LogUtil.printLog(TAG, "" + categoryType + " " + projectId + "" + statusType);
            new IssueInfoListTask().execute();
            dialog.dismiss();
            Util.hideSoftKeyBoard(requireActivity());
        });
    }

    private void setAdvanceSearchSpinner(Spinner spinnerIssueStatus, Spinner spinnerIssueProjectVise, Spinner spinnerIssueCategoryVise, AutoCompleteTextView autoCompleteTextViewAssignTo) {
        setItemInIssueTypeSpinner(spinnerIssueStatus);
        setItemInProjectViseSpinner(spinnerIssueProjectVise);
        setItemInCategoryViseSpinner(spinnerIssueCategoryVise);
        //setItemInAssignToViseSpinner(spinnerAssignToVise);
        setItemInAutoCompleteTextView(autoCompleteTextViewAssignTo);
    }

    private void setItemInAutoCompleteTextView(final AutoCompleteTextView autoCompleteTextViewAssignTo) {
        List<Issue> assignToList;
        assignToList = LocalDatabase.getInstance().getAssignToFromIssueTable();
        if (assignToList != null && !assignToList.isEmpty()) {
            autoCompleteTextViewAssignTo.setAdapter(new ArrayAdapter<>(requireActivity(), android.R.layout.simple_list_item_1, assignToList));
            autoCompleteTextViewAssignTo.setOnItemClickListener((parent, view, position, id) -> {
                Issue assignTo = (Issue) parent.getItemAtPosition(position);
                LogUtil.printLog(TAG, "assign to = " + assignTo.getIssueAssignTo());
                assignToStr = autoCompleteTextViewAssignTo.getText().toString();

                InputMethodManager in = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                in.hideSoftInputFromWindow(view.getApplicationWindowToken(), 0);
            });
        }
    }

    private void setItemInIssueSpinner(Spinner spinnerIssue) {

        Issue obj = new Issue();
        obj.setIssueTitle(getString(R.string.select_issue));
        issueNameList = LocalDatabase.getInstance().getIssueTitle();
        issueNameList.add(0, obj);
        if (issueNameList != null && !issueNameList.isEmpty()) {
            issueSearchTypeAdapter = new IssueSearchTypeAdapter(getActivity(),
                    R.layout.spinner_row_issue_type, R.id.textView_IssueType, issueNameList);
        }

        spinnerIssue.setAdapter(issueSearchTypeAdapter);
        spinnerIssue.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // projectName = spinnerIssueProjectVise.getSelectedItem().toString();
                Issue type;
                type = issueNameList.get(i);
                projectName = type.getProjectName();
                issueId = String.valueOf(type.getIssueId());
                LogUtil.printLog(TAG, "" + issueId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }

    private void setItemInCategoryViseSpinner(final Spinner spinnerIssueCategoryVise) {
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
        spinnerIssueCategoryVise.setAdapter(issueManageTagAdapter);
        spinnerIssueCategoryVise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // projectName = spinnerIssueProjectVise.getSelectedItem().toString();
                ManageTag type;
                type = manageTagList.get(i);
                categoryType = type.getName();
                LogUtil.printLog(TAG, "CategoryType : " + categoryType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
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
                Project type;
                type = projectInfoList.get(i);
                projectName = type.getProjectName();
                projectId = type.getProjectId();
                LogUtil.printLog(TAG, "ProjectId : " + projectId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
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
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void setItemInAssignToViseSpinner(final Spinner spinnerAssignTo) {

        List<Issue> assignToList;
        assignToList = LocalDatabase.getInstance().getAssignToFromIssueTable();
        if (assignToList != null && !assignToList.isEmpty()) {
            issueAssignToAdapter = new IssueAssignToAdapter(getActivity(),
                    R.layout.spinner_row_issue_type, R.id.textView_IssueType, assignToList);
        }

        // Applying the adapter to our spinner
        spinnerAssignTo.setAdapter(issueAssignToAdapter);
        //spinnerAssignTo.setOnItemSelectedListener(getActivity());

    /*    Issue obj=new Issue();
        obj.setIssueAssignTo(getString(R.string.select_project));

        projectInfoList= LocalDatabase.getInstance().getProject();
        projectInfoList.add(0,obj);

        if(projectInfoList!=null && !projectInfoList.isEmpty()){
            issueProjectTypeAdapter = new IssueProjectTypeAdapter(getActivity(),
                    R.layout.spinner_row_issue_type, R.id.textView_IssueType, projectInfoList);
        }

        spinnerIssueProjectVise.setAdapter(issueProjectTypeAdapter);
        spinnerIssueProjectVise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // projectName = spinnerIssueProjectVise.getSelectedItem().toString();
                Project type;
                type=projectInfoList.get(i);
                projectName=type.getProjectName();
                projectId= String.valueOf(type.getProjectId());
                LogUtil.printLog(TAG,""+projectId);
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });*/
    }

    public void initAdapter() {
        layoutManager = new LinearLayoutManager(getActivity());
        issueListRecyclerIssue.setLayoutManager(layoutManager);
        issueListRecyclerIssue.setNestedScrollingEnabled(false);
        issueListAdapter = new IssueListAdapterForAllIssue(getActivity());
        issueListAdapter.setIssueInfoList(mIssueInfoList, mGeneralCustomization);
        issueListRecyclerIssue.setAdapter(issueListAdapter);
        getIssueInfoListFromDatabase();
        issueListAdapter.setListener(new IssueListAdapterForAllIssue.IssueListListener() {
            @Override
            public void bookInfo(Project projectInfo) {

            }

            @Override
            public void itemClick(int position, View view, List<Project> projectInfoList) {

            }

            @Override
            public void issueEditDelete(Issue issueInfo, LinearLayout llContextMenu, int position) {
                //showContextMenu(issueInfo, llContextMenu, position);
                showDialog(issueInfo);
                Util.hideSoftKeyBoard(getActivity(), getView());
            }

            @Override
            public void issueDetail(Issue issue) {
                LogUtil.printLog(TAG, "click");
                IssueDetailFragment issueDetail = new IssueDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(IssueDetailFragment.ISSUE_DETAIL, issue);
                bundle.putString("from", "issue_list");
                issueDetail.setArguments(bundle);

                Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        issueDetail, Constant.TAG_ISSUE_DETAIL_ISSUE);
            }
        });
    }

    private void showDialog(final Issue issueInfo) {
        copyIssueInfo = issueInfo;
        LinearLayout llPopUp1, llPopUp2, llPopUp3, llPopUp4, removeDialog;
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        LinearLayout viewGroup = mActivity.findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) mActivity
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout;
        if (layoutInflater != null) {
            layout = layoutInflater.inflate(R.layout.custom_popup_menu2, viewGroup);
            builder.setView(layout);
            llPopUp1 = layout.findViewById(R.id.llOnePopup);
            llPopUp2 = layout.findViewById(R.id.llTwoPopup);
            llPopUp3 = layout.findViewById(R.id.llThreePopup);
            llPopUp4 = layout.findViewById(R.id.llFourPopup);
            removeDialog = layout.findViewById(R.id.removediaolg);

            llPopUp1.setOnClickListener(view -> {
                mAlertDialog.dismiss();
                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);

                Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        editProject, Constant.TAG_EDIT_ISSUE);


            /*EditIssueDetail editProject = new EditIssueDetail();
            Bundle bundle = new Bundle();
            bundle.putSerializable(EditIssueDetail.EDIT_ISSUE, issueInfo);
            editProject.setArguments(bundle);

            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                    editProject, Constant.TAG_EDIT_ISSUE);
*/
/*

            AddNewIssueFragment addNewIssue = new AddNewIssueFragment();
            Bundle bundle = new Bundle();
            bundle.putString("issueType","issue_edit");
            bundle.putSerializable(AddNewIssueFragment.EDIT_ISSUE, issueInfo);
            addNewIssue.setArguments(bundle);
            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                    addNewIssue, Constant.TAG_ADD_NEW_ISSUE);
*/
            });

            llPopUp2.setOnClickListener(view -> {
                showConfirmDialog(issueInfo);
                mAlertDialog.dismiss();
            });


            llPopUp3.setOnClickListener(view -> {
                mAlertDialog.dismiss();
                //File filePath = new File(issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName());
            /*Intent shareIntent = new Intent();
            shareIntent.setAction(Intent.ACTION_SEND);
            shareIntent.putExtra(Intent.EXTRA_TEXT, "share text");
            shareIntent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(new File(String.valueOf(filePath))));

            shareIntent.setType("image*//*"); //"image*//*" or "image/jpeg", etc
            //shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            startActivity(Intent.createChooser(shareIntent, "send"));*/

           /* Intent intent = new Intent();
            intent.setAction(Intent.ACTION_SEND_MULTIPLE);
            intent.putExtra(Intent.EXTRA_SUBJECT, "Here are some files.");
            intent.setType("image/jpeg"); *//* This example is sharing jpeg images. *//*

            ArrayList<Uri> files = new ArrayList<Uri>();

            File file1 = new File(issueInfo.getIssueImagePathOne());
            Uri uri = Uri.fromFile(file1);
            files.add(uri);

            File file2 = new File(issueInfo.getIssueImagePathTwo());
            Uri uri2 = Uri.fromFile(file2);
            files.add(uri2);
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, files);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);*/

                final Intent emailIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
                emailIntent.setType("text/plain");
           /* emailIntent.putExtra(android.content.Intent.EXTRA_EMAIL,
                    new String[]{"android.test@gmail.com"});*/
            /*emailIntent.putExtra(android.content.Intent.EXTRA_CC,
                    new String[]{emailCC});*/
                String issueCreateDate = Util.convertDateDDMMYY(mGeneralCustomization.getLabelDateFormat(), issueInfo.getIssueDateRaised());
                String issueDueDate = Util.convertDateDDMMYY(mGeneralCustomization.getLabelDateFormat(), issueInfo.getIssueDateFix());


                emailIntent.putExtra(Intent.EXTRA_TEXT, "Title - " + issueInfo.getIssueTitle() + "\n" + mGeneralCustomization.getLabelRasidDate() + " - " + issueCreateDate + "\n" + mGeneralCustomization.getLabelDueDate() + " - " + issueDueDate + "\n" + mGeneralCustomization.getLabelAssignTo() + " - " + issueInfo.getIssueAssignTo() + "\nStatus - " + issueInfo.getIssueStatus() + "\nDescription - " + issueInfo.getIssueDes());
                //has to be an ArrayList
                List<String> filePaths = new ArrayList<>();
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathOne()) && issueInfo.getIssueImagePathOne() != null)
                    filePaths.add(issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName());
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathTwo()) && issueInfo.getIssueImagePathTwo() != null)
                    filePaths.add(issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName());
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathThree()) && issueInfo.getIssueImagePathThree() != null)
                    filePaths.add(issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName());
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathFour()) && issueInfo.getIssueImagePathFour() != null)
                    filePaths.add(issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName());
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathFive()) && issueInfo.getIssueImagePathFive() != null)
                    filePaths.add(issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName());
                ArrayList<Uri> uris = new ArrayList<>();
                //convert from paths to Android friendly Parcelable Uri's
                for (int i = 0; i < filePaths.size(); i++) {
                    String file = filePaths.get(i);
                    // copy internal file to the external storage of the device
                    String dstPath = Environment.getExternalStorageDirectory() + "/Audit_Assistant/";
                    File fileIn = new File(file);
                    File dscFile = new File(dstPath);
                    try {
                        File expFile = exportFile(fileIn, dscFile, i);
                        //File fileIn = new File(file);
                        Uri u = Uri.fromFile(expFile);
                        //Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", fileIn);
                        uris.add(u);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                emailIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
                startActivityForResult(Intent.createChooser(emailIntent, "Send mail..."), 007);
            });

            llPopUp4.setOnClickListener(view -> {
                mAlertDialog.dismiss();
                copyIssue();
            });

            removeDialog.setOnClickListener(view -> mAlertDialog.dismiss());
        }

        //Creating dialog box
        mAlertDialog = builder.create();
        mAlertDialog.show();
    }

    private void showContextMenu(final Issue issueInfo, LinearLayout llContextMenu, final int position) {
        int[] location = new int[2];
        llContextMenu.getLocationOnScreen(location);
        //Initialize the Point with x, and y positions
        point = new Point();
        point.x = location[0];
        point.y = location[1];

        showPopup(requireActivity(), point, issueInfo, position);
    }

    private void showPopup(FragmentActivity context, Point p, final Issue issueInfo, final int position) {
        int popupWidth = 430;

        LinearLayout llPopUp1, llPopUp2, llPopUp3, llPopUp4;
        copyIssueInfo = issueInfo;

        // Inflate the popup_layout.xml
        LinearLayout viewGroup = context.findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = layoutInflater.inflate(R.layout.custom_popup_menu, viewGroup);

        // Creating the PopupWindow
        popup = new PopupWindow(context);
        popup.setContentView(layout);
        popup.setWidth(popupWidth);
        //popup.setHeight(popupHeight);
        //popup.setFocusable(true);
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

        llPopUp1.setOnClickListener(view -> {
            popup.dismiss();
            EditIssue editProject = new EditIssue();
            Bundle bundle = new Bundle();
            bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
            editProject.setArguments(bundle);

            Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                    editProject, Constant.TAG_EDIT_ISSUE);


            /*EditIssueDetail editProject = new EditIssueDetail();
            Bundle bundle = new Bundle();
            bundle.putSerializable(EditIssueDetail.EDIT_ISSUE, issueInfo);
            editProject.setArguments(bundle);

            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                    editProject, Constant.TAG_EDIT_ISSUE);
*/
/*

            AddNewIssueFragment addNewIssue = new AddNewIssueFragment();
            Bundle bundle = new Bundle();
            bundle.putString("issueType","issue_edit");
            bundle.putSerializable(AddNewIssueFragment.EDIT_ISSUE, issueInfo);
            addNewIssue.setArguments(bundle);
            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                    addNewIssue, Constant.TAG_ADD_NEW_ISSUE);
*/
        });

        llPopUp2.setOnClickListener(view -> {
            showConfirmDialog(issueInfo);
            popup.dismiss();
        });

        llPopUp3.setOnClickListener(view -> {
            popup.dismiss();
            final Intent emailIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
            emailIntent.setType("text/plain");
            String issueCreateDate = Util.convertDateDDMMYY(mGeneralCustomization.getLabelDateFormat(), issueInfo.getIssueDateRaised());
            String issueDueDate = Util.convertDateDDMMYY(mGeneralCustomization.getLabelDateFormat(), issueInfo.getIssueDateFix());
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Title - " + issueInfo.getIssueTitle() + "\n" + mGeneralCustomization.getLabelRasidDate() + " - " + issueCreateDate + "\n" + mGeneralCustomization.getLabelDueDate() + " - " + issueDueDate + "\n" + mGeneralCustomization.getLabelAssignTo() + " - " + issueInfo.getIssueAssignTo() + "\nStatus - " + issueInfo.getIssueStatus() + "\nDescription - " + issueInfo.getIssueDes());
            //has to be an ArrayList
            List<String> filePaths = new ArrayList<>();
            if (!TextUtils.isEmpty(issueInfo.getIssueImagePathOne()))
                filePaths.add(issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName());
            if (!TextUtils.isEmpty(issueInfo.getIssueImagePathTwo()))
                filePaths.add(issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName());
            ArrayList<Uri> uris = new ArrayList<>();
            //convert from paths to Android friendly Parcelable Uri's
            for (int i = 0; i < filePaths.size(); i++) {
                String file = filePaths.get(i);
                // copy internal file to the external storage of the device
                String dstPath = Environment.getExternalStorageDirectory() + "/temp/";
                File fileIn = new File(file);
                File dscFile = new File(dstPath);
                try {
                    File expFile = exportFile(fileIn, dscFile, i);
                    //File fileIn = new File(file);
                    // Uri u = Uri.fromFile(expFile);
                    if (expFile != null) {
                        Uri uri = FileProvider.getUriForFile(requireActivity(), requireActivity().getApplicationContext().getPackageName() + ".provider", expFile);
                        uris.add(uri);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            emailIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            startActivityForResult(Intent.createChooser(emailIntent, "Send mail..."), 007);
        });

        llPopUp4.setOnClickListener(view -> {
            popup.dismiss();
            copyIssue();
        });
    }

    private void copyIssue() {
        new CopyIssueInfoTask().execute("copy_issue");
    }

    private void updateProjectIssueCount() {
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
    }

    private File exportFile(File src, File dst, int i) throws IOException {

        //if folder does not exist
        if (!dst.exists()) {
            if (!dst.mkdir()) {
                return null;
            }
        }

        File expFile = new File(dst.getPath() + File.separator + "IMG_" + i + ".jpg");

        try (FileChannel inChannel = new FileInputStream(src).getChannel(); FileChannel outChannel = new FileOutputStream(expFile).getChannel()) {
            inChannel.transferTo(0, inChannel.size(), outChannel);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return expFile;
    }

    private void deleteSnagApi(int projectId, String issueId, Issue issueInfo) {
        final DeleteSnagRequest mProject = new DeleteSnagRequest();
        mProject.setItemId(Integer.parseInt(issueId));
        mProject.setProjectId(projectId);

        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<DeleteSnagReponse> call = customerDetailAPI.deleteSnagOnServer(mProject);
        call.enqueue(new Callback<DeleteSnagReponse>() {
            @Override
            public void onResponse(@NonNull Call<DeleteSnagReponse> call, @NonNull retrofit2.Response<DeleteSnagReponse> response) {
                try {
                    //dismissProgressDialog();
                    if (response.body() != null) {
                        DeleteSnagReponse addRecordResponse = response.body();
                        // Toast.makeText(getContext(),statusAddRec, Toast.LENGTH_SHORT).show();
                        if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            // Toast.makeText(getContext(),addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            LocalDatabase.getInstance().deleteIssueInfo(issueInfo.getIssueId());
                            mIssueInfoList = LocalDatabase.getInstance().getAllIssue();
                            issueListAdapter.setNewList(mIssueInfoList);
//                            issueListAdapter.remove(issueListAdapter.getItem(position));
//                            issueInfoList.remove(position);
//                            issueListRecyclerIssue.removeViewAt(position);
//                            issueListAdapter.notifyItemRemoved(position);
//                            issueListAdapter.notifyItemRangeChanged(position, issueInfoList.size());

                            try {
                                // delete issue image one
                                String pathOne = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
                                LogUtil.printLog(TAG, "image path " + pathOne);
                                deleteOldImageFile(pathOne);
                                // delete issue image Two
                                String pathTwo = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
                                LogUtil.printLog(TAG, "image path " + pathTwo);
                                deleteOldImageFile(pathTwo);
                                // delete issue image Three
                                String pathThree = issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName();
                                LogUtil.printLog(TAG, "image path " + pathThree);
                                deleteOldImageFile(pathThree);
                                // delete issue image Four
                                String pathFour = issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName();
                                LogUtil.printLog(TAG, "image path " + pathFour);
                                deleteOldImageFile(pathFour);
                                // delete issue image Five
                                String pathFive = issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName();
                                LogUtil.printLog(TAG, "image path " + pathFive);
                                deleteOldImageFile(pathFive);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            updateProjectListCounter();
                        } else {
                            LogUtil.printLog("delete fail", "delete fail" + response.body());
                        }
                    } /*else {
                        //setError(inputMobileLayout, getString(R.string.invalid_phone_number));
                        //Util.showToastMessage(LoginActivity.this, getString(R.string.api_not_responding));
                    }*/
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<DeleteSnagReponse> call, @NonNull Throwable t) {
                // dismissProgressDialog();
                Toast.makeText(getContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });

// public void showSnakeBar(String message) {
        //        Snackbar.make(getActivity().findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
        //    }
        //   }
    }

    private void showConfirmDialog(final Issue issueInfo) {

        //Util.hideKeyBoard(getActivity());
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity(), R.style.MyDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        builder.setMessage(getString(R.string.confirm_delete_msg) + " " + issueInfo.getIssueTitle() + "?");
        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                (dialog, which) -> {
                    dialog.dismiss();
                    // positive button logic
                    // Util.hideKeyBoard(getActivity());
                    requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    if (NetworkCheck.isInternetAvailable(requireActivity())) {
                        //if(issueInfo.getSnagStatus()==1) {
                        Issue issues = LocalDatabase.getInstance().getIssueByIssueId(issueInfo.getIssueId());
                        if (issues.getIssueItemId() != null) {
                            deleteSnagApi(issueInfo.getProjectId(), issues.getIssueItemId(), issueInfo);
                        }
                        //  }
                    } else {
                        showSnakeBar(getString(R.string.check_internet_Server));
                        // public void showSnakeBar(String message) {
                        //        Snackbar.make(getActivity().findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
                        //    }
                    }
                    // List<Project> projects = LocalDatabase.getInstance().getProjectIdbyId(issueInfo.getProjectId());


                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                (dialog, which) -> {
                    // negative button logic
                    dialog.dismiss();
                    //Util.hideKeyBoard(getActivity());
                    // Util.hideKeyBoard(getActivity());
                });

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();
    }

    public void showSnakeBar(String message) {
        Snackbar.make(requireActivity().findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
    }

    private void updateProjectListCounter() {
        FragmentManager fm = requireActivity().getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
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
    public void onResume() {
        super.onResume();
    }

    public void getIssueInfoListFromDatabase() {
        new ProjectInfoListTask().execute();
    }

    @Override
    public void onDestroyView() {
        // Toast.makeText(getActivity(), "FRAGMENT: onDestroyView", Toast.LENGTH_SHORT).show();
        super.onDestroyView();
    }

    @SuppressLint("RestrictedApi")
    @OnClick({R.id.fab_AddNewIssue_IssueList, R.id.fab_BackToIssueList, R.id.ll_SearchIssueList})
    public void onClick(View view) {
        try {

            switch (view.getId()) {
                case R.id.fab_AddNewIssue_IssueList:
                    AddNewIssueFragment addNewIssue = new AddNewIssueFragment();
                    Bundle bundle = new Bundle();
                    bundle.putString("from", "FragmentIssue");
                    bundle.putString("issueType", "issue_add");
                    addNewIssue.setArguments(bundle);
                    Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                            addNewIssue, Constant.TAG_ADD_NEW_ISSUE);
                    break;

                case R.id.fab_BackToIssueList:
                    fabAddNewIssue.setVisibility(View.VISIBLE);
                    fabBackToIssueList.setVisibility(View.GONE);
                    issueListAdapter.setIssueInfoList(mIssueInfoList, mGeneralCustomization);
                    issueListRecyclerIssue.setAdapter(issueListAdapter);
                    issueListAdapter.notifyDataChanged();
                    break;

                case R.id.ll_SearchIssueList:
                    showAdvanceSearchDialog();
                    break;

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.mActivity = (Activity) context;
        this.mContext = context;
    }

    public void storeImageFromUrl(String imageUri,String imageStorePath,String imageFileName){
        Glide.with(requireContext())
                .asBitmap()
                .load(imageUri)
                .override(600, 200)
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
    }

    public void sleep1Sec(){
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class CopyIssueInfoTask extends AsyncTask<String, Void, String> {
        CopyIssueInfoTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("copy_issue")) {
                Issue issueObj = new Issue();
                issueObj.setIssueTitle(copyIssueInfo.getIssueTitle() + " Copy");
                issueObj.setIssueAssignTo(copyIssueInfo.getIssueAssignTo());
                issueObj.setIssueStatus("0");
                issueObj.setIssueCategory(copyIssueInfo.getIssueCategory());
                issueObj.setIssueDateRaised(copyIssueInfo.getIssueDateRaised());
                issueObj.setIssueDateFix(copyIssueInfo.getIssueDateFix());
                issueObj.setIssueDes(copyIssueInfo.getIssueDes());
                issueObj.setProjectId(copyIssueInfo.getProjectId());
                issueObj.setProjectName(copyIssueInfo.getProjectName());

                if (copyIssueInfo.getIssueImageOneName() != null) {
                    if (copyIssueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
                        issueObj.setIssueImageOneName("issueImageOne");
                    } else {
                        String imageFileNameOne = getImageName();
                        issueObj.setIssueImageOneName(imageFileNameOne);

                        String imageStorePathOne = Util.getImageStorePath(requireActivity(), mGeneralCustomization.getInternalPath(), imageFileNameOne);
                        LogUtil.printLog(TAG, "imageStorePath" + imageStorePathOne);
                        issueObj.setIssueImagePathOne(imageStorePathOne);

                        // copy image from server
                        if (copyIssueInfo.getIssueImagePathOne().contains("http")) {
                            storeImageFromUrl(copyIssueInfo.getIssueImagePathOne(),imageStorePathOne,imageFileNameOne);
                        } else {
                            // Copy image when file is available in local
                            File sourceFilePathOne = new File(copyIssueInfo.getIssueImagePathOne(), copyIssueInfo.getIssueImageOneName());
                            File destFilePathOne = new File(imageStorePathOne, imageFileNameOne);
                            try {
                                copyImage(sourceFilePathOne, destFilePathOne);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }

                sleep1Sec();

                if (copyIssueInfo.getIssueImageTwoName() != null) {
                    if (copyIssueInfo.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
                        issueObj.setIssueImageTwoName("issueImageTwo");
                    } else {
                        String imageFileNameTwo = getImageName();
                        issueObj.setIssueImageTwoName(imageFileNameTwo);

                        String imageStorePathTwo = Util.getImageStorePath(requireActivity(), mGeneralCustomization.getInternalPath(), imageFileNameTwo);
                        LogUtil.printLog(TAG, "imageStorePath" + imageStorePathTwo);
                        issueObj.setIssueImagePathTwo(imageStorePathTwo);

                        // copy image from server
                        if (copyIssueInfo.getIssueImagePathTwo().contains("http")) {
                            storeImageFromUrl(copyIssueInfo.getIssueImagePathTwo(),imageStorePathTwo,imageFileNameTwo);
                        } else {
                            // Copy image when file is available in local
                            File sourceFilePathTwo = new File(copyIssueInfo.getIssueImagePathTwo(), copyIssueInfo.getIssueImageTwoName());
                            File destFilePathTwo = new File(imageStorePathTwo, imageFileNameTwo);
                            try {
                                copyImage(sourceFilePathTwo, destFilePathTwo);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }

                sleep1Sec();

                if (copyIssueInfo.getIssueImageThreeName() != null) {
                    if (copyIssueInfo.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                        issueObj.setIssueImageThreeName("issueImageThree");

                    } else {
                        String imageFileNameThree = getImageName();
                        issueObj.setIssueImageThreeName(imageFileNameThree);

                        String imageStorePathThree = Util.getImageStorePath(requireActivity(), mGeneralCustomization.getInternalPath(), imageFileNameThree);
                        issueObj.setIssueImagePathThree(imageStorePathThree);

                        // copy image from server
                        if (copyIssueInfo.getIssueImagePathThree().contains("http")) {
                            storeImageFromUrl(copyIssueInfo.getIssueImagePathThree(),imageStorePathThree,imageFileNameThree);
                        } else {
                            // Copy image when file is available in local
                            File sourceFilePathThree = new File(copyIssueInfo.getIssueImagePathThree(), copyIssueInfo.getIssueImageThreeName());
                            File destFilePathThree = new File(imageStorePathThree, imageFileNameThree);
                            try {
                                copyImage(sourceFilePathThree, destFilePathThree);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }

                sleep1Sec();

                if (copyIssueInfo.getIssueImageFourName() != null) {
                    if (copyIssueInfo.getIssueImageFourName().equalsIgnoreCase("issueImageFour")) {
                        issueObj.setIssueImageFourName("issueImageFour");
                    } else {
                        String imageFileNameFour = getImageName();
                        issueObj.setIssueImageFourName(imageFileNameFour);

                        String imageStorePathFour = Util.getImageStorePath(requireActivity(), mGeneralCustomization.getInternalPath(), imageFileNameFour);
                        issueObj.setIssueImagePathFour(imageStorePathFour);

                        // copy image from server
                        if (copyIssueInfo.getIssueImagePathFour().contains("http")) {
                            storeImageFromUrl(copyIssueInfo.getIssueImagePathFour(),imageStorePathFour,imageFileNameFour);
                        } else {
                            // Copy image when file is available in local
                            File sourceFilePathFour = new File(copyIssueInfo.getIssueImagePathFour(), copyIssueInfo.getIssueImageFourName());
                            File destFilePathFour = new File(imageStorePathFour, imageFileNameFour);
                            try {
                                copyImage(sourceFilePathFour, destFilePathFour);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }

                sleep1Sec();

                if (copyIssueInfo.getIssueImageFiveName() != null) {
                    if (copyIssueInfo.getIssueImageFiveName().equalsIgnoreCase("issueImageFive")) {
                        issueObj.setIssueImageFiveName("issueImageFive");
                    } else {
                        String imageFileNameFive = getImageName();
                        issueObj.setIssueImageFiveName(imageFileNameFive);

                        String imageStorePathFive = Util.getImageStorePath(requireActivity(), mGeneralCustomization.getInternalPath(), imageFileNameFive);
                        issueObj.setIssueImagePathFive(imageStorePathFive);

                        // copy image from server
                        if (copyIssueInfo.getIssueImagePathFive().contains("http")) {
                            storeImageFromUrl(copyIssueInfo.getIssueImagePathFive(),imageStorePathFive,imageFileNameFive);
                        } else {
                            // Copy image when file is available in local
                            File sourceFilePathFive = new File(copyIssueInfo.getIssueImagePathFive(), copyIssueInfo.getIssueImageFiveName());
                            File destFilePathFive = new File(imageStorePathFive, imageFileNameFive);
                            try {
                                copyImage(sourceFilePathFive, destFilePathFive);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
                LocalDatabase.getInstance().addProjectIssue(issueObj);
            }
            return "Issue copied";
        }

        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            dismissProgressDialog();
            try {
                issueListAdapter.setIssueInfoList(mIssueInfoList, mGeneralCustomization);
                issueListAdapter.notifyDataSetChanged();
                getIssueInfoListFromDatabase();
                updateProjectIssueCount();

                /*getIssueInfoListFromDB();
                updateProjectListIssueCount();
                updateProjectIssueList();
                textViewTotalIssue.setText(String.valueOf(issueInfoList.size()));*/

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class ProjectInfoListTask extends AsyncTask<Void, Void, List<Issue>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected List<Issue> doInBackground(Void... voids) {
            mIssueInfoList = LocalDatabase.getInstance().getAllIssue();
            return mIssueInfoList;
        }

        protected void onPostExecute(List<Issue> issueInfoList) {
            LogUtil.printLog(TAG, "" + issueInfoList.size());
            super.onPostExecute(issueInfoList);

            if (!issueInfoList.isEmpty()) {
                issueListRecyclerIssue.setVisibility(View.VISIBLE);
                rlEmpty.setVisibility(View.GONE);
                issueListAdapter.setIssueInfoList(issueInfoList, mGeneralCustomization);
                issueListAdapter.notifyDataSetChanged();

            } else {
                rlEmpty.setVisibility(View.VISIBLE);
                issueListRecyclerIssue.setVisibility(View.GONE);
                String emptyStr = "There are no " + mGeneralCustomization.getLabelIssueLabelPlural() +
                        " added yet. Please Tap on “+” button to add new " +
                        mGeneralCustomization.getLabelIssueLabel() + ".";
                text_empty.setText(emptyStr);
            }
            dismissProgressDialog();
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class IssueInfoListTask extends AsyncTask<Void, Void, List<Issue>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected List<Issue> doInBackground(Void... voids) {
            try {
                assignToStr = autoCompleteTextViewAssignTo.getText().toString();
                LogUtil.printLog(TAG, "" + statusType + " " + projectName + "" + categoryType + " " + projectId + " " + assignToStr);
                mFilteredIssueInfoList = LocalDatabase.getInstance().getAllFilteredIssue(requireActivity(), statusType, assignToStr, projectId, categoryType);

            } catch (Exception e) {
                e.printStackTrace();
            }
            return mFilteredIssueInfoList;
        }

        @SuppressLint("RestrictedApi")
        protected void onPostExecute(List<Issue> filteredIssueInfoList) {
            LogUtil.printLog(TAG, "" + filteredIssueInfoList.size());
            super.onPostExecute(filteredIssueInfoList);

            statusType = "";
            projectId = 0;
            projectName = "";
            categoryType = "";
            assignToStr = "";

            if (!filteredIssueInfoList.isEmpty()) {
                issueListAdapter.setIssueInfoList(filteredIssueInfoList, mGeneralCustomization);
                issueListAdapter.notifyDataSetChanged();

                fabAddNewIssue.setVisibility(View.GONE);
                fabBackToIssueList.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(getActivity(), "No match found", Toast.LENGTH_SHORT).show();
            }
            dismissProgressDialog();
        }
    }
}
