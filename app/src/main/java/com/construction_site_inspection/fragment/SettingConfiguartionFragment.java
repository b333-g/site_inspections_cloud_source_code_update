package com.construction_site_inspection.fragment;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.location.places.Place;
import com.google.android.gms.location.places.PlaceBuffer;
import com.google.android.gms.location.places.Places;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.kyanogen.signatureview.SignatureView;
import com.construction_site_inspection.R;
import com.construction_site_inspection.app.Constant;
import com.construction_site_inspection.app.Root;
import com.construction_site_inspection.model.GeneralCustomization;
import com.construction_site_inspection.util.PlaceArrayAdapter;
import com.construction_site_inspection.util.Util;
import com.canhub.cropper.CropImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.app.Activity.RESULT_OK;


public class SettingConfiguartionFragment extends BaseFragment implements View.OnClickListener,
        GoogleApiClient.OnConnectionFailedListener,
        GoogleApiClient.ConnectionCallbacks{
    View view;

    private static final int REQUEST_PICK_IMAGE = 1002;
    private static final int REQUEST_CROP_IMAGE = 2342;


    @BindView(R.id.imageView_CaptureImgeByCamera)
    LinearLayout imageViewCamera;

    @BindView(R.id.imgSignature)
    ImageView imgSignature;

    @BindView(R.id.imageView_CaptureImgeByGallery)
    LinearLayout imageViewGallery;


    @BindView(R.id.edtCompanyName)
    EditText edtCompanyName;

    @BindView(R.id.edtPersonName)
    EditText edtPersonName;

   /* @BindView(R.id.edtCompanyBrief)
    EditText edtCompanyBrief;*/



    @BindView(R.id.edtCompanyLocation)
    EditText edtCompanyLocation;

    @BindView(R.id.imageView_ProjectImage)
    ImageView imageViewProjectImage;

    @BindView(R.id.txtPersonSignature)
    TextView txtPersonSignature;

    String strCompanyName,strCompanyLocation,strPersonName,strCompanyBrief,strContactNumber;
    private String imageSignFileName="";
    String imageFileName="";
    private TextView errorProjectLocation;

    @BindView(R.id.ll_AddSettingCompanyInfo)
    LinearLayout llAddSettingCompanyInfo;

    @BindView(R.id.ll_BackSettingCompanyInfo)
    LinearLayout ll_BackSettingCompanyInfo;


    private int REQUEST_CAMERA = 0, SELECT_FILE = 1;
    private String userChoosenTask;
    private static final int PERMISSION_REQUEST_CODE = 1;
    private static final int PERMISSION_REQUEST_CODE_33 = 2;
    private String captureType="";

    private Bitmap bitMapLogo;
    private  Bitmap bitmapSignature;
    private String path;
    private byte[] byteArrayImage;
    private static final String IMAGE_DIRECTORY = "/Site Inspection";
    private  Button clear,save;
    private ImageView imgCancel;
    private int GOOGLE_API_CLIENT_ID = 0;
    private SignatureView signatureView;
    private String strLogoName,strSignatureName;
    String logoPath="";
    String signaturePath="";

    private final int RESULT_CROP = 400;
    private Uri uri;
    private PlaceArrayAdapter mPlaceArrayAdapter;
    private GoogleApiClient mGoogleApiClient;
    GeneralCustomization obj;
    private Uri picUri;

    private LatLngBounds BOUNDS_MOUNTAIN_VIEW = new LatLngBounds(
            new LatLng(37.398160, -122.180831), new LatLng(37.430610, -121.972090));




    private AutoCompleteTextView mAutocompleteTextView;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
      //  Util.hideSoftKeyBoard(getActivity());

    }


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        view = LayoutInflater.from(container.getContext())
                .inflate(R.layout.activity_setting_configuration, container, false);
        ButterKnife.bind(this, view);
        Util.hideSoftKeyBoard(getActivity(),view);
        return view;
    }





    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        obj=new GeneralCustomization();
        obj=Util.getIssueLable(getActivity());
        imageViewProjectImage = (ImageView) view.findViewById(R.id.imageView_ProjectImage);
        edtCompanyName = (EditText) view.findViewById(R.id.edtCompanyName);
        edtPersonName = (EditText) view.findViewById(R.id.edtPersonName);
        //edtCompanyBrief = (EditText) view.findViewById(R.id.edtCompanyBrief);
        mAutocompleteTextView=(AutoCompleteTextView) view.findViewById(R.id.autoCompleteTextViewSettingCompanyInfoLocation);
        edtCompanyLocation=(EditText) view.findViewById(R.id.edtCompanyLocation);


        errorProjectLocation=(TextView)view.findViewById(R.id.errorProjectLocation);

        txtPersonSignature=(TextView) view.findViewById(R.id.txtPersonSignature);
        imageViewGallery = (LinearLayout) view.findViewById(R.id.imageView_CaptureImgeByGallery);
        imageViewCamera = (LinearLayout) view.findViewById(R.id.imageView_CaptureImgeByCamera);
        imgSignature = (ImageView) view.findViewById(R.id.imgSignature);

        showData();
        imageViewGallery.setOnClickListener(this);
        imageViewCamera.setOnClickListener(this);
        imgSignature.setOnClickListener(this);
        llAddSettingCompanyInfo.setOnClickListener(this);

        try{
            mGoogleApiClient = new GoogleApiClient.Builder(getActivity())
                    .addApi(Places.GEO_DATA_API)
                    .enableAutoManage(getActivity(), GOOGLE_API_CLIENT_ID, this)
                    .addConnectionCallbacks(this)
                    .build();
            mAutocompleteTextView = (AutoCompleteTextView)view.findViewById(R.id
                    .autoCompleteTextViewSettingCompanyInfoLocation);
            mAutocompleteTextView.setThreshold(3);

            mAutocompleteTextView.setOnItemClickListener(mAutocompleteClickListener);
            mPlaceArrayAdapter = new PlaceArrayAdapter(getActivity(), android.R.layout.simple_list_item_1,
                    BOUNDS_MOUNTAIN_VIEW, null);
            mAutocompleteTextView.setAdapter(mPlaceArrayAdapter);

        }catch(Exception e){

        }


    }

    private void showData() {
        String strCompanyName = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_NAME, "");

        String strPersonName = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.AUTHORIZE_PERSON, "");

        String strCompanyBrief = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_BRIEF, "");



        strLogoName = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_LOGO, "");

        logoPath= Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_LOGO_IMAGE_PATH, "");

        signaturePath= Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_PERSON_SIGNATURE_IMAGE_PATH, "");


        strSignatureName = Root.getDefaultAppSharedPreferences(getActivity())
                .getString(Constant.COMPANY_PERSON_SIGNATURE, "");

        String fullLogoImagePath=logoPath+"/"+strLogoName;
        String fullSignatureImagePath=signaturePath+"/"+strSignatureName;



        Log.d("data","full logo path = "+fullLogoImagePath);
        Log.d("data","logopath = "+logoPath+" "+strLogoName);

        //Log.d("data","full  path = "+fullSignatureImagePath);
        if (!strLogoName.equals("")) {
            Bitmap logoBitmap = getImageFileFromSDCard(fullLogoImagePath);
            imageViewProjectImage.setImageBitmap(logoBitmap);
        }else{
            imageViewProjectImage.setImageResource(R.drawable.no_image);
        }

        if (strSignatureName.equals("")) {
            imgSignature.setImageResource(R.drawable.no_image);
        }else{
            Bitmap signBitmap = getImageFileFromSDCard(fullSignatureImagePath);
            imgSignature.setImageBitmap(signBitmap);
        }
        edtCompanyName.setText(strCompanyName);

        edtPersonName.setText(strPersonName);
      //  mAutocompleteTextView.setText(strCompanyBrief);
        edtCompanyLocation.setText(strCompanyBrief);


        Log.d("data",""+fullLogoImagePath+" "+fullSignatureImagePath);

    }


    public String saveImage(Bitmap myBitmap) {

        return "";
    }


    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        //((MainActivity) getActivity()).setActionBarTitle(getString(R.string.Company_Info));
       // Util.hideSoftKeyBoard(getActivity());
    }



    @OnClick({R.id.ll_BackSettingCompanyInfo, R.id.ll_AddSettingCompanyInfo,
            R.id.imageView_CaptureImgeByGallery,R.id.imageView_CaptureImgeByCamera,
            R.id.imgSignature})
    public void onClick(View view) {
        try {

            switch (view.getId()) {
                case R.id.ll_AddSettingCompanyInfo:
                    Util.hideKeyBoard(getActivity());
                    Log.d("data", "raisd");
                    // if (!isValidate()) {
                    // getData();

                      /*  if (imageFileName.equals("")){
                            imageFileName=strLogoName;
                        }

                        if (imageSignFileName.equals("")){
                            imageSignFileName=strSignatureName;
                        }
                      */

                    strCompanyName=edtCompanyName.getText().toString();
                   // strCompanyLocation=mAutocompleteTextView.getText().toString();
                    strCompanyLocation=edtCompanyLocation.getText().toString();
                    strPersonName=edtPersonName.getText().toString();
                    strCompanyBrief=edtCompanyLocation.getText().toString();

                    String imageStorePath=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileName);
                    Log.d("data",""+imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());

                    if(!dir.exists()){
                        dir.mkdirs();
                        storeCompanyInfo(dir,imageStorePath);
                    }else{
                        storeCompanyInfo(dir,imageStorePath);
                    }

                    Util.hideKeyBoard(getActivity());
                    // }
                    break;


                case R.id.imageView_CaptureImgeByGallery:
                    Util.hideKeyBoard(getActivity());
                    captureType="gallery";
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();

                    } else {
                        loadProjectImage();
                    }
                    break;


                case R.id.imageView_CaptureImgeByCamera:
                    Util.hideKeyBoard(getActivity());
                    captureType="camera";
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPermission();

                    } else {
                        loadProjectImage();
                    }
                    break;


                case R.id.imgSignature:
                    Util.hideKeyBoard(getActivity());
                    // custom dialog
                    final Dialog dialog = new Dialog(getActivity());
                    dialog.setContentView(R.layout.signature_dialog);
                    dialog.setTitle(getString(R.string.title___));

                    // set the custom dialog components - text, image and button
                    signatureView =  (SignatureView)dialog.findViewById(R.id.signature_view);
                    clear = (Button)dialog. findViewById(R.id.clear);
                    save = (Button)dialog.findViewById(R.id.save);
                    imgCancel = (ImageView) dialog.findViewById(R.id.imgCancel);

                    clear.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            signatureView.clearCanvas();
                        }
                    });

                    save.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            bitmapSignature = signatureView.getSignatureBitmap();
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            imageSignFileName = "picture_" + timeStamp + ".jpg";
                            dialog.dismiss();
                            imgSignature.setImageBitmap(bitmapSignature);
                        }
                    });

                    imgCancel.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            dialog.dismiss();
                        }
                    });
                    dialog.show();

                    break;




                case R.id.ll_BackSettingCompanyInfo:
                    Log.d("data", "raisd");
                    Util.hideKeyBoard(getActivity());

                    if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        getActivity().getSupportFragmentManager().popBackStackImmediate();
                    }
                    break;



            }
        } catch (Exception e) {

        }

    }

    private void storeCompanyInfo(File dir, String imageStorePath) {
        new InsertCompanyInfoTask().execute("company_info");
        // storeImage(dir);
    }


    private class InsertCompanyInfoTask extends AsyncTask<String, Void,String> {
        InsertCompanyInfoTask(){
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }
        @Override
        protected String doInBackground(String... params) {
            String val=params[0];
            if(val.equals("company_info")){
                SharedPreferences.Editor edit= Root.getInstance().getDefaultAppSharedPreferences(getActivity()).edit();
                edit.putString(Constant.COMPANY_NAME, strCompanyName);
                edit.putString(Constant.COMPANY_LOCATION, strCompanyLocation);
                edit.putString(Constant.AUTHORIZE_PERSON, strPersonName);
                edit.putString(Constant.COMPANY_BRIEF, strCompanyBrief);

                if(!imageFileName.isEmpty()){
                    //   File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    // Get image storage path
                    String imageStorePath=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileName);
                    Log.d("data",""+imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    edit.putString(Constant.COMPANY_LOGO, imageFileName);
                    edit.putString(Constant.COMPANY_LOGO_IMAGE_PATH, imageStorePath);
                    if(!dir.exists()){
                        dir.mkdirs();
                        storeImageOne(dir);
                    }else{
                        storeImageOne(dir);
                    }
                    // String deleteImageOne=issueInfo.getIssueImagePathOne()+"/"+dbImageFileNameOne;
                    Log.d("data","image path "+path);
                    // deleteOldImageFile(deleteImageOne);
                }else{
                    edit.putString(Constant.COMPANY_LOGO, strLogoName);
                    edit.putString(Constant.COMPANY_LOGO_IMAGE_PATH, logoPath);

                }


                if(!imageSignFileName.isEmpty()){
                    //   File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
                    // Get image storage path
                    String imageStorePath=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileName);
                    Log.d("data",""+imageStorePath);
                    File dir = new File(imageStorePath);
                    System.out.println(dir.toString());
                    edit.putString(Constant.COMPANY_PERSON_SIGNATURE, imageSignFileName);
                    edit.putString(Constant.COMPANY_PERSON_SIGNATURE_IMAGE_PATH, imageStorePath);

                    if(!dir.exists()){
                        dir.mkdirs();
                        storeImageTwo(dir);
                    }else{
                        storeImageTwo(dir);
                    }
                    // String deleteImageOne=issueInfo.getIssueImagePathOne()+"/"+dbImageFileNameOne;
                    Log.d("data","image path "+path);
                    // deleteOldImageFile(deleteImageOne);
                }else{
                    edit.putString(Constant.COMPANY_PERSON_SIGNATURE, strSignatureName);
                    edit.putString(Constant.COMPANY_PERSON_SIGNATURE_IMAGE_PATH, signaturePath);

                }

                edit.apply();
                edit.commit();
            }
            return "Issue inserted";
        }



        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            dismissProgressDialog();
            Util.hideSoftKeyBoard(getActivity(),getView());
            deleteTempFile();
            if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
        }
    }


    private void deleteTempFile() {
        String tempUri=Util.getTempUri(getActivity());
        try {
            File dir = new File(tempUri);
            if (dir.isDirectory())
            {
                String[] children = dir.list();
                for (int i = 0; i < children.length; i++)
                {
                    new File(dir, children[i]).delete();
                }
            }
        } catch (Exception e) {

        }
    }


    private void storeImageOne(File dir) {
        OutputStream output;
        // Create a name for the saved image
        File file = new File(dir, imageFileName);
        try {
            float MAX_IMAGE_SIZE = 800;
            output = new FileOutputStream(file);
            if(bitMapLogo.getWidth()>800){
                Bitmap scaledBitmap = Util.scaleDown(bitMapLogo, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, output);
            }else{
                bitMapLogo.compress(Bitmap.CompressFormat.JPEG, 50, output);
            }
            output.flush();
            output.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }


    private void storeImageTwo(File dir) {
        OutputStream output;
        // Create a name for the saved image
        File file = new File(dir, imageSignFileName);
        try {
            float MAX_IMAGE_SIZE = 450;
            output = new FileOutputStream(file);
            if(bitmapSignature.getWidth()>500){
                Bitmap scaledBitmap = Util.scaleDown(bitmapSignature, MAX_IMAGE_SIZE, true);
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 100, output);
            }else{
                bitmapSignature.compress(Bitmap.CompressFormat.JPEG, 20, output);
            }
            output.flush();
            output.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }


    private void storeImage(File dir) {

        if(!imageFileName.isEmpty()){

            OutputStream output;

            // Create a name for the saved image
            File file = new File(dir, imageFileName);
            try {
                output = new FileOutputStream(file);
                // Compress into png format image from 0% - 100%
                // bitMap.compress(Bitmap.CompressFormat.JPEG, 100, output);
                output.flush();
                output.close();
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            String fullLogoImagePath=logoPath+"/"+strLogoName;
            Log.d("data","image path "+path);
            deleteOldImageFile(fullLogoImagePath);

            Log.d("data","image file name = "+imageFileName);

        }else{

        }

        if(!imageSignFileName.isEmpty()){

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bitmapSignature.compress(Bitmap.CompressFormat.JPEG, 20, bytes);
            String imageStorePath=Util.getImageStorePath(getActivity(),obj.getInternalPath(),imageFileName);
            Log.d("data",""+imageStorePath);
            File wallpaperDirectory = new File(imageStorePath);
            // have the object build the directory structure, if needed.
            if (!wallpaperDirectory.exists()) {
                wallpaperDirectory.mkdirs();
            }

            try {

                File f = new File(wallpaperDirectory, imageSignFileName);

                f.createNewFile();
                FileOutputStream fo = new FileOutputStream(f);
                fo.write(bytes.toByteArray());
                MediaScannerConnection.scanFile(getActivity(),
                        new String[]{f.getPath()},
                        new String[]{"image/jpeg"}, null);
                fo.close();
                Log.d("TAG", "File Saved::--->" + f.getAbsolutePath());

                //return f.getAbsolutePath();
            } catch (IOException e1) {
                e1.printStackTrace();
            }

            String fullSignatureImagePath=signaturePath+"/"+strSignatureName;
            deleteOldImageFile(fullSignatureImagePath);


        }else{

        }
       // Toast.makeText(getActivity(),"Successfully Saved",Toast.LENGTH_SHORT).show();
        if (getActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getActivity().getSupportFragmentManager().popBackStackImmediate();

        }

    }

    private void deleteOldImageFile(String file) {
        try{
            File f= new File(file);
            if(f.exists()){
                f.delete();
            }
        }catch (Exception e){

        }

    }


    //Run time permission
    // is a public method that is used to request permissions. We can ask for multiple permissions by passing a string array of permissions.
    /*private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (getActivity().checkSelfPermission( Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || getActivity().checkSelfPermission( Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || getActivity().checkSelfPermission( Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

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

        switch (requestCode) {
            case PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 &&
                        grantResults[0]== PackageManager.PERMISSION_GRANTED &&
                        grantResults[1]== PackageManager.PERMISSION_GRANTED &&
                        grantResults[2]== PackageManager.PERMISSION_GRANTED) {
                    loadProjectImage();

                } else {
                }
                break;
        }
    }
*/
    private void requestPermission() {
       /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                if (!Environment.isExternalStorageManager()) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    intent.addCategory("android.intent.category.DEFAULT");
                    intent.setData(Uri.parse(String.format("package:%s", getActivity().getApplicationContext().getPackageName())));
                    startActivityForResult(intent, 2296);
                } else if (getActivity().checkSelfPermission( Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        || getActivity().checkSelfPermission( Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                        || getActivity().checkSelfPermission( Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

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

            } catch (Exception e) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivityForResult(intent, 2296);
                e.printStackTrace();
            }
        } else*/
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED
                   /* || ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED*/
            ) {

                ActivityCompat.requestPermissions((Activity) getContext(), new String[]
                                {
                                        Manifest.permission.CAMERA,
                                        Manifest.permission.READ_MEDIA_IMAGES,
                                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        Manifest.permission.READ_EXTERNAL_STORAGE,
                                },
                        PERMISSION_REQUEST_CODE_33);
               // loadProjectImage();

            } else {
                loadProjectImage();
            }

        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (getActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                        || getActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                        || getActivity().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                    requestPermissions(new String[]
                                    {
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                            Manifest.permission.READ_EXTERNAL_STORAGE,
                                    },
                            PERMISSION_REQUEST_CODE);


                   //  loadProjectImage();
                } else {
                    loadProjectImage();
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        switch (requestCode) {
            case PERMISSION_REQUEST_CODE_33:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[2] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[3] == PackageManager.PERMISSION_GRANTED) {
                    loadProjectImage();

                } else {
                }
                break;
            case PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[1] == PackageManager.PERMISSION_GRANTED &&
                        grantResults[2] == PackageManager.PERMISSION_GRANTED) {
                    loadProjectImage();

                } else {
                }
                break;
            case 2296:
                requestPermission();
                break;
        }
    }

    private void loadProjectImage() {
        if (captureType.equals("camera")) {
            userChoosenTask = "Take Photo";
            cameraIntent();
            //storeImageInSDCard();
        }
        if (captureType.equals("gallery")) {
            userChoosenTask = "Choose from Library";
            galleryIntent();
            //storeImageInSDCard();
        }
    }

    private void galleryIntent() {
        selectImageLauncher.launch("image/*");
        if (getActivity() != null) {
            getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        }
        /*Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);//
        startActivityForResult(Intent.createChooser(intent, getString(R.string.select_file)), SELECT_FILE);
        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
  */  }

    private void cameraIntent() {
        picUri = getOutputPhotoFile(); // Using your existing Util method
        if (picUri != null) {
            takePictureLauncher.launch(picUri);
            if (getActivity() != null) {
                getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        }
        /*Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        picUri =Util.getOutputPhotoFile(getActivity());//Uri.fromFile(getOutputPhotoFile());
        intent.putExtra(MediaStore.EXTRA_OUTPUT, picUri);
        //intent.putExtra("URI", picUri);

        getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        startActivityForResult(intent, REQUEST_CAMERA);
  */  }


    private Uri getOutputPhotoFile() {
        String timeStamp = new SimpleDateFormat("yyyMMdd_HHmmss", Locale.US).format(new Date());
        File directory = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), "Site Inspection");
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                Log.e("getOutputPhotoFile", "Failed to create storage directory.");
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

            path = FileProvider.getUriForFile(getActivity(), this.getActivity().getPackageName() + ".provider", file);
        } else {
            path = Uri.fromFile(new File(directory.getPath() + File.separator + "IMG_"
                    + timeStamp + ".jpg"));
        }
        return path;
    }


    // Launcher for selecting an image from the gallery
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

    // Launcher for the image cropper itself
    private final ActivityResultLauncher<CropImageContractOptions> cropImageLauncher = registerForActivityResult(
            new CropImageContract(),
            result -> {
                if (result.isSuccessful()) {
                    // The cropped image is returned here
                    Uri resultUri = result.getUriContent();
                    try {
                        // Get the bitmap from the Uri and show it in your preview
                        bitMapLogo = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), resultUri);
                        showImagePreview(bitMapLogo);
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
                    onSelectFromGalleryResult(data);
                }
            }
            if (requestCode == REQUEST_CAMERA) {
                onCaptureImageResult(data);
            }
        }
        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE){
            CropImage.ActivityResult result = CropImage.getActivityResult(data);
            if (resultCode == RESULT_OK) {

                Uri resultUri = result.getUri();


                File file = new File(resultUri.getPath());
                String fileName = file.getName();
                try {
                    bitMapLogo = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), resultUri);
                    // setImage(bitmap);
                    showImagePreview(bitMapLogo);
                } catch (IOException e) {
                    e.printStackTrace();
                }

            } else if (resultCode == CropImage.CROP_IMAGE_ACTIVITY_RESULT_ERROR_CODE) {
                Exception error = result.getError();
            }
        }
    }
