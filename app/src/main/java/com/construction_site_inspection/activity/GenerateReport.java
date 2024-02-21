package com.construction_site_inspection.activity;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.construction_site_inspection.adapter.GeneralAdapter;
import com.construction_site_inspection.custom.multiselectiondialog.MultiSelectDialog;
import com.construction_site_inspection.custom.multiselectiondialog.MultiSelectModel;
import com.construction_site_inspection.model.ManageStatus;
import com.construction_site_inspection.util.UserPreferences;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.construction_site_inspection.R;
import com.construction_site_inspection.adapter.IssueAssignToAdapter;
import com.construction_site_inspection.adapter.IssueListAdapter;
import com.construction_site_inspection.adapter.IssueProjectTypeAdapter;
import com.construction_site_inspection.adapter.IssueSearchTypeAdapter;
import com.construction_site_inspection.adapter.IssueStatusTypeAdapter;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.GenerateReportParameters;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.ItemDataIssueStatusType;
import com.construction_site_inspection.model.PdfReportInfo;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.ui.BaseActivity;
import com.construction_site_inspection.util.HeaderFooterPageEvent;
import com.construction_site_inspection.util.Util;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import butterknife.BindView;

import static org.apache.poi.hssf.record.ExtendedFormatRecord.CENTER;
import static org.apache.poi.hssf.record.ExtendedFormatRecord.LEFT;
import static org.apache.poi.hssf.record.cf.PatternFormatting.SOLID_FOREGROUND;

public class GenerateReport extends BaseActivity implements View.OnClickListener {

    private static final String TAG ="GenerateReport" ;
    @BindView(R.id.spinnerProjectName)
    Spinner spinnerProjectName;

    @BindView(R.id.spinnerReportType)
    Spinner spinnerReportType;

    @BindView(R.id.spinnerIssueStatus)
    Spinner spinnerIssueStatus;

    @BindView(R.id.spinnerImage)
    Spinner spinnerImage;

    @BindView(R.id.spinnerImageResize)
    Spinner spinnerImageResize;

    @BindView(R.id.spinnerAssignTo)
    Spinner spinnerAssignTo;

    @BindView(R.id.btnGenerateReport)
    Button btnGenerateReport;

    @BindView(R.id.imageView_Logout)
    ImageView imageView_Logout;

    @BindView(R.id.textViewErrorSelectProject)
    TextView textViewErrorSelectProject;

    LinearLayout llBackGenerateReport;
    LinearLayout llGenerateReport;

    Context context = this;

    private File file;

    private List<Issue> issueInfoList = new ArrayList<>();
    private List<Issue> filterdIssueInfoList;
    List<Issue> issueNameList = new ArrayList<>();
    private List<Project> projectInfoList = new ArrayList<>();

    List<PdfReportInfo> pdfReportInfoList;

    IssueStatusTypeAdapter issueStatusTypeAdapter;
    IssueProjectTypeAdapter issueProjectTypeAdapter;
    IssueAssignToAdapter issueAssignToAdapter;
    IssueSearchTypeAdapter issueSearchTypeAdapter;
    IssueListAdapter issueListAdapter;
    GeneralAdapter generalAdapter;
    ArrayAdapter<String> arrayAdapterForResizeImage;

    String statusType = "";
    String projectId = "";
    String projectName = "";
    String projectLocation = "";

    String categoryType = "";
    String projectCode = "";
    String projectDate = "";
    String projectImagePath = "";
    String projectImage = "";
    String companyLocation = "";
    int widthimage = 0;
    int heightimage = 0;
    int size = 0;

    @BindView(R.id.linearAssignToSpinner)
    LinearLayout linearAssignToSpinner;
    @BindView(R.id.textView_AssignTo)
    TextView textView_AssignTo;
    MultiSelectDialog multiSelectDialog;
    List<String> assignToGloablList = new ArrayList<>();
    static GeneralCustomization settingGenCus;

    String html = "<html> <body> <h2>Basic HTML Table</h2>" +
            "<table style=width:100><tr><th>Firstname</th> <th>Lastname</th>" +
            "<th>Age</th> " +
            "</tr> " +
            "<tr> " +
            "<td>Jill</td> " +
            "<td>Smith</td> " +
            "<td>50</td> " +
            "</tr> " +
            "<tr> " +
            "<td>Eve</td> " +
            "<td>Jackson</td> " +
            "<td>94</td> " +
            "</tr> " +
            "<tr> " +
            "<td>John</td> " +
            "<td>Doe</td> " +
            "<td>80</td> " +
            "</tr> " +
            "</table> " +
            "</body> " +
            "</html>";


    Project type;
    File wallpaperDirectory;
    String fileName = "";
    private String strCompanyName = "", strPreparedFor = "", strLogoName = "", strCompanyLocation = "",
            strSignatureName = "", strPersonName = "", strLabel = "", title = "",
            preparedFor = "", assignTo = "", dateRaised = "", dueDate = "", isCoverPage = "";

    String strAddMultipleImage;
    String logoPath = "";
    String signaturePath = "";
    String from = "";

    GeneralCustomization generalCustomization;
    List<GenerateReportParameters> reportList = new ArrayList<>();

    GenerateReportParameters generateReportParameters;
    private ProgressDialog progressDialog;
    private Dialog loadingDialog;
    String setProjectNameOnSpinner = "";

    private static final int PERMISSION_REQUEST_CODE = 1;
    private static final int PERMISSION_REQUEST_CODE_33 = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(UserPreferences.getBooleanValue(Constant.IS_LANGUAGE_CHOOSE,false)){
            Util.setAppLocale(UserPreferences.getKeyLanguageCode(),this);
        }
        setContentView(R.layout.activity_generate_report);
        Util.hideKeyBoard(GenerateReport.this);

//        System.setProperty("org.apache.poi.javax.xml.stream.XMLInputFactory", "com.fasterxml.aalto.stax.InputFactoryImpl");
//        System.setProperty("org.apache.poi.javax.xml.stream.XMLOutputFactory", "com.fasterxml.aalto.stax.OutputFactoryImpl");
//        System.setProperty("org.apache.poi.javax.xml.stream.XMLEventFactory", "com.fasterxml.aalto.stax.EventFactoryImpl");

        settingGenCus = new GeneralCustomization();
        settingGenCus = Util.getIssueLable(GenerateReport.this);

        pdfReportInfoList = new ArrayList<>();
        generalCustomization = new GeneralCustomization();
        generalCustomization = Util.getIssueLable(getApplicationContext());
        spinnerProjectName = (Spinner) findViewById(R.id.spinnerProjectName);
        spinnerReportType = (Spinner) findViewById(R.id.spinnerReportType);
        spinnerIssueStatus = (Spinner) findViewById(R.id.spinnerIssueStatus);
        spinnerImage = (Spinner) findViewById(R.id.spinnerImage);
        spinnerImageResize = (Spinner) findViewById(R.id.spinnerImageResize);
        spinnerAssignTo = (Spinner) findViewById(R.id.spinnerAssignTo);
        textViewErrorSelectProject = (TextView) findViewById(R.id.textViewErrorSelectProject);
        llGenerateReport = (LinearLayout) findViewById(R.id.ll_Generate_Report);
        llBackGenerateReport = (LinearLayout) findViewById(R.id.ll_BackGenReport);
        linearAssignToSpinner = findViewById(R.id.linearAssignToSpinner);
        textView_AssignTo = findViewById(R.id.textView_AssignTo);
        llGenerateReport.setOnClickListener(this);
        llBackGenerateReport.setOnClickListener(this);
        linearAssignToSpinner.setOnClickListener(this);
        generateReportParameters = new GenerateReportParameters();
        Intent intent = getIntent();
        from = intent.getStringExtra("from");
        setProjectNameOnSpinner = intent.getStringExtra("projectName");

        Log.d("data", "from " + from);


