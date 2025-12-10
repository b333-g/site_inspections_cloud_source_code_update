package com.cloud_site_inspection.adapter;


import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.model.Project;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class ProjectListAdaptercopy extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements Filterable, FastScrollRecyclerView.SectionedAdapter {
    private final int TYPE_BOOK = 1;
    private final int TYPE_LOAD = 0;
    private ProjectListListener listener;
    private List<Project> projectInfoList;
    private List<Project> mFilteredList;
    private OnLoadMoreListener loadMoreListener;
    private boolean isLoading = false,
            isMoreDataAvailable = true;

    Context context;

    public ProjectListAdaptercopy(Context context) {   // Provide a suitable constructor (depends on the kind of dataset)
        this.context = context;

    }

    // Provide listener on every view
    public void setListener(ProjectListListener listener) {
        this.listener = listener;
    }

    public void setProjectInfoList(List<Project> projectInfoList) {
        this.projectInfoList = projectInfoList;
        this.mFilteredList =  projectInfoList;
    }

    // Create new views (invoked by the layout manager)
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = null;
        Configuration config = context.getResources().getConfiguration();
        if (viewType == TYPE_BOOK) {
           view= LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.project_list_row_copy, parent, false);



        }
        return new ViewHolder(view);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, @SuppressLint("RecyclerView") final int position) {

        Log.e("pos",""+position);
        if (position >= getItemCount() - 1 && isMoreDataAvailable && !isLoading && loadMoreListener != null) {
            if (position != 0) {
                isLoading = true;
                loadMoreListener.onLoadMore();
            }
        }
        if (getItemViewType(position) == TYPE_BOOK) {
            final ViewHolder viewHolder = ((ViewHolder) holder);

            viewHolder.projectName.setText(projectInfoList.get(position).getProjectName());
            viewHolder.textViewProjectId.setText(projectInfoList.get(position).getProjectSiteId());
            viewHolder.textViewProjectDate.setText(projectInfoList.get(position).getDate());


            // byte[] bitmapdata = projectInfoList.get(position).getProjectImage();
           // Bitmap bitmap = BitmapFactory.decodeByteArray(bitmapdata, 0, bitmapdata.length);

          // Bitmap bitmap=getImageFileFromSDCard(projectInfoList.get(position).getProjectImageName());
          //  viewHolder.projctImage.setImageBitmap(bitmap);
           // File file = new File(Environment.getExternalStorageDirectory()+"/Site Inspection/"+projectInfoList.get(position).getProjectImageName());

//            Glide.with(context)// Download image from server set into categoryImage view
//                    .load(0)
//                    .placeholder(R.drawable.no_image)
//                    .centerCrop()
//                    .into(viewHolder.projctImage);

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
/*
            viewHolder.rlRoot.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
                @Override
                public void onClick(View view) {
                    //Log.e("pos",""+categoryInfoList.get(position));
                    if (listener != null)
                        listener.projectDetail(projectInfoList.get(position));
                }
            });*/
/*
            viewHolder.bookType.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (listener != null) {
                        listener.itemClick(position,view,bookInfoList);
                        //Log.e("pos",""+categoryInfoList.get(position));
                    }
                }
            });*/
        }
    }



    @Override
    public int getItemViewType(int position) {
        if (position==0) {
            return TYPE_BOOK;
        }
        return TYPE_BOOK;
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

    @Override
    public Filter getFilter() {

        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {

                String charString = charSequence.toString();

                if (charString.isEmpty()) {

                    mFilteredList = projectInfoList;
                } else {

                    List<Project> filteredList = new ArrayList<>();

                    for (Project project : projectInfoList) {

                        if (project.getProjectName().contains(charString)) {

                            filteredList.add(project);
                        }
                    }

                    mFilteredList = filteredList;
                }

                FilterResults filterResults = new FilterResults();
                filterResults.values = mFilteredList;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                mFilteredList = (List<Project>) filterResults.values;
                notifyDataSetChanged();
            }
        };
    }

    // provide access to all the views for a data item in a view holder
    public static class ViewHolder extends RecyclerView.ViewHolder {


        @BindView(R.id.llMain)
        LinearLayout rlRootLayout;

        @BindView(R.id.imageView_ProjectImage)
        ImageView projctImage;

        @BindView(R.id.textView_ProjectName)
        TextView projectName;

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

    //Loading View
    public static class LoadHolder extends RecyclerView.ViewHolder {
        public LoadHolder(View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }

    public void setMoreDataAvailable(boolean moreDataAvailable) {
        isMoreDataAvailable = moreDataAvailable;
    }

    /* notifyDataSetChanged is final method so we can't override it
       call adapter.notifyDataChanged(); after update the list*/
    public void notifyDataChanged() {
        notifyDataSetChanged();
        isLoading = false;
    }

    public interface ProjectListListener {
        void projectEditDelete(Project project, LinearLayout llContextMenu, int position);
        void itemClick(int position, View view, List<Project> projectInfoList);

        void projectDetail(Project project);
    }


    public interface OnLoadMoreListener {
        void onLoadMore();
    }

    public void setLoadMoreListener(OnLoadMoreListener loadMoreListener) {
        this.loadMoreListener = loadMoreListener;
    }

    private Bitmap getImageFileFromSDCard(String filename){
        Bitmap bitmap = null;
        File file = new File(Environment.getExternalStorageDirectory()+"/Site Inspection/"+filename);
       try {
            FileInputStream fis = new FileInputStream(file);
            bitmap = BitmapFactory.decodeStream(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return bitmap;
    }
}
