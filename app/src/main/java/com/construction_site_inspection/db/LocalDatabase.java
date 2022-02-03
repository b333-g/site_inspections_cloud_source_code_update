package com.construction_site_inspection.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.fragment.app.FragmentActivity;
import android.util.Log;

import com.construction_site_inspection.R;
import com.construction_site_inspection.model.GenerateReportParameters;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.ManageStatus;
import com.construction_site_inspection.model.ManageTag;
import com.construction_site_inspection.model.PdfReportInfo;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.model.ZipFile;

import java.util.ArrayList;
import java.util.List;

public class LocalDatabase implements DatabaseField {

    private static final int DATABASE_VERSION = 8; // previous version is 7
    private static final String DATABASE_NAME = "Site_Inspection-db";

    // Database fields
    private SQLiteDatabase database;
    private OpenHelper dbHelper;
    private Context context;

    private static LocalDatabase localDatabase;

    private LocalDatabase(Context context) {
        this.context = context;
        dbHelper = new OpenHelper(context);
        database = dbHelper.getWritableDatabase();
    }

    public static void init(Context context) {
        if (localDatabase == null) {
            localDatabase = new LocalDatabase(context);
        }
    }

    public static LocalDatabase getInstance() {
        return localDatabase;
    }

    public int getLastId() {
        int id = 0;

        String sql = "SELECT _ID from PROJECT_INFO_TABLE order by ROWID DESC limit 1";

        Cursor cursor = database.rawQuery(sql, null);
        if (cursor != null) {
            if (cursor.moveToLast()) {
                //name = cursor.getString(column_index);//to get other values
                id = cursor.getInt(0);//to get id, 0 is the column index
            }
        }

        return id;
    }


    private class OpenHelper extends SQLiteOpenHelper {
        public OpenHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase sqLiteDatabase) {
            Log.e("data", "on DB create");
            sqLiteDatabase.execSQL(PROJECT_TABLE);
            sqLiteDatabase.execSQL(ISSUE_TABLE);
            sqLiteDatabase.execSQL(TAG_TABLE);
            sqLiteDatabase.execSQL(STATUS_TABLE);
            sqLiteDatabase.execSQL(PDF_REPORT_TABLE);
            sqLiteDatabase.execSQL(ZIP_TABLE);
        }

        @Override
        public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
            Log.e("datawillbechanged", "on DB upgrade" + oldVersion + " " + newVersion);
            if (oldVersion == 1 && newVersion == 8) {
                sqLiteDatabase.execSQL(ZIP_TABLE);
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_ORDER_ID INTEGER DEFAULT 0");
            } else if (oldVersion == 2 && newVersion == 8) {
                sqLiteDatabase.execSQL(ZIP_TABLE);
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_ORDER_ID INTEGER DEFAULT 0");
            } else if (oldVersion == 3 && newVersion == 8) {
                sqLiteDatabase.execSQL(ZIP_TABLE);
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_ORDER_ID INTEGER DEFAULT 0");
            } else if (oldVersion == 4 && newVersion == 8) {
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_ORDER_ID INTEGER DEFAULT 0");
            }

