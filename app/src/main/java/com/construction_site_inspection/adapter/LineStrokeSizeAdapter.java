package com.construction_site_inspection.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.construction_site_inspection.R;


public class LineStrokeSizeAdapter extends BaseAdapter {

    private int[] images = {R.drawable.line_1, R.drawable.line_2, R.drawable.line_3};

    @Override
    public int getCount() {
        return images.length;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        View itemView = view;
        ViewHolder holder;

        if(view == null){

            itemView = LayoutInflater.from(viewGroup.getContext())
                    .inflate(R.layout.spinner_row, viewGroup, false);

            holder = new ViewHolder();
            holder.lineStrokeImage = itemView.findViewById(R.id.spinner_image);
            itemView.setTag(holder);
        }else{
            holder = (ViewHolder)itemView.getTag();
        }

        holder.lineStrokeImage.setImageResource(images[i]);

        return itemView;
    }

    private static class ViewHolder{
        ImageView lineStrokeImage;
    }
}
