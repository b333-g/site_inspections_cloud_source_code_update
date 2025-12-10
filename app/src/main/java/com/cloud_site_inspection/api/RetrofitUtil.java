package com.cloud_site_inspection.api;


import androidx.annotation.NonNull;

import com.cloud_site_inspection.app.Constant;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitUtil {

    private static final String contentType = "application/json";
    private static final String accept = "application/json";
    private static Retrofit mRetrofit;

    public static Retrofit getSimpleApi() {
        if (mRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            // set your desired log level
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(new Interceptor() {
                        @Override
                        public Response intercept(@NonNull Chain chain) throws IOException {
                            Request request = chain.request();

                            request.newBuilder()
                                    .header("Content-Type", contentType)
                                    .header("Accept", accept)
                                    //.header("Authorization", authToken)
                                    .method(request.method(), request.body());

                            return chain.proceed(request);
                        }
                    })
                    .connectTimeout(120, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();

            String url = Constant.BASE_URL;
            mRetrofit = new Retrofit.Builder()
                    .baseUrl(url)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return mRetrofit;
    }
}