*/
    private void onCaptureImageResult(Intent data) {


       // CropImage.activity(picUri).start(getContext(), this);
        //  showImagePreview();
    }


    private void onSelectFromGalleryResult(Intent data) {
        bitMapLogo = null;
        if (data != null) {
            try {
                bitMapLogo = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), data.getData());

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        uri = data.getData();
       // CropImage.activity(uri).start(getContext(), this);

    }


    private void showImagePreview(final Bitmap bm) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
        String timeStamp = dateFormat.format(new Date());
        imageFileName = "picture_" + timeStamp + ".jpg";
        // final Bitmap b = getScaledBitmap(bm, 240, 210);
        Log.e("data", "front image");
        // String bitmap = bitmapToBase64(b);
        imageViewProjectImage.setImageBitmap(bm);
    }



   /* private void storeImageInSDCard() {
       // File photo = new File(Environment.getExternalStorageDirectory()+"/Site Inspection");
          Log.d("data",""+imageStorePath);
        File dir = new File(imageStorePath);

        System.out.println(dir.toString());
        if(!dir.exists()){
            dir.mkdirs();
            storeImage(dir,imageStorePath);
        }else{
            storeImage(dir,imageStorePath);
        }
    }*/




    private boolean isValidate() {
        boolean hasError = false;
        if (!TextUtils.isEmpty(edtCompanyName.getText().toString().trim())) {
            edtCompanyName.setError(null);
        } else {
            hasError = true;
            edtCompanyName.setError("Please enter Company name");
        }

        if (!TextUtils.isEmpty(edtPersonName.getText().toString().trim())) {
            edtPersonName.setError(null);
        } else {
            hasError = true;
            edtPersonName.setError("Please enter Authorize Person name");
        }

       /* if (!TextUtils.isEmpty(edtCompanyBrief.getText().toString().trim())) {
            edtCompanyBrief.setError(null);
        } else {
            hasError = true;
            edtCompanyBrief.setError("Please enter Company Brief");
        }
*/
      /*  if (imageSignFileName.equals(imageSignFileName)){
            hasError = true;
            Toast.makeText(getActivity(),"Write Signature",Toast.LENGTH_SHORT).show();
        }else {
            hasError=false;
        }

        if (imageFileName.equals(imageFileName)){
            hasError = true;
            Toast.makeText(getActivity(),"Select Company Logo",Toast.LENGTH_SHORT).show();
        }else {
            hasError=false;
        }*/
        return hasError;
    }

    public void getData(){

    }


    private Bitmap getImageFileFromSDCard(String filePath){
        Bitmap bitmap = null;
        File file = new File(filePath);
        try {
            FileInputStream fis = new FileInputStream(file);
            bitmap = BitmapFactory.decodeStream(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return bitmap;
    }




    private AdapterView.OnItemClickListener mAutocompleteClickListener
            = new AdapterView.OnItemClickListener() {
        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            final PlaceArrayAdapter.PlaceAutocomplete item = mPlaceArrayAdapter.getItem(position);
            final String placeId = String.valueOf(item.placeId);
            Log.i("location", "Selected: " + item.description);
            PendingResult<PlaceBuffer> placeResult = Places.GeoDataApi
                    .getPlaceById(mGoogleApiClient, placeId);
            placeResult.setResultCallback(mUpdatePlaceDetailsCallback);
            Log.i("location", "Fetching details for ID: " + item.placeId);
        }
    };

    private ResultCallback<PlaceBuffer> mUpdatePlaceDetailsCallback
            = new ResultCallback<PlaceBuffer>() {
        @Override
        public void onResult(PlaceBuffer places) {
            if (!places.getStatus().isSuccess()) {
                Log.e("location", "Place query did not complete. Error: " +
                        places.getStatus().toString());
                return;
            }
            // Selecting the first object buffer.
            final Place place = places.get(0);
            CharSequence attributions = places.getAttributions();


        }
    };






    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }



    @Override
    public void onStart() {
        super.onStart();




    }



    @Override
    public void onConnected(@Nullable Bundle bundle) {
        mPlaceArrayAdapter.setGoogleApiClient(mGoogleApiClient);
        Log.i("location", "Google Places API connected.");
    }

    @Override
    public void onConnectionSuspended(int i) {
        mPlaceArrayAdapter.setGoogleApiClient(null);
        Log.e("location", "Google Places API connection suspended.");
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {


    }

    @Override
    public void onPause() {
        super.onPause();

        try{
            Log.d("data","on pause call add new project");
            mGoogleApiClient.stopAutoManage(getActivity());
            mGoogleApiClient.disconnect();

        }catch(Exception e){

        }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try{
            Log.d("data","on pause call add new project");
            mGoogleApiClient.stopAutoManage(getActivity());
            mGoogleApiClient.disconnect();

        }catch(Exception e){

        }
    }

}



