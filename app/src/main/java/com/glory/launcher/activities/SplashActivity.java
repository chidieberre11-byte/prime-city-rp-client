package com.glory.launcher.activities;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.Settings;

import androidx.appcompat.app.AppCompatActivity;

import com.glory.App;
import com.glory.Utils;
import com.glory.game.R;
import com.glory.launcher.Preferences;
import com.glory.launcher.network.ApiService;
import com.glory.launcher.network.Links;
import com.glory.launcher.network.Server;
import com.glory.launcher.network.Story;
import com.liulishuo.filedownloader.FileDownloader;

import java.util.ArrayList;
import java.util.List;

import es.dmoral.toasty.Toasty;
import pub.devrel.easypermissions.EasyPermissions;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SplashActivity extends AppCompatActivity implements EasyPermissions.PermissionCallbacks {
    private static final int MAIN_PERMISSIONS_REQUEST_CODE = 300;
    private Handler handler;
    String[] main_permissions = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        handler = new Handler();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                Utils.writeLog(this, 'i', "app successfully started!");
                Init();
            } else {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivityForResult(intent, MAIN_PERMISSIONS_REQUEST_CODE);
            }
        } else {
            if (EasyPermissions.hasPermissions(this, main_permissions)) {
                Utils.writeLog(this, 'i', "app successfully started!");
                Init();
            } else {
                Utils.writeLog(this, 'i', "app does not have full permissions!");
                EasyPermissions.requestPermissions(this,
                        "Prime City RP needs storage permission to save game files",
                        MAIN_PERMISSIONS_REQUEST_CODE, main_permissions);
            }
        }
    }

    private void Init() {
        FileDownloader.setup(this);
        if (!Preferences.getBoolean(this, Preferences.FIRST_START)) {
            Preferences.putBoolean(SplashActivity.this, Preferences.FIRST_START, true);
        }
        startLauncher();
    }

    private void loadAPI() {
        ApiService.getInstance().getApiService().getLinks().enqueue(new Callback<Links>() {
            public void onResponse(Call<Links> call, Response<Links> response) {
                if (response.isSuccessful() && response.body() != null) {
                    App.getInstance().targetClientVersion = response.body().getTargetClientVersion();
                    App.getInstance().targetGameFilesVersion = response.body().getTargetGameFilesVersion();
                    App.getInstance().URL_CLIENT = response.body().getUrlClient();
                    App.getInstance().URL_GAME_FILES = response.body().getUrlFiles();
                    App.getInstance().URL_GAME_FILES_UPDATE = response.body().getUrlFilesUpdate();
                    App.getInstance().URL_FORUM = response.body().getUrlForum();
                    App.getInstance().URL_DONATE = response.body().getUrlDonate();
                    App.getInstance().URL_VK = response.body().getUrlVKontakte();
                    App.getInstance().URL_DISCORD = response.body().getUrlDiscord();
                    App.getInstance().URL_YOUTUBE = response.body().getUrlYoutube();
                    loadServers();
                } else {
                    Toasty.error(SplashActivity.this, "Cannot connect to Prime City RP server. Try again later.", Toasty.LENGTH_LONG).show();
                }
            }
            public void onFailure(Call<Links> call, Throwable th) {
                if (!Utils.isInternetConnected(SplashActivity.this)) {
                    Toasty.error(SplashActivity.this, "No internet connection.", Toasty.LENGTH_LONG).show();
                    return;
                }
                Toasty.error(SplashActivity.this, "Server connection error.", Toasty.LENGTH_LONG).show();
            }
        });
    }

    private void loadServers() {
        ApiService.getInstance().getApiService().getServers().enqueue(new Callback<ArrayList<Server>>() {
            public void onResponse(Call<ArrayList<Server>> call, Response<ArrayList<Server>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    App.getInstance().serverList.clear();
                    App.getInstance().serverList.addAll(response.body());
                    if (App.getInstance().serverListener != null) {
                        App.getInstance().serverListener.onChange();
                    }
                    loadStories();
                }
            }
            public void onFailure(Call<ArrayList<Server>> call, Throwable th) {
                if (!Utils.isInternetConnected(SplashActivity.this)) {
                    Toasty.error(SplashActivity.this, "No internet connection.", Toasty.LENGTH_LONG).show();
                }
            }
        });
    }

    private void loadStories() {
        ApiService.getInstance().getApiService().getStories().enqueue(new Callback<ArrayList<Story>>() {
            public void onResponse(Call<ArrayList<Story>> call, Response<ArrayList<Story>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    App.getInstance().stories.clear();
                    App.getInstance().stories.addAll(response.body());
                    runOnUiThread(() -> startLauncher());
                }
            }
            public void onFailure(Call<ArrayList<Story>> call, Throwable th) {
                if (!Utils.isInternetConnected(SplashActivity.this)) {
                    Toasty.error(SplashActivity.this, "No internet connection.", Toasty.LENGTH_LONG).show();
                }
            }
        });
    }

    private void startLauncher() {
        handler.postDelayed(() -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.putExtras(getIntent());
            startActivity(intent);
            finish();
        }, 1000);
    }

    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MAIN_PERMISSIONS_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (Environment.isExternalStorageManager()) {
                    Init();
                } else {
                    finish();
                }
            }
        }
    }

    public void onPermissionsGranted(int requestCode, List<String> list) {
        if (requestCode == MAIN_PERMISSIONS_REQUEST_CODE) {
            Init();
        }
    }

    public void onPermissionsDenied(int requestCode, List<String> list) {
        if (requestCode == MAIN_PERMISSIONS_REQUEST_CODE) {
            Utils.writeLog(SplashActivity.this, 'i', "permission denied");
        }
    }
}
