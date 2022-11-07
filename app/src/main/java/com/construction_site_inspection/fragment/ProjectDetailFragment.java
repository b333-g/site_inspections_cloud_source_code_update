package com.construction_site_inspection.fragment;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import androidx.annotation.Nullable;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.construction_site_inspection.util.SwipeAndDragHelper;
import com.construction_site_inspection.R;
import com.construction_site_inspection.adapter.IssueListAdapter;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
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

public class ProjectDetailFragment extends BaseFragment implements View.OnClickListener {

    public static String PROJECT_DETAIL="project_detail";

    @BindView(R.id.imageView_ProjectImageDetail)
    ImageView imageViewProjectImageDetail;

    @BindView(R.id.textView_ProjectNameVal)
    TextView textViewProjectNameVal;

    @BindView(R.id.textView_ProjectDateVal)
    TextView textViewProjectDateVal;

    @BindView(R.id.textView_ProjectDisVal)
    TextView textViewProjectDisVal;

    @BindView(R.id.textView_ProjectLocationVal)
    TextView textViewProjectLocationVal;

    @BindView(R.id.textViewLabel_ProjectDetailCreateDate)
    TextView textViewLabelCreateDate;

    @BindView(R.id.textView_ProjectId)
    TextView textViewProjectId;

    @BindView(R.id.ll_BackProjectDetail)
    LinearLayout llBackProjectDetail;

    @BindView(R.id.textViewLabel_ProjectDetailTotalIssue)
    TextView textViewLabelTotalIssue;

    @BindView(R.id.textView_TotalIssue)
    TextView textViewTotalIssue;


    @BindView(R.id.text_empty)
    TextView text_empty;


    @BindView(R.id.issuelist_Recycler)
    RecyclerView issueListRecycler;

    @BindView(R.id.layout_empty)
    RelativeLayout rlEmpty;


    @BindView(R.id.ll_EditProjectFromDetail)
    LinearLayout llEditProjectFromDetail ;

    LinearLayoutManager layoutManager;
    IssueListAdapter issueListAdapter;

    @BindView(R.id.llZoomImage1)
    LinearLayout llZoomImage1;

    static ImageView imageViewProjectImageDetailZoom;
    public static boolean addNewIssue=false;


    @BindView(R.id.fab_AddNewIssue)
    FloatingActionButton fabAddNewIssue;

    ProgressBar progressBar;

