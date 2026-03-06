package lk.javainstitute.fidocart.admindrawer.fragments;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.List;
import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.admindrawer.adapters.ManageUserAdapter;
import lk.javainstitute.fidocart.admindrawer.models.ManageUser;

public class ManageUsersFragment extends Fragment {
    private RecyclerView recyclerView;
    private ManageUserAdapter adapter;
    private List<ManageUser> userList = new ArrayList<>();

    public ManageUsersFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_manage_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.recyclerViewUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ManageUserAdapter(userList, getContext());
        recyclerView.setAdapter(adapter);
        loadUsers();
    }

    private void loadUsers() {
        FirebaseFirestore.getInstance().collection("users")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (value != null) {
                            userList.clear();
                            for (QueryDocumentSnapshot doc : value) {
                                ManageUser user = doc.toObject(ManageUser.class);
                                user.setUserId(doc.getId());
                                userList.add(user);
                            }
                            adapter.notifyDataSetChanged();
                        }
                    }
                });
    }
}
