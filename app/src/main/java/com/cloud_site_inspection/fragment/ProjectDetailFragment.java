package com.cloud_site_inspection.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.adapter.IssueListAdapter;
import com.cloud_site_inspection.api.CustomerDetailAPI;
import com.cloud_site_inspection.api.RetrofitUtil;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Issue;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.model.request.DeleteSnagRequest;
import com.cloud_site_inspection.model.response.DeleteSnagReponse;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.SwipeAndDragHelper;
import com.cloud_site_inspection.util.Util;
import com.google.android.material.floatingactionbutton.FloatingActionButton;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

import static com.cloud_site_inspection.util.Util.deleteOldImageFile;
import static com.cloud_site_inspection.util.Util.getImageName;
import static com.cloud_site_inspection.util.Util.storeImage;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ProjectDetailFragment extends BaseFragment implements View.OnClickListener {
    public static String PROJECT_DETAIL = "project_detail";
    static ImageView sImageViewProjectImageDetailZoom;
    static String sImgUrl;
    private static String TAG = ProjectDetailFragment.class.getSimpleName();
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
    LinearLayout llEditProjectFromDetail;
    LinearLayoutManager layoutManager;
    IssueListAdapter issueListAdapter;
    @BindView(R.id.llZoomImage1)
    LinearLayout llZoomImage1;
    @BindView(R.id.fab_AddNewIssue)
    FloatingActionButton fabAddNewIssue;
    ProgressBar progressBar;
    Project projectInfo;
    View view;
    GeneralCustomization mGeneralCustomization;
    Issue copyIssueInfo;
    private List<Issue> issueInfoList;
    private AlertDialog alert;
    private Activity mActivity;
    private Context mContext;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mActivity = (Activity) context;
        mContext = context;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);

        if (container != null) {
            view = LayoutInflater.from(container.getContext())
                    .inflate(R.layout.project_detail, container, false);
        }
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(), view);

        mGeneralCustomization = new GeneralCustomization();
        mGeneralCustomization = Util.getIssueLable(requireActivity());
        progressBar = view.findViewById(R.id.progress_bar);

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        fabAddNewIssue = view.findViewById(R.id.fab_AddNewIssue);
        fabAddNewIssue.setOnClickListener(this);
        llBackProjectDetail.setOnClickListener(this);
        llZoomImage1.setOnClickListener(this);
        sImageViewProjectImageDetailZoom = view.findViewById(R.id.imageView_ProjectImageDetail);
        llEditProjectFromDetail.setOnClickListener(this);

        Bundle bundle = getArguments();
        if (bundle != null) {
            projectInfo = (Project) bundle.getSerializable(PROJECT_DETAIL);
            if (projectInfo != null) {
                showProjectDetail(projectInfo);
                sImgUrl = projectInfo.getProjectImagePath();
            }
        }

        //showProgressDialog();
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }

        layoutManager = new LinearLayoutManager(requireActivity());
        issueListRecycler.setLayoutManager(layoutManager);

        issueListRecycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0)
                    fabAddNewIssue.hide();
                else if (dy < 0)
                    fabAddNewIssue.show();
            }
        });
        initAdapter();
    }


    private void showProjectDetail(Project projectInfo) {
        List<Project> pro = LocalDatabase.getInstance().getProjectById(projectInfo.getProjectId());

        if (!pro.isEmpty() && pro.get(0).getTotalSnags() != null) {
            textViewTotalIssue.setText(pro.get(0).getTotalSnags());
        } else {
            textViewTotalIssue.setText("0");
        }

        //  String projectCreationDateFormat = Util.getDateWithFormat(obj.getLabelDateFormat(), projectInfo.getDate());
        String[] parts = projectInfo.getDate().split("-");
        String yyyy = parts[0];
        String mm = parts[1];
        String dd = parts[2]; //2020/02/12
        //String Date = dd + "-" + mm + "-" + yyyy;
        String Date = yyyy + "-" + mm + "-" +dd;
        String projectCreationDateFormat = Util.getDateWithFormat(mGeneralCustomization.getLabelDateFormat(), Date);

        textViewProjectDateVal.setText(projectCreationDateFormat);

        textViewProjectNameVal.setText(projectInfo.getProjectName());
        //textViewProjectDateVal.setText(projectInfo.getDate());
        textViewProjectId.setText(projectInfo.getProjectSiteId());

        textViewProjectDisVal.setText(projectInfo.getProjectDis());
        textViewProjectLocationVal.setText(projectInfo.getProjectLocation());

        //String path = projectInfo.getProjectImagePath() + "/" + projectInfo.getProjectImageName();

        if (projectInfo.getProjectImagePath() != null) {
            if (projectInfo.getProjectImagePath().length() > 4) {
                String str = projectInfo.getProjectImagePath().substring(0, 4);
                if (str.equals("http")) {
                    Glide.with(mContext)
                            .load(projectInfo.getProjectImagePath())
                            .placeholder(R.drawable.no_image)
                            .into(sImageViewProjectImageDetailZoom);
                } else {
                    final String pathFetch = projectInfo.getProjectImagePath() + "/" + projectInfo.getProjectImageName();
                    Bitmap bitmap = Util.getImageFileFromSDCard(pathFetch);
                    sImageViewProjectImageDetailZoom.setImageBitmap(bitmap);
                }
            }
        }
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Util.hideSoftKeyBoard(requireActivity());
        mGeneralCustomization = new GeneralCustomization();
        mGeneralCustomization = Util.getIssueLable(requireActivity());
        textViewLabelTotalIssue.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelTotalIssue.setSingleLine(true);
        String totalIssues = "Total " + mGeneralCustomization.getLabelIssueLabelPlural();
        textViewLabelTotalIssue.setText(totalIssues);
    }

    private void initAdapter() {
        getIssueInfoListFromDB();
    }

    private void copyIssue() {
        new CopyIssueInfoTask().execute("copy_issue");
    }

    private void copyImage(File sourceFile, File destFile) throws IOException {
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

    private void showConfirmDialog(final Issue issueInfo, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity(), R.style.MyDialogTheme);
        builder.setTitle(getString(R.string.dialog_title));
        builder.setMessage(getString(R.string.confirm_delete_msg) + " " + issueInfo.getIssueTitle() + "?");
        String positiveText = getString(R.string.yes);
        builder.setPositiveButton(positiveText,
                (dialog, which) -> {
                    try {
                        if (issueInfo.getIssueItemId() != null) {
                            deleteSnagApi(issueInfo.getProjectId(), issueInfo.getIssueItemId(), issueInfo,position);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

        String negativeText = getString(R.string.no);
        builder.setNegativeButton(negativeText,
                (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        // display dialog
        dialog.show();
    }

    private void updateProjectIssueList() {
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
    }

    private void updateProjectListIssueCount() {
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

    public void getIssueInfoListFromDB() {
        new IssueInfoListTask().execute();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onClick(View view) {
        if (view == fabAddNewIssue) {
            AddNewIssueFragment.bitmapOne = null;
            AddNewIssueFragment.bitmapTwo = null;
            AddNewIssueFragment.bitmapThree = null;
            AddNewIssueFragment.bitmapFour = null;
            AddNewIssueFragment.bitmapFive = null;

            AddNewIssueFragment.issueImageOneName = "issueImageOne";
            AddNewIssueFragment.issueImageTwoName = "issueImageTwo";
            AddNewIssueFragment.issueImageThreeName = "issueImageThree";
            AddNewIssueFragment.issueImageFourName = "issueImageFour";
            AddNewIssueFragment.issueImageFiveName = "issueImageFive";

            Util.hideKeyBoard(requireActivity());
            AddNewIssueFragment addNewIssue = new AddNewIssueFragment();
            Bundle bundle = new Bundle();
            bundle.putString("from", "ProjectDetailFragment");
            bundle.putSerializable(AddNewIssueFragment.ADD_NEW_ISSUE, projectInfo);
            addNewIssue.setArguments(bundle);
            Util.addFragmentScreenWithBackState(
                    requireActivity().getSupportFragmentManager(),
                    R.id.root_fragment_project_list,
                    addNewIssue,
                    Constant.TAG_ADD_NEW_ISSUE);
        } else if (view == llBackProjectDetail) {
            Util.hideKeyBoard(requireActivity());
            if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                requireActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        } else if (view == llZoomImage1) {
            if (getFragmentManager() != null) {
                FragmentTransaction ft = getFragmentManager().beginTransaction();
                //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                DFragment frag = new DFragment();
                frag.show(ft, "txn_tag");
            }
            // showZoomImage();
        } else if (view == llEditProjectFromDetail) {
            Util.hideKeyBoard(requireActivity());
            FragmentManager manager = requireActivity().getSupportFragmentManager();
            FragmentTransaction trans = manager.beginTransaction();
            trans.remove(this);
            trans.commit();
            manager.popBackStack();
            EditProjectFragment editProject = new EditProjectFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable(EditProjectFragment.EDIT_PROJECT, projectInfo);
            editProject.setArguments(bundle);
            Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                    editProject, Constant.TAG_EDIT_PROJECT);
        }
    }

    public void notifyFr() {
        LogUtil.printLog(TAG, "call fragment notify");
        getIssueInfoListFromDB();
    }

    private void showDialog(final Issue issueInfo, final int position) {
        copyIssueInfo = issueInfo;
        LinearLayout llEdit, llDelete, llShare, llCopy, removeDialog;
        AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
        LinearLayout viewGroup = mActivity.findViewById(R.id.popup);
        LayoutInflater layoutInflater = (LayoutInflater) mActivity
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout;
        if (layoutInflater != null) {
            layout = layoutInflater.inflate(R.layout.custom_popup_menu2, viewGroup);
            builder.setView(layout);
            llEdit = layout.findViewById(R.id.llOnePopup);
            llDelete = layout.findViewById(R.id.llTwoPopup);
            llShare = layout.findViewById(R.id.llThreePopup);
            llCopy = layout.findViewById(R.id.llFourPopup);
            removeDialog = layout.findViewById(R.id.removediaolg);

            llEdit.setOnClickListener(view -> {
                alert.dismiss();
                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);
                Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                        editProject, Constant.TAG_EDIT_ISSUE);
            });

            llDelete.setOnClickListener(view -> {
                showConfirmDialog(issueInfo, position);
                alert.dismiss();
            });

            llShare.setOnClickListener(view -> {
                alert.dismiss();

                final Intent emailIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
                emailIntent.setType("text/plain");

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
                        Uri uri = Uri.fromFile(expFile);
                        //Uri u = FileProvider.getUriForFile(requireActivity(), requireActivity().getApplicationContext().getPackageName() + ".provider", fileIn);
                        uris.add(uri);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                emailIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
                startActivityForResult(Intent.createChooser(emailIntent, "Send mail..."), 007);
            });

            llCopy.setOnClickListener(view -> {
                alert.dismiss();
                copyIssue();
            });

            removeDialog.setOnClickListener(view -> alert.dismiss());
        }

        //Creating dialog box
        alert = builder.create();
        alert.show();
    }

    @SuppressLint("ValidFragment")
    static public class DFragment extends DialogFragment {
        ImageView imageViewZoom;
        LinearLayout llRemoveDialog;

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {
            View rootView = inflater.inflate(R.layout.zoom_image, container, false);
            getDialog().setTitle("DialogFragment Tutorial");

            // Do something else
            imageViewZoom = rootView.findViewById(R.id.imageView_Zoom);
            llRemoveDialog = rootView.findViewById(R.id.ll_RemoveDialog);

            if (sImgUrl.contains("http")) {
                Glide.with(requireActivity())
                        .load(sImgUrl)
                        .into(imageViewZoom);
            } else {
                Bitmap bitmap = ((BitmapDrawable) sImageViewProjectImageDetailZoom.getDrawable()).getBitmap();
                imageViewZoom.setImageBitmap(bitmap);
            }

            llRemoveDialog.setOnClickListener(v -> dismiss());
            return rootView;
        }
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
                getIssueInfoListFromDB();
                updateProjectListIssueCount();
                updateProjectIssueList();
                textViewTotalIssue.setText(String.valueOf(issueInfoList.size()));

            } catch (Exception e) {
                e.printStackTrace();
            }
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
            if (projectInfo.getNewProjectId() != null) {
                List<Project> pList = LocalDatabase.getInstance().getProjectById(projectInfo.getProjectId());
                if (!pList.isEmpty()) {
                    issueInfoList = LocalDatabase.getInstance().getIssue(Integer.parseInt(pList.get(0).getNewProjectId()));
                }
            } else {
                issueInfoList = LocalDatabase.getInstance().getIssue(projectInfo.getProjectId());
            }
            return issueInfoList;
        }

/*
        protected void onPostExecute(List<Issue> issueInfoList) {
            super.onPostExecute(issueInfoList);
            issueInfoList.add(0, null);
            if (!issueInfoList.isEmpty()) {
                issueListRecycler.setVisibility(View.VISIBLE);
                rlEmpty.setVisibility(View.GONE);

                issueListAdapter = new IssueListAdapter(requireActivity(), projectInfo);
                SwipeAndDragHelper swipeAndDragHelper = new SwipeAndDragHelper(issueListAdapter);
                ItemTouchHelper touchHelper = new ItemTouchHelper(swipeAndDragHelper);
                issueListAdapter.setTouchHelper(touchHelper);
                issueListAdapter.setIssueInfoList(issueInfoList, mGeneralCustomization);
                issueListRecycler.setAdapter(issueListAdapter);
                touchHelper.attachToRecyclerView(issueListRecycler);

                issueListAdapter.setListener(new IssueListAdapter.IssueListListener() {
                    @Override
                    public void issueEditDelete(Issue issueInfo, int position) {
                        showDialog(issueInfo, position);
                    }

                    @Override
                    public void issueDetail(Issue issue) {
                        IssueDetailFragment issueDetail = new IssueDetailFragment();
                        Bundle bundle = new Bundle();
                        bundle.putSerializable(IssueDetailFragment.ISSUE_DETAIL, issue);
                        bundle.putString("from", "project_detail");
                        issueDetail.setArguments(bundle);
                        Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                                issueDetail, Constant.TAG_ISSUE_DETAIL);
                    }

                    @Override
                    public void zoomProjectImage(ImageView imageViewProjectImageDetail) {
                        if (getFragmentManager() != null) {
                            FragmentTransaction ft = getFragmentManager().beginTransaction();
                            sImageViewProjectImageDetailZoom = imageViewProjectImageDetail;
                            DFragment frag = new DFragment();
                            frag.show(ft, "txn_tag");
                        }
                    }
                });
            }
            textViewTotalIssue.setText(String.valueOf(issueInfoList.size()));
            dismissProgressDialog();
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
        }
*/
@Override
protected void onPostExecute(List<Issue> issueInfoList) {
    super.onPostExecute(issueInfoList);

    if (issueInfoList == null) {
        issueInfoList = new ArrayList<>();
    }

    issueInfoList.add(0, null);

    if (!issueInfoList.isEmpty()) {
        issueListRecycler.setVisibility(View.VISIBLE);
        rlEmpty.setVisibility(View.GONE);

        issueListAdapter = new IssueListAdapter(requireActivity(), projectInfo);
        SwipeAndDragHelper swipeAndDragHelper = new SwipeAndDragHelper(issueListAdapter);
        ItemTouchHelper touchHelper = new ItemTouchHelper(swipeAndDragHelper);
        issueListAdapter.setTouchHelper(touchHelper);
        issueListAdapter.setIssueInfoList(issueInfoList, mGeneralCustomization);
        issueListRecycler.setAdapter(issueListAdapter);
        touchHelper.attachToRecyclerView(issueListRecycler);

        issueListAdapter.setListener(new IssueListAdapter.IssueListListener() {
            @Override
            public void issueEditDelete(Issue issueInfo, int position) {
                showDialog(issueInfo, position);
            }

            @Override
            public void issueDetail(Issue issue) {
                IssueDetailFragment issueDetail = new IssueDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(IssueDetailFragment.ISSUE_DETAIL, issue);
                bundle.putString("from", "project_detail");
                issueDetail.setArguments(bundle);
                Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(),
                        R.id.root_fragment_project_list, issueDetail, Constant.TAG_ISSUE_DETAIL);
            }

            @Override
            public void zoomProjectImage(ImageView imageViewProjectImageDetail) {
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    sImageViewProjectImageDetailZoom = imageViewProjectImageDetail;
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            }
        });
    }

    textViewTotalIssue.setText(String.valueOf(issueInfoList.size()));
    dismissProgressDialog();

    if (progressBar != null) {
        progressBar.setVisibility(View.GONE);
    }
}

    }

    private void deleteSnagApi(int projectId, String issueId, Issue issueInfo, int position) {
        final DeleteSnagRequest mProject = new DeleteSnagRequest();
        mProject.setItemId(Integer.parseInt(issueId));
        mProject.setProjectId(projectId);
        showProgressDialog();
        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<DeleteSnagReponse> call = customerDetailAPI.deleteSnagOnServer(mProject);
        call.enqueue(new Callback<DeleteSnagReponse>() {
            @Override
            public void onResponse(@NonNull Call<DeleteSnagReponse> call, @NonNull retrofit2.Response<DeleteSnagReponse> response) {
                try {
                    dismissProgressDialog();
                    //dismissProgressDialog();
                    if (response.body() != null) {
                        DeleteSnagReponse addRecordResponse = response.body();
                        // Toast.makeText(getContext(),statusAddRec, Toast.LENGTH_SHORT).show();
                        if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            // positive button logic
                            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            LocalDatabase.getInstance().deleteIssueInfo(issueInfo.getIssueId());
//                            List<Issue> mIssueInfoList = LocalDatabase.getInstance().getAllIssue();
//                            issueListAdapter.setNewList(mIssueInfoList);

                            issueListAdapter.notifyDataSetChanged();
                            issueInfoList.remove(position);
                            textViewTotalIssue.setText(String.valueOf(issueInfoList.size()));
                            updateProjectListIssueCount();
                            updateProjectIssueList();

                            //update in new build
                            try {
                                // delete issue image one
                                deleteOldImageFile(issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName());

                                // delete issue image Two
                                deleteOldImageFile(issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName());

                                // delete issue image Three
                                deleteOldImageFile(issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName());

                                // delete issue image Four
                                deleteOldImageFile(issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName());

                                // delete issue image Five
                                deleteOldImageFile(issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName());
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            LogUtil.printLog("delete fail", "delete fail" + response.body());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<DeleteSnagReponse> call, @NonNull Throwable t) {
                 dismissProgressDialog();
                Toast.makeText(getContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}