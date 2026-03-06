package lk.javainstitute.fidocart;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageProductsActivity extends AppCompatActivity {
    private static final int PICK_IMAGES_REQUEST = 1;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private AutoCompleteTextView searchProduct;
    private EditText edtName, edtDescription, edtPrice, edtQuantity;
    private Spinner categorySpinner;
    private ImageView imgView1, imgView2, imgView3;
    private Button btnUpdate, btnDelete, btnSelectImages;
    private List<String> productNames = new ArrayList<>();
    private List<String> categoryList = new ArrayList<>();
    private String selectedProductId;
    private List<String> uploadedImageUrls = new ArrayList<>();
    private List<Uri> selectedImageUris = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_manage_products);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(R.color.primary_color));
        }

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        searchProduct = findViewById(R.id.mp_search_bar);
        edtName = findViewById(R.id.mp_edittext1);
        edtDescription = findViewById(R.id.mp_edittext2);
        edtPrice = findViewById(R.id.mp_edittext3);
        edtQuantity = findViewById(R.id.mp_edittext4);
        categorySpinner = findViewById(R.id.mp_category_spinner1);
        imgView1 = findViewById(R.id.mp_imageview1);
        imgView2 = findViewById(R.id.mp_imageview2);
        imgView3 = findViewById(R.id.mp_imageview3);
        btnSelectImages = findViewById(R.id.mp_button1);
        btnUpdate = findViewById(R.id.mp_button2);
        btnDelete = findViewById(R.id.mp_button3);

        loadProductNames();
        loadCategories();

        searchProduct.setOnItemClickListener((parent, view, position, id) -> {
            String productName = (String) parent.getItemAtPosition(position);
            loadProductDetails(productName);
        });

        btnUpdate.setOnClickListener(view -> uploadImagesAndUpdateProduct());
        btnDelete.setOnClickListener(view -> deleteProduct());
        btnSelectImages.setOnClickListener(view -> selectImages());
    }

    private void selectImages() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Images"), PICK_IMAGES_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGES_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUris.clear();
            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < Math.min(count, 3); i++) {
                    selectedImageUris.add(data.getClipData().getItemAt(i).getUri());
                }
            } else if (data.getData() != null) {
                selectedImageUris.add(data.getData());
            }
            loadImagesToImageViews(selectedImageUris);
        }
    }

    private void loadProductNames() {
        db.collection("products").get().addOnSuccessListener(queryDocumentSnapshots -> {
            productNames.clear();
            for (DocumentSnapshot snapshot : queryDocumentSnapshots) {
                productNames.add(snapshot.getString("name"));
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, productNames);
            searchProduct.setAdapter(adapter);
        });
    }

    private void loadCategories() {
        db.collection("categories").get().addOnSuccessListener(queryDocumentSnapshots -> {
            categoryList.clear();
            for (DocumentSnapshot snapshot : queryDocumentSnapshots) {
                categoryList.add(snapshot.getString("name"));
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryList);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            categorySpinner.setAdapter(adapter);
        });
    }

    private void loadProductDetails(String productName) {
        db.collection("products").whereEqualTo("name", productName).get().addOnSuccessListener(queryDocumentSnapshots -> {
            if (!queryDocumentSnapshots.isEmpty()) {
                DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);
                selectedProductId = doc.getId();
                edtName.setText(doc.getString("name"));
                edtDescription.setText(doc.getString("description"));
                edtPrice.setText(String.valueOf(doc.getDouble("price")));
                edtQuantity.setText(String.valueOf(doc.getLong("quantity")));

                List<String> imageUrls = (List<String>) doc.get("images");
                uploadedImageUrls.clear();
                if (imageUrls != null) {
                    uploadedImageUrls.addAll(imageUrls);
                    loadImagesToImageViews(uploadedImageUrls);
                }
            }
        });
    }

    private void loadImagesToImageViews(List<?> images) {
        ImageView[] imageViews = {imgView1, imgView2, imgView3};
        for (int i = 0; i < imageViews.length; i++) {
            if (i < images.size()) {
                Glide.with(this).load(images.get(i)).into(imageViews[i]);
            } else {
                imageViews[i].setImageResource(R.drawable.ic_add_image);
            }
        }
    }