        setAdvanceSearchSpinner(spinnerProjectName, spinnerReportType, spinnerIssueStatus, spinnerImage, spinnerAssignTo, spinnerImageResize);
        strCompanyName = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.COMPANY_NAME, "");

        strCompanyLocation = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.COMPANY_BRIEF, "");


        strPreparedFor = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.PREPARE_FOR_VAL, "");

        strLogoName = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.COMPANY_LOGO, "");


        logoPath = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.COMPANY_LOGO_IMAGE_PATH, "");


        strSignatureName = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.COMPANY_PERSON_SIGNATURE, "");

        signaturePath = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.COMPANY_PERSON_SIGNATURE_IMAGE_PATH, "");


        strPersonName = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.AUTHORIZE_PERSON, "");

        strLabel = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.GENEARL_LABEL, "");

        title = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.GENEARL_LABEL, getString(R.string.title));

        preparedFor = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.GENERAL_PREPAREDFOR, getString(R.string.Prepared_for));

        assignTo = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.GENERAL_ASSIGNTO, getString(R.string.Assign_to_general));

        dateRaised = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.GENERAL_DATERAISED, getString(R.string.Date_Raised));

        dueDate = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.GENERAL_DUEDATE, getString(R.string.date_fix));

        isCoverPage = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                .getString(Constant.REPORT_COVERPAGE, "true");

        muliselectionDialog();
    }

    private void setAdvanceSearchSpinner(Spinner spinnerProjectName, Spinner spinnerReportType, Spinner spinnerIssueStatus, Spinner spinnerImage, Spinner spinnerAssignTo, Spinner spinnerImageResize) {
        if (from.equalsIgnoreCase("project_list")) {
            setItemInProjectViseSpinnerProjectList(spinnerProjectName);
        } else {
            setItemInProjectViseSpinner(spinnerProjectName);
        }

        setReportTypeViseSpinner(spinnerReportType);
        setItemInIssueTypeSpinner();
        setItemImageTypeViseSpinner(spinnerImage);
        setItemInAssignToViseSpinner(spinnerAssignTo);
        setSizeOfImageViseSpinner(spinnerImageResize);
    }

    private void setItemInProjectViseSpinnerProjectList(Spinner spinnerIssueProjectVise) {
        projectInfoList = LocalDatabase.getInstance().getProject();
        if (projectInfoList != null && !projectInfoList.isEmpty()) {
            issueProjectTypeAdapter = new IssueProjectTypeAdapter(GenerateReport.this,
                    R.layout.spinner_row_issue_type, R.id.textView_IssueType, projectInfoList);
        }

        spinnerIssueProjectVise.setAdapter(issueProjectTypeAdapter);
        spinnerIssueProjectVise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // projectName = spinnerIssueProjectVise.getSelectedItem().toString();
                type = projectInfoList.get(i);
                projectName = type.getProjectName();

                projectId = String.valueOf(type.getProjectId());
                projectCode = type.getProjectSiteId();
                projectDate = type.getDate();
                projectImage = type.getProjectImageName();
                projectImagePath = type.getProjectImagePath();
                generateReportParameters.setProjectId(type.getProjectId());
                generateReportParameters.setProjectName(type.getProjectName());
                issueInfoList = LocalDatabase.getInstance().getIssue(type.getProjectId());

                Log.d("data", "" + projectId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        if (from.equalsIgnoreCase("project_list")) {
            for (int i = 0; i < projectInfoList.size(); i++) {
                Project project = projectInfoList.get(i);
                if (project.getProjectName().toString().equalsIgnoreCase(setProjectNameOnSpinner)) {
                    spinnerIssueProjectVise.setSelection(i);
                    break;
                }
            }
        }

    }


    private void setItemInProjectViseSpinner(final Spinner spinnerIssueProjectVise) {

        Project obj = new Project();
        obj.setProjectName(getString(R.string.select_project));

        projectInfoList = LocalDatabase.getInstance().getProject();
        projectInfoList.add(0, obj);

        if (projectInfoList != null && !projectInfoList.isEmpty()) {
            issueProjectTypeAdapter = new IssueProjectTypeAdapter(GenerateReport.this,
                    R.layout.spinner_row_issue_type, R.id.textView_IssueType, projectInfoList);
        }

        spinnerIssueProjectVise.setAdapter(issueProjectTypeAdapter);
        spinnerIssueProjectVise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // projectName = spinnerIssueProjectVise.getSelectedItem().toString();
                type = projectInfoList.get(i);
                projectName = type.getProjectName();

                projectId = String.valueOf(type.getProjectId());
                projectCode = type.getProjectSiteId();
                projectDate = type.getDate();
                projectImage = type.getProjectImageName();
                projectImagePath = type.getProjectImagePath();
                generateReportParameters.setProjectId(type.getProjectId());
                generateReportParameters.setProjectName(type.getProjectName());
                issueInfoList = LocalDatabase.getInstance().getIssue(type.getProjectId());

                Log.d("data", "" + projectId);
                if (!projectName.equalsIgnoreCase(getString(R.string.select_project))) {
                    textViewErrorSelectProject.setText("");
                }


            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        if (from.equalsIgnoreCase("project_list")) {
            for (int i = 0; i < projectInfoList.size(); i++) {
                Project project = projectInfoList.get(i);
                if (project.getProjectName().toString().equalsIgnoreCase(projectInfoList.get(i).getProjectName())) {
                    spinnerIssueProjectVise.setSelection(i);
                    break;
                }
            }
        }
    }

    public void setItemInIssueTypeSpinner() {

        List<ManageStatus> list = new ArrayList<>();
        list = LocalDatabase.getInstance().getStatus();
        ManageStatus obj = new ManageStatus();
        obj.setName("All");
//        obj.setName(getString(R.string.all));
        list.add(list.size(), obj);

        issueStatusTypeAdapter = new IssueStatusTypeAdapter(this,
                R.layout.spinner_row_issue_type, R.id.textView_IssueType, list);
        spinnerIssueStatus.setAdapter(issueStatusTypeAdapter);
        final List<ManageStatus> finalList = list;
        spinnerIssueStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                statusType = spinnerIssueStatus.getSelectedItem().toString();
                ManageStatus type;
                type = finalList.get(i);
                statusType = type.getName();
                Log.d("data", "" + statusType);
                generateReportParameters.setIssueStatus(statusType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        for (int i = 0; i < list.size(); i++) {
            ManageStatus type;
            type = list.get(i);
            if (type.getName().equalsIgnoreCase("All")) {
                spinnerIssueStatus.setSelection(i);
                break;
            }
        }


/*        final ArrayList<ItemDataIssueStatusType> list = new ArrayList<>();
        list.add(new ItemDataIssueStatusType(getString(R.string.open)));
        list.add(new ItemDataIssueStatusType(getString(R.string.in_progress)));
        list.add(new ItemDataIssueStatusType(getString(R.string.on_hold)));
        list.add(new ItemDataIssueStatusType(getString(R.string.close)));
        list.add(new ItemDataIssueStatusType(getString(R.string.All)));
        issueStatusTypeAdapter = new IssueStatusTypeAdapter(GenerateReport.this,
                R.layout.spinner_row_issue_type, R.id.textView_IssueType, list);
        spinnerIssueStatus.setAdapter(issueStatusTypeAdapter);
        spinnerIssueStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                statusType = spinnerIssueStatus.getSelectedItem().toString();
                ItemDataIssueStatusType type;
                type = list.get(i);
                statusType = type.getText();
                generateReportParameters.setIssueStatus(statusType);
                Log.d("data", "" + statusType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        for (int i = 0; i < list.size(); i++) {
            ItemDataIssueStatusType type;
            type = list.get(i);
            if (type.getText().toString().equalsIgnoreCase(getString(R.string.All))) {
                spinnerIssueStatus.setSelection(i);
                break;
            }
        }*/


    }


    private void setReportTypeViseSpinner(final Spinner spinnerIssueCategoryVise) {
        final ArrayList<ItemDataIssueStatusType> list = new ArrayList<>();
        list.add(new ItemDataIssueStatusType(getString(R.string.pdf)));
        list.add(new ItemDataIssueStatusType(getString(R.string.excel)));

        generalAdapter = new GeneralAdapter(GenerateReport.this,
                R.layout.spinner_row_issue_type, R.id.textView_IssueType, list);
        spinnerIssueCategoryVise.setAdapter(generalAdapter);
        spinnerIssueCategoryVise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                categoryType = spinnerIssueCategoryVise.getSelectedItem().toString();
                ItemDataIssueStatusType type;
                type = list.get(i);
                categoryType = type.getText();
                generateReportParameters.setReportType(categoryType);
                Log.d("data", "" + categoryType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }


    private void setItemInAssignToViseSpinner(final Spinner spinnerAssignTo) {

        List<Issue> assignToList = new ArrayList<>();
        assignToList = LocalDatabase.getInstance().getAssignToFromIssueTable();
        Issue obj = new Issue();
        obj.setIssueAssignTo("Select one");
        assignToList.add(0, obj);

        if (assignToList != null && !assignToList.isEmpty()) {
            issueAssignToAdapter = new IssueAssignToAdapter(GenerateReport.this,
                    R.layout.spinner_row_issue_type, R.id.textView_IssueType, assignToList);
        }

        // Applying the adapter to our spinner
        spinnerAssignTo.setAdapter(issueAssignToAdapter);
        spinnerAssignTo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                categoryType = spinnerAssignTo.getSelectedItem().toString();
               /* ItemDataIssueStatusType type;
                type=assignToList.get(i);
                categoryType= type.getText();*/
                generateReportParameters.setAssignTo(categoryType);
                Log.d("data", "" + categoryType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void setItemImageTypeViseSpinner(final Spinner spinnerImage) {
        final ArrayList<ItemDataIssueStatusType> list = new ArrayList<>();
        list.add(new ItemDataIssueStatusType(getString(R.string.with_image)));
        list.add(new ItemDataIssueStatusType(getString(R.string.without_image)));
        generalAdapter = new GeneralAdapter(GenerateReport.this,
                R.layout.spinner_row_issue_type, R.id.textView_IssueType, list);
        spinnerImage.setAdapter(generalAdapter);
        spinnerImage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                categoryType = spinnerImage.getSelectedItem().toString();
                ItemDataIssueStatusType type;
                type = list.get(i);
                categoryType = type.getText();
                generateReportParameters.setImageType(categoryType);
                Log.d("data", "" + categoryType);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }

    private void setSizeOfImageViseSpinner(final Spinner spinnerImage) {
        final ArrayList<String> list = new ArrayList<>();
        list.add(getString(R.string.imagesize1));
        list.add(getString(R.string.imagesize2));
        list.add(getString(R.string.imagesize3));
        arrayAdapterForResizeImage = new ArrayAdapter<>(GenerateReport.this,
                R.layout.spinner_row_issue_type, R.id.textView_IssueType, list);
        spinnerImage.setAdapter(arrayAdapterForResizeImage);
        spinnerImage.setSelection(1);
        spinnerImage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                String type = spinnerImage.getSelectedItem().toString();
                Log.d("datahaispinnerka", "" + type);
                if (type.equals(getString(R.string.imagesize2))) {
                    size = 2;
                } else if (type.equals(getString(R.string.imagesize1))) {
                    size = 4;
                } else {
                    size = 0;
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }

    @Override
    public void onClick(View view) {

        if (view == llGenerateReport) {
            if (!isValidate()) {
                requestPermission();
//                generateReportBtnClicked();
            }
        }

        if (view == llBackGenerateReport) {
            finish();
            overridePendingTransition(R.anim.slide_out_right, R.anim.slide_in_left);
        }
        if (view == linearAssignToSpinner) {
            multiSelectDialog.show(getSupportFragmentManager(), "multiSelectDialog");
        }
    }


    private boolean isValidate() {
        boolean hasError = false;
        if (!projectName.equalsIgnoreCase(getString(R.string.select_project))) {
            textViewErrorSelectProject.setText("");
        } else {
            hasError = true;
            textViewErrorSelectProject.setText(getString(R.string.err_msg_select_project_name));
        }


        return hasError;
    }


/*
    private void generateReportBtnClicked() {


        TimeZone tz = TimeZone.getDefault();
        Calendar c = Calendar.getInstance(tz);
        //  SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss", Locale.ENGLISH);
        SimpleDateFormat sdf1 = new SimpleDateFormat("dd_MM_yyyy_hh_mm_ss", Locale.ENGLISH);
        if (generateReportParameters.getReportType().equalsIgnoreCase(getString(R.string.excel))) {
            fileName = projectCode + sdf1.format(c.getTime()) + ".xlsx";
            if (generateReportParameters.getImageType().equalsIgnoreCase(getString(R.string.without_image))) {
                filterdIssueInfoList = new ArrayList<>();
                filterdIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);

                Log.d("data", "filterd list without image excel = " + filterdIssueInfoList.size());
                if (!filterdIssueInfoList.isEmpty() && !(filterdIssueInfoList.size() == 0)) {
                    showProgressDialog();
                    createExcelWithoutImage(filterdIssueInfoList);
                } else {
                    Toast.makeText(GenerateReport.this, "There is no " + settingGenCus.getLabelIssueLabel() + " recorded for this project", Toast.LENGTH_SHORT).show();
                }


            } else {

                filterdIssueInfoList = new ArrayList<>();
                filterdIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                Log.d("data", "filterd list with image excel = " + filterdIssueInfoList.size());

                if (!filterdIssueInfoList.isEmpty() && !(filterdIssueInfoList.size() == 0)) {
                    showProgressDialog();
                    createExcelWithImage(filterdIssueInfoList);
                } else {
                    Toast.makeText(GenerateReport.this, "There is no " + settingGenCus.getLabelIssueLabel() + " recorded for this project", Toast.LENGTH_SHORT).show();
                }


            }
        } else {
            fileName = sdf1.format(c.getTime()) + "_report.pdf";

            if (generateReportParameters.getImageType().equalsIgnoreCase(getString(R.string.without_image))) {
                filterdIssueInfoList = new ArrayList<>();
                filterdIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                Log.d("data", "filterd list without image pdf = " + filterdIssueInfoList.size());

                for (int i = 0; i < filterdIssueInfoList.size(); i++) {
                    Issue obj = filterdIssueInfoList.get(i);
                    Log.d("data", " " + obj.getIssueTitle());
                }
                // dismiss();
                //showProgressDialog();

                if (!filterdIssueInfoList.isEmpty() && !(filterdIssueInfoList.size() == 0)) {
                    showProgressDialog();
                    createPdfWithoutIamge(filterdIssueInfoList);
                } else {
                    Toast.makeText(GenerateReport.this, "There is no " + settingGenCus.getLabelIssueLabel() + " recorded for this project", Toast.LENGTH_SHORT).show();
                }

                //Toast.makeText(GenerateReport.this, "Without Image Generated", Toast.LENGTH_SHORT).show();

            } else {

                filterdIssueInfoList = new ArrayList<>();
                filterdIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                Log.d("data", "filterd list with image pdf = " + filterdIssueInfoList.size());

                for (int i = 0; i < filterdIssueInfoList.size(); i++) {
                    Issue obj = filterdIssueInfoList.get(i);
                    Log.d("data", " " + obj.getIssueTitle());
                }
                // dismiss();
                //showProgressDialog();

                if (!filterdIssueInfoList.isEmpty() && !(filterdIssueInfoList.size() == 0)) {
                    showProgressDialog();

                    createPdfWithImage(filterdIssueInfoList);

                } else {
                    Toast.makeText(GenerateReport.this, "There is no " + settingGenCus.getLabelIssueLabel() + " recorded for this project", Toast.LENGTH_SHORT).show();
                }

            }
        }


    }
*/


    private Bitmap getScaledBitmap(Bitmap b, int reqWidth, int reqHeight) {
        int bWidth = b.getWidth();
        int bHeight = b.getHeight();

        Log.e("Existing Image", " " + b.getWidth() + " " + b.getHeight());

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

    private void createExcelWithoutImage(final List<Issue> filterdIssueInfoList) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                generateExcelWithoutImage(filterdIssueInfoList);
                Message message = new Message();
                handler.sendMessage(message);

            }
        }).start();
    }

    private void createExcelWithImage(final List<Issue> filterdIssueInfoList) {
        new Thread(new Runnable() {
            @Override
            public void run() {


                strAddMultipleImage = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                        .getString(Constant.ADD_SINGLE_IMAGE, "false");

                Log.d("data", "Generate report" + strAddMultipleImage);
                if (strAddMultipleImage.equalsIgnoreCase("true")) {
                    generateExcelWithImage(filterdIssueInfoList);
                } else {
                    generateExcelWithSingleImage(filterdIssueInfoList);

                }
                // generateExcelWithImage(filterdIssueInfoList);

                Message message = new Message();
                handler.sendMessage(message);

            }
        }).start();
    }

    Handler handler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(Message msg) {
            // Toast.makeText(GenerateReport.this, "Successfully Generated", Toast.LENGTH_SHORT).show();
            dismissProgressDialog();
            setResult(100);
            finish();

            return false;
        }
    });

    public void generateExcelWithoutImage(List<Issue> filterdIssueInfoList) {
        try {
//            wallpaperDirectory = new File(Environment.getExternalStorageDirectory(), "Site_Inspection");
            wallpaperDirectory = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString(), "Site_Inspection");
            if (!wallpaperDirectory.exists()) {
                wallpaperDirectory.mkdirs();
            }
            file = new File(wallpaperDirectory, fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }

        boolean success = false;


        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sample sheet");
        Log.e("Test2", "Running....");

        //Set Header Font
        org.apache.poi.ss.usermodel.Font mainheaderFont = workbook.createFont();
        Log.e("Test3", "Running....");
        mainheaderFont.setColor(IndexedColors.BLACK.getIndex());
        mainheaderFont.setFontHeightInPoints((short) 14);

        //Set Header Font
        Log.e("Test4", "Running....");
        org.apache.poi.ss.usermodel.Font mainTextFont = workbook.createFont();
        mainTextFont.setColor(IndexedColors.BLACK.getIndex());
        mainTextFont.setFontHeightInPoints((short) 14);

        //Set Header Font
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerFont.setFontHeightInPoints((short) 12);


        CellStyle mainstyle = workbook.createCellStyle();
        Log.e("Test5", "Running....");
        //style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        mainstyle.setAlignment(HorizontalAlignment.LEFT);
        mainstyle.setFont(mainheaderFont);

        CellStyle mainTextstyle = workbook.createCellStyle();
        mainTextstyle.setAlignment(HorizontalAlignment.LEFT);
        mainTextstyle.setFont(mainTextFont);

        CellStyle style = workbook.createCellStyle();
        Log.e("Test6", "Running....");
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFont(headerFont);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Create a new font and alter it.
        /*Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);*/

        //-----------row0----------------//
        Row row0 = sheet.createRow(0);
        Cell cell0_1 = row0.createCell(0);
        cell0_1.setCellValue(new XSSFRichTextString(getString(R.string.project_name) + " : "));
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));
        Log.e("Test6", "Running....");
        cell0_1.setCellStyle(mainstyle);

        Cell cell0_2 = row0.createCell(1);
        cell0_2.setCellValue(new XSSFRichTextString(projectName));
        cell0_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));

        Row row1 = sheet.createRow(1);
        Cell cell0_8 = row1.createCell(0);
        cell0_8.setCellValue(new XSSFRichTextString(getString(R.string.site_location) + " : "));
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));
        cell0_8.setCellStyle(mainstyle);

        Cell cell0_9 = row1.createCell(1);
        cell0_9.setCellValue(new XSSFRichTextString(type.getProjectLocation()));
        cell0_9.setCellStyle(mainTextstyle);


        //-----------row1----------------//
        Row row2 = sheet.createRow(2);
        Cell cell1_1 = row2.createCell(0);
        cell1_1.setCellValue(new XSSFRichTextString(getString(R.string.project_code) + " : "));
        cell1_1.setCellStyle(mainstyle);

        Cell cell1_2 = row2.createCell(1);
        cell1_2.setCellValue(new XSSFRichTextString(projectCode));
        cell1_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(1,1,0,5));

        //-----------row2----------------//
        Row row3 = sheet.createRow(3);
        Cell cell2_1 = row3.createCell(0);
        cell2_1.setCellValue(new XSSFRichTextString(getString(R.string.project_date) + " : "));
        cell2_1.setCellStyle(mainstyle);

        String issueCreateDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), projectDate);

        Cell cell2_2 = row3.createCell(1);
        cell2_2.setCellValue(new XSSFRichTextString(issueCreateDate));
        cell2_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(2,2,0,5));


        //-----------row3----------------//
        Row row4 = sheet.createRow(4);
        Cell cell3_1 = row4.createCell(0);
        cell3_1.setCellValue(new XSSFRichTextString(getString(R.string.Prepared_for) + " : "));
        cell3_1.setCellStyle(mainstyle);

        Cell cell3_2 = row4.createCell(1);
        cell3_2.setCellValue(new XSSFRichTextString(strPreparedFor));
        cell3_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(3,3,0,5));

        //-----------row4----------------//
        Row row5 = sheet.createRow(5);
        Cell cell4_1 = row5.createCell(0);
        cell4_1.setCellValue(new XSSFRichTextString(getString(R.string.identified_issues) + " : "));
        cell4_1.setCellStyle(mainstyle);

        Cell cell4_2 = row5.createCell(1);
        cell4_2.setCellValue(new XSSFRichTextString(String.valueOf(filterdIssueInfoList.size())));
        cell4_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(4,4,0,5));

        //-----------row5----------------//


        //-----------row6----------------//
        Row row6 = sheet.createRow(6);


        Cell cellA = row6.createCell(0);
        cellA.setCellValue(new XSSFRichTextString(title));
        cellA.setCellStyle(style);

        Cell cellF = row6.createCell(1);
        cellF.setCellValue(new XSSFRichTextString(getString(R.string.description)));
        cellF.setCellStyle(style);

        Cell cellB = row6.createCell(2);
        cellB.setCellValue(new XSSFRichTextString(assignTo));
        cellB.setCellStyle(style);

        Cell cellC = row6.createCell(3);
        cellC.setCellValue(new XSSFRichTextString(getString(R.string.status)));
        cellC.setCellStyle(style);

        Cell cellD = row6.createCell(4);
        cellD.setCellValue(new XSSFRichTextString(getString(R.string.date_raised)));
        cellD.setCellStyle(style);

        Cell cellE = row6.createCell(5);
        cellE.setCellValue(new XSSFRichTextString(dueDate));
        cellE.setCellStyle(style);

        Cell cellG = row6.createCell(6);
        cellG.setCellValue(new XSSFRichTextString(getString(R.string.tag)));
        cellG.setCellStyle(style);


        //-----------row7----------------//
        //Map<Integer, Object[]> data = new HashMap<Integer, Object[]>();
        int rownum = 7;
        for (int i = 0; i < filterdIssueInfoList.size(); i++) {

            Row row7 = sheet.createRow(rownum);
            int cellnum = 0;


            // Title
            Cell cell1 = row7.createCell(cellnum++);
            cell1.setCellValue((String) filterdIssueInfoList.get(i).getIssueTitle());

            // description
            Cell cell2 = row7.createCell(cellnum++);
            cell2.setCellValue((String) filterdIssueInfoList.get(i).getIssueDes());

            // assign to
            Cell cell3 = row7.createCell(cellnum++);
            cell3.setCellValue((String) filterdIssueInfoList.get(i).getIssueAssignTo());

            // issue status
            Cell cell4 = row7.createCell(cellnum++);
            cell4.setCellValue((String) filterdIssueInfoList.get(i).getIssueStatus());


            String issueCreate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), filterdIssueInfoList.get(i).getIssueDateRaised());
            String issueDue = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), filterdIssueInfoList.get(i).getIssueDateFix());

            // issue raised date
            Cell cell5 = row7.createCell(cellnum++);
            cell5.setCellValue((String) issueCreate);
            // issue raised date
            Cell cell6 = row7.createCell(cellnum++);
            cell6.setCellValue((String) issueDue);

            //   issue category
            Cell cell7 = row7.createCell(cellnum++);
            if (filterdIssueInfoList.get(i).getIssueCategory().equalsIgnoreCase(getString(R.string.notApplicable))) {
                cell7.setCellValue((" "));
            } else {
                cell7.setCellValue(filterdIssueInfoList.get(i).getIssueCategory());
            }

            sheet.setColumnWidth(0, (15 * 500));
            sheet.setColumnWidth(1, (15 * 500));
            sheet.setColumnWidth(2, (15 * 500));
            sheet.setColumnWidth(3, (15 * 500));
            sheet.setColumnWidth(4, (15 * 500));
            sheet.setColumnWidth(5, (15 * 500));
            sheet.setColumnWidth(6, (15 * 500));
        }

        File file = new File(wallpaperDirectory, fileName);
        FileOutputStream os = null;
        try {
            os = new FileOutputStream(file);
            workbook.write(os);
            Log.w("FileUtils", "Writing file" + file);
            success = true;
        } catch (IOException e) {
            Log.w("FileUtils", "Error writing " + file, e);
        } catch (Exception e) {
            Log.w("FileUtils", "Failed to save file", e);
        } finally {
            try {
                if (null != os)
                    os.close();
            } catch (Exception ex) {
            }
        }

        TimeZone tz = TimeZone.getDefault();
        Calendar c = Calendar.getInstance(tz);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);

        PdfReportInfo obj = new PdfReportInfo();
        obj.setName(fileName);
        obj.setType("Excel");
        obj.setDate(sdf.format(c.getTime()));
        Log.e("filename", fileName);
        LocalDatabase.getInstance().addPdfReportFileName(obj);

        //dismiss();

        //reinitAdapter();
        //dismissProgressDialog();
    }


    private void generateExcelWithImage(List<Issue> filterdIssueInfoList) {
        try {
//            wallpaperDirectory = new File(Environment.getExternalStorageDirectory(), "Site_Inspection");
            wallpaperDirectory = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString(), "Site_Inspection");
            if (!wallpaperDirectory.exists()) {
                wallpaperDirectory.mkdirs();
            }
            file = new File(wallpaperDirectory, fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }


        boolean success = false;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sample sheet");
        Log.e("Test2", "Running....");

        //Set Header Font
        org.apache.poi.ss.usermodel.Font mainheaderFont = workbook.createFont();
        Log.e("Test3", "Running....");
        mainheaderFont.setColor(IndexedColors.BLACK.getIndex());
        mainheaderFont.setFontHeightInPoints((short) 14);

        //Set Header Font
        Log.e("Test4", "Running....");
        org.apache.poi.ss.usermodel.Font mainTextFont = workbook.createFont();
        mainTextFont.setColor(IndexedColors.BLACK.getIndex());
        mainTextFont.setFontHeightInPoints((short) 14);

        //Set Header Font
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerFont.setFontHeightInPoints((short) 12);


        CellStyle mainstyle = workbook.createCellStyle();
        Log.e("Test5", "Running....");
        //style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        mainstyle.setAlignment(HorizontalAlignment.LEFT);
        mainstyle.setFont(mainheaderFont);

        CellStyle mainTextstyle = workbook.createCellStyle();
        mainTextstyle.setAlignment(HorizontalAlignment.LEFT);
        mainTextstyle.setFont(mainTextFont);

        CellStyle style = workbook.createCellStyle();
        Log.e("Test6", "Running....");
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFont(headerFont);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Create a new font and alter it.
        /*Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);*/

        //-----------row0----------------//
        Row row0 = sheet.createRow(0);
        Cell cell0_1 = row0.createCell(0);
        cell0_1.setCellValue(new XSSFRichTextString(getString(R.string.project_name)+" : "));
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));
        Log.e("Test6", "Running....");
        cell0_1.setCellStyle(mainstyle);

        Cell cell0_2 = row0.createCell(1);
        cell0_2.setCellValue(new XSSFRichTextString(projectName));
        cell0_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));

        Row row1 = sheet.createRow(1);
        Cell cell0_8 = row1.createCell(0);
        cell0_8.setCellValue(new XSSFRichTextString(getString(R.string.site_location)+" : "));
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));
        cell0_8.setCellStyle(mainstyle);

        Cell cell0_9 = row1.createCell(1);
        cell0_9.setCellValue(new XSSFRichTextString(type.getProjectLocation()));
        cell0_9.setCellStyle(mainTextstyle);


        //-----------row1----------------//
        Row row2 = sheet.createRow(2);
        Cell cell1_1 = row2.createCell(0);
        cell1_1.setCellValue(new XSSFRichTextString(getString(R.string.project_code)+" : "));
        cell1_1.setCellStyle(mainstyle);

        Cell cell1_2 = row2.createCell(1);
        cell1_2.setCellValue(new XSSFRichTextString(projectCode));
        cell1_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(1,1,0,5));

        //-----------row2----------------//
        Row row3 = sheet.createRow(3);
        Cell cell2_1 = row3.createCell(0);
        cell2_1.setCellValue(new XSSFRichTextString(getString(R.string.project_date)+" : "));
        cell2_1.setCellStyle(mainstyle);

        String issueCreateDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), projectDate);

        Cell cell2_2 = row3.createCell(1);
        cell2_2.setCellValue(new XSSFRichTextString(issueCreateDate));
        cell2_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(2,2,0,5));


        //-----------row3----------------//
        Row row4 = sheet.createRow(4);
        Cell cell3_1 = row4.createCell(0);
        cell3_1.setCellValue(new XSSFRichTextString(getString(R.string.Prepared_for)+" : "));
        cell3_1.setCellStyle(mainstyle);

        Cell cell3_2 = row4.createCell(1);
        cell3_2.setCellValue(new XSSFRichTextString(strPreparedFor));
        cell3_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(3,3,0,5));

        //-----------row4----------------//
        Row row5 = sheet.createRow(5);
        Cell cell4_1 = row5.createCell(0);
        cell4_1.setCellValue(new XSSFRichTextString(getString(R.string.identified_issues)+" : "));
        cell4_1.setCellStyle(mainstyle);

        Cell cell4_2 = row5.createCell(1);
        cell4_2.setCellValue(new XSSFRichTextString(String.valueOf(filterdIssueInfoList.size())));
        cell4_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(4,4,0,5));

        //-----------row5----------------//


        //-----------row6----------------//
        Row row6 = sheet.createRow(6);

        Cell cellA1 = row6.createCell(0);
        cellA1.setCellValue(new XSSFRichTextString(getString(R.string.issue_image_one)));
        cellA1.setCellStyle(style);

        Cell cellA2 = row6.createCell(1);
        cellA2.setCellValue(new XSSFRichTextString(getString(R.string.issue_image_two)));
        cellA2.setCellStyle(style);

        Cell cellA3 = row6.createCell(2);
        cellA3.setCellValue(new XSSFRichTextString(getString(R.string.issue_image_three)));
        cellA3.setCellStyle(style);

        Cell cellA4 = row6.createCell(3);
        cellA4.setCellValue(new XSSFRichTextString(getString(R.string.issue_image_four)));
        cellA4.setCellStyle(style);

        Cell cellA5 = row6.createCell(4);
        cellA5.setCellValue(new XSSFRichTextString(getString(R.string.issue_image_five)));
        cellA5.setCellStyle(style);

        Cell cellA = row6.createCell(5);
        cellA.setCellValue(new XSSFRichTextString(title));
        cellA.setCellStyle(style);

        Cell cellF = row6.createCell(6);
        cellF.setCellValue(new XSSFRichTextString(getString(R.string.description)));
        cellF.setCellStyle(style);

        Cell cellB = row6.createCell(7);
        cellB.setCellValue(new XSSFRichTextString(assignTo));
        cellB.setCellStyle(style);

        Cell cellC = row6.createCell(8);
        cellC.setCellValue(new XSSFRichTextString(getString(R.string.status)));
        cellC.setCellStyle(style);

        Cell cellD = row6.createCell(9);
        cellD.setCellValue(new XSSFRichTextString(dateRaised));
        cellD.setCellStyle(style);

        Cell cellE = row6.createCell(10);
        cellE.setCellValue(new XSSFRichTextString(dueDate));
        cellE.setCellStyle(style);

        Cell cellG = row6.createCell(11);
        cellG.setCellValue(new XSSFRichTextString(getString(R.string.tag)));
        cellG.setCellStyle(style);


        //-----------row7----------------//
        //Map<Integer, Object[]> data = new HashMap<Integer, Object[]>();
        int rownum = 7;
        for (int i = 0; i < filterdIssueInfoList.size(); i++) {

            Row row7 = sheet.createRow(rownum);
            int cellnum = 0;

            //Image 1
            int firstImageHeight = 0;
            if (!TextUtils.isEmpty(filterdIssueInfoList.get(i).getIssueImagePathOne())) {
                try {
                    CreationHelper helper1 = workbook.getCreationHelper();
                    Drawing drawing1 = sheet.createDrawingPatriarch();
                    ClientAnchor anchor1 = helper1.createClientAnchor();
                    //anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
                    anchor1.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    File file1 = new File(filterdIssueInfoList.get(i).getIssueImagePathOne() + "/" + filterdIssueInfoList.get(i).getIssueImageOneName());
                    BitmapFactory.Options options1 = new BitmapFactory.Options();
                    options1.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(file1.getAbsolutePath(), options1);
                    int imageHeight1 = options1.outHeight;
                    int imageWidth1 = options1.outWidth;

                    int left = 10; // 20px
                    int top = 10; // 20pt
                    int width1 = Math.round(/*sheet.getColumnWidthInPixels(1)*/150 - left - left); //width in px
                    //  int height = Math.round(row2.getHeightInPoints() - top - 10/*pt*/); //height in pt
                    int height1 = Math.round(((width1 * imageHeight1) / imageWidth1) - top - top/*pt*/); //height in pt

                    firstImageHeight = (((width1 * imageHeight1) / imageWidth1) * 16);
                    row7.setHeight((short) firstImageHeight);
                    String path = filterdIssueInfoList.get(i).getIssueImagePathOne() + "/" + filterdIssueInfoList.get(i).getIssueImageOneName();

                    if (size > 0) {
                        ByteArrayOutputStream bytes1 = new ByteArrayOutputStream();
                        Bitmap image01 = resizeImage(file1, size);
                        image01.compress(Bitmap.CompressFormat.PNG, 10, bytes1);
                        byte[] imageBytes1 = bytes1.toByteArray();
                        int pictureIdx1 = workbook.addPicture(imageBytes1, Workbook.PICTURE_TYPE_PNG);

                        anchor1.setCol1(0); //first anchor determines upper left position
                        anchor1.setRow1(rownum);
                        anchor1.setDx1(Units.pixelToEMU(left)); //dx = left in px
                        anchor1.setDy1(Units.pixelToEMU(top)); //dy = top in pt

                        anchor1.setCol2(0); //second anchor determines bottom right position
                        anchor1.setRow2(rownum);
                        anchor1.setDx2(Units.pixelToEMU(left + width1)); //dx = left + wanted width in px
                        anchor1.setDy2(Units.pixelToEMU(top + height1)); //dy= top + wanted height in pt


                        drawing1.createPicture(anchor1, pictureIdx1);
                    } else {

                        ByteArrayOutputStream bytes1 = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 10, bytes1);
                        byte[] imageBytes1 = bytes1.toByteArray();
                        int pictureIdx1 = workbook.addPicture(imageBytes1, Workbook.PICTURE_TYPE_PNG);

                        anchor1.setCol1(0); //first anchor determines upper left position
                        anchor1.setRow1(rownum);
                        anchor1.setDx1(Units.pixelToEMU(left)); //dx = left in px
                        anchor1.setDy1(Units.pixelToEMU(top)); //dy = top in pt

                        anchor1.setCol2(0); //second anchor determines bottom right position
                        anchor1.setRow2(rownum);
                        anchor1.setDx2(Units.pixelToEMU(left + width1)); //dx = left + wanted width in px
                        anchor1.setDy2(Units.pixelToEMU(top + height1)); //dy= top + wanted height in pt

                        drawing1.createPicture(anchor1, pictureIdx1);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            cellnum = cellnum + 1;

            //Image 2
            if (!TextUtils.isEmpty(filterdIssueInfoList.get(i).getIssueImagePathTwo())) {
                try {
                    CreationHelper helper2 = workbook.getCreationHelper();
                    Drawing drawing2 = sheet.createDrawingPatriarch();
                    ClientAnchor anchor2 = helper2.createClientAnchor();
                    //anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
                    anchor2.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    File file2 = new File(filterdIssueInfoList.get(i).getIssueImagePathTwo() + "/" + filterdIssueInfoList.get(i).getIssueImageTwoName());
                    BitmapFactory.Options options2 = new BitmapFactory.Options();
                    options2.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(file2.getAbsolutePath(), options2);
                    int imageHeight2 = options2.outHeight;
                    int imageWidth2 = options2.outWidth;

                    int left2 = 10; // 20px
                    int top2 = 10; // 20pt
                    int width2 = Math.round(/*sheet.getColumnWidthInPixels(1)*/150 - left2 - left2); //width in px
                    //int height = Math.round(row2.getHeightInPoints() - top - 10/*pt*/); //height in pt
                    int height2 = Math.round(((width2 * imageHeight2) / imageWidth2) - top2 - top2/*pt*/); //height in pt

                    int secondImageHeight = (((width2 * imageHeight2) / imageWidth2) * 16);
                    if (secondImageHeight > firstImageHeight) {
                        row7.setHeight((short) secondImageHeight);
                    }

                    String path = filterdIssueInfoList.get(i).getIssueImagePathTwo() + "/" + filterdIssueInfoList.get(i).getIssueImageTwoName();

                    if (size > 0) {
                        Bitmap image02 = resizeImage(file2, size);
                        ByteArrayOutputStream bytes2 = new ByteArrayOutputStream();
                        image02.compress(Bitmap.CompressFormat.PNG, 10, bytes2);
                        byte[] imageBytes2 = bytes2.toByteArray();
                        int pictureIdx2 = workbook.addPicture(imageBytes2, Workbook.PICTURE_TYPE_PNG);

                        anchor2.setCol1(1); //first anchor determines upper left position
                        anchor2.setRow1(rownum);
                        anchor2.setDx1(Units.pixelToEMU(left2)); //dx = left in px
                        anchor2.setDy1(Units.pixelToEMU(top2)); //dy = top in pt

                        anchor2.setCol2(1); //second anchor determines bottom right position
                        anchor2.setRow2(rownum);
                        anchor2.setDx2(Units.pixelToEMU(left2 + width2)); //dx = left + wanted width in px
                        anchor2.setDy2(Units.pixelToEMU(top2 + height2)); //dy= top + wanted height in pt

                        drawing2.createPicture(anchor2, pictureIdx2);
                    } else {
                        ByteArrayOutputStream bytes2 = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 10, bytes2);
                        byte[] imageBytes2 = bytes2.toByteArray();
                        int pictureIdx2 = workbook.addPicture(imageBytes2, Workbook.PICTURE_TYPE_PNG);

                        anchor2.setCol1(1); //first anchor determines upper left position
                        anchor2.setRow1(rownum);
                        anchor2.setDx1(Units.pixelToEMU(left2)); //dx = left in px
                        anchor2.setDy1(Units.pixelToEMU(top2)); //dy = top in pt

                        anchor2.setCol2(1); //second anchor determines bottom right position
                        anchor2.setRow2(rownum);
                        anchor2.setDx2(Units.pixelToEMU(left2 + width2)); //dx = left + wanted width in px
                        anchor2.setDy2(Units.pixelToEMU(top2 + height2)); //dy= top + wanted height in pt

                        drawing2.createPicture(anchor2, pictureIdx2);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            cellnum = cellnum + 1;

            //Image 3
            if (!TextUtils.isEmpty(filterdIssueInfoList.get(i).getIssueImagePathThree())) {
                try {
                    CreationHelper helper3 = workbook.getCreationHelper();
                    Drawing drawing3 = sheet.createDrawingPatriarch();
                    ClientAnchor anchor3 = helper3.createClientAnchor();
                    //anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
                    anchor3.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    File file3 = new File(filterdIssueInfoList.get(i).getIssueImagePathThree() + "/" + filterdIssueInfoList.get(i).getIssueImageThreeName());
                    BitmapFactory.Options options3 = new BitmapFactory.Options();
                    options3.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(file3.getAbsolutePath(), options3);
                    int imageHeight3 = options3.outHeight;
                    int imageWidth3 = options3.outWidth;

                    int left3 = 10; // 20px
                    int top3 = 10; // 20pt
                    int width3 = Math.round(/*sheet.getColumnWidthInPixels(1)*/150 - left3 - left3); //width in px
                    //int height = Math.round(row2.getHeightInPoints() - top - 10/*pt*/); //height in pt
                    int height3 = Math.round(((width3 * imageHeight3) / imageWidth3) - top3 - top3/*pt*/); //height in pt

                    int thirdImageHeight = (((width3 * imageHeight3) / imageWidth3) * 16);
                    if (thirdImageHeight > firstImageHeight) {
                        row7.setHeight((short) thirdImageHeight);
                    }

                    String path = filterdIssueInfoList.get(i).getIssueImagePathThree() + "/" + filterdIssueInfoList.get(i).getIssueImageThreeName();

                    if (size > 0) {
                        Bitmap image03 = resizeImage(file3, size);
                        ByteArrayOutputStream bytes3 = new ByteArrayOutputStream();
                        image03.compress(Bitmap.CompressFormat.PNG, 10, bytes3);
                        byte[] imageBytes3 = bytes3.toByteArray();
                        int pictureIdx3 = workbook.addPicture(imageBytes3, Workbook.PICTURE_TYPE_PNG);

                        anchor3.setCol1(2); //first anchor determines upper left position
                        anchor3.setRow1(rownum);
                        anchor3.setDx1(Units.pixelToEMU(left3)); //dx = left in px
                        anchor3.setDy1(Units.pixelToEMU(top3)); //dy = top in pt

                        anchor3.setCol2(2); //second anchor determines bottom right position
                        anchor3.setRow2(rownum);
                        anchor3.setDx2(Units.pixelToEMU(left3 + width3)); //dx = left + wanted width in px
                        anchor3.setDy2(Units.pixelToEMU(top3 + height3)); //dy= top + wanted height in pt

                        drawing3.createPicture(anchor3, pictureIdx3);
                    } else {
                        ByteArrayOutputStream bytes3 = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 10, bytes3);
                        byte[] imageBytes3 = bytes3.toByteArray();
                        int pictureIdx3 = workbook.addPicture(imageBytes3, Workbook.PICTURE_TYPE_PNG);

                        anchor3.setCol1(2); //first anchor determines upper left position
                        anchor3.setRow1(rownum);
                        anchor3.setDx1(Units.pixelToEMU(left3)); //dx = left in px
                        anchor3.setDy1(Units.pixelToEMU(top3)); //dy = top in pt

                        anchor3.setCol2(2); //second anchor determines bottom right position
                        anchor3.setRow2(rownum);
                        anchor3.setDx2(Units.pixelToEMU(left3 + width3)); //dx = left + wanted width in px
                        anchor3.setDy2(Units.pixelToEMU(top3 + height3)); //dy= top + wanted height in pt

                        drawing3.createPicture(anchor3, pictureIdx3);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            cellnum = cellnum + 1;

            //Image 4
            if (!TextUtils.isEmpty(filterdIssueInfoList.get(i).getIssueImagePathFour())) {
                try {
                    CreationHelper helper4 = workbook.getCreationHelper();
                    Drawing drawing4 = sheet.createDrawingPatriarch();
                    ClientAnchor anchor4 = helper4.createClientAnchor();
                    //anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
                    anchor4.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    File file4 = new File(filterdIssueInfoList.get(i).getIssueImagePathFour() + "/" + filterdIssueInfoList.get(i).getIssueImageFourName());
                    BitmapFactory.Options options4 = new BitmapFactory.Options();
                    options4.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(file4.getAbsolutePath(), options4);
                    int imageHeight4 = options4.outHeight;
                    int imageWidth4 = options4.outWidth;

                    int left4 = 10; // 20px
                    int top4 = 10; // 20pt
                    int width4 = Math.round(/*sheet.getColumnWidthInPixels(1)*/150 - left4 - left4); //width in px
                    //int height = Math.round(row2.getHeightInPoints() - top - 10/*pt*/); //height in pt
                    int height4 = Math.round(((width4 * imageHeight4) / imageWidth4) - top4 - top4/*pt*/); //height in pt

                    int fourthImageHeight = (((width4 * imageHeight4) / imageWidth4) * 16);
                    if (fourthImageHeight > firstImageHeight) {
                        row7.setHeight((short) fourthImageHeight);
                    }

                    String path = filterdIssueInfoList.get(i).getIssueImagePathFour() + "/" + filterdIssueInfoList.get(i).getIssueImageFourName();

                    if (size > 0) {
                        Bitmap image04 = resizeImage(file4, size);
                        ByteArrayOutputStream bytes4 = new ByteArrayOutputStream();
                        image04.compress(Bitmap.CompressFormat.PNG, 10, bytes4);
                        byte[] imageBytes4 = bytes4.toByteArray();
                        int pictureIdx4 = workbook.addPicture(imageBytes4, Workbook.PICTURE_TYPE_PNG);

                        anchor4.setCol1(3); //first anchor determines upper left position
                        anchor4.setRow1(rownum);
                        anchor4.setDx1(Units.pixelToEMU(left4)); //dx = left in px
                        anchor4.setDy1(Units.pixelToEMU(top4)); //dy = top in pt

                        anchor4.setCol2(3); //second anchor determines bottom right position
                        anchor4.setRow2(rownum);
                        anchor4.setDx2(Units.pixelToEMU(left4 + width4)); //dx = left + wanted width in px
                        anchor4.setDy2(Units.pixelToEMU(top4 + height4)); //dy= top + wanted height in pt

                        drawing4.createPicture(anchor4, pictureIdx4);
                    } else {
                        ByteArrayOutputStream bytes4 = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 10, bytes4);
                        byte[] imageBytes4 = bytes4.toByteArray();
                        int pictureIdx4 = workbook.addPicture(imageBytes4, Workbook.PICTURE_TYPE_PNG);

                        anchor4.setCol1(3); //first anchor determines upper left position
                        anchor4.setRow1(rownum);
                        anchor4.setDx1(Units.pixelToEMU(left4)); //dx = left in px
                        anchor4.setDy1(Units.pixelToEMU(top4)); //dy = top in pt

                        anchor4.setCol2(3); //second anchor determines bottom right position
                        anchor4.setRow2(rownum);
                        anchor4.setDx2(Units.pixelToEMU(left4 + width4)); //dx = left + wanted width in px
                        anchor4.setDy2(Units.pixelToEMU(top4 + height4)); //dy= top + wanted height in pt

                        drawing4.createPicture(anchor4, pictureIdx4);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            cellnum = cellnum + 1;

            //Image 5
            if (!TextUtils.isEmpty(filterdIssueInfoList.get(i).getIssueImagePathFive())) {
                try {
                    CreationHelper helper5 = workbook.getCreationHelper();
                    Drawing drawing5 = sheet.createDrawingPatriarch();
                    ClientAnchor anchor5 = helper5.createClientAnchor();
                    //anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
                    anchor5.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    File file5 = new File(filterdIssueInfoList.get(i).getIssueImagePathFive() + "/" + filterdIssueInfoList.get(i).getIssueImageFiveName());
                    BitmapFactory.Options options5 = new BitmapFactory.Options();
                    options5.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(file5.getAbsolutePath(), options5);
                    int imageHeight5 = options5.outHeight;
                    int imageWidth5 = options5.outWidth;

                    int left5 = 10; // 20px
                    int top5 = 10; // 20pt
                    int width5 = Math.round(/*sheet.getColumnWidthInPixels(1)*/150 - left5 - left5); //width in px
                    //int height = Math.round(row2.getHeightInPoints() - top - 10/*pt*/); //height in pt
                    int height5 = Math.round(((width5 * imageHeight5) / imageWidth5) - top5 - top5/*pt*/); //height in pt

                    int fiffthImageHeight = (((width5 * imageHeight5) / imageWidth5) * 16);
                    if (fiffthImageHeight > firstImageHeight) {
                        row7.setHeight((short) fiffthImageHeight);
                    }

                    String path = filterdIssueInfoList.get(i).getIssueImagePathFive() + "/" + filterdIssueInfoList.get(i).getIssueImageFiveName();

                    if (size > 0) {
                        Bitmap image05 = resizeImage(file5, size);
                        ByteArrayOutputStream bytes5 = new ByteArrayOutputStream();
                        image05.compress(Bitmap.CompressFormat.PNG, 10, bytes5);
                        byte[] imageBytes5 = bytes5.toByteArray();
                        int pictureIdx5 = workbook.addPicture(imageBytes5, Workbook.PICTURE_TYPE_PNG);

                        anchor5.setCol1(4); //first anchor determines upper left position
                        anchor5.setRow1(rownum);
                        anchor5.setDx1(Units.pixelToEMU(left5)); //dx = left in px
                        anchor5.setDy1(Units.pixelToEMU(top5)); //dy = top in pt

                        anchor5.setCol2(4); //second anchor determines bottom right position
                        anchor5.setRow2(rownum);
                        anchor5.setDx2(Units.pixelToEMU(left5 + width5)); //dx = left + wanted width in px
                        anchor5.setDy2(Units.pixelToEMU(top5 + height5)); //dy= top + wanted height in pt
                        drawing5.createPicture(anchor5, pictureIdx5);
                    } else {
                        ByteArrayOutputStream bytes5 = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 10, bytes5);
                        byte[] imageBytes5 = bytes5.toByteArray();
                        int pictureIdx5 = workbook.addPicture(imageBytes5, Workbook.PICTURE_TYPE_PNG);

                        anchor5.setCol1(4); //first anchor determines upper left position
                        anchor5.setRow1(rownum);
                        anchor5.setDx1(Units.pixelToEMU(left5)); //dx = left in px
                        anchor5.setDy1(Units.pixelToEMU(top5)); //dy = top in pt

                        anchor5.setCol2(4); //second anchor determines bottom right position
                        anchor5.setRow2(rownum);
                        anchor5.setDx2(Units.pixelToEMU(left5 + width5)); //dx = left + wanted width in px
                        anchor5.setDy2(Units.pixelToEMU(top5 + height5)); //dy= top + wanted height in pt
                        drawing5.createPicture(anchor5, pictureIdx5);

                        drawing5.createPicture(anchor5, pictureIdx5);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            cellnum = cellnum + 1;


            // Title
            Cell cell1 = row7.createCell(cellnum++);
            cell1.setCellValue((String) filterdIssueInfoList.get(i).getIssueTitle());

            // description
            Cell cell2 = row7.createCell(cellnum++);
            cell2.setCellValue((String) filterdIssueInfoList.get(i).getIssueDes());

            // assign to
            Cell cell3 = row7.createCell(cellnum++);

            cell3.setCellValue((String) filterdIssueInfoList.get(i).getIssueAssignTo());


            // issue status
            Cell cell4 = row7.createCell(cellnum++);
            cell4.setCellValue((String) filterdIssueInfoList.get(i).getIssueStatus());


            String issueCreate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), filterdIssueInfoList.get(i).getIssueDateRaised());
            String issueDue = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), filterdIssueInfoList.get(i).getIssueDateFix());


            // issue raised date
            Cell cell5 = row7.createCell(cellnum++);
            cell5.setCellValue((String) issueCreate);

            // issue raised date
            Cell cell6 = row7.createCell(cellnum++);
            cell6.setCellValue((String) issueDue);

            // issue category
            Cell cell7 = row7.createCell(cellnum++);
            if (filterdIssueInfoList.get(i).getIssueCategory().equalsIgnoreCase(getString(R.string.notApplicable))) {
                cell7.setCellValue((" "));
            } else {
                cell7.setCellValue(filterdIssueInfoList.get(i).getIssueCategory());
            }

            sheet.setColumnWidth(0, (15 * 350));
            sheet.setColumnWidth(1, (15 * 350));
            sheet.setColumnWidth(2, (15 * 350));
            sheet.setColumnWidth(3, (15 * 350));
            sheet.setColumnWidth(4, (15 * 350));
            sheet.setColumnWidth(5, (15 * 350));
            sheet.setColumnWidth(6, (15 * 350));
            sheet.setColumnWidth(7, (15 * 350));
            sheet.setColumnWidth(8, (15 * 350));
            sheet.setColumnWidth(9, (15 * 350));
            sheet.setColumnWidth(10, (15 * 350));
            sheet.setColumnWidth(11, (15 * 350));

            rownum = rownum + 1;
        }

        File file = new File(wallpaperDirectory, fileName);
        FileOutputStream os = null;
        try {
            os = new FileOutputStream(file);
            workbook.write(os);
            Log.w("FileUtils", "Writing file" + file);
            success = true;
        } catch (IOException e) {
            Log.w("FileUtils", "Error writing " + file, e);
        } catch (Exception e) {
            Log.w("FileUtils", "Failed to save file", e);
        } finally {
            try {
                if (null != os)
                    os.close();
            } catch (Exception ex) {
            }
        }

        TimeZone tz = TimeZone.getDefault();
        Calendar c = Calendar.getInstance(tz);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);

        PdfReportInfo obj = new PdfReportInfo();
        obj.setName(fileName);
        obj.setType("Excel");
        obj.setDate(sdf.format(c.getTime()));
        Log.e("filename", fileName);
        LocalDatabase.getInstance().addPdfReportFileName(obj);
        //dismiss();
        // reinitAdapter();
        //dismissProgressDialog();

    }

    private void generateExcelWithSingleImage(List<Issue> filterdIssueInfoList) {
        try {
//            wallpaperDirectory = new File(Environment.getExternalStorageDirectory(), "Site_Inspection");
            wallpaperDirectory = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString(), "Site_Inspection");
            if (!wallpaperDirectory.exists()) {
                wallpaperDirectory.mkdirs();
            }
            file = new File(wallpaperDirectory, fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.e("Test1", "Running....");


        boolean success = false;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sample sheet");
        Log.e("Test2", "Running....");

        //Set Header Font
        org.apache.poi.ss.usermodel.Font mainheaderFont = workbook.createFont();;
        Log.e("Test3", "Running....");
        mainheaderFont.setColor(IndexedColors.BLACK.getIndex());
        mainheaderFont.setFontHeightInPoints((short) 14);

        //Set Header Font
        Log.e("Test4", "Running....");
        org.apache.poi.ss.usermodel.Font mainTextFont =workbook.createFont();;
        mainTextFont.setColor(IndexedColors.BLACK.getIndex());
        mainTextFont.setFontHeightInPoints((short) 14);

        //Set Header Font
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();;
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerFont.setFontHeightInPoints((short) 12);


        CellStyle mainstyle = workbook.createCellStyle();
        Log.e("Test5", "Running....");
        //style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        mainstyle.setAlignment(HorizontalAlignment.LEFT);
        mainstyle.setFont(mainheaderFont);

        CellStyle mainTextstyle = workbook.createCellStyle();
        mainTextstyle.setAlignment(HorizontalAlignment.LEFT);
        mainTextstyle.setFont(mainTextFont);

        CellStyle style = workbook.createCellStyle();
        Log.e("Test6", "Running....");
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFont(headerFont);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Create a new font and alter it.
        /*Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);*/

        //-----------row0----------------//
        Row row0 = sheet.createRow(0);
        Cell cell0_1 = row0.createCell(0);
        cell0_1.setCellValue(new XSSFRichTextString(getString(R.string.project_name)+": "));
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));
        Log.e("Test6", "Running....");
        cell0_1.setCellStyle(mainstyle);

        Cell cell0_2 = row0.createCell(1);
        cell0_2.setCellValue(new XSSFRichTextString(projectName));
        cell0_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));

        Row row1 = sheet.createRow(1);
        Cell cell0_8 = row1.createCell(0);
        cell0_8.setCellValue(new XSSFRichTextString(getString(R.string.site_location)+" : "));
        //sheet.addMergedRegion(new CellRangeAddress(0,0,0,5));
        cell0_8.setCellStyle(mainstyle);

        Cell cell0_9 = row1.createCell(1);
        cell0_9.setCellValue(new XSSFRichTextString(type.getProjectLocation()));
        cell0_9.setCellStyle(mainTextstyle);


        //-----------row1----------------//
        Row row2 = sheet.createRow(2);
        Cell cell1_1 = row2.createCell(0);
        cell1_1.setCellValue(new XSSFRichTextString(getString(R.string.project_code)+" : "));
        cell1_1.setCellStyle(mainstyle);

        Cell cell1_2 = row2.createCell(1);
        cell1_2.setCellValue(new XSSFRichTextString(projectCode));
        cell1_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(1,1,0,5));

        //-----------row2----------------//
        Row row3 = sheet.createRow(3);
        Cell cell2_1 = row3.createCell(0);
        cell2_1.setCellValue(new XSSFRichTextString(getString(R.string.project_date)+" : "));
        cell2_1.setCellStyle(mainstyle);

        String issueCreateDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), projectDate);

        Cell cell2_2 = row3.createCell(1);
        cell2_2.setCellValue(new XSSFRichTextString(issueCreateDate));
        cell2_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(2,2,0,5));


        //-----------row3----------------//
        Row row4 = sheet.createRow(4);
        Cell cell3_1 = row4.createCell(0);
        cell3_1.setCellValue(new XSSFRichTextString(getString(R.string.Prepared_for)+" : "));
        cell3_1.setCellStyle(mainstyle);

        Cell cell3_2 = row4.createCell(1);
        cell3_2.setCellValue(new XSSFRichTextString(strPreparedFor));
        cell3_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(3,3,0,5));

        //-----------row4----------------//
        Row row5 = sheet.createRow(5);
        Cell cell4_1 = row5.createCell(0);
        cell4_1.setCellValue(new XSSFRichTextString(getString(R.string.identified_issues)+" : "));
        cell4_1.setCellStyle(mainstyle);

        Cell cell4_2 = row5.createCell(1);
        cell4_2.setCellValue(new XSSFRichTextString(String.valueOf(filterdIssueInfoList.size())));
        cell4_2.setCellStyle(mainTextstyle);
        //sheet.addMergedRegion(new CellRangeAddress(4,4,0,5));

        //-----------row5----------------//


        //-----------row6----------------//
        Row row6 = sheet.createRow(6);

        Cell cellA1 = row6.createCell(0);
        cellA1.setCellValue(new XSSFRichTextString(getString(R.string.issue_image_one)));
        cellA1.setCellStyle(style);

        Cell cellA = row6.createCell(1);
        cellA.setCellValue(new XSSFRichTextString(title));
        cellA.setCellStyle(style);

        Cell cellF = row6.createCell(2);
        cellF.setCellValue(new XSSFRichTextString(getString(R.string.description)));
        cellF.setCellStyle(style);

        Cell cellB = row6.createCell(3);
        cellB.setCellValue(new XSSFRichTextString(assignTo));
        cellB.setCellStyle(style);

        Cell cellC = row6.createCell(4);
        cellC.setCellValue(new XSSFRichTextString(getString(R.string.status)));
        cellC.setCellStyle(style);

        Cell cellD = row6.createCell(5);
        cellD.setCellValue(new XSSFRichTextString(dateRaised));
        cellD.setCellStyle(style);

        Cell cellE = row6.createCell(6);
        cellE.setCellValue(new XSSFRichTextString(dueDate));
        cellE.setCellStyle(style);

        Cell cellG = row6.createCell(7);
        cellG.setCellValue(new XSSFRichTextString(getString(R.string.tag)));
        cellG.setCellStyle(style);


        //-----------row7----------------//
        //Map<Integer, Object[]> data = new HashMap<Integer, Object[]>();
        int rownum = 7;
        for (int i = 0; i < filterdIssueInfoList.size(); i++) {

            Row row7 = sheet.createRow(rownum);
            int cellnum = 0;


            //Image 1
            int firstImageHeight = 0;
            if (!TextUtils.isEmpty(filterdIssueInfoList.get(i).getIssueImagePathOne())) {
                try {
                    CreationHelper helper1 = workbook.getCreationHelper();
                    Drawing drawing1 = sheet.createDrawingPatriarch();
                    ClientAnchor anchor1 = helper1.createClientAnchor();
                    //anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
                    anchor1.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    File file1 = new File(filterdIssueInfoList.get(i).getIssueImagePathOne() + "/" + filterdIssueInfoList.get(i).getIssueImageOneName());
                    BitmapFactory.Options options1 = new BitmapFactory.Options();
                    options1.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(file1.getAbsolutePath(), options1);
                    int imageHeight1 = options1.outHeight;
                    int imageWidth1 = options1.outWidth;

                    int left = 10; // 20px
                    int top = 10; // 20pt
                    int width1 = Math.round(/*sheet.getColumnWidthInPixels(1)*/150 - left - left); //width in px
                    //int height = Math.round(row2.getHeightInPoints() - top - 10/*pt*/); //height in pt
                    int height1 = Math.round(((width1 * imageHeight1) / imageWidth1) - top - top/*pt*/); //height in pt
                    Log.e("ExcelImageRunning1", "Okkkkkkk");

                    firstImageHeight = (((width1 * imageHeight1) / imageWidth1) * 16);
                    row7.setHeight((short) firstImageHeight);
                    String path = filterdIssueInfoList.get(i).getIssueImagePathOne() + "/" + filterdIssueInfoList.get(i).getIssueImageOneName();

                    if (size > 0) {
                        ByteArrayOutputStream bytes1 = new ByteArrayOutputStream();
                        Bitmap image01 = resizeImage(file1, size);
                        image01.compress(Bitmap.CompressFormat.PNG, 10, bytes1);
                        byte[] imageBytes1 = bytes1.toByteArray();
                        int pictureIdx1 = workbook.addPicture(imageBytes1, Workbook.PICTURE_TYPE_PNG);
                        anchor1.setCol1(0); //first anchor determines upper left position
                        anchor1.setRow1(rownum);
                        anchor1.setDx1(Units.pixelToEMU(left)); //dx = left in px
                        anchor1.setDy1(Units.pixelToEMU(top)); //dy = top in pt

                        anchor1.setCol2(0); //second anchor determines bottom right position
                        anchor1.setRow2(rownum);
                        anchor1.setDx2(Units.pixelToEMU(left + width1)); //dx = left + wanted width in px
                        anchor1.setDy2(Units.pixelToEMU(top + height1)); //dy= top + wanted height in pt

                        drawing1.createPicture(anchor1, pictureIdx1);
                    } else {
                        ByteArrayOutputStream bytes1 = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 10, bytes1);
                        byte[] imageBytes1 = bytes1.toByteArray();
                        int pictureIdx1 = workbook.addPicture(imageBytes1, Workbook.PICTURE_TYPE_PNG);

                        anchor1.setCol1(0); //first anchor determines upper left position
                        anchor1.setRow1(rownum);
                        anchor1.setDx1(Units.pixelToEMU(left)); //dx = left in px
                        anchor1.setDy1(Units.pixelToEMU(top)); //dy = top in pt

                        anchor1.setCol2(0); //second anchor determines bottom right position
                        anchor1.setRow2(rownum);
                        anchor1.setDx2(Units.pixelToEMU(left + width1)); //dx = left + wanted width in px
                        anchor1.setDy2(Units.pixelToEMU(top + height1)); //dy= top + wanted height in pt

                        drawing1.createPicture(anchor1, pictureIdx1);

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            cellnum = cellnum + 1;


            // Title
            Cell cell1 = row7.createCell(cellnum++);
            cell1.setCellValue((String) filterdIssueInfoList.get(i).getIssueTitle());

            // description
            Cell cell2 = row7.createCell(cellnum++);
            cell2.setCellValue((String) filterdIssueInfoList.get(i).getIssueDes());

            // assign to
            Cell cell3 = row7.createCell(cellnum++);

            cell3.setCellValue((String) filterdIssueInfoList.get(i).getIssueAssignTo());


            // issue status
            Cell cell4 = row7.createCell(cellnum++);
            cell4.setCellValue((String) filterdIssueInfoList.get(i).getIssueStatus());


            String issueCreate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), filterdIssueInfoList.get(i).getIssueDateRaised());
            String issueDue = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), filterdIssueInfoList.get(i).getIssueDateFix());


            // issue raised date
            Cell cell5 = row7.createCell(cellnum++);
            cell5.setCellValue((String) issueCreate);

            // issue raised date
            Cell cell6 = row7.createCell(cellnum++);
            cell6.setCellValue((String) issueDue);

            // issue category
            Cell cell7 = row7.createCell(cellnum++);
            if (filterdIssueInfoList.get(i).getIssueCategory().equalsIgnoreCase(getString(R.string.notApplicable))) {
                cell7.setCellValue((" "));
            } else {
                cell7.setCellValue(filterdIssueInfoList.get(i).getIssueCategory());
            }


            sheet.setColumnWidth(0, (15 * 350));
            sheet.setColumnWidth(1, (15 * 350));
            sheet.setColumnWidth(2, (15 * 350));
            sheet.setColumnWidth(3, (15 * 350));
            sheet.setColumnWidth(4, (15 * 350));
            sheet.setColumnWidth(5, (15 * 350));
            sheet.setColumnWidth(6, (15 * 350));
            sheet.setColumnWidth(7, (15 * 350));
            sheet.setColumnWidth(8, (15 * 350));

            rownum = rownum + 1;
        }

        File file = new File(wallpaperDirectory, fileName);
        FileOutputStream os = null;
        try {
            os = new FileOutputStream(file);
            workbook.write(os);
            Log.w("FileUtils", "Writing file" + file);
            success = true;
        } catch (IOException e) {
            Log.w("FileUtils", "Error writing " + file, e);
        } catch (Exception e) {
            Log.w("FileUtils", "Failed to save file", e);
        } finally {
            try {
                if (null != os)
                    os.close();
            } catch (Exception ex) {
            }
        }

        TimeZone tz = TimeZone.getDefault();
        Calendar c = Calendar.getInstance(tz);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);

        PdfReportInfo obj = new PdfReportInfo();
        obj.setName(fileName);
        obj.setType("Excel");
        obj.setDate(sdf.format(c.getTime()));
        Log.e("filename", fileName);
        LocalDatabase.getInstance().addPdfReportFileName(obj);
        //dismiss();
        // reinitAdapter();
        //dismissProgressDialog();
    }


    public void createPdfWithoutIamge(final List<Issue> issueList) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                createPdfWithoutImage(issueList, GenerateReport.this);
                //dismiss();
                GenerateReport.this.dismissProgressDialog();
                setResult(100);
                GenerateReport.this.finish();
                reinitAdapter();
                //dismissProgressDialog();
            }
        }).start();
        /*new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                GenerateReportParameters report = createPdfWithoutImage(issueList, getActivity());
                Bundle bundle = new Bundle();
                bundle.putSerializable("REPORT", (Serializable) report);
                Message message = new Message();
                message.setData(bundle);
                handler1.sendMessage(message);
            }
        }, 1000);*/
    }


    public void createPdfWithImage(final List<Issue> issueList) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                createPdfWithImage(issueList, GenerateReport.this);
                //dismiss();
                GenerateReport.this.dismissProgressDialog();
                setResult(100);
                GenerateReport.this.finish();

                reinitAdapter();
                //dismissProgressDialog();
            }
        }).start();
        /*new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                GenerateReportParameters report = createPdfWithImage(issueList, getActivity());
                Bundle bundle = new Bundle();
                bundle.putSerializable("REPORT", (Serializable) report);
                Message message = new Message();
                message.setData(bundle);
                handler.sendMessage(message);
            }
        }, 1000);*/
    }

    public void createPdfWithImage(List<Issue> issueList, final Context context) {

        try {

            //String fileStorePath=Util.getImageStorePath(this,generalCustomization.getInternalPath(),"");
//            File localFolder = new File(Environment.getExternalStorageDirectory(), "Site_Inspection");
            File localFolder = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString(), "Site_Inspection");
            if (!localFolder.exists()) {
                localFolder.mkdirs();
            }

            // Write stream output to local file
            // current date
            TimeZone tz = TimeZone.getDefault();
            Calendar c = Calendar.getInstance(tz);
            SimpleDateFormat sdf1 = new SimpleDateFormat("dd_MM_yyyy_hh_mm_ss", Locale.ENGLISH);
            SimpleDateFormat sdf2 = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
            String fileName = projectCode + sdf1.format(c.getTime()) + ".pdf";
            final File file = new File(localFolder, fileName);
            PdfReportInfo obj = new PdfReportInfo();
            obj.setName(fileName);
            obj.setType("PDF");
            obj.setDate(sdf2.format(c.getTime()));
            //obj.setFilePath(fileStorePath);
            Log.e("filename", fileName);
            LocalDatabase.getInstance().addPdfReportFileName(obj);
            // Write stream output to local file
            // current date
            // step 1
            Document document = new Document(PageSize.A4, 0, 0, 0, 0);

            // step 2
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(file));

            String headerFooter = Root.getDefaultAppSharedPreferences(Root.getAppContext())
                    .getString(Constant.REPORT_PAGENUMBER, "true");
            if (!TextUtils.isEmpty(headerFooter) && headerFooter.equals("true")) {
                HeaderFooterPageEvent event = new HeaderFooterPageEvent();
                writer.setPageEvent(event);
            }

            // step 3
            document.open();
            // step 4
            addContent(document, issueList, true);
            // step 5
            document.close();

        } catch (Exception e) {
            //dismissProgressDialog();
            e.printStackTrace();
        }


        //return null;
    }


    private void addContent(Document document, List<Issue> issueList, boolean isWithImage) throws DocumentException, IOException {

        Log.d("data", "add content " + issueList.size());
        com.itextpdf.text.Font catFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.UNDEFINED, 20,
                com.itextpdf.text.Font.BOLD);
        com.itextpdf.text.Font subFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.TIMES_ROMAN, 16,
                com.itextpdf.text.Font.BOLD);

        document.setMargins(20, 20, 40, 40);
        //document.setMargins(0, 0, 0, 0);

        // check for cover page
        if (isCoverPage.equals("true")) {
            // if (!strCompanyName.isEmpty() || !strPersonName.isEmpty() || !strLogoName.isEmpty() || !strSignatureName.isEmpty()) {
            addCoverPage(document, String.valueOf(issueList.size()));
            document.newPage();
//            } else {
//                Paragraph paragraph = new Paragraph();
//                addEmptyLine(paragraph, 2);
//               // document.add(paragraph);
//            }

        } else {
            Paragraph paragraph = new Paragraph();
            addEmptyLine(paragraph, 2);
            // document.add(paragraph);
        }

        if (isWithImage) {
            strAddMultipleImage = Root.getDefaultAppSharedPreferences(GenerateReport.this)
                    .getString(Constant.ADD_SINGLE_IMAGE, "false");

            Log.d("data", "Generate report" + strAddMultipleImage);
            if (strAddMultipleImage.equalsIgnoreCase("true")) {
                createTableWithImage(document, issueList);
            } else {
                createTableWithSingleImage(document, issueList);

            }


        } else {
            createTableWithoutImage(document, issueList);
        }


    }


    private void addCoverPage(Document document, String issueNum) throws DocumentException, IOException {

        BaseFont newFonttest = BaseFont.createFont("assets/arial.ttf", BaseFont.IDENTITY_H,BaseFont.NOT_EMBEDDED);

        com.itextpdf.text.Font mainFont = new com.itextpdf.text.Font(newFonttest, 22,
                com.itextpdf.text.Font.BOLD);
        mainFont.setColor(new BaseColor(34, 120, 212));

        com.itextpdf.text.Font subFont = new com.itextpdf.text.Font(newFonttest, 18,
                com.itextpdf.text.Font.BOLD);

        com.itextpdf.text.Font greysubFont = new com.itextpdf.text.Font(newFonttest, 18,
                com.itextpdf.text.Font.BOLD);
        greysubFont.setColor(new BaseColor(196, 196, 196));

        Paragraph paragraph = new Paragraph();
        addEmptyLine(paragraph, 2);
        document.add(paragraph);

        Paragraph paragraph1 = new Paragraph(projectName, mainFont);
        paragraph1.setAlignment(Element.ALIGN_CENTER);
        document.add(paragraph1);


        Paragraph paragraph16 = new Paragraph();
        addEmptyLine(paragraph16, 1);
        document.add(paragraph16);

        PdfPTable table = new PdfPTable(3);
        table.setTotalWidth(new float[]{10, 130, 410});
        table.setHorizontalAlignment(Element.ALIGN_CENTER);
//        table.setLockedWidth(true);
//        table.setKeepTogether(true);

        //Ignore

        com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(newFonttest, 1, com.itextpdf.text.Font.BOLD);
        titleFont.setColor(BaseColor.WHITE);

        Phrase phrase1 = new Phrase();
        Phrase phraseinvisible = new Phrase(getString(R.string.hello), titleFont);
        phrase1.add(phraseinvisible);
        PdfPCell firstCell = new PdfPCell(phrase1);
        firstCell.setBorder(0);
        table.addCell(firstCell);

        File fullProjectPath = new File(projectImagePath + "/" + projectImage);

        Bitmap bmproject = getImageFileFromSDCard(fullProjectPath);
//         Bitmap resized = Bitmap.createScaledBitmap(bmproject, 170, 192, true);
        if (bmproject != null) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bmproject.compress(Bitmap.CompressFormat.PNG, 10, bytes);
            byte[] logoimageBytes = bytes.toByteArray();
            Image image = Image.getInstance(logoimageBytes);
//            image.scaleAbsolute(150f, 150f);

            PdfPCell secondCell = new PdfPCell(image, true);
            secondCell.setBackgroundColor(BaseColor.BLACK);
            table.addCell(secondCell);
        }


        Phrase phrase = new Phrase();
        Phrase phraseAddress = new Phrase(type.getProjectLocation(), subFont);
        phrase.add(phraseAddress);
        phrase.add("\n\n");

        Phrase phraseCode = new Phrase(projectCode, subFont);
        phrase.add(phraseCode);
        phrase.add("\n\n");

        String createDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), projectDate);

        Phrase phraseCreatedDate = new Phrase(createDate, subFont);
        phrase.add(phraseCreatedDate);
        phrase.add("\n\n");


        PdfPCell thirdCell = new PdfPCell(phrase);
        thirdCell.setPaddingLeft(30f);
        thirdCell.setPaddingTop(20f);
        thirdCell.setPaddingBottom(20f);
        thirdCell.setBorder(0);
        table.addCell(thirdCell);

        document.add(table);


