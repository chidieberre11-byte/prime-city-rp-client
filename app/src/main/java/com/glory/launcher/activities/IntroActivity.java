package com.glory.launcher.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.glory.game.R;

public class IntroActivity extends AppCompatActivity {

    private boolean finished = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        VideoView video = findViewById(R.id.intro_video);
        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.intro_video);
        video.setVideoURI(uri);

        video.setOnCompletionListener(mp -> goNext());
        video.setOnErrorListener((mp, what, extra) -> {
            goNext();
            return true;
        });

        video.start();
    }

    private void goNext() {
        if (finished) return;
        finished = true;
        startActivity(new Intent(this, SplashActivity.class));
        finish();
    }
}
