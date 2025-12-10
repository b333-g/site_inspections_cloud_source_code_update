package com.cloud_site_inspection.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.Purchase;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.api.CustomerDetailAPI;
import com.cloud_site_inspection.api.RetrofitUtil;
import com.cloud_site_inspection.app.Constant;
import com.cloud_site_inspection.model.request.LoginRequest;
import com.cloud_site_inspection.model.response.LoginResponse;
import com.cloud_site_inspection.ui.BaseActivity;
import com.cloud_site_inspection.util.LogUtil;
import com.cloud_site_inspection.util.NetworkCheck;
import com.cloud_site_inspection.util.SharedPrefKey;
import com.cloud_site_inspection.util.UserPreferences;
import com.cloud_site_inspection.util.Util;
import com.google.android.material.snackbar.Snackbar;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import timber.log.Timber;

import static com.cloud_site_inspection.activity.InAppPurchaseActivity.billingClient;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatEditText;

public class LoginActivity extends BaseActivity {

    @BindView(R.id.editText_Email)
    AppCompatEditText editTextEmail;

    @BindView(R.id.editText_Password)
    AppCompatEditText editTextPassword;

    @BindView(R.id.forgot_password)
    TextView textViewForgetPassword;

    @BindView(R.id.button_Login)
    Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logincopy);
        ButterKnife.bind(this);
        //init();
    }

//    private void init() {
//        editTextEmail.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                setEditTextColor(false, editTextEmail);
//                if (s.length() > 0) {
//                    // btnContinue.setEnabled(true);
//                    inputTypeEmail.setError(null);
//                    inputTypeEmail.setErrorEnabled(false);
//                } else {
//                    //btnContinue.setEnabled(false);
//                }
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//
//            }
//        });
//
//
//        editTextPassword.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                setEditTextColor(false, editTextPassword);
//                if (s.length() > 0) {
//                    // btnContinue.setEnabled(true);
//                    inputTypePassword.setError(null);
//                    inputTypePassword.setErrorEnabled(false);
//                } else {
//                    //btnContinue.setEnabled(false);
//                }
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//
//            }
//        });
//
//
//    }
//
//    @SuppressLint("RestrictedApi")
//    public  void setEditTextColor(boolean isError, AppCompatEditText editText) {
//        if (isError) {
//            ColorStateList colorStateList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.red));
//            editText.setSupportBackgroundTintList(colorStateList);
//        } else {
//            ColorStateList colorStateList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorAccent));
//            editText.setSupportBackgroundTintList(colorStateList);
//        }
//
//    }

    @OnClick({R.id.button_Login, R.id.sign_up, R.id.forgot_password})
    public void onClick(View view) {
        int id = view.getId();
        switch (id) {
            case R.id.button_Login:
                if (!isValid()) {
                    if (NetworkCheck.isInternetAvailable(this)) {
                        UserPreferences.setBooleanValue(SharedPrefKey.IS_USER_LOG_IN, true);
                         checkUserLogin();
                    } else {
                        showSnakeBar(getString(R.string.check_internet));
                    }
                }
                break;

            case R.id.sign_up:
                startActivity(new Intent(LoginActivity.this, SignupActivity.class));
                break;
            case R.id.forgot_password:
                startActivity(new Intent(LoginActivity.this, ForgetPasswordActivity.class));
                break;
        }
    }

    // Check for logined user and call API
    private void checkUserLogin() {
        Util.hideKeyBoard(this);
        final String email = editTextEmail.getEditableText().toString();
        final String password = editTextPassword.getEditableText().toString();
        showProgressDialog();
        final LoginRequest login = new LoginRequest();
        login.setEmail(email);
        login.setPassword(password);
           /* String cipher = null;
            try {
                cipher = CryptoHelper.encrypt(editTextMobileBankingPin.getText().toString());
                login.setPin(cipher);
            } catch (Exception e) {
                e.printStackTrace();
            }*/

        //String json = new Gson().toJson(login);
        //LogUtil.printLog("LoginCall", "login payload: " + json);

        Retrofit retrofit = RetrofitUtil.getSimpleApi();
        CustomerDetailAPI customerDetailAPI = retrofit.create(CustomerDetailAPI.class);
        Call<LoginResponse> call = customerDetailAPI.getLoginResponse(login);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull retrofit2.Response<LoginResponse> response) {
                try {
                    dismissProgressDialog();
                    if (response.body() != null) {
                        LoginResponse userInfo = response.body();
                        //String js = new Gson().toJson(userInfo.getData());
                        //  LogUtil.printLog("LoginCall", "login payload: " + js);
                        if (userInfo.getStatus().equals(Constant.SUCCESS)) {
                            UserPreferences.setBooleanValue(SharedPrefKey.IS_USER_LOG_IN, true);
                            UserPreferences.setLoginedUser(userInfo);
                            showSnackBar(userInfo.getMessage());

                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();


                        } else if (userInfo.getStatus().equals("500")) {
                                /*if (loginResponse.getStatusMessage().toLowerCase().contains(getString(R.string.pin_small))) {
                                    setError(inputPinLayout, loginResponse.getStatusMessage());
                                } else {
                                    setError(inputMobileLayout, loginResponse.getStatusMessage());
                                }*/
                            showSnakeBar(userInfo.getMessage());
                        }
                        //showSnakeBar(msg);
                    } else {
                        //setError(inputMobileLayout, getString(R.string.invalid_phone_number));
                        Util.showToastMessage(LoginActivity.this, getString(R.string.api_not_responding));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                dismissProgressDialog();
                Toast.makeText(LoginActivity.this, "Please try again later.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isValid() {
        boolean hasError = false;
        String email = editTextEmail.getEditableText().toString().trim();
        String password = editTextPassword.getEditableText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            // setError(inputTypeEmail, getString(R.string.email_error));
            hasError = true;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.setText("");
            // setError(inputTypeEmail, getString(R.string.email_invalid_error));
            hasError = true;
        } else if (TextUtils.isEmpty(password)) {
            // setError(inputTypePassword, getString(R.string.password_error));
            hasError = true;
        }
        return hasError;
    }

    // Showing message in bottom
    private void showSnakeBar(String msg) {
        Snackbar.make(findViewById(android.R.id.content), "" + msg, Snackbar.LENGTH_LONG)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (billingClient != null) {
            Purchase.PurchasesResult purchasesResult = billingClient.queryPurchases(BillingClient.SkuType.SUBS);
            if (purchasesResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                Timber.e(purchasesResult.getPurchasesList().toString());
            } else {
                LogUtil.printLog("ResponseBtao", "Response is not Ok" + purchasesResult.getResponseCode());
            }
        } else {
            LogUtil.printLog("ResponseBtao", "Billin client is null");
        }
    }
}
