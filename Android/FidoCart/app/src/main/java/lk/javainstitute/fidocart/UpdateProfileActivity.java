package lk.javainstitute.fidocart;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.HashMap;
import java.util.Map;

public class UpdateProfileActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private StorageReference storageRef;
    private EditText fnameField, lnameField, mobileField, emailField, oldPasswordField, newPasswordField;
    private ImageView profileImage;
    private Uri imageUri;
    private String email,userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_profile);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(R.color.primary_color));
        }

        db = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference("profile_images");

        profileImage = findViewById(R.id.update_profile_imageview1);
        fnameField = findViewById(R.id.update_profile_edittext1);
        lnameField = findViewById(R.id.update_profile_edittext2);
        mobileField = findViewById(R.id.update_profile_edittext3);
        emailField = findViewById(R.id.update_profile_edittext4);
        oldPasswordField = findViewById(R.id.update_profile_editpassword1);
        newPasswordField = findViewById(R.id.update_profile_editpassword2);
        Button updateProfileBtn = findViewById(R.id.update_profile_button1);

        // Load user email (Pass email from previous activity)
        emailField.setText(email);
        emailField.setEnabled(false); // Disable email field

        // Fetch current user details
        loadUserProfile();

        // Load profile image
        loadProfileImage();

        // Handle image picker
        profileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ImagePicker.with(UpdateProfileActivity.this)
                        .crop()
                        .compress(1024)
                        .maxResultSize(1080, 1080)
                        .start();
            }
        });

        // Handle update button click
        updateProfileBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUserProfile();
            }
        });
    }

    private void loadUserProfile() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        String fname = sharedPreferences.getString("fname", "");
        String lname = sharedPreferences.getString("lname", "");
        String mobile = sharedPreferences.getString("mobile", "");
        email = sharedPreferences.getString("email", "");
        userId = sharedPreferences.getString("user_id", "");

        fnameField.setText(fname);
        lnameField.setText(lname);
        mobileField.setText(mobile);
        emailField.setText(email);
    }



    //load profile image
    private void loadProfileImage() {
        if (TextUtils.isEmpty(userId)) {
            return;
        }

        db.collection("users").document(userId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String profileImageUrl = documentSnapshot.getString("profileImageUrl");
                if (!TextUtils.isEmpty(profileImageUrl)) {
                    Glide.with(UpdateProfileActivity.this)
                            .load(profileImageUrl)
                            .placeholder(R.drawable.user) // Add a default profile image in your drawable folder
                            .into(profileImage);
                }
            }
        });
    }




    private void updateUserProfile() {
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Error: User ID or Email not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        String fname = fnameField.getText().toString().trim();
        String lname = lnameField.getText().toString().trim();
        String mobile = mobileField.getText().toString().trim();
        String oldPassword = oldPasswordField.getText().toString().trim();
        String newPassword = newPasswordField.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(fname)) {
            fnameField.setError("First name is required");
            return;
        }
        if (TextUtils.isEmpty(lname)) {
            lnameField.setError("Last name is required");
            return;
        }
        if (TextUtils.isEmpty(mobile) || !Patterns.PHONE.matcher(mobile).matches()) {
            mobileField.setError("Enter a valid mobile number");
            return;
        }

        // Validate old password before changing it
        db.collection("users").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                String storedPassword = task.getResult().getString("password");

                if (!TextUtils.isEmpty(oldPassword) && !storedPassword.equals(oldPassword)) {
                    oldPasswordField.setError("Old password is incorrect");
                    return;
                }

                // Prepare updated data
                Map<String, Object> updatedUser = new HashMap<>();
                updatedUser.put("fname", fname);
                updatedUser.put("lname", lname);
                updatedUser.put("mobile", mobile);

                if (!TextUtils.isEmpty(newPassword)) {
                    updatedUser.put("password", newPassword);
                }

                // Update Firestore
                db.collection("users").document(userId).update(updatedUser)
                        .addOnCompleteListener(updateTask -> {
                            if (updateTask.isSuccessful()) {
                                Toast.makeText(UpdateProfileActivity.this, "Profile Updated", Toast.LENGTH_SHORT).show();

                                // Save updated data to SharedPreferences
                                SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putString("fname", fname);
                                editor.putString("lname", lname);
                                editor.putString("mobile", mobile);
                                editor.apply();

                                if (imageUri != null) {
                                    uploadProfileImage();
                                }
                            } else {
                                Toast.makeText(UpdateProfileActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                            }
                        });
            } else {
                Toast.makeText(UpdateProfileActivity.this, "Failed to validate user", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void uploadProfileImage() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Uploading...");
        progressDialog.show();

        StorageReference fileRef = storageRef.child(email + ".jpg");
        fileRef.putFile(imageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                fileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        db.collection("users").document(userId).update("profileImageUrl", uri.toString());
                        progressDialog.dismiss();
                        Toast.makeText(UpdateProfileActivity.this, "Profile image updated", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            profileImage.setImageURI(imageUri);
        }
    }
}
