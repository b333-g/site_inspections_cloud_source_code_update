package com.construction_site_inspection.fragment;


import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.PopupMenu;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.construction_site_inspection.R;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.util.Util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

import butterknife.BindView;
import butterknife.ButterKnife;

public class IssueDetailFragment extends BaseFragment implements View.OnClickListener {

    public static String ISSUE_DETAIL = "issue_detail";

    static ImageView imageViewDtlIssueImageOne;
    static ImageView imageViewDtlIssueImageTwo;
    static ImageView imageViewDtlIssueImageThree;
    static ImageView imageViewDtlIssueImageFour;
    static ImageView imageViewDtlIssueImageFive;

    @BindView(R.id.textView_DtlIssueTitle)
    TextView textViewDtlIssueTitle;

    @BindView(R.id.textViewIssueDetailTitle)
    TextView textViewIssueDetailTitle;


    @BindView(R.id.textView_DtlIssueCreatDate)
    TextView textViewDtlIssueCreatDate;

    @BindView(R.id.textView_DtlIssueDueDate)
    TextView textViewDtlIssueDueDate;

    @BindView(R.id.textView_DtlIssueAssignTo)
    TextView textViewDtlIssueAssignTo;

    @BindView(R.id.textViewLabelIssueDtlCreateDate)
    TextView textViewLabelIssueDtlCreateDate;

    @BindView(R.id.textViewLabelIssueDtlDueDate)
    TextView textViewLabelIssueDtlDueDate;

    @BindView(R.id.textViewLabelIssueDtlAssignTo)
    TextView textViewLabelIssueDtlAssignTo;

    @BindView(R.id.textView_DtlIssueStatus)
    TextView textViewDtlIssueStatus;

    @BindView(R.id.textView_DtlIssueDes)
    TextView textView_DtlIssueDes;

    @BindView(R.id.ll_EditIssueFromDetail)
    LinearLayout llEditIssueFromDetail;

    @BindView(R.id.llZoomImage1)
    LinearLayout llZoomImage1;

    @BindView(R.id.llZoomImage2)
    LinearLayout llZoomImage2;

    @BindView(R.id.ll_IssueDtlImage1)
    LinearLayout llIssueDtlImage1;

    @BindView(R.id.ll_IssueDtlImage2)
    LinearLayout llIssueDtlImage2;

    @BindView(R.id.ll_IssueDtlImage3)
    LinearLayout llIssueDtlImage3;

    @BindView(R.id.ll_IssueDtlImage4)
    LinearLayout llIssueDtlImage4;

    @BindView(R.id.ll_IssueDtlImage5)
    LinearLayout llIssueDtlImage5;

    @BindView(R.id.ll_BackIssueDetail)
    LinearLayout llBackIssueDetail;

    //add by megha
    @BindView(R.id.textView_DtlIssueReference)
    TextView textViewDtlIssueReference;

    @BindView(R.id.textView_LabelIssueDtlReferenceNumber)
    TextView textViewLabelIssueDtlReferenceNumber;

    @BindView(R.id.ll_RefernceNo)
    LinearLayout llRefernceNo;

    @BindView(R.id.ll_ProjectName)
    LinearLayout llProjectName;

    @BindView(R.id.ll_Status)
    LinearLayout llStatus;

    public static float screen_width;


    private RelativeLayout layout;

    private Bitmap bmp;
    int id = 0;
    private int displayWidth;
    private int displayHeight;
    private float scaleWidth = 1;
    private float scaleHeight = 1;


    private Matrix matrix = new Matrix();

    private String fullScreenInd;

    LinearLayoutManager layoutManager;

    Issue issueInfo;
    View view;
    GeneralCustomization obj;
    static String clickOnImage = "";
    String from = "";


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Util.hideSoftKeyBoard(getActivity());


    }

    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.issue_detail, container, false);
        // Util.hideKeyBoard(getActivity());
        Util.hideSoftKeyBoard(getActivity(), view);
        ButterKnife.bind(this, view);
        obj = new GeneralCustomization();
        obj = Util.getIssueLable(getActivity());
        imageViewDtlIssueImageOne = (ImageView) view.findViewById(R.id.imageView_DtlIssueImageOne);
        imageViewDtlIssueImageOne.setOnClickListener(this);
        imageViewDtlIssueImageTwo = (ImageView) view.findViewById(R.id.imageView_DtlIssueImageTwo);
        imageViewDtlIssueImageTwo.setOnClickListener(this);
        imageViewDtlIssueImageThree = (ImageView) view.findViewById(R.id.imageView_DtlIssueImageThree);
        imageViewDtlIssueImageThree.setOnClickListener(this);
        imageViewDtlIssueImageFour = (ImageView) view.findViewById(R.id.imageView_DtlIssueImageFour);
        imageViewDtlIssueImageFour.setOnClickListener(this);
        imageViewDtlIssueImageFive = (ImageView) view.findViewById(R.id.imageView_DtlIssueImageFive);
        imageViewDtlIssueImageFive.setOnClickListener(this);
        llEditIssueFromDetail.setOnClickListener(this);
        llBackIssueDetail.setOnClickListener(this);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        // setting create date
        textViewLabelIssueDtlCreateDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlCreateDate.setSingleLine(true);