//        Paragraph paragraph17 = new Paragraph(type.getProjectLocation(), subFont);
//        paragraph17.setAlignment(Element.ALIGN_CENTER);
//        document.add(paragraph17);
//
//        Paragraph paragraph2 = new Paragraph();
//        addEmptyLine(paragraph2, 1);
//        document.add(paragraph2);

//        Paragraph paragraph3 = new Paragraph(projectCode, subFont);
//        paragraph3.setAlignment(Element.ALIGN_CENTER);
//        document.add(paragraph3);
//
//        Paragraph paragraph4 = new Paragraph();
//        addEmptyLine(paragraph4, 1);
//        document.add(paragraph4);


        //    String createDate = Util.getDateWithFormat(settingGenCus.getLabelDateFormat(), projectDate);


//        Paragraph paragraph5 = new Paragraph(createDate, subFont);
//        paragraph5.setAlignment(Element.ALIGN_CENTER);
//        document.add(paragraph5);

        Paragraph paragraph6 = new Paragraph();
        addEmptyLine(paragraph6, 1);
        document.add(paragraph6);

        Paragraph paragraph7 = new Paragraph(getString(R.string.Prepared_for)+" : " +strPreparedFor, greysubFont);
        paragraph7.setAlignment(Element.ALIGN_CENTER);
        document.add(paragraph7);

        Paragraph paragraph8 = new Paragraph();
        addEmptyLine(paragraph8, 1);
        document.add(paragraph8);

        Paragraph paragraph9 = new Paragraph(getString(R.string.identified_issues)+" : " + issueNum, subFont);
        paragraph9.setAlignment(Element.ALIGN_CENTER);
        document.add(paragraph9);

        Paragraph paragraph10 = new Paragraph();
        addEmptyLine(paragraph10, 2);
        document.add(paragraph10);
        File fullPathSignature = new File(signaturePath + "/" + strSignatureName);
        Bitmap bmpSignature = getImageFileFromSDCard(fullPathSignature);
        if (bmpSignature != null) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bmpSignature.compress(Bitmap.CompressFormat.PNG, 10, bytes);
            byte[] signatureimageBytes = bytes.toByteArray();
            Image image = Image.getInstance(signatureimageBytes);
            image.setAlignment(Element.ALIGN_CENTER);
            image.scaleAbsolute(150f, 150f);

            document.add(image);
        }

        if (!strPersonName.equals("")) {

            Paragraph paragraph11 = new Paragraph(getString(R.string.auditor_name)+" : " + strPersonName, greysubFont);
            paragraph11.setAlignment(Element.ALIGN_CENTER);
            document.add(paragraph11);
        }

        Paragraph paragraph12 = new Paragraph();
        addEmptyLine(paragraph12, 1);
        document.add(paragraph12);

        File fullPath = new File(logoPath + "/" + strLogoName);

        Bitmap bmp = getImageFileFromSDCard(fullPath);
        if (bmp != null) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.PNG, 10, bytes);
            byte[] logoimageBytes = bytes.toByteArray();
            Image image = Image.getInstance(logoimageBytes);
            image.setAlignment(Element.ALIGN_CENTER);
            image.scaleAbsolute(150f, 150f);

            document.add(image);
        }
        Paragraph paragraph13 = new Paragraph();
        addEmptyLine(paragraph13, 1);
        document.add(paragraph13);

        Paragraph paragraph14 = new Paragraph(strCompanyName, subFont);
        paragraph14.setAlignment(Element.ALIGN_CENTER);
        document.add(paragraph14);


    }

    private static void addEmptyLine(Paragraph paragraph, int number) {
        for (int i = 0; i < number; i++) {
            paragraph.add(new Paragraph(" "));
        }
    }


    public void createPdfWithoutImage(final List<Issue> issueList, final Context context) {

        try {


//            File localFolder = new File(Environment.getExternalStorageDirectory(), "Site_Inspection");
            File localFolder = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString(), "Site_Inspection");
            if (!localFolder.exists()) {
                localFolder.mkdirs();
            }

            // Write stream output to local file
            // current date
            TimeZone tz = TimeZone.getDefault();
            Calendar c = Calendar.getInstance(tz);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss", Locale.ENGLISH);
            SimpleDateFormat sdf1 = new SimpleDateFormat("dd_MM_yyyy_hh_mm_ss", Locale.ENGLISH);
            SimpleDateFormat sdf2 = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);

            String fileName = projectCode + sdf1.format(c.getTime()) + ".pdf";
            final File file = new File(localFolder, fileName);

            PdfReportInfo obj = new PdfReportInfo();
            obj.setName(fileName);
            obj.setType("PDF");
            obj.setDate(sdf2.format(c.getTime()));
            Log.e("filename", fileName);
            LocalDatabase.getInstance().addPdfReportFileName(obj);

            // step 1
            Document document = new Document(PageSize.A4, 0, 0, 0, 0);
            // step 2
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(file));

            String headerFooter = Root.getDefaultAppSharedPreferences(Root.getAppContext())
                    .getString(Constant.REPORT_PAGENUMBER, "");
            if (!TextUtils.isEmpty(headerFooter) && headerFooter.equals("true")) {
                HeaderFooterPageEvent event = new HeaderFooterPageEvent();
                writer.setPageEvent(event);
            }

            // step 3
            document.open();
            // step 4
            addContent(document, issueList, false);
            // step 5
            document.close();

            /*int n = writer.getPageNumber();
            for (int i = 1; i <= n; i++) {
                document.showTextAligned(new Paragraph(String.format("page %s of %s", i, n)),
                        559, 806, i, TextAlignment.RIGHT, VerticalAlignment.TOP, 0);
                ColumnText.showTextAligned(writer.getDirectContent(),Element.ALIGN_CENTER, new Phrase("Bottom Right"), rect.getRight(), rect.getBottom(), 0);
            }
            document.close();*/

            // Create report object
            /*GenerateReportParameters report = new GenerateReportParameters();
            report.setProjectName(fileName);
            report.setImageType(file.getAbsolutePath());
            String currentDate = Util.getCurrentDate(generalCustomization.getLabelDateFormat());
            SimpleDateFormat sdf3 = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
            Date date = sdf3.parse(currentDate);
            report.setReportDate(date);
            return report;*/
        } catch (Exception e) {
            //dismissProgressDialog();
            e.printStackTrace();
        }
        //return null;
    }

    private Bitmap getImageFileFromSDCard(File fullPath) {
        Bitmap bitmap = null;


        file = new File(String.valueOf(fullPath));
        try {
            FileInputStream fis = new FileInputStream(file);
            bitmap = BitmapFactory.decodeStream(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return bitmap;
    }


    public void reinitAdapter() {
       /* FragmentManager fm = getActivity().getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for(int i=0;i<fragments.size() - 1;i++){
                Fragment fragment = fragments.get(i);
                if(fragment != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if(fragment instanceof ReportFragment) {
                        // do something
                        ((ReportFragment) fragment).initAdapter();
                        break;
                    }

                }
            }
        }*/
    }


    private Bitmap getImageFileFromPath(String filename) {
        Bitmap bitmap = null;
        File file = new File(filename);
        try {
            FileInputStream fis = new FileInputStream(file);
            bitmap = BitmapFactory.decodeStream(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return bitmap;
    }


    private void createTableWithImage(Document document, List<Issue> issueList)
            throws DocumentException, IOException {
        PdfPTable table = new PdfPTable(5);
        table.setTotalWidth(new float[]{120, 120, 120, 120, 120});
        table.setLockedWidth(true);
        table.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.setKeepTogether(true);

        BaseFont newFonttest = BaseFont.createFont("assets/arial.ttf", BaseFont.IDENTITY_H,BaseFont.NOT_EMBEDDED);

        com.itextpdf.text.Font normalFont = new com.itextpdf.text.Font(newFonttest, 12, com.itextpdf.text.Font.NORMAL);
        normalFont.setColor(BaseColor.WHITE);

        com.itextpdf.text.Font normalTableFont = new com.itextpdf.text.Font(newFonttest, 12, com.itextpdf.text.Font.NORMAL);
        normalTableFont.setColor(BaseColor.BLACK);

        /*PdfPCell c1 = new PdfPCell(new Phrase("IMAGES", normalFont));
        c1.setBackgroundColor(BaseColor.BLACK);
        c1.setBorder(10);
        c1.setBorderColor(BaseColor.GRAY);
        c1.setHorizontalAlignment(Element.ALIGN_CENTER);
        c1.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c1);

        c1 = new PdfPCell(new Phrase("DETAILS", normalFont));
        c1.setHorizontalAlignment(Element.ALIGN_CENTER);
        c1.setVerticalAlignment(Element.ALIGN_CENTER);
        c1.setBackgroundColor(BaseColor.BLACK);
        table.addCell(c1);*/


        //table.setHeaderRows(1);

        //  AppDatabase db = BaseApplication.getInstance().getAppDatabase();
        com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(newFonttest, 16, com.itextpdf.text.Font.BOLD);
        titleFont.setColor(BaseColor.BLUE);

        com.itextpdf.text.Font labelColor = new com.itextpdf.text.Font(newFonttest, 13, com.itextpdf.text.Font.NORMAL);
        labelColor.setColor(BaseColor.GRAY);

        com.itextpdf.text.Font valueColor = new com.itextpdf.text.Font(newFonttest, 14, com.itextpdf.text.Font.BOLD);
        valueColor.setColor(BaseColor.BLACK);

        normalTableFont.setColor(BaseColor.RED);
        //com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.UNDEFINED, 12, com.itextpdf.text.Font.BOLD);
        for (int i = 0; i < issueList.size(); i++) {
            Issue issue = issueList.get(i);
            if (!TextUtils.isEmpty(issue.getIssueImagePathOne())) {
                if (!issue.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
                    String path = issue.getIssueImagePathOne() + "/" + issue.getIssueImageOneName();

                    if (size > 0) {
                        File file1 = new File(path);
                        Bitmap image01 = resizeImage(file1, size);
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        image01.compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
//                image.scaleAbsolute(120f, 85f);
//                Log.e("CheckingwidhandHeight"," " +image.getScaledWidth()+" "+image.getScaledHeight());
                        PdfPCell firstCell = new PdfPCell(image, true);
                        firstCell.setPaddingTop(10f);
                        firstCell.setPaddingRight(5f);
                        firstCell.setPaddingLeft(5f);
                        firstCell.setPaddingBottom(10f);
                        if (TextUtils.isEmpty(issue.getIssueImagePathTwo()) || TextUtils.isEmpty(issue.getIssueImagePathThree())) {
                            firstCell.setBorder(Rectangle.BOTTOM);
                        } else {
                            if (issue.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo") || issue.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                                firstCell.setBorder(Rectangle.BOTTOM);
                            } else {
                                firstCell.setBorder(0);
                            }
                        }
                        table.addCell(firstCell);
                    } else {

                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
//                image.scaleAbsolute(120f, 85f);
//                Log.e("CheckingwidhandHeight"," " +image.getScaledWidth()+" "+image.getScaledHeight());
                        PdfPCell firstCell = new PdfPCell(image, true);
                        firstCell.setPaddingTop(10f);
                        firstCell.setPaddingRight(5f);
                        firstCell.setPaddingLeft(5f);
                        firstCell.setPaddingBottom(10f);
                        if (TextUtils.isEmpty(issue.getIssueImagePathTwo()) || TextUtils.isEmpty(issue.getIssueImagePathThree())) {
                            firstCell.setBorder(Rectangle.BOTTOM);
                        } else {
                            if (issue.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo") || issue.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                                firstCell.setBorder(Rectangle.BOTTOM);
                            } else {
                                firstCell.setBorder(0);
                            }
                        }
                        table.addCell(firstCell);
                    }
                } else {
                    PdfPCell firstCell = new PdfPCell();
                    firstCell.setPaddingTop(10f);
                    firstCell.setPaddingLeft(5f);
                    firstCell.setPaddingRight(5f);
                    firstCell.setPaddingBottom(10f);
                    firstCell.setBorder(0);
                    table.addCell(firstCell);
                }
            }

            if (!TextUtils.isEmpty(issue.getIssueImagePathTwo())) {
                if (!issue.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
                    String path = issue.getIssueImagePathTwo() + "/" + issue.getIssueImageTwoName();

                    if (size > 0) {
                        File file1 = new File(path);
                        Bitmap image02 = resizeImage(file1, size);
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        image02.compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
//                image.scaleAbsolute(120f, 85f);
//                Log.e("CheckingwidhandHeight"," " +image.getScaledWidth()+" "+image.getScaledHeight());
                        PdfPCell secondCell = new PdfPCell(image, true);
                        secondCell.setPaddingTop(10f);
                        secondCell.setPaddingRight(5f);
                        secondCell.setPaddingLeft(5f);
                        secondCell.setPaddingBottom(10f);
                        if (TextUtils.isEmpty(issue.getIssueImagePathThree())) {
                            secondCell.setBorder(Rectangle.BOTTOM);
                        } else {
                            if (issue.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                                secondCell.setBorder(Rectangle.BOTTOM);
                            } else {
                                secondCell.setBorder(0);
                            }
                        }
                        table.addCell(secondCell);
                    } else {
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
//                image.scaleAbsolute(120f, 85f);
//                Log.e("CheckingwidhandHeight"," " +image.getScaledWidth()+" "+image.getScaledHeight());
                        PdfPCell secondCell = new PdfPCell(image, true);
                        secondCell.setPaddingTop(10f);
                        secondCell.setPaddingRight(5f);
                        secondCell.setPaddingLeft(5f);
                        secondCell.setPaddingBottom(10f);
                        if (TextUtils.isEmpty(issue.getIssueImagePathThree())) {
                            secondCell.setBorder(Rectangle.BOTTOM);
                        } else {
                            if (issue.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                                secondCell.setBorder(Rectangle.BOTTOM);
                            } else {
                                secondCell.setBorder(0);
                            }
                        }
                        table.addCell(secondCell);
                    }
                }
            }


            if (!TextUtils.isEmpty(issue.getIssueImagePathThree())) {
                if (!issue.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                    String path = issue.getIssueImagePathThree() + "/" + issue.getIssueImageThreeName();
                    if (size > 0) {
                        File file1 = new File(path);
                        Bitmap image03 = resizeImage(file1, size);
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        image03.compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
                        PdfPCell thirdCell = new PdfPCell(image, true);
                        thirdCell.setPaddingTop(10f);
                        thirdCell.setPaddingLeft(5f);
                        thirdCell.setPaddingRight(5f);
                        thirdCell.setPaddingBottom(10f);
                        if (issue.getIssueImageOneName().equalsIgnoreCase("issueImageOne") || issue.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
                            thirdCell.setBorder(Rectangle.BOTTOM);
                        } else {
                            thirdCell.setBorder(0);
                        }
                        table.addCell(thirdCell);
                    } else {
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
                        PdfPCell thirdCell = new PdfPCell(image, true);
                        thirdCell.setPaddingTop(10f);
                        thirdCell.setPaddingLeft(5f);
                        thirdCell.setPaddingRight(5f);
                        thirdCell.setPaddingBottom(10f);
                        thirdCell.setBorder(0);
                        table.addCell(thirdCell);
                    }
                } else {
                    if (!issue.getIssueImageFourName().equalsIgnoreCase("issueImageFour") || !issue.getIssueImageFiveName().equalsIgnoreCase("issueImageFive")) {
                        String issueCreateDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateRaised());
                        String issueDueDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateFix());


                        Phrase phrase = new Phrase();
                        Phrase phraseTitle = new Phrase(issue.getIssueTitle(), titleFont);
                        phrase.add(phraseTitle);
                        phrase.add("\n\n");

                        phrase.add(new Chunk(settingGenCus.getLabelAssignTo() + " : ", labelColor));
                        phrase.add(new Chunk(issue.getIssueAssignTo() + "\n", valueColor));

                        phrase.add(new Chunk(getString(R.string.status)+" : ", labelColor));
                        phrase.add(new Chunk(issue.getIssueStatus() + "\n", valueColor));

                        phrase.add(new Chunk(settingGenCus.getLabelRasidDate() + " : ", labelColor));
                        phrase.add(new Chunk(issueCreateDate + "\n", valueColor));

                        phrase.add(new Chunk(getString(R.string.tag)+" : ", labelColor));
                        if (issue.getIssueCategory().equalsIgnoreCase(getString(R.string.notApplicable))) {
                            phrase.add(new Chunk(" " + "\n", valueColor));
                        } else {
                            phrase.add(new Chunk(issue.getIssueCategory() + "\n", valueColor));
                        }


                        Log.d("data", "format " + settingGenCus.getLabelDueDate());

                        phrase.add(new Chunk(settingGenCus.getLabelDueDate() + " : ", labelColor));
                        phrase.add(new Chunk(issueDueDate + "\n", valueColor));

                        phrase.add(new Chunk(getString(R.string.description)+" : ", labelColor));
                        phrase.add(new Chunk(issue.getIssueDes() + "\n", valueColor));

                        PdfPCell sixthCell = new PdfPCell(phrase);
                        sixthCell.setColspan(5);
                        sixthCell.setPaddingTop(20f);
                        sixthCell.setPaddingBottom(20f);
                        sixthCell.setPaddingLeft(10f);
                        sixthCell.setBorder(Rectangle.BOTTOM);
                        sixthCell.setHorizontalAlignment(Element.ALIGN_MIDDLE);
                        table.addCell(sixthCell);
                        continue;
                    } else {

                        PdfPCell thirdCell = new PdfPCell();
                        thirdCell.setPaddingTop(10f);
                        thirdCell.setPaddingLeft(5f);
                        thirdCell.setPaddingRight(5f);
                        thirdCell.setPaddingBottom(10f);
                        thirdCell.setBorder(0);
                        table.addCell(thirdCell);
                    }
                }

            }else {

                String issueCreateDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateRaised());
                String issueDueDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateFix());


                Phrase phrase = new Phrase();
                Phrase phraseTitle = new Phrase(issue.getIssueTitle(), titleFont);
                phrase.add(phraseTitle);
                phrase.add("\n\n");

                phrase.add(new Chunk(settingGenCus.getLabelAssignTo() + " : ", labelColor));
                phrase.add(new Chunk(issue.getIssueAssignTo() + "\n", valueColor));

                phrase.add(new Chunk(getString(R.string.status)+" : ", labelColor));
                phrase.add(new Chunk(issue.getIssueStatus() + "\n", valueColor));

                phrase.add(new Chunk(settingGenCus.getLabelRasidDate() + " : ", labelColor));
                phrase.add(new Chunk(issueCreateDate + "\n", valueColor));

                phrase.add(new Chunk(getString(R.string.tag)+" : ", labelColor));
                if (issue.getIssueCategory().equalsIgnoreCase(getString(R.string.notApplicable))) {
                    phrase.add(new Chunk(" " + "\n", valueColor));
                } else {
                    phrase.add(new Chunk(issue.getIssueCategory() + "\n", valueColor));
                }


                Log.d("data", "format " + settingGenCus.getLabelDueDate());

                phrase.add(new Chunk(settingGenCus.getLabelDueDate() + " : ", labelColor));
                phrase.add(new Chunk(issueDueDate + "\n", valueColor));

                phrase.add(new Chunk(getString(R.string.description)+" : ", labelColor));
                phrase.add(new Chunk(issue.getIssueDes() + "\n", valueColor));

                PdfPCell sixthCell = new PdfPCell(phrase);
                sixthCell.setColspan(5);
                sixthCell.setPaddingTop(20f);
                sixthCell.setPaddingBottom(20f);
                sixthCell.setPaddingLeft(10f);
                sixthCell.setBorder(Rectangle.BOTTOM);
                sixthCell.setHorizontalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(sixthCell);
                continue;
            }

            if (!TextUtils.isEmpty(issue.getIssueImagePathFour())) {
                if (!issue.getIssueImageFourName().equalsIgnoreCase("issueImageFour")) {
                    String path = issue.getIssueImagePathFour() + "/" + issue.getIssueImageFourName();
                    if (size > 0) {
                        File file1 = new File(path);
                        Bitmap image04 = resizeImage(file1, size);
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        image04.compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
                        PdfPCell fourthCell = new PdfPCell(image, true);
                        fourthCell.setPaddingTop(10f);
                        fourthCell.setPaddingLeft(5f);
                        fourthCell.setPaddingRight(5f);
                        fourthCell.setPaddingBottom(10f);
                        fourthCell.setBorder(0);
                        table.addCell(fourthCell);
                    } else {
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
                        PdfPCell fourthCell = new PdfPCell(image, true);
                        fourthCell.setPaddingTop(10f);
                        fourthCell.setPaddingLeft(5f);
                        fourthCell.setPaddingRight(5f);
                        fourthCell.setPaddingBottom(10f);
                        fourthCell.setBorder(0);
                        table.addCell(fourthCell);
                    }
                } else {
                    if (issue.getIssueImageOneName().equalsIgnoreCase("issueImageOne") || issue.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
                        Log.e("Tag", "Empty Image for two or one");
                    } else {
                        PdfPCell fourthCell = new PdfPCell();
                        fourthCell.setPaddingTop(10f);
                        fourthCell.setPaddingLeft(5f);
                        fourthCell.setPaddingRight(5f);
                        fourthCell.setPaddingBottom(10f);
                        fourthCell.setBorder(0);
                        table.addCell(fourthCell);
                    }
                }

            } else {
                PdfPCell fourthCell = new PdfPCell();
                fourthCell.setPaddingTop(10f);
                fourthCell.setPaddingLeft(5f);
                fourthCell.setPaddingRight(5f);
                fourthCell.setPaddingBottom(10f);
                fourthCell.setBorder(0);
                table.addCell(fourthCell);
            }

            if (!TextUtils.isEmpty(issue.getIssueImagePathFive())) {
                if (!issue.getIssueImageFiveName().equalsIgnoreCase("issueImageFive")) {
                    String path = issue.getIssueImagePathFive() + "/" + issue.getIssueImageFiveName();
                    if (size > 0) {
                        File file1 = new File(path);
                        Bitmap image05 = resizeImage(file1, size);
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        image05.compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
                        PdfPCell fifthCell = new PdfPCell(image, true);
                        fifthCell.setPaddingTop(10f);
                        fifthCell.setPaddingLeft(5f);
                        fifthCell.setPaddingRight(5f);
                        fifthCell.setPaddingBottom(10f);
                        fifthCell.setBorder(0);
                        table.addCell(fifthCell);
                    } else {
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        Log.e("CheckingwidhandHeight", " " + image.getWidth() + " " + image.getHeight());
                        PdfPCell fifthCell = new PdfPCell(image, true);
                        fifthCell.setPaddingTop(10f);
                        fifthCell.setPaddingLeft(5f);
                        fifthCell.setPaddingRight(5f);
                        fifthCell.setPaddingBottom(10f);
                        fifthCell.setBorder(0);
                        table.addCell(fifthCell);
                    }
                } else {
                    if (issue.getIssueImageOneName().equalsIgnoreCase("issueImageOne") && issue.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
                        Log.e("Tag", "Empty Image for two or one");
                    } else {
                        PdfPCell fifthCell = new PdfPCell();
                        fifthCell.setPaddingTop(10f);
                        fifthCell.setPaddingLeft(5f);
                        fifthCell.setPaddingRight(5f);
                        fifthCell.setPaddingBottom(10f);
                        fifthCell.setBorder(0);
                        table.addCell(fifthCell);
                    }
                }
            } else {
                PdfPCell fifthCell = new PdfPCell();
                fifthCell.setPaddingTop(10f);
                fifthCell.setPaddingLeft(5f);
                fifthCell.setPaddingRight(5f);
                fifthCell.setPaddingBottom(10f);
                fifthCell.setBorder(0);
                table.addCell(fifthCell);
            }

            String issueCreateDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateRaised());
            String issueDueDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateFix());


            Phrase phrase = new Phrase();
            Phrase phraseTitle = new Phrase(issue.getIssueTitle(), titleFont);
            phrase.add(phraseTitle);
            phrase.add("\n\n");

            phrase.add(new Chunk(settingGenCus.getLabelAssignTo() + " : ", labelColor));
            phrase.add(new Chunk(issue.getIssueAssignTo() + "\n", valueColor));

            phrase.add(new Chunk(getString(R.string.status)+" : ", labelColor));
            phrase.add(new Chunk(issue.getIssueStatus() + "\n", valueColor));

            phrase.add(new Chunk(settingGenCus.getLabelRasidDate() + " : ", labelColor));
            phrase.add(new Chunk(issueCreateDate + "\n", valueColor));

            phrase.add(new Chunk(getString(R.string.tag)+" : ", labelColor));
            if (issue.getIssueCategory().equalsIgnoreCase(getString(R.string.notApplicable))) {
                phrase.add(new Chunk(" " + "\n", valueColor));
            } else {
                phrase.add(new Chunk(issue.getIssueCategory() + "\n", valueColor));
            }


            Log.d("data", "format " + settingGenCus.getLabelDueDate());

            phrase.add(new Chunk(settingGenCus.getLabelDueDate() + " : ", labelColor));
            phrase.add(new Chunk(issueDueDate + "\n", valueColor));

            phrase.add(new Chunk(getString(R.string.description)+" : ", labelColor));
            phrase.add(new Chunk(issue.getIssueDes() + "\n", valueColor));

            PdfPCell sixthCell = new PdfPCell(phrase);
            sixthCell.setColspan(5);
            sixthCell.setPaddingTop(20f);
            sixthCell.setPaddingBottom(20f);
            sixthCell.setPaddingLeft(10f);
            sixthCell.setBorder(Rectangle.BOTTOM);
            sixthCell.setHorizontalAlignment(Element.ALIGN_MIDDLE);
            table.addCell(sixthCell);

        }
        document.add(table);
    }


    private void createTableWithSingleImage(Document document, List<Issue> issueList)
            throws DocumentException, IOException {
        PdfPTable table = new PdfPTable(2);
        table.setTotalWidth(new float[]{130, 410});
        table.setLockedWidth(true);
        table.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.setKeepTogether(true);

        BaseFont newFonttest = BaseFont.createFont("assets/arial.ttf", BaseFont.IDENTITY_H,BaseFont.NOT_EMBEDDED);

        com.itextpdf.text.Font normalFont = new com.itextpdf.text.Font(newFonttest, 12, com.itextpdf.text.Font.NORMAL);
        normalFont.setColor(BaseColor.WHITE);

        com.itextpdf.text.Font normalTableFont = new com.itextpdf.text.Font(newFonttest, 12, com.itextpdf.text.Font.NORMAL);
        normalTableFont.setColor(BaseColor.BLACK);

        /*PdfPCell c1 = new PdfPCell(new Phrase("IMAGES", normalFont));
        c1.setBackgroundColor(BaseColor.BLACK);
        c1.setBorder(10);
        c1.setBorderColor(BaseColor.GRAY);
        c1.setHorizontalAlignment(Element.ALIGN_CENTER);
        c1.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c1);

        c1 = new PdfPCell(new Phrase("DETAILS", normalFont));
        c1.setHorizontalAlignment(Element.ALIGN_CENTER);
        c1.setVerticalAlignment(Element.ALIGN_CENTER);
        c1.setBackgroundColor(BaseColor.BLACK);
        table.addCell(c1);*/

        //table.setHeaderRows(1);
        //  AppDatabase db = BaseApplication.getInstance().getAppDatabase();

        com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(newFonttest, 16, com.itextpdf.text.Font.BOLD);
        titleFont.setColor(BaseColor.BLUE);

        com.itextpdf.text.Font labelColor = new com.itextpdf.text.Font(newFonttest, 13, com.itextpdf.text.Font.NORMAL);
        labelColor.setColor(BaseColor.GRAY);

        com.itextpdf.text.Font valueColor = new com.itextpdf.text.Font(newFonttest, 14, com.itextpdf.text.Font.BOLD);
        valueColor.setColor(BaseColor.BLACK);


        normalTableFont.setColor(BaseColor.RED);
        //com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.UNDEFINED, 12, com.itextpdf.text.Font.BOLD);
        for (int i = 0; i < issueList.size(); i++) {
            Issue issue = issueList.get(i);
            if (!TextUtils.isEmpty(issue.getIssueImagePathOne())) {
                if (!issue.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
                    Log.e("TestingGoingOn..","Perfect1");
                    String path = issue.getIssueImagePathOne() + "/" + issue.getIssueImageOneName();
                    if (size > 0) {
                        File file1 = new File(path);
                        Bitmap image01 = resizeImage(file1, size);
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        image01.compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        PdfPCell firstCell = new PdfPCell(image, true);
                        firstCell.setPadding(10f);
                        firstCell.setBorder(Rectangle.BOTTOM);
                        table.addCell(firstCell);
                    } else {
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        getImageFileFromPath(path).compress(Bitmap.CompressFormat.PNG, 5, bytes);
                        byte[] imageBytes = bytes.toByteArray();
                        Image image = Image.getInstance(imageBytes);
                        PdfPCell firstCell = new PdfPCell(image, true);
                        firstCell.setPadding(10f);
                        firstCell.setBorder(Rectangle.BOTTOM);
                        table.addCell(firstCell);
                    }
                }
            }


            Log.e("TestingGoingOn..","Perfect2");

            String issueCreateDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateRaised());
            String issueDueDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateFix());

            Phrase phrase = new Phrase();
            Phrase phraseTitle = new Phrase(issue.getIssueTitle(), titleFont);
            phrase.add(phraseTitle);
            phrase.add("\n\n");


            phrase.add(new Chunk(settingGenCus.getLabelAssignTo() + " : ", labelColor));
            phrase.add(new Chunk(issue.getIssueAssignTo() + "\n", valueColor));

            phrase.add(new Chunk(getString(R.string.status)+" : ", labelColor));
            phrase.add(new Chunk(issue.getIssueStatus() + "\n", valueColor));

            phrase.add(new Chunk(getString(R.string.tag)+" : ", labelColor));
            if (issue.getIssueCategory().equalsIgnoreCase(getString(R.string.notApplicable))) {
                phrase.add(new Chunk(" " + "\n", valueColor));
            } else {
                phrase.add(new Chunk(issue.getIssueCategory() + "\n", valueColor));
            }


            phrase.add(new Chunk(settingGenCus.getLabelRasidDate() + " : ", labelColor));

            phrase.add(new Chunk(issueCreateDate + "\n", valueColor));

            Log.d("data", "format " + settingGenCus.getLabelDueDate());

            phrase.add(new Chunk(settingGenCus.getLabelDueDate() + " : ", labelColor));
            phrase.add(new Chunk(issueDueDate + "\n", valueColor));

            phrase.add(new Chunk(getString(R.string.description)+" : ", labelColor));
            phrase.add(new Chunk(issue.getIssueDes() + "\n", valueColor));

            PdfPCell thirdCell = new PdfPCell(phrase);
            thirdCell.setColspan(2);
            thirdCell.setPaddingLeft(10f);
            thirdCell.setPaddingTop(20f);
            thirdCell.setPaddingBottom(20f);
            thirdCell.setPaddingRight(20f);
            thirdCell.setBorder(Rectangle.BOTTOM);
            table.addCell(thirdCell);

        }
        document.add(table);

    }


    private void createTableWithoutImage(Document document, List<Issue> issueList)
            throws DocumentException, IOException {
        PdfPTable table = new PdfPTable(1);
        table.setTotalWidth(new float[]{540});
        table.setLockedWidth(true);
        table.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.setKeepTogether(true);

        BaseFont  newFonttest = BaseFont.createFont("assets/arial.ttf", BaseFont.IDENTITY_H,BaseFont.NOT_EMBEDDED);

        com.itextpdf.text.Font normalFont = new com.itextpdf.text.Font(newFonttest, 12, com.itextpdf.text.Font.NORMAL);
        normalFont.setColor(BaseColor.WHITE);

        com.itextpdf.text.Font normalTableFont = new com.itextpdf.text.Font(newFonttest, 12, com.itextpdf.text.Font.NORMAL);
        normalTableFont.setColor(BaseColor.BLACK);

        com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(newFonttest, 16, com.itextpdf.text.Font.BOLD);
        titleFont.setColor(BaseColor.BLUE);

        com.itextpdf.text.Font labelColor = new com.itextpdf.text.Font(newFonttest, 13, com.itextpdf.text.Font.NORMAL);
        labelColor.setColor(BaseColor.GRAY);

        com.itextpdf.text.Font valueColor = new com.itextpdf.text.Font(newFonttest, 14, com.itextpdf.text.Font.BOLD);
        valueColor.setColor(BaseColor.BLACK);


        normalTableFont.setColor(BaseColor.RED);
        //com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.UNDEFINED, 12, com.itextpdf.text.Font.BOLD);
        for (int i = 0; i < issueList.size(); i++) {
            Issue issue = issueList.get(i);


            String issueCreateDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateRaised());
            String issueDueDate = Util.changeDateWithFormat(settingGenCus.getLabelDateFormat(), issue.getIssueDateFix());


            Phrase phrase = new Phrase();
            Phrase phraseTitle = new Phrase(issue.getIssueTitle(), titleFont);
            phrase.add(phraseTitle);
            phrase.add("\n\n");

            phrase.add(new Chunk(settingGenCus.getLabelAssignTo() + " : ", labelColor));
            phrase.add(new Chunk(issue.getIssueAssignTo() + "\n", valueColor));

            phrase.add(new Chunk(getString(R.string.status)+" : ", labelColor));
            phrase.add(new Chunk(issue.getIssueStatus() + "\n", valueColor));

            phrase.add(new Chunk(getString(R.string.tag)+" : ", labelColor));
            if (issue.getIssueCategory().equalsIgnoreCase(getString(R.string.notApplicable))) {
                phrase.add(new Chunk(" " + "\n", valueColor));
            } else {
                phrase.add(new Chunk(issue.getIssueCategory() + "\n", valueColor));
            }


            phrase.add(new Chunk(settingGenCus.getLabelRasidDate() + " : ", labelColor));

            phrase.add(new Chunk(issueCreateDate + "\n", valueColor));

            phrase.add(new Chunk(settingGenCus.getLabelRasidDate() + " : ", labelColor));
            phrase.add(new Chunk(issueDueDate + "\n", valueColor));


            phrase.add(new Chunk(getString(R.string.description)+" : ", labelColor));
            phrase.add(new Chunk(issue.getIssueDes() + "\n", valueColor));

            PdfPCell firstCell = new PdfPCell(phrase);
            firstCell.setPaddingTop(20f);
            firstCell.setPaddingBottom(20f);
            firstCell.setPaddingRight(20f);
            firstCell.setBorder(Rectangle.BOTTOM);
            table.addCell(firstCell);

        }
        document.add(table);

    }


    public Bitmap resizeImage(File file, int size) {
        BitmapFactory.Options options1 = new BitmapFactory.Options();
        options1.inSampleSize = size;
        options1.inJustDecodeBounds = false;
        Bitmap action_bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options1);
        return action_bitmap;
    }


    @Override
    protected void onPause() {
        super.onPause();
        GenerateReport.this.dismissProgressDialog();
    }

    public void muliselectionDialog() {
        generateReportParameters.setAssignTo("Select one");
        List<Issue> assignToList = LocalDatabase.getInstance().getAssignToFromIssueTable();
        assignToList = setDataInAssignToList(assignToList);

        ArrayList<MultiSelectModel> multiSelectModels = new ArrayList<>();

        for (int i = 0; i < assignToList.size(); i++) {
            if (!assignToList.get(i).getIssueAssignTo().isEmpty()) {
                multiSelectModels.add(new MultiSelectModel(i, assignToList.get(i).getIssueAssignTo()));
            }
        }

        //MultiSelectModel
        multiSelectDialog = new MultiSelectDialog()
                .title(getString(R.string.select_assign_to)) //setting title for dialog
                .titleSize(18)
                .positiveText(getString(R.string.done))
                .negativeText(getString(R.string.cancel))
                .setMinSelectionLimit(0)
                .setMaxSelectionLimit(multiSelectModels.size())
                .multiSelectList(multiSelectModels) // the multi select model list with ids and name
                .onSubmit(new MultiSelectDialog.SubmitCallbackListener() {
                    @Override
                    public void onSelected(ArrayList<Integer> selectedIds, ArrayList<String> selectedNames, String dataString) {
                        //will return list of selected IDS
                        assignToGloablList = new ArrayList<>();
                        if (selectedIds.size() > 0) {
                            for (int i = 0; i < selectedIds.size(); i++) {
                                assignToGloablList.add(selectedNames.get(i));
                                textView_AssignTo.setText(dataString);
                            }
                        } else {
                            textView_AssignTo.setText("");
                            assignToGloablList = new ArrayList<>();
                        }
                    }

                    @Override
                    public void onCancel() {
                        textView_AssignTo.setText("");
                        assignToGloablList = new ArrayList<>();
                    }
                });


    }

    private List<Issue> setDataInAssignToList(List<Issue> assignToList) {
        Collections.sort(assignToList, new Comparator() {
            @Override
            public int compare(Object o1, Object o2) {
                Issue p1 = (Issue) o1;
                Issue p2 = (Issue) o2;
                return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
            }
        });
        return assignToList;

    }

    private void generateReportBtnClicked() {
        TimeZone tz = TimeZone.getDefault();
        Calendar c = Calendar.getInstance(tz);
        //  SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss", Locale.ENGLISH);
        SimpleDateFormat sdf1 = new SimpleDateFormat("dd_MM_yyyy_hh_mm_ss", Locale.ENGLISH);
        List<Issue> filteredIssueInfoList;
        List<Issue> filteredIssueInfoListLocal = new ArrayList<>();
        Log.d(TAG, "generateReportParameters :- " + generateReportParameters.toString());
        boolean isValid = true;
        String assignTo = "";
        if (generateReportParameters.getReportType().equalsIgnoreCase(getString(R.string.excel))) {
            fileName = projectCode + sdf1.format(c.getTime()) + ".xlsx";
            if (generateReportParameters.getImageType().equalsIgnoreCase(getString(R.string.without_image))) {
                if (assignToGloablList.size() > 0) {
                    for (int j = 0; j < assignToGloablList.size(); j++) {
                        generateReportParameters.setAssignTo(assignToGloablList.get(j));
                        filteredIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                        Log.d(TAG, "filtered list without image excel = " + filteredIssueInfoList.size());

                        if (filteredIssueInfoList.size() == 0) {
                            isValid = false;
                            assignTo += assignToGloablList.get(j) + ",";
                        } else {
                            for (int i = 0; i < filteredIssueInfoList.size(); i++) {
                                Issue obj = filteredIssueInfoList.get(i);
                                Log.d(TAG, " " + obj.getIssueTitle());
                                filteredIssueInfoListLocal.add(obj);
                            }
                        }
                    }

                    // sort list according alphabetically
                    Collections.sort(filteredIssueInfoListLocal, new Comparator() {
                        @Override
                        public int compare(Object o1, Object o2) {
                            Issue p1 = (Issue) o1;
                            Issue p2 = (Issue) o2;
                            return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
                        }
                    });

                    if (isValid) {
                        if (!filteredIssueInfoListLocal.isEmpty()) {
                            showProgressDialog();
                            createExcelWithoutImage(filteredIssueInfoListLocal);
                        }
                    } else {
                        Util.showToastMessage(GenerateReport.this, getString(R.string.there_is_no) + " " + getString(R.string._issue_assign_to) + "  " + assignTo + " " + getString(R.string.recorded_for_this_project));
                    }

                } else {
                    filteredIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                    Log.d(TAG, "filtered list without image excel = " + filteredIssueInfoList.size());

                    for (int i = 0; i < filteredIssueInfoList.size(); i++) {
                        Issue obj = filteredIssueInfoList.get(i);
                        Log.d(TAG, " " + obj.getIssueTitle());
                    }
                    // sort list according alphabetically
                    Collections.sort(filteredIssueInfoList, new Comparator() {
                        @Override
                        public int compare(Object o1, Object o2) {
                            Issue p1 = (Issue) o1;
                            Issue p2 = (Issue) o2;
                            return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
                        }
                    });
                    if (!filteredIssueInfoList.isEmpty()) {
                        showProgressDialog();
                        createExcelWithoutImage(filteredIssueInfoList);
                    } else {
                        Toast.makeText(GenerateReport.this, getString(R.string.there_is_no) + " " + settingGenCus.getLabelIssueLabel() + getString(R.string.recorded_for_this_project), Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                if (assignToGloablList.size() > 0) {
                    for (int j = 0; j < assignToGloablList.size(); j++) {
                        generateReportParameters.setAssignTo(assignToGloablList.get(j));

                        filteredIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                        Log.d(TAG, "filtered list with image excel = " + filteredIssueInfoList.size());

                        if (filteredIssueInfoList.size() == 0) {
                            isValid = false;
                            assignTo += assignToGloablList.get(j) + ",";
                        } else {
                            for (int i = 0; i < filteredIssueInfoList.size(); i++) {
                                Issue obj = filteredIssueInfoList.get(i);
                                Log.d(TAG, " " + obj.getIssueTitle());
                                filteredIssueInfoListLocal.add(obj);
                            }
                        }
                    }

                    // sort list according alphabetically
                    Collections.sort(filteredIssueInfoListLocal, new Comparator() {
                        @Override
                        public int compare(Object o1, Object o2) {
                            Issue p1 = (Issue) o1;
                            Issue p2 = (Issue) o2;
                            return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
                        }
                    });

                    if (isValid) {
                        if (!filteredIssueInfoListLocal.isEmpty()) {
                            showProgressDialog();
                            createExcelWithImage(filteredIssueInfoListLocal);
                        }
                    } else {
                        Util.showToastMessage(GenerateReport.this, getString(R.string.there_is_no) + " " + getString(R.string._issue_assign_to) + "  " + assignTo + " " + getString(R.string.recorded_for_this_project));
                    }
                } else {
                    filteredIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                    Log.d(TAG, "filtered list with image excel = " + filteredIssueInfoList.size());

                    for (int i = 0; i < filteredIssueInfoList.size(); i++) {
                        Issue obj = filteredIssueInfoList.get(i);
                        Log.d(TAG, " " + obj.getIssueTitle());
                    }

                    // sort list according alphabetically
                    Collections.sort(filteredIssueInfoList, new Comparator() {
                        @Override
                        public int compare(Object o1, Object o2) {
                            Issue p1 = (Issue) o1;
                            Issue p2 = (Issue) o2;
                            return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
                        }
                    });
                    if (!filteredIssueInfoList.isEmpty()) {
                        showProgressDialog();
                        createExcelWithImage(filteredIssueInfoList);
                    } else {
                        Toast.makeText(GenerateReport.this, getString(R.string.there_is_no) + " " + settingGenCus.getLabelIssueLabel() + getString(R.string.recorded_for_this_project), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        } else {
            fileName = sdf1.format(c.getTime()) + "_report.pdf";
            if (generateReportParameters.getImageType().equalsIgnoreCase(getString(R.string.without_image))) {
                if (assignToGloablList.size() > 0) {
                    for (int j = 0; j < assignToGloablList.size(); j++) {
                        generateReportParameters.setAssignTo(assignToGloablList.get(j));

                        filteredIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                        Log.d(TAG, "filtered list with image pdf = " + filteredIssueInfoList.size());

                        if (filteredIssueInfoList.size() == 0) {
                            isValid = false;
                            assignTo += assignToGloablList.get(j) + ",";
                        } else {
                            for (int i = 0; i < filteredIssueInfoList.size(); i++) {
                                Issue obj = filteredIssueInfoList.get(i);
                                Log.d(TAG, " " + obj.getIssueTitle());
                                filteredIssueInfoListLocal.add(obj);
                            }
                        }
                    }
                    //sort list alphabetically
                    Collections.sort(filteredIssueInfoListLocal, new Comparator() {
                        @Override
                        public int compare(Object o1, Object o2) {
                            Issue p1 = (Issue) o1;
                            Issue p2 = (Issue) o2;
                            return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
                        }
                    });


                    if (isValid) {
                        if (!filteredIssueInfoListLocal.isEmpty()) {
                            showProgressDialog();
                            createPdfWithoutIamge(filteredIssueInfoListLocal);
                        }
                    } else {
                        Util.showToastMessage(GenerateReport.this, getString(R.string.there_is_no) + " " + getString(R.string._issue_assign_to) + "  " + assignTo + " " + getString(R.string.recorded_for_this_project));
                    }
                } else {
                    filteredIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                    Log.d(TAG, "filtered list with image pdf = " + filteredIssueInfoList.size());

                    for (int i = 0; i < filteredIssueInfoList.size(); i++) {
                        Issue obj = filteredIssueInfoList.get(i);
                        Log.d(TAG, " " + obj.getIssueTitle());
                    }
                    Collections.sort(filteredIssueInfoList, new Comparator() {
                        @Override
                        public int compare(Object o1, Object o2) {
                            Issue p1 = (Issue) o1;
                            Issue p2 = (Issue) o2;
                            return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
                        }
                    });
                    if (!filteredIssueInfoList.isEmpty()) {
                        showProgressDialog();
                        createPdfWithoutIamge(filteredIssueInfoList);
                    } else {
                        Toast.makeText(GenerateReport.this, getString(R.string.there_is_no) + " " + settingGenCus.getLabelIssueLabel() + getString(R.string.recorded_for_this_project), Toast.LENGTH_SHORT).show();
                    }
                }
            } else {

                if (assignToGloablList.size() > 0) {
                    for (int j = 0; j < assignToGloablList.size(); j++) {
                        generateReportParameters.setAssignTo(assignToGloablList.get(j));

                        filteredIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                        Log.d(TAG, "filtered list with image pdf = " + filteredIssueInfoList.size());

                        if (filteredIssueInfoList.size() == 0) {
                            isValid = false;
                            assignTo += assignToGloablList.get(j) + ",";
                        } else {
                            for (int i = 0; i < filteredIssueInfoList.size(); i++) {
                                Issue obj = filteredIssueInfoList.get(i);
                                Log.d(TAG, " " + obj.getIssueTitle());
                                filteredIssueInfoListLocal.add(obj);
                            }
                        }
                    }

                    //sort list alphabetically
                    Collections.sort(filteredIssueInfoListLocal, new Comparator() {
                        @Override
                        public int compare(Object o1, Object o2) {
                            Issue p1 = (Issue) o1;
                            Issue p2 = (Issue) o2;
                            return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
                        }
                    });


                    if (isValid) {
                        if (!filteredIssueInfoListLocal.isEmpty()) {
                            showProgressDialog();
                            createPdfWithImage(filteredIssueInfoListLocal);
                        }
                    } else {
                        Util.showToastMessage(GenerateReport.this, getString(R.string.there_is_no) + " " + getString(R.string._issue_assign_to) + "  " + assignTo + " " + getString(R.string.recorded_for_this_project));
                    }
                } else {
                    filteredIssueInfoList = LocalDatabase.getInstance().getIssueListForReport(GenerateReport.this, generateReportParameters);
                    Log.d(TAG, "filtered list with image pdf = " + filteredIssueInfoList.size());

                    for (int i = 0; i < filteredIssueInfoList.size(); i++) {
                        Issue obj = filteredIssueInfoList.get(i);
                        Log.d(TAG, " " + obj.getIssueTitle());
                    }

                    //sort list alphabetically
                    Collections.sort(filteredIssueInfoList, new Comparator() {
                        @Override
                        public int compare(Object o1, Object o2) {
                            Issue p1 = (Issue) o1;
                            Issue p2 = (Issue) o2;
                            return p1.getIssueAssignTo().compareToIgnoreCase(p2.getIssueAssignTo());
                        }
                    });
                    if (!filteredIssueInfoList.isEmpty()) {
                        showProgressDialog();
                        createPdfWithImage(filteredIssueInfoList);
                    } else {
                        Toast.makeText(GenerateReport.this, getString(R.string.there_is_no) + " " + settingGenCus.getLabelIssueLabel() + getString(R.string.recorded_for_this_project), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    private void requestPermission() {
       /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                if (!Environment.isExternalStorageManager()) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    intent.addCategory("android.intent.category.DEFAULT");
                    intent.setData(Uri.parse(String.format("package:%s", getApplicationContext().getPackageName())));
                    startActivityForResult(intent, 2296);
                } else if (checkSelfPermission( Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission( Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission( Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                    requestPermissions(new String[]
                                    {
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                            Manifest.permission.READ_EXTERNAL_STORAGE,
                                    },
                            PERMISSION_REQUEST_CODE);


                    // loadProjectImage();
                } else {
                    generateReportBtnClicked();
                }

            } catch (Exception e) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivityForResult(intent, 2296);
                e.printStackTrace();
            }
        } else*/

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions((Activity) this, new String[]
                                {
                                        Manifest.permission.CAMERA,
                                        Manifest.permission.READ_MEDIA_IMAGES,
                                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        Manifest.permission.READ_EXTERNAL_STORAGE,
                                },
                        PERMISSION_REQUEST_CODE_33);
               // generateReportBtnClicked();

            } else {
                generateReportBtnClicked();
            }

        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED
                ) {

                    requestPermissions(new String[]
                                    {
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                            Manifest.permission.READ_EXTERNAL_STORAGE,
                                    },
                            PERMISSION_REQUEST_CODE);


                    // loadProjectImage();
                } else {
                    generateReportBtnClicked();
                }
            }
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case PERMISSION_REQUEST_CODE_33:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[2] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[3] == PackageManager.PERMISSION_GRANTED) {
                    generateReportBtnClicked();

                } else {
                }
                break;
            case PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[2] == PackageManager.PERMISSION_GRANTED) {
                    generateReportBtnClicked();

                } else {
                }
                break;
            case 2296:
                requestPermission();
                break;
        }
    }
}


