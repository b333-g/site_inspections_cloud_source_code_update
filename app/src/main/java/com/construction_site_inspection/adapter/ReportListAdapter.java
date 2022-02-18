package com.construction_site_inspection.adapter;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Environment;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AlertDialog;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import com.construction_site_inspection.R;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.PdfReportInfo;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Created by neha on 4/4/18.
 */

public class ReportListAdapter extends ArrayAdapter<PdfReportInfo> {

    //the list values in the List of type hero
    List<PdfReportInfo> pdfReportInfoList;

    //activity context
    Context context;

    //the layout resource file for the list items
    int resource;

    PopupWindow popup;
    Point p;
    File file,deleteFile;
    private  AlertDialog alert ;

    //constructor initializing the values
    public ReportListAdapter(Context context, int resource, List<PdfReportInfo> pdfReportInfoList) {
        super(context, resource, pdfReportInfoList);
        this.context = context;
        this.resource = resource;
        this.pdfReportInfoList = pdfReportInfoList;
    }

    public void setTagInfoList(List<PdfReportInfo> pdfReportInfoList) {
        this.pdfReportInfoList = pdfReportInfoList;

    }

    //this will return the ListView Item as a View
    @NonNull
    @Override
    public View getView(final int position, @Nullable final View convertView, @NonNull ViewGroup parent) {

        //we need to get the view of the xml for our list item
        //And for this we need a layoutinflater
        LayoutInflater layoutInflater = LayoutInflater.from(context);

        //getting the view
        View view = layoutInflater.inflate(resource, null, false);

        //getting the view elements of the list from the view
        final ImageView reportIcon = view.findViewById(R.id.report_icon);
        final TextView textViewName = view.findViewById(R.id.reportName);
        final TextView textViewdate = view.findViewById(R.id.report_date);
        final LinearLayout llReportRow = view.findViewById(R.id.ll_Report_Row);

        final LinearLayout ll_ContextMenu = view.findViewById(R.id.ll_ContextMenu);


        //getting the hero of the specified position
        final PdfReportInfo pdfReportInfo = pdfReportInfoList.get(position);

        String strReporttype= pdfReportInfo.getType();
        if (strReporttype.equalsIgnoreCase("PDF")){
            reportIcon.setImageResource(R.mipmap.pdf_icon);
        } else {
            reportIcon.setImageResource(R.mipmap.excel_icon);
        }

        //adding values to the list item
        textViewName.setText(pdfReportInfo.getName());
        // get date in selected format
        if (!TextUtils.isEmpty(pdfReportInfo.getDate())){
            String dateStr = pdfReportInfo.getDate();
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
            String selectedDateFormat = Root.getDefaultAppSharedPreferences(context).getString(Constant.GENERAL_DATEFORMAT,"dd-MM-yyyy");
            SimpleDateFormat sdf1 = new SimpleDateFormat(selectedDateFormat, Locale.ENGLISH);
            try {
                Date date = sdf.parse(dateStr);
                TimeZone tz = TimeZone.getDefault();
                Calendar cal = Calendar.getInstance(tz);
                cal.setTime(date);
                dateStr = sdf1.format(cal.getTime());
            } catch (ParseException e) {
                e.printStackTrace();
            }
            textViewdate.setText(dateStr);
        } else {
            textViewdate.setText(getContext().getString(R.string.hello)+"..");
        }


        llReportRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String strReportName= pdfReportInfo.getName();
                String strReporttype= pdfReportInfo.getType();

                getFileFromSDCard(strReportName,strReporttype, pdfReportInfo);

            }
        });

        ll_ContextMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //showContextMenu(ll_ContextMenu, pdfReportInfo,position);
                showdialog(ll_ContextMenu, pdfReportInfo,position);
            }
        });


        return view;
    }


    private void getFileFromSDCard(String filename,String reportType, PdfReportInfo pdfReportInfo){
//        file = new File(Environment.getExternalStorageDirectory()+"/Site_Inspection/"+filename);
        file = new File(getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString()+"/Site_Inspection/"+filename);

        //  file = new File(pdfReportInfo.getFilePath()+"/"+filename);
        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
        Intent pdfOpenintent = new Intent(Intent.ACTION_VIEW);
        pdfOpenintent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        pdfOpenintent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (pdfReportInfo.getType().equalsIgnoreCase("Excel"))
            pdfOpenintent.setDataAndType(uri, "application/vnd.ms-excel");
        else
            pdfOpenintent.setDataAndType(uri, "application/pdf");
        try {
            getContext().startActivity(pdfOpenintent);
        } catch (ActivityNotFoundException e) {
            e.printStackTrace();
            if (e.getMessage().contains("No Activity found to handle Intent")){
                Toast.makeText(context, getContext().getString(R.string.device_have_no_application_to_open_this_file__please_download_from_playstore_), Toast.LENGTH_SHORT).show();
            }
        }
        /*}*/


    }

    private void showdialog(LinearLayout llConextMenu, final PdfReportInfo pdfReportInfo, final int position) {
        LinearLayout llPopUp1, llPopUp2, llPopUp3,removediaolg;
        // Inflate the popup_layout.xml

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater layoutInflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = null;
        if (layoutInflater != null) {
            layout = layoutInflater.inflate(R.layout.custom_share_menu2, null);
            builder.setView(layout);
            llPopUp1 = layout.findViewById(R.id.llOnePopup);
            llPopUp2 = layout.findViewById(R.id.llTwoPopup);
            removediaolg = layout.findViewById(R.id.removediaolg);

            llPopUp1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                    // Util.hideSoftKeyBoard((FragmentActivity) context,view);
//                    file = new File(Environment.getExternalStorageDirectory()+"/Site_Inspection/"+pdfReportInfo.getName());
                    file = new File(getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString()+"/Site_Inspection/"+pdfReportInfo.getName());
                    shareFile(file);
                    //Util.hideSoftKeyBoard((FragmentActivity) context,view);

                }
            });
            llPopUp2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(final View view) {
                    alert.dismiss();
                    // Util.hideSoftKeyBoard((FragmentActivity) context,view);
                    AlertDialog.Builder builder = new AlertDialog.Builder(context,R.style.AlertDialogTheme);
                    builder.setTitle(context.getString(R.string.dialog_title));
                    builder.setMessage(context.getString(R.string.confirm_delete_msg_report));

                    String positiveText =context. getString(R.string.yes);
                    builder.setPositiveButton(positiveText,
                            new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // Util.hideSoftKeyBoard((FragmentActivity) context,view);

                                    // positive button logic
//                                    deleteFile = new File(Environment.getExternalStorageDirectory()+"/Site_Inspection/"+pdfReportInfo.getName());
                                    deleteFile = new File(getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString()+"/Site_Inspection/"+pdfReportInfo.getName());
                                    deleteFile(deleteFile);

                                    int tagId = pdfReportInfo.getId();
                                    LocalDatabase.getInstance().deleteReportList(tagId);
                                    dialog.dismiss();
                                    pdfReportInfoList.remove(position);
                                    notifyDataSetChanged();


                                }
                            });

                    String negativeText = context.getString(R.string.no);
                    builder.setNegativeButton(negativeText,
                            new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // negative button logic
                                    // Util.hideSoftKeyBoard((FragmentActivity) context,view);

                                    dialog.dismiss();
                                }
                            });

                    AlertDialog dialog = builder.create();
                    // display dialog
                    dialog.show();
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


    private void showContextMenu(LinearLayout llConextMenu, PdfReportInfo pdfReportInfo, final int position) {
        int[] location = new int[2];
        llConextMenu.getLocationOnScreen(location);
        //Initialize the Point with x, and y positions
        p = new Point();
        p.x = location[0];
        p.y = location[1];

        if (popup == null) {
            showPopup(context, p, pdfReportInfo,position);

        } else {
            showPopup(context, p, pdfReportInfo,position);
        }
    }


    private void showPopup(final Context context, Point p, final PdfReportInfo pdfReportInfo, final int position) {


        int popupWidth = 430;
        int popupHeight = 260;
        LinearLayout llPopUp1, llPopUp2, llPopUp3;


        // Inflate the popup_layout.xml
        LayoutInflater layoutInflater = (LayoutInflater) this.context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = layoutInflater.inflate(R.layout.custom_share_menu, null);

        // Creating the PopupWindow
        popup = new PopupWindow(this.context);
        popup.setContentView(layout);
        popup.setWidth(popupWidth);
        // popup.setHeight(popupHeight);
        // popup.setFocusable(true);
        popup.setOutsideTouchable(true);




        // Some offset to align the popup a bit to the right, and a bit down, relative to button's position.
        int OFFSET_X = 30;
        int OFFSET_Y = 30;

        // Clear the default translucent background
        popup.setBackgroundDrawable(new BitmapDrawable());

        // Displaying the popup at the specified location, + offsets.
        popup.showAtLocation(layout, Gravity.NO_GRAVITY, this.p.x + OFFSET_X, this.p.y + OFFSET_Y);
        llPopUp1 = (LinearLayout) layout.findViewById(R.id.llOnePopup);
        llPopUp2 = (LinearLayout) layout.findViewById(R.id.llTwoPopup);
        llPopUp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                // Util.hideSoftKeyBoard((FragmentActivity) context,view);
//                file = new File(Environment.getExternalStorageDirectory()+"/Site_Inspection/"+pdfReportInfo.getName());
                file = new File(getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString()+"/Site_Inspection/"+pdfReportInfo.getName());
                shareFile(file);
                //Util.hideSoftKeyBoard((FragmentActivity) context,view);

            }
        });
        llPopUp2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                popup.dismiss();
                // Util.hideSoftKeyBoard((FragmentActivity) context,view);
                AlertDialog.Builder builder = new AlertDialog.Builder(context,R.style.AlertDialogTheme);
                builder.setTitle(context.getString(R.string.dialog_title));
                builder.setMessage(context.getString(R.string.confirm_delete_msg_report));

                String positiveText =context. getString(R.string.yes);
                builder.setPositiveButton(positiveText,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Util.hideSoftKeyBoard((FragmentActivity) context,view);

                                // positive button logic
//                                deleteFile = new File(Environment.getExternalStorageDirectory()+"/Site_Inspection/"+pdfReportInfo.getName());
                                deleteFile = new File(getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString()+"/Site_Inspection/"+pdfReportInfo.getName());
                                deleteFile(deleteFile);

                                int tagId = pdfReportInfo.getId();
                                LocalDatabase.getInstance().deleteReportList(tagId);
                                dialog.dismiss();
                                pdfReportInfoList.remove(position);
                                notifyDataSetChanged();


                            }
                        });

                String negativeText = context.getString(R.string.no);
                builder.setNegativeButton(negativeText,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // negative button logic
                                // Util.hideSoftKeyBoard((FragmentActivity) context,view);

                                dialog.dismiss();
                            }
                        });

                AlertDialog dialog = builder.create();
                // display dialog
                dialog.show();
            }
        });
    }

    private void deleteFile(File deleteFile) {

        try{
            File f= new File(String.valueOf(deleteFile));
            if(f.exists()){
                f.delete();
            }
        }catch (Exception e){

        }

    }

    private void shareFile(File file) {
        Log.d("data","gmail "+ file);
        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
        File filePath = new File(String.valueOf(file));
        //Uri uri = Uri.fromFile(file).normalizeScheme();
        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
        sharingIntent.setType("*/*");
        sharingIntent.putExtra(Intent.EXTRA_STREAM, uri);
//        context.startActivity(Intent.createChooser(sharingIntent, getContext().getString(R.string.share_file_using)));
        Intent chooser = Intent.createChooser(sharingIntent,  context.getString(R.string.share_file_using));

        List<ResolveInfo> resInfoList = context.getPackageManager().queryIntentActivities(chooser, PackageManager.MATCH_DEFAULT_ONLY);

        for (ResolveInfo resolveInfo : resInfoList) {
            String packageName = resolveInfo.activityInfo.packageName;
            context.grantUriPermission(packageName, uri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }

        context.startActivity(chooser);
    }
}



