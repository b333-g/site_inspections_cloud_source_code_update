package com.cloud_site_inspection.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.cloud_site_inspection.R;
import com.cloud_site_inspection.model.Issue;

import java.util.List;

public class IssueAssignToAdapter extends ArrayAdapter<Issue> {
    int mGroupId;
    List<Issue> mIssuesList;
    LayoutInflater inflater;

    public IssueAssignToAdapter(Activity context, int groupId, int id, List<Issue> list) {
        super(context, id, list);
        mIssuesList = list;
        mGroupId = groupId;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @NonNull
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View itemView = inflater.inflate(mGroupId, parent, false);
        TextView textView = (TextView) itemView.findViewById(R.id.textView_IssueType);
        if (!mIssuesList.get(position).getIssueAssignTo().equalsIgnoreCase("Select one")) {
            textView.setText(mIssuesList.get(position).getIssueAssignTo());
        }
        return itemView;
    }

    public View getDropDownView(int position, View convertView, @NonNull ViewGroup parent) {
        return getView(position, convertView, parent);
    }
}