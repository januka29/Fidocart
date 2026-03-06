package lk.javainstitute.fidocart;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lk.javainstitute.fidocart.navdrawer.models.Product;

public class ProductRegistrationActivity extends AppCompatActivity {

    private Spinner categorySpinner;
    private EditText productName, description, price, quantity;
    private ImageView imageView1, imageView2, imageView3;
    private Button selectImagesBtn, registerProductBtn;
    private List<Uri> imageUris = new ArrayList<>();

    private FirebaseFirestore db;
    private StorageReference storageRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_registration);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(R.color.primary_color));
        }

        db = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference("product_images");

        categorySpinner = findViewById(R.id.pr_category_spinner1);
        productName = findViewById(R.id.pr_edittext1);
        description = findViewById(R.id.pr_edittext2);
        price = findViewById(R.id.pr_edittext3);
        quantity = findViewById(R.id.pr_edittext4);
        imageView1 = findViewById(R.id.pr_imageview1);
        imageView2 = findViewById(R.id.pr_imageview2);
        imageView3 = findViewById(R.id.pr_imageview3);
        selectImagesBtn = findViewById(R.id.pr_button1);
        registerProductBtn = findViewById(R.id.pr_button2);

        loadCategories();

        selectImagesBtn.setOnClickListener(v -> selectImages());

        registerProductBtn.setOnClickListener(v -> registerProduct());
    }

    private void loadCategories() {
        db.collection("categories").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<String> categories = new ArrayList<>();
                for (var document : task.getResult()) {
                    categories.add(document.getString("name"));
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
                categorySpinner.setAdapter(adapter);
            } else {
                Toast.makeText(this, "Failed to load categories", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void selectImages() {
        ImagePicker.with(this)
                .galleryOnly()
                .crop()
                .compress(1024)
                .maxResultSize(1080, 1080)
                .start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUris.size() < 3) {
                imageUris.add(imageUri);
                updateImageViews();
            } else {
                Toast.makeText(this, "You can only select up to 3 images", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateImageViews() {
        if (imageUris.size() > 0) imageView1.setImageURI(imageUris.get(0));
        if (imageUris.size() > 1) imageView2.setImageURI(imageUris.get(1));
        if (imageUris.size() > 2) imageView3.setImageURI(imageUris.get(2));
    }

    private void registerProduct() {
        String selectedCategory = categorySpinner.getSelectedItem().toString();
        String name = productName.getText().toString().trim();
        String desc = description.getText().toString().trim();
        String priceValue = price.getText().toString().trim();
        String quantityValue = quantity.getText().toString().trim();

        if (name.isEmpty() || desc.isEmpty() || priceValue.isEmpty() || quantityValue.isEmpty() || imageUris.isEmpty()) {
            Toast.makeText(this, "All fields and images are required", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Registering product...");
        progressDialog.show();

//        Map<String, Object> product = new HashMap<>();
//        product.put("category", selectedCategory);
//        product.put("name", name);
//        product.put("description", desc);
//        product.put("price", Double.parseDouble(priceValue));
//        product.put("quantity", Integer.parseInt(quantityValue));
//        product.put("images", new ArrayList<>());


        CollectionReference productRef = db.collection("products");
        String productId = productRef.document().getId();

        Product product = new Product(productId,selectedCategory,name,desc,Double.parseDouble(priceValue),Integer.parseInt(quantityValue),new ArrayList<>());

        productRef.document(productId).set(product).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    uploadImages(productId, progressDialog);
                }
            }
        });


//        db.collection("products").add(product).addOnSuccessListener(documentReference -> {
//            uploadImages(documentReference.getId(), progressDialog);
//        }).addOnFailureListener(e -> {
//            progressDialog.dismiss();
//            Toast.makeText(this, "Failed to register product", Toast.LENGTH_SHORT).show();
//        });
    }

    private void uploadImages(String productId, ProgressDialog progressDialog) {
        List<String> imageUrls = new ArrayList<>();
        for (Uri uri : imageUris) {
            StorageReference fileRef = storageRef.child(productId + "/" + uri.getLastPathSegment());
            fileRef.putFile(uri).addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri1 -> {
                imageUrls.add(uri1.toString());
                if (imageUrls.size() == imageUris.size()) {
                    db.collection("products").document(productId).update("images", imageUrls).addOnCompleteListener(task -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Product registered successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            }));
        }
    }
}
