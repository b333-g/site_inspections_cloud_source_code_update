package com.construction_site_inspection.adapter;


import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.model.ZipFile;
import com.construction_site_inspection.util.Util;
import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class ZipFileAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>implements FastScrollRecyclerView.SectionedAdapter{
    private final int TYPE_BOOK = 1;
    private final int TYPE_LOAD = 0;
    private ZipFileListListener zipFileListListener;
    private List<ZipFile> zipInfoList;
    private OnLoadMoreListener loadMoreListener;
    private boolean isLoading = false,
            isMoreDataAvailable = true;

    Context context;
    GeneralCustomization obj;
    public ZipFileAdapter(Context context) {   // Provide a suitable constructor (depends on the kind of dataset)
        this.context = context;
    }

    // Provide listener on every view

    public void setListener(ZipFileListListener zipFileListListener ) {
        this.zipFileListListener = zipFileListListener;
    }

    public void setZipInfoList(List<ZipFile> zipInfoList, GeneralCustomization obj) {
        this.zipInfoList = zipInfoList;
        this.obj=obj;
    }

    // Create new views (invoked by the layout manager)
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = null;
        Configuration config = context.getResources().getConfiguration();
        if (viewType == TYPE_BOOK) {
            view= LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.zip_file_row, parent, false);



        }
        return new ViewHolder(view);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {

        Log.e("pos",""+position);
        if (position >= getItemCount() - 1 && isMoreDataAvailable && !isLoading && loadMoreListener != null) {
            if (position != 0) {
                isLoading = true;
                loadMoreListener.onLoadMore();
            }
        }
        if (getItemViewType(position) == TYPE_BOOK) {
            final ViewHolder viewHolder = ((ViewHolder) holder);
            viewHolder.textViewZipFileName.setEllipsize(TextUtils.TruncateAt.END);
            viewHolder.textViewZipDate.setSingleLine(true);
            String issueCreateDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),zipInfoList.get(position).getZipFileDate());
            viewHolder.textViewZipFileName.setText(zipInfoList.get(position).getZipFileName());
            viewHolder.textViewZipDate.setText(issueCreateDate);
            if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.R){
                // Do something for lollipop and above versions
                viewHolder.llContextMenu.setVisibility(View.INVISIBLE);
            } else{
                // do something for phones running an SDK before lollipop
                viewHolder.llContextMenu.setVisibility(View.VISIBLE);

            }
            viewHolder.llContextMenu.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
                @Override
                public void onClick(View view) {
                    //Log.e("pos",""+categoryInfoList.get(position));
                    if (zipFileListListener != null)
                        zipFileListListener.zipShareDelete(zipInfoList.get(position), viewHolder.llContextMenu,position);
                }
            });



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
        if (zipInfoList != null) {
            return zipInfoList.size();
        }
        return 0;
    }

    @NonNull
    @Override
    public String getSectionName(int position) {
        return String.valueOf(zipInfoList.get(position).getZipFileName().charAt(0));
    }



    // provide access to all the views for a data item in a view holder
    public static class ViewHolder extends RecyclerView.ViewHolder {


        @BindView(R.id.textView_ZipFileName)
        TextView textViewZipFileName;

        @BindView(R.id.textView_ZipDate)
        TextView textViewZipDate;

        @BindView(R.id.ll_ContextMenuZip)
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

    public interface ZipFileListListener {
        void bookInfo(Project projectInfo);
        void itemClick(int position, View view, List<Project> projectInfoList);

        void zipShareDelete(ZipFile zipFile, LinearLayout llContextMenu, int position);

        void issueDetail(Issue issue);


    }


    public interface OnLoadMoreListener {
        void onLoadMore();
    }

    public void setLoadMoreListener(OnLoadMoreListener loadMoreListener) {
        this.loadMoreListener = loadMoreListener;
    }

    private Bitmap getImageFileFromSDCard(String filename) {
        Bitmap bitmap = null;
        File file = new File(String.valueOf(filename));
        try {
            FileInputStream fis = new FileInputStream(file);
            bitmap = BitmapFactory.decodeStream(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return bitmap;
    }
}
