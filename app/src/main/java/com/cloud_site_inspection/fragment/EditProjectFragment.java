package com.cloud_site_inspection.fragment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.api.CustomerDetailAPI;
import com.cloud_site_inspection.api.RetrofitUtil;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.model.request.UpdateRecordRequest;
import com.cloud_site_inspection.model.response.LoginResponse;
import com.cloud_site_inspection.model.response.UpdateRecordResponse;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.NetworkCheck;
import com.cloud_site_inspection.util.PlaceArrayAdapter;
import com.cloud_site_inspection.util.UserPreferences;
import com.cloud_site_inspection.util.Util;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.location.places.PlaceBuffer;
import com.google.android.gms.location.places.Places;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.canhub.cropper.CropImage;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

import static android.app.Activity.RESULT_OK;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class EditProjectFragment extends BaseFragment implements View.OnClickListener,
        GoogleApiClient.OnConnectionFailedListener,
        GoogleApiClient.ConnectionCallbacks {

    private static final int PERMISSION_REQUEST_CODE = 1;
    private static final int GOOGLE_API_CLIENT_ID = 0;
    private static final LatLngBounds BOUNDS_MOUNTAIN_VIEW = new LatLngBounds(
            new LatLng(37.398160, -122.180831), new LatLng(37.430610, -121.972090));
    public static TextView textViewDateLabel;
    public static String EDIT_PROJECT = "edit_project";
    @BindView(R.id.imageView_ProjectImage)
    ImageView imageViewProjectImage;
    /* @BindView(R.id.imageView_Calender)
     ImageView imageViewCalender;
 */
    @BindView(R.id.editText_ProjectName)
    EditText editTextProjectName;
    @BindView(R.id.inputTypeProjectName)
    TextInputLayout inputTypeProjectName;
    @BindView(R.id.editText_ProjectCreationDate)
    TextView textViewProjectCreatDate;
    @BindView(R.id.editText_ProjectDescription)
    EditText editTextProjectDis;
    @BindView(R.id.editText_ProjectLocation)
    EditText editText_ProjectLocation;
    @BindView(R.id.editText_ProjectSiteId)
    EditText editTextProjectSiteId;
    @BindView(R.id.fabCaptureImage)
    LinearLayout imageViewCamera;
    @BindView(R.id.fabGalleryImage)
    LinearLayout imageViewGallery;
    @BindView(R.id.ll_EditProjectDb)
    LinearLayout ll_EditProjectDb;
    @BindView(R.id.ll_BackEditProject)
    LinearLayout ll_BackEditProject;
    TextView errorProjectName, errorProjectLocation, errorProjectCode, errorProjectDes;
    TextInputLayout inputTypeProjectLocation, inputTypeProjectCode, inputTypeProjectDes;
    String captureType = "";
    Bitmap bitMap;
    View view;
    Calendar calendar;
    int Year, Month, Day;
    String selectedtime = "";
    String selectedtimetosend = "";
    Project projectInfo;
    TextView textViewCountProjectDes, textViewCountProjectName, textViewCountProjectCode;
    GeneralCustomization generalCustomization;
    String dbImageFileName = "";
    String imageFileName = "";
    String serverId;
    private int REQUEST_CAMERA = 0, SELECT_FILE = 1;
    private Uri picUri;
    private AutoCompleteTextView mAutocompleteTextView;
    private GoogleApiClient mGoogleApiClient;
    private PlaceArrayAdapter mPlaceArrayAdapter;

    private ResultCallback<PlaceBuffer> mUpdatePlaceDetailsCallback = places -> {
        if (!places.getStatus().isSuccess()) {
            LogUtil.printLog("location", "Place query did not complete. Error: " +
                    places.getStatus().toString());
        }
        // Selecting the first object buffer.
        //final Place place = places.get(0);
        //CharSequence attributions = places.getAttributions();
    };

    private AdapterView.OnItemClickListener mAutocompleteClickListener
            = new AdapterView.OnItemClickListener() {
        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            final PlaceArrayAdapter.PlaceAutocomplete item = mPlaceArrayAdapter.getItem(position);
            final String placeId;
            if (item != null) {
                placeId = String.valueOf(item.placeId);
                LogUtil.printLog("location", "Selected: " + item.description);
                PendingResult<PlaceBuffer> placeResult = Places.GeoDataApi
                        .getPlaceById(mGoogleApiClient, placeId);
                placeResult.setResultCallback(mUpdatePlaceDetailsCallback);
                LogUtil.printLog("location", "Fetching details for ID: " + item.placeId);
            }
        }
    };

    public static Bitmap scaleDown(Bitmap realImage, float maxImageSize, boolean filter) {
        float ratio = Math.min(
                (float) maxImageSize / realImage.getWidth(),
                (float) maxImageSize / realImage.getHeight());
        int width = Math.round((float) ratio * realImage.getWidth());
        int height = Math.round((float) ratio * realImage.getHeight());

        return Bitmap.createScaledBitmap(realImage, width, height, filter);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Util.hideSoftKeyBoard(requireActivity());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        if (container != null) {
            view = LayoutInflater.from(container.getContext())
                    .inflate(R.layout.edit_project, container, false);
        }
        ButterKnife.bind(requireActivity(), view);
        Util.hideSoftKeyBoard(requireActivity(), view);

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        generalCustomization = new GeneralCustomization();
        generalCustomization = Util.getIssueLable(requireActivity());
        imageViewProjectImage = (ImageView) view.findViewById(R.id.imageView_ProjectImage);
        // buttonAddProjectDB = (Button) view.findViewById(R.id.buttonAddProjectDB);
        imageViewGallery = (LinearLayout) view.findViewById(R.id.fabGalleryImage);
        imageViewCamera = (LinearLayout) view.findViewById(R.id.fabCaptureImage);
        editTextProjectName = (EditText) view.findViewById(R.id.editText_ProjectName);
        //  imageViewCalender=(ImageView)view.findViewById(R.id.imageView_Calender);
        textViewProjectCreatDate = (TextView) view.findViewById(R.id.editText_ProjectCreationDate);
        editTextProjectDis = (EditText) view.findViewById(R.id.editText_ProjectDescription);
        editText_ProjectLocation = (EditText) view.findViewById(R.id.editText_ProjectLocation);
        editTextProjectSiteId = (EditText) view.findViewById(R.id.editText_ProjectSiteId);
        mAutocompleteTextView = (AutoCompleteTextView) view.findViewById(R.id.autoCompleteTextViewProjectLocation);
        textViewDateLabel = (TextView) view.findViewById(R.id.textViewDateLabel);
        //textViewDateLabel.setText(generalCustomization.getLabelRasidDate());

        errorProjectName = (TextView) view.findViewById(R.id.errorProjectName);
        errorProjectLocation = (TextView) view.findViewById(R.id.errorProjectLocation);
        errorProjectCode = (TextView) view.findViewById(R.id.errorProjectCode);
        errorProjectDes = (TextView) view.findViewById(R.id.errorProjectDes);
        ll_BackEditProject = (LinearLayout) view.findViewById(R.id.ll_BackEditProject);
        ll_EditProjectDb = (LinearLayout) view.findViewById(R.id.ll_EditProjectDb);

        inputTypeProjectName = (TextInputLayout) view.findViewById(R.id.inputTypeProjectName);
        inputTypeProjectLocation = (TextInputLayout) view.findViewById(R.id.location);
        inputTypeProjectCode = (TextInputLayout) view.findViewById(R.id.inputTypeSiteId);
        inputTypeProjectDes = (TextInputLayout) view.findViewById(R.id.inputTypeProjectDes);
        textViewCountProjectDes = (TextView) view.findViewById(R.id.textView_CountPrjectDes);
        textViewCountProjectName = (TextView) view.findViewById(R.id.textView_CountProjectName);
        textViewCountProjectCode = (TextView) view.findViewById(R.id.textView_CountProjectCode);

        ll_BackEditProject.setOnClickListener(this);
        ll_EditProjectDb.setOnClickListener(this);
        imageViewGallery.setOnClickListener(this);
        imageViewCamera.setOnClickListener(this);
        textViewProjectCreatDate.setOnClickListener(this);

       /* mGoogleApiClient = new GoogleApiClient.Builder(requireActivity())
                .addApi(Places.GEO_DATA_API)
                .enableAutoManage(requireActivity(), GOOGLE_API_CLIENT_ID, this)
                .addConnectionCallbacks(this)
                .build();
        mAutocompleteTextView.setThreshold(3);

        mAutocompleteTextView.setOnItemClickListener(mAutocompleteClickListener);
        mPlaceArrayAdapter = new PlaceArrayAdapter(requireActivity(), android.R.layout.simple_list_item_1,
                BOUNDS_MOUNTAIN_VIEW, null);
        mAutocompleteTextView.setAdapter(mPlaceArrayAdapter);*/
        // String projectCreationDate= Util.getCurrentDate();
        //textViewProjectCreatDate.setText(projectCreationDate);
        commentChCount(editTextProjectDis);
        projectNameChCount(editTextProjectName);
        projectCodeChCount(editTextProjectSiteId);
        editTextProjectName.addTextChangedListener(new MyTextWatcher(editTextProjectName));
        //  mAutocompleteTextView.addTextChangedListener(new MyTextWatcher(mAutocompleteTextView));
        editTextProjectSiteId.addTextChangedListener(new MyTextWatcher(editTextProjectSiteId));
        editTextProjectDis.addTextChangedListener(new MyTextWatcher(editTextProjectDis));

        // buttonAddProjectDB.setOnClickListener(this);
        Bundle bundle = getArguments();

        if (bundle != null) {
            projectInfo = (Project) bundle.getSerializable(EDIT_PROJECT);
            if (projectInfo != null) {
                showProjectDetail(projectInfo);
            }
        }
        requestPermission();
    }

    private void showProjectDetail(Project projectInfo) {

        LogUtil.printLog("data", "loc" + projectInfo.getProjectLocation());
        //String projectCreationDate= Util.getDate(obj.getLabelDateFormat(),projectInfo.getDate());
        String projectCreationDate = Util.getDateWithFormat(generalCustomization.getLabelDateFormat(), projectInfo.getDate());
        editTextProjectName.setText(projectInfo.getProjectName());
        editTextProjectDis.setText(projectInfo.getProjectDis());
        textViewProjectCreatDate.setText(projectCreationDate);
        //  mAutocompleteTextView.setText(projectInfo.getProjectLocation());
        editText_ProjectLocation.setText(projectInfo.getProjectLocation());
        editTextProjectSiteId.setText(projectInfo.getProjectSiteId());
        dbImageFileName = projectInfo.getProjectImageName();
        // imageViewProjectImage.setImageBitmap(bitmap);

        String path = projectInfo.getProjectImagePath() + "/" + projectInfo.getProjectImageName();

        if (projectInfo.getProjectImagePath() != null) {
            if (projectInfo.getProjectImagePath().contains("http")) {
                Glide.with(requireContext())
                        .load(projectInfo.getProjectImagePath())
                        .into(imageViewProjectImage);
            } else {
                Bitmap bitmap = getImageFile(path);
                LogUtil.printLog("data", "image path " + path);
                if (bitmap == null) {
                    imageViewProjectImage.setImageResource(R.drawable.no_image);
                } else {
                    imageViewProjectImage.setImageBitmap(bitmap);
                }
            }
        }

        /*if(dbImageFileName.equalsIgnoreCase("projectImage")){
            Bitmap bitmap=getImageFile(path);
            LogUtil.printLog("data","image path "+path);
            if(bitmap==null){
                imageViewProjectImage.setImageResource(R.drawable.no_image);
            }else{
                imageViewProjectImage.setImageBitmap(bitmap);
            }

        }else{
            imageViewProjectImage.setImageResource(R.drawable.no_image);
        }*/


        /*File file = new File(path);
        Glide.with(requireActivity())// Download image from server set into categoryImage view
                .load(file)
                .placeholder(R.drawable.no_image)
                .centerCrop()
                .into(imageViewProjectImage);

*/


    }

    private void projectNameChCount(final EditText editTextProjectName) {
        editTextProjectName.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constant.charCountProjectName)});
        editTextProjectName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = editTextProjectName.length();
                String charCount = String.valueOf(length);
                LogUtil.printLog("count", "" + charCount);
                textViewCountProjectName.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    editTextProjectName.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    editTextProjectName.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewCountProjectName.setTextColor(Color.parseColor("#FF0000"));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void commentChCount(final EditText comment) {
        comment.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constant.charCount)});
        comment.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = comment.length();
                String charCount = String.valueOf(length);
                LogUtil.printLog("count", "" + charCount);
                textViewCountProjectDes.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    comment.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    comment.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewCountProjectDes.setTextColor(Color.parseColor("#FF0000"));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void projectCodeChCount(final EditText projectCode) {

        projectCode.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constant.charCountProjectCode)});
        projectCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = projectCode.length();
                String charCount = String.valueOf(length);
                LogUtil.printLog("count", "" + charCount);
                textViewCountProjectCode.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    projectCode.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    projectCode.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewCountProjectCode.setTextColor(Color.parseColor("#FF0000"));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }

    private Bitmap getImageFile(String filename) {
        Bitmap bitmap = null;
        try {
            FileInputStream fis = new FileInputStream(filename);
            bitmap = BitmapFactory.decodeStream(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        LogUtil.printLog("data", "onPrepareOptionsMenu edit project");
        menu.clear();    //remove all items
        requireActivity().getMenuInflater().inflate(R.menu.menu_edit_project, menu);
        // Set title bar

    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        requireActivity().getMenuInflater().inflate(R.menu.menu_edit_project, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        if (item.getItemId() == R.id.menu_edit_project_db) {//submitForm();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Validating form
     */
    private void submitForm() {
        if (!validateProjectName()) {
            return;
        }

        if (!validateProjectCode()) {
            return;
        }

        boolean val = uniqueProjectCode();
        if (!val) {
            Toast.makeText(requireActivity(), "" + getString(R.string.successfully_updated), Toast.LENGTH_SHORT).show();
            storeProjectInfoInDB();
        }
    }

    private boolean uniqueProjectCode() {

        int id = LocalDatabase.getInstance().checkProjectCodeAndReturnId(editTextProjectSiteId.getText().toString().toUpperCase());
        LogUtil.printLog("data", "id =" + id);
        if (!(id == projectInfo.getProjectId()) && !(id == 0)) {
            errorProjectCode.setText(getString(R.string.err_msg_project_code_exist));
            // requestFocus(editTextProjectSiteId);
            editTextProjectSiteId.setGravity(Gravity.LEFT);
            return true;
        } else {
            errorProjectCode.setText("");
            inputTypeProjectCode.setErrorEnabled(false);
            editTextProjectSiteId.setGravity(Gravity.LEFT);
            return false;
        }
    }

    private boolean validateProjectName() {
        if (editTextProjectName.getText().toString().trim().isEmpty()) {
            errorProjectName.setText(getString(R.string.err_msg_project_name));
            //requestFocus(editTextProjectName);
            editTextProjectName.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectName.setText("");
            inputTypeProjectName.setErrorEnabled(false);
            editTextProjectName.setGravity(Gravity.LEFT);
        }
        return true;
    }

    /*private boolean validateProjectLocation() {
        if (mAutocompleteTextView.getText().toString().isEmpty()) {
            // errorProjectLocation.setText(getString(R.string.err_msg_project_location));
            // requestFocus(mAutocompleteTextView);
            mAutocompleteTextView.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectLocation.setText("");
            //inputTypeProjectName.setErrorEnabled(false);
            mAutocompleteTextView.setGravity(Gravity.LEFT);
        }

        return true;
    }*/

    private boolean validateProjectCode() {
        if (editTextProjectSiteId.getText().toString().isEmpty()) {
            errorProjectCode.setText(getString(R.string.err_msg_project_code));
            //  requestFocus(editTextProjectSiteId);
            editTextProjectSiteId.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectCode.setText("");
            inputTypeProjectCode.setErrorEnabled(false);
            editTextProjectSiteId.setGravity(Gravity.LEFT);
        }

        return true;
    }

    private boolean validateProjectDes() {
        if (editTextProjectDis.getText().toString().trim().isEmpty()) {
            // errorProjectDes.setText(getString(R.string.err_msg_project_des));
            // requestFocus(editTextProjectDis);
            editTextProjectDis.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectDes.setText("");
            inputTypeProjectDes.setErrorEnabled(false);
            editTextProjectDis.setGravity(Gravity.LEFT);
        }

        return true;
    }

    /*private void requestFocus(View view) {
        if (view.requestFocus()) {
            requireActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }*/

    /*@OnClick({R.id.buttonAddProjectDB, R.id.imageView_CaptureImgeByGallery, R.id.imageView_CaptureImgeByCamera})
    public void onClick(View view) {
        try {

            switch (view.getId()) {

                case R.id.buttonAddProjectDB:
                    Project obj = new Project();
                    obj.setProjectName("project");
                    obj.setProjectImage(byteArrayImage);
                    LocalDatabase.getInstance().addProjectInfo(obj);
                    break;

                case R.id.imageView_CaptureImgeByCamera:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();
                    } else {
                        captureType="camera";
                        loadProjectImage();
                    }
                    break;


                case R.id.imageView_CaptureImgeByGallery:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();
                    } else {
                        captureType="gallery";
                        loadProjectImage();
                    }
                    break;

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }*/

    //Run time permission
    // is a public method that is used to request permissions. We can ask for multiple permissions by passing a string array of permissions.
    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (requireActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    /*|| requireActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || requireActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED*/) {

                requestPermissions(new String[]
                                {
                                        Manifest.permission.CAMERA,
                                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        Manifest.permission.READ_EXTERNAL_STORAGE,
                                },
                        PERMISSION_REQUEST_CODE);
                // loadProjectImage();
            } else {
                loadProjectImage();
            }
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                    grantResults[2] == PackageManager.PERMISSION_GRANTED) {
                loadProjectImage();
            }
        }
    }

    private void loadProjectImage() {
        if (captureType.equals("camera")) {
            cameraIntent();
        } else if (captureType.equals("gallery")) {
            galleryIntent();
        }
    }

    private void galleryIntent() {

        selectImageLauncher.launch("image/*");
        if (getActivity() != null) {
            getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        }
       /* Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, getString(R.string.select_file)), SELECT_FILE);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
   */ }

    private void cameraIntent() {
        // This creates a file for the camera to save to, then launches the camera
        picUri = Util.getOutputPhotoFile(getActivity());
        if (picUri != null) {
            takePictureLauncher.launch(picUri);
            if (getActivity() != null) {
                getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        }
       /* Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        picUri = getOutputPhotoFile();
        intent.putExtra(MediaStore.EXTRA_OUTPUT, picUri);
        startActivityForResult(intent, REQUEST_CAMERA);
   */}

   /* private void galleryIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, "Select File"), SELECT_FILE);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void cameraIntent() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        picUri = getOutputPhotoFile();
        intent.putExtra(MediaStore.EXTRA_OUTPUT, picUri);
        startActivityForResult(intent, REQUEST_CAMERA);
    }*/


    private Uri getOutputPhotoFile() {
        String timeStamp = new SimpleDateFormat("yyyMMdd_HHmmss", Locale.US).format(new Date());
        File directory = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), getString(R.string.app_name));
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                LogUtil.printLog("getOutputPhotoFile", "Failed to create storage directory.");
                return null;
            }
        }

        Uri path;
        if (Build.VERSION.SDK_INT > 23) {
            File oldPath = new File(directory.getPath() + File.separator + "IMG_"
                    + timeStamp + ".jpg");
            String fileUrl = oldPath.getPath();
            if (fileUrl.substring(0, 7).matches("file://")) {
                fileUrl = fileUrl.substring(7);
            }
            File file = new File(fileUrl);

            path = FileProvider.getUriForFile(requireActivity(), this.requireActivity().getPackageName() + ".provider", file);
        } else {
            path = Uri.fromFile(new File(directory.getPath() + File.separator + "IMG_"
                    + timeStamp + ".jpg"));
        }
        return path;
    }

    private final ActivityResultLauncher<String> selectImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    // Image was selected, now launch the cropper
                    launchCropper(uri);
                }
            });

    // Launcher for taking a picture with the camera
    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            isSuccess -> {
                if (isSuccess) {
                    // Photo was taken successfully, picUri has the image. Now, launch the cropper.
                    if (picUri != null) {
                        launchCropper(picUri);
                    }
                }
            });

    // Launcher for the image cropper
    private final ActivityResultLauncher<CropImageContractOptions> cropImageLauncher = registerForActivityResult(
            new CropImageContract(),
            result -> {
                if (result.isSuccessful()) {
                    Uri resultUri = result.getUriContent();
                    try {
                        bitMap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), resultUri);
                        showImagePreview(bitMap);
                    } catch (IOException e) {
                        // This is a real error (e.g., file not found or unreadable)
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Failed to load cropped image.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // An error occurred during cropping
                    Exception error = result.getError();
                    if (error != null) {
                        Log.e("CropError", "Error during image crop", error);
                    }
                }
            });

    private void launchCropper(Uri sourceUri) {
        CropImageOptions cropOptions = new CropImageOptions();
        cropOptions.guidelines = CropImageView.Guidelines.ON;
        cropOptions.outputCompressFormat = Bitmap.CompressFormat.PNG;

        cropOptions.fixAspectRatio = false;

        CropImageContractOptions options = new CropImageContractOptions(sourceUri, cropOptions);

        cropImageLauncher.launch(options);
    }




    /*@Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {

            if (requestCode == SELECT_FILE) {
                if (data != null) {
                    Uri path = data.getData();
                    CropImage.activity(path).start(requireContext(), this);
                    // onSelectFromGalleryResult(data);
                }
            }
            if (requestCode == REQUEST_CAMERA) {
                // CropImage();
                CropImage.activity(picUri).start(requireContext(), this);
                //onCaptureImageResult(data);
                // Bundle extras = data.getExtras();
                //bitMap = (Bitmap) extras.get("data");
            }

            if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
                CropImage.ActivityResult result = CropImage.getActivityResult(data);
                if (result != null) {
                    Uri resultUri = result.getUri();
                    try {
                        bitMap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), resultUri);
                        showImagePreview(bitMap);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }*/

    private void showImagePreview(final Bitmap bm) {
        imageFileName = Util.getImageName();
        imageViewProjectImage.setImageBitmap(bm);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            mGoogleApiClient.stopAutoManage(requireActivity());
            mGoogleApiClient.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClick(View view) {
        if (view == imageViewGallery) {
            captureType = "gallery";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermission();
            } else {

                loadProjectImage();
            }
            /*captureType="gallery";
            loadProjectImage();*/

            //GetImageFromGallery();
        }

        if (view == imageViewCamera) {
            captureType = "camera";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermission();
            } else {
                loadProjectImage();
            }
        }

        if (view == textViewProjectCreatDate) {
            calendar = Calendar.getInstance();
            Year = calendar.get(Calendar.YEAR);
            Month = calendar.get(Calendar.MONTH);
            Day = calendar.get(Calendar.DAY_OF_MONTH);
            dateSet();
        }

        if (view == ll_EditProjectDb) {
            Util.hideKeyBoard(requireActivity());
            submitForm();
        }

        if (view == ll_BackEditProject) {
            Util.hideKeyBoard(requireActivity());
            if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                requireActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }
    }

    public void dateSet() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance((view, year, monthOfYear, dayOfMonth) -> {

            selectedtime = selectedtime + dayOfMonth + "-" + (monthOfYear + 1) + "-" + year;
            selectedtimetosend = selectedtime;
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, monthOfYear, dayOfMonth);
            projectInfo.setDate(selectedtime);
            String date = Util.changeDatePickerDateFormat(calendar.getTime(), generalCustomization.getLabelDateFormat());

            textViewProjectCreatDate.setText(date);


        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        // dpd.setMaxDate(now);
        try {
            dpd.show(requireActivity().getFragmentManager(), "Datepickerdialog");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showSnakeBar(String message) {
        Snackbar.make(requireActivity().findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
    }

    private void storeProjectInfoInDB() {
        // Get image storage path
        String imageStorePath = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), imageFileName);
        LogUtil.printLog("data", "" + imageStorePath);
        File dir = new File(imageStorePath);
        System.out.println(dir.toString());
        if (!dir.exists()) {
            dir.mkdirs();
        }
        storeImage(dir, imageStorePath);
    }

    private void storeImage(File dir, String imageStorePath) {
        Project obj = new Project();

        LogUtil.printLog("data", "db image file = " + dbImageFileName + " image file name = " + imageFileName);
        if (!imageFileName.isEmpty()) {
            OutputStream output;

            // Create a name for the saved image
            File file = new File(dir, imageFileName);
            try {
                output = new FileOutputStream(file);
                // Compress into png format image from 0% - 100%
             /* bitMap.compress(Bitmap.CompressFormat.JPEG, 20, output);
              output.flush();
              output.close();*/
                float MAX_IMAGE_SIZE = 800;

                if (bitMap.getWidth() > 800) {
                    Bitmap scaledBitmap = scaleDown(bitMap, MAX_IMAGE_SIZE, true);
                    // Compress into png format image from 0% - 100%
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
                } else {
                    // Compress into png format image from 0% - 100%
                    bitMap.compress(Bitmap.CompressFormat.JPEG, 50, output);
                }
                output.flush();
                output.close();
            } catch (Exception e) {
                e.printStackTrace();
            }

            obj.setProjectImageName(imageFileName);
            String path = projectInfo.getProjectImagePath() + "/" + dbImageFileName;
            LogUtil.printLog("data", "image path " + path);
            Util.deleteOldImageFile(path);
        } else {
            obj.setProjectImageName(dbImageFileName);
        }
        String pName = editTextProjectName.getText().toString();
        String projectName = pName.replaceAll("/", "");
        //String projectDate = textViewProjectCreatDate.getText().toString();

        String projectDis = editTextProjectDis.getText().toString();
        // String projectLocation = mAutocompleteTextView.getText().toString();
        String projectLocation = editText_ProjectLocation.getText().toString();
        String siteId = editTextProjectSiteId.getText().toString().toUpperCase();
        String projectSiteId = siteId.replaceAll("/", "");
        obj.setProjectId(projectInfo.getProjectId());
        obj.setProjectName(projectName);
        obj.setDate(projectInfo.getDate());
        obj.setProjectLocation(projectLocation);

        obj.setProjectSiteId(projectSiteId);
        obj.setProjectDis(projectDis);
        obj.setProjectImagePath(imageStorePath);
        obj.setSyncStatus(0);


        LocalDatabase.getInstance().editProjectInfo(obj);

        if (NetworkCheck.isInternetAvailable(requireActivity())) {
            updatePorjectApi(obj);
        } else {
            showSnakeBar(getString(R.string.check_internet_Server));
            // public void showSnakeBar(String message) {
            //        Snackbar.make(requireActivity().findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
            //    }
        }
        //projectEdit = "yes";


        FragmentManager fm = requireActivity().getSupportFragmentManager();
        if (fm != null) {
            List<Fragment> fragments = fm.getFragments();
            for (int i = 0; i < fragments.size() - 1; i++) {
                Fragment fragment = fragments.get(i);
                if (fragment != null) {
                    // found the current fragment
                    // if you want to check for specific fragment class
                    if (fragment instanceof ProjectList) {
                        // do something
                        ((ProjectList) fragment).getProjectListFromDatabase();
                        break;
                    }

                }
            }
        }

        Util.hideSoftKeyBoard(requireActivity(), getView());
        Util.deleteTempFile(requireActivity());
        if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
            requireActivity().getSupportFragmentManager().popBackStackImmediate();
        }
    }

    private void updatePorjectApi(Project obj) {
        List<Project> proList = LocalDatabase.getInstance().getProjectById(obj.getProjectId());

        //long numberRandom = (long) Math.floor(Math.random() * 9_000_00L) + 1_000_00L;
        long unixTime = System.currentTimeMillis() / 1000L;

        final UpdateRecordRequest mProject = new UpdateRecordRequest();
        LoginResponse userInfo = UserPreferences.getLoginedUser();
        mProject.setUserId(Integer.parseInt(userInfo.getData().getUId()));
        mProject.setProjectImageName("data:image/jpeg;base64," + Util.getBase64images(obj.getProjectImagePath() + "/" + obj.getProjectImageName()));
        mProject.setDate(obj.getDate());
        mProject.setProjectName(obj.getProjectName());
        mProject.setProjectDis(obj.getProjectDis());
        mProject.setProjectLocation(obj.getProjectLocation());
        mProject.setTime(String.valueOf(unixTime));
        mProject.setOwnername("test");
        serverId = obj.getServerId();
        if (proList != null) {
            if (proList.get(0).getNewProjectId() != null) {
                if ((proList.get(0).getNewProjectId() != null) || proList.get(0).getNewProjectId().equalsIgnoreCase("0")) {
                    mProject.setProjectId(Integer.parseInt(proList.get(0).getNewProjectId()));
                }
            }
        } else {
            mProject.setProjectId(obj.getProjectId());
        }

        mProject.setProjectCode(obj.getProjectSiteId());

        String json = new Gson().toJson(mProject);
        LogUtil.printLog("ProjectUpdateCall", "ProjectUpdate: " + json);
        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<UpdateRecordResponse> call = customerDetailAPI.updateProject(mProject);
        call.enqueue(new Callback<UpdateRecordResponse>() {
            @Override
            public void onResponse(@NonNull Call<UpdateRecordResponse> call, @NonNull retrofit2.Response<UpdateRecordResponse> response) {
                try {
                    //dismissProgressDialog();
                    if (response.body() != null) {
                        UpdateRecordResponse addRecordResponse = response.body();
                        if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            LocalDatabase.getInstance().updateSyncStatus(serverId, 1);
                        } else {
                            LocalDatabase.getInstance().updateSyncStatus(serverId, 0);
                        }
                        Toast.makeText(getContext(), addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UpdateRecordResponse> call, @NonNull Throwable t) {
                // dismissProgressDialog();
                Toast.makeText(getContext(), "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        mPlaceArrayAdapter.setGoogleApiClient(mGoogleApiClient);
        LogUtil.printLog("location", "Google Places API connected.");
    }

    @Override
    public void onConnectionSuspended(int i) {
        mPlaceArrayAdapter.setGoogleApiClient(null);
        LogUtil.printLog("location", "Google Places API connection suspended.");
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
        LogUtil.printLog("location", "Google Places API connection failed with error code: "
                + connectionResult.getErrorCode());

      /*  Toast.makeText(requireActivity(),
                "Google Places API connection failed with error code:" +
                        connectionResult.getErrorCode(),
                Toast.LENGTH_LONG).show();*/
    }

    @Override
    public void onPause() {
        super.onPause();
        mGoogleApiClient.stopAutoManage(requireActivity());
        mGoogleApiClient.disconnect();
    }

    @Override
    public void onStart() {
        super.onStart();

        try {
            mGoogleApiClient = new GoogleApiClient.Builder(requireActivity())
                    .addApi(Places.GEO_DATA_API)
                    .enableAutoManage(requireActivity(), GOOGLE_API_CLIENT_ID, this)
                    .addConnectionCallbacks(this)
                    .build();
            mAutocompleteTextView = (AutoCompleteTextView) view.findViewById(R.id
                    .autoCompleteTextViewProjectLocation);
            mAutocompleteTextView.setThreshold(3);

            mAutocompleteTextView.setOnItemClickListener(mAutocompleteClickListener);
            mPlaceArrayAdapter = new PlaceArrayAdapter(requireActivity(), android.R.layout.simple_list_item_1,
                    BOUNDS_MOUNTAIN_VIEW, null);
            mAutocompleteTextView.setAdapter(mPlaceArrayAdapter);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public class MyTextWatcher implements TextWatcher {

        private View view;

        private MyTextWatcher(View view) {
            this.view = view;
        }

        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        public void afterTextChanged(Editable editable) {
            switch (view.getId()) {
                case R.id.editText_ProjectName:
                    validateProjectName();
                    break;

                case R.id.autoCompleteTextViewProjectLocation:
                    // validateProjectLocation();
                    break;

                case R.id.editText_ProjectSiteId:
                    validateProjectCode();
                    break;

                case R.id.editText_ProjectDescription:
                    validateProjectDes();
                    break;
            }
        }
    }
}
