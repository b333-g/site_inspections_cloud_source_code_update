package com.construction_site_inspection.adapter;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.model.Setting;

import java.util.List;

/**
 * Created by neha on 4/4/18.
 */

public class SettingAdapter extends ArrayAdapter<Setting> {

    //the list values in the List of type hero
    List<Setting> settingList;

    //activity context
    Context context;

    //the layout resource file for the list items
    int resource;

    //constructor initializing the values
    public SettingAdapter(Context context, int resource, List<Setting> settingList) {
        super(context, resource, settingList);
        this.context = context;
        this.resource = resource;
        this.settingList = settingList;
    }

    //this will return the ListView Item as a View
    @NonNull
    @Override
    public View getView(final int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        //we need to get the view of the xml for our list item
        //And for this we need a layoutinflater
        LayoutInflater layoutInflater = LayoutInflater.from(context);

        //getting the view
        View view = layoutInflater.inflate(resource, null, false);

        //getting the view elements of the list from the view
        ImageView imageView = view.findViewById(R.id.settingImage);
        TextView textViewName = view.findViewById(R.id.settingText);

        //getting the hero of the specified position
        Setting setting = settingList.get(position);

        //adding values to the list item
        imageView.setImageDrawable(context.getResources().getDrawable(setting.getImage()));
        textViewName.setText(setting.getName());


        //finally returning the view
        return view;
    }
}