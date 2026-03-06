package lk.javainstitute.fidocart.admindrawer.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;
import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.admindrawer.models.ManageUser;

public class ManageUserAdapter extends RecyclerView.Adapter<ManageUserAdapter.ManageUserViewHolder> {
    private final List<ManageUser> userList;
    private final Context context;

    public ManageUserAdapter(List<ManageUser> userList, Context context) {
        this.userList = userList;
        this.context = context;
    }

    @NonNull
    @Override
    public ManageUserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_users, parent, false);
        return new ManageUserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ManageUserViewHolder holder, int position) {
        holder.bind(userList.get(position));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public class ManageUserViewHolder extends RecyclerView.ViewHolder {
        TextView name, email, mobile;
        ImageView profileImage;
        Button btnToggleStatus;

        public ManageUserViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.userName);
            email = itemView.findViewById(R.id.userEmail);
            mobile = itemView.findViewById(R.id.userMobile);
            profileImage = itemView.findViewById(R.id.userProfileImage);
            btnToggleStatus = itemView.findViewById(R.id.btnToggleStatus);
        }

        public void bind(ManageUser user) {
            name.setText(user.getFname()+" "+user.getLname());
            email.setText(user.getEmail());
            mobile.setText(user.getMobile());


            if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                Glide.with(context).load(user.getProfileImageUrl()).into(profileImage);
            } else {
                profileImage.setImageResource(R.drawable.ic_default_profile_image2); // Set default profile icon
            }


            btnToggleStatus.setText(user.getStatus().equals("active") ? "Inactivate" : "Activate");


            btnToggleStatus.setOnClickListener(v -> {
                String newStatus = user.getStatus().equals("active") ? "inactive" : "active";
                FirebaseFirestore.getInstance().collection("users")
                        .document(user.getUserId())
                        .update("status", newStatus)
                        .addOnSuccessListener(aVoid -> {
                            user.setStatus(newStatus);
                            btnToggleStatus.setText(newStatus.equals("active") ? "Inactivate" : "Activate");
                        });
            });
        }
    }
}

