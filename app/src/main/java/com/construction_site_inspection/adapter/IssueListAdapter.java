package com.construction_site_inspection.adapter;


import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.helper.ItemTouchHelper;
import android.text.TextUtils;
import android.util.Log;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.util.SwipeAndDragHelper;
import com.construction_site_inspection.R;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.model.Issue;
import com.construction_site_inspection.model.Project;
import com.construction_site_inspection.util.Util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class IssueListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements SwipeAndDragHelper.ActionCompletionContract {
    private static final int HEADER = 0;
    private static final int ITEM = 1;
    private IssueListListener issueListListener;
    private List<Issue> issueList;
    private ItemTouchHelper touchHelper;
    Project projectInfo;

    Context context;
    GeneralCustomization obj;

    public IssueListAdapter(Context context, Project projectInfo) {   // Provide a suitable constructor (depends on the kind of dataset)
        this.context = context;
        this.projectInfo = projectInfo;
    }


    public void setListener(IssueListListener issueListListener) {
        this.issueListListener = issueListListener;
    }

    public void setIssueInfoList(List<Issue> issueInfoList, GeneralCustomization obj) {
        issueList = new ArrayList<>();
        issueList=issueInfoList;
        this.obj = obj;
    }

    public void setTouchHelper(ItemTouchHelper touchHelper) {
        this.touchHelper = touchHelper;
        Log.d("data", "setTouchHelper");
    }

    // Create new views (invoked by the layout manager)
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case HEADER:
                View viewHeader = inflater.inflate(R.layout.layout_header, parent, false);
                viewHolder = new Header(viewHeader);
                break;
            case ITEM:
                View viewItem = inflater.inflate(R.layout.issue_list_row, parent, false);
                viewHolder = new ViewHolder(viewItem);
                break;
        }
        return viewHolder;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder,  final int position) {
        Log.e("pos", "" + position);
        final Issue issueInfo = issueList.get( position);
        switch (getItemViewType(position)) {
            case HEADER:
                final Header headerViewHolder = ((Header) holder);
                int count = LocalDatabase.getInstance().getIssueCount(projectInfo.getProjectId());
                if (!(count == 0)) {
                    headerViewHolder.textViewTotalIssue.setText(String.valueOf(count));
                } else {
                    headerViewHolder.textViewTotalIssue.setText("0");

                }

                String projectCreationDateFormet = Util.getDateWithFormat(obj.getLabelDateFormat(), projectInfo.getDate());
                headerViewHolder.textViewLabelTotalIssue.setEllipsize(TextUtils.TruncateAt.END);
                headerViewHolder.textViewLabelTotalIssue.setSingleLine(true);
                headerViewHolder.textViewLabelTotalIssue.setText(context.getString(R.string.total)+" " + obj.getLabelIssueLabelPlural());

                headerViewHolder.textViewProjectDateVal.setText(projectCreationDateFormet);
                headerViewHolder.textViewProjectNameVal.setText(projectInfo.getProjectName());
                //textViewProjectDateVal.setText(projectInfo.getDate());
                headerViewHolder.textViewProjectId.setText(projectInfo.getProjectSiteId());

                headerViewHolder.textViewProjectDisVal.setText(projectInfo.getProjectDis());
                headerViewHolder.textViewProjectLocationVal.setText(projectInfo.getProjectLocation());

                String pathProjectImage = projectInfo.getProjectImagePath() + "/" + projectInfo.getProjectImageName();
               // Log.d("data", "image path " + pathProjectImage);

                Bitmap bitmapProjectImage = getImageFileFromSDCard(pathProjectImage);
                if (!(bitmapProjectImage == null)) {
                    headerViewHolder.imageViewProjectImageDetail.setImageBitmap(bitmapProjectImage);
                } else {
                    headerViewHolder.imageViewProjectImageDetail.setImageResource(R.drawable.no_image);
                }

                headerViewHolder.llZoomImage1.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
                    @Override
                    public void onClick(View view) {
                        if (issueListListener != null) {
                            issueListListener.zoomProjectImage(headerViewHolder.imageViewProjectImageDetail);
                        }
                    }
                });

                break;

            case ITEM:


                final ViewHolder viewHolder = ((ViewHolder) holder);

                String issueStatus = issueInfo.getIssueStatus();
                if (!issueStatus.equalsIgnoreCase("Open") &&
                        !issueStatus.equalsIgnoreCase("Close") &&
                        !issueStatus.equalsIgnoreCase("In Progress") &&
                        !issueStatus.equalsIgnoreCase("On Hold")) {

                    viewHolder.strip.setImageResource(R.drawable.perpal);
                } else {
                    if (issueList.get( position).getIssueStatus().equals("Open")) {
                        viewHolder.strip.setImageResource(R.drawable.red);
                    }

                  else if (issueInfo.getIssueStatus().equals("Close")) {
                        viewHolder.strip.setImageResource(R.drawable.green);
                    }

                   else if (issueInfo.getIssueStatus().equals("In Progress")) {
                        viewHolder.strip.setImageResource(R.drawable.blue);
                    }

                    else if (issueInfo.getIssueStatus().equals("On Hold")) {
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
                viewHolder.textViewLabelIssueListAssignTo.setText(obj.getLabelAssignTo());*/

                //change label
                viewHolder.textViewLabelIssueListCreateDate.setText(context.getString(R.string.raised_date));
                viewHolder.textViewLabelIssueListDueDate.setText(context.getString(R.string.due_date));
                viewHolder.textViewLabelIssueListAssignTo.setText(context.getString(R.string.Assign_to_general));


                //change date format
                //String issueCreateDate= Util.getDateWithFormat(obj.getLabelDateFormat(),issueInfoList.get(position).getIssueDateRaised());
                //String issueDueDate= Util.getDateWithFormat(obj.getLabelDateFormat(),issueInfoList.get(position).getIssueDateFix());
                String issueCreateDate = Util.changeDateWithFormat(obj.getLabelDateFormat(), issueList.get( position).getIssueDateRaised());
                String issueDueDate = Util.changeDateWithFormat(obj.getLabelDateFormat(), issueList.get( position).getIssueDateFix());

                viewHolder.textViewIssueTitle.setText(issueList.get( position).getIssueTitle());
                viewHolder.textViewIssueCreatDate.setText(issueCreateDate);
                viewHolder.textViewIssueDueDate.setText(issueDueDate);
                viewHolder.textViewIssueAssignToVal.setText(issueList.get( position).getIssueAssignTo());
                viewHolder.textViewIssueStatusVal.setText(issueList.get( position).getIssueStatus());

                if(!issueInfo.getIssueReference().isEmpty() && issueList.get(position).getIssueReference() != null && !issueList.get(position).getIssueReference().equals("null")){
                    viewHolder.textViewIssueReferenceNumberVal.setText(issueList.get(position).getIssueReference());
                }else{
                    viewHolder.textViewLabelIssueListReferenceNumber.setVisibility(View.GONE);
                    viewHolder.textViewIssueReferenceNumberVal.setVisibility(View.GONE);
                }

//                String path = issueInfo.getIssueImagePathOne() + "/" + issueInfo.getIssueImageOneName();
//                if (issueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
//                    viewHolder.projctImage.setImageResource(R.drawable.no_image);
//                } else {
//                    Bitmap bitmap = getImageFileFromSDCard(path);
//                    if (!(bitmap == null)) {
//                        viewHolder.projctImage.setImageBitmap(bitmap);
//                    } else {
//                        viewHolder.projctImage.setImageResource(R.drawable.no_image);
//                    }
//
//                }


                Log.d("data", "image path " + issueList.get( position).getIssueTitle());
                Log.d("data", "image path " + issueInfo.getIssueImageOneName());

                if(issueInfo.getIssueImageOneName().equalsIgnoreCase("issueImageOne")){
                    viewHolder.projctImage.setImageResource(R.drawable.no_image);
                }else{

                    String path=issueInfo.getIssueImagePathOne()+"/"+issueInfo.getIssueImageOneName();
                    Bitmap bitmap=getImageFileFromSDCard(path);
                    if(!(bitmap ==null)){
                        viewHolder.projctImage.setImageBitmap(bitmap);
                    }else{
                        viewHolder.projctImage.setImageResource(R.drawable.no_image);
                    }

                }

                viewHolder.llDragDrop.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent event) {
                        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                            touchHelper.startDrag((ViewHolder) viewHolder);
                            viewHolder.setIsRecyclable(true);
                            viewHolder.llDragDrop.setOnDragListener(onDrag);
                        }
                        return false;
                    }
                });

            /*Glide.with(context)// Download image from server set into categoryImage view
                    .load(file)
                    .placeholder(R.drawable.no_image)
                    .centerCrop()
                    .into(viewHolder.projctImage);*/


                viewHolder.llContextMenu.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
                    @Override
                    public void onClick(View view) {
                        if (issueListListener != null)
                            issueListListener.issueEditDelete(issueInfo, viewHolder.llContextMenu,  position);
                    }
                });
                viewHolder.issueAdapterRow.setOnClickListener(new View.OnClickListener() { // Set onClick listener on view
                    @Override
                    public void onClick(View view) {
                        if (issueListListener != null) {
                            issueListListener.issueDetail(issueInfo);
                        }
                    }
                });
                break;

        }

    }


    @Override
    public int getItemCount() {
        return issueList == null ? 0 : issueList.size();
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
            Issue targetUser = issueList.get(oldPosition);
            issueList.remove(oldPosition);
            issueList.add(newPosition, targetUser);
            Issue issueIdDrag = issueList.get(oldPosition);
            Issue issueIdDrop = issueList.get(newPosition);
            //Log.d("data", "l3  drag " + issueIdDrag.issue.getIssueTitle() + " " + issueIdDrag.issue.getIssueCategory() + " " + issueIdDrag.issue.getIssueSubCategory());
            //Log.d("data", "l3  drop " + issueIdDrop.issue.getIssueTitle() + " " + issueIdDrop.issue.getIssueCategory() + " " + issueIdDrop.issue.getIssueSubCategory());
                    /*String subCate=issueIdDrag.issue.getIssueSubCategory();
                    int subCateOrderId=issueIdDrag.issue.getIssueSubCategoryOrderId();
*/
            LocalDatabase.getInstance().updateIssueOrderId(oldPosition, issueIdDrag, newPosition, issueIdDrop);
            notifyItemMoved(oldPosition, newPosition);
            //notifyDataSetChanged();
        } catch (Exception e) {

        }
    }

    @Override
    public void onViewSwiped(int position) {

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

        @BindView(R.id.textView_IssueReferenceNumberVal)
        TextView textViewIssueReferenceNumberVal;

        @BindView(R.id.textViewLabelIssueListReferenceNumber)
        TextView textViewLabelIssueListReferenceNumber;


        public ViewHolder(View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }


    public interface IssueListListener {
        void issueEditDelete(Issue issue, LinearLayout llContextMenu, int position);

        void issueDetail(Issue issue);

        void zoomProjectImage(ImageView imageViewProjectImageDetail);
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

    // Define Drag Listener:
    final View.OnDragListener onDrag = new View.OnDragListener() {


        @Override
        public boolean onDrag(View view, DragEvent dragEvent) {
            int action = dragEvent.getAction();
            View viewSource = (View) dragEvent.getLocalState();
            switch (action) {
                case DragEvent.ACTION_DRAG_STARTED:
                    break;
                case DragEvent.ACTION_DRAG_ENTERED:

                    break;
                case DragEvent.ACTION_DRAG_LOCATION:

                    return false;
                case DragEvent.ACTION_DRAG_EXITED:

                    break;
                case DragEvent.ACTION_DROP:

                    break;
                default:
                    break;
            }

            return true;
        }
    };
}
