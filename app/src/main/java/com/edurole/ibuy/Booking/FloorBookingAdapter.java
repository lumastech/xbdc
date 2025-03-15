package com.edurole.ibuy.Booking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.FloorBooking;
import com.edurole.ibuy.R;

import java.util.List;

public class FloorBookingAdapter extends RecyclerView.Adapter<FloorBookingViewHolder> {
    private List<FloorBooking> floorBookingList;
    private SelectBookingFloor selectListener;
    private CardView cardView;

    public FloorBookingAdapter(List<FloorBooking> floorBookingList, SelectBookingFloor selectLister) {
        this.floorBookingList = floorBookingList;
        this.selectListener = selectLister;
    }

    @NonNull
    @Override
    public FloorBookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_floor_booking, parent, false);
        return new FloorBookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FloorBookingViewHolder holder, int position) {
        FloorBooking floorBooking = floorBookingList.get(position);

        String sdate = floorBooking.getSaleDate() == null? "Not Allocated" : floorBooking.getSaleDate();

        holder.tvGrowerID.setText("Grower ID: " + floorBooking.getGrowerID());
        holder.tvBales.setText("Bales: " + floorBooking.getBales());
        holder.tvSaleDate.setText("Sale Date: " + sdate);
        holder.tvSalesFloor.setText("Sales Floor: " + floorBooking.getSalesFloor());
        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectListener.onClicked(floorBookingList.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return floorBookingList.size();
    }
}
