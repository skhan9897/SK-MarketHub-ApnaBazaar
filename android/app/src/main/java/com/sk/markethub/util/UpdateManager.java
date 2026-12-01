package com.sk.markethub.util;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import com.sk.markethub.api.ApiClient;

import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UpdateManager {

    public interface UpdateCheckCallback {
        void onMaintenanceActive(String message);
        void onUpdateAvailable(String versionName, String releaseNotes, String downloadUrl);
        void onNormalOperation();
    }

    public static void checkDeploymentAndUpdates(Activity activity, UpdateCheckCallback callback) {
        ApiClient.getService().getDeploymentStatus().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> data = response.body();
                    String status = (String) data.get("deploymentStatus");
                    String message = (String) data.get("maintenanceMessage");

                    if ("DEPLOYING".equalsIgnoreCase(status)) {
                        callback.onMaintenanceActive(message != null ? message : "SK-MarketHub is being updated. Please wait while we deploy the latest improvements.");
                        return;
                    }

                    Number serverVersionCodeNum = (Number) data.get("latestVersionCode");
                    int serverVersionCode = serverVersionCodeNum != null ? serverVersionCodeNum.intValue() : 1;
                    String versionName = (String) data.get("latestVersionName");
                    String releaseNotes = (String) data.get("releaseNotes");
                    String downloadUrl = (String) data.get("latestApkUrl");

                    int localVersionCode = getLocalVersionCode(activity);

                    if (serverVersionCode > localVersionCode) {
                        callback.onUpdateAvailable(versionName, releaseNotes, downloadUrl);
                    } else {
                        callback.onNormalOperation();
                    }
                } else {
                    callback.onNormalOperation();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                callback.onNormalOperation();
            }
        });
    }

    private static int getLocalVersionCode(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode;
        } catch (Exception e) {
            return 1;
        }
    }

    public static void startApkDownload(Activity activity, String apkUrl) {
        try {
            String url = (apkUrl != null && !apkUrl.isBlank()) ? apkUrl : "https://sk-markethub-apnabazaar.onrender.com/download-app";
            if (url.endsWith(".apk")) {
                DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                request.setTitle("Downloading SK-MarketHub Update");
                request.setDescription("Downloading latest release APK...");
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "skmarkethub-latest.apk");

                DownloadManager manager = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
                if (manager != null) {
                    manager.enqueue(request);
                    Toast.makeText(activity, "Download started! Check notifications.", Toast.LENGTH_LONG).show();
                }
            } else {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                activity.startActivity(intent);
            }
        } catch (Exception e) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://sk-markethub-apnabazaar.onrender.com/download-app"));
            activity.startActivity(intent);
        }
    }
}
