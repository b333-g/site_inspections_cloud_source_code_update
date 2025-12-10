package com.cloud_site_inspection.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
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
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Issue;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.Util;
import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

import static android.content.Context.MODE_APPEND;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

public class IssueListAdapterForAllIssue extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements FastScrollRecyclerView.SectionedAdapter {
    private final int TYPE_BOOK = 1;
    private final int TYPE_LOAD = 0;
    Context context;
    GeneralCustomization obj;
    SharedPreferences sh;
    private IssueListListener issueListListener;
    private List<Issue> issueInfoList;
    private OnLoadMoreListener loadMoreListener;
    private ItemTouchHelper touchHelper;
    private boolean isLoading = false,
            isMoreDataAvailable = true;


    public IssueListAdapterForAllIssue(Context context) {   // Provide a suitable constructor (depends on the kind of dataset)
        this.context = context;
    }

    // Provide listener on every view
    // Provide listener on every view

    public void setListener(IssueListListener issueListListener) {
        this.issueListListener = issueListListener;
    }

    public void setIssueInfoList(List<Issue> issueInfoList, GeneralCustomization obj) {
        this.issueInfoList = issueInfoList;
        this.obj = obj;
    }

    public void setTouchHelper(ItemTouchHelper touchHelper) {
        this.touchHelper = touchHelper;
        LogUtil.printLog("data", "setTouchHelper");
    }

    // Create new views (invoked by the layout manager)
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;
        //Configuration config = context.getResources().getConfiguration();
        if (viewType == TYPE_BOOK) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.issue_list_row, parent, false);
        }
        return new ViewHolder(view);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @SuppressLint("WrongConstant")
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, @SuppressLint("RecyclerView") final int position) {

        LogUtil.printLog("pos", "" + position);
        if (position >= getItemCount() - 1 && isMoreDataAvailable && !isLoading && loadMoreListener != null) {
            if (position != 0) {
                isLoading = true;
                loadMoreListener.onLoadMore();
            }
        }

        sh = context.getSharedPreferences("SnagGlideBitmap",
                MODE_APPEND);

        if (getItemViewType(position) == TYPE_BOOK) {
            final ViewHolder viewHolder = ((ViewHolder) holder);

            String issueStatus = issueInfoList.get(position).getIssueStatus();
            viewHolder.llDragDrop.setVisibility(View.GONE);
            if (!issueStatus.equalsIgnoreCase("Open") &&
                    !issueStatus.equalsIgnoreCase("Close") &&
                    !issueStatus.equalsIgnoreCase("In Progress") &&
                    !issueStatus.equalsIgnoreCase("On Hold")) {
                viewHolder.strip.setImageResource(R.drawable.perpal);
            } else {
                if (issueInfoList.get(position).getIssueStatus().equals(context.getString(R.string.open))) {
                    viewHolder.strip.setImageResource(R.drawable.red);
                }

                if (issueInfoList.get(position).getIssueStatus().equals(context.getString(R.string.close))) {
                    viewHolder.strip.setImageResource(R.drawable.green);
                }

                if (issueInfoList.get(position).getIssueStatus().equals(context.getString(R.string.in_progress))) {
                    viewHolder.strip.setImageResource(R.drawable.blue);
                }

                if (issueInfoList.get(position).getIssueStatus().equals(context.getString(R.string.on_hold))) {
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
            viewHolder.textViewLabelIssueListCreateDate.setText(obj.getLabelRasidDate());
            viewHolder.textViewLabelIssueListDueDate.setText(obj.getLabelDueDate());
            viewHolder.textViewLabelIssueListAssignTo.setText(obj.getLabelAssignTo());


            //change date format
            String issueCreateDate= Util.getDateWithFormat(obj.getLabelDateFormat(),issueInfoList.get(position).getIssueDateRaised());
            String issueDueDate= Util.getDateWithFormat(obj.getLabelDateFormat(),issueInfoList.get(position).getIssueDateFix());


//            String issueCreateDate = Util.convertDateDDMMYY(obj.getLabelDateFormat(), issueInfoList.get(position).getIssueDateRaised());
//            String issueDueDate = Util.convertDateDDMMYY(obj.getLabelDateFormat(), issueInfoList.get(position).getIssueDateFix());

            viewHolder.textViewIssueTitle.setText(issueInfoList.get(position).getIssueTitle());
            viewHolder.textViewIssueCreatDate.setText(issueCreateDate);
            viewHolder.textViewIssueDueDate.setText(issueDueDate);
            viewHolder.textViewIssueAssignToVal.setText(issueInfoList.get(position).getIssueAssignTo());
            viewHolder.textViewIssueStatusVal.setText(issueInfoList.get(position).getIssueStatus());

            //File file = new File(Environment.getExternalStorageDirectory()+"/Site Inspection/"+issueInfoList.get(position).getIssueImageOneName());
            //  Log.d("data ","image path "+path+" "+position);
            // if(issueInfoList.get(position).getIssueImageOneName().equalsIgnoreCase("issueImageOne")) {
            // viewHolder.projctImage.setImageResource(R.drawable.no_image);

            String imageOneEdit = sh.getString("image1", "");
            if (issueInfoList.get(position).getIssueImagePathOne() != null) {
                if (issueInfoList.get(position).getIssueImagePathOne().length() > 4) {
                    String str1 = issueInfoList.get(position).getIssueImagePathOne().substring(0, 4);
                    String path = issueInfoList.get(position).getIssueImagePathOne() + "/" + issueInfoList.get(position).getIssueImageOneName();
                    Bitmap bitmap = getImageFileFromSDCard(path);

                    if (bitmap == null) {
                        if (str1.equals("http")) {
                            Glide.with(context)
                                    .load(issueInfoList.get(position).getIssueImagePathOne())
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
                            byte[] decodedString = Base64.decode(imageOneEdit, Base64.DEFAULT);
                            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                            viewHolder.projctImage.setImageBitmap(decodedByte);
                            viewHolder.progressBar.setVisibility(View.GONE);
                        }
                    } else {
                        viewHolder.projctImage.setImageBitmap(bitmap);
                        viewHolder.progressBar.setVisibility(View.GONE);
                    }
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
                        issueListListener.issueEditDelete(issueInfoList.get(position), viewHolder.llContextMenu, position);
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
        if (position == 0) {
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

    public void setMoreDataAvailable(boolean moreDataAvailable) {
        isMoreDataAvailable = moreDataAvailable;
    }

    /* notifyDataSetChanged is final method so we can't override it
       call adapter.notifyDataChanged(); after update the list*/
    public void notifyDataChanged() {
        notifyDataSetChanged();
        isLoading = false;
    }

    public void setLoadMoreListener(OnLoadMoreListener loadMoreListener) {
        this.loadMoreListener = loadMoreListener;
    }

    private Bitmap getImageFileFromSDCard(String filename) {
        Bitmap bitmap = null;
        File file = new File(String.valueOf(filename));
        if (file.exists()) {
            try {
                FileInputStream fis = new FileInputStream(file);
                bitmap = BitmapFactory.decodeStream(fis);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
        return bitmap;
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
    public void setNewList(List<Issue> lstRanking) {
        this.issueInfoList = lstRanking;
        notifyDataChanged();
    }
    //Loading View
    public static class LoadHolder extends RecyclerView.ViewHolder {
        public LoadHolder(View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }
}
