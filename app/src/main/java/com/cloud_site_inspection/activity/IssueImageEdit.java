package com.cloud_site_inspection.activity;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Toast;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.adapter.LineStrokeSizeAdapter;
import com.cloud_site_inspection.fragment.AddNewIssueFragment;
import com.cloud_site_inspection.fragment.EditIssue;
import com.cloud_site_inspection.ui.BaseActivity;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.Util;
import com.canhub.cropper.CropImage;
//
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import petrov.kristiyan.colorpicker.ColorPicker;
import yuku.ambilwarna.AmbilWarnaDialog;

import static com.cloud_site_inspection.fragment.AddNewIssueFragment.customView;
import static com.cloud_site_inspection.fragment.AddNewIssueFragment.imageViewIssueImageFive;
import static com.cloud_site_inspection.fragment.AddNewIssueFragment.imageViewIssueImageFour;
import static com.cloud_site_inspection.fragment.AddNewIssueFragment.imageViewIssueImageOne;
import static com.cloud_site_inspection.fragment.AddNewIssueFragment.imageViewIssueImageThree;
import static com.cloud_site_inspection.fragment.AddNewIssueFragment.imageViewIssueImageTwo;
import static com.cloud_site_inspection.fragment.EditIssue.imageViewIssueImageFiveEdit;
import static com.cloud_site_inspection.fragment.EditIssue.imageViewIssueImageFourEdit;
import static com.cloud_site_inspection.fragment.EditIssue.imageViewIssueImageOneEdit;
import static com.cloud_site_inspection.fragment.EditIssue.imageViewIssueImageThreeEdit;
import static com.cloud_site_inspection.fragment.EditIssue.imageViewIssueImageTwoEdit;

import androidx.activity.result.ActivityResultLauncher;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.widget.ImageViewCompat;

public class IssueImageEdit extends BaseActivity {

    SharedPreferences sharedPreferences;
    @BindView(R.id.btn_line_tool)
    ImageView btn_line_tool;
    @BindView(R.id.btn_text_tool)
    ImageView btn_text_tool;
    @BindView(R.id.btn_draw_tool)
    ImageView btn_draw_tool;
    @BindView(R.id.btn_circle_tool)
    ImageView btn_circle_tool;
    @BindView(R.id.btn_rect_tool)
    ImageView btn_rect_tool;
    @BindView(R.id.ll_BackIssueImageEdit)
    LinearLayout llBackIssueImageEdit;
    @BindView(R.id.ll_line)
    LinearLayout llLine;
    @BindView(R.id.ll_Text)
    LinearLayout llText;
    @BindView(R.id.ll_arrow)
    LinearLayout llArrow;
    @BindView(R.id.ll_pen)
    LinearLayout llPen;
    @BindView(R.id.ll_circle)
    LinearLayout llCircle;
    @BindView(R.id.ll_rect)
    LinearLayout llRect;
    @BindView(R.id.ll_RotateMoveText)
    RelativeLayout rlRotateTextAndHideShow;
    @BindView(R.id.ll_EditImageSave)
    LinearLayout llEditImageSave;
    Uri imageUri;
    String path = "";
    ImageView imageView;
    String from = "";
    int mWidth;
    int mHeight;
    String image;
    String imageFileNameOne = "";
    String imageFilePathOne = "";
    String imageFileNameTwo = "";
    String imageFilePathTwo = "";
    String imageFileNameThree = "";
    String imageFilePathThree = "";
    String imageFileNameFour = "";
    String imageFilePathFour = "";
    String imageFileNameFive = "";
    String imageFilePathFive = "";
    private ImageView colorPlatteBtn;
    private ImageView btnTextRotation;
    private Spinner selectStrokeSize;
    private String[] fontSizes = {"15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26",
            "27", "28", "29", "30", "31", "32", "33", "34", "35"};

