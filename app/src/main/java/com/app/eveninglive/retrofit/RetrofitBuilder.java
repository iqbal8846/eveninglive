package com.app.eveninglive.retrofit;

import android.util.Log;

import com.app.eveninglive.worker.UploadingProgres.CountingRequestBody;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.MainApplication;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitBuilder {

    private static HttpLoggingInterceptor interceptor;

    public static RetrofitService create() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient.Builder client = new OkHttpClient.Builder();
        client.connectTimeout(100, TimeUnit.SECONDS);
        client.writeTimeout(30, TimeUnit.SECONDS);
        client.readTimeout(100, TimeUnit.SECONDS).retryOnConnectionFailure(true).build();
        client.addInterceptor(chain -> {
            Request original = chain.request();
            Request.Builder builder = original.newBuilder()
                    .addHeader("key", Const.KEY)
                    .addHeader("Accept", "application/json");

            // Attach bearer token if available
            try {
                SessionManager sm = new SessionManager(MainApplication.getAppContext());
                if (sm.getUser() != null && sm.getUser().getToken() != null && !sm.getUser().getToken().isEmpty()) {
                    String tkn = sm.getUser().getToken();
                    builder.addHeader("Authorization", "Bearer " + tkn);
                    // Add alternate header names some backends expect
                    builder.addHeader("token", tkn);
                    builder.addHeader("x-access-token", tkn);
                    builder.addHeader("x-auth-token", tkn);
                }
            } catch (Exception ignored) { }

            Request request = builder.build();
            Log.d("Retrofit_URL", "Full URL: " + request.url().toString());
            return chain.proceed(request);
        });
        // Add logging last so it logs the final request with all headers attached
        client.addInterceptor(logging);


        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        return new Retrofit.Builder()
                .baseUrl("https://admin.cutelive.site/")
                .client(client.build())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(RetrofitService.class);

    }

    public static RetrofitService createUploadFile(CountingRequestBody.Listener progressListener) {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BASIC);

        OkHttpClient.Builder client = new OkHttpClient.Builder();
        client.addInterceptor(interceptor);
        client.connectTimeout(100, TimeUnit.SECONDS);
        client.readTimeout(100, TimeUnit.SECONDS);

        // Add your custom interceptor for image upload progress
        client.addNetworkInterceptor(new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request originalRequest = chain.request();

                // If the request body is null, proceed as is
                if (originalRequest.body() == null) {
                    return chain.proceed(originalRequest);
                }

                // Wrap the request body with CountingRequestBody
                Request progressRequest = originalRequest.newBuilder()
                        .method(originalRequest.method(),
                                new CountingRequestBody(originalRequest.body(), progressListener))
                        .build();

                // Proceed with the request
                return chain.proceed(progressRequest);
            }
        });

        client.addInterceptor(chain -> {
            Request request = chain.request().newBuilder().addHeader("key", Const.KEY).build();
            return chain.proceed(request);
        });

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        return new Retrofit.Builder()
                .baseUrl("https://admin.cutelive.site/")
                .client(client.build())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(RetrofitService.class);
    }


    public static RetrofitService getIp() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BASIC);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor).build();


        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        return new Retrofit.Builder()
                .baseUrl("http://ip-api.com/#")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(RetrofitService.class);


    }

    public static RetrofitService getLocation() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BASIC);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor).build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        return new Retrofit.Builder()
                .baseUrl("http://api.positionstack.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(RetrofitService.class);


    }


    public static RetrofitService createStoryUploadFile(CountingRequestBody.Listener progressListener) {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BASIC);

        OkHttpClient.Builder client = new OkHttpClient.Builder();
        client.addInterceptor(interceptor);
        client.connectTimeout(100, TimeUnit.SECONDS);
        client.readTimeout(100, TimeUnit.SECONDS);

        // Add your custom interceptor for image upload progress
        client.addNetworkInterceptor(new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request originalRequest = chain.request();

                if (originalRequest.body() == null) {
                    return chain.proceed(originalRequest);
                }
                Request progressRequest = originalRequest.newBuilder()
                        .method(originalRequest.method(),
                                new CountingRequestBody(originalRequest.body(), progressListener))
                        .build();

                return chain.proceed(progressRequest);
            }
        });

        client.addInterceptor(chain -> {
            Request request = chain.request().newBuilder().addHeader("key", Const.KEY).build();
            return chain.proceed(request);
        });

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        return new Retrofit.Builder()
                .baseUrl("http://api.positionstack.com/api/")
                .client(client.build())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(RetrofitService.class);
    }

}
