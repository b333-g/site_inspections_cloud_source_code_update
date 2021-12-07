package com.construction_site_inspection.adapter;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v7.app.AlertDialog;
import android.text.Editable;
import android.text.Selection;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.fragment.AddNewIssueFragment;
import com.construction_site_inspection.fragment.EditIssue;
import com.construction_site_inspection.model.ManageTag;
import com.construction_site_inspection.util.Util;

import java.util.List;

/**
 * Created by neha on 4/4/18.
 */

public class ManageTagAdapter extends ArrayAdapter<ManageTag> {

    public static boolean tagEdit;
    //the list values in the List of type hero
    List<ManageTag> manageTagList;

    //activity context
    Context context;
    Fragment fragment;

    //the layout resource file for the list items
    int resource;

    PopupWindow popup;
    Point p;
    private  AlertDialog alert ;


    //constructor initializing the values
    public ManageTagAdapter(Context context, int resource, List<ManageTag> manageTagList) {
        super(context, resource, manageTagList);
        this.context = context;
        this.resource = resource;
        this.manageTagList = manageTagList;
    }

    public void setTagInfoList(List<ManageTag> manageTagList) {
        this.manageTagList = manageTagList;

    }

    //this will return the ListView Item as a View
    @NonNull
    @Override
    public View getView(final int position, @Nullable final View convertView, @NonNull ViewGroup parent) {

        //we need to get the view of the xml for our list item
        //And for this we need a layoutinflater
        LayoutInflater layoutInflater = LayoutInflater.from(context);

        //getting the view
        View view = layoutInflater.inflate(resource, null, false);

        //getting the view elements of the list from the view
        final TextView textViewName = view.findViewById(R.id.manageText);
        final LinearLayout ll_ContextMenu = view.findViewById(R.id.ll_ContextMenu);
        // final TextView textContext = view.findViewById(R.id.textContext);
        ImageView imageEdit = view.findViewById(R.id.imgEdit);
        ImageView imageDelete = view.findViewById(R.id.imgDelete);

        //getting the hero of the specified position
        final ManageTag manageTag = manageTagList.get(position);

        ll_ContextMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
              //  showContextMenu(ll_ContextMenu, manageTag,position);
                showdialog(ll_ContextMenu, manageTag,position);
            }
        });

        //adding values to the list item
        textViewName.setText(manageTag.getName());
        return view;
    }

    private void showdialog(LinearLayout llConextMenu,final ManageTag manageTag,final int position) {
        LinearLayout llPopUp1, llPopUp2,removediaolg;
        // Inflate the popup_layout.xml

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater layoutInflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = null;
        if (layoutInflater != null) {
            layout = layoutInflater.inflate(R.layout.manage_tag_context_menu2, null);
            builder.setView(layout);
            llPopUp1 = layout.findViewById(R.id.llOnePopup);
            llPopUp2 = layout.findViewById(R.id.llTwoPopup);
            removediaolg = layout.findViewById(R.id.removediaolg);

            llPopUp1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                    final int strTagId = manageTag.getId();
                    final String strTagName = manageTag.getName();
                    final Dialog dialog = new Dialog(getContext());
                    dialog.setContentView(R.layout.manage_tag_dialog);
                    dialog.setTitle("Title...");

                    // set the custom dialog components - text, image and button
                    Button btnSave = (Button) dialog.findViewById(R.id.save);
                    Button btnCancel = (Button) dialog.findViewById(R.id.cancel);
                    final TextView errorTagName=(TextView)dialog.findViewById(R.id.errorTagName);
                    final EditText edtManageTag = (EditText) dialog.findViewById(R.id.textManageTag);
                    edtManageTag.setText(strTagName);
                    int position = edtManageTag.length();
                    Editable etext = edtManageTag.getText();
                    Selection.setSelection(etext, position);

                    btnSave.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String strTagName = edtManageTag.getText().toString();
                            if(!strTagName.isEmpty()){
                                manageTag.setName(strTagName);
                                manageTag.setId(strTagId);

                                LocalDatabase.getInstance().editManageTag(manageTag);

                                dialog.dismiss();
                                notifyDataSetChanged();

                                updateAddNewIssueTagList();
                                updateEditIssueTagList();
                            }
                            else{
                                errorTagName.setText(R.string.enter_text);
                            }
                        }
                    });

                    btnCancel.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            dialog.dismiss();
                        }
                    });
                    dialog.show();
                }
            });


            llPopUp2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                    AlertDialog.Builder builder = new AlertDialog.Builder(context,R.style.MyDialogTheme);
                    builder.setTitle(context.getString(R.string.dialog_title));
                    builder.setMessage(context.getString(R.string.confirm_delete_msg)+" tag "+manageTag.getName()+"?");
                    String positiveText = context.getString(R.string.yes);
                    builder.setPositiveButton(positiveText,
                            new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // positive button logic
                                    Util.hideKeyBoard((Activity) context);
                                    int tagId = manageTag.getId();
                                    LocalDatabase.getInstance().deleteManageTag(tagId);
                                    dialog.dismiss();
                                    manageTagList.remove(position);
                                    notifyDataSetChanged();
                                    updateAddNewIssueTagList();
                                    updateEditIssueTagList();
                                }
                            });

                    String negativeText = context.getString(R.string.no);
                    builder.setNegativeButton(negativeText,
                            new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // negative button logic
                                    dialog.dismiss();
                                    // Util.hideKeyBoard(getActivity());
                                }
                            });

                    AlertDialog dialog = builder.create();
                    // display dialog
                    dialog.show();
                }
            });

            removediaolg.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alert.dismiss();
                }
            });
        }

        //Creating dialog box
        alert = builder.create();
        alert.show();



    }





    private void showPopup(final Context context, Point p, final ManageTag manageTag,final int position) {


        int popupWidth = 430;
        //int popupHeight = 260;
        LinearLayout llPopUp1, llPopUp2, llPopUp3;


        // Inflate the popup_layout.xml
        LayoutInflater layoutInflater = (LayoutInflater) this.context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = layoutInflater.inflate(R.layout.manage_tag_context_menu, null);

        // Creating the PopupWindow
        popup = new PopupWindow(this.context);
        popup.setContentView(layout);
        popup.setWidth(popupWidth);
       // popup.setHeight(popupHeight);
       // popup.setFocusable(true);
        popup.setOutsideTouchable(true);



        // Some offset to align the popup a bit to the right, and a bit down, relative to button's position.
        int OFFSET_X = 30;
        int OFFSET_Y = 30;

        // Clear the default translucent background
        popup.setBackgroundDrawable(new BitmapDrawable());

        // Displaying the popup at the specified location, + offsets.
        popup.showAtLocation(layout, Gravity.NO_GRAVITY, this.p.x + OFFSET_X, this.p.y + OFFSET_Y);
        llPopUp1 = (LinearLayout) layout.findViewById(R.id.llOnePopup);
        llPopUp2 = (LinearLayout) layout.findViewById(R.id.llTwoPopup);

        llPopUp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                final int strTagId = manageTag.getId();
                final String strOldTagName = manageTag.getName();
                Log.d("data",""+strOldTagName);
                final Dialog dialog = new Dialog(getContext());
                dialog.setContentView(R.layout.manage_tag_dialog);
                dialog.setTitle(context.getString(R.string.title___));

                // set the custom dialog components - text, image and button
                Button btnSave = (Button) dialog.findViewById(R.id.save);
                Button btnCancel = (Button) dialog.findViewById(R.id.cancel);
                final TextView errorTagName=(TextView)dialog.findViewById(R.id.errorTagName);

                final EditText edtManageTag = (EditText) dialog.findViewById(R.id.textManageTag);
                edtManageTag.setText(strOldTagName);
                int position = edtManageTag.length();
                Editable etext = edtManageTag.getText();
                Selection.setSelection(etext, position);

                btnSave.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String strTagName = edtManageTag.getText().toString();

                        if(!strTagName.isEmpty()){
                            manageTag.setName(strTagName);
                            manageTag.setId(strTagId);
                            LocalDatabase.getInstance().editManageTag(manageTag);
                            LocalDatabase.getInstance().updateManageTagOfAllIssue(strTagName,strOldTagName);
                            dialog.dismiss();
                            notifyDataSetChanged();
                            updateAddNewIssueTagList();
                            updateEditIssueTagList();
                        }else{
                            errorTagName.setText(R.string.enter_text);
                        }
                    }
                });

                btnCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });
                dialog.show();



            }
        });


        llPopUp2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                AlertDialog.Builder builder = new AlertDialog.Builder(context,R.style.MyDialogTheme);
                builder.setTitle(context.getString(R.string.dialog_title));
                builder.setMessage(context.getString(R.string.confirm_delete_msg)+" "+R.string.tag+" "+manageTag.getName()+"?");
                String positiveText = context.getString(R.string.yes);
                builder.setPositiveButton(positiveText,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // positive button logic
                                Util.hideKeyBoard((Activity) context);
                                int tagId = manageTag.getId();
                                String strTagName="Not Applicable";
                                final String strOldTagName = manageTag.getName();

                                LocalDatabase.getInstance().deleteManageTag(tagId);
                                LocalDatabase.getInstance().updateManageTagOfAllIssue(strTagName,strOldTagName);
                                dialog.dismiss();
                                manageTagList.remove(position);
                                notifyDataSetChanged();
                                updateAddNewIssueTagList();
                                updateEditIssueTagList();
                            }
                        });

                String negativeText = context.getString(R.string.no);
                builder.setNegativeButton(negativeText,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // negative button logic
                                dialog.dismiss();
                                // Util.hideKeyBoard(getActivity());
                            }
                        });

                AlertDialog dialog = builder.create();
                // display dialog
                dialog.show();
            }
        });
    }

    private void updateEditIssueTagList() {
        FragmentManager fm = ((FragmentActivity)context).getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for(int i=0;i<fragments.size() - 1;i++){
                Fragment frag = fragments.get(i);
                if(frag != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if(frag instanceof EditIssue) {
                        // do something
                        ((EditIssue) frag).setItemInIssueCategoryTypeSpinner();
                        break;
                    }
                }
            }
        }


    }

    private void updateAddNewIssueTagList() {
        FragmentManager fm = ((FragmentActivity)context).getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for(int i=0;i<fragments.size() - 1;i++){
                Fragment frag = fragments.get(i);
                if(frag != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if(frag instanceof AddNewIssueFragment) {
                        // do something
                        ((AddNewIssueFragment) frag).setItemInIssueCategoryTypeSpinner();
                        break;
                    }
                }
            }
        }
    }


    private void showContextMenu( LinearLayout llConextMenu, ManageTag manageTag,final int position) {
        int[] location = new int[2];
        llConextMenu.getLocationOnScreen(location);
        //Initialize the Point with x, and y positions
        p = new Point();
        p.x = location[0];
        p.y = location[1];

        if (popup == null) {
            showPopup(context, p, manageTag,position);

        } else {
            showPopup(context, p, manageTag,position);
        }
    }
}



