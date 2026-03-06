package lk.javainstitute.fidocart;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class AboutUsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private MapView mapView;
    private TextView tvAboutUs, tvAbout;
    private ImageView imgLogo, imgCall, imgWhatsApp, imgFacebook, imgInstagram, imgTikTok;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_about_us);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(R.color.primary_color));
        }

        // Initialize views
        tvAboutUs = findViewById(R.id.tvAboutUs);
        tvAbout = findViewById(R.id.tvAbout);
        imgLogo = findViewById(R.id.imgLogo);
        imgCall = findViewById(R.id.imgCall);
        imgWhatsApp = findViewById(R.id.imgWhatsApp);
        imgFacebook = findViewById(R.id.imgFacebook);
        imgInstagram = findViewById(R.id.imgInstagram);
        imgTikTok = findViewById(R.id.imgTikTok);
        mapView = findViewById(R.id.mapView);

        // Initialize MapView
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        // Set OnClickListener for imgCall (Phone call)
        imgCall.setOnClickListener(v -> {
            // Define the phone number
            String phoneNumber = "0779099306"; // Change to your desired phone number
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
            startActivity(intent);
        });

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        // Define Fidocart's location
        LatLng fidocartLocation = new LatLng(7.346407028085639, 80.58813703245892); // Example coordinates (use actual address)
        googleMap.addMarker(new MarkerOptions().position(fidocartLocation).title("Fidocart Location"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(fidocartLocation, 10));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mapView != null) {
            mapView.onDestroy();
        }
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) {
            mapView.onLowMemory();
        }
    }
}
