package com.construction_site_inspection.custom;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.RadioButton;
import android.widget.TextView;

import com.construction_site_inspection.R;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.util.UserPreferences;

import java.util.List;

public class ChooseLanguageDialog extends Dialog {
    Context context;
    List<String> searchedValues;
    RecyclerView recyclerSearchable;

    OnItemSelectedListener mListener;

    SearchableAdapter searchableAdapter;
    int selectedIndex = 0;
    int selectedLanguage = 0;
    boolean isFinal = false;

    TextView btnOk;

    public ChooseLanguageDialog(Context context, List<String> searchableValues, OnItemSelectedListener mListener) {
        super(context);
        this.context = context;
        this.searchedValues = searchableValues;
        this.mListener = mListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_dialog_choose_language);
        getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        recyclerSearchable = findViewById(R.id.recyclerSearchable);
        btnOk = findViewById(R.id.btnOk);
        searchableAdapter = new SearchableAdapter();

        recyclerSearchable.setLayoutManager(new LinearLayoutManager(context));
        recyclerSearchable.setAdapter(searchableAdapter);

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mListener.onItemSelected(selectedIndex, true);
                isFinal = true;
                dismiss();
            }
        });

    }

    class SearchableAdapter extends RecyclerView.Adapter<SearchableAdapter.ViewHolder> {
        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.layout_choose_language_item, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull final ViewHolder holder, @SuppressLint("RecyclerView") final int position) {
            holder.tvSearchableValue.setText(searchedValues.get(position));

            if (UserPreferences.getBooleanValue(Constant.IS_LANGUAGE_CHOOSE, false)) {
                String countrycode = UserPreferences.getKeyLanguageCode();
                 if (countrycode.equalsIgnoreCase("ar")) {    // Arabic
                    selectedLanguage = 0;
                    selectedIndex = 0;
                }
                else if (countrycode.equalsIgnoreCase("nl")) {      // Dutch
                    selectedLanguage = 1;
                    selectedIndex = 1;
                } else if (countrycode.equalsIgnoreCase("en")) {    // English
                    selectedLanguage = 2;
                    selectedIndex = 2;
                } else if (countrycode.equalsIgnoreCase("fr")) {    // French
                    selectedLanguage = 3;
                    selectedIndex = 3;
                } else if (countrycode.equalsIgnoreCase("de")) {    // German
                    selectedLanguage = 4;
                    selectedIndex = 4;
                } else if (countrycode.equalsIgnoreCase("it")) {    // Italian
                    selectedLanguage = 5;
                    selectedIndex = 5;
                } else if (countrycode.equalsIgnoreCase("pl")) {    // Polish
                    selectedLanguage = 6;
                    selectedIndex = 6;
                } else if (countrycode.equalsIgnoreCase("pt")) {    // Portuguese
                    selectedLanguage = 7;
                    selectedIndex = 7;
                } else if (countrycode.equalsIgnoreCase("es")) {    // Spanish
                    selectedLanguage = 8;
                    selectedIndex = 8;
                } else if (countrycode.equalsIgnoreCase("sv")) {    // Swedish
                    selectedLanguage = 9;
                    selectedIndex = 9;
                }
              else {
                    selectedLanguage = 2;
                    selectedIndex = 2;
                }

                holder.tvSearchableValue.setChecked(position == selectedLanguage);
                holder.tvSearchableValue.setTag(position);


            } else {
                holder.tvSearchableValue.setChecked(position == 2);
                holder.tvSearchableValue.setTag(position);
            }

            holder.tvSearchableValue.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mListener.onItemSelected(position, false);
                    selectedIndex = position;
                    holder.tvSearchableValue.setChecked(true);
                    selectedLanguage = (Integer) view.getTag();
                    notifyDataSetChanged();
                }
            });
        }

        @Override
        public int getItemCount() {
            return searchedValues.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            RadioButton tvSearchableValue;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvSearchableValue = itemView.findViewById(R.id.tvSearchableValue);
            }
        }
    }

    public interface OnItemSelectedListener {
        void onItemSelected(int position, boolean isFinal);
    }
}

