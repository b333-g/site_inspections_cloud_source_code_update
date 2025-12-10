package com.cloud_site_inspection.activity;

import android.os.Bundle;
import androidx.annotation.Nullable;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchaseHistoryRecord;
import com.android.billingclient.api.PurchaseHistoryResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.SkuDetails;
import com.android.billingclient.api.SkuDetailsParams;
import com.android.billingclient.api.SkuDetailsResponseListener;
import com.cloud_site_inspection.R;
import com.cloud_site_inspection.ui.BaseActivity;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import timber.log.Timber;

public class InAppPurchaseActivity extends BaseActivity implements PurchasesUpdatedListener {

    public static BillingClient billingClient;
    @BindView(R.id.oneMonth)
    Button buttononeMonth;
    @BindView(R.id.threeMonth)
    Button buttonthreeMonth;
    private ArrayList<String> productlist;
    private int month = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inapppurchase);
        ButterKnife.bind(this);

        productlist = new ArrayList<>();

        // set up In-App Purchase
        setUpBillingClient();


    }

    @OnClick({R.id.oneMonth, R.id.threeMonth})
    public void onClick(View view) {
        int id = view.getId();
        switch (id) {
            case R.id.oneMonth:
                month = 1;
                callMethodForStartPayment("One");
                break;

            case R.id.threeMonth:
                month = 3;
                callMethodForStartPayment("Three");
                break;
        }
    }

    private void setUpBillingClient() {

        billingClient = BillingClient.newBuilder(InAppPurchaseActivity.this).setListener(this)
                .enablePendingPurchases()
                .build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    Toast.makeText(InAppPurchaseActivity.this, "Connect to billing", Toast.LENGTH_SHORT).show();
                    loadAllSKUs();
                } else {
                    Toast.makeText(InAppPurchaseActivity.this, "" + billingResult.getResponseCode(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                //Toast.makeText(UnlockSecretDrinksActivity.this, "DisConnect to billing", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAllSKUs() {
        if (billingClient.isReady()) {
            // to get list of products

            productlist.add("monthly0001");
            productlist.add("yearly0001");
            SkuDetailsParams params = SkuDetailsParams.newBuilder()
                    .setSkusList(productlist)
                    .setType(BillingClient.SkuType.SUBS)
                    .build();

//            billingClient.querySkuDetailsAsync(params, new SkuDetailsResponseListener() {
//                @Override
//                public void onSkuDetailsResponse(BillingResult billingResult, List<SkuDetails> skuDetailsList) {
//                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
//                        if (skuDetailsList.size() > 0) {
//
//
//                        } else {
//                            Toast.makeText(InAppPurchaseActivity.this, "Empty list", Toast.LENGTH_SHORT).show();
//
//                        }
//                    } else {
//                        Toast.makeText(InAppPurchaseActivity.this, "Cannot Query Product", Toast.LENGTH_SHORT).show();
//                    }
//                }
//            });
        } else {
            Toast.makeText(InAppPurchaseActivity.this, "Not Ready", Toast.LENGTH_SHORT).show();
        }
    }


    private void callMethodForStartPayment(final String value) {
        if (billingClient.isReady()) {


            // to get list of products
            SkuDetailsParams params = SkuDetailsParams.newBuilder()
                    .setSkusList(productlist)
                    .setType(BillingClient.SkuType.SUBS)
                    .build();

            billingClient.querySkuDetailsAsync(params, new SkuDetailsResponseListener() {
                @Override
                public void onSkuDetailsResponse(BillingResult billingResult, List<SkuDetails> skuDetailsList) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        if (skuDetailsList.size() > 0) {
                            Timber.e(skuDetailsList.toString());
                            BillingFlowParams billingFlowParams = null;

                            if (value.equals("One")) {
                                billingFlowParams = BillingFlowParams.newBuilder()
                                        .setSkuDetails(skuDetailsList.get(0)).build();

                                if (billingFlowParams != null) {
                                    billingClient.launchBillingFlow(InAppPurchaseActivity.this, billingFlowParams);
                                }
                            } else if (value.equals("Three")) {
                                billingFlowParams = BillingFlowParams.newBuilder()
                                        .setSkuDetails(skuDetailsList.get(1)).build();

                                if (billingFlowParams != null) {
                                    billingClient.launchBillingFlow(InAppPurchaseActivity.this, billingFlowParams);
                                }
                            }
                        } else {
                            Toast.makeText(InAppPurchaseActivity.this, "Empty list", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Toast.makeText(InAppPurchaseActivity.this, "Cannot Query Product", Toast.LENGTH_SHORT).show();
                    }

                }
            });
        } else {
            Toast.makeText(InAppPurchaseActivity.this, "Not Ready", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onPurchasesUpdated(BillingResult billingResult, @Nullable List<Purchase> purchases) {// if user tap to buy. we retrieve data here
        if (purchases != null)
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                    && purchases != null) {
                Toast.makeText(InAppPurchaseActivity.this, "Purchase successfully", Toast.LENGTH_SHORT).show();
                finish();
                for (Purchase purchase : purchases) {
                    Timber.e(purchase.toString());
                }
            } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
                Toast.makeText(this, "Cancel", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(InAppPurchaseActivity.this, "Something went wrong.Try Again", Toast.LENGTH_SHORT).show();
            }
    }

    // get List of user purchased
    public void getUserBillingHistoryList() {
        billingClient.queryPurchaseHistoryAsync(BillingClient.SkuType.INAPP,
                new PurchaseHistoryResponseListener() {
                    @Override
                    public void onPurchaseHistoryResponse(BillingResult billingResult, List<PurchaseHistoryRecord> purchaseHistoryRecordList) {
                        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                                && purchaseHistoryRecordList != null) {
                            for (PurchaseHistoryRecord purchase : purchaseHistoryRecordList) {
                                // Process the result.
                            }
                        }
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }
}
