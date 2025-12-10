package com.cloud_site_inspection.db;

interface DatabaseField {

  //TABLE NAME
  String USER = "USER";
  String PROJECT_INFO_TABLE = "PROJECT_INFO_TABLE";
  String ISSUE_INFO_TABLE = "ISSUE_INFO_TABLE";
  String MANAGE_TAG_TABLE = "MANAGE_TAG_TABLE";
  String MANAGE_STATUS_TABLE = "MANAGE_STATUS_TABLE";
  String PDFREPORT_TABLE = "PDF_REPORT_TABLE";
  String ZIP_FILE_TABLE = "ZIP_TABLE";




  // FIELDS FOR PROJECT_INFO_TABLE
  String _ID = "_ID";
  String PROJECT_NAME = "PROJECT_NAME";
  String PROJECT_LOCATION = "PROJECT_LOCATION";
  String PROJECT_IMAGE_NAME = "PROJECT_IMAGE_NAME";
  String PROJECT_DISCRIPTION = "PROJECT_DISCRIPTION";
  String PROJECT_SITE_ID = "PROJECT_SITE_ID";
  String PROJECT_CREATION_DATE = "PROJECT_CREATION_DATE";
  String PROJECT_IMAGE_PATH = "PROJECT_IMAGE_PATH";
  String PROJECT_SYNC_STATUS = "PROJECT_SYNC_STATUS";
  String PROJECT_OWENER_NAME = "PROJECT_OWENER_NAME";
  String PROJECT_SERVER_ID = "PROJECT_SERVER_ID";
  String PROJECT_TOTAL_SNAG = "PROJECT_TOTAL_SNAG";
  String PROJECT_PROJECTID = "PROJECT_PROJECTID";






    // FIELDS FOR ISSUE_INFO_TABLE
  String ISSUE_ID = "ISSUE_ID";
  String PROJECT_ID = "PROJECT_ID";
  String ISSUE_TITLE = "ISSUE_TITLE";
  String ISSUE_ASSIGN_TO = "ISSUE_ASSIGN_TO";
  String ISSUE_STATUS = "ISSUE_STATUS";
  String ISSUE_CATEGORY = "ISSUE_CATEGORY";
  String ISSUE_RAISED_DATE = "ISSUE_RAISED_DATE";
  String ISSUE_FIX_DATE = "ISSUE_FIX_DATE";
  String ISSUE_DISCRIPTION = "ISSUE_DISCRIPTION";
  String ISSUE_IMAGE_ONE_NAME = "ISSUE_IMAGE_ONE_NAME";
  // chnages done by vikash
  String ISSUE_IMAGE_TWO_NAME = "ISSUE_IMAGE_TWO_NAME";
  String ISSUE_IMAGE_THREE_NAME = "ISSUE_IMAGE_THREE_NAME";
  String ISSUE_IMAGE_FOUR_NAME = "ISSUE_IMAGE_FOUR_NAME";
  String ISSUE_IMAGE_FIVE_NAME = "ISSUE_IMAGE_FIVE_NAME";
  String ISSUE_IMAGE_PATH_ONE = "ISSUE_IMAGE_PATH_ONE";

  String ISSUE_IMAGE_ID_ONE = "ISSUE_IMAGE_ID_ONE";
  String ISSUE_IMAGE_ID_TWO = "ISSUE_IMAGE_ID_TWO";
  String ISSUE_IMAGE_ID_THREE = "ISSUE_IMAGE_ID_THREE";
  String ISSUE_IMAGE_ID_FOUR = "ISSUE_IMAGE_ID_FOUR";
  String ISSUE_IMAGE_ID_FIVE = "ISSUE_IMAGE_ID_FIVE";


  // chnages done by vikash
  String ISSUE_IMAGE_PATH_TWO = "ISSUE_IMAGE_PATH_TWO";
  String ISSUE_IMAGE_PATH_THREE = "ISSUE_IMAGE_PATH_THREE";
  String ISSUE_IMAGE_PATH_FOUR = "ISSUE_IMAGE_PATH_FOUR";
  String ISSUE_IMAGE_PATH_FIVE = "ISSUE_IMAGE_PATH_FIVE";

  String ISSUE_ORDER_ID = "ISSUE_ORDER_ID";
  String ISSUE_SERVER_ID = "ISSUE_SERVER_ID";
  String ISSUE_SNAG_STATUS = "ISSUE_SNAG_STATUS";
  String ISSUE_ITEM_ID = "ISSUE_ITEM_ID";

  // FIELDS FOR MANAGE_TAG_TABLE
  String TAG_ID = "TAG_ID";
  String TAG_NAME = "TAG_NAME";

  // FIELDS FOR MANAGE_STATUS_TABLE
  String STATUS_ID = "STATUS_ID";
  String STATUS_NAME = "STATUS_NAME";

