package com.construction_site_inspection.adapter;


import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.model.ManageTag;

import java.util.ArrayList;
import java.util.List;

public class IssueManageTagAdapter extends ArrayAdapter<ManageTag> {
    int groupid;
    Activity context;
    ArrayList<ManageTag> list;
    LayoutInflater inflater;
    public IssueManageTagAdapter(Activity context, int groupid, int id, List<ManageTag>
            list){
        super(context,id,list);
        this.list= (ArrayList<ManageTag>) list;
        inflater=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.groupid=groupid;
    }

    public View getView(int position, View convertView, ViewGroup parent ){
        View itemView=inflater.inflate(groupid,parent,false);
        TextView textView=(TextView)itemView.findViewById(R.id.textView_ManageTagType);
        textView.setText(list.get(position).getName());


        return itemView;
    }

    public View getDropDownView(int position, View convertView, ViewGroup
            parent){
        return getView(position,convertView,parent);

    }
}