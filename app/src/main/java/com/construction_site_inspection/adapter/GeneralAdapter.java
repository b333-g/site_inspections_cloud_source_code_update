package com.construction_site_inspection.adapter;


import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.model.ItemDataIssueStatusType;

import java.util.ArrayList;

public class GeneralAdapter extends ArrayAdapter<ItemDataIssueStatusType> {
    int groupid;
    Activity context;
    ArrayList<ItemDataIssueStatusType> list;
    LayoutInflater inflater;
    public GeneralAdapter(Activity context, int groupid, int id, ArrayList<ItemDataIssueStatusType>
            list){
        super(context,id,list);
        this.list=list;
        inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.groupid=groupid;
    }

    public View getView(int position, View convertView, ViewGroup parent ){
        View itemView=inflater.inflate(groupid,parent,false);
        TextView textView=(TextView)itemView.findViewById(R.id.textView_IssueType);
        textView.setText(list.get(position).getText());


        return itemView;
    }

    public View getDropDownView(int position, View convertView, ViewGroup
            parent){
        return getView(position,convertView,parent);

    }
}