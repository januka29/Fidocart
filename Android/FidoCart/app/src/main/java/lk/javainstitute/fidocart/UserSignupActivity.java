package lk.javainstitute.fidocart;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

public class UserSignupActivity extends AppCompatActivity {
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_user_signup);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(R.color.primary_color));
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        Button goToSignIn = findViewById(R.id.us_up_button2);
        goToSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(UserSignupActivity.this, UserSigninActivity.class);
            startActivity(intent);
        });

        Button signUpUser = findViewById(R.id.us_up_button1);
        signUpUser.setOnClickListener(v -> {
            EditText etFname = findViewById(R.id.us_up_edittext1);
            EditText etLname = findViewById(R.id.us_up_edittext2);
            EditText etMobile = findViewById(R.id.us_up_edittext3);
            EditText etEmail = findViewById(R.id.us_up_edittext4);
            EditText etPassword = findViewById(R.id.us_up_editpassword1);
            EditText etConfirmPassword = findViewById(R.id.us_up_editpassword2);

            String fname = etFname.getText().toString().trim();
            String lname = etLname.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            if (!validateInputs(fname, lname, mobile, email, password, confirmPassword)) {
                return;
            }

            saveUserToFirestore(fname, lname, mobile, email, password);
        });
    }

    private boolean validateInputs(String fname, String lname, String mobile, String email, String password, String confirmPassword) {
        if (TextUtils.isEmpty(fname) || TextUtils.isEmpty(lname) || TextUtils.isEmpty(mobile) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Invalid email address", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!Patterns.PHONE.matcher(mobile).matches() || mobile.length() < 10) {
            Toast.makeText(this, "Invalid mobile number", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void saveUserToFirestore(String fname, String lname, String mobile, String email, String password) {
        // Check if the email already exists in the 'users' collection
        db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            if (!task.getResult().isEmpty()) {
                                // Email already exists
                                Toast.makeText(UserSignupActivity.this, "Email is already in use. Please use a different email.", Toast.LENGTH_SHORT).show();
                            } else {
                                // Email is not in use, proceed with sign-up
                                Map<String, Object> user = new HashMap<>();
                                user.put("fname", fname);
                                user.put("lname", lname);
                                user.put("mobile", mobile);
                                user.put("email", email);
                                user.put("password", password);
                                user.put("status", "active");
                                user.put("profileImageUrl", "");

                                // Add user to Firestore
                                db.collection("users")
                                        .add(user)
                                        .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                            @Override
                                            public void onSuccess(DocumentReference documentReference) {
                                                Toast.makeText(UserSignupActivity.this, "Signup successful!", Toast.LENGTH_SHORT).show();
                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(UserSignupActivity.this, "Signup failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            }
                        } else {
                            Toast.makeText(UserSignupActivity.this, "Error checking email: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }


}
