package lk.javainstitute.fidocart;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import lk.javainstitute.fidocart.admindrawer.MainAdminActivity;
import lk.javainstitute.fidocart.navdrawer.MainDrawerActivity;

public class LoadingScreenActivity extends AppCompatActivity {

    private static final int SPLASH_TIME = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_loading_screen);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(R.color.primary_color));
        }

        ImageView logo = findViewById(R.id.imageView3);


        SpringAnimation springAnim = new SpringAnimation(logo, SpringAnimation.TRANSLATION_Y, 0);
        springAnim.getSpring().setStiffness(SpringForce.STIFFNESS_LOW);
        springAnim.getSpring().setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY);
        springAnim.start();


        new Handler().postDelayed(() -> {
            Intent intent = new Intent(LoadingScreenActivity.this, MainDrawerActivity.class);
            startActivity(intent);
            finish();
        }, SPLASH_TIME);
    }
}