    private static Bitmap rotateImageIfRequired(Context context, Bitmap img, Uri selectedImage) throws IOException {

        InputStream input = context.getContentResolver().openInputStream(selectedImage);
        ExifInterface ei;
        if (Build.VERSION.SDK_INT > 23)
            ei = new ExifInterface(input);
        else
            ei = new ExifInterface(selectedImage.getPath());

        int orientation = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);

        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                return rotateImage(img, 90);
            case ExifInterface.ORIENTATION_ROTATE_180:
                return rotateImage(img, 180);
            case ExifInterface.ORIENTATION_ROTATE_270:
                return rotateImage(img, 270);
            default:
                return img;
        }
    }

    private static Bitmap rotateImage(Bitmap img, int degree) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degree);
        Bitmap rotatedImg = Bitmap.createBitmap(img, 0, 0, img.getWidth(), img.getHeight(), matrix, true);
        img.recycle();
        return rotatedImg;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.issue_image_edit);
        Util.hideKeyBoard(IssueImageEdit.this);
        mWidth = mHeight = 0;
        sharedPreferences
                = getBaseContext().getSharedPreferences("SnagGlideBitmap",
                MODE_PRIVATE);
        colorPlatteBtn = findViewById(R.id.btn_color_palette);
        btnTextRotation = findViewById(R.id.btn_image_rotation);
        selectStrokeSize = findViewById(R.id.spinner_select_stroke);
        selectStrokeSize.setAdapter(new LineStrokeSizeAdapter());
        selectStrokeSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                switch (i) {
                    case 0:
                        customView.setLineStrokeSize(10);
                        break;
                    case 1:
                        customView.setLineStrokeSize(17);
                        break;
                    case 2:
                        customView.setLineStrokeSize(25);
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        customView = findViewById(R.id.custom_layout);
        ButterKnife.bind(this);

        Intent intent = getIntent();
        from = intent.getStringExtra("from");
        if (from.equalsIgnoreCase("EditIssueDetail")) {
            imageUri = Uri.parse(intent.getStringExtra("image_path"));
            if (!(imageUri == null) && !imageUri.getPath().equalsIgnoreCase("no_image_path")) {
                setImageOnCanvas(imageUri);
            } else {
                String edit = intent.getStringExtra("edit");
                image = intent.getStringExtra("image");
                if (edit.equalsIgnoreCase("yes") && image.equalsIgnoreCase("image1")) {
                    imageFileNameOne = intent.getStringExtra("name");
                    imageFilePathOne = intent.getStringExtra("filePath");
                    imageUri = Uri.parse(imageFilePathOne + "/" + imageFileNameOne);

                    String dstPath = Environment.getExternalStorageDirectory() + "/temp/";
                    File fileIn = new File(String.valueOf(imageUri));
                    File dscFile = new File(dstPath);
                    try {
                        File expFile = exportFile(fileIn, dscFile, imageFileNameOne);
                        //File fileIn = new File(file);
                        imageUri = Uri.fromFile(expFile);
                        //Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", fileIn);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }


                    Bitmap bitmap = ((BitmapDrawable) imageViewIssueImageOneEdit.getDrawable()).getBitmap();
                    setImageOnCanvas(bitmap);
                }

                if (edit.equalsIgnoreCase("yes") && image.equalsIgnoreCase("image2")) {
                    imageFileNameTwo = intent.getStringExtra("name");
                    imageFilePathTwo = intent.getStringExtra("filePath");
                    imageUri = Uri.parse(imageFilePathTwo + "/" + imageFileNameTwo);
                    String dstPath = Environment.getExternalStorageDirectory() + "/temp/";
                    File fileIn = new File(String.valueOf(imageUri));
                    File dscFile = new File(dstPath);
                    try {
                        File expFile = exportFile(fileIn, dscFile, imageFileNameTwo);
                        //File fileIn = new File(file);
                        imageUri = Uri.fromFile(expFile);
                        //Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", fileIn);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    Bitmap bitmap = ((BitmapDrawable) imageViewIssueImageTwoEdit.getDrawable()).getBitmap();
                    setImageOnCanvas(bitmap);
                }

                if (edit.equalsIgnoreCase("yes") && image.equalsIgnoreCase("image3")) {
                    imageFileNameThree = intent.getStringExtra("name");
                    imageFilePathThree = intent.getStringExtra("filePath");
                    imageUri = Uri.parse(imageFilePathThree + "/" + imageFileNameThree);
                    String dstPath = Environment.getExternalStorageDirectory() + "/temp/";
                    File fileIn = new File(String.valueOf(imageUri));
                    File dscFile = new File(dstPath);
                    try {
                        File expFile = exportFile(fileIn, dscFile, imageFileNameThree);
                        //File fileIn = new File(file);
                        imageUri = Uri.fromFile(expFile);
                        //Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", fileIn);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    Bitmap bitmap = ((BitmapDrawable) imageViewIssueImageThreeEdit.getDrawable()).getBitmap();
                    setImageOnCanvas(bitmap);
                }

                if (edit.equalsIgnoreCase("yes") && image.equalsIgnoreCase("image4")) {
                    imageFileNameFour = intent.getStringExtra("name");
                    imageFilePathFour = intent.getStringExtra("filePath");
                    imageUri = Uri.parse(imageFilePathFour + "/" + imageFileNameFour);
                    String dstPath = Environment.getExternalStorageDirectory() + "/temp/";
                    File fileIn = new File(String.valueOf(imageUri));
                    File dscFile = new File(dstPath);
                    try {
                        File expFile = exportFile(fileIn, dscFile, imageFileNameFour);
                        //File fileIn = new File(file);
                        imageUri = Uri.fromFile(expFile);
                        //Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", fileIn);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    Bitmap bitmap = ((BitmapDrawable) imageViewIssueImageFourEdit.getDrawable()).getBitmap();
                    setImageOnCanvas(bitmap);
                }

                if (edit.equalsIgnoreCase("yes") && image.equalsIgnoreCase("image5")) {
                    imageFileNameFive = intent.getStringExtra("name");
                    imageFilePathFive = intent.getStringExtra("filePath");
                    imageUri = Uri.parse(imageFilePathFive + "/" + imageFileNameFive);
                    String dstPath = Environment.getExternalStorageDirectory() + "/temp/";
                    File fileIn = new File(String.valueOf(imageUri));
                    File dscFile = new File(dstPath);
                    try {
                        File expFile = exportFile(fileIn, dscFile, imageFileNameFive);
                        //File fileIn = new File(file);
                        imageUri = Uri.fromFile(expFile);
                        //Uri u = FileProvider.getUriForFile(getActivity(), getActivity().getApplicationContext().getPackageName() + ".provider", fileIn);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    Bitmap bitmap = ((BitmapDrawable) imageViewIssueImageFiveEdit.getDrawable()).getBitmap();
                    setImageOnCanvas(bitmap);
                }
            }
        }

       /* if(edit.equalsIgnoreCase("yes")&& image.equalsIgnoreCase("image1")){
            Bitmap bitmap = ((BitmapDrawable)imageViewIssueImageOne.getDrawable()).getBitmap();
            setImageOnCanvas(bitmap);
        }
        if(edit.equalsIgnoreCase("yes")&& image.equalsIgnoreCase("image2")){
            Bitmap bitmap = ((BitmapDrawable)imageViewIssueImageTwo.getDrawable()).getBitmap();
            setImageOnCanvas(bitmap);
        }

        else{
            setImageOnCanvas(imageUri);
        }*/

        if (from.equalsIgnoreCase("AddNewissueFragment")) {
            imageUri = Uri.parse(intent.getStringExtra("image_path"));
            setImageOnCanvas(imageUri);
        }
    }

    private File exportFile(File src, File dst, String fileName) throws IOException {

        //if folder does not exist
        if (!dst.exists()) {
            if (!dst.mkdir()) {
                return null;
            }
        }

        File expFile = new File(dst.getPath() + File.separator + fileName);
        FileChannel inChannel = null;
        FileChannel outChannel = null;

        try {
            inChannel = new FileInputStream(src).getChannel();
            outChannel = new FileOutputStream(expFile).getChannel();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        try {
            inChannel.transferTo(0, inChannel.size(), outChannel);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (inChannel != null)
                inChannel.close();
            if (outChannel != null)
                outChannel.close();
        }

        return expFile;
    }

    private void setImageOnCanvas(Bitmap bitmap) {
        customView.setImageBitmap(bitmap);
    }

    //Draw Image on Canvas
    private void setImageOnCanvas(Uri photoUri) {
        try {
            int MAX_HEIGHT = 1024;
            int MAX_WIDTH = 1024;
            Bitmap b = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            LogUtil.printLog("data", "bitmap w h =" + b.getWidth() + " " + b.getHeight());

            if (b.getWidth() < MAX_WIDTH || b.getHeight() < MAX_HEIGHT || b.getWidth() == 1080 && b.getHeight() == 1920) {
                Display display = getWindowManager().getDefaultDisplay();
                int displayWidth = display.getWidth();
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;

                Rect rect = new Rect();
                rect.set(0, 0, 0, 0);
                int width = options.outWidth;
                if (width > displayWidth) {
                    int widthRatio = Math.round((float) width / (float) displayWidth);
                    options.inSampleSize = widthRatio;
                }
                options.inJustDecodeBounds = false;
                Bitmap scaledBitmap = BitmapFactory.decodeStream(
                        getContentResolver().openInputStream(photoUri), rect, options);

                customView.setImageBitmap(scaledBitmap);

            } else {

                Bitmap bitmap = handleSamplingAndRotationBitmap(getApplicationContext(), photoUri);
                customView.setImageBitmap(bitmap);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Bitmap handleSamplingAndRotationBitmap(Context context, Uri selectedImage)
            throws IOException {
        int MAX_HEIGHT = 1024;
        int MAX_WIDTH = 1024;

        Display display = getWindowManager().getDefaultDisplay();
        int displayWidth = display.getWidth();
        // First decode with inJustDecodeBounds=true to check dimensions
        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = false;
      /*  int width = options.outWidth;
        if (width > displayWidth) {
            int widthRatio = Math.round((float) width / (float) displayWidth);
            options.inSampleSize = widthRatio;
        }
*/
        InputStream imageStream = context.getContentResolver().openInputStream(selectedImage);
        BitmapFactory.decodeStream(imageStream, null, options);
        if (imageStream != null) {
            imageStream.close();
        }

        // Calculate inSampleSize
        options.inSampleSize = calculateInSampleSize(options, MAX_WIDTH, MAX_HEIGHT);

        // Decode bitmap with inSampleSize set
        options.inJustDecodeBounds = false;
        imageStream = context.getContentResolver().openInputStream(selectedImage);
        Bitmap img = BitmapFactory.decodeStream(imageStream, null, options);

        img = rotateImageIfRequired(context, img, selectedImage);
        return img;
    }

    private int calculateInSampleSize(BitmapFactory.Options options,
                                      int reqWidth, int reqHeight) {
        // Raw height and width of image
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {

            // Calculate ratios of height and width to requested height and width
            final int heightRatio = Math.round((float) height / (float) reqHeight);
            final int widthRatio = Math.round((float) width / (float) reqWidth);

            // Choose the smallest ratio as inSampleSize value, this will guarantee a final image
            // with both dimensions larger than or equal to the requested height and width.
            inSampleSize = heightRatio < widthRatio ? heightRatio : widthRatio;

            final float totalPixels = width * height;

            final float totalReqPixelsCap = reqWidth * reqHeight * 2;

            while (totalPixels / (inSampleSize * inSampleSize) > totalReqPixelsCap) {
                inSampleSize++;
            }
        }
        return inSampleSize;
    }

    private Bitmap imageViewToBitmap(ImageView view) {
        return ((BitmapDrawable) view.getDrawable()).getBitmap();
    }

    public String convertToBase64(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream);
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT);
    }

    @OnClick({R.id.ll_undo, R.id.ll_redo, R.id.ll_camera, R.id.ll_colorPalette, R.id.ll_Text, R.id.ll_arrow,
            R.id.ll_line, R.id.ll_pen, R.id.ll_circle, R.id.ll_rect,
            R.id.ll_EditImageSave, R.id.layout_CropTool, R.id.ll_BackIssueImageEdit})
    public void onClick(View view) {
        try {

            switch (view.getId()) {
                case R.id.ll_line:
                    LogUtil.printLog("data", "raisd");
                    highlightSelectionTool(view, llLine);
                    customView.setCurrentToolId(1);
                    break;


                case R.id.ll_undo:
                    LogUtil.printLog("data", "raisd");
                    customView.undo();
                    break;


                case R.id.ll_redo:
                    LogUtil.printLog("data", "raisd");
                    customView.redo();
                    break;

                case R.id.ll_camera:
                    LogUtil.printLog("data", "raisd");
                    //customView.undo();
                    break;


                case R.id.ll_colorPalette:
                    LogUtil.printLog("data", "raisd");
                    btnColorPalette(view);
                    break;


                case R.id.ll_Text:
                    LogUtil.printLog("data", "raisd");
                    btnTextTool(btn_text_tool);
                    break;


                case R.id.ll_arrow:
                    LogUtil.printLog("data", "raisd");
                    customView.setCurrentToolId(4);
                    highlightSelectionTool(view, llArrow);
                    break;


                case R.id.ll_pen:
                    LogUtil.printLog("data", "raisd");
                    highlightSelectionTool(view, llPen);
                    customView.setCurrentToolId(6);
                    break;

                case R.id.ll_circle:
                    LogUtil.printLog("data", "raisd");
                    highlightSelectionTool(view, llCircle);
                    customView.setCurrentToolId(2);
                    break;

                case R.id.ll_rect:
                    LogUtil.printLog("data", "raisd");
                    customView.setCurrentToolId(5);
                    highlightSelectionTool(view, llRect);
                    break;

                case R.id.ll_BackIssueImageEdit:
                    finish();
                    //overridePendingTransition(R.anim.slide_out_right, R.anim.slide_in_left);

                    break;


                case R.id.ll_EditImageSave:

                    Util.hideSoftKeyBoard(IssueImageEdit.this);
                    if (from.equalsIgnoreCase("AddNewissueFragment")) {

                        customView.setDrawingCacheEnabled(true);
                        Bitmap bitmap = customView.getDrawingCache(true).copy(Bitmap.Config.ARGB_8888, false);
                        customView.destroyDrawingCache();

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueOneByGallery")) {
                            imageViewIssueImageOne.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            AddNewIssueFragment.issueImageOneName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.bitmapOne = bitmap;
                        }

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueTwoByGallery")) {
                            imageViewIssueImageTwo.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            AddNewIssueFragment.issueImageTwoName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.bitmapTwo = bitmap;

                        }

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueThreeByGallery")) {
                            imageViewIssueImageThree.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            AddNewIssueFragment.issueImageThreeName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.bitmapThree = bitmap;

                        }

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueFourByGallery")) {
                            imageViewIssueImageFour.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            AddNewIssueFragment.issueImageFourName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.bitmapFour = bitmap;
                        }

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueFiveByGallery")) {
                            imageViewIssueImageFive.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.issueImageFiveName = imageFileName;
                            AddNewIssueFragment.bitmapFive = bitmap;

                        }

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueOneByCamera")) {
                            imageViewIssueImageOne.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            AddNewIssueFragment.issueImageOneName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.bitmapOne = bitmap;
                        }


                        if (AddNewIssueFragment.captureType.equals("CaptureIssueTwoByCamera")) {
                            imageViewIssueImageTwo.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.issueImageTwoName = imageFileName;
                            AddNewIssueFragment.bitmapTwo = bitmap;
                        }

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueThreeByCamera")) {
                            imageViewIssueImageThree.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.issueImageThreeName = imageFileName;
                            AddNewIssueFragment.bitmapThree = bitmap;
                        }

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueFourByCamera")) {
                            imageViewIssueImageFour.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.issueImageFourName = imageFileName;
                            AddNewIssueFragment.bitmapFour = bitmap;
                        }

                        if (AddNewIssueFragment.captureType.equals("CaptureIssueFiveByCamera")) {
                            imageViewIssueImageFive.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            String imageFileName = "picture_" + timeStamp + ".jpg";
                            AddNewIssueFragment.issueImageFiveName = imageFileName;
                            AddNewIssueFragment.bitmapFive = bitmap;
                        }
                        customView.setDrawingCacheEnabled(false);
                        trimCache();
                        Util.hideKeyBoard(this);
                        finish();
                    }
                    if (from.equalsIgnoreCase("EditIssueDetail")) {
                        Util.hideKeyBoard(this);
                        customView.setDrawingCacheEnabled(true);
                        Bitmap bitmap = customView.getDrawingCache(true).copy(Bitmap.Config.ARGB_8888, false);
                        customView.destroyDrawingCache();
                        LogUtil.printLog("data", "capture type" + EditIssue.captureType);

                        if (EditIssue.captureType.equals("CaptureIssueOneByGallery")) {
                            imageViewIssueImageOneEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageOneName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapOne = bitmap;
                            // Util.hideKeyBoard(this);
                        }


                        if (EditIssue.captureType.equals("CaptureIssueTwoByGallery")) {
                            imageViewIssueImageTwoEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageTwoName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapTwo = bitmap;
                            // Util.hideKeyBoard(this);
                        }

                        if (EditIssue.captureType.equals("CaptureIssueThreeByGallery")) {
                            imageViewIssueImageThreeEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageThreeName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapThree = bitmap;
                        }

                        if (EditIssue.captureType.equals("CaptureIssueFourByGallery")) {
                            imageViewIssueImageFourEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageFourName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapFour = bitmap;

                        }

                        if (EditIssue.captureType.equals("CaptureIssueFiveByGallery")) {
                            imageViewIssueImageFiveEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageFiveName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapFive = bitmap;
                        }

                        if (EditIssue.captureType.equals("CaptureIssueOneByCamera")) {
                            imageViewIssueImageOneEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageOneName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapOne = bitmap;
                            //Util.hideKeyBoard(this);
                        }

                        if (EditIssue.captureType.equals("CaptureIssueTwoByCamera")) {
                            imageViewIssueImageTwoEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageTwoName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapTwo = bitmap;
                            // Util.hideKeyBoard(this);
                        }

                        if (EditIssue.captureType.equals("CaptureIssueThreeByCamera")) {
                            imageViewIssueImageThreeEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageThreeName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapThree = bitmap;

                        }

                        if (EditIssue.captureType.equals("CaptureIssueFourByCamera")) {
                            imageViewIssueImageFourEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageFourName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapFour = bitmap;
                        }

                        if (EditIssue.captureType.equals("CaptureIssueFiveByCamera")) {
                            imageViewIssueImageFiveEdit.setImageBitmap(bitmap);
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
                            String timeStamp = dateFormat.format(new Date());
                            EditIssue.issueImageFiveName = "picture_" + timeStamp + ".jpg";
                            EditIssue.bitmapFive = bitmap;

                        }

                        SharedPreferences.Editor myEdit = sharedPreferences.edit();

                        if (EditIssue.captureType.equalsIgnoreCase("NoCaptureType")) {
                            LogUtil.printLog("data", "capture type" + EditIssue.captureType);
                            if (image.equalsIgnoreCase("image1")) {
                                imageViewIssueImageOneEdit.setImageBitmap(bitmap);
                                Bitmap imaageBitmap = imageViewToBitmap(imageViewIssueImageOneEdit);
                                myEdit.putString("image1", convertToBase64(imaageBitmap));
                                updateImageOne(imageFilePathOne, bitmap);
                            }


                            if (image.equalsIgnoreCase("image2")) {
                                imageViewIssueImageTwoEdit.setImageBitmap(bitmap);
                                Bitmap imaageBitmap = imageViewToBitmap(imageViewIssueImageTwoEdit);
                                myEdit.putString("image2", convertToBase64(imaageBitmap));
                                updateImageTwo(imageFilePathTwo, bitmap);
                            }

                            if (image.equalsIgnoreCase("image3")) {
                                imageViewIssueImageThreeEdit.setImageBitmap(bitmap);
                                Bitmap imaageBitmap = imageViewToBitmap(imageViewIssueImageThreeEdit);
                                myEdit.putString("image3", convertToBase64(imaageBitmap));
                                updateImageThree(imageFilePathThree, bitmap);
                            }

                            if (image.equalsIgnoreCase("image4")) {
                                imageViewIssueImageFourEdit.setImageBitmap(bitmap);
                                Bitmap imaageBitmap = imageViewToBitmap(imageViewIssueImageFourEdit);
                                myEdit.putString("image4", convertToBase64(imaageBitmap));
                                updateImageFour(imageFilePathFour, bitmap);
                            }

                            if (image.equalsIgnoreCase("image5")) {
                                imageViewIssueImageFiveEdit.setImageBitmap(bitmap);
                                Bitmap imaageBitmap = imageViewToBitmap(imageViewIssueImageFiveEdit);
                                myEdit.putString("image5", convertToBase64(imaageBitmap));
                                updateImageFive(imageFilePathFive, bitmap);
                            }
                            myEdit.apply();
                        }
                        customView.setDrawingCacheEnabled(false);
                        trimCache();
                        finish();
                    }

                    break;

                case R.id.layout_CropTool:
                    LogUtil.printLog("data", "raisd");
                    Util.hideKeyBoard(this);
                    btnCropTool(view);

                    break;


            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // dismiss();
        //frag.dismiss();
    }

    private void updateImageOne(String imageFilePathOne, Bitmap bitmap) {

        File file = new File(imageFilePathOne, imageFileNameOne);
        LogUtil.printLog("data", "hello " + file.getPath() + " " + bitmap.getWidth());
        if (file.exists()) file.delete();
        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void updateImageTwo(String imageFilePathTwo, Bitmap bitmap) {
        File file = new File(imageFilePathTwo, imageFileNameTwo);
        LogUtil.printLog("data", "hello " + file.getPath() + " " + bitmap.getWidth());
        if (file.exists()) file.delete();
        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateImageThree(String imageFilePathThree, Bitmap bitmap) {
        File file = new File(imageFilePathThree, imageFileNameThree);
        LogUtil.printLog("data", "hello " + file.getPath() + " " + bitmap.getWidth());
        if (file.exists()) file.delete();
        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateImageFour(String imageFilePathFour, Bitmap bitmap) {
        File file = new File(imageFilePathFour, imageFileNameFour);
        LogUtil.printLog("data", "hello " + file.getPath() + " " + bitmap.getWidth());
        if (file.exists()) file.delete();
        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateImageFive(String imageFilePathFive, Bitmap bitmap) {
        File file = new File(imageFilePathFive, imageFileNameFive);
        LogUtil.printLog("data", "hello " + file.getPath() + " " + bitmap.getWidth());
        if (file.exists()) file.delete();
        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void trimCache() {
        File cacheDir = getApplicationContext().getCacheDir();
        File[] files = cacheDir.listFiles();
        if (files != null) {
            for (File file : files)
                file.delete();
        }
    }

    public void btnCropTool(View view) {
        LogUtil.printLog("data", "crop " + imageUri);
   //     CropImage.activity(imageUri).start(this);
        // 2. Define crop options and launch the new launcher
        if (imageUri != null) {
            CropImageOptions cropOptions = new CropImageOptions();
            cropOptions.guidelines = CropImageView.Guidelines.ON;
            // You can add more options here if needed
            // cropOptions.fixAspectRatio = true;
            // cropOptions.activityTitle = "Crop Image";

            CropImageContractOptions options = new CropImageContractOptions(imageUri, cropOptions);
            cropImageLauncher.launch(options);
        } else {
            Toast.makeText(this, "No image to crop", Toast.LENGTH_SHORT).show();
        }

    }

    private final ActivityResultLauncher<CropImageContractOptions> cropImageLauncher =
            registerForActivityResult(new CropImageContract(), result -> {
                if (result.isSuccessful()) {
                    // Crop was successful, get the resulting Uri
                    Uri resultUri = result.getUriContent();
                    LogUtil.printLog("data", "crop " + resultUri);
                    setImageOnCanvas(resultUri);
                } else {
                    // An error occurred during cropping or the user cancelled
                    Exception error = result.getError();
                    if (error != null) {
                        LogUtil.printLog("data", "crop " + error);
                    }
                }
            });

   /* @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE) {
            CropImage.ActivityResult result = CropImage.getActivityResult(data);
            if (resultCode == RESULT_OK) {
                Uri resultUri = result.getUri();
                LogUtil.printLog("data", "crop " + resultUri);
                setImageOnCanvas(resultUri);
            } else if (resultCode == CropImage.CROP_IMAGE_ACTIVITY_RESULT_ERROR_CODE) {
                Exception error = result.getError();
            }
        }
    }*/

    public void btnColorPalette(View view) {
        final ColorPicker colorPicker = new ColorPicker(this);
        ArrayList<String> colors = new ArrayList<>();
        colors.add("#82B926");
        colors.add("#a276eb");
        colors.add("#6a3ab2");
        colors.add("#666666");
        colors.add("#FFFF00");
        colors.add("#3C8D2F");
        colors.add("#FA9F00");
        colors.add("#FF0000");
        colors.add("#FFFFFF");
        colors.add("#000000");

        colorPicker
                .setDefaultColorButton(Color.parseColor("#f84c44"))
                .setColors(colors)
                .setColumns(5)
                .setRoundColorButton(true)
                .setOnChooseColorListener(new ColorPicker.OnChooseColorListener() {
                    @Override
                    public void onChooseColor(int position, int color) {
                        customView.changeColor(color);
                        ImageViewCompat.setImageTintList(colorPlatteBtn, ColorStateList.valueOf(color));
                        //colorPlatteBtn.setColorFilter(color, android.graphics.PorterDuff.Mode.MULTIPLY);

                    }

                    @Override
                    public void onCancel() {

                    }
                })
                .addListenerButton("Advance", (v, position, color) -> {
                    colorPickerBox();
                    colorPicker.dismissDialog();
                }).show();
        rlRotateTextAndHideShow.setVisibility(View.GONE);
    }


    public void btnTextRotation(View view) {
        customView.textRotation();
    }


    private void highlightSelectionTool(View view, LinearLayout selectedLayout) {
        rlRotateTextAndHideShow.setVisibility(View.GONE);
        llText.setBackgroundResource(R.color.colorPrimary);
        llArrow.setBackgroundResource(R.color.colorPrimary);
        llCircle.setBackgroundResource(R.color.colorPrimary);
        llLine.setBackgroundResource(R.color.colorPrimary);
        llPen.setBackgroundResource(R.color.colorPrimary);
        llRect.setBackgroundResource(R.color.colorPrimary);

        selectedLayout.setBackgroundResource(R.color.colorAccent);
    }


    //Select Line size
    public void btnSelectLineStroke(View view) {

        final ImageView btnLineStroke = view.findViewById(R.id.btn_select_line_stroke);

        final Dialog builder = new Dialog(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.layout_line_stroke, null, false);

        ImageView line1Btn = dialogView.findViewById(R.id.stroke_line_1);
        line1Btn.setImageResource(R.drawable.line_1);
        line1Btn.setOnClickListener(view13 -> {
            builder.dismiss();
            customView.setLineStrokeSize(5);
            btnLineStroke.setImageResource(R.drawable.line_1);
        });

        ImageView line2Btn = dialogView.findViewById(R.id.stroke_line_2);
        line2Btn.setImageResource(R.drawable.line_2);
        line2Btn.setOnClickListener(view12 -> {
            builder.dismiss();
            customView.setLineStrokeSize(10);
            btnLineStroke.setImageResource(R.drawable.line_2);

        });

        ImageView line3Btn = dialogView.findViewById(R.id.stroke_line_3);
        line3Btn.setImageResource(R.drawable.line_3);
        line3Btn.setOnClickListener(view1 -> {
            builder.dismiss();
            customView.setLineStrokeSize(15);
            btnLineStroke.setImageResource(R.drawable.line_3);

        });

        builder.setContentView(dialogView);
        builder.show();
    }

    //Write you text
    public void btnTextTool(ImageView llText) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.custom_dialog_for_issue_img_edit);
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        dialog.show();
        final String[] textSize = new String[1];
        final EditText editTextEnterText = dialog.findViewById(R.id.editText_EnterText);
        Spinner spinnerTextSize = dialog.findViewById(R.id.spinner_SelectTextSize);
        spinnerTextSize.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, fontSizes));
        spinnerTextSize.setSelection(5);
        spinnerTextSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                textSize[0] = fontSizes[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        Button buttonYes = dialog.findViewById(R.id.buttonYes);
        Button buttonNo = dialog.findViewById(R.id.buttonNo);
        buttonNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        buttonYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (TextUtils.isEmpty(editTextEnterText.getText().toString())) {

                    Toast.makeText(IssueImageEdit.this, "Please enter fer words", Toast.LENGTH_LONG).show();
                    return;
                }
                customView.setCurrentToolId(3);
                // highlightSelectionTool(view, (LinearLayout) view);
                customView.setUserText(editTextEnterText.getText().toString(), textSize[0]);
                rlRotateTextAndHideShow.setVisibility(View.VISIBLE);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                dialog.dismiss();

            }
        });
    }

    private boolean permission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            // No explanation needed; request the permission
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    1);
            return false;
        }
        return true;
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.image_editer_menu, menu);
        return true;
    }


    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_camera:
                break;
            case R.id.action_gallery:
                break;
            case R.id.action_change_color:
                break;
            default:
                return super.onOptionsItemSelected(item);
        }
        return true;
    }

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
            File oldPath = new File(directory.getPath() + File.separator + "IMG_" + timeStamp + ".jpg");
            String fileUrl = oldPath.getPath();
            if (fileUrl.substring(0, 7).matches("file://")) {
                fileUrl = fileUrl.substring(7);
            }
            File file = new File(fileUrl);

            path = FileProvider.getUriForFile(this, this.getPackageName() + ".provider", file);
        } else {
            path = Uri.fromFile(new File(directory.getPath() + File.separator + "IMG_"
                    + timeStamp + ".jpg"));
        }

        return path;
    }


    //Open Custom Color Picker Dialog
    private void colorPickerBox() {
        int initialColor = 00000;
        AmbilWarnaDialog dialog = new AmbilWarnaDialog(this, initialColor, new AmbilWarnaDialog.OnAmbilWarnaListener() {
            @Override
            public void onOk(AmbilWarnaDialog dialog, int color) {
                // color is the color selected by the user.

                ImageViewCompat.setImageTintList(colorPlatteBtn, ColorStateList.valueOf(color));
                customView.changeColor(color);
            }

            @Override
            public void onCancel(AmbilWarnaDialog dialog) {
                // cancel was selected by the user
            }
        });
        dialog.show();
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

    @Override
    protected void onResume() {

        super.onResume();
    }
}