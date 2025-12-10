package com.cloud_site_inspection.fragment;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Issue;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.Util;

import butterknife.BindView;
import butterknife.ButterKnife;

import static com.cloud_site_inspection.util.Util.getImageFileFromSDCard;
import static com.cloud_site_inspection.util.Util.isEmptyString;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class IssueDetailFragment extends BaseFragment implements View.OnClickListener {

    private static final String TAG = IssueDetailFragment.class.getSimpleName();
    public static String ISSUE_DETAIL = "issue_detail";
    static ImageView imageViewDtlIssueImageOne;
    static ImageView imageViewDtlIssueImageTwo;
    static ImageView imageViewDtlIssueImageThree;
    static ImageView imageViewDtlIssueImageFour;
    static ImageView imageViewDtlIssueImageFive;
    static String clickOnImage = "";
    static String imgurl1, imgurl2, imgurl3, imgurl4, imgurl5;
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
    Issue issueInfo;
    View view;
    GeneralCustomization obj;
    String from = "";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Util.hideSoftKeyBoard(getActivity());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        if (container != null) {
            view = LayoutInflater.from(container.getContext()).inflate(R.layout.issue_detail, container, false);
        }
        // Util.hideKeyBoard(getActivity());
        Util.hideSoftKeyBoard(getActivity(), view);
        ButterKnife.bind(this, view);
        obj = new GeneralCustomization();
        obj = Util.getIssueLable(getActivity());
        imageViewDtlIssueImageOne = view.findViewById(R.id.imageView_DtlIssueImageOne);
        imageViewDtlIssueImageOne.setOnClickListener(this);
        imageViewDtlIssueImageTwo = view.findViewById(R.id.imageView_DtlIssueImageTwo);
        imageViewDtlIssueImageTwo.setOnClickListener(this);
        imageViewDtlIssueImageThree = view.findViewById(R.id.imageView_DtlIssueImageThree);
        imageViewDtlIssueImageThree.setOnClickListener(this);
        imageViewDtlIssueImageFour = view.findViewById(R.id.imageView_DtlIssueImageFour);
        imageViewDtlIssueImageFour.setOnClickListener(this);
        imageViewDtlIssueImageFive = view.findViewById(R.id.imageView_DtlIssueImageFive);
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
        textViewLabelIssueDtlCreateDate.setText(obj.getLabelRasidDate());

        // setting due date
        textViewLabelIssueDtlDueDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlDueDate.setSingleLine(true);
        textViewLabelIssueDtlDueDate.setText(obj.getLabelDueDate());

        // setting assign to
        textViewLabelIssueDtlAssignTo.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlAssignTo.setSingleLine(true);
        textViewLabelIssueDtlAssignTo.setText(obj.getLabelAssignTo());

        String issueDetailTitle = obj.getLabelIssueLabel() + " Detail ";
        textViewIssueDetailTitle.setText(issueDetailTitle);

        Bundle bundle = getArguments();
        if (bundle != null) {
            issueInfo = (Issue) bundle.getSerializable(ISSUE_DETAIL);
            from = (String) bundle.get("from");
            showIssueDetail(issueInfo);
            imgurl1 = issueInfo.getIssueImagePathOne();
            imgurl2 = issueInfo.getIssueImagePathTwo();
            imgurl3 = issueInfo.getIssueImagePathThree();
            imgurl4 = issueInfo.getIssueImagePathFour();
            imgurl5 = issueInfo.getIssueImagePathFive();

            // Log.d(TAG,"project id"+projectInfo.getProjectId());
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

        if (!isEmptyString(issueInfo.getIssueImagePathOne())) {
            llIssueDtlImage1.setVisibility(View.VISIBLE);
            if (issueInfo.getIssueImagePathOne().length() > 4) {
                String str = issueInfo.getIssueImagePathOne().substring(0, 4);
                if (str.equals("http")) {
                    Glide.with(requireActivity())
                            .load(issueInfo.getIssueImagePathOne())
                            .placeholder(R.drawable.no_image)
                            .dontAnimate()
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    llIssueDtlImage1.setVisibility(View.GONE);
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    return false;
                                }
                            }).into(imageViewDtlIssueImageOne);
                } else {
                    final String pathFetch = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
                    Bitmap bitmap = getImageFileFromSDCard(pathFetch);
                    if (!(bitmap == null)) {
                        imageViewDtlIssueImageOne.setImageBitmap(bitmap);
                    } else {
                        imageViewDtlIssueImageOne.setImageResource(R.drawable.no_image);
                    }
                }
            }
        } else {
            llIssueDtlImage1.setVisibility(View.GONE);
        }

        if (!isEmptyString(issueInfo.getIssueImagePathTwo())) {
            llIssueDtlImage2.setVisibility(View.VISIBLE);
            if (issueInfo.getIssueImagePathTwo().length() > 4) {
                String str = issueInfo.getIssueImagePathTwo().substring(0, 4);
                if (str.equals("http")) {
                    Glide.with(requireActivity())
                            .load(issueInfo.getIssueImagePathTwo())
                            .placeholder(R.drawable.no_image)
                            .dontAnimate()
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    llIssueDtlImage2.setVisibility(View.GONE);
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    LogUtil.printLog("onResourceReady", "onResourceReady");
                                    llIssueDtlImage2.setVisibility(View.VISIBLE);
                                    return false;
                                }
                            }).into(imageViewDtlIssueImageTwo);
                } else {
                    final String pathFetch = issueInfo.getIssueImagePathTwo() + "/" + issueInfo.getIssueImageTwoName();
                    Bitmap bitmap = getImageFileFromSDCard(pathFetch);
                    if (!(bitmap == null)) {
                        imageViewDtlIssueImageTwo.setImageBitmap(bitmap);
                    } else {
                        imageViewDtlIssueImageTwo.setImageResource(R.drawable.no_image);
                    }
                }
            }
        } else {
            llIssueDtlImage2.setVisibility(View.GONE);
        }

        if (!isEmptyString(issueInfo.getIssueImagePathThree())) {
            llIssueDtlImage3.setVisibility(View.VISIBLE);
            if (issueInfo.getIssueImagePathThree().length() > 4) {
                String str = issueInfo.getIssueImagePathThree().substring(0, 4);
                if (str.equals("http")) {
                    Glide.with(requireActivity())
                            .load(issueInfo.getIssueImagePathThree())
                            .placeholder(R.drawable.no_image)
                            .dontAnimate()
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    llIssueDtlImage3.setVisibility(View.GONE);
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    return false;
                                }
                            }).into(imageViewDtlIssueImageThree);
                } else {
                    final String pathFetch = issueInfo.getIssueImagePathThree() + "/" + issueInfo.getIssueImageThreeName();
                    Bitmap bitmap = getImageFileFromSDCard(pathFetch);
                    if (!(bitmap == null)) {
                        imageViewDtlIssueImageThree.setImageBitmap(bitmap);
                    } else {
                        imageViewDtlIssueImageThree.setImageResource(R.drawable.no_image);
                    }
                }
            }
        } else {
            llIssueDtlImage3.setVisibility(View.GONE);
        }

        if (!isEmptyString(issueInfo.getIssueImagePathFour())) {
            llIssueDtlImage4.setVisibility(View.VISIBLE);
            if (issueInfo.getIssueImagePathFour().length() > 4) {
                String str = issueInfo.getIssueImagePathFour().substring(0, 4);
                if (str.equals("http")) {
                    Glide.with(requireActivity())
                            .load(issueInfo.getIssueImagePathFour())
                            .placeholder(R.drawable.no_image)
                            .dontAnimate()
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    llIssueDtlImage4.setVisibility(View.GONE);
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    return false;
                                }
                            }).into(imageViewDtlIssueImageFour);
                } else {
                    final String pathFetch = issueInfo.getIssueImagePathFour() + "/" + issueInfo.getIssueImageFourName();
                    Bitmap bitmap = getImageFileFromSDCard(pathFetch);
                    if (!(bitmap == null)) {
                        imageViewDtlIssueImageFour.setImageBitmap(bitmap);
                    } else {
                        imageViewDtlIssueImageFour.setImageResource(R.drawable.no_image);
                    }
                }
            }
        } else {
            llIssueDtlImage4.setVisibility(View.GONE);
        }

        if (!isEmptyString(issueInfo.getIssueImagePathFive())) {
            llIssueDtlImage5.setVisibility(View.VISIBLE);
            if (issueInfo.getIssueImagePathFive().length() > 4) {
                String str = issueInfo.getIssueImagePathFive().substring(0, 4);
                if (str.equals("http")) {
                    Glide.with(requireActivity())
                            .load(issueInfo.getIssueImagePathFive())
                            .placeholder(R.drawable.no_image)
                            .dontAnimate()
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    llIssueDtlImage5.setVisibility(View.GONE);
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    return false;
                                }
                            }).into(imageViewDtlIssueImageFive);
                } else {
                    final String pathFetch = issueInfo.getIssueImagePathFive() + "/" + issueInfo.getIssueImageFiveName();
                    Bitmap bitmap = getImageFileFromSDCard(pathFetch);
                    if (!(bitmap == null)) {
                        imageViewDtlIssueImageFive.setImageBitmap(bitmap);
                    } else {
                        imageViewDtlIssueImageFive.setImageResource(R.drawable.no_image);
                    }
                }
            }
        } else {
            llIssueDtlImage5.setVisibility(View.GONE);
        }
        textView_DtlIssueDes.setText(issueInfo.getIssueDes());
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        Util.hideSoftKeyBoard(requireActivity());
        obj = new GeneralCustomization();
        obj = Util.getIssueLable(getActivity());
        textViewLabelIssueDtlCreateDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlCreateDate.setSingleLine(true);
        textViewLabelIssueDtlCreateDate.setText(obj.getLabelRasidDate());

        // setting due date
        textViewLabelIssueDtlDueDate.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlDueDate.setSingleLine(true);
        textViewLabelIssueDtlDueDate.setText(obj.getLabelDueDate());

        // setting assign to
        textViewLabelIssueDtlAssignTo.setEllipsize(TextUtils.TruncateAt.END);
        textViewLabelIssueDtlAssignTo.setSingleLine(true);
        textViewLabelIssueDtlAssignTo.setText(obj.getLabelAssignTo());

        String issueCreateDate = Util.convertDateDDMMYY(obj.getLabelDateFormat(), issueInfo.getIssueDateRaised());
        String issueDueDate = Util.convertDateDDMMYY(obj.getLabelDateFormat(), issueInfo.getIssueDateFix());

        textViewDtlIssueCreatDate.setText(issueCreateDate);
        textViewDtlIssueDueDate.setText(issueDueDate);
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
        /*if (view == imageViewDtlIssueImageOne ||
                view == imageViewDtlIssueImageTwo ||
                view == imageViewDtlIssueImageThree ||
                view == imageViewDtlIssueImageFour ||
                view == imageViewDtlIssueImageFive) {
            if (issueInfo.getIssueImageOneName() != null && !issueInfo.getIssueImageOneName().equals("issueImageOne")) {
                clickOnImage = "image1";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            } else if (issueInfo.getIssueImageTwoName() != null && !issueInfo.getIssueImageTwoName().equals("issueImageTwo")) {
                clickOnImage = "image2";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            } else if (issueInfo.getIssueImageThreeName() != null && !issueInfo.getIssueImageThreeName().equals("issueImageThree")) {
                clickOnImage = "image3";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            } else if (issueInfo.getIssueImageFourName() != null && !issueInfo.getIssueImageFourName().equals("issueImageFour")) {
                clickOnImage = "image4";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            } else if (issueInfo.getIssueImageFiveName() != null && !issueInfo.getIssueImageFiveName().equals("issueImageFive")) {
                clickOnImage = "image5";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            }
        }*/

        if (view == imageViewDtlIssueImageOne) {
            if (issueInfo.getIssueImageOneName() != null && !issueInfo.getIssueImageOneName().equals("issueImageOne")) {
                clickOnImage = "image1";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            }
        }

        if (view == imageViewDtlIssueImageTwo) {
            if (issueInfo.getIssueImageTwoName() != null && !issueInfo.getIssueImageTwoName().equals("issueImageTwo")) {
                clickOnImage = "image2";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            }
        }

        if (view == imageViewDtlIssueImageThree) {
            if (issueInfo.getIssueImageThreeName() != null && !issueInfo.getIssueImageThreeName().equals("issueImageThree")) {
                clickOnImage = "image3";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            }
        }

        if (view == imageViewDtlIssueImageFour) {
            if (issueInfo.getIssueImageFourName() != null && !issueInfo.getIssueImageFourName().equals("issueImageFour")) {
                clickOnImage = "image4";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            }
        }

        if (view == imageViewDtlIssueImageFive) {
            if (issueInfo.getIssueImageFiveName() != null && !issueInfo.getIssueImageFiveName().equals("issueImageFive")) {
                clickOnImage = "image5";
                if (getFragmentManager() != null) {
                    FragmentTransaction ft = getFragmentManager().beginTransaction();
                    //ft.setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_left,R.anim.enter_from_left, R.anim.exit_to_right);
                    DFragment frag = new DFragment();
                    frag.show(ft, "txn_tag");
                }
            }
        }

        if (view == llBackIssueDetail) {
            Util.hideKeyBoard(requireActivity());
            if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                requireActivity().getSupportFragmentManager().popBackStackImmediate();
                // FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                // fragmentManager.popBackStack("name",FragmentManager.POP_BACK_STACK_INCLUSIVE);
            }
        }

        if (view == llBackIssueDetail) {
            Util.hideKeyBoard(requireActivity());
            if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                requireActivity().getSupportFragmentManager().popBackStackImmediate();
                // FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                // fragmentManager.popBackStack("name",FragmentManager.POP_BACK_STACK_INCLUSIVE);
            }
        }

        if (view == llEditIssueFromDetail) {
            LogUtil.printLog(TAG, "edit issue detail call");
            LogUtil.printLog(TAG, "from -- " + from);
            if (from.equalsIgnoreCase("issue_list")) {
                FragmentManager manager = requireActivity().getSupportFragmentManager();
                FragmentTransaction trans = manager.beginTransaction();
                trans.remove(this);
                trans.commit();
                manager.popBackStack();

                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);
                Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_issue_list,
                        editProject, Constant.TAG_EDIT_ISSUE);
            }

            if (from.equalsIgnoreCase("project_detail")) {
                FragmentManager manager = requireActivity().getSupportFragmentManager();
                FragmentTransaction trans = manager.beginTransaction();
                trans.remove(this);
                trans.commit();
                manager.popBackStack();

                EditIssue editProject = new EditIssue();
                Bundle bundle = new Bundle();
                bundle.putSerializable(EditIssue.EDIT_ISSUE, issueInfo);
                editProject.setArguments(bundle);
                Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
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
            View rootView = inflater.inflate(R.layout.zoom_image, container, false);
            getDialog().setTitle("DialogFragment Tutorial");
            // Do something else

            imageViewZoom = rootView.findViewById(R.id.imageView_Zoom);
            llRemoveDialog = rootView.findViewById(R.id.ll_RemoveDialog);

            if (clickOnImage.equals("image1")) {
                if (imgurl1.length() > 4) {
                    String str = imgurl1.substring(0, 4);
                    if (str.equals("http")) {
                        Glide.with(requireActivity())
                                .load(imgurl1)
                                .into(imageViewZoom);
                    }
                    else {
                        Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageOne.getDrawable()).getBitmap();
                        imageViewZoom.setImageBitmap(bitmap);
                    }
                }
            }
            if (clickOnImage.equals("image2")) {
                if (imgurl2.length() > 4) {
                    String str = imgurl2.substring(0, 4);
                    if (str.equals("http")) {
                        Glide.with(requireActivity())
                                .load(imgurl2)
                                .into(imageViewZoom);
                    } else {
                        Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageTwo.getDrawable()).getBitmap();
                        imageViewZoom.setImageBitmap(bitmap);
                    }
                }
            }

            if (clickOnImage.equals("image3")) {
                if (imgurl3.length() > 4) {
                    String str = imgurl3.substring(0, 4);
                    if (str.equals("http")) {
                        Glide.with(requireActivity())
                                .load(imgurl3)
                                .into(imageViewZoom);
                    }
                } else {
                    Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageThree.getDrawable()).getBitmap();
                    imageViewZoom.setImageBitmap(bitmap);
                }
            }

            if (clickOnImage.equals("image4")) {
                if (imgurl4.length() > 4) {
                    String str = imgurl4.substring(0, 4);
                    if (str.equals("http")) {
                        Glide.with(requireActivity())
                                .load(imgurl4)
                                .into(imageViewZoom);
                    }else {
                        Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageFour.getDrawable()).getBitmap();
                        imageViewZoom.setImageBitmap(bitmap);
                    }
                }
            }

            if (clickOnImage.equals("image5")) {
                if (imgurl5.length() > 4) {
                    String str = imgurl5.substring(0, 4);
                    if (str.equals("http")) {
                        Glide.with(requireActivity())
                                .load(imgurl5)
                                .into(imageViewZoom);
                    }else {
                        Bitmap bitmap = ((BitmapDrawable) imageViewDtlIssueImageFive.getDrawable()).getBitmap();
                        imageViewZoom.setImageBitmap(bitmap);
                    }
                }
            }

            llRemoveDialog.setOnClickListener(v -> dismiss());
            return rootView;
        }
    }

    /*private void showContextMenu(final Project projectInfo, LinearLayout llContextMenu, final int position) {

        PopupMenu dropDownMenu = new PopupMenu(requireActivity(), llContextMenu);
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

                    Util.addFragmentScreenWithBackState(requireActivity().getSupportFragmentManager(), R.id.root_fragment_project_list,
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
    }*/
}