            // if(oldVersion < 8)  previous version is 7
            if (newVersion > oldVersion) {
                // Commention for getting duplicacy error
              /*  sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_IMAGE_THREE_NAME VARCHAR");
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_IMAGE_FOUR_NAME VARCHAR");
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_IMAGE_FIVE_NAME VARCHAR");
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_IMAGE_PATH_THREE VARCHAR");
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_IMAGE_PATH_FOUR VARCHAR");
                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_IMAGE_PATH_FIVE VARCHAR");*/

                sqLiteDatabase.execSQL("ALTER TABLE ISSUE_INFO_TABLE ADD COLUMN ISSUE_REFRENCE_NUMBER VARCHAR");

            }


        }
    }

    //Insert Project info into database
    public void addProjectInfo(Project obj) {
        //  Log.d("data",""+obj.getProjectName()+" "+obj.getProjectImageName()+" "+obj.getDate()+" "+obj.getProjectDis()+" "+obj.getProjectImagePath()+" "+obj.getProjectLocation());
        try {
            ContentValues values = new ContentValues();
            values.put(PROJECT_NAME, obj.getProjectName());
            values.put(PROJECT_LOCATION, obj.getProjectLocation());
            values.put(PROJECT_IMAGE_NAME, obj.getProjectImageName());
            values.put(PROJECT_CREATION_DATE, obj.getDate());
            values.put(PROJECT_SITE_ID, obj.getProjectSiteId());
            values.put(PROJECT_DISCRIPTION, obj.getProjectDis());
            values.put(PROJECT_IMAGE_PATH, obj.getProjectImagePath());
            database.insert(PROJECT_INFO_TABLE, null, values);
        } catch (Exception e) {

        }
    }

    public void addProjectIssue(Issue obj) {
        Log.d("data", "-------------------------------");

        Log.d("data1234444", "" + obj.getProjectName() + " " + obj.getProjectId());
        Log.d("data", "" + obj.getIssueTitle() + " " + obj.getIssueAssignTo());
        Log.d("data", "" + obj.getIssueStatus() + " " + obj.getIssueCategory());
        Log.d("data", "" + obj.getIssueDateRaised() + " " + obj.getIssueDateFix());
        Log.d("data", "" + obj.getIssueImageOneName() + " " + obj.getIssueImageTwoName());
        Log.d("data", "" + obj.getIssueImagePathOne() + " " + obj.getIssueImagePathTwo());
        Log.d("data", "" + obj.getIssueDes());
        Log.d("data", "-------------------------------");


        ContentValues values = new ContentValues();
        values.put(PROJECT_ID, obj.getProjectId());
        values.put(PROJECT_NAME, obj.getProjectName());
        values.put(ISSUE_TITLE, obj.getIssueTitle());
        values.put(ISSUE_ASSIGN_TO, obj.getIssueAssignTo());
        values.put(ISSUE_STATUS, obj.getIssueStatus());
        values.put(ISSUE_CATEGORY, obj.getIssueCategory());
        values.put(ISSUE_RAISED_DATE, obj.getIssueDateRaised());
        values.put(ISSUE_FIX_DATE, obj.getIssueDateFix());
        values.put(ISSUE_IMAGE_ONE_NAME, obj.getIssueImageOneName());

        // Changes done by vikash
        values.put(ISSUE_IMAGE_TWO_NAME, obj.getIssueImageTwoName());
        values.put(ISSUE_IMAGE_THREE_NAME, obj.getIssueImageThreeName());
        values.put(ISSUE_IMAGE_FOUR_NAME, obj.getIssueImageFourName());
        values.put(ISSUE_IMAGE_FIVE_NAME, obj.getIssueImageFiveName());

        values.put(ISSUE_DISCRIPTION, obj.getIssueDes());
        values.put(ISSUE_IMAGE_PATH_ONE, obj.getIssueImagePathOne());

        // Changes done by vikash
        values.put(ISSUE_IMAGE_PATH_TWO, obj.getIssueImagePathTwo());
        values.put(ISSUE_IMAGE_PATH_THREE, obj.getIssueImagePathThree());
        values.put(ISSUE_IMAGE_PATH_FOUR, obj.getIssueImagePathFour());
        values.put(ISSUE_IMAGE_PATH_FIVE, obj.getIssueImagePathFive());

        values.put(ISSUE_ORDER_ID, obj.getIssueOrderId());
        //changes done by megha
        values.put(ISSUE_REFRENCE_NUMBER, obj.getIssueReference());


        database.insert(ISSUE_INFO_TABLE, null, values);


    }


    // Get Project info from database
    public List<Project> getProject() {


        List<Project> projectList = new ArrayList<>();
        String sql = "SELECT * FROM PROJECT_INFO_TABLE ORDER BY _ID DESC";
        Cursor cursor = database.rawQuery(sql, null);
        // Cursor cursor = database.rawQuery("Select * from " + PROJECT_INFO_TABLE, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Project obj = new Project();
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(_ID)));
                    obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                    obj.setProjectLocation(cursor.getString(cursor.getColumnIndex(PROJECT_LOCATION)));
                    obj.setProjectImageName(cursor.getString(cursor.getColumnIndex(PROJECT_IMAGE_NAME)));
                    obj.setDate(cursor.getString(cursor.getColumnIndex(PROJECT_CREATION_DATE)));
                    obj.setProjectSiteId(cursor.getString(cursor.getColumnIndex(PROJECT_SITE_ID)));
                    obj.setProjectDis(cursor.getString(cursor.getColumnIndex(PROJECT_DISCRIPTION)));
                    obj.setProjectImagePath(cursor.getString(cursor.getColumnIndex(PROJECT_IMAGE_PATH)));
                    projectList.add(obj);
                    /*for(int i=0;i<50;i++){
                        projectList.add(obj);
                    }*/

                    cursor.moveToNext();
                }
        }
        return projectList;
    }

    public boolean checkProjectCode(String siteId) {
        String query = "SELECT * FROM PROJECT_INFO_TABLE WHERE PROJECT_SITE_ID  = '" + siteId + "'";
        Log.d("data", "" + query);
        Cursor cursor = database.rawQuery(query, null);
        if (cursor.getCount() > 0) {
            return true;
        } else
            return false;
    }


    public int checkProjectCodeAndReturnId(String siteId) {
        int projectId = 0;
        String query = "SELECT _ID FROM PROJECT_INFO_TABLE WHERE PROJECT_SITE_ID  = '" + siteId + "'";
        Log.d("data", "" + query);
        Cursor cursor = database.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (!cursor.isAfterLast()) {
                    Project obj = new Project();
                    projectId = cursor.getInt(cursor.getColumnIndex(_ID));
                    Log.e("CheckValue", " " + projectId + "siteiD" + siteId);
                    cursor.moveToNext();
                }
        }
        return projectId;
    }

    public int checkIssueAlreadyExist(String checkIsssueID,String projectID) {
        int issueID = 0;
        String query = "SELECT ISSUE_ID FROM ISSUE_INFO_TABLE WHERE ISSUE_ID  " +
                "= '" + checkIsssueID + "' AND  PROJECT_ID = '" + projectID + "'";
        Log.d("data", "" + query);
        Cursor cursor = database.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (!cursor.isAfterLast()) {
                    issueID = cursor.getInt(cursor.getColumnIndex(ISSUE_ID));
                    Log.e("CheckValue", " " + issueID + "checkIsssueID" + checkIsssueID);
                    cursor.moveToNext();
                }
        }
        return issueID;
    }


    // Get Project info from database
    public List<Project> getProjectById(int projectId) {


        List<Project> projectList = new ArrayList<>();
        String sql = "SELECT * FROM PROJECT_INFO_TABLE WHERE _ID =" + projectId;
        Cursor cursor = database.rawQuery(sql, null);
        // Cursor cursor = database.rawQuery("Select * from " + PROJECT_INFO_TABLE, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Project obj = new Project();
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(_ID)));
                    obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                    obj.setProjectLocation(cursor.getString(cursor.getColumnIndex(PROJECT_LOCATION)));
                    obj.setProjectImageName(cursor.getString(cursor.getColumnIndex(PROJECT_IMAGE_NAME)));
                    obj.setDate(cursor.getString(cursor.getColumnIndex(PROJECT_CREATION_DATE)));
                    obj.setProjectSiteId(cursor.getString(cursor.getColumnIndex(PROJECT_SITE_ID)));
                    obj.setProjectDis(cursor.getString(cursor.getColumnIndex(PROJECT_DISCRIPTION)));
                    obj.setProjectImagePath(cursor.getString(cursor.getColumnIndex(PROJECT_IMAGE_PATH)));

                    projectList.add(obj);
                    /*for(int i=0;i<50;i++){
                        projectList.add(obj);
                    }*/

                    cursor.moveToNext();
                }
        }
        return projectList;
    }


    public List<Issue> getIssue(int projectId) {
        List<Issue> issueList = new ArrayList<>();
        // Cursor cursor = database.rawQuery("Select * from " + ISSUE_INFO_TABLE, null);
        String sql = "SELECT * FROM ISSUE_INFO_TABLE  where PROJECT_ID ='" + projectId + "' ORDER BY ISSUE_ORDER_ID ASC";
        Cursor cursor = database.rawQuery(sql, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Issue obj = new Issue();
                    obj.setIssueId(cursor.getInt(cursor.getColumnIndex(ISSUE_ID)));
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(PROJECT_ID)));
                    obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                    obj.setIssueTitle(cursor.getString(cursor.getColumnIndex(ISSUE_TITLE)));
                    obj.setIssueAssignTo(cursor.getString(cursor.getColumnIndex(ISSUE_ASSIGN_TO)));
                    obj.setIssueStatus(cursor.getString(cursor.getColumnIndex(ISSUE_STATUS)));
                    obj.setIssueCategory(cursor.getString(cursor.getColumnIndex(ISSUE_CATEGORY)));
                    obj.setIssueDateRaised(cursor.getString(cursor.getColumnIndex(ISSUE_RAISED_DATE)));
                    obj.setIssueDateFix(cursor.getString(cursor.getColumnIndex(ISSUE_FIX_DATE)));
                    obj.setIssueImageOneName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_ONE_NAME)));

                    //changes done by vikash
                    obj.setIssueImageTwoName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_TWO_NAME)));
                    obj.setIssueImageThreeName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_THREE_NAME)));
                    obj.setIssueImageFourName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FOUR_NAME)));
                    obj.setIssueImageFiveName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FIVE_NAME)));

                    obj.setIssueDes(cursor.getString(cursor.getColumnIndex(ISSUE_DISCRIPTION)));
                    obj.setIssueImagePathOne(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_ONE)));

                    //changes done by vikash
                    obj.setIssueImagePathTwo(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_TWO)));
                    obj.setIssueImagePathThree(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_THREE)));
                    obj.setIssueImagePathFour(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FOUR)));
                    obj.setIssueImagePathFive(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FIVE)));

                    obj.setIssueOrderId(cursor.getInt(cursor.getColumnIndex(ISSUE_ORDER_ID)));

                    obj.setIssueReference(cursor.getString(cursor.getColumnIndex(ISSUE_REFRENCE_NUMBER)));  //add by megha

                    /*for(int i=0;i<50;i++){
                        issueList.add(obj);
                    }*/
                    issueList.add(obj);
                    cursor.moveToNext();
                }
        }
        return issueList;
    }


    public Issue getIssueByIssueId(int issueId) {
        Issue obj = null;
        try {

            // Cursor cursor = database.rawQuery("Select * from " + ISSUE_INFO_TABLE, null);
            String sql = "SELECT * FROM ISSUE_INFO_TABLE  where ISSUE_ID ='" + issueId + "'";
            Cursor cursor = database.rawQuery(sql, null);
            if (cursor != null) {
                if (cursor.moveToFirst())
                    while (cursor.isAfterLast() == false) {
                        obj = new Issue();
                        obj.setIssueId(cursor.getInt(cursor.getColumnIndex(ISSUE_ID)));
                        obj.setProjectId(cursor.getInt(cursor.getColumnIndex(PROJECT_ID)));
                        obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                        obj.setIssueTitle(cursor.getString(cursor.getColumnIndex(ISSUE_TITLE)));
                        obj.setIssueAssignTo(cursor.getString(cursor.getColumnIndex(ISSUE_ASSIGN_TO)));
                        obj.setIssueStatus(cursor.getString(cursor.getColumnIndex(ISSUE_STATUS)));
                        obj.setIssueCategory(cursor.getString(cursor.getColumnIndex(ISSUE_CATEGORY)));
                        obj.setIssueDateRaised(cursor.getString(cursor.getColumnIndex(ISSUE_RAISED_DATE)));
                        obj.setIssueDateFix(cursor.getString(cursor.getColumnIndex(ISSUE_FIX_DATE)));
                        obj.setIssueImageOneName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_ONE_NAME)));

                        //changes done by vikash
                        obj.setIssueImageTwoName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_TWO_NAME)));
                        obj.setIssueImageThreeName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_THREE_NAME)));
                        obj.setIssueImageFourName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FOUR_NAME)));
                        obj.setIssueImageFiveName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FIVE_NAME)));


                        obj.setIssueDes(cursor.getString(cursor.getColumnIndex(ISSUE_DISCRIPTION)));
                        obj.setIssueImagePathOne(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_ONE)));

                        //changes done by vikash
                        obj.setIssueImagePathTwo(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_TWO)));
                        obj.setIssueImagePathThree(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_THREE)));
                        obj.setIssueImagePathFour(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FOUR)));
                        obj.setIssueImagePathFive(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FIVE)));

                        obj.setIssueOrderId(cursor.getInt(cursor.getColumnIndex(ISSUE_ORDER_ID)));

                        obj.setIssueReference(cursor.getString(cursor.getColumnIndex(ISSUE_REFRENCE_NUMBER)));  //add by megha


                    /*for(int i=0;i<50;i++){
                        issueList.add(obj);
                    }*/
                        //issueList.add(obj);
                        cursor.moveToNext();
                    }
            }
        } catch (Exception e) {

        }


        return obj;
    }


    public List<Issue> getAllIssue() {

        List<Issue> issueList = new ArrayList<>();
        // Cursor cursor = database.rawQuery("Select * from " + ISSUE_INFO_TABLE, null);
        String sql = "SELECT * FROM ISSUE_INFO_TABLE ORDER BY ISSUE_ID DESC";
        Cursor cursor = database.rawQuery(sql, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Issue obj = new Issue();
                    obj.setIssueId(cursor.getInt(cursor.getColumnIndex(ISSUE_ID)));
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(PROJECT_ID)));
                    obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                    obj.setIssueTitle(cursor.getString(cursor.getColumnIndex(ISSUE_TITLE)));
                    obj.setIssueAssignTo(cursor.getString(cursor.getColumnIndex(ISSUE_ASSIGN_TO)));
                    obj.setIssueStatus(cursor.getString(cursor.getColumnIndex(ISSUE_STATUS)));
                    obj.setIssueCategory(cursor.getString(cursor.getColumnIndex(ISSUE_CATEGORY)));
                    obj.setIssueDateRaised(cursor.getString(cursor.getColumnIndex(ISSUE_RAISED_DATE)));
                    obj.setIssueDateFix(cursor.getString(cursor.getColumnIndex(ISSUE_FIX_DATE)));
                    obj.setIssueImageOneName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_ONE_NAME)));

                    //changes done by vikash
                    obj.setIssueImageTwoName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_TWO_NAME)));
                    obj.setIssueImageThreeName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_THREE_NAME)));
                    obj.setIssueImageFourName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FOUR_NAME)));
                    obj.setIssueImageFiveName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FIVE_NAME)));

                    obj.setIssueDes(cursor.getString(cursor.getColumnIndex(ISSUE_DISCRIPTION)));
                    obj.setIssueImagePathOne(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_ONE)));

                    //changes done by vikash
                    obj.setIssueImagePathTwo(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_TWO)));
                    obj.setIssueImagePathThree(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_THREE)));
                    obj.setIssueImagePathFour(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FOUR)));
                    obj.setIssueImagePathFive(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FIVE)));

