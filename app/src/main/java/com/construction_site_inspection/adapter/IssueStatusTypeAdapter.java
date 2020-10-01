package com.construction_site_inspection.adapter;


import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.model.ManageStatus;

import java.util.ArrayList;
import java.util.List;

public class IssueStatusTypeAdapter extends ArrayAdapter<ManageStatus> {
    int groupid;
    Activity context;
    ArrayList<ManageStatus> list;
    LayoutInflater inflater;
    public IssueStatusTypeAdapter(Activity context, int groupid, int id, List<ManageStatus>
            list){
        super(context,id,list);
        this.list= (ArrayList<ManageStatus>) list;
        inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.groupid=groupid;
    }

    public View getView(int position, View convertView, ViewGroup parent ){
        View itemView=inflater.inflate(groupid,parent,false);
            TextView textView=(TextView)itemView.findViewById(R.id.textView_IssueType);
            textView.setText(list.get(position).getName());


        return itemView;
    }

    public View getDropDownView(int position, View convertView, ViewGroup
            parent){
        return getView(position,convertView,parent);

    }
}