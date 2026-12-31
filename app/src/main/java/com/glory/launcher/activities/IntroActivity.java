package com.glory.launcher.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.glory.game.R;

public class IntroActivity extends AppCompatActivity {

    private ProgressBar progressLoading;
    private TextView tvLoadingText;
    private TextView tvLoadingPercent;
    private int progress = 0;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        progressLoading = findViewById(R.id.progress_loading);
        tvLoadingText = findViewById(R.id.tv_loading_text);
        tvLoadingPercent = findViewById(R.id.tv_loading_percent);

        startLoading();
    }

    private void startLoading() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                progress += 2;

                if (progress > 100) {
                    progress = 100;
                }

                progressLoading.setProgress(progress);
                tvLoadingPercent.setText(progress + "%");

                if (progress < 30) {
                    tvLoadingText.setText("Loading city...");
                } else if (progress < 60) {
                    tvLoadingText.setText("Loading vehicles...");
                } else if (progress < 85) {
                    tvLoadingText.setText("Loading organizations...");
                } else if (progress < 100) {
                    tvLoadingText.setText("Entering Prime City...");
                } else {
                    tvLoadingText.setText("Welcome to Prime City RP");
                }

                if (progress < 100) {
                    handler.postDelayed(this, 60);
                } else {
                    handler.postDelayed(() -> {
                        Intent intent = new Intent(IntroActivity.this, SplashActivity.class);
                        intent.putExtras(getIntent());
                        startActivity(intent);
                        finish();
                    }, 500);
                }
            }
        }, 60);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
