package com.construction_site_inspection.fragment;


import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import androidx.annotation.Nullable;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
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

import com.construction_site_inspection.adapter.IssueListAdapterForAllIssue;
import com.construction_site_inspection.model.ManageStatus;
import com.construction_site_inspection.util.UserPreferences;
import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;
import com.construction_site_inspection.R;
import com.construction_site_inspection.adapter.IssueAssignToAdapter;
import com.construction_site_inspection.adapter.IssueManageTagAdapter;
import com.construction_site_inspection.adapter.IssueProjectTypeAdapter;
import com.construction_site_inspection.adapter.IssueSearchTypeAdapter;
import com.construction_site_inspection.adapter.IssueStatusTypeAdapter;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.ManageTag;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.util.Util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class FragmentIssue extends BaseFragment {

    @BindView(R.id.root_layout_issue)
    LinearLayout rootLayout;

    @BindView(R.id.ll_SearchIssueList)
    LinearLayout llSearchIssueList;


    @BindView(R.id.issuelist_RecyclerIssue)
    FastScrollRecyclerView issueListRecyclerIssue;


    @BindView(R.id.textViewIssueListTitle)
    public TextView textViewIssueListTitle;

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

    private List<Issue> issueInfoList = new ArrayList<>();
    private List<Issue> filterdIssueInfoList = new ArrayList<>();
    List<Project> projectInfoList = new ArrayList<>();
    List<Issue> issueNameList = new ArrayList<>();
    List<ManageTag> manageTagList = new ArrayList<>();
    List<ManageStatus> manageStatusList = new ArrayList<>();

    View view;
    boolean isVisited = false;

    IssueStatusTypeAdapter issueStatusTypeAdapter, issueCategoryTypeAdapter;
    IssueProjectTypeAdapter issueProjectTypeAdapter;
    IssueAssignToAdapter issueAssignToAdapter;
    IssueSearchTypeAdapter issueSearchTypeAdapter;
    IssueManageTagAdapter issueManageTagAdapter;

    String statusType = "";
    int projectId = 0;
    String projectName = "";
    String categoryType = "";
    Point p;
    PopupWindow popup;
    GeneralCustomization obj;
    String assignToStr = "";
    String issueId = "";
    private SharedPreferences.Editor editor;
    Issue copyIssueInfo;
    AutoCompleteTextView autoCompleteTextViewAssignTo;
    private  AlertDialog alert ;
    private Activity activity;
    private Context context;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
        Log.e("calling1","okkkkkk");


        editor = Root.getDefaultAppSharedPreferences(getActivity()).edit();
        editor.putString(Constant.TAP_TARGET_ISSUE, "status");
        editor.commit();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.issue_list, container, false);
        ButterKnife.bind(this, view);
     // Util.hideKeyBoard(getActivity());
        Util.hideSoftKeyBoard(getActivity(),view);
        Log.e("calling2","okkkkkk");
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        obj = new GeneralCustomization();
        obj = Util.getIssueLable(getActivity());
        textViewIssueListTitle.setText(obj.getLabelIssueLabelPlural());

        if(UserPreferences.getBooleanValue(Constant.IS_UPDATED,false)){
            textViewIssueListTitle.setText(obj.getLabelIssueLabelPlural());
        }else{
            textViewIssueListTitle.setText(getString(R.string.snags));
        }

        Log.e("calling3","okkkkkk");
        initAdapter();

        issueListRecyclerIssue.addOnScrollListener(new RecyclerView.OnScrollListener(){
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy){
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
            Log.d("data", "setUserVisibleHint" + isVisited);
            if (AddNewIssueFragment.issueInsert.equalsIgnoreCase("yes") ||
                    SettingGeneralCustomization.settingChangeIssueList == true || ProjectList.deleteProject.equalsIgnoreCase("yes")) {
                obj = new GeneralCustomization();
                obj = Util.getIssueLable(getActivity());
                getIssueInfoListFromDatabase();
                AddNewIssueFragment.issueInsert = "no";
                SettingGeneralCustomization.settingChangeIssueList = false;
                ProjectList.deleteProject = "no";
                //MyAnimalDetail.update="no";
            }
        } else if (isVisited) {
            isVisited = false;
            Log.d("data", "setUserVisibleHint" + isVisited);
        }

    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Log.d("data", "Fragment issue screen call");
        Util.hideSoftKeyBoard(getActivity());


    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        int id = item.getItemId();
        if (id == R.id.action_menu_addvance_search_issue) {
            Toast.makeText(getActivity(), getString(R.string.advance_search), Toast.LENGTH_SHORT).show();
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAdvanceSearchDialog() {
        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.issue_advance_search_dialog);
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogFullScreen;
        dialog.show();
        LinearLayout ll_AdvanceDialogDismiss = (LinearLayout) dialog.findViewById(R.id.ll_AdvanceDialogDismiss);
        ll_AdvanceDialogDismiss.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        // TextView textViewLabelIssue=(TextView)dialog.findViewById(R.id.textViewLabelAdvanceSearchIssue);
        TextView textViewLabelStatus = (TextView) dialog.findViewById(R.id.textViewLabelAdvanceSearchIssueStatus);
        TextView textViewLabelAssignTo = (TextView) dialog.findViewById(R.id.textViewLabelAdvanceSearchAssignTo);

        //  textViewLabelIssue.setText(obj.getLabelIssueLabel());
        textViewLabelStatus.setText(obj.getLabelIssueLabel() + " "+getString(R.string.status));
        textViewLabelAssignTo.setText(obj.getLabelAssignTo());
        // Spinner spinnerIssue=(Spinner)dialog.findViewById(R.id.spinner_SearchIssueVise);
        Spinner spinnerIssueStatus = (Spinner) dialog.findViewById(R.id.spinner_SearchIssueStatus);
        Spinner spinnerIssueProjectVise = (Spinner) dialog.findViewById(R.id.spinner_SearchIssueProjectVise);
        Spinner spinnerIssueCategoryVise = (Spinner) dialog.findViewById(R.id.spinner_SearchIssueCategoryVise);
        //Spinner spinnerAssignToVise=(Spinner)dialog.findViewById(R.id.spinner_SearchIssueAssignToVise);
        autoCompleteTextViewAssignTo = (AutoCompleteTextView) dialog.findViewById(R.id.autocompleteTextView_AssignTo);
        autoCompleteTextViewAssignTo.setThreshold(1);

        setAdvanceSearchSpinner(spinnerIssueStatus, spinnerIssueProjectVise, spinnerIssueCategoryVise, autoCompleteTextViewAssignTo);

        Button buttonYes = (Button) dialog.findViewById(R.id.btn_AdvanceSearch);
        buttonYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("data", "" + categoryType + " " + projectId + "" + statusType);
                new IssueInfoListTask().execute();
                dialog.dismiss();
                Util.hideSoftKeyBoard(getActivity());
            }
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
        List<Issue> assignToList = new ArrayList<>();
        assignToList = LocalDatabase.getInstance().getAssignToFromIssueTable();
        if (assignToList != null && !assignToList.isEmpty()) {
            autoCompleteTextViewAssignTo.setAdapter(new ArrayAdapter<Issue>(getActivity(), android.R.layout.simple_list_item_1, assignToList));
            autoCompleteTextViewAssignTo.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Issue assignTo = (Issue) parent.getItemAtPosition(position);
                    Log.d("data", "assign to = " + assignTo.getIssueAssignTo());
                    assignToStr = autoCompleteTextViewAssignTo.getText().toString();

                    InputMethodManager in = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                    in.hideSoftInputFromWindow(view.getApplicationWindowToken(), 0);

                }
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
                Log.d("data", "" + issueId);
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
        Log.d("data", "manage tag " + manageTagList.size());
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
                Log.d("data", "" + projectId);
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
                Log.d("data", "" + projectId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }

    private void setItemInIssueTypeSpinner(final Spinner spinnerIssueStatus) {
        ManageStatus obj=new ManageStatus();
        obj.setName(getString(R.string.all));
        ManageStatus objNot=new ManageStatus();
        objNot.setName(getString(R.string.please_select));
        manageStatusList= LocalDatabase.getInstance().getStatus();
        manageStatusList.add(0,objNot);
        manageStatusList.add(manageStatusList.size(),obj);
        Log.d("data","manage tag "+manageStatusList.size());
        if(manageStatusList!=null && !manageStatusList.isEmpty()){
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
                type=manageStatusList.get(i);
                statusType = type.getName();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void setItemInAssignToViseSpinner(final Spinner spinnerAssignTo) {

        List<Issue> assignToList = new ArrayList<>();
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
                Log.d("data",""+projectId);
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
        issueListAdapter.setIssueInfoList(issueInfoList, obj);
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
                showdialog(issueInfo, llContextMenu, position);
                Util.hideSoftKeyBoard(getActivity(),getView());
            }

            @Override
            public void issueDetail(Issue issue) {
                Log.d("data", "click");
                IssueDetailFragment issueDetail = new IssueDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(IssueDetailFragment.ISSUE_DETAIL, issue);
                bundle.putString("from", "issue_list");
                issueDetail.setArguments(bundle);

                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        issueDetail, Constant.TAG_ISSUE_DETAIL_ISSUE);
            }
        });
    }

    private void showdialog(final Issue issueInfo, LinearLayout llConextMenu, final int position) {
        copyIssueInfo=issueInfo;
        LinearLayout llPopUp1, llPopUp2, llPopUp3,llPopUp4,removediaolg;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LinearLayout viewGroup =  activity.findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) activity
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = null;
        if (layoutInflater != null) {
            layout = layoutInflater.inflate(R.layout.custom_popup_menu2, viewGroup);
            builder.setView(layout);
            llPopUp1 = layout.findViewById(R.id.llOnePopup);
            llPopUp2 = layout.findViewById(R.id.llTwoPopup);
            llPopUp3 = layout.findViewById(R.id.llThreePopup);
            llPopUp4 = layout.findViewById(R.id.llFourPopup);
            removediaolg = layout.findViewById(R.id.removediaolg);


            llPopUp1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                    EditIssue editProject = new EditIssue();
                    Bundle bundle = new Bundle();
                    bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                    editProject.setArguments(bundle);

                    Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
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

                }
            });


            llPopUp2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showConfirmDialog(issueInfo, position);
                    alert.dismiss();

                }
            });


            llPopUp3.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();

                    File filePath = new File(issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName());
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
                startActivity(intent);