    private List<Issue> issueInfoList=new ArrayList<>();
    Project projectInfo;
    View view;
    Point p;
    PopupWindow popup;
    GeneralCustomization obj;
    Issue copyIssueInfo;
    private  AlertDialog alert ;
    private Activity activity;
    private Context context;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
      //  Util.hideSoftKeyBoard(getActivity());

    }

    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);

        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.project_detail, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(),view);

        obj=new GeneralCustomization();
        obj= Util.getIssueLable(getActivity());
        Log.d("data",""+obj.getLabelRasidDate());
        progressBar=(ProgressBar)view.findViewById(R.id.progress_bar);

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        fabAddNewIssue = (FloatingActionButton) view.findViewById(R.id.fab_AddNewIssue);
        fabAddNewIssue.setOnClickListener(this);
        llBackProjectDetail.setOnClickListener(this);
        llZoomImage1.setOnClickListener(this);
        //textViewLabelCreateDate.setEllipsize(TextUtils.TruncateAt.END);
        //textViewLabelCreateDate.setSingleLine(true);
        //textViewLabelCreateDate.setText(obj.getLabelRasidDate());
        imageViewProjectImageDetailZoom=(ImageView)view.findViewById(R.id.imageView_ProjectImageDetail);
        llEditProjectFromDetail.setOnClickListener(this);
        Bundle bundle = getArguments();
        if (bundle != null) {
            projectInfo = (Project) bundle.getSerializable(PROJECT_DETAIL);
            showProjectDetail(projectInfo);
            Log.d("data","project id"+projectInfo.getProjectId());
        }

        //showProgressDialog();
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }

        layoutManager = new LinearLayoutManager(getActivity());
        issueListRecycler.setLayoutManager(layoutManager);

        issueListRecycler.addOnScrollListener(new RecyclerView.OnScrollListener(){
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy){
                if (dy > 0)
                    fabAddNewIssue.hide();
                else if (dy < 0)
                    fabAddNewIssue.show();
            }
        });

        initAdapter();

    }

    private void showProjectDetail(Project projectInfo) {

        int count= LocalDatabase.getInstance().getIssueCount(projectInfo.getProjectId());

        if(!(count ==0)){
            textViewTotalIssue.setText(String.valueOf(count));
        }else{
            textViewTotalIssue.setText("0");

        }

        String projectCreationDateFormet= Util.getDateWithFormat(obj.getLabelDateFormat(),projectInfo.getDate());

        textViewProjectDateVal.setText(projectCreationDateFormet);
        textViewProjectNameVal.setText(projectInfo.getProjectName());
        //textViewProjectDateVal.setText(projectInfo.getDate());
        textViewProjectId.setText(projectInfo.getProjectSiteId());

        textViewProjectDisVal.setText(projectInfo.getProjectDis());
        textViewProjectLocationVal.setText(projectInfo.getProjectLocation());

        String path=projectInfo.getProjectImagePath()+"/"+projectInfo.getProjectImageName();
        Log.d("data","image path "+path);

        Bitmap bitmap=getImageFileFromSDCard(path);
        if(!(bitmap ==null)){
            imageViewProjectImageDetailZoom.setImageBitmap(bitmap);
        }else{
            imageViewProjectImageDetailZoom.setImageResource(R.drawable.no_image);
        }
    }

    private Bitmap getImageFileFromSDCard(String filename) {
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

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Log.d("data","onPrepareOptionsMenu project detail");
        Util.hideSoftKeyBoard(getActivity());
        obj=new GeneralCustomization();
        obj= Util.getIssueLable(getActivity());
        textViewLabelTotalIssue.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelTotalIssue.setSingleLine(true);
        textViewLabelTotalIssue.setText(getString(R.string.total)+" "+obj.getLabelIssueLabelPlural());
    }
    private void initAdapter() {
        getIssueInfoListFromDB();
    }



    private void showContextMenu(final Issue issueInfo, LinearLayout llConextMenu, final int position) {
        int[] location = new int[2];
        llConextMenu.getLocationOnScreen(location);
        //Initialize the Point with x, and y positions
        p = new Point();
        p.x = location[0];
        p.y = location[1];

        if(popup==null){
            showPopup(getActivity(),p,issueInfo,position);
        }else{
            showPopup(getActivity(),p,issueInfo,position);
        }
    }


    private void showPopup(FragmentActivity context, Point p, final Issue issueInfo, final int position) {
        int popupWidth = 430;
        //int popupHeight = 390;
        LinearLayout llPopUp1,llPopUp2,llPopUp3,llPopUp4;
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
       // popup.setHeight(popupHeight);
        //popup.setFocusable(true);
        popup.setOutsideTouchable(true);
        // Some offset to align the popup a bit to the right, and a bit down, relative to button's position.
        int OFFSET_X = 30;
        int OFFSET_Y = 30;

        // Clear the default translucent background
        popup.setBackgroundDrawable(new BitmapDrawable());

        // Displaying the popup at the specified location, + offsets.
        popup.showAtLocation(layout, Gravity.NO_GRAVITY, p.x + OFFSET_X, p.y + OFFSET_Y);
        llPopUp1=(LinearLayout)layout.findViewById(R.id.llOnePopup);
        llPopUp2=(LinearLayout)layout.findViewById(R.id.llTwoPopup);
        llPopUp3=(LinearLayout)layout.findViewById(R.id.llThreePopup);
        llPopUp4 = (LinearLayout) layout.findViewById(R.id.llFourPopup);


        llPopUp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo.getIssueId());
                editProject.setArguments(bundle);
                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                        editProject, Constant.TAG_EDIT_ISSUE);



            }
        });
        llPopUp2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showConfirmDialog(issueInfo,position);
                popup.dismiss();
            }
        });

        llPopUp3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final Intent emailIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
                emailIntent.setType("text/plain");
                /*emailIntent.putExtra(android.content.Intent.EXTRA_EMAIL,
                        new String[]{"android.test@gmail.com"});*/
                /*emailIntent.putExtra(android.content.Intent.EXTRA_CC,
                        new String[]{emailCC});*/
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "");
                String issueCreateDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),issueInfo.getIssueDateRaised());
                String issueDueDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),issueInfo.getIssueDateFix());


                emailIntent.putExtra(Intent.EXTRA_TEXT, "Title - "+issueInfo.getIssueTitle()+"\n"+obj.getLabelRasidDate()+" - "+issueCreateDate+"\n"+obj.getLabelDueDate()+" - "+issueDueDate+"\n"+obj.getLabelAssignTo()+" - "+issueInfo.getIssueAssignTo()+"\nStatus - "+issueInfo.getIssueStatus()+"\nDescription - "+issueInfo.getIssueDes());
                //has to be an ArrayList
                List<String> filePaths = new ArrayList<>();
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathOne()))
                    filePaths.add(issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName());
                if (!TextUtils.isEmpty(issueInfo.getIssueImagePathTwo()))
                    filePaths.add(issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName());
                ArrayList<Uri> uris = new ArrayList<Uri>();
                //convert from paths to Android friendly Parcelable Uri's
                for (int i = 0; i < filePaths.size(); i++){
                    String file = filePaths.get(i);
                    // copy internal file to the external storage of the device
//                    String dstPath = Environment.getExternalStorageDirectory() + "/Site_Inspection/";
                    String dstPath = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Site_Inspection/";
                    File fileIn = new File(file);
                    File dscFile = new File(dstPath);
                    try {
                        File expFile = exportFile(fileIn, dscFile, i);
                        //File fileIn = new File(file);
                        //Uri u = Uri.fromFile(expFile);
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
                Log.d("data", "doInBackground");
                Issue issueObj=new Issue();
                issueObj.setIssueTitle(copyIssueInfo.getIssueTitle()+" Copy");
                issueObj.setIssueAssignTo(copyIssueInfo.getIssueAssignTo());
                issueObj.setIssueStatus(copyIssueInfo.getIssueStatus());
                issueObj.setIssueCategory(copyIssueInfo.getIssueCategory());
                issueObj.setIssueDateRaised(copyIssueInfo.getIssueDateRaised());
                issueObj.setIssueDateFix(copyIssueInfo.getIssueDateFix());
                issueObj.setIssueDes(copyIssueInfo.getIssueDes());
                issueObj.setProjectId(copyIssueInfo.getProjectId());
                issueObj.setProjectName(copyIssueInfo.getProjectName());
                issueObj.setIssueReference(copyIssueInfo.getIssueReference()); //add by megha


                if(copyIssueInfo.getIssueImageOneName() != null){
                    if(copyIssueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne")){
                        issueObj.setIssueImageOneName("issueImageOne");
                        Log.d("data", "copy image1= "+copyIssueInfo.getIssueImageOneName());

                    }else{
                        Log.d("data", "copy image1= "+copyIssueInfo.getIssueImageOneName());
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                        String timeStamp = dateFormat.format(new Date());
                        String imageFileNameOne = "picture_" + timeStamp + ".jpg";
                        issueObj.setIssueImageOneName(imageFileNameOne);

                        String imageStorePathOne=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileNameOne);
                        Log.d("data","imageStorePath"+imageStorePathOne);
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
                        Log.d("data", "copy image2= "+copyIssueInfo.getIssueImageTwoName());

                    }else{
                        Log.d("data", "copy image2= "+copyIssueInfo.getIssueImageTwoName());
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                        String timeStamp = dateFormat.format(new Date());
                        String imageFileNameTwo = "picture_" + timeStamp + ".jpg";
                        issueObj.setIssueImageTwoName(imageFileNameTwo);

                        String imageStorePathTwo=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileNameTwo);
                        Log.d("data","imageStorePath"+imageStorePathTwo);
                        issueObj.setIssueImagePathTwo(imageStorePathTwo);
                        File sourceFilePathTwo = new File(copyIssueInfo.getIssueImagePathTwo(),copyIssueInfo.getIssueImageTwoName());
                        File destFilePathTwo = new File(imageStorePathTwo,imageFileNameTwo);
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
            dismissProgressDialog();
            Log.d("data", "onPostExecute");
            try{
                getIssueInfoListFromDB();
                updateProjectListIssueCount();
                updateProjectIssueList();
                textViewTotalIssue.setText(String.valueOf(issueInfoList.size()));

            }catch (Exception e){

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




    private File exportFile(File src, File dst, int i) throws IOException {

        //if folder does not exist
        if (!dst.exists()) {
            if (!dst.mkdir()) {
                return null;
            }
        }

        File expFile = new File(dst.getPath() + File.separator + "IMG_"+i+".jpg");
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
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        builder.setMessage(getString(R.string.confirm_delete_msg)+" "+issueInfo.getIssueTitle()+"?");
        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try{
                            // positive button logic
                            getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            LocalDatabase.getInstance().deleteIssueInfo(issueInfo.getIssueId());
                            dialog.dismiss();
                            issueInfoList.remove(position);
                            issueListAdapter.notifyDataSetChanged();
                            textViewTotalIssue.setText(String.valueOf(issueInfoList.size()));
                            updateProjectListIssueCount();
                            updateProjectIssueList();

                            //update in new build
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

                        }catch (Exception e){

                        }
                    }
                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // negative button logic
                        dialog.dismiss();
                        // Util.hideKeyBoard(getActivity());
                    }
                });

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();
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

    private void updateProjectIssueList() {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for(int i=0;i<fragments.size() - 1;i++){
                Fragment frag = fragments.get(i);
                if(frag != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if(frag instanceof FragmentIssue) {
                        // do something
                        ((FragmentIssue) frag).getIssueInfoListFromDatabase();
                        break;
                    }

                }
            }
        }

    }

    private void updateProjectListIssueCount() {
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


    public void getIssueInfoListFromDB() {
            new IssueInfoListTask().execute();
    }


    @Override
    public void onResume(){
        super.onResume();


    }
    private void getProjectListFromDatabase() {

        //new ProjectInfoListTask().execute();
    }

    @Override
    public void onDestroyView() {
        // TODO Auto-generated method stub
        // Toast.makeText(getActivity(), "FRAGMENT: onDestroyView", Toast.LENGTH_SHORT).show();
        super.onDestroyView();
    }

    @Override
    public void onClick(View view) {
        if(view==fabAddNewIssue){
            Util.hideKeyBoard(getActivity());
                AddNewIssueFragment addNewIssue = new AddNewIssueFragment();
                Bundle bundle = new Bundle();
                bundle.putString("from","ProjectDetailFragment");
                bundle.putSerializable(AddNewIssueFragment.ADD_NEW_ISSUE, projectInfo);
                addNewIssue.setArguments(bundle);
                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                        addNewIssue, Constant.TAG_ADD_NEW_ISSUE);
        }
        if(view==llBackProjectDetail){
            Util.hideKeyBoard(getActivity());
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }

        if(view==llZoomImage1) {
            FragmentTransaction ft = getFragmentManager().beginTransaction();
            //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
            DFragment frag = new DFragment();
            frag.show(ft, "txn_tag");

          // showZoomImage();
        }

        if(view==llEditProjectFromDetail){
            Util.hideKeyBoard(getActivity());
            FragmentManager manager = getActivity().getSupportFragmentManager();
            FragmentTransaction trans = manager.beginTransaction();
            trans.remove(this);
            trans.commit();
            manager.popBackStack();
            EditProjectFragment editProject = new EditProjectFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable(EditProjectFragment.EDIT_PROJECT, projectInfo);
            editProject.setArguments(bundle);
            Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                    editProject, Constant.TAG_EDIT_PROJECT);
        }
    }

    private void showZoomImage() {
        final Dialog dialog = new Dialog(getActivity());
        dialog.setContentView(R.layout.zoom_image);
        dialog.setTitle("Title...");
        ImageView imageViewZoom=(ImageView)dialog.findViewById(R.id.imageView_Zoom);
        LinearLayout  llRemoveDialog=(LinearLayout)dialog.findViewById(R.id.ll_RemoveDialog);
        Bitmap bitmap = ((BitmapDrawable)imageViewProjectImageDetailZoom.getDrawable()).getBitmap();
        imageViewZoom.setImageBitmap(bitmap);

        llRemoveDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                //  Util.hideSoftKeyBoard(getActivity(),v);
           }
        });
       dialog.show();
    }

    @SuppressLint("ValidFragment")
    static public class DFragment extends DialogFragment {
        ImageView imageViewZoom;
        LinearLayout llRemoveDialog;


        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {
            View rootView = inflater.inflate(R.layout.zoom_image, container,
                    false);
            getDialog().setTitle(getString(R.string.title_dialog_fragment_tutorial));


            // Do something else

            imageViewZoom=(ImageView)rootView.findViewById(R.id.imageView_Zoom);
            llRemoveDialog=(LinearLayout)rootView.findViewById(R.id.ll_RemoveDialog);
                Bitmap bitmap = ((BitmapDrawable)imageViewProjectImageDetailZoom.getDrawable()).getBitmap();
                imageViewZoom.setImageBitmap(bitmap);
                llRemoveDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });
            return rootView;
        }
    }


   public void notifyFr(String txt) {
        Log.d("data","call fragment notity");
        getIssueInfoListFromDB();
    }

    private class IssueInfoListTask extends AsyncTask<Void, Void, List<Issue>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected List<Issue> doInBackground(Void... voids) {
            issueInfoList= LocalDatabase.getInstance().getIssue(projectInfo.getProjectId());
            return issueInfoList;
        }

        protected void onPostExecute(List<Issue> issueInfoList) {
            Log.d("data",""+issueInfoList.size());
            super.onPostExecute(issueInfoList);
            issueInfoList.add(0,null);
            if(issueInfoList!=null && !issueInfoList.isEmpty()){
                issueListRecycler.setVisibility(View.VISIBLE);
                rlEmpty.setVisibility(View.GONE);

                issueListAdapter = new IssueListAdapter(getActivity(),projectInfo);
                SwipeAndDragHelper swipeAndDragHelper = new SwipeAndDragHelper(issueListAdapter);
                ItemTouchHelper touchHelper = new ItemTouchHelper(swipeAndDragHelper);
                issueListAdapter.setTouchHelper(touchHelper);
                issueListAdapter.setIssueInfoList(issueInfoList, obj);
                issueListRecycler.setAdapter(issueListAdapter);
                touchHelper.attachToRecyclerView(issueListRecycler);
               /* issueListAdapter.setIssueInfoList(issueInfoList, obj);
                issueListAdapter.notifyDataSetChanged();*/

                issueListAdapter.setListener(new IssueListAdapter.IssueListListener() {
                    @Override
                    public void issueEditDelete(Issue issueInfo, LinearLayout llContextMenu, int position) {
                       // showContextMenu(issueInfo,llContextMenu,position);
                        showdialog(issueInfo, llContextMenu, position);
                    }

                    @Override
                    public void issueDetail(Issue issue) {

                        Log.d("data","click");
                        IssueDetailFragment issueDetail = new IssueDetailFragment();
                        Bundle bundle = new Bundle();
                        bundle.putSerializable(IssueDetailFragment.ISSUE_DETAIL, issue);
                        bundle.putString("from","project_detail");
                        issueDetail.setArguments(bundle);
                        Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                                issueDetail, Constant.TAG_ISSUE_DETAIL);
                    }

                    @Override
                    public void zoomProjectImage(ImageView imageViewProjectImageDetail) {
                        FragmentTransaction ft = getFragmentManager().beginTransaction();
                        imageViewProjectImageDetailZoom=imageViewProjectImageDetail;
                        DFragment frag = new DFragment();
                        frag.show(ft, "txn_tag");

                    }
                });

            }/*else{
                 rlEmpty.setVisibility(View.VISIBLE);
                 issueListRecycler.setVisibility(View.GONE);
                 text_empty.setText("There are no "+obj.getLabelIssueLabelPlural()+" added yet to this project. Please Tap on “+” button to add new "+obj.getLabelIssueLabel()+".");
            }*/
            textViewTotalIssue.setText(String.valueOf(issueInfoList.size()));
            dismissProgressDialog();
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }


        }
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

                    Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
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
                        // copy internal file to the external storage of the device
//                        String dstPath = Environment.getExternalStorageDirectory() + "/Audit_Assistant/";
                        String dstPath = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString() + "/Audit_Assistant/";
                        File fileIn = new File(file);
                        File dscFile = new File(dstPath);
                        try {
                            File expFile = exportFile(fileIn, dscFile, i);
                            //File fileIn = new File(file);
                            //Uri u = Uri.fromFile(expFile);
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
                            Toast.makeText(getActivity(), getContext().getString(R.string.device_have_no_application_to_open_this_file__please_download_from_playstore_), Toast.LENGTH_SHORT).show();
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

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.activity = (Activity)context;
        this.context = context;
    }

}