//                    Log.d("Local db",cursor.getString(cursor.getColumnIndex(ISSUE_REFRENCE_NUMBER)));
                    obj.setIssueReference(cursor.getString(cursor.getColumnIndex(ISSUE_REFRENCE_NUMBER)));  //add by megha

                    /*for(int i=0;i<50;i++){
                        issueList.add(obj);
                    }*/
                    issueList.add(obj);
                    cursor.moveToNext();
                }
        }
        return issueList;
    }

    public List<Issue> getIssueTitle() {
        List<Issue> issueList = new ArrayList<>();
        // Cursor cursor = database.rawQuery("Select * from " + ISSUE_INFO_TABLE, null);
        String sql = "SELECT * FROM ISSUE_INFO_TABLE ORDER BY ISSUE_ID DESC";
        Cursor cursor = database.rawQuery(sql, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Issue obj = new Issue();
                    obj.setIssueId(cursor.getInt(cursor.getColumnIndex(ISSUE_ID)));
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(PROJECT_ID)));
                    obj.setIssueTitle(cursor.getString(cursor.getColumnIndex(ISSUE_TITLE)));
                    issueList.add(obj);
                    cursor.moveToNext();
                }
        }
        return issueList;
    }


    public List<Issue> getAllFilteredIssue(FragmentActivity activity, String statusType, String assignTo, int projectId, String categoryType) {
        Log.d("data", "database" + "type = " + statusType + " project name = " + assignTo + " category = " + categoryType);
        List<Issue> issueList = new ArrayList<>();
        String query = "select * from ISSUE_INFO_TABLE where 1=1";

        if (!statusType.equals(activity.getString(R.string.select_status)) && !statusType.equalsIgnoreCase("All")) {
            query = query + " and ISSUE_STATUS='" + statusType + "'";
        }
        if (!assignTo.equals("")) {
            query = query + " and ISSUE_ASSIGN_TO ='" + assignTo + "'";
        }

        if (!(projectId == 0)) {
            query = query + " and PROJECT_ID = '" + projectId + "'";
        }

        if (!categoryType.equals(activity.getString(R.string.select_category))) {
            query = query + " and ISSUE_CATEGORY= '" + categoryType + "'";
        }

        Log.d("data", "" + query);

        Cursor cursor = database.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Issue obj = new Issue();
                    obj.setIssueId(cursor.getInt(cursor.getColumnIndex(ISSUE_ID)));
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(PROJECT_ID)));
                    obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                    obj.setIssueTitle(cursor.getString(cursor.getColumnIndex(ISSUE_TITLE)));
                    obj.setIssueAssignTo(cursor.getString(cursor.getColumnIndex(ISSUE_ASSIGN_TO)));
                    obj.setIssueStatus(cursor.getString(cursor.getColumnIndex(ISSUE_STATUS)));
                    obj.setIssueCategory(cursor.getString(cursor.getColumnIndex(ISSUE_CATEGORY)));
                    obj.setIssueDateRaised(cursor.getString(cursor.getColumnIndex(ISSUE_RAISED_DATE)));
                    obj.setIssueDateFix(cursor.getString(cursor.getColumnIndex(ISSUE_FIX_DATE)));
                    obj.setIssueImageOneName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_ONE_NAME)));
                    obj.setIssueImageTwoName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_TWO_NAME)));
                    obj.setIssueDes(cursor.getString(cursor.getColumnIndex(ISSUE_DISCRIPTION)));
                    obj.setIssueImagePathOne(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_ONE)));
                    obj.setIssueImagePathTwo(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_TWO)));
                    obj.setIssueReference(cursor.getString(cursor.getColumnIndex(ISSUE_REFRENCE_NUMBER)));  //add by megha

                    issueList.add(obj);
                    cursor.moveToNext();
                }
        }


        return issueList;


    }


    public List<Issue> getIssueListForGenZipFile(int projectId, String assignToStr, String startDate, String endDate, String statusType) {

        Log.d("data", "filter issue zip " + "projectId = " + projectId + " assignTo = " + assignToStr + " start = " + startDate + " end = " + endDate + " status " + statusType);
        List<Issue> issueList = new ArrayList<>();

        String query = "select * from ISSUE_INFO_TABLE where 1=1";

        if (!(projectId == 0)) {
            query = query + " and PROJECT_ID = '" + projectId + "'";
        }

        if (!statusType.equals("Please select") && !statusType.equalsIgnoreCase("All")) {
            query = query + " and ISSUE_STATUS ='" + statusType + "'";
        }

        if (!assignToStr.equals("")) {
            query = query + " and ISSUE_ASSIGN_TO ='" + assignToStr + "'";
        }

        if (!startDate.equals("")) {
            query = query + " and ISSUE_RAISED_DATE BETWEEN '" + startDate + "'";
        }

        if (!endDate.equals("")) {
            query = query + " and '" + endDate + "'";
        }

        query = query + " ORDER BY ISSUE_ORDER_ID ASC";


        Log.d("data", "" + query);

        Cursor cursor = database.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Issue obj = new Issue();
                    obj.setIssueId(cursor.getInt(cursor.getColumnIndex(ISSUE_ID)));
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(PROJECT_ID)));
                    obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                    obj.setIssueTitle(cursor.getString(cursor.getColumnIndex(ISSUE_TITLE)));
                    obj.setIssueAssignTo(cursor.getString(cursor.getColumnIndex(ISSUE_ASSIGN_TO)));
                    obj.setIssueStatus(cursor.getString(cursor.getColumnIndex(ISSUE_STATUS)));
                    obj.setIssueCategory(cursor.getString(cursor.getColumnIndex(ISSUE_CATEGORY)));
                    obj.setIssueDateRaised(cursor.getString(cursor.getColumnIndex(ISSUE_RAISED_DATE)));
                    obj.setIssueDateFix(cursor.getString(cursor.getColumnIndex(ISSUE_FIX_DATE)));
                    obj.setIssueImageOneName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_ONE_NAME)));
                    obj.setIssueImageTwoName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_TWO_NAME)));
                    obj.setIssueImageThreeName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_THREE_NAME)));
                    obj.setIssueImageFourName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FOUR_NAME)));
                    obj.setIssueImageFiveName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FIVE_NAME)));
                    obj.setIssueDes(cursor.getString(cursor.getColumnIndex(ISSUE_DISCRIPTION)));

                    obj.setIssueImagePathOne(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_ONE)));
                    //changes done by vikash
                    obj.setIssueImagePathTwo(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_TWO)));
                    obj.setIssueImagePathThree(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_THREE)));
                    obj.setIssueImagePathFour(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FOUR)));
                    obj.setIssueImagePathFive(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FIVE)));
                    obj.setIssueReference(cursor.getString(cursor.getColumnIndex(ISSUE_REFRENCE_NUMBER)));  //add by megha

                    issueList.add(obj);
                    cursor.moveToNext();
                }
        }


        return issueList;


    }


    public List<Issue> getIssueListForReport(FragmentActivity activity, GenerateReportParameters grp) {

        Log.d("data", "reprot " + grp.getProjectName() + " " + grp.getIssueStatus() + " " + grp.getAssignTo());

        List<Issue> issueList = new ArrayList<>();

        String query = "select * from ISSUE_INFO_TABLE where 1=1";

        if (!grp.getProjectName().equals(activity.getString(R.string.select_project))) {
            query = query + " and PROJECT_ID = '" + grp.getProjectId() + "'";
        }

        if (!grp.getIssueStatus().equalsIgnoreCase("All")) {
            query = query + " and ISSUE_STATUS = '" + grp.getIssueStatus() + "'";
        }

        if (!grp.getAssignTo().equalsIgnoreCase("Select one")) {
            query = query + " and ISSUE_ASSIGN_TO ='" + grp.getAssignTo() + "'";
        }

        query = query + " ORDER BY ISSUE_ORDER_ID ASC";


        Log.d("data", "" + query);

        Cursor cursor = database.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Issue obj = new Issue();
                    obj.setIssueId(cursor.getInt(cursor.getColumnIndex(ISSUE_ID)));
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(PROJECT_ID)));
                    obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                    obj.setIssueTitle(cursor.getString(cursor.getColumnIndex(ISSUE_TITLE)));
                    obj.setIssueAssignTo(cursor.getString(cursor.getColumnIndex(ISSUE_ASSIGN_TO)));
                    obj.setIssueStatus(cursor.getString(cursor.getColumnIndex(ISSUE_STATUS)));
                    obj.setIssueCategory(cursor.getString(cursor.getColumnIndex(ISSUE_CATEGORY)));
                    obj.setIssueDateRaised(cursor.getString(cursor.getColumnIndex(ISSUE_RAISED_DATE)));
                    obj.setIssueDateFix(cursor.getString(cursor.getColumnIndex(ISSUE_FIX_DATE)));
                    obj.setIssueImageOneName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_ONE_NAME)));

                    obj.setIssueImageTwoName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_TWO_NAME)));
                    obj.setIssueImageThreeName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_THREE_NAME)));
                    obj.setIssueImageFourName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FOUR_NAME)));
                    obj.setIssueImageFiveName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_FIVE_NAME)));

                    obj.setIssueDes(cursor.getString(cursor.getColumnIndex(ISSUE_DISCRIPTION)));
                    obj.setIssueImagePathOne(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_ONE)));


                    //changes done by vikash
                    obj.setIssueImagePathTwo(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_TWO)));
                    obj.setIssueImagePathThree(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_THREE)));
                    obj.setIssueImagePathFour(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FOUR)));
                    obj.setIssueImagePathFive(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_FIVE)));

                    obj.setIssueReference(cursor.getString(cursor.getColumnIndex(ISSUE_REFRENCE_NUMBER)));  //add by megha

                   /* for(int i=0;i<50;i++){
                        issueList.add(obj);
                    }*/
                    issueList.add(obj);
                    cursor.moveToNext();
                }
        }


        return issueList;


    }



    /*public List<Issue> getAllFilteredIssueForReport() {
        Log.d("data","database"+"type = "+statusType+" project name = "+assignTo+" category = "+categoryType);
        String withImage="yes";
        List<Issue> issueList = new ArrayList<>();
        String query="select * from ISSUE_INFO_TABLE where 1=1";

        if(!(projectId ==0)){
            query=query+" and PROJECT_ID = '" + projectId + "'" ;
        }
        if(!statusType.equals(activity.getString(R.string.select_status))){
            query=query+" and ISSUE_STATUS='"+statusType +"'";
        }

        if(!assignTo.equals("")){
            query=query+" and ISSUE_ASSIGN_TO ='" + assignTo + "'";
        }




        Log.d("data",""+query);

        Cursor cursor = database.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Issue obj = new Issue();
                    obj.setIssueId(cursor.getInt(cursor.getColumnIndex(ISSUE_ID)));
                    obj.setProjectId(cursor.getInt(cursor.getColumnIndex(PROJECT_ID)));
                    obj.setProjectName(cursor.getString(cursor.getColumnIndex(PROJECT_NAME)));
                    obj.setIssueTitle(cursor.getString(cursor.getColumnIndex(ISSUE_TITLE)));
                    obj.setIssueAssignTo(cursor.getString(cursor.getColumnIndex(ISSUE_ASSIGN_TO)));
                    obj.setIssueStatus(cursor.getString(cursor.getColumnIndex(ISSUE_STATUS)));
                    obj.setIssueCategory(cursor.getString(cursor.getColumnIndex(ISSUE_CATEGORY)));
                    obj.setIssueDateRaised(cursor.getString(cursor.getColumnIndex(ISSUE_RAISED_DATE)));
                    obj.setIssueDateFix(cursor.getString(cursor.getColumnIndex(ISSUE_FIX_DATE)));
                    obj.setIssueDes(cursor.getString(cursor.getColumnIndex(ISSUE_DISCRIPTION)));

                    if(withImage.equalsIgnoreCase("yes")){
                        obj.setIssueImageOneName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_ONE_NAME)));
                        obj.setIssueImageTwoName(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_TWO_NAME)));
                        obj.setIssueImagePathOne(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_ONE)));
                        obj.setIssueImagePathTwo(cursor.getString(cursor.getColumnIndex(ISSUE_IMAGE_PATH_TWO)));

                    }else{

                    }

                    issueList.add(obj);
                    cursor.moveToNext();
                }
        }


        return issueList;


    }
*/


    public List<Issue> getAssignToFromIssueTable() {

        List<Issue> assignToList = new ArrayList<>();
        // Cursor cursor = database.rawQuery("Select * from " + ISSUE_INFO_TABLE, null);
        String sql = "SELECT DISTINCT ISSUE_ASSIGN_TO FROM ISSUE_INFO_TABLE GROUP BY ISSUE_ASSIGN_TO";
        Cursor cursor = database.rawQuery(sql, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    Issue obj = new Issue();
                    obj.setIssueAssignTo(cursor.getString(cursor.getColumnIndex(ISSUE_ASSIGN_TO)));
                    assignToList.add(obj);
                    cursor.moveToNext();
                }
        }
        return assignToList;
    }

    public void deleteProjectInfo(int projectId) {
        database.execSQL("Delete from PROJECT_INFO_TABLE where _ID =" + projectId);

    }

    public void deleteIssueInfo(int issueId) {
        database.execSQL("Delete from ISSUE_INFO_TABLE where ISSUE_ID =" + issueId);
    }

    public void deleteAllIssue(int projectId) {
        database.execSQL("Delete from ISSUE_INFO_TABLE where PROJECT_ID =" + projectId);
    }


    public void editProjectInfo(Project obj) {
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(PROJECT_NAME, obj.getProjectName());
            values.put(PROJECT_LOCATION, obj.getProjectLocation());
            values.put(PROJECT_IMAGE_NAME, obj.getProjectImageName());
            values.put(PROJECT_CREATION_DATE, obj.getDate());
            values.put(PROJECT_SITE_ID, obj.getProjectSiteId());
            values.put(PROJECT_DISCRIPTION, obj.getProjectDis());
            values.put(PROJECT_IMAGE_PATH, obj.getProjectImagePath());
            database.update(PROJECT_INFO_TABLE, values, _ID + " = ? ", new String[]{String.valueOf(obj.getProjectId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }
    }

    public void editProjectIssueInfo(Issue obj) {
        Log.d("data", "database image one  " + obj.getIssueImageOneName());
        Log.d("data", "database image two  " + obj.getIssueImageTwoName());
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(ISSUE_ID, obj.getIssueId());
            values.put(PROJECT_ID, obj.getProjectId());
            values.put(PROJECT_NAME, obj.getProjectName());
            values.put(ISSUE_TITLE, obj.getIssueTitle());
            values.put(ISSUE_ASSIGN_TO, obj.getIssueAssignTo());
            values.put(ISSUE_STATUS, obj.getIssueStatus());
            values.put(ISSUE_CATEGORY, obj.getIssueCategory());
            values.put(ISSUE_RAISED_DATE, obj.getIssueDateRaised());
            values.put(ISSUE_FIX_DATE, obj.getIssueDateFix());
            values.put(ISSUE_IMAGE_ONE_NAME, obj.getIssueImageOneName());

            values.put(ISSUE_REFRENCE_NUMBER, obj.getIssueReference());

            // Changes done by vikash
            values.put(ISSUE_IMAGE_TWO_NAME, obj.getIssueImageTwoName());
            values.put(ISSUE_IMAGE_THREE_NAME, obj.getIssueImageThreeName());
            values.put(ISSUE_IMAGE_FOUR_NAME, obj.getIssueImageFourName());
            values.put(ISSUE_IMAGE_FIVE_NAME, obj.getIssueImageFiveName());

            values.put(ISSUE_DISCRIPTION, obj.getIssueDes());
            values.put(ISSUE_IMAGE_PATH_ONE, obj.getIssueImagePathOne());

            // Changes done by vikash
            values.put(ISSUE_IMAGE_PATH_TWO, obj.getIssueImagePathTwo());
            values.put(ISSUE_IMAGE_PATH_THREE, obj.getIssueImagePathThree());
            values.put(ISSUE_IMAGE_PATH_FOUR, obj.getIssueImagePathFour());
            values.put(ISSUE_IMAGE_PATH_FIVE, obj.getIssueImagePathFive());



            database.update(ISSUE_INFO_TABLE, values, ISSUE_ID + " = ? ", new String[]{String.valueOf(obj.getIssueId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }

    }


    public void deleteIssueOneImage(Issue obj) {
        Log.d("data", "database image one  " + obj.getIssueImageOneName() + " " + obj.getIssueId());
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(ISSUE_IMAGE_ONE_NAME, obj.getIssueImageOneName());
            database.update(ISSUE_INFO_TABLE, values, ISSUE_ID + " = ? ", new String[]{String.valueOf(obj.getIssueId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }

    }


    public void deleteIssueTwoImage(Issue obj) {
        Log.d("data", "database image two  " + obj.getIssueImageTwoName());
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(ISSUE_IMAGE_TWO_NAME, obj.getIssueImageTwoName());
            database.update(ISSUE_INFO_TABLE, values, ISSUE_ID + " = ? ", new String[]{String.valueOf(obj.getIssueId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }

    }

    public void deleteIssueThreeImage(Issue obj) {
        Log.d("data", "database image two  " + obj.getIssueImageThreeName());
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(ISSUE_IMAGE_THREE_NAME, obj.getIssueImageThreeName());
            database.update(ISSUE_INFO_TABLE, values, ISSUE_ID + " = ? ", new String[]{String.valueOf(obj.getIssueId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }

    }

    public void deleteIssueFourImage(Issue obj) {
        Log.d("data", "database image two  " + obj.getIssueImageFourName());
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(ISSUE_IMAGE_FOUR_NAME, obj.getIssueImageFourName());
            database.update(ISSUE_INFO_TABLE, values, ISSUE_ID + " = ? ", new String[]{String.valueOf(obj.getIssueId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }

    }

    public void deleteIssueFiveImage(Issue obj) {
        Log.d("data", "database image two  " + obj.getIssueImageFiveName());
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(ISSUE_IMAGE_FIVE_NAME, obj.getIssueImageFiveName());
            database.update(ISSUE_INFO_TABLE, values, ISSUE_ID + " = ? ", new String[]{String.valueOf(obj.getIssueId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }

    }


    //Insert Tag info into database
    public void addTagInfo(ArrayList<ManageTag> obj) {
        try {
            ContentValues values = new ContentValues();
            for (int i = 0; i < obj.size(); i++) {
                values.put(TAG_NAME, obj.get(i).getName());
                database.insert(MANAGE_TAG_TABLE, null, values);
            }
        } catch (Exception e) {

        }
    }

    public void editManageTag(ManageTag obj) {
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(TAG_NAME, obj.getName());
            database.update(MANAGE_TAG_TABLE, values, TAG_ID + " = ? ", new String[]{String.valueOf(obj.getId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }

    }

    public void updateManageTagOfAllIssue(String strNewTagName, String strOldTagName) {
        try {
            String query = "UPDATE ISSUE_INFO_TABLE SET ISSUE_CATEGORY = '" + strNewTagName + "' WHERE ISSUE_CATEGORY = '" + strOldTagName + "'";
            database.execSQL(query);
            Log.d("data", "query " + query);
        } catch (Exception e) {
            // e.printStackTrace();
        } finally {
        }
    }


    public void deleteManageTag(int tagId) {
        database.execSQL("Delete from MANAGE_TAG_TABLE where TAG_ID =" + tagId);
    }

    public void deleteManageStatus(int statusId) {
        database.execSQL("Delete from MANAGE_STATUS_TABLE where STATUS_ID =" + statusId);
    }


    // Get Tag info from database
    public List<ManageTag> getTag() {

        List<ManageTag> manageTagsList = new ArrayList<>();
        Cursor cursor = database.rawQuery("Select * from " + MANAGE_TAG_TABLE, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    ManageTag obj = new ManageTag();
                    obj.setId(cursor.getInt(cursor.getColumnIndex(TAG_ID)));
                    obj.setName(cursor.getString(cursor.getColumnIndex(TAG_NAME)));

                    manageTagsList.add(obj);
                    cursor.moveToNext();
                }
        }
        return manageTagsList;
    }

   /* public void updateSoldStatus(Animal.AnimalInfo a) {

        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(SOLD_STATUS,a.getSoldStatus());
            database.update(MY_ANIMAL_INFO_TABLE, values, ANIMAL_ID + " = ? ", new String[]{String.valueOf(a.getAnimalId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }

    }*/


    public void addStatusInfo(ArrayList<ManageStatus> obj) {
        try {
            ContentValues values = new ContentValues();
            for (int i = 0; i < obj.size(); i++) {
                values.put(STATUS_NAME, obj.get(i).getName());
                database.insert(MANAGE_STATUS_TABLE, null, values);
            }
        } catch (Exception e) {

        }

    }

    public void editManageStatus(ManageStatus obj) {

        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(STATUS_NAME, obj.getName());
            database.update(MANAGE_STATUS_TABLE, values, STATUS_ID + " = ? ", new String[]{String.valueOf(obj.getId())});
            database.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            database.endTransaction();
        }
    }

    public void updateManageStatusOfAllIssue(String strStatusName, String strOldStatusName) {

        try {
            String query = "UPDATE ISSUE_INFO_TABLE SET ISSUE_STATUS = '" + strStatusName + "' WHERE ISSUE_STATUS = '" + strOldStatusName + "'";
            database.execSQL(query);
            Log.d("data", "query " + query);
        } catch (Exception e) {
            // e.printStackTrace();
        } finally {
        }
    }

    // Get Tag info from database
    public List<ManageStatus> getStatus() {

        List<ManageStatus> manageStatusList = new ArrayList<>();
        Cursor cursor = database.rawQuery("Select * from " + MANAGE_STATUS_TABLE, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    ManageStatus obj = new ManageStatus();
                    obj.setId(cursor.getInt(cursor.getColumnIndex(STATUS_ID)));
                    obj.setName(cursor.getString(cursor.getColumnIndex(STATUS_NAME)));

                    manageStatusList.add(obj);
                    cursor.moveToNext();
                }
        }
        return manageStatusList;
    }

    public int getCountProjectList() {
        Cursor cursor = database.rawQuery("Select * from " + PROJECT_INFO_TABLE, null);
        int count = cursor.getCount();
        return count;
    }


    public int getCountIssueList() {
        Cursor cursor = database.rawQuery("Select * from " + ISSUE_INFO_TABLE, null);
        int count = cursor.getCount();
        return count;
    }


    public int getIssueCount(int projectId) {
        String query = "Select PROJECT_ID from ISSUE_INFO_TABLE where PROJECT_ID = " + projectId;
        Cursor cursor = database.rawQuery(query, null);
        int count = cursor.getCount();
        return count;
    }


    public void addPdfReportFileName(PdfReportInfo obj) {

        try {
            ContentValues values = new ContentValues();
            values.put(PDF_REPORT_NAME, obj.getName());
            values.put(PDF_REPORT_TYPE, obj.getType());
            values.put(PDF_REPORT_DATE, obj.getDate());
            values.put(PDF_REPORT_PATH, obj.getFilePath());

            database.insert(PDFREPORT_TABLE, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void insertZipFileName(int projectId, String zipFileName, String zipFilePath, String zipDate) {
        try {
            ContentValues values = new ContentValues();
            values.put(ZIP_PROJECT_ID, projectId);
            values.put(ZIP_FILE_NAME, zipFileName);
            values.put(ZIP_FILE_DATE, zipDate);
            values.put(ZIP_FILE_PATH, zipFilePath);

            database.insert(ZIP_FILE_TABLE, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }


    }


    // Get Pdf Report Info info from database
    public List<PdfReportInfo> getPdfReportInfo() {
        List<PdfReportInfo> pdfReportInfoList = new ArrayList<>();
        String sql = "SELECT * FROM PDF_REPORT_TABLE ORDER BY REPORT_ID DESC";
        Cursor cursor = database.rawQuery(sql, null);
        //  Cursor cursor = database.rawQuery("Select * from " + PDFREPORT_TABLE, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    PdfReportInfo obj = new PdfReportInfo();
                    obj.setId(cursor.getInt(cursor.getColumnIndex(PDF_REPORT_ID)));
                    obj.setName(cursor.getString(cursor.getColumnIndex(PDF_REPORT_NAME)));
                    obj.setType(cursor.getString(cursor.getColumnIndex(PDF_REPORT_TYPE)));
                    obj.setDate(cursor.getString(cursor.getColumnIndex(PDF_REPORT_DATE)));
                    obj.setFilePath(cursor.getString(cursor.getColumnIndex(PDF_REPORT_PATH)));
                    pdfReportInfoList.add(obj);
                    cursor.moveToNext();
                }
        }
        return pdfReportInfoList;
    }

    public List<ZipFile> getZipFileList() {

        List<ZipFile> zipFileList = new ArrayList<>();
        String sql = "SELECT * FROM ZIP_TABLE ORDER BY ZIP_ID DESC";
        Cursor cursor = database.rawQuery(sql, null);
        //  Cursor cursor = database.rawQuery("Select * from " + PDFREPORT_TABLE, null);
        if (cursor != null) {
            if (cursor.moveToFirst())
                while (cursor.isAfterLast() == false) {
                    ZipFile obj = new ZipFile();
                    obj.setZipId(cursor.getInt(cursor.getColumnIndex(ZIP_FILE_ID)));
                    obj.setZipFileName(cursor.getString(cursor.getColumnIndex(ZIP_FILE_NAME)));
                    obj.setZipFilePath(cursor.getString(cursor.getColumnIndex(ZIP_FILE_PATH)));
                    obj.setZipFileDate(cursor.getString(cursor.getColumnIndex(ZIP_FILE_DATE)));
                    obj.setZipProjectId(cursor.getString(cursor.getColumnIndex(ZIP_FILE_PATH)));
                    zipFileList.add(obj);
                    cursor.moveToNext();
                }
        }
        return zipFileList;
    }


    public int getPdfReportCount() {
        String sql = "SELECT * FROM PDF_REPORT_TABLE ORDER BY REPORT_ID DESC";
        Cursor cursor = database.rawQuery(sql, null);
        int count = cursor.getCount();
        return count;
    }


    public void deleteReportList(int tagId) {
        database.execSQL("Delete from PDF_REPORT_TABLE where REPORT_ID =" + tagId);
    }

    public void deleteZipInfo(int zipId) {

        database.execSQL("Delete from ZIP_TABLE where ZIP_ID =" + zipId);
    }


    public void updateIssueOrderId(int oldPosition, Issue issueId, int newPosition, Issue issueId1) {
        try {
            String query = "UPDATE ISSUE_INFO_TABLE SET ISSUE_ORDER_ID = '" + oldPosition + "' WHERE ISSUE_ID = '" + issueId.getIssueId() + "'";
            database.execSQL(query);
            Log.d("data", "query " + query);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
        }

        try {
            String query = "UPDATE ISSUE_INFO_TABLE SET ISSUE_ORDER_ID = '" + newPosition + "' WHERE ISSUE_ID = '" + issueId1.getIssueId() + "'";
            database.execSQL(query);
            Log.d("data", "query " + query);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
        }

    }


    public int getMaxIssueOrderId(int projectId) {
        int issueOrderId = 0;
        try {
            String sql = "SELECT  MAX(ISSUE_ORDER_ID) as ISSUE_ORDER_ID from ISSUE_INFO_TABLE Where PROJECT_ID='" + projectId + "'";
            Cursor cursor = database.rawQuery(sql, null);
            if (cursor != null) {
                if (cursor.moveToFirst())
                    while (cursor.isAfterLast() == false) {
                        Issue obj = new Issue();
                        issueOrderId = obj.setIssueOrderId(cursor.getInt(cursor.getColumnIndex(ISSUE_ORDER_ID)));
                        cursor.moveToNext();
                        //Log.d("data","mx "+orderId);
                    }
            }
        } catch (Exception e) {
        }
        return issueOrderId;
    }


    @Override
    protected void finalize() throws Throwable {
        if (database != null) {
            try {
                database.close();
            } catch (Exception e) {
            }
        }
        super.finalize();
    }
}
