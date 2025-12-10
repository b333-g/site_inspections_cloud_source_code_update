package com.cloud_site_inspection.fragment;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.adapter.ProjectListAdapter;
import com.cloud_site_inspection.api.CustomerDetailAPI;
import com.cloud_site_inspection.api.NetworkCheck;
import com.cloud_site_inspection.api.RetrofitUtil;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.db.LocalDatabase;
import com.cloud_site_inspection.model.GeneralCustomization;
import com.cloud_site_inspection.model.Project;
import com.cloud_site_inspection.model.request.AddRecordRequest;
import com.cloud_site_inspection.model.request.ProjectDetailsRequest;
import com.cloud_site_inspection.model.response.AddRecordResponse;
import com.cloud_site_inspection.model.response.LoginResponse;
import com.cloud_site_inspection.model.response.ProjectDetailDataItem;
import com.cloud_site_inspection.model.response.ProjectDetailsResponse;
import com.cloud_site_inspection.util.LogUtil;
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
import com.canhub.cropper.CropImage;
import com.google.android.material.textfield.TextInputLayout;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

import static android.app.Activity.RESULT_OK;
import static com.cloud_site_inspection.util.Util.storeImage;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class AddNewProject extends BaseFragment implements View.OnClickListener,
        GoogleApiClient.OnConnectionFailedListener,
        GoogleApiClient.ConnectionCallbacks {

    private static final String TAG = AddNewProject.class.getSimpleName();
    private static final int PERMISSION_REQUEST_CODE = 1;
    public static String projectInsert = "no";
    @BindView(R.id.imageView_ProjectImage)
    ImageView imageViewProjectImage;
    /* @BindView(R.id.imageView_Calender)
     ImageView imageViewCalender; */
    @BindView(R.id.editText_ProjectName)
    EditText editTextProjectName;
    @BindView(R.id.inputTypeProjectName)
    TextInputLayout inputTypeProjectName;
    @BindView(R.id.editText_ProjectCreationDate)
    TextView textViewProjectCreateDate;
    @BindView(R.id.editText_ProjectLocation)
    EditText editText_ProjectLocation;
    @BindView(R.id.editText_ProjectDescription)
    EditText editTextProjectDis;
    @BindView(R.id.editText_ProjectSiteId)
    EditText editTextProjectSiteId;
    @BindView(R.id.fabCaptureImage)
    LinearLayout imageViewCamera;
    @BindView(R.id.fabGalleryImage)
    LinearLayout imageViewGallery;
    @BindView(R.id.ll_AddProjectDb)
    LinearLayout llAddProjectDb;
    @BindView(R.id.ll_BackAddNewProject)
    LinearLayout llBackAddNewProject;
    TextView errorProjectName, errorProjectLocation, errorProjectCode, errorProjectDes;
    TextInputLayout inputTypeProjectLocation, inputTypeProjectCode, inputTypeProjectDes;
    String captureType = "";
    int REQUEST_CAMERA = 0, SELECT_FILE = 1;
    Uri path;
    Intent GalIntent;
    Bitmap mProjectImageBitMap;
    View view;
    Calendar calendar;
    int Year, Month, Day;
    String selectedTime = "";
    String selectedTimeToSend = "";
    TextView textViewCount, textViewCountProjectName, textViewCountProjectCode;
    GeneralCustomization generalCustomization;
    String imageFileName = "projectImage";
    String imagePath = "";
    long numberRandom;
    long unixTime;
    String serverId, proCode;
    String serverIdRandom;
    private Uri picUri;
    private String tempUri;
    private AutoCompleteTextView mAutocompleteTextView;
    private GoogleApiClient mGoogleApiClient;
    private PlaceArrayAdapter mPlaceArrayAdapter;
    private Context mContext;
    private Activity mActivity;
    private LatLngBounds BOUNDS_MOUNTAIN_VIEW = new LatLngBounds(
            new LatLng(37.398160, -122.180831), new LatLng(37.430610, -121.972090));
    //  String pId;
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
            if (item != null) {
                final String placeId = String.valueOf(item.placeId);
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
    public void onAttach(Context context) {
        super.onAttach(context);
        mContext = context;
        mActivity = (Activity) context;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Util.hideSoftKeyBoard(mActivity);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        if (container != null) {
            view = LayoutInflater.from(container.getContext()).inflate(R.layout.add_new_project, container, false);
        }
        Util.hideSoftKeyBoard(requireActivity(), view);
        ButterKnife.bind(mActivity, view);
        //  Util.hideKeyBoard(requireActivity());
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        imageViewProjectImage = (ImageView) view.findViewById(R.id.imageView_ProjectImage);
        // buttonAddProjectDB = (Button) view.findViewById(R.id.buttonAddProjectDB);
        imageViewGallery = (LinearLayout) view.findViewById(R.id.fabGalleryImage);
        imageViewCamera = (LinearLayout) view.findViewById(R.id.fabCaptureImage);
        editTextProjectName = (EditText) view.findViewById(R.id.editText_ProjectName);
        //  imageViewCalender=(ImageView)view.findViewById(R.id.imageView_Calender);
        textViewProjectCreateDate = (TextView) view.findViewById(R.id.editText_ProjectCreationDate);
        editTextProjectDis = (EditText) view.findViewById(R.id.editText_ProjectDescription);
        editText_ProjectLocation = (EditText) view.findViewById(R.id.editText_ProjectLocation);
        editTextProjectSiteId = (EditText) view.findViewById(R.id.editText_ProjectSiteId);
        //TextView textViewDateLabel = (TextView) view.findViewById(R.id.textViewDateLabel);
        llAddProjectDb = (LinearLayout) view.findViewById(R.id.ll_AddProjectDb);
        llBackAddNewProject = (LinearLayout) view.findViewById(R.id.ll_BackAddNewProject);

        errorProjectName = (TextView) view.findViewById(R.id.errorProjectName);
        errorProjectLocation = (TextView) view.findViewById(R.id.errorProjectLocation);
        errorProjectCode = (TextView) view.findViewById(R.id.errorProjectCode);
        errorProjectDes = (TextView) view.findViewById(R.id.errorProjectDes);

        inputTypeProjectName = (TextInputLayout) view.findViewById(R.id.inputTypeProjectName);
        inputTypeProjectLocation = (TextInputLayout) view.findViewById(R.id.location);
        inputTypeProjectCode = (TextInputLayout) view.findViewById(R.id.inputTypeSiteId);
        inputTypeProjectDes = (TextInputLayout) view.findViewById(R.id.inputTypeProjectDes);
        textViewCount = (TextView) view.findViewById(R.id.textView_Count);
        textViewCountProjectName = (TextView) view.findViewById(R.id.textView_CountProjectName);
        textViewCountProjectCode = (TextView) view.findViewById(R.id.textView_CountProjectCode);

        llAddProjectDb.setOnClickListener(this);
        imageViewGallery.setOnClickListener(this);
        imageViewCamera.setOnClickListener(this);
        textViewProjectCreateDate.setOnClickListener(this);
        llBackAddNewProject.setOnClickListener(this);

        generalCustomization = new GeneralCustomization();
        generalCustomization = Util.getIssueLable(requireActivity());
        //  textViewDateLabel.setText(obj.getLabelRasidDate());
        String projectCreationDate = Util.getCurrentDate(generalCustomization.getLabelDateFormat());
        // String date=Util.getDate(projectCreationDate,obj.getLabelDateFormat());
        textViewProjectCreateDate.setText(projectCreationDate);

        editTextProjectName.addTextChangedListener(new MyTextWatcher(editTextProjectName));
        //   mAutocompleteTextView.addTextChangedListener(new MyTextWatcher(mAutocompleteTextView));
        editTextProjectSiteId.addTextChangedListener(new MyTextWatcher(editTextProjectSiteId));
        editTextProjectDis.addTextChangedListener(new MyTextWatcher(editTextProjectDis));
        commentChCount(editTextProjectDis);
        projectNameChCount(editTextProjectName);
        projectCodeChCount(editTextProjectSiteId);

        serverIdRandom = getSaltString();

        //requestPermission();

        // buttonAddProjectDB.setOnClickListener(this);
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
                textViewCount.setText(charCount);
                if (s.length() > 0) {
                    // position the text type in the left top corner
                    comment.setGravity(Gravity.LEFT | Gravity.TOP);
                } else {
                    // no text entered. Center the hint text.
                    comment.setGravity(Gravity.CENTER);
                }
                int c = Integer.parseInt(charCount);
                if (c == Constant.charCount) {
                    textViewCount.setTextColor(Color.parseColor("#FF0000"));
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

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        //  requireActivity().getMenuInflater().inflate(R.menu.menu_add_new_project, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle item selection
        if (item.getItemId() == R.id.menu_add_project_db) {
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
       /* if (!validateProjectLocation()) {
            return;
        }*/

        if (!validateProjectCode()) {
            return;
        }

        if (!uniqueProjectCode()) {
            storeProjectInfoInDB();
        }
    }

    private boolean uniqueProjectCode() {
        boolean codeExist = LocalDatabase.getInstance().checkProjectCode(editTextProjectSiteId.getText().toString());
        if (codeExist) {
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
            //  requestFocus(editTextProjectName);
            editTextProjectName.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectName.setText("");
            inputTypeProjectName.setErrorEnabled(false);
            editTextProjectName.setGravity(Gravity.LEFT);
        }
        return true;
    }

    private boolean validateProjectLocation() {
        if (mAutocompleteTextView.getText().toString().isEmpty()) {
            //errorProjectLocation.setText(getString(R.string.err_msg_project_location));
            //requestFocus(mAutocompleteTextView);
            mAutocompleteTextView.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectLocation.setText("");
            mAutocompleteTextView.setGravity(Gravity.LEFT);

            //inputTypeProjectName.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validateProjectCode() {
        if (editTextProjectSiteId.getText().toString().isEmpty()) {
            errorProjectCode.setText(getString(R.string.err_msg_project_code));
            // requestFocus(editTextProjectSiteId);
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
            //errorProjectDes.setText(getString(R.string.err_msg_project_des));
            //requestFocus(editTextProjectDis);
            editTextProjectDis.setGravity(Gravity.LEFT);
            return false;
        } else {
            errorProjectDes.setText("");
            inputTypeProjectDes.setErrorEnabled(false);
            editTextProjectDis.setGravity(Gravity.LEFT);
        }
        return true;
    }

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            requireActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    public String getImageStorePath() {
        ContextWrapper cw = new ContextWrapper(requireActivity());
        File directory = cw.getDir("imageDir", Context.MODE_PRIVATE);
        File file = new File(directory, System.currentTimeMillis() + ".png");
        imagePath = file.getAbsolutePath();
        return imagePath;
    }

    //Run time permission
    // is a public method that is used to request permissions. We can ask for multiple permissions by passing a string array of permissions.
    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (requireActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                  /*  || requireActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || requireActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED*/) {

                requestPermissions(new String[]{
                                Manifest.permission.CAMERA,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                Manifest.permission.READ_EXTERNAL_STORAGE,},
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

    /*private void galleryIntent() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, "Select File"), SELECT_FILE);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void cameraIntent() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        picUri = getOutputPhotoFile();//Uri.fromFile(getOutputPhotoFile());
        //tempUri=picUri;
        intent.putExtra(MediaStore.EXTRA_OUTPUT, picUri);
        //intent.putExtra("URI", picUri);
        startActivityForResult(intent, REQUEST_CAMERA);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }
*/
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
        */
    }

    private void cameraIntent() {
        picUri = getOutputPhotoFile();
        if (picUri != null) {
            takePictureLauncher.launch(picUri);
            if (getActivity() != null) {
                getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        }
      /*  Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        picUri = getOutputPhotoFile();//Uri.fromFile(getOutputPhotoFile());
        //tempUri=picUri;
        intent.putExtra(MediaStore.EXTRA_OUTPUT, picUri);
        //intent.putExtra("URI", picUri);
        startActivityForResult(intent, REQUEST_CAMERA);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
*/
    }
    private Uri getOutputPhotoFile() {
        String timeStamp = new SimpleDateFormat("yyyMMdd_HHmmss", Locale.US).format(new Date());
        File directory = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), getString(R.string.app_name));
        tempUri = directory.getPath();
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                LogUtil.printLog("getOutputPhotoFile", "Failed to create storage directory.");
                return null;
            }
        }

        Uri path;
        if (Build.VERSION.SDK_INT > 23) {
            File oldPath = new File(directory.getPath() + File.separator + "IMG_" + timeStamp + ".jpg");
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
                    // The cropped image is returned here
                    Uri resultUri = result.getUriContent();
                    try {
                        // Get the bitmap from the Uri and show it in your preview
                        mProjectImageBitMap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), resultUri);
                        showImagePreview(mProjectImageBitMap);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else {
                    // An error occurred during cropping
                    Exception error = result.getError();
                    if (error != null) {
                        Log.e("CropError", "Error during image crop", error);
                    }
                }
            });


    // Add this new helper method to your class
    private void launchCropper(Uri sourceUri) {
        CropImageOptions cropOptions = new CropImageOptions();
        cropOptions.guidelines = CropImageView.Guidelines.ON;
        cropOptions.outputCompressFormat = Bitmap.CompressFormat.PNG;

        cropOptions.fixAspectRatio = false;

        CropImageContractOptions options = new CropImageContractOptions(sourceUri, cropOptions);

        cropImageLauncher.launch(options);
    }
   /* @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == SELECT_FILE) {
                if (data != null) {
                    Uri uri = data.getData();
                    CropImage.activity(uri).start(mContext, this);
                    onSelectFromGalleryResult(data);
                }
            }
            if (requestCode == REQUEST_CAMERA) {
                CropImage.activity(picUri).start(mContext, this);
            }

            if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
                CropImage.ActivityResult result = CropImage.getActivityResult(data);
                if (result != null) {
                    Uri resultUri = result.getUri();
                    try {
                        mProjectImageBitMap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), resultUri);
                        showImagePreview(mProjectImageBitMap);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }*/

    private void onSelectFromGalleryResult(Intent data) {
        mProjectImageBitMap = null;
        if (data != null) {
            try {
                mProjectImageBitMap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), data.getData());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // LogUtil.printLog("data","image path ="+data.getData());

        //showImagePreview(mProjectImageBitMap);
    }

    private void showImagePreview(final Bitmap bm) {
        imageViewProjectImage.setImageBitmap(bm);
    }

    @Override
    public void onResume() {
        // Toast.makeText(requireActivity(), "FRAGMENT: onResume", Toast.LENGTH_SHORT).show();
        super.onResume();
        LogUtil.printLog("data", "on resume call add new project");
        generalCustomization = new GeneralCustomization();
        generalCustomization = Util.getIssueLable(requireActivity());
        //textViewDateLabel.setText(obj.getLabelRasidDate());
        String projectCreationDate = Util.getCurrentDate(generalCustomization.getLabelDateFormat());
        textViewProjectCreateDate.setText(projectCreationDate);
    }

    @Override
    public void onStart() {
        super.onStart();

        try {
            int GOOGLE_API_CLIENT_ID = 0;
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


        if (view == textViewProjectCreateDate) {
            calendar = Calendar.getInstance();
            Year = calendar.get(Calendar.YEAR);
            Month = calendar.get(Calendar.MONTH);
            Day = calendar.get(Calendar.DAY_OF_MONTH);
            dateSet();
        }

        if (view == llAddProjectDb) {
            numberRandom = (long) Math.floor(Math.random() * 9_000_000_000L) + 1_000_000_000L;
            unixTime = System.currentTimeMillis() / 1000L;
            submitForm();
        }

        if (view == llBackAddNewProject) {
            Util.hideKeyBoard(mActivity);
            if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                requireActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }
    }

    public void dateSet() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dpd = DatePickerDialog.newInstance((view, year, monthOfYear, dayOfMonth) -> {
            selectedTime = selectedTime + dayOfMonth + "-" + (monthOfYear + 1) + "-" + year;
            selectedTimeToSend = selectedTime;
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, monthOfYear, dayOfMonth);

            // selecteddate = dayOfMonth + "-" + (mFonthOfYear + 1) + "-" + year;
            String date = Util.changeDatePickerDateFormat(calendar.getTime(), generalCustomization.getLabelDateFormat());

            textViewProjectCreateDate.setText(date);
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        //dpd.setMaxDate(now);
        try {
            dpd.show(requireActivity().getFragmentManager(), "DatePickerDialog");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void storeProjectInfoInDB() {
        if (!uniqueProjectCode()) {
            // Get image storage path
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
            String timeStamp = dateFormat.format(new Date());
            imageFileName = "picture_" + timeStamp + ".jpg";
            String imageStorePath = Util.getImageStorePath(requireActivity(), generalCustomization.getInternalPath(), imageFileName);
            LogUtil.printLog(TAG, "ImageStorePath " + imageStorePath);
            File dir = new File(imageStorePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            storeImage(dir, imageFileName, mProjectImageBitMap);

            String pName = editTextProjectName.getText().toString();
            String projectName = pName.replaceAll("/", "");
            String projectDate = textViewProjectCreateDate.getText().toString();
            String projectDis = editTextProjectDis.getText().toString();
            //String projectCode = editTextProjectDis.getText().toString();
            //String projectLocation = mAutocompleteTextView.getText().toString();
            String projectLocation = editText_ProjectLocation.getText().toString();
            String siteId = editTextProjectSiteId.getText().toString().toUpperCase();
            String projectSiteId = siteId.replaceAll("/", "");
            String dateDMYFormat = Util.convertDateDDMMYY(generalCustomization.getLabelDateFormat(), projectDate);
            String[] parts = dateDMYFormat.split("-");
            //  LoginResponse sub = new LoginResponse();
            String dd = parts[0];
            String mm = parts[1];
            String yyyy = parts[2]; //2020/02/12
            //String Date = yyyy + "/" + mm + "/" + dd;
            String Date = dd + "/" + mm + "/" + yyyy;

            Project obj = new Project();
            obj.setProjectName(projectName);
            obj.setProjectImageName(imageFileName);
            obj.setDate(Date);
            obj.setProjectLocation(projectLocation);
            obj.setProjectSiteId(projectSiteId);
            obj.setProjectDis(projectDis);
            obj.setProjectImagePath(imageStorePath);
            obj.setOwnername("test");
            obj.setServerId(serverIdRandom);
            obj.setSyncStatus(0);

            LocalDatabase.getInstance().addProjectInfo(obj);

            Toast.makeText(requireActivity(), "" + getString(R.string.successfully_inserted), Toast.LENGTH_SHORT).show();

            if (NetworkCheck.isInternetAvailable(mContext)) {
                AddRecordApi(obj);
            }

            projectInsert = "yes";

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

            Util.hideKeyBoard(mActivity);

            deleteTempFile();
            if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                requireActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }
    }

    protected String getSaltString() {
        String SALT_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder salt = new StringBuilder();
        Random rnd = new Random();
        while (salt.length() < 7) { // length of the random string.
            int index = (int) (rnd.nextFloat() * SALT_CHARS.length());
            salt.append(SALT_CHARS.charAt(index));
        }
        return salt.toString();
    }

    private void AddRecordApi(Project obj) {
        //long numberRandom = (long) Math.floor(Math.random() * 9_000_00L) + 1_000_00L;
        long unixTime = System.currentTimeMillis() / 1000L;
        final AddRecordRequest mProject = new AddRecordRequest();
        LoginResponse userInfo = UserPreferences.getLoginedUser();
        mProject.setUserId(Integer.parseInt(userInfo.getData().getUId()));
        if (!(obj.getProjectImageName().equals("projectImage"))) {
            mProject.setProjectImageName("data:image/jpeg;base64," + Util.getBase64images(obj.getProjectImagePath() + "/" + obj.getProjectImageName()));
        }
        mProject.setDate(obj.getDate());
        mProject.setProjectName(obj.getProjectName());
        mProject.setProjectDis(obj.getProjectDis());
        mProject.setProjectLocation(obj.getProjectLocation());
        mProject.setTime(String.valueOf(unixTime));
        mProject.setOwnername("test");
        mProject.setServerId(obj.getServerId());
        mProject.setImageName(obj.getProjectImageName());
        mProject.setProjectCode(obj.getProjectSiteId());
        serverId = obj.getServerId();
        proCode = obj.getProjectSiteId();

        /*String json = new Gson().toJson(mProject);
        LogUtil.printLog("ProjectAddCall", "ProjectAdd: " + json);*/

        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<AddRecordResponse> call = customerDetailAPI.setProjectOnServer(mProject);
        call.enqueue(new Callback<AddRecordResponse>() {
            @Override
            public void onResponse(@NonNull Call<AddRecordResponse> call, @NonNull retrofit2.Response<AddRecordResponse> response) {
                try {
                    //dismissProgressDialog();
                    if (response.body() != null) {
                        AddRecordResponse addRecordResponse = response.body();
                        if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                            if (addRecordResponse.getP_id() != null) {
                                LocalDatabase.getInstance().updateProjectId(serverId, addRecordResponse.getP_id());
                                ProjectDetailsApi(addRecordResponse.getP_id(), proCode);
                            }
                            LocalDatabase.getInstance().updateSyncStatus(serverId, 1);
                        } else {
                            LocalDatabase.getInstance().updateSyncStatus(serverId, 0);
                        }
                        Toast.makeText(mContext, addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AddRecordResponse> call, @NonNull Throwable t) {
                // dismissProgressDialog();
                Toast.makeText(mContext, "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void ProjectDetailsApi(String projectId, final String proCode) {
        if (projectId != null) {
            final ProjectDetailsRequest mProject = new ProjectDetailsRequest();
            LoginResponse userInfo = UserPreferences.getLoginedUser();
            mProject.setUserId(Integer.parseInt(userInfo.getData().getUId()));
            mProject.setProjectId(Integer.parseInt(projectId));

            /*String json = new Gson().toJson(mProject);
            LogUtil.printLog("ProjectDetailsApiReq", "ProjectDetailsApiReq: " + json);*/

            Retrofit retrofit = RetrofitUtil.getSimpleApi();
            CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
            Call<ProjectDetailsResponse> call = customerDetailAPI.getProjetDetails(mProject);
            call.enqueue(new Callback<ProjectDetailsResponse>() {
                @Override
                public void onResponse(@NonNull Call<ProjectDetailsResponse> call, @NonNull retrofit2.Response<ProjectDetailsResponse> response) {
                    try {
                        //dismissProgressDialog();
                        if (response.body() != null) {
                            ProjectDetailsResponse addRecordResponse = response.body();
                            if (Integer.parseInt(addRecordResponse.getStatus()) == 200) {
                                if (addRecordResponse.getData() != null) {
                                    ProjectDetailDataItem obj = addRecordResponse.getData();
                                    Project projectDetails = new Project();
                                    projectDetails.setNewProjectId(obj.getProjectId());
                                    projectDetails.setProjectImageName(obj.getProjectImage());
                                    projectDetails.setProjectName(obj.getProjectName());
                                    projectDetails.setTotalSnags(obj.getTotalSnag());
                                    projectDetails.setProjectImagePath(obj.getProjectImgurl());
                                    projectDetails.setDate(obj.getCreateDate());
                                    projectDetails.setProjectDis(obj.getProjectDes());
                                    projectDetails.setProjectSiteId(proCode);
                                    projectDetails.setProjectLocation(obj.getProjectLoc());
                                    projectDetails.setOwnername(obj.getProjectOwner());
                                    projectDetails.setSyncStatus(Integer.parseInt(obj.getStatus()));
                                    projectDetails.setServerId(obj.getServerId());
                                    projectDetails.setNewProjectId(obj.getProjectId());
                                    LocalDatabase.getInstance().updateFetchRecord(projectDetails);
                                }
                                // showProjectDetail(projectDetails);
                                // Toast.makeText(mContext,addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                            Toast.makeText(mContext, "server: " + addRecordResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ProjectDetailsResponse> call, @NonNull Throwable t) {
                    // dismissProgressDialog();
                    Toast.makeText(mContext, "Please try again later.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void deleteTempFile() {
        if (tempUri != null) {
            LogUtil.printLog(TAG, "temp uri " + tempUri);
            try {
              /*  File f = new File(tempUri.getPath());
                if (f.exists()) {
                    f.delete();
                }*/

                File dir = new File(tempUri);
                if (dir.exists() && dir.isDirectory()) {
                    String[] children = dir.list();
                    for (String child : children) {
                        new File(dir, child).delete();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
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

       /* Toast.makeText(requireActivity(),
                "Google Places API connection failed with error code:" +
                        connectionResult.getErrorCode(),
                Toast.LENGTH_LONG).show();*/
    }

    @Override
    public void onPause() {
        super.onPause();
        try {
            LogUtil.printLog("data", "on pause call add new project");
            mGoogleApiClient.stopAutoManage(requireActivity());
            mGoogleApiClient.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Util.hideKeyBoard(mActivity);
        try {
            mGoogleApiClient.stopAutoManage(requireActivity());
            mGoogleApiClient.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onCaptureImageResult(Intent data) {
        path = picUri;
        // CropImage.activity(path).start(mContext, this);
        //LogUtil.printLog("data","capture path= "+destination);
        //showImagePreview(thumbnail);
    }

    public Uri setImageUri() {
        ContextWrapper cw = new ContextWrapper(requireActivity());
        File directory = cw.getDir("imageDir", Context.MODE_PRIVATE);
        File file = new File(directory, System.currentTimeMillis() + ".png");
        Uri imgUri = Uri.fromFile(file);
        imagePath = file.getAbsolutePath();
        return imgUri;
    }

    public void GetImageFromGallery() {
        GalIntent = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

        requireActivity().startActivityForResult(Intent.createChooser(GalIntent, "Select Image From Gallery"), 2);
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.WEBP, 90, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }

    private byte[] bitmapToByte(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.WEBP, 90, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

    private Bitmap getScaledBitmap(Bitmap b, int reqWidth, int reqHeight) {
        int bWidth = b.getWidth();
        int bHeight = b.getHeight();

        int nWidth = bWidth;
        int nHeight = bHeight;

        if (nWidth > reqWidth) {
            int ratio = bWidth / reqWidth;
            if (ratio > 0) {
                nWidth = reqWidth;
                nHeight = bHeight / ratio;
            }
        }

        if (nHeight > reqHeight) {
            int ratio = bHeight / reqHeight;
            if (ratio > 0) {
                nHeight = reqHeight;
                nWidth = bWidth / ratio;
            }
        }
        return Bitmap.createScaledBitmap(b, nWidth, nHeight, true);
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
