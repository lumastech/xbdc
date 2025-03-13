package com.edurole.ibuy.Booking;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.edurole.ibuy.Models.FloorBooking;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.ArrayList;
import java.util.List;


public class BookingsFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloorBookingAdapter floorBookingAdapter;
    private Context context;
    Utility utility;
    List<FloorBooking> floorBookingList;
    NavListener navListener;

    public BookingsFragment() {
        // Required empty public constructor
    }

    public static BookingsFragment newInstance(String param1, String param2) {
        return new BookingsFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bookings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);

        // Initialize RecyclerView
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));


        floorBookingList = new ArrayList<>();
        floorBookingList.add(new FloorBooking("Test user", "", "100", "2023-10-01", "Floor 1", "NRC12345", "Pending"));
        floorBookingList.add(new FloorBooking("Test user", "", "150", "2023-10-02", "Floor 2", "NRC67890", "Pending"));

        // Set up adapter
        floorBookingAdapter = new FloorBookingAdapter(floorBookingList, new SelectBookingFloor() {
            @Override
            public void onClicked(FloorBooking item) {
                Utility.selectedBooking = item;
                if (navListener != null){
                    navListener.onButtonClicked(R.id.nav_add_booking);
                }
            }
        });
        recyclerView.setAdapter(floorBookingAdapter);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof NavListener){
            navListener = (NavListener) context;
        }
    }
}