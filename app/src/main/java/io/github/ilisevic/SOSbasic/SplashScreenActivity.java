package io.github.ilisevic.SOSbasic;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

public class SplashScreenActivity extends AppCompatActivity {

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable openMainActivity = () -> {
        startActivity(new Intent(
                SplashScreenActivity.this,
                MainActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_splash_screen);

        handler.postDelayed(openMainActivity, 2500);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openMainActivity);
        super.onDestroy();
    }
}