  // FIELDS FOR PDFREPORT_TABLE
  String PDF_REPORT_ID = "REPORT_ID";
  String PDF_REPORT_NAME = "REPORT_NAME";
  String PDF_REPORT_TYPE = "REPORT_TYPE";
  String PDF_REPORT_DATE = "REPORT_DATE";
  String PDF_REPORT_PATH = "PDF_REPORT_PATH";


  // FIELDS FOR ZIP FILE TABLE
  String ZIP_FILE_ID = "ZIP_ID";
  String ZIP_PROJECT_ID = "ZIP_PROJECT_ID";
  String ZIP_FILE_NAME = "ZIP_NAME";
  String ZIP_FILE_DATE = "ZIP_DATE";
  String ZIP_FILE_PATH = "ZIP_PATH";



  String PROJECT_TABLE = "create table " + PROJECT_INFO_TABLE +
          "(" + _ID + "  integer primary key autoincrement,  " +
          PROJECT_NAME + "  varchar, " +
          PROJECT_LOCATION + " varchar," +
          PROJECT_IMAGE_NAME + " varchar," +
          PROJECT_CREATION_DATE + " varchar," +
          PROJECT_SITE_ID + " varchar," +
          PROJECT_DISCRIPTION + " varchar," +
          PROJECT_IMAGE_PATH + " varchar," +
          PROJECT_SYNC_STATUS +" integer,"+
          PROJECT_OWENER_NAME+" varchar,"+
          PROJECT_TOTAL_SNAG+" varchar,"+
          PROJECT_PROJECTID+" varchar,"+
          PROJECT_SERVER_ID +" varchar)";

  //



  String ISSUE_TABLE = "create table " + ISSUE_INFO_TABLE +
          "(" + ISSUE_ID + "  integer primary key autoincrement,  " +
          PROJECT_ID + "  varchar, " +
          PROJECT_NAME + "  varchar, " +
          ISSUE_TITLE + " varchar," +
          ISSUE_ASSIGN_TO + " varchar," +
          ISSUE_STATUS + " varchar," +
          ISSUE_CATEGORY + " varchar," +
          ISSUE_RAISED_DATE + " varchar," +
          ISSUE_FIX_DATE + " varchar," +
          ISSUE_IMAGE_ONE_NAME + " varchar," +
          ISSUE_IMAGE_TWO_NAME + " varchar," +
          ISSUE_IMAGE_THREE_NAME + " varchar," +
          ISSUE_IMAGE_FOUR_NAME + " varchar," +
          ISSUE_IMAGE_FIVE_NAME + " varchar," +
          ISSUE_IMAGE_PATH_ONE + " varchar," +
          ISSUE_IMAGE_PATH_TWO + " varchar," +
          ISSUE_IMAGE_PATH_THREE + " varchar," +
          ISSUE_IMAGE_PATH_FOUR + " varchar," +
          ISSUE_IMAGE_PATH_FIVE + " varchar," +
          ISSUE_DISCRIPTION + " varchar," +
          ISSUE_SERVER_ID + " varchar," +

          ISSUE_IMAGE_ID_ONE + " varchar," +
          ISSUE_IMAGE_ID_TWO + " varchar," +
          ISSUE_IMAGE_ID_THREE + " varchar," +
          ISSUE_IMAGE_ID_FOUR + " varchar," +
          ISSUE_IMAGE_ID_FIVE + " varchar," +

          ISSUE_ITEM_ID + " varchar," +
          ISSUE_SNAG_STATUS + " integer," +
          ISSUE_ORDER_ID + " integer)";


  // CREATE MANAGE_TAG_TABLE
  String TAG_TABLE = "create table " + MANAGE_TAG_TABLE +
          "(" + TAG_ID + "  integer primary key autoincrement,  " +
          TAG_NAME + " varchar)";


  // CREATE MANAGE_STATUS_TABLE
  String STATUS_TABLE = "create table " + MANAGE_STATUS_TABLE +
          "(" + STATUS_ID + "  integer primary key autoincrement,  " +
          STATUS_NAME + " varchar)";



  // CREATE PDF_REPORT_TABLE
  String PDF_REPORT_TABLE = "create table " + PDFREPORT_TABLE +
          "(" + PDF_REPORT_ID + "  integer primary key autoincrement,  " +
          PDF_REPORT_NAME + " varchar," +
          PDF_REPORT_TYPE + " varchar," +
          PDF_REPORT_DATE + " varchar," +
          PDF_REPORT_PATH + " varchar)";


  // CREATE ZIP FILE_TABLE
  String ZIP_TABLE = "create table " + ZIP_FILE_TABLE +
          "(" + ZIP_FILE_ID + "  integer primary key autoincrement,  " +
          ZIP_PROJECT_ID + " varchar," +
          ZIP_FILE_NAME + " varchar," +
          ZIP_FILE_DATE + " varchar," +
          ZIP_FILE_PATH + " varchar)";



}