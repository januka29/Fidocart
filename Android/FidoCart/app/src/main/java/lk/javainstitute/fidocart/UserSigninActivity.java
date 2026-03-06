package lk.javainstitute.fidocart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import lk.javainstitute.fidocart.navdrawer.MainDrawerActivity;

public class UserSigninActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_user_signin);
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

        Button goToSignUp = findViewById(R.id.us_in_button2);
        goToSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UserSigninActivity.this, UserSignupActivity.class);
                startActivity(intent);
            }
        });



        Button signInUser = findViewById(R.id.us_in_button1);
        signInUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText userSignInEdittext1 = findViewById(R.id.us_in_edittext1);
                EditText userSignInEditpassword1 = findViewById(R.id.us_in_editpassword1);

                String email = userSignInEdittext1.getText().toString().trim();
                String password = userSignInEditpassword1.getText().toString().trim();

                Toast t = new Toast(UserSigninActivity.this);

                LayoutInflater inflater = LayoutInflater.from(UserSigninActivity.this);
                View view1 = inflater.inflate(R.layout.custom_toast1, null,false);
                TextView toastTextView = view1.findViewById(R.id.toast_text1);
                t.setView(view1);
                t.setDuration(Toast.LENGTH_LONG);
                t.setGravity(Gravity.BOTTOM,0,200);

                Toast t2 = new Toast(UserSigninActivity.this);

                LayoutInflater inflater2 = LayoutInflater.from(UserSigninActivity.this);
                View view2 = inflater2.inflate(R.layout.custom_toast2,null,false);
                TextView toastTextView2 = view2.findViewById(R.id.toast_text_2);
                t2.setView(view2);
                t2.setDuration(Toast.LENGTH_LONG);
                t.setGravity(Gravity.BOTTOM,0,200);


                // Validate input
                if (TextUtils.isEmpty(email)) {
//                    userSignInEdittext1.setError("Email is required");
                    toastTextView.setText("Email is required");
                    t.show();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
//                    userSignInEdittext1.setError("Enter a valid email");
                    toastTextView.setText("Enter a valid email");
                    t.show();
                    return;
                }
                if (TextUtils.isEmpty(password)) {
//                    userSignInEditpassword1.setError("Password is required");
                    toastTextView.setText("Password is required");
                    t.show();
                    return;
                }

                // Authenticate user from Firestore
                db.collection("users").whereEqualTo("email", email).get()
                        .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                            @Override
                            public void onComplete(Task<QuerySnapshot> task) {
                                if (task.isSuccessful()) {
                                    QuerySnapshot querySnapshot = task.getResult();
                                    if (!querySnapshot.isEmpty()) {
                                        DocumentSnapshot document = querySnapshot.getDocuments().get(0);
                                        if (document.getString("status").equals("inactive")){
                                            toastTextView.setText("User is inactive");
                                            t.show();
                                            return;
                                        }
                                        String storedPassword = document.getString("password");
                                        if (storedPassword != null && storedPassword.equals(password)) {
                                            //Toast.makeText(UserSigninActivity.this, "Sign-In Successful", Toast.LENGTH_SHORT).show();
                                            toastTextView2.setText("Sign-In Successful");
                                            t2.show();

                                            // Save user data to SharedPreferences
                                            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                                            SharedPreferences.Editor editor = sharedPreferences.edit();
                                            editor.putString("user_id", document.getId());
                                            editor.putString("fname", document.getString("fname"));
                                            editor.putString("lname", document.getString("lname"));
                                            editor.putString("mobile", document.getString("mobile"));
                                            editor.putString("email", document.getString("email"));
                                            editor.apply(); // Save changes

                                            Intent intent = new Intent(UserSigninActivity.this, MainDrawerActivity.class);
                                            startActivity(intent);
                                            finish();

                                        } else {
                                            //Toast.makeText(UserSigninActivity.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                                            toastTextView.setText("Incorrect password");
                                            t.show();
                                        }
                                    } else {
                                        //Toast.makeText(UserSigninActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                                        toastTextView.setText("User not found");
                                        t.show();
                                    }
                                } else {
                                    Toast.makeText(UserSigninActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            }
                        });

            }
        });
    }
        
}
