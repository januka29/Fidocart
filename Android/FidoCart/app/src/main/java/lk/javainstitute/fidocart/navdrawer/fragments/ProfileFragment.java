package lk.javainstitute.fidocart.navdrawer.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.javainstitute.fidocart.AboutUsActivity;
import lk.javainstitute.fidocart.OrderHistoryActivity;
import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.UpdateProfileActivity;
import lk.javainstitute.fidocart.UserSigninActivity;
import lk.javainstitute.fidocart.navdrawer.MainDrawerActivity;

public class ProfileFragment extends Fragment {

    private ImageView imgProfile;
    private TextView tvFullName, tvMobile, tvEmail, tvTitle;
    private Button btnUpdateProfile, btnOrderHistory, btnAboutUs, btnGoToSignIn;
    private ImageButton btnLogout;
    private View profileLayout;
    private View signInLayout;

    private FirebaseFirestore db;
    private SharedPreferences sharedPreferences;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        db = FirebaseFirestore.getInstance();
        sharedPreferences = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        imgProfile = view.findViewById(R.id.imgProfile);
        tvFullName = view.findViewById(R.id.tvFullName);
        tvMobile = view.findViewById(R.id.tvMobile);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvTitle = view.findViewById(R.id.tvTitle);

        btnLogout = view.findViewById(R.id.btnLogout);
        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile);
        btnOrderHistory = view.findViewById(R.id.btnOrderHistory);
        btnAboutUs = view.findViewById(R.id.btnAboutUs);
        btnGoToSignIn = view.findViewById(R.id.btnGoToSignIn);

        profileLayout = view.findViewById(R.id.profileLayout);
        signInLayout = view.findViewById(R.id.signInLayout);


        String userId = sharedPreferences.getString("user_id", null);
        if (userId != null) {

            loadUserProfile(userId);
            profileLayout.setVisibility(View.VISIBLE);
            signInLayout.setVisibility(View.GONE);
        } else {

            profileLayout.setVisibility(View.GONE);
            signInLayout.setVisibility(View.VISIBLE);
        }


        btnLogout.setOnClickListener(v -> logout());


        btnUpdateProfile.setOnClickListener(v -> navigateToUpdateProfile());
        btnOrderHistory.setOnClickListener(v -> navigateToOrderHistory());
        btnAboutUs.setOnClickListener(v -> navigateToAboutUs());


        btnGoToSignIn.setOnClickListener(v -> navigateToSignIn());

        return view;
    }


    private void loadUserProfile(String userId) {
        db.collection("users").document(userId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            DocumentSnapshot document = task.getResult();
                            String firstName = document.getString("fname");
                            String lastName = document.getString("lname");
                            String mobile = document.getString("mobile");
                            String email = document.getString("email");
                            String profileImageUrl = document.getString("profileImageUrl");


                            tvFullName.setText(firstName + " " + lastName);
                            tvMobile.setText(mobile);
                            tvEmail.setText(email);


                            if (!profileImageUrl.isEmpty()) {
                                Glide.with(getContext())
                                        .load(profileImageUrl)
                                        .into(imgProfile);
                            }else{
                                Glide.with(getContext())
                                        .load(R.drawable.ic_default_profile_image2)
                                        .into(imgProfile);
                            }
                        } else {
                            Toast.makeText(getActivity(), "Failed to load profile data", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }


    private void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        //editor.remove("user_id");
        editor.clear();
        editor.apply();

        Toast.makeText(getContext(), "Logout successful", Toast.LENGTH_SHORT).show();


        Intent intent = new Intent(getActivity(), MainDrawerActivity.class);
        startActivity(intent);
        getActivity().finish();
    }


    private void navigateToUpdateProfile() {

        Intent intent = new Intent(getContext(), UpdateProfileActivity.class);
        startActivity(intent);
    }


    private void navigateToOrderHistory() {

        Intent intent = new Intent(getContext(), OrderHistoryActivity.class);
        startActivity(intent);
    }


    private void navigateToAboutUs() {

        Intent intent = new Intent(getContext(), AboutUsActivity.class);
        startActivity(intent);
    }


    private void navigateToSignIn() {
        Intent intent = new Intent(getActivity(), UserSigninActivity.class);
        startActivity(intent);
    }
}