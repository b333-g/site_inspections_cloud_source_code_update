package com.cloud_site_inspection.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.Util;
import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

import static com.cloud_site_inspection.util.Util.imageViewToBitmap;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ProjectListAdapter extends RecyclerView.Adapter<ProjectListAdapter.ViewHolder> implements FastScrollRecyclerView.SectionedAdapter {

    private static final String TAG = ProjectListAdapter.class.getSimpleName();
    private Context mContext;
    private ProjectListAdapter.ProjectListListener mListener;
    private List<Project> mProjectInfoList;
    private List<Project> mFilteredList;
    private GeneralCustomization mCustomization;
    private Bitmap mCopyImageBitmap;

    // Provide a suitable constructor (depends on the kind of data_set)
    public ProjectListAdapter(Context context) {
        mContext = context;
    }

    // Provide listener on every view
    public void setListener(ProjectListAdapter.ProjectListListener listener) {
        mListener = listener;
    }

    public void setProjectInfoList(List<Project> projectInfoList, GeneralCustomization generalCustomization) {
        mProjectInfoList = projectInfoList;
        mFilteredList = projectInfoList;
        mCustomization = generalCustomization;
    }

    // Create new views (invoked by the layout manager)
    @NonNull
    @Override
    public ProjectListAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
//        Configuration config = mContext.getResources().getConfiguration();
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.project_list_row, parent, false));
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(final ProjectListAdapter.ViewHolder viewHolder, final int position) {

        viewHolder.projectName.setText(mProjectInfoList.get(position).getProjectName());
        viewHolder.textViewProjectId.setText(mProjectInfoList.get(position).getProjectSiteId());

        /*viewHolder.createDateLabel.setEllipsize(TextUtils.TruncateAt.END);
        viewHolder.createDateLabel.setSingleLine(true);*/

        viewHolder.textViewLabelProjectListTotalIssue.setEllipsize(TextUtils.TruncateAt.END);
        viewHolder.textViewLabelProjectListTotalIssue.setSingleLine(true);

        String projectListTotalIssue = "Total " + mCustomization.getLabelIssueLabelPlural();
        viewHolder.textViewLabelProjectListTotalIssue.setText(projectListTotalIssue);
        int count = LocalDatabase.getInstance().getIssueCount(mProjectInfoList.get(position).getProjectId());
        final List<Project> Project = LocalDatabase.getInstance().getProject();

        /*if(!NetworkCheck.isInternetAvailable(mContext)){
            viewHolder.imgAsync.setVisibility(View.VISIBLE);
            viewHolder.imgSync.setVisibility(View.INVISIBLE);
        }*/

        // String createDate= Util.getDateWithFormat(obj.getLabelDateFormat(),mProjectInfoList.get(position).getDate());

        String[] parts = mProjectInfoList.get(position).getDate().split("/");
        //  LoginResponse sub = new LoginResponse();
        if (parts.length > 1) {
            String yyyy = parts[0];
            String mm = parts[1];
            String dd = parts[2]; //2020/02/12
            String Date = dd + "-" + mm + "-" + yyyy;
            String createDate = Util.getDateWithFormat(mCustomization.getLabelDateFormat(), Date);
            viewHolder.textViewProjectDate.setText(createDate);
        }

        String[] parts1 = mProjectInfoList.get(position).getDate().split("-");

        if (parts1.length > 1) {
            String createDate = Util.getDateWithFormat(mCustomization.getLabelDateFormat(), mProjectInfoList.get(position).getDate());
            viewHolder.textViewProjectDate.setText(createDate);
        }

        // viewHolder.textViewProjectDate.setText(mProjectInfoList.get(position).getDate());

        if (Project.get(position).getProjectImagePath() != null) {
            if (Project.get(position).getProjectImagePath().length() > 4) {
                String str = Project.get(position).getProjectImagePath().substring(0, 4);
                if (str.equals("http")) {
                    Glide.with(mContext)
                            .load(Project.get(position).getProjectImagePath())
                            .placeholder(R.drawable.no_image)
                            .override(600, 200)
                            .centerInside()
                            .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                            .into(viewHolder.projectImage);
                } else {
                    final String pathFetch = Project.get(position).getProjectImagePath() + "/" + Project.get(position).getProjectImageName();
                    Bitmap bitmap = Util.getImageFileFromSDCard(pathFetch);
                    if (bitmap != null) {
                        viewHolder.projectImage.setImageBitmap(bitmap);
                    } else {
                        viewHolder.projectImage.setImageResource(R.drawable.no_image);
                    }
                }
            }
        }

        // Set onClick listener on view
        viewHolder.llContextMenu.setOnClickListener(view -> {
            if (mListener != null) {
                mCopyImageBitmap = imageViewToBitmap(viewHolder.projectImage);
                mListener.projectEditDelete(mProjectInfoList.get(position), position, mCopyImageBitmap);
            }
        });

        viewHolder.rlRootLayout.setOnClickListener(view -> {
            if (mListener != null) mListener.projectDetail(mProjectInfoList.get(position));
        });

        viewHolder.imgSync.setOnClickListener(v -> {
            if (mListener != null) mListener.projectSync(mProjectInfoList.get(position));
        });

        if (Project.size() > 0) {
//            List<Issue> issueList = new ArrayList<>();
//
//            if (Project.get(position).getNewProjectId() != null) {
//                if (!Project.get(position).getNewProjectId().equals("0")) {
//                    issueList = LocalDatabase.getInstance().getIssue(Integer.parseInt(Project.get(position).getNewProjectId()));
//                }
//            } else {
//                issueList = LocalDatabase.getInstance().getIssue(Project.get(position).getProjectId());
//            }
//
//            boolean snagStatus = false;

            if (Project.get(position).getSyncStatus() == 1) {
//                for (int i = 0; i < issueList.size(); i++) {
//                    if (issueList.get(i).getSnagStatus() == 0) {
//                        snagStatus = true;
//                    }
//                }
                viewHolder.imgSync.setVisibility(View.GONE);

            } else {
                viewHolder.imgSync.setVisibility(View.VISIBLE);
            }

            if (Project.get(position).getSyncStatus() == 0) {
                viewHolder.imgSync.setVisibility(View.VISIBLE);
            }
        }

        if (count != 0) {
            viewHolder.textViewTotalIssue.setText(String.valueOf(count));
        } else {
            viewHolder.textViewTotalIssue.setText("0");
        }
        if (Project.size() > 0) {
            if (Project.get(position).getTotalSnags() != null) {
                if (Integer.parseInt(Project.get(position).getTotalSnags()) > 0) {
                    viewHolder.textViewTotalIssue.setText(Project.get(position).getTotalSnags());
                }
            }
        }
        //notifyDataSetChanged();
    }

    // Return the size of your categoryInfoList (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return (mFilteredList != null) ? mFilteredList.size() : 0;
    }

    @NonNull
    @Override
    public String getSectionName(int position) {
        return String.valueOf(mProjectInfoList.get(position).getProjectName().charAt(0));
    }

    public interface ProjectListListener {
        void projectEditDelete(Project project, int position, Bitmap bitmap);

        void projectSync(Project project);

        void projectDetail(Project project);
    }

    // provide access to all the views for a data item in a view holder
    public static class ViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.llMain)
        RelativeLayout rlRootLayout;

        @BindView(R.id.imageView_ProjectImage)
        ImageView projectImage;

        @BindView(R.id.textView_ProjectName)
        TextView projectName;

        @BindView(R.id.textViewCreateDateProjectRow)
        TextView createDateLabel;

        @BindView(R.id.textViewLabelProjectListTotalIssue)
        TextView textViewLabelProjectListTotalIssue;

        @BindView(R.id.textView_TotalIssue)
        TextView textViewTotalIssue;

        @BindView(R.id.textView_ProjectId)
        TextView textViewProjectId;

        @BindView(R.id.textView_ProjectDate)
        TextView textViewProjectDate;

        @BindView(R.id.ll_ContextMenu)
        LinearLayout llContextMenu;

        @BindView(R.id.imageView_Sync)
        ImageView imgSync;

        public ViewHolder(View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }
}
