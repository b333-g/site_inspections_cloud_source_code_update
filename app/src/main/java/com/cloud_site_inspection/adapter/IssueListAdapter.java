package com.cloud_site_inspection.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Issue;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.util.SwipeAndDragHelper;
import com.cloud_site_inspection.util.Util;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

import static android.content.Context.MODE_APPEND;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

public class IssueListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements SwipeAndDragHelper.ActionCompletionContract {
    private static final int HEADER = 0;
    private static final int ITEM = 1;
    // Define Drag Listener:
    final View.OnDragListener onDrag = (view, dragEvent) -> {
        int action = dragEvent.getAction();
        return action != DragEvent.ACTION_DRAG_LOCATION;
    };

    SharedPreferences mSharedPreferences;
    private Context mContext;
    private Project mProjectInfo;
    private IssueListListener mIssueListListener;
    private List<Issue> mIssueList;
    private GeneralCustomization mGeneralCustomization;
    private ItemTouchHelper mItemTouchHelper;

    public void setNewList(List<Issue> lstRanking) {
        this.mIssueList = lstRanking;
        notifyDataSetChanged();
    }

    public IssueListAdapter(Context context, Project projectInfo) {   // Provide a suitable constructor (depends on the kind of dataset)
        mContext = context;
        mProjectInfo = projectInfo;
    }

    public void setListener(IssueListListener issueListListener) {
        mIssueListListener = issueListListener;
    }

    public void setIssueInfoList(List<Issue> issueInfoList, GeneralCustomization obj) {
        mIssueList = new ArrayList<>();
        mIssueList = issueInfoList;
        this.mGeneralCustomization = obj;
    }

    public void setTouchHelper(ItemTouchHelper touchHelper) {
        mItemTouchHelper = touchHelper;
    }

    // Create new views (invoked by the layout manager)
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case HEADER:
                View viewHeader = inflater.inflate(R.layout.layout_header, parent, false);
                return new Header(viewHeader);