//    private void uploadImagesAndUpdateProduct() {
//        if (selectedProductId == null || selectedImageUris.isEmpty()) {
//            Toast.makeText(this, "Select a product and images first!", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        ProgressDialog progressDialog = new ProgressDialog(this);
//        progressDialog.setMessage("Updating product...");
//        progressDialog.show();
//
//        uploadedImageUrls.clear();
//        for (Uri imageUri : selectedImageUris) {
//            StorageReference fileRef = storage.getReference().child("product_images/" + System.currentTimeMillis());
//            fileRef.putFile(imageUri).continueWithTask(task -> fileRef.getDownloadUrl())
//                    .addOnSuccessListener(uri -> {
//                        uploadedImageUrls.add(uri.toString());
//                        if (uploadedImageUrls.size() == selectedImageUris.size()) {
//                            updateProduct(progressDialog);
//                        }
//                    });
//        }
//    }





    private void uploadImagesAndUpdateProduct() {
        if (selectedProductId == null || selectedImageUris.isEmpty()) {
            Toast.makeText(this, "Select a product and images first!", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Updating product...");
        progressDialog.show();

        uploadedImageUrls.clear();

        for (int i = 0; i < selectedImageUris.size(); i++) {
            Uri imageUri = selectedImageUris.get(i);
            String imagePath = "product_images/" + selectedProductId + "/image" + (i + 1);

            StorageReference fileRef = storage.getReference().child(imagePath);
            fileRef.putFile(imageUri).continueWithTask(task -> fileRef.getDownloadUrl())
                    .addOnSuccessListener(uri -> {
                        uploadedImageUrls.add(uri.toString());
                        if (uploadedImageUrls.size() == selectedImageUris.size()) {
                            updateProduct(progressDialog);
                        }
                    });
        }
    }







    private void updateProduct(ProgressDialog progressDialog) {
        Map<String, Object> productData = new HashMap<>();
        productData.put("name", edtName.getText().toString());
        productData.put("description", edtDescription.getText().toString());
        productData.put("price", Double.parseDouble(edtPrice.getText().toString()));
        productData.put("quantity", Integer.parseInt(edtQuantity.getText().toString()));
        productData.put("images", uploadedImageUrls);

        db.collection("products").document(selectedProductId).update(productData)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Product updated!", Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteProduct() {
        if (selectedProductId == null) {
            Toast.makeText(this, "Select a product first!", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Deleting product...");
        progressDialog.show();

        // Get product data to fetch image URLs before deleting
        db.collection("products").document(selectedProductId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
//                List<String> imageUrls = (List<String>) documentSnapshot.get("images");

                // Delete images from Firebase Storage
//                if (imageUrls != null) {
//                    for (String imageUrl : imageUrls) {
//                        StorageReference imageRef = FirebaseStorage.getInstance().getReferenceFromUrl("product_images/"+imageUrl);
//                        imageRef.delete().addOnFailureListener(e ->
//                                Toast.makeText(this, "Failed to delete an image", Toast.LENGTH_SHORT).show()
//                        );
//                    }
//                }

                // Delete product document from Firestore
                db.collection("products").document(selectedProductId).delete()
                        .addOnSuccessListener(aVoid -> {
                            progressDialog.dismiss();
                            Toast.makeText(this, "Product deleted successfully!", Toast.LENGTH_SHORT).show();
                            resetFields();
                        })
                        .addOnFailureListener(e -> {
                            progressDialog.dismiss();
                            Toast.makeText(this, "Delete failed!", Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    // Reset fields after deleting product
    private void resetFields() {
        searchProduct.setText("");
        edtName.setText("");
        edtDescription.setText("");
        edtPrice.setText("");
        edtQuantity.setText("");
        categorySpinner.setSelection(0);
        uploadedImageUrls.clear();
        loadImagesToImageViews(new ArrayList<>());
        selectedProductId = null;
    }

}
