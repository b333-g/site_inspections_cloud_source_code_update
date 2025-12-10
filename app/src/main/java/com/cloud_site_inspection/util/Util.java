package com.cloud_site_inspection.util;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.cloud_site_inspection.R;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.app.Root;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Util extends AppCompatActivity {

    public static final int MY_PERMISSIONS_REQUEST_CAMERA = 123;
    final static String DATE_FORMAT = "yyyy/MM/dd";
    private static final String TAG = Util.class.getSimpleName();
    final private static int PERMISSIONS_REQUEST_READ_PHONE_STATE = 0;
    static String IMEINumber;
    static FragmentActivity act;

    public static boolean checkInternetConnection(Context context) {
        ConnectivityManager connMgr = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connMgr.getActiveNetworkInfo();
        /*if (!b) {
            Toast.makeText(context, "Please check your internet connection", Toast.LENGTH_SHORT).show();
        }*/
        return (networkInfo != null && networkInfo.isConnected());
    }

    public static void hideKeyBoard(Activity context) {
        // Check if no view has focus:
       /* View view = context.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }*/

        View view = context.getCurrentFocus();
        if (view != null) {
            InputMethodManager inputManager = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            inputManager.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }

    /*public static String calculateRFC2104HMAC(String data) {
        try {
            String key = Constant.SALT;
            SecretKeySpec signingKey = new SecretKeySpec(key.getBytes(), Constant.HMAC_SHA1_ALGORITHM);
            Mac mac = Mac.getInstance(Constant.HMAC_SHA1_ALGORITHM);
            mac.init(signingKey);
            return toHexString(mac.doFinal(data.getBytes()));
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        }catch (Exception e){
            e.printStackTrace();
        }
        return "";
    }*/

    public static void hideSoftKeyBoard(Activity context) {
        // Check if no view has focus:
        View view = context.getCurrentFocus();
        if (view != null) {
            InputMethodManager inputManager = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            inputManager.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }

    }

    /**********************************************************************/

    public static String getGsonString(Object o) {
        Gson gson = new GsonBuilder().disableHtmlEscaping().create();
        String gsonString = gson.toJson(o);
        LogUtil.printLog("Gson", gsonString);
        return gsonString;
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    public static void showSnackBar(@NonNull View view, @NonNull String msg) {
        Snackbar snackbar = Snackbar.make(view, msg, Snackbar.LENGTH_LONG);
        TextView textView = snackbar.getView().findViewById(R.id.snackbar_text);
        textView.setTextColor(Color.WHITE);
        textView.setText(msg);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        textView.setTypeface(null, Typeface.NORMAL);
        snackbar.show();
    }

   /* public static void addFragmentScreenWithBackStateNew(FragmentManager manager, int containerId, Fragment fragment, String tag) {
        FragmentManager fragmentManager = manager;

        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
        //fragmentTransaction.addSharedElement(animalImage, ViewCompat.getTransitionName(animalImage));

        fragmentTransaction.add(containerId, fragment, tag).addToBackStack(tag).commit();
    }*/

    public static void addFragmentScreenWithBackState(FragmentManager manager, int containerId, Fragment fragment, String tag) {

        FragmentTransaction fragmentTransaction = manager.beginTransaction();
        fragmentTransaction.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left, R.anim.enter_from_left, R.anim.exit_to_right);
        //fragmentTransaction.addSharedElement(animalImage, ViewCompat.getTransitionName(animalImage));

        fragmentTransaction.add(containerId, fragment, tag).addToBackStack(tag).commit();
    }

    @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
    public static boolean checkPermission(final Context context) {
        int currentAPIVersion = Build.VERSION.SDK_INT;
        if (currentAPIVersion >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale((Activity) context, Manifest.permission.CAMERA)) {
                    AlertDialog.Builder alertBuilder = new AlertDialog.Builder(context);
                    alertBuilder.setCancelable(false);
                    alertBuilder.setTitle("Permission necessary");
                    alertBuilder.setMessage("External storage permission is necessary");
                    alertBuilder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                        @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.CAMERA}, MY_PERMISSIONS_REQUEST_CAMERA);
                        }
                    });
                    AlertDialog alert = alertBuilder.create();
                    alert.show();

                } else {
                    ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_CAMERA);
                }
                return false;
            } else {
                return true;
            }
        } else {
            return true;
        }
    }


   /* public static void showMsgDialog(final FragmentActivity activity, String msg) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.custom_dialog);
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;

        dialog.show();
        TextView textView=(TextView)dialog.findViewById(R.id.textView_Message);
        textView.setText(msg);
        Button buttonOk=(Button)dialog.findViewById(R.id.buttonOk);
        buttonOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

                dialog.dismiss();
            }
        });
    }*/

    public static String getLocationAddress(FragmentActivity activity, double mLatitude, double mLongitude) {
        Geocoder geocoded = new Geocoder(activity, Locale.getDefault());
        try {
            List<Address> addresses = geocoded.getFromLocation(
                    mLatitude, mLongitude, 1);

            if (addresses.size() > 0) {
                Address address = addresses.get(0);

                StringBuilder sb = new StringBuilder(128);
                sb.append(address.getAddressLine(0));
                if (addresses.size() > 1) {
                    sb.append(", ");
                    sb.append(address.getAddressLine(1));
                }
                if (addresses.size() > 2) {
                    sb.append(", ");
                    sb.append(address.getAddressLine(2));
                }

                if (!TextUtils.isEmpty(address.getLocality())) {
                    if (sb.length() > 0) {
                        sb.append(", ");
                    }
                    sb.append(address.getLocality());
                }

                return sb.toString();
            }
        } catch (Exception ex) {
            //if (DEBUG) LogUtil.printLog(TAG, "SearchTask: error geocoding current location.", ex);
        }
        return null;
    }

    public static Uri getLastImagePath(FragmentActivity activity) {
        Uri lastUri = null;
        final ContentResolver cr = activity.getContentResolver();
        final String[] p1 = new String[]{
                MediaStore.Images.ImageColumns._ID,
                MediaStore.Images.ImageColumns.DATE_TAKEN
        };
        Cursor c1 = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, p1, null, null, p1[1] + " DESC");
        if (c1 != null && c1.moveToFirst()) {
            String uristringpic = "content://media/external/images/media/" + c1.getInt(0);
            lastUri = Uri.parse(uristringpic);
            LogUtil.printLog("TAG", "newuri   " + lastUri);
            c1.close();
        }
        return lastUri;
    }

    public static boolean checkGpsOnOrOff(FragmentActivity activity) {
        final LocationManager manager = (LocationManager) activity.getSystemService(Context.LOCATION_SERVICE);
        if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            // LogUtil.printLog(TAG, "GPS is disable!");
            return false;
        } else {
            LogUtil.printLog(TAG, "GPS is eable!");
            return true;
        }
    }

    public static String changedMMMM_yyyyDateFormat(String date) {
        SimpleDateFormat format = new SimpleDateFormat("MMMM yyyy");
        Date newDate = null;
        String formattedTime = "";
        try {
            if (date != null) {
                SimpleDateFormat output = new SimpleDateFormat("MMM yyyy");
                Date d = format.parse(date);
                formattedTime = output.format(d);
                LogUtil.printLog("changed format", formattedTime);
            }
            return formattedTime;
        } catch (ParseException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return date;
    }

    public static String changedEEEEDayFormat(String date) {
        SimpleDateFormat format = new SimpleDateFormat("dd-MMM-yyyy");
        Date newDate = null;
        String formattedTime = "";
        try {
            if (date != null) {
                SimpleDateFormat output = new SimpleDateFormat("EEEE");
                Date d = format.parse(date);
                formattedTime = output.format(d);
                LogUtil.printLog("changed format", formattedTime);
            }
            return formattedTime;
        } catch (ParseException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return date;
    }

    public static String changeDateFormatAsYouWant(String currentDateFormat, String convertDateFormat, String date) {
        String formattedDateAndTime = "";
        try {
            if (!TextUtils.isEmpty(date)) {
                SimpleDateFormat input = new SimpleDateFormat(currentDateFormat);

                SimpleDateFormat output = new SimpleDateFormat(convertDateFormat);
                formattedDateAndTime = output.format(input.parse(date));
                LogUtil.printLog("Current date", formattedDateAndTime);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }

    public static String changeDateFormat(String date) {
        String formattedDateAndTime = null;
        try {
            if (!TextUtils.isEmpty(date)) {
                SimpleDateFormat input = new SimpleDateFormat("dd/mm/yyyy");

                SimpleDateFormat output = new SimpleDateFormat("dd/mm/yyyy");
                formattedDateAndTime = output.format(input.parse(date));
                LogUtil.printLog("Current date", formattedDateAndTime);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }

    public static String changeDateTimeFormat(String date) {
        String formattedDateAndTime = null;
        try {
            if (!TextUtils.isEmpty(date)) {
                SimpleDateFormat input = new SimpleDateFormat("dd/MM/yyyy h:mm:ss a");

                SimpleDateFormat output = new SimpleDateFormat("yyyy/MM/dd h:mm:ss a");
                formattedDateAndTime = output.format(input.parse(date));
                LogUtil.printLog("Current date", formattedDateAndTime);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }

    public static String getCurrentDateWithTime() {
        String formattedDateAndTime = null;
        try {
            Date date = new Date();
            SimpleDateFormat output = new SimpleDateFormat("yyyy/MM/dd h:mm:ss.SSS");
            formattedDateAndTime = output.format(date);
            LogUtil.printLog("Current date", formattedDateAndTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }

    public static String getBeforeDateFromCurrent(String format, int previousDay) {
        String formattedDateAndTime = null;
        Date date = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_YEAR, -previousDay);
        Date newDate = calendar.getTime();
        SimpleDateFormat output = new SimpleDateFormat(format);
        formattedDateAndTime = output.format(newDate);
        LogUtil.printLog("Current date", formattedDateAndTime);
        return formattedDateAndTime;
    }

    public static boolean isDateValid(String date) {
        try {
            DateFormat df = new SimpleDateFormat(DATE_FORMAT);
            df.setLenient(false);
            df.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static String getDateAfterCurrentDate(String labelDateFormat) {
        String formattedDateAndTime = null;
        try {
            Date date = new Date();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DAY_OF_YEAR, +4);
            Date newDate = calendar.getTime();

            SimpleDateFormat output = new SimpleDateFormat(labelDateFormat);
            formattedDateAndTime = output.format(newDate);
            LogUtil.printLog("Current date", formattedDateAndTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }

    public static Uri getOutputPhotoFile(FragmentActivity activity) {
        String timeStamp = new SimpleDateFormat("yyyMMdd_HHmmss", Locale.US).format(new Date());

        File directory = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), activity.getString(R.string.app_name));
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                LogUtil.printLog("getOutputPhotoFile", "Failed to create storage directory.");
                return null;
            }
        }

        Uri path;
        if (Build.VERSION.SDK_INT > 23) {
            File oldPath = new File(directory.getPath() + File.separator + "IMG_"
                    + timeStamp + ".jpg");
            String fileUrl = oldPath.getPath();
            if (fileUrl.substring(0, 7).matches("file://")) {
                fileUrl = fileUrl.substring(7);
            }
            File file = new File(fileUrl);

            path = FileProvider.getUriForFile(activity, activity.getPackageName() + ".provider", file);
        } else {
            path = Uri.fromFile(new File(directory.getPath() + File.separator + "IMG_"
                    + timeStamp + ".jpg"));
        }

        return path;
    }

    public static void deleteTempFile(FragmentActivity activity) {
        File directory = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), activity.getString(R.string.app_name));
        if (directory.exists()) {
            try {
                File dir = new File(directory.getPath());
                if (dir.isDirectory()) {
                    String[] children = dir.list();
                    for (String child : children) {
                        new File(dir, child).delete();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static GeneralCustomization getIssueLable(Context context) {
        GeneralCustomization generalCustomization = new GeneralCustomization();

        String strLabel = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.GENEARL_LABEL, "Snag");
        generalCustomization.setLabelIssueLabel(strLabel);

        String strLabelPlural = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.GENEARL_LABEL_PLURAL, "Snags");
        generalCustomization.setLabelIssueLabelPlural(strLabelPlural);


        String strPreparedFor = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.GENERAL_PREPAREDFOR, "Prepared For");
        generalCustomization.setLabelPreparedFor(strPreparedFor);

        String strAssignTo = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.GENERAL_ASSIGNTO, "Assign To");
        generalCustomization.setLabelAssignTo(strAssignTo);

        String strDateRaised = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.GENERAL_DATERAISED, "Raised Date");

        generalCustomization.setLabelRasidDate(strDateRaised);

        String strDueDate = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.GENERAL_DUEDATE, "Due Date");
        generalCustomization.setLabelDueDate(strDueDate);

        String strSavedDate = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.GENERAL_DATEFORMAT, "dd-MM-yyyy");
        String[] parts = strSavedDate.split("eg");
        String part1 = parts[0]; // 004

        generalCustomization.setLabelDateFormat(part1);

        String oldDateFormat = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.OLD_DATE_FORMAT, "dd-MM-yyyy");
        generalCustomization.setOldDateFormat(oldDateFormat);
        //Default value setting

        String strDefaultTitle = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.DEFAULT_TITLE, "");
        generalCustomization.setDefaultIssueTitle(strDefaultTitle);

        String strDefaultDescription = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.DEFAULT_DESCRIPTION, "");
        generalCustomization.setDefaultDescription(strDefaultDescription);

        String strAssignToVal = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.DEFAULT_ASSIGNTO, "");

        generalCustomization.setDefaultAssignTo(strAssignToVal);

        String internalPath = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.INTERNAL_PATH, "true");
        generalCustomization.setInternalPath(internalPath);

        String addSingleImage = Root.getDefaultAppSharedPreferences(context)
                .getString(Constant.ADD_SINGLE_IMAGE, "false");
        generalCustomization.setAddSingleImage(addSingleImage);

        return generalCustomization;
    }

    public static String getDateWithFormat(String labelDateFormat, String strDate) {
        //LogUtil.printLog(TAG, "" + labelDateFormat + " " + strDate);
        try {
            if (!TextUtils.isEmpty(strDate)) {
                SimpleDateFormat input;
                // Detect format from string
                if (strDate.length() == 10 && strDate.charAt(4) == '-') {
                    input = new SimpleDateFormat("yyyy-MM-dd");
                } else {
                    input = new SimpleDateFormat("dd-MM-yyyy");
                }

                //SimpleDateFormat input = new SimpleDateFormat("dd-MM-yyyy");
                SimpleDateFormat output = new SimpleDateFormat(labelDateFormat);
                return output.format(input.parse(strDate));
                //LogUtil.printLog(TAG, "convert date = " + formattedDateAndTime);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private static SimpleDateFormat convertDateFormat(String strDate) {
        SimpleDateFormat input = null;
        if (!TextUtils.isEmpty(strDate)) {
            char[] dateArray = strDate.toCharArray();
            for (int i = 0; i < dateArray.length; i++) {
                if (i == 4 && dateArray.equals("-")) {
                    return input = new SimpleDateFormat("yyyy-MM-dd");
                } else {
                    return input = new SimpleDateFormat("dd-MM-yyyy");
                }
            }
        }
        return input;
    }

/*
public static String getDateWithFormat(String labelDateFormat, String strDate) {

    String[] possibleFormats = {
            "dd-MM-yyyy",
            "yyyy/MM/dd",
            "dd/MM/yyyy",
            "yyyy-MM-dd"
    };

    for (String format : possibleFormats) {
        try {
            SimpleDateFormat input = new SimpleDateFormat(format, Locale.ENGLISH);
            input.setLenient(false);

            Date date = input.parse(strDate);
            if (date != null) {
                SimpleDateFormat output = new SimpleDateFormat(labelDateFormat, Locale.ENGLISH);
                return output.format(date);
            }
        } catch (Exception ignored) {} // Try next format
    }

    return ""; // no format matched
}
*/
    public static String convertDateDDMMYY(String labelDateFormat, String strDate) {
        LogUtil.printLog(TAG, "" + labelDateFormat + " " + strDate);
        String formattedDateAndTime = null;
        try {
            if (!TextUtils.isEmpty(strDate)) {
                SimpleDateFormat input;
                // Detect format from string
                if (strDate.length() == 10 && strDate.charAt(4) == '-') {
                    input = new SimpleDateFormat("yyyy-MM-dd");
                } else {
                    input = new SimpleDateFormat("dd-MM-yyyy");
                }
               // SimpleDateFormat input = new SimpleDateFormat(labelDateFormat);
                SimpleDateFormat output = new SimpleDateFormat("dd-MM-yyyy");
                formattedDateAndTime = output.format(input.parse(strDate));
                LogUtil.printLog(TAG, "convert date = " + formattedDateAndTime);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }

    public static String convertDateYYMMDD(String labelDateFormat, String strDate) {
        LogUtil.printLog(TAG, "" + labelDateFormat + " " + strDate);
        String formattedDateAndTime = null;
        try {
            if (!TextUtils.isEmpty(strDate)) {
                SimpleDateFormat input = new SimpleDateFormat(labelDateFormat);
                SimpleDateFormat output = new SimpleDateFormat("yyyy-MM-dd");
                formattedDateAndTime = output.format(input.parse(strDate));
                LogUtil.printLog(TAG, "convert date = " + formattedDateAndTime);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }

    public static String changeDateWithFormat(String labelDateFormat, String strDate) {
        LogUtil.printLog(TAG, "current date format = " + labelDateFormat + " date = " + strDate);

        if (TextUtils.isEmpty(strDate)) return null;

        try {
            SimpleDateFormat input;

            // Detect format from string
            if (strDate.length() == 10 && strDate.charAt(4) == '-') {
                input = new SimpleDateFormat("yyyy-MM-dd");
            } else {
                input = new SimpleDateFormat("dd-MM-yyyy");
            }

            SimpleDateFormat output = new SimpleDateFormat(labelDateFormat);

            String formatted = output.format(input.parse(strDate));
            LogUtil.printLog(TAG, "convert date = " + formatted);

            return formatted;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

   /* public static String changeDateWithFormat(String labelDateFormat, String strDate) {
        LogUtil.printLog(TAG, "current date format = " + labelDateFormat + " date = " + strDate);
        //current date format = dd-MM-yyyy date = 05-12-2025
        //current date format = yyyy-MM-dd date = 2025-12-05
        String formattedDateAndTime = null;
        try {
            if (!TextUtils.isEmpty(strDate)) {
                    SimpleDateFormat input = null;
                    if (!TextUtils.isEmpty(strDate)) {
                        char[] dateArray = strDate.toCharArray();
                        for (int i = 0; i < dateArray.length; i++) {
                            if (i == 4 && dateArray[i] == '-') {
                                input = new SimpleDateFormat("yyyy-MM-dd");
                            } else {
                                input = new SimpleDateFormat("dd-MM-yyyy");
                            }
                        }

                }
                //SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd");
                //SimpleDateFormat input = new SimpleDateFormat("dd-MM-yyyy");
                SimpleDateFormat output = new SimpleDateFormat(labelDateFormat);
                formattedDateAndTime = output.format(input.parse(strDate));
                LogUtil.printLog(TAG, "convert date = " + formattedDateAndTime);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }*/
    public static String getCurrentDate(String labelDateFormat) {
        String formattedDateAndTime = null;
        try {
            SimpleDateFormat currentDate = new SimpleDateFormat(labelDateFormat);
            Date todayDate = new Date();
            formattedDateAndTime = currentDate.format(todayDate);

            LogUtil.printLog(TAG, "current date " + labelDateFormat + " " + formattedDateAndTime);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return formattedDateAndTime;
    }

    public static String getDate(String selecteddate, String labelDateFormat) {
        String formattedDateAndTime = null;
        LogUtil.printLog(TAG, "change " + labelDateFormat + " " + selecteddate);
        try {
            DateFormat formatter;
            Date date;
            formatter = new SimpleDateFormat(labelDateFormat);
            date = formatter.parse(selecteddate);

            formattedDateAndTime = formatter.format(selecteddate);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LogUtil.printLog(TAG, "change " + formattedDateAndTime);

        return formattedDateAndTime;

    }

    public static String changeDatePickerDateFormat(Date date, String labelDateFormat) {
        String formattedDateAndTime = null;
        try {
            DateFormat formatter;
            formatter = new SimpleDateFormat(labelDateFormat);

            formattedDateAndTime = formatter.format(date);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LogUtil.printLog(TAG, "change " + formattedDateAndTime);

        return formattedDateAndTime;
    }

    public static String getImageStorePath(FragmentActivity activity, String internalPath, String imageFileName) {
        String imageStoragePath;

        LogUtil.printLog(TAG, "getImgeStorePath" + internalPath);
        if (internalPath.equalsIgnoreCase("true")) {
            ContextWrapper cw = new ContextWrapper(activity);
            File directory = cw.getDir("imageDir", Context.MODE_PRIVATE);
            File file = new File(String.valueOf(directory));
            Uri imgUri = Uri.fromFile(file);
            imageStoragePath = file.getAbsolutePath();
        } else {
            imageStoragePath = Environment.getExternalStorageDirectory() + "/Site_Inspection/";
        }
        return imageStoragePath;
    }

    public static Bitmap scaleDown(Bitmap realImage, float maxImageSize, boolean filter) {
        float ratio = Math.min(
                maxImageSize / realImage.getWidth(),
                maxImageSize / realImage.getHeight());
        int width = Math.round(ratio * realImage.getWidth());
        int height = Math.round(ratio * realImage.getHeight());

        return Bitmap.createScaledBitmap(realImage, width, height, filter);
    }

    public static void hideSoftKeyBoard(FragmentActivity activity, View view) {
        //view = context.getCurrentFocus();
        if (view != null) {
            InputMethodManager inputManager = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            inputManager.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }

    }

    public static void showToastMessage(Activity activity, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }

    /* For get base64 from image path */
    public static String getBase64images(String path) {
        File imageFile = new File(path);
        if (imageFile.exists()) {
            try {
                FileInputStream fis = new FileInputStream(imageFile);
                Bitmap bm = BitmapFactory.decodeStream(fis);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bm.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                byte[] b = baos.toByteArray();

                return Base64.encodeToString(b, Base64.DEFAULT);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
        return "";
    }

    public static boolean isEmptyString(String inputStr) {
        return (inputStr == null) || (inputStr.equals("")) || (inputStr.trim().length() <= 0) || (inputStr.equals("Null") || (inputStr.equals("null")));
    }

    public static void storeImage(File dir, String issueImageName, Bitmap bitmap) {
        OutputStream output;
        // Create a name for the saved image
        File file = new File(dir, issueImageName);
        LogUtil.printLog(TAG, "File Path:-" + file.getAbsolutePath());
        try {
            float MAX_IMAGE_SIZE = 800;
            output = new FileOutputStream(file);
            if (bitmap.getWidth() > 800) {
                Bitmap scaledBitmap = Util.scaleDown(bitmap, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            } else {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }
            output.flush();
            output.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

   /* public static String random() {
        Random generator = new Random();
        StringBuilder randomStringBuilder = new StringBuilder();
        int randomLength = generator.nextInt(6);
        for (int i = 0; i < randomLength; i++) {
            char tempChar = (char) (generator.nextInt(96) + 32);
            randomStringBuilder.append(tempChar);
        }
        return randomStringBuilder.toString();
    }*/

    public static Bitmap getImageFileFromSDCard(String filename) {
        File file = new File(String.valueOf(filename));
        if (file.exists()) {
            try {
                FileInputStream fis = new FileInputStream(file);
                return BitmapFactory.decodeStream(fis);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static String getSaltString() {
        String SALT_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder salt = new StringBuilder();
        Random rnd = new Random();
        while (salt.length() < 7) { // length of the random string.
            int index = (int) (rnd.nextFloat() * SALT_CHARS.length());
            salt.append(SALT_CHARS.charAt(index));
        }
        return salt.toString();
    }

    public static String getImageName() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
        String timeStamp = dateFormat.format(new Date());
        return "picture_" + timeStamp + ".jpg";
    }

    public static void deleteOldImageFile(String file) {
        //LogUtil.printLog(TAG, "image path " + file);
        try {
            File f = new File(file);
            if (f.exists()) {
                f.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Bitmap imageViewToBitmap(ImageView view) {
        return ((BitmapDrawable) view.getDrawable()).getBitmap();
    }

    public static void copyImage(File sourceFile, File destFile) throws IOException {
        try {
            if (!sourceFile.exists()) {
                return;
            }

            FileChannel source = new FileInputStream(sourceFile).getChannel();
            FileChannel destination = new FileOutputStream(destFile).getChannel();
            if (destination != null && source != null) {
                destination.transferFrom(source, 0, source.size());
                source.close();
                destination.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}