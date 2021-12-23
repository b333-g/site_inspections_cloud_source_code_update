package com.construction_site_inspection.adapter;


import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;
import com.construction_site_inspection.R;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.util.Util;

import java.io.File;
import java.io.FileInputStream;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class ProjectListAdapter extends RecyclerView.Adapter<ProjectListAdapter.ViewHolder> implements FastScrollRecyclerView.SectionedAdapter {
    private ProjectListAdapter.ProjectListListener listener;
    private List<Project> projectInfoList;
    private List<Project> mFilteredList;
    private boolean isLoading = false,
            isMoreDataAvailable = true;
    boolean isFilterActive = false;
    GeneralCustomization obj;

    Context context;

    public ProjectListAdapter(Context context) {   // Provide a suitable constructor (depends on the kind of dataset)
        this.context = context;




    }

    // Provide listener on every view
    public void setListener(ProjectListAdapter.ProjectListListener listener) {
        this.listener = listener;
    }


    public void setProjectInfoList(List<Project> projectInfoList, GeneralCustomization obj) {
        this.projectInfoList = projectInfoList;
        this.mFilteredList =  projectInfoList;
        this.obj= obj;
    }

    // Create new views (invoked by the layout manager)
    @Override
    public ProjectListAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = null;
//        Configuration config = context.getResources().getConfiguration();
        view= LayoutInflater.from(parent.getContext())
                .inflate(R.layout.project_list_row, parent, false);


        return new ViewHolder(view);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(final ProjectListAdapter.ViewHolder viewHolder, final int position) {

        viewHolder.projectName.setText(projectInfoList.get(position).getProjectName());
        viewHolder.textViewProjectId.setText(projectInfoList.get(position).getProjectSiteId());

       /* viewHolder.createDateLabel.setEllipsize(TextUtils.TruncateAt.END);
        viewHolder.createDateLabel.setSingleLine(true);*/

        viewHolder.textViewLabelProjectListTotalIssue.setEllipsize(TextUtils.TruncateAt.END);
        viewHolder.textViewLabelProjectListTotalIssue.setSingleLine(true);

        // viewHolder.createDateLabel.setText(obj.getLabelRasidDate());

        // Log.d("data","projct dta "+obj.getLabelDateFormat()+" date-- "+projectInfoList.get(position).getDate());
        viewHolder.textViewLabelProjectListTotalIssue.setText(context.getString(R.string.total)+" " +obj.getLabelIssueLabelPlural());
        int count= LocalDatabase.getInstance().getIssueCount(projectInfoList.get(position).getProjectId());

        if(!(count ==0)){
            viewHolder.textViewTotalIssue.setText(String.valueOf(count));
        }else{
            viewHolder.textViewTotalIssue.setText("0");

        }
        String createDate= Util.getDateWithFormat(obj.getLabelDateFormat(),projectInfoList.get(position).getDate());

        viewHolder.textViewProjectDate.setText(createDate);
        String path=projectInfoList.get(position).getProjectImagePath()+"/"+projectInfoList.get(position).getProjectImageName();
        File file = new File(path);
        Log.d("data","project image "+projectInfoList.get(position).getProjectImageName());
        if(!projectInfoList.get(position).getProjectImageName().equalsIgnoreCase("projectImage")){
            Bitmap bitmap=getImageFileFromSDCard(path);
            viewHolder.projctImage.setImageBitmap(bitmap);
        }else{
            viewHolder.projctImage.setImageResource(R.drawable.no_image);
        }


       /*  Glide.with(context)// Download image from server set into categoryImage view
                .load(file)
                .placeholder(R.drawable.no_image)
                .centerCrop()
                .into(viewHolder.projctImage);*/

        /*GlideApp
                .with(context)
                .load(path)
                .centerCrop()
                .placeholder(R.drawable.loading_spinner)
                .into(myImageView);
*/
        //Log.e("book",""+bookInfoList.get(position).getPrice());

        viewHolder.llContextMenu.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
            @Override
            public void onClick(View view) {
                Log.e("data","llContextMenu");
                if (listener != null)
                    listener.projectEditDelete(projectInfoList.get(position), viewHolder.llContextMenu,position);
            }
        });


        viewHolder.rlRootLayout.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
            @Override
            public void onClick(View view) {
                //Log.e("pos",""+categoryInfoList.get(position));
                if (listener != null)
                    listener.projectDetail(projectInfoList.get(position));
            }
        });
    }


    // Return the size of your categoryInfoList (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return mFilteredList.size();

    }

    @NonNull
    @Override
    public String getSectionName(int position) {
        return String.valueOf(projectInfoList.get(position).getProjectName().charAt(0));
    }




    // provide access to all the views for a data item in a view holder
    public static class ViewHolder extends RecyclerView.ViewHolder {


        @BindView(R.id.llMain)
        RelativeLayout rlRootLayout;

        @BindView(R.id.imageView_ProjectImage)
        ImageView projctImage;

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



        public ViewHolder(View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }

    public interface ProjectListListener {
        void projectEditDelete(Project project, LinearLayout llContextMenu, int position);
        void itemClick(int position, View view, List<Project> projectInfoList);

        void projectDetail(Project project);
    }



    private Bitmap getImageFileFromSDCard(String filename) {
        Bitmap bitmap = null;
        File file = new File(String.valueOf(filename));
        try {
            FileInputStream fis = new FileInputStream(file);
            bitmap = BitmapFactory.decodeStream(fis);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bitmap;
    }
}