*/

                    final Intent emailIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
                    emailIntent.setType("text/plain");
               /* emailIntent.putExtra(android.content.Intent.EXTRA_EMAIL,
                        new String[]{"android.test@gmail.com"});*/
                /*emailIntent.putExtra(android.content.Intent.EXTRA_CC,
                        new String[]{emailCC});*/
                    String issueCreateDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),issueInfo.getIssueDateRaised());
                    String issueDueDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),issueInfo.getIssueDateFix());


                    emailIntent.putExtra(Intent.EXTRA_TEXT, "Title - " + issueInfo.getIssueTitle() + "\n" + obj.getLabelRasidDate() + " - " + issueCreateDate + "\n" + obj.getLabelDueDate() + " - " + issueDueDate + "\n" + obj.getLabelAssignTo() + " - " + issueInfo.getIssueAssignTo() + "\nStatus - " + issueInfo.getIssueStatus() + "\nDescription - " + issueInfo.getIssueDes());
                    //has to be an ArrayList
                    List<String> filePaths = new ArrayList<>();
                    if (!TextUtils.isEmpty(issueInfo.getIssueImagePathOne()) && issueInfo.getIssueImagePathOne()!= null)
                        filePaths.add(issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName());
                    if (!TextUtils.isEmpty(issueInfo.getIssueImagePathTwo()) && issueInfo.getIssueImagePathTwo()!= null )
                        filePaths.add(issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName());
                    if (!TextUtils.isEmpty(issueInfo.getIssueImagePathThree()) && issueInfo.getIssueImagePathThree()!= null)
                        filePaths.add(issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName());
                    if (!TextUtils.isEmpty(issueInfo.getIssueImagePathFour()) && issueInfo.getIssueImagePathFour()!= null)
                        filePaths.add(issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName());
                    if (!TextUtils.isEmpty(issueInfo.getIssueImagePathFive()) && issueInfo.getIssueImagePathFive()!= null)
                        filePaths.add(issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName());
                    ArrayList<Uri> uris = new ArrayList<Uri>();
                    //convert from paths to Android friendly Parcelable Uri's
                    for (int i = 0; i < filePaths.size(); i++) {
                        String file = filePaths.get(i);
                        Log.d("file path ",file);
                        // copy internal file to the external storage of the device
//                        String dstPath = Environment.getExternalStorageDirectory() + "/Audit_Assistant/";
                        String dstPath =getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Audit_Assistant/";
                        Log.d("dstPath path ",dstPath);
                        File fileIn = new File(file);
                        File dscFile = new File(dstPath);
                        try {
                            File expFile = exportFile(fileIn, dscFile, i);
                            //File fileIn = new File(file);
                           // Uri u = Uri.fromFile(expFile);
                            //Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", fileIn);
                            Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", expFile);
                            uris.add(u);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    emailIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);


                    try {
                        startActivityForResult(Intent.createChooser(emailIntent, getString(R.string.send_mail)), 007);
                    } catch (ActivityNotFoundException e) {
                        e.printStackTrace();
                        if (e.getMessage().contains("No Activity found to handle Intent")){
                            Toast.makeText(context, getContext().getString(R.string.device_have_no_application_to_open_this_file__please_download_from_playstore_), Toast.LENGTH_SHORT).show();
                        }
                    }



                }
            });


            llPopUp4.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                    copyIssue();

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


    private void showContextMenu(final Issue issueInfo, LinearLayout llConextMenu, final int position) {
        int[] location = new int[2];
        llConextMenu.getLocationOnScreen(location);
        //Initialize the Point with x, and y positions
        p = new Point();
        p.x = location[0];
        p.y = location[1];

        if (popup == null) {
            showPopup(getActivity(), p, issueInfo, position);

        } else {
            showPopup(getActivity(), p, issueInfo, position);
        }


    }


    private void showPopup(FragmentActivity context, Point p, final Issue issueInfo, final int position) {
        int popupWidth = 430;

        LinearLayout llPopUp1, llPopUp2, llPopUp3,llPopUp4;
        copyIssueInfo=issueInfo;


        // Inflate the popup_layout.xml
        LinearLayout viewGroup = (LinearLayout) context.findViewById(R.id.popup);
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
        llPopUp1 = (LinearLayout) layout.findViewById(R.id.llOnePopup);
        llPopUp2 = (LinearLayout) layout.findViewById(R.id.llTwoPopup);
        llPopUp3 = (LinearLayout) layout.findViewById(R.id.llThreePopup);
        llPopUp4 = (LinearLayout) layout.findViewById(R.id.llFourPopup);

        llPopUp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);

                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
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

            }
        });


        llPopUp2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showConfirmDialog(issueInfo, position);
                popup.dismiss();

            }
        });


        llPopUp3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                final Intent emailIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
                emailIntent.setType("text/plain");
                String issueCreateDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),issueInfo.getIssueDateRaised());
                String issueDueDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),issueInfo.getIssueDateFix());
                emailIntent.putExtra(Intent.EXTRA_TEXT, "Title - " + issueInfo.getIssueTitle() + "\n" + obj.getLabelRasidDate() + " - " + issueCreateDate + "\n" + obj.getLabelDueDate() + " - " + issueDueDate + "\n" + obj.getLabelAssignTo() + " - " + issueInfo.getIssueAssignTo() + "\nStatus - " + issueInfo.getIssueStatus() + "\nDescription - " + issueInfo.getIssueDes());
                //has to be an ArrayList
                List<String> filePaths = new ArrayList<>();
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathOne()))
                    filePaths.add(issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName());
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathTwo()))
                    filePaths.add(issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName());
                ArrayList<Uri> uris = new ArrayList<Uri>();
                //convert from paths to Android friendly Parcelable Uri's
                for (int i = 0; i < filePaths.size(); i++) {
                    String file = filePaths.get(i);
                    // copy internal file to the external storage of the device
//                    String dstPath = Environment.getExternalStorageDirectory() + "/temp/";
                    String dstPath = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/temp/";
                    File fileIn = new File(file);
                    File dscFile = new File(dstPath);
                    try {
                        File expFile = exportFile(fileIn, dscFile, i);
                        //File fileIn = new File(file);
                       // Uri u = Uri.fromFile(expFile);
                        Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", expFile);
                        uris.add(u);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                emailIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
                try {
                    startActivityForResult(Intent.createChooser(emailIntent, getString(R.string.send_mail)), 007);
                } catch (ActivityNotFoundException e) {
                    e.printStackTrace();
                    if (e.getMessage().contains("No Activity found to handle Intent")){
                        Toast.makeText(getActivity(), getContext().getString(R.string.device_have_no_application_to_open_this_file__please_download_from_playstore_), Toast.LENGTH_SHORT).show();
                    }
                }


            }
        });


        llPopUp4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                copyIssue();

            }
        });


    }

    private void copyIssue() {
        new CopyIssueInfoTask().execute("copy_issue");
    }


    private class CopyIssueInfoTask extends AsyncTask<String, Void,String> {
        CopyIssueInfoTask() {
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            Log.d("data", "onPreExecute");
            showProgressDialog();
        }

        @Override
        protected String doInBackground(String... params) {
            String val = params[0];
            if (val.equals("copy_issue")) {
                Issue issueObj=new Issue();
                issueObj.setIssueTitle(copyIssueInfo.getIssueTitle() + " "+getString(R.string.copy));
                issueObj.setIssueAssignTo(copyIssueInfo.getIssueAssignTo());
                issueObj.setIssueStatus(copyIssueInfo.getIssueStatus());
                issueObj.setIssueCategory(copyIssueInfo.getIssueCategory());
                issueObj.setIssueDateRaised(copyIssueInfo.getIssueDateRaised());
                issueObj.setIssueDateFix(copyIssueInfo.getIssueDateFix());
                issueObj.setIssueDes(copyIssueInfo.getIssueDes());
                issueObj.setProjectId(copyIssueInfo.getProjectId());
                issueObj.setProjectName(copyIssueInfo.getProjectName());

                if(copyIssueInfo.getIssueImageOneName()!= null){
                    if(copyIssueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne")){
                        issueObj.setIssueImageOneName("issueImageOne");

                    }else{
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                        String timeStamp = dateFormat.format(new Date());
                        String imageFileNameOne = "picture_" + timeStamp + ".jpg";
                        issueObj.setIssueImageOneName(imageFileNameOne);

                        String imageStorePathOne=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileNameOne);
                        Log.d("data1","imageStorePath"+imageStorePathOne);
                        issueObj.setIssueImagePathOne(imageStorePathOne);
                        File sourceFilePathOne = new File(copyIssueInfo.getIssueImagePathOne(),copyIssueInfo.getIssueImageOneName());
                        File destFilePathOne = new File(imageStorePathOne,imageFileNameOne);
                        try {
                            copyImageOne(sourceFilePathOne,destFilePathOne);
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



                if(copyIssueInfo.getIssueImageTwoName() != null){
                    if(copyIssueInfo.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")){
                        issueObj.setIssueImageTwoName("issueImageTwo");

                    }else{
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                        String timeStamp = dateFormat.format(new Date());
                        String imageFileNameTwo = "picture_" + timeStamp + ".jpg";
                        issueObj.setIssueImageTwoName(imageFileNameTwo);

                        String imageStorePathTwo=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileNameTwo);
                        issueObj.setIssueImagePathTwo(imageStorePathTwo);
                        File sourceFilePathTwo = new File(copyIssueInfo.getIssueImagePathTwo(),copyIssueInfo.getIssueImageTwoName());
                        File destFilePathTwo = new File(imageStorePathTwo,imageFileNameTwo);
                        Log.d("dataxy2","AllDetail11"+imageStorePathTwo +" "+imageFileNameTwo+" "+copyIssueInfo.getIssueImagePathTwo()+" "+copyIssueInfo.getIssueImageTwoName());

                        try {
                            copyImageOne(sourceFilePathTwo,destFilePathTwo);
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

                if(copyIssueInfo.getIssueImageThreeName() != null){
                    if(copyIssueInfo.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")){
                        issueObj.setIssueImageThreeName("issueImageThree");

                    }else{
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                        String timeStamp = dateFormat.format(new Date());
                        String imageFileNameThree = "picture_" + timeStamp + ".jpg";
                        issueObj.setIssueImageThreeName(imageFileNameThree);

                        String imageStorePathThree=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileNameThree);
                        issueObj.setIssueImagePathThree(imageStorePathThree);
                        File sourceFilePathThree = new File(copyIssueInfo.getIssueImagePathThree(),copyIssueInfo.getIssueImageThreeName());
                        File destFilePathThree = new File(imageStorePathThree,imageFileNameThree);
                        Log.d("dataxy3","AllDetail11"+imageStorePathThree +" "+imageFileNameThree+" "+copyIssueInfo.getIssueImagePathThree()+" "+copyIssueInfo.getIssueImageThreeName());

                        try {
                            copyImageOne(sourceFilePathThree,destFilePathThree);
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

                if(copyIssueInfo.getIssueImageFourName() != null){
                    if(copyIssueInfo.getIssueImageFourName().equalsIgnoreCase("issueImageFour")){
                        issueObj.setIssueImageFourName("issueImageFour");

                    }else{
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                        String timeStamp = dateFormat.format(new Date());
                        String imageFileNameFour = "picture_" + timeStamp + ".jpg";
                        issueObj.setIssueImageFourName(imageFileNameFour);

                        String imageStorePathFour=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileNameFour);
                        issueObj.setIssueImagePathFour(imageStorePathFour);
                        File sourceFilePathFour = new File(copyIssueInfo.getIssueImagePathFour(),copyIssueInfo.getIssueImageFourName());
                        File destFilePathFour = new File(imageStorePathFour,imageFileNameFour);
                        Log.d("dataxy4","AllDetail11"+imageStorePathFour +" "+imageFileNameFour+" "+copyIssueInfo.getIssueImagePathFour()+" "+copyIssueInfo.getIssueImageFourName());

                        try {
                            copyImageOne(sourceFilePathFour,destFilePathFour);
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

                if(copyIssueInfo.getIssueImageFiveName() != null){
                    if(copyIssueInfo.getIssueImageFiveName().equalsIgnoreCase("issueImageFive")){
                        issueObj.setIssueImageFiveName("issueImageFive");

                    }else{
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                        String timeStamp = dateFormat.format(new Date());
                        String imageFileNameFive = "picture_" + timeStamp + ".jpg";
                        issueObj.setIssueImageFiveName(imageFileNameFive);

                        String imageStorePathFive=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileNameFive);
                        issueObj.setIssueImagePathFive(imageStorePathFive);
                        File sourceFilePathFive = new File(copyIssueInfo.getIssueImagePathFive(),copyIssueInfo.getIssueImageFiveName());
                        File destFilePathFive = new File(imageStorePathFive,imageFileNameFive);
                        Log.d("daxyta5","AllDetail11"+imageStorePathFive +" "+imageFileNameFive+" "+copyIssueInfo.getIssueImagePathFive()+" "+copyIssueInfo.getIssueImageFiveName());

                        try {
                            copyImageOne(sourceFilePathFive,destFilePathFive);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    }
                }


                LocalDatabase.getInstance().addProjectIssue(issueObj);
            }
            return "Issue copyed";
        }


        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            Log.d("data", "onPostExecute");
            issueListAdapter.setIssueInfoList(issueInfoList, obj);
            issueListAdapter.notifyDataSetChanged();
            getIssueInfoListFromDatabase();
            updateProjectIssueCount(copyIssueInfo.getProjectId());
            dismissProgressDialog();
        }

    }

    private void updateProjectIssueCount(int projectId) {
        FragmentManager fm1 = getActivity().getSupportFragmentManager();
        if (fm1 != null) {
            List<Fragment> fragments = fm1.getFragments();
            for(int i=0;i<fragments.size() - 1;i++){
                Fragment frag = fragments.get(i);
                if(frag != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if(frag instanceof ProjectList) {
                        // do something
                        ((ProjectList) frag).getProjectListFromDatabase();
                        break;
                    }

                }
            }
        }
   }


    private void copyImageOne(File sourceFile, File destFile) throws IOException {
        try{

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

        }catch (Exception e){

        }


        }

    private void copyImageTwo(File sourceFile, File destFile) throws IOException {

        try{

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

        }catch (Exception e){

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
        FileChannel inChannel = null;
        FileChannel outChannel = null;

        try {
            inChannel = new FileInputStream(src).getChannel();
            outChannel = new FileOutputStream(expFile).getChannel();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        try {

            inChannel.transferTo(0, inChannel.size(), outChannel);
        }catch (Exception e){

        }

        finally {
            if (inChannel != null)
                inChannel.close();
            if (outChannel != null)
                outChannel.close();
        }

        return expFile;
    }


    private void showConfirmDialog(final Issue issueInfo, final int position) {

        //Util.hideKeyBoard(getActivity());
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.AlertDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        builder.setMessage(getString(R.string.confirm_delete_msg) + " " + issueInfo.getIssueTitle() + "?");
        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // positive button logic
                       // Util.hideKeyBoard(getActivity());
                        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        LocalDatabase.getInstance().deleteIssueInfo(issueInfo.getIssueId());
                        dialog.dismiss();
                        issueInfoList.remove(position);
                        issueListRecyclerIssue.removeViewAt(position);
                        issueListAdapter.notifyItemRemoved(position);
                        issueListAdapter.notifyItemRangeChanged(position, issueInfoList.size());

                       /* // delete issue image one
                        String pathOne = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
                        Log.d("data", "image path " + pathOne);
                        deleteOldImageFile(pathOne);

                        // delete issue image Two
                        String pathTwo = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
                        Log.d("data", "image path " + pathTwo);
                        deleteOldImageFile(pathTwo);*/

                        try{
                            // delete issue image one
                            String pathOne = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
                            if(!pathOne.isEmpty()) {
                                Log.d("data", "image path " + pathOne);
                                deleteOldImageFile(pathOne);
                            }
                            // delete issue image Two
                            String pathTwo = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
                            if(!pathTwo.isEmpty()){
                                Log.d("data", "image path " + pathTwo);
                                deleteOldImageFile(pathTwo);
                            }
                            // delete issue image Three
                            String pathThree = issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName();
                            if(!pathThree.isEmpty()){
                                Log.d("data", "image path " + pathThree);
                                deleteOldImageFile(pathThree);
                            }
                            // delete issue image Four
                            String pathFour = issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName();
                            if(!pathFour.isEmpty()){
                                Log.d("data", "image path " + pathFour);
                                deleteOldImageFile(pathFour);
                            }
                            // delete issue image Five
                            String pathFive = issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName();
                            if(!pathFive.isEmpty()){
                                Log.d("data", "image path " + pathFive);
                                deleteOldImageFile(pathFive);
                            }


                        }catch (Exception e){

                        }

                        updateProjectListCounter(issueInfo.getProjectId());


                    }
                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dialog.dismiss();
                        //Util.hideKeyBoard(getActivity());
                        // Util.hideKeyBoard(getActivity());
                    }
                });

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();


    }

    private void updateProjectListCounter(int projectId) {

        FragmentManager fm = getActivity().getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for(int i=0;i<fragments.size() - 1;i++){
                Fragment frag = fragments.get(i);
                if(frag != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if(frag instanceof ProjectList) {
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

        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    public void getIssueInfoListFromDatabase() {

        new ProjectInfoListTask().execute();
    }

    public void update() {


    }


    @Override
    public void onDestroyView() {
        // TODO Auto-generated method stub
        // Toast.makeText(getActivity(), "FRAGMENT: onDestroyView", Toast.LENGTH_SHORT).show();
        super.onDestroyView();
    }


    private class ProjectInfoListTask extends AsyncTask<Void, Void, List<Issue>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected List<Issue> doInBackground(Void... voids) {
            issueInfoList = LocalDatabase.getInstance().getAllIssue();
            return issueInfoList;
        }


        protected void onPostExecute(List<Issue> issueInfoList) {
            Log.d("data", "" + issueInfoList.size());
            super.onPostExecute(issueInfoList);

            if (issueInfoList != null && !issueInfoList.isEmpty()) {
                issueListRecyclerIssue.setVisibility(View.VISIBLE);
                rlEmpty.setVisibility(View.GONE);
                issueListAdapter.setIssueInfoList(issueInfoList, obj);
                issueListAdapter.notifyDataSetChanged();

            } else {
                rlEmpty.setVisibility(View.VISIBLE);
                issueListRecyclerIssue.setVisibility(View.GONE);
//                text_empty.setText("There are no " + obj.getLabelIssueLabelPlural() + " added yet. Please Tap on “+” button to add new " + obj.getLabelIssueLabel() + ".");
                String emptyStr = getString(R.string.there_are_no)+ obj.getLabelIssueLabelPlural() +
                        getString(R.string.added_yet_please_tap_on_button_to_add_new) +
                        obj.getLabelIssueLabel() + ".";
                text_empty.setText(emptyStr);

            }

            dismissProgressDialog();
        }
    }


    private class IssueInfoListTask extends AsyncTask<Void, Void, List<Issue>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected List<Issue> doInBackground(Void... voids) {
            try{
                assignToStr = autoCompleteTextViewAssignTo.getText().toString();
                Log.d("data", "" + statusType + " " + projectName + "" + categoryType + " " + projectId+" "+assignToStr);
                filterdIssueInfoList = LocalDatabase.getInstance().getAllFilteredIssue(getActivity(), statusType, assignToStr, projectId, categoryType);

            }catch (Exception e){

            }
            return filterdIssueInfoList;
        }

        protected void onPostExecute(List<Issue> filterdIssueInfoList) {
            Log.d("data", "" + filterdIssueInfoList.size());
            super.onPostExecute(filterdIssueInfoList);

            statusType = "";
            projectId = 0;
            projectName = "";
            categoryType = "";
            assignToStr="";

            if (filterdIssueInfoList != null && !filterdIssueInfoList.isEmpty()) {
                issueListAdapter.setIssueInfoList(filterdIssueInfoList, obj);
                issueListAdapter.notifyDataSetChanged();

                fabAddNewIssue.setVisibility(View.GONE);
                fabBackToIssueList.setVisibility(View.VISIBLE);


            } else {
                Toast.makeText(getActivity(), getString(R.string.no_match_found), Toast.LENGTH_SHORT).show();

            }
            dismissProgressDialog();
        }
    }

    @OnClick({R.id.fab_AddNewIssue_IssueList, R.id.fab_BackToIssueList, R.id.ll_SearchIssueList})
    public void onClick(View view) {
        try {

            switch (view.getId()) {
                case R.id.fab_AddNewIssue_IssueList:
                    Log.d("data", "raisd");
                    AddNewIssueFragment addNewIssue = new AddNewIssueFragment();
                    Bundle bundle = new Bundle();
                    bundle.putString("from", "FragmentIssue");
                    bundle.putString("issueType", "issue_add");
                    addNewIssue.setArguments(bundle);
                    Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                            addNewIssue, Constant.TAG_ADD_NEW_ISSUE);
                    break;

                case R.id.fab_BackToIssueList:
                    fabAddNewIssue.setVisibility(View.VISIBLE);
                    fabBackToIssueList.setVisibility(View.GONE);
                    issueListAdapter.setIssueInfoList(issueInfoList, obj);
                    issueListRecyclerIssue.setAdapter(issueListAdapter);
                    issueListAdapter.notifyDataChanged();
                    break;

                case R.id.ll_SearchIssueList:
                    showAdvanceSearchDialog();
                    break;

            }
        } catch (Exception e) {

        }

    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.activity = (Activity)context;
        this.context = context;
    }
}
