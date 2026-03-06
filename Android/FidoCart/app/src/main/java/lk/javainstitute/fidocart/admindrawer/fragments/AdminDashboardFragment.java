package lk.javainstitute.fidocart.admindrawer.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

import lk.javainstitute.fidocart.R;

public class AdminDashboardFragment extends Fragment {

    private TextView tvUserCount, tvMonthlyRevenue;
    private LineChart orderCountChart;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_dashboard, container, false);


        db = FirebaseFirestore.getInstance();


        tvUserCount = view.findViewById(R.id.tvUserCountValue);
        tvMonthlyRevenue = view.findViewById(R.id.tvMonthlyRevenueValue);
        orderCountChart = view.findViewById(R.id.orderCountChart);


        loadUserCount();
        loadMonthlyRevenue();
        loadOrderCountChart();

        return view;
    }

    private void loadUserCount() {
        db.collection("users").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int userCount = 0;
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            userCount++;
                        }
                        tvUserCount.setText(String.valueOf(userCount));
                    } else {
                        Toast.makeText(getContext(), "Error fetching user count", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadMonthlyRevenue() {
        Calendar calendar = Calendar.getInstance();
        int month = calendar.get(Calendar.MONTH);
        int year = calendar.get(Calendar.YEAR);

        db.collection("orders")
                .whereGreaterThanOrEqualTo("orderDate", getStartOfMonth(year, month))
                .whereLessThanOrEqualTo("orderDate", getEndOfMonth(year, month))
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        double totalRevenue = 0.0;
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Double orderPrice = document.getDouble("totalPrice");
                            if (orderPrice != null) {
                                totalRevenue += orderPrice;
                            }
                        }
                        tvMonthlyRevenue.setText("Rs. " + totalRevenue);
                    } else {
                        Toast.makeText(getContext(), "Error fetching revenue", Toast.LENGTH_SHORT).show();
                    }
                });
    }





    private void loadOrderCountChart() {
        ArrayList<Entry> entries = new ArrayList<>();
        if (getActivity() != null && isAdded()) {
            db.collection("orders")
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            int[] ordersPerMonth = new int[12];

                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Date orderDate = document.getDate("orderDate");
                                if (orderDate != null) {
                                    Calendar cal = Calendar.getInstance();
                                    cal.setTime(orderDate);
                                    int month = cal.get(Calendar.MONTH);
                                    ordersPerMonth[month]++;
                                }
                            }


                            for (int i = 0; i < 12; i++) {
                                entries.add(new Entry(i, ordersPerMonth[i]));
                            }


                            LineDataSet dataSet = new LineDataSet(entries, "Order Count");
//                            dataSet.setColor(getResources().getColor(R.color.primary_color));
                            dataSet.setColor(Color.RED);
                            dataSet.setLineWidth(3f);
                            LineData lineData = new LineData(dataSet);
                            orderCountChart.setData(lineData);
                            orderCountChart.invalidate();
                        } else {
                            Toast.makeText(getContext(), "Error loading order data", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private Date getStartOfMonth(int year, int month) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, 1, 0, 0, 0);
        return calendar.getTime();
    }

    private Date getEndOfMonth(int year, int month) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, 1, 0, 0, 0);
        calendar.add(Calendar.MONTH, 1);
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        return calendar.getTime();
    }
}
