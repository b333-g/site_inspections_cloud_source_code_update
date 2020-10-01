package com.construction_site_inspection.adapter;


import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.model.Issue;

import java.util.ArrayList;
import java.util.List;

public class IssueAssignToAdapter extends ArrayAdapter<Issue> {
    int groupid;
    Activity context;
    ArrayList<Issue> list;
    LayoutInflater inflater;
    public IssueAssignToAdapter(Activity context, int groupid, int id, List<Issue>
            list){
        super(context,id,list);
        this.list= (ArrayList<Issue>) list;
        inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.groupid=groupid;
    }

    public View getView(int position, View convertView, ViewGroup parent ){
        View itemView=inflater.inflate(groupid,parent,false);
        TextView textView=(TextView)itemView.findViewById(R.id.textView_IssueType);
        if(list.get(position).getIssueAssignTo().equalsIgnoreCase("Select one")){

        }else{
            textView.setText(list.get(position).getIssueAssignTo());

        }
        /*if(position==0){

        }else{
            textView.setText(list.get(position).getIssueAssignTo());
        }*/

        return itemView;
    }

    public View getDropDownView(int position, View convertView, ViewGroup
            parent){
        return getView(position,convertView,parent);

    }
}