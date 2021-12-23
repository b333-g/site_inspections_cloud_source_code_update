package com.construction_site_inspection.adapter;


import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;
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
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.util.Util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class IssueListAdapterForAllIssue extends RecyclerView.Adapter<RecyclerView.ViewHolder>implements FastScrollRecyclerView.SectionedAdapter
{
    private final int TYPE_BOOK = 1;
    private final int TYPE_LOAD = 0;
    private IssueListListener issueListListener;
    private List<Issue> issueInfoList;
    private OnLoadMoreListener loadMoreListener;
    private ItemTouchHelper touchHelper;
    private boolean isLoading = false,
            isMoreDataAvailable = true;

    Context context;
    GeneralCustomization obj;
    public IssueListAdapterForAllIssue(Context context) {   // Provide a suitable constructor (depends on the kind of dataset)
        this.context = context;
    }

    // Provide listener on every view
    // Provide listener on every view

    public void setListener(IssueListListener issueListListener ) {
        this.issueListListener = issueListListener;
    }

    public void setIssueInfoList(List<Issue> issueInfoList, GeneralCustomization obj) {
        this.issueInfoList = issueInfoList;
        this.obj=obj;
    }

    public void setTouchHelper(ItemTouchHelper touchHelper) {
        this.touchHelper = touchHelper;
        Log.d("data","setTouchHelper");
    }
    // Create new views (invoked by the layout manager)
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = null;
        Configuration config = context.getResources().getConfiguration();
        if (viewType == TYPE_BOOK) {
            view= LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.issue_list_row, parent, false);



        }
        return new ViewHolder(view);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder,  final int position) {

        Log.e("pos",""+position);
        if (position >= getItemCount() - 1 && isMoreDataAvailable && !isLoading && loadMoreListener != null) {
            if (position != 0) {
                isLoading = true;
                loadMoreListener.onLoadMore();
            }
        }
        if (getItemViewType(position) == TYPE_BOOK) {
            final ViewHolder viewHolder = ((ViewHolder) holder);

            String issueStatus=issueInfoList.get(position).getIssueStatus();
            viewHolder.llDragDrop.setVisibility(View.GONE);
            if(!issueStatus.equalsIgnoreCase("Open") &&
                    !issueStatus.equalsIgnoreCase("Close") &&
                    !issueStatus.equalsIgnoreCase("In Progress") &&
                    !issueStatus.equalsIgnoreCase("On Hold")){
                viewHolder.strip.setImageResource(R.drawable.perpal);
            }else{
                if(issueInfoList.get(position).getIssueStatus().equals("Open")){
                    viewHolder.strip.setImageResource(R.drawable.red);
                }

                if(issueInfoList.get(position).getIssueStatus().equals("Close")){
                    viewHolder.strip.setImageResource(R.drawable.green);
                }

                if(issueInfoList.get(position).getIssueStatus().equals("In Progress")){
                    viewHolder.strip.setImageResource(R.drawable.blue);
                }

                if(issueInfoList.get(position).getIssueStatus().equals("On Hold")){
                    viewHolder.strip.setImageResource(R.drawable.yellow);
                }
            }



            viewHolder.textViewLabelIssueListCreateDate.setEllipsize(TextUtils.TruncateAt.END);
            viewHolder.textViewLabelIssueListCreateDate.setSingleLine(true);

            viewHolder.textViewLabelIssueListDueDate.setEllipsize(TextUtils.TruncateAt.END);
            viewHolder.textViewLabelIssueListDueDate.setSingleLine(true);

            viewHolder.textViewLabelIssueListAssignTo.setEllipsize(TextUtils.TruncateAt.END);
            viewHolder.textViewLabelIssueListAssignTo.setSingleLine(true);

          /*  //change label
            viewHolder.textViewLabelIssueListCreateDate.setText(obj.getLabelRasidDate());
            viewHolder.textViewLabelIssueListDueDate.setText(obj.getLabelDueDate());
            viewHolder.textViewLabelIssueListAssignTo.setText(obj.getLabelAssignTo());
*/
            //change label
            viewHolder.textViewLabelIssueListCreateDate.setText(context.getString(R.string.raised_date));
            viewHolder.textViewLabelIssueListDueDate.setText(context.getString(R.string.due_date));
            viewHolder.textViewLabelIssueListAssignTo.setText(context.getString(R.string.Assign_to_general));


            //change date format
            //String issueCreateDate= Util.getDateWithFormat(obj.getLabelDateFormat(),issueInfoList.get(position).getIssueDateRaised());
            //String issueDueDate= Util.getDateWithFormat(obj.getLabelDateFormat(),issueInfoList.get(position).getIssueDateFix());


            Log.d("data","issue cre date = "+issueInfoList.get(position).getIssueDateRaised());
            Log.d("data","issue fix date = "+issueInfoList.get(position).getIssueDateFix());
            String issueCreateDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),issueInfoList.get(position).getIssueDateRaised());
            String issueDueDate= Util.changeDateWithFormat(obj.getLabelDateFormat(),issueInfoList.get(position).getIssueDateFix());

            viewHolder.textViewIssueTitle.setText(issueInfoList.get(position).getIssueTitle());
            viewHolder.textViewIssueCreatDate.setText(issueCreateDate);
            viewHolder.textViewIssueDueDate.setText(issueDueDate);
            viewHolder.textViewIssueAssignToVal.setText(issueInfoList.get(position).getIssueAssignTo());
            viewHolder.textViewIssueStatusVal.setText(issueInfoList.get(position).getIssueStatus());


            try {
                if(Util.isEmptyString(issueInfoList.get(position).getIssueReference())){
                    viewHolder.textViewLabelIssueListReferenceNumber.setVisibility(View.GONE);
                    viewHolder.textViewIssueReferenceNumberVal.setVisibility(View.GONE);

                }else {
                    viewHolder.textViewIssueReferenceNumberVal.setText(issueInfoList.get(position).getIssueReference());
                    viewHolder.textViewLabelIssueListReferenceNumber.setVisibility(View.VISIBLE);
                    viewHolder.textViewIssueReferenceNumberVal.setVisibility(View.VISIBLE);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            //File file = new File(Environment.getExternalStorageDirectory()+"/Site Inspection/"+issueInfoList.get(position).getIssueImageOneName());


            //  Log.d("data ","image path "+path+" "+position);
            if(issueInfoList.get(position).getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {

                viewHolder.projctImage.setImageResource(R.drawable.no_image);

            }else{
                String path=issueInfoList.get(position).getIssueImagePathOne()+"/"+issueInfoList.get(position).getIssueImageOneName();
                Bitmap bitmap= null;
                try {
                    bitmap = getImageFileFromSDCard(path);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if(!(bitmap ==null)){
                    viewHolder.projctImage.setImageBitmap(bitmap);
                }else{
                    viewHolder.projctImage.setImageResource(R.drawable.no_image);
                }

            }
            /*Glide.with(context)// Download image from server set into categoryImage view
                    .load(file)
                    .placeholder(R.drawable.no_image)
                    .centerCrop()
                    .into(viewHolder.projctImage);*/


            viewHolder.llContextMenu.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
                @Override
                public void onClick(View view) {
                    //Log.e("pos",""+categoryInfoList.get(position));
                    if (issueListListener != null)
                        issueListListener.issueEditDelete(issueInfoList.get(position), viewHolder.llContextMenu,position);
                }
            });



            //Log.e("book",""+bookInfoList.get(position).getPrice());*/



            viewHolder.issueAdapterRow.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
                @Override
                public void onClick(View view) {
                    if (issueListListener != null) {
                        issueListListener.issueDetail(issueInfoList.get(position));
                        //Log.e("pos",""+categoryInfoList.get(position));
                    }
                }
            });

           /*  viewHolder.bookType.setOnClickListener(new View.OnClickListener() {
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
        if (issueInfoList != null) {
            return issueInfoList.size();
        }
        return 0;
    }

    @NonNull
    @Override
    public String getSectionName(int position) {
        return String.valueOf(issueInfoList.get(position).getIssueTitle().charAt(0));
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

        @BindView(R.id.textView_IssueReferenceNumberVal)
        TextView textViewIssueReferenceNumberVal;

        @BindView(R.id.textViewLabelIssueListReferenceNumber)
        TextView textViewLabelIssueListReferenceNumber;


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

    public interface IssueListListener {
        void bookInfo(Project projectInfo);
        void itemClick(int position, View view, List<Project> projectInfoList);

        void issueEditDelete(Issue issue, LinearLayout llContextMenu, int position);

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
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        bitmap = BitmapFactory.decodeStream(fis);
        return bitmap;
    }
}