            case ITEM:
                View viewItem = inflater.inflate(R.layout.issue_list_row, parent, false);
                return new ViewHolder(viewItem);
        }
        return viewHolder;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @SuppressLint({"WrongConstant", "CheckResult", "ClickableViewAccessibility"})
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, @SuppressLint("RecyclerView") final int position) {
        final Issue issueInfo = mIssueList.get(position);
        switch (getItemViewType(position)) {
            case HEADER:
                final Header headerViewHolder = ((Header) holder);
                List<Project> pro = LocalDatabase.getInstance().getProjectById(mProjectInfo.getProjectId());
                if ((pro.get(0).getTotalSnags() != null)) {
                    headerViewHolder.textViewTotalIssue.setText(pro.get(0).getTotalSnags());
                } else {
                    headerViewHolder.textViewTotalIssue.setText("0");
                }

                // String projectCreationDateFormat = Util.getDateWithFormat(obj.getLabelDateFormat(), projectInfo.getDate());
                headerViewHolder.textViewLabelTotalIssue.setEllipsize(TextUtils.TruncateAt.END);
                headerViewHolder.textViewLabelTotalIssue.setSingleLine(true);
                String totalIssues = "Total " + mGeneralCustomization.getLabelIssueLabelPlural();
                headerViewHolder.textViewLabelTotalIssue.setText(totalIssues);
                String[] parts = mProjectInfo.getDate().split("-");
                //  LoginResponse sub = new LoginResponse();
                String yyyy = parts[0];
                String mm = parts[1];
                String dd = parts[2]; //2020/02/12
                String Date = dd + "-" + mm + "-" + yyyy;
                mSharedPreferences = mContext.getSharedPreferences("SnagGlideBitmap", MODE_APPEND);
                String projectCreationDateFormet = Util.getDateWithFormat(mGeneralCustomization.getLabelDateFormat(), Date);
                headerViewHolder.textViewProjectDateVal.setText(projectCreationDateFormet);
                // headerViewHolder.textViewProjectDateVal.setText(projectCreationDateFormet);
                headerViewHolder.textViewProjectNameVal.setText(mProjectInfo.getProjectName());
                //textViewProjectDateVal.setText(projectInfo.getDate());
                headerViewHolder.textViewProjectId.setText(mProjectInfo.getProjectSiteId());

                headerViewHolder.textViewProjectDisVal.setText(mProjectInfo.getProjectDis());
                headerViewHolder.textViewProjectLocationVal.setText(mProjectInfo.getProjectLocation());

                if (mProjectInfo.getProjectImagePath() != null) {
                    if (mProjectInfo.getProjectImagePath().length() > 4) {
                        String str1 = mProjectInfo.getProjectImagePath().substring(0, 4);
                        if (str1.equals("http")) {
                            Glide.with(mContext)
                                    .load(mProjectInfo.getProjectImagePath())
                                    .placeholder(R.drawable.no_image)
                                    .override(600, 200)
                                    .centerInside()
                                    .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                                    .into(headerViewHolder.imageViewProjectImageDetail);
                        } else {
                            String path = mProjectInfo.getProjectImagePath() + "/" + mProjectInfo.getProjectImageName();
                            Bitmap bitmap = Util.getImageFileFromSDCard(path);

                            if (bitmap != null) {
                                headerViewHolder.imageViewProjectImageDetail.setImageBitmap(bitmap);
                            } else {
                                headerViewHolder.imageViewProjectImageDetail.setImageResource(R.drawable.no_image);
                            }
                        }
                    }
                }

                // Set onClick listener on view
                headerViewHolder.llZoomImage1.setOnClickListener(view -> {
                    if (mIssueListListener != null) {
                        mIssueListListener.zoomProjectImage(headerViewHolder.imageViewProjectImageDetail);
                    }
                });
                break;

            case ITEM:
                final ViewHolder viewHolder = ((ViewHolder) holder);
                viewHolder.progressBar.setVisibility(View.VISIBLE);
                String issueStatus = issueInfo.getIssueStatus();
                if (!issueStatus.equalsIgnoreCase("Open") &&
                        !issueStatus.equalsIgnoreCase("Close") &&
                        !issueStatus.equalsIgnoreCase("In Progress") &&
                        !issueStatus.equalsIgnoreCase("On Hold")) {

                    viewHolder.strip.setImageResource(R.drawable.perpal);
                } else {
                    if (mIssueList.get(position).getIssueStatus().equals(mContext.getString(R.string.open))) {
                        viewHolder.strip.setImageResource(R.drawable.red);
                    } else if (issueInfo.getIssueStatus().equals(mContext.getString(R.string.close))) {
                        viewHolder.strip.setImageResource(R.drawable.green);
                    } else if (issueInfo.getIssueStatus().equals(mContext.getString(R.string.in_progress))) {
                        viewHolder.strip.setImageResource(R.drawable.blue);
                    } else if (issueInfo.getIssueStatus().equals(mContext.getString(R.string.on_hold))) {
                        viewHolder.strip.setImageResource(R.drawable.yellow);
                    }
                }
                viewHolder.textViewLabelIssueListCreateDate.setEllipsize(TextUtils.TruncateAt.END);
                viewHolder.textViewLabelIssueListCreateDate.setSingleLine(true);

                viewHolder.textViewLabelIssueListDueDate.setEllipsize(TextUtils.TruncateAt.END);
                viewHolder.textViewLabelIssueListDueDate.setSingleLine(true);

                viewHolder.textViewLabelIssueListAssignTo.setEllipsize(TextUtils.TruncateAt.END);
                viewHolder.textViewLabelIssueListAssignTo.setSingleLine(true);

                //change label
                viewHolder.textViewLabelIssueListCreateDate.setText(mGeneralCustomization.getLabelRasidDate());
                viewHolder.textViewLabelIssueListDueDate.setText(mGeneralCustomization.getLabelDueDate());
                viewHolder.textViewLabelIssueListAssignTo.setText(mGeneralCustomization.getLabelAssignTo());

                //change date format
                String issueCreateDate = Util.getDateWithFormat(mGeneralCustomization.getLabelDateFormat(), mIssueList.get(position).getIssueDateRaised());
                String issueDueDate = Util.getDateWithFormat(mGeneralCustomization.getLabelDateFormat(), mIssueList.get(position).getIssueDateFix());
                //String issueCreateDate = Util.convertDateDDMMYY(mGeneralCustomization.getLabelDateFormat(), mIssueList.get(position).getIssueDateRaised());
                //String issueDueDate = Util.convertDateDDMMYY(mGeneralCustomization.getLabelDateFormat(), mIssueList.get(position).getIssueDateFix());

                viewHolder.textViewIssueTitle.setText(mIssueList.get(position).getIssueTitle());
                viewHolder.textViewIssueCreatDate.setText(issueCreateDate);
                viewHolder.textViewIssueDueDate.setText(issueDueDate);
                viewHolder.textViewIssueAssignToVal.setText(mIssueList.get(position).getIssueAssignTo());
                viewHolder.textViewIssueStatusVal.setText(mIssueList.get(position).getIssueStatus());

                if (issueInfo.getIssueImagePathOne() != null) {
                    if (issueInfo.getIssueImagePathOne().contains("http")) {
                        Glide.with(mContext)
                                .load(issueInfo.getIssueImagePathOne())
                                .placeholder(R.drawable.no_image)
                                .override(600, 200)
                                .centerInside()
                                .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                                .listener(new RequestListener<Drawable>() {
                                    @Override
                                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                        viewHolder.progressBar.setVisibility(View.GONE);
                                        return false;
                                    }

                                    @Override
                                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                        viewHolder.progressBar.setVisibility(View.GONE);
                                        return false;
                                    }
                                })
                                .into(viewHolder.projctImage);
                    } else {
                        String path = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
                        Bitmap bitmap = Util.getImageFileFromSDCard(path);
                        if (!(bitmap == null)) {
                            viewHolder.projctImage.setImageBitmap(bitmap);
                        } else {
                            viewHolder.projctImage.setImageResource(R.drawable.no_image);
                        }
                        viewHolder.progressBar.setVisibility(View.GONE);
                    }
                }

                viewHolder.llDragDrop.setOnTouchListener((view, event) -> {
                    if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        mItemTouchHelper.startDrag(viewHolder);
                        viewHolder.setIsRecyclable(true);
                        viewHolder.llDragDrop.setOnDragListener(onDrag);
                    }
                    return false;
                });

                // Set onClick listener on view
                viewHolder.llContextMenu.setOnClickListener(view -> {
                    if (mIssueListListener != null) {
                        mIssueListListener.issueEditDelete(issueInfo, position);
                    }
                });
                // Set onClick listener on view
                viewHolder.issueAdapterRow.setOnClickListener(view -> {
                    if (mIssueListListener != null) {
                        mIssueListListener.issueDetail(issueInfo);
                    }
                });
                break;
        }
    }

    @Override
    public int getItemCount() {
        return mIssueList == null ? 0 : mIssueList.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return HEADER;
        } else {
            return ITEM;
        }
    }

    @Override
    public void onViewMoved(int oldPosition, int newPosition) {
        try {
            Issue targetUser = mIssueList.get(oldPosition);
            mIssueList.remove(oldPosition);
            mIssueList.add(newPosition, targetUser);
            Issue issueIdDrag = mIssueList.get(oldPosition);
            Issue issueIdDrop = mIssueList.get(newPosition);
            //Log.d("data", "l3  drag " + issueIdDrag.issue.getIssueTitle() + " " + issueIdDrag.issue.getIssueCategory() + " " + issueIdDrag.issue.getIssueSubCategory());
            //Log.d("data", "l3  drop " + issueIdDrop.issue.getIssueTitle() + " " + issueIdDrop.issue.getIssueCategory() + " " + issueIdDrop.issue.getIssueSubCategory());
                    /*String subCate=issueIdDrag.issue.getIssueSubCategory();
                    int subCateOrderId=issueIdDrag.issue.getIssueSubCategoryOrderId();
*/
            LocalDatabase.getInstance().updateIssueOrderId(oldPosition, issueIdDrag, newPosition, issueIdDrop);
            notifyItemMoved(oldPosition, newPosition);
            //notifyDataSetChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onViewSwiped(int position) {

    }

    public interface IssueListListener {
        void issueEditDelete(Issue issue, int position);

        void issueDetail(Issue issue);

        void zoomProjectImage(ImageView imageViewProjectImageDetail);
    }

    public static class Header extends RecyclerView.ViewHolder {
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

        @BindView(R.id.textViewLabel_ProjectDetailTotalIssue)
        TextView textViewLabelTotalIssue;

        @BindView(R.id.llZoomImage1)
        LinearLayout llZoomImage1;

        @BindView(R.id.textView_TotalIssue)
        TextView textViewTotalIssue;

        public Header(View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            // mPosterImg = (ImageView) itemView.findViewById(R.id.movie_poster);
        }
    }

    // provide access to all the views for a data item in a view holder
    public static class ViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.frameLayout_IssueAdapterRow)
        RelativeLayout issueAdapterRow;

        @BindView(R.id.imageView_ProjectImage)
        ImageView projctImage;

        @BindView(R.id.textView_IssueTitle)
        TextView textViewIssueTitle;

        @BindView(R.id.textView_IssueCreatDate)
        TextView textViewIssueCreatDate;

        @BindView(R.id.textView_IssueDueDate)
        TextView textViewIssueDueDate;

        @BindView(R.id.textViewLabelIssueListCreateDate)
        TextView textViewLabelIssueListCreateDate;

        @BindView(R.id.textViewLabelIssueListDueDate)
        TextView textViewLabelIssueListDueDate;

        @BindView(R.id.textViewLabelIssueListAssignTo)
        TextView textViewLabelIssueListAssignTo;

        @BindView(R.id.textView_IssueAssignToVal)
        TextView textViewIssueAssignToVal;

        @BindView(R.id.textView_IssueStatusVal)
        TextView textViewIssueStatusVal;

        @BindView(R.id.ll_ContextMenu)
        LinearLayout llContextMenu;

        @BindView(R.id.imageView_LineStrip)
        ImageView strip;

        @BindView(R.id.ll_DragDrop)
        LinearLayout llDragDrop;

        @BindView(R.id.progress_bar)
        ProgressBar progressBar;

        public ViewHolder(View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }
}