//        textViewLabelIssueDtlCreateDate.setText(obj.getLabelRasidDate());
        textViewLabelIssueDtlCreateDate.setText(getString(R.string.raised_date));

        // setting due date
        textViewLabelIssueDtlDueDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlDueDate.setSingleLine(true);
//        textViewLabelIssueDtlDueDate.setText(obj.getLabelDueDate());
        textViewLabelIssueDtlDueDate.setText(R.string.due_date);

        // setting assign to
        textViewLabelIssueDtlAssignTo.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlAssignTo.setSingleLine(true);
//        textViewLabelIssueDtlAssignTo.setText(obj.getLabelAssignTo());
        textViewLabelIssueDtlAssignTo.setText(getString(R.string.Assign_to));

//        textViewIssueDetailTitle.setText(obj.getLabelIssueLabel()+" Detail ");
        textViewIssueDetailTitle.setText(getString(R.string.snag) + " " + getString(R.string.detail));


        Bundle bundle = getArguments();
        if (bundle != null) {
            issueInfo = (Issue) bundle.getSerializable(ISSUE_DETAIL);
            from = (String) bundle.get("from");
            showIssueDetail(issueInfo);
            // Log.d("data","project id"+projectInfo.getProjectId());
        }
        //initAdapter();
    }

    private void showIssueDetail(Issue issueInfo) {
        //change date format
        String issueCreateDate = Util.getDateWithFormat(obj.getLabelDateFormat(), issueInfo.getIssueDateRaised());
        String issueDueDate = Util.getDateWithFormat(obj.getLabelDateFormat(), issueInfo.getIssueDateFix());
        textViewDtlIssueTitle.setText(issueInfo.getIssueTitle());
        textViewDtlIssueAssignTo.setText(issueInfo.getIssueAssignTo());
        textViewDtlIssueCreatDate.setText(issueCreateDate);
        textViewDtlIssueDueDate.setText(issueDueDate);
        textViewDtlIssueStatus.setText(issueInfo.getIssueStatus());

        // add by megha
        if (!issueInfo.getIssueReference().isEmpty() && issueInfo.getIssueReference() != null && !issueInfo.getIssueReference().equalsIgnoreCase("null")) {
            textViewDtlIssueReference.setText(issueInfo.getIssueReference());
        } else {
            llRefernceNo.setVisibility(View.GONE);
            ((LinearLayout.LayoutParams) llProjectName.getLayoutParams()).weight = 2.3f;
            ((LinearLayout.LayoutParams) llStatus.getLayoutParams()).weight = 0.7f;
        }

        if (!issueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
            llIssueDtlImage1.setVisibility(View.VISIBLE);
            String path = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
            Log.d("data", "image path 1 " + path);
            Bitmap bitmapOne = getImageFileFromSDCard(path);
            imageViewDtlIssueImageOne.setImageBitmap(bitmapOne);

        } else {

            llIssueDtlImage1.setVisibility(View.GONE);
            //imageViewDtlIssueImageOne.setImageResource(R.drawable.no_image);
        }

        //chnages made by vikash


        if (!issueInfo.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
            llIssueDtlImage2.setVisibility(View.VISIBLE);
            String path = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
            Log.d("data", "image path 2 " + path);
            Bitmap bitmapTwo = getImageFileFromSDCard(path);
            imageViewDtlIssueImageTwo.setImageBitmap(bitmapTwo);
        } else {
            llIssueDtlImage2.setVisibility(View.GONE);

            //imageViewDtlIssueImageTwo.setImageResource(R.drawable.no_image);
        }

        if (issueInfo.getIssueImageThreeName() != null) {
            if (!issueInfo.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                llIssueDtlImage3.setVisibility(View.VISIBLE);
                String path = issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName();
                Log.d("data", "image path 2 " + path);
                Bitmap bitmapThree = getImageFileFromSDCard(path);
                imageViewDtlIssueImageThree.setImageBitmap(bitmapThree);
            } else {
                llIssueDtlImage3.setVisibility(View.GONE);

                //imageViewDtlIssueImageTwo.setImageResource(R.drawable.no_image);
            }
        } else {
            llIssueDtlImage3.setVisibility(View.GONE);
        }


        if (issueInfo.getIssueImageFourName() != null) {
            if (!issueInfo.getIssueImageFourName().equalsIgnoreCase("issueImageFour")) {
                llIssueDtlImage4.setVisibility(View.VISIBLE);
                String path = issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName();
                Log.d("data", "image path 2 " + path);
                Bitmap bitmapFour = getImageFileFromSDCard(path);
                imageViewDtlIssueImageFour.setImageBitmap(bitmapFour);
            } else {
                llIssueDtlImage4.setVisibility(View.GONE);

                //imageViewDtlIssueImageTwo.setImageResource(R.drawable.no_image);
            }
        } else {
            llIssueDtlImage4.setVisibility(View.GONE);
        }

        if (issueInfo.getIssueImageFiveName() != null) {

            if (!issueInfo.getIssueImageFiveName().equalsIgnoreCase("issueImageFive")) {
                llIssueDtlImage5.setVisibility(View.VISIBLE);
                String path = issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName();
                Log.d("data", "image path 2 " + path);
                Bitmap bitmapFive = getImageFileFromSDCard(path);
                imageViewDtlIssueImageFive.setImageBitmap(bitmapFive);
            } else {
                llIssueDtlImage5.setVisibility(View.GONE);

                //imageViewDtlIssueImageTwo.setImageResource(R.drawable.no_image);
            }
        } else {
            llIssueDtlImage5.setVisibility(View.GONE);
        }

        textView_DtlIssueDes.setText(issueInfo.getIssueDes());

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
        Log.d("data", "onPrepareOptionsMenu issue detail");
        Util.hideSoftKeyBoard(getActivity());
        obj = new GeneralCustomization();
        obj = Util.getIssueLable(getActivity());
        textViewLabelIssueDtlCreateDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlCreateDate.setSingleLine(true);
//        textViewLabelIssueDtlCreateDate.setText(obj.getLabelRasidDate());
        textViewLabelIssueDtlCreateDate.setText(getString(R.string.raised_date));


        // setting due date
        textViewLabelIssueDtlDueDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlDueDate.setSingleLine(true);
//        textViewLabelIssueDtlDueDate.setText(obj.getLabelDueDate());
        textViewLabelIssueDtlDueDate.setText(getString(R.string.due_date));


        // setting assign to
        textViewLabelIssueDtlAssignTo.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlAssignTo.setSingleLine(true);
//        textViewLabelIssueDtlAssignTo.setText(obj.getLabelAssignTo());
        textViewLabelIssueDtlAssignTo.setText(getString(R.string.Assign_to));

        String issueCreateDate = Util.changeDateWithFormat(obj.getLabelDateFormat(), issueInfo.getIssueDateRaised());
        String issueDueDate = Util.changeDateWithFormat(obj.getLabelDateFormat(), issueInfo.getIssueDateFix());

        textViewDtlIssueCreatDate.setText(issueCreateDate);
        textViewDtlIssueDueDate.setText(issueDueDate);


    }


    private void showContextMenu(final Project projectInfo, LinearLayout llConextMenu, final int position) {

        PopupMenu dropDownMenu = new PopupMenu(getActivity(), llConextMenu);
        dropDownMenu.getMenuInflater().inflate(R.menu.context_menu, dropDownMenu.getMenu());
        dropDownMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {

            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                Toast.makeText(getActivity(), "You have clicked " + menuItem.getTitle(), Toast.LENGTH_LONG).show();
                if (menuItem.getTitle().equals("Edit")) {
                    Toast.makeText(getActivity(), "You have clicked edit", Toast.LENGTH_LONG).show();
                    EditProjectFragment editProject = new EditProjectFragment();
                    Bundle bundle = new Bundle();
                    bundle.putSerializable(EditProjectFragment.EDIT_PROJECT, projectInfo);
                    editProject.setArguments(bundle);

                    Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                            editProject, Constant.TAG_ADD_NEW_PROJECT);

                }

                if (menuItem.getTitle().equals("Delete")) {
                    Toast.makeText(getActivity(), "You have clicked delete", Toast.LENGTH_LONG).show();

                }


                if (menuItem.getTitle().equals("report")) {
                    Toast.makeText(getActivity(), "You have clicked report", Toast.LENGTH_LONG).show();

                }
                return true;
            }
        });
        dropDownMenu.show();


    }


    @Override
    public void onResume() {
        super.onResume();

    }

    @Override
    public void onDestroyView() {
        // TODO Auto-generated method stub
        // Toast.makeText(getActivity(), "FRAGMENT: onDestroyView", Toast.LENGTH_SHORT).show();
        super.onDestroyView();
    }


    @Override
    public void onClick(View view) {
        if (view == imageViewDtlIssueImageOne) {
            if (!issueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
                clickOnImage = "image1";
                FragmentTransaction ft = getFragmentManager().beginTransaction();
                //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                DFragment frag = new DFragment();
                frag.show(ft, "txn_tag");
            }


        }


        if (view == imageViewDtlIssueImageTwo) {

            if (!issueInfo.getIssueImageTwoName().equalsIgnoreCase("issueImageTwo")) {
                clickOnImage = "image2";
                FragmentTransaction ft = getFragmentManager().beginTransaction();
                //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                DFragment frag = new DFragment();
                frag.show(ft, "txn_tag");
            }


        }

        if (view == imageViewDtlIssueImageThree) {

            if (!issueInfo.getIssueImageThreeName().equalsIgnoreCase("issueImageThree")) {
                clickOnImage = "image3";
                FragmentTransaction ft = getFragmentManager().beginTransaction();
                //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                DFragment frag = new DFragment();
                frag.show(ft, "txn_tag");
            }


        }

        if (view == imageViewDtlIssueImageFour) {

            if (!issueInfo.getIssueImageTwoName().equalsIgnoreCase("issueImageFour")) {
                clickOnImage = "image4";
                FragmentTransaction ft = getFragmentManager().beginTransaction();
                //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                DFragment frag = new DFragment();
                frag.show(ft, "txn_tag");
            }


        }

        if (view == imageViewDtlIssueImageFive) {

            if (!issueInfo.getIssueImageTwoName().equalsIgnoreCase("issueImageFive")) {
                clickOnImage = "image5";
                FragmentTransaction ft = getFragmentManager().beginTransaction();
                //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                DFragment frag = new DFragment();
                frag.show(ft, "txn_tag");
            }


        }

        if (view == llBackIssueDetail) {
            Util.hideKeyBoard(getActivity());
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
                // FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                // fragmentManager.popBackStack("name",FragmentManager.POP_BACK_STACK_INCLUSIVE);
            }

        }


        if (view == llEditIssueFromDetail) {

            Log.d("data", "edit issue detail call");

            Log.d("data", "from -- " + from);
            if (from.equalsIgnoreCase("issue_list")) {

                FragmentManager manager = getActivity().getSupportFragmentManager();
                FragmentTransaction trans = manager.beginTransaction();
                trans.remove(this);
                trans.commit();
                manager.popBackStack();

                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);
                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        editProject, Constant.TAG_EDIT_ISSUE);

            }

            if (from.equalsIgnoreCase("project_detail")) {

                FragmentManager manager = getActivity().getSupportFragmentManager();
                FragmentTransaction trans = manager.beginTransaction();
                trans.remove(this);
                trans.commit();
                manager.popBackStack();

                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);
                Util.addFragmentScreenWithBackState(getActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
                        editProject, Constant.TAG_EDIT_ISSUE);

            }


        }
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
            getDialog().setTitle("DialogFragment Tutorial");
            // Do something else

            imageViewZoom = (ImageView) rootView.findViewById(R.id.imageView_Zoom);
            llRemoveDialog = (LinearLayout) rootView.findViewById(R.id.ll_RemoveDialog);

            if (clickOnImage.equals("image1")) {

                Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageOne.getDrawable()).getBitmap();
                imageViewZoom.setImageBitmap(bitmap);
            }
            if (clickOnImage.equals("image2")) {

                Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageTwo.getDrawable()).getBitmap();
                if (bitmap == null) {
                } else {
                    imageViewZoom.setImageBitmap(bitmap);
                }
            }

            if (clickOnImage.equals("image3")) {

                Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageThree.getDrawable()).getBitmap();
                imageViewZoom.setImageBitmap(bitmap);
            }

            if (clickOnImage.equals("image4")) {

                Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageFour.getDrawable()).getBitmap();
                imageViewZoom.setImageBitmap(bitmap);
            }

            if (clickOnImage.equals("image5")) {

                Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageFive.getDrawable()).getBitmap();
                imageViewZoom.setImageBitmap(bitmap);
            }

            llRemoveDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();

                    //Util.hideSoftKeyBoard(getActivity(),v);
                }
            });

            return rootView;
        }
    }

}
