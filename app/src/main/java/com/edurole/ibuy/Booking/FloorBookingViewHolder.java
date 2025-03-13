package com.edurole.ibuy.Booking;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.R;

public class FloorBookingViewHolder extends RecyclerView.ViewHolder{
    TextView tvGrowerID, tvBales, tvSaleDate, tvSalesFloor;
    CardView cardView;

    public FloorBookingViewHolder(@NonNull View itemView) {
        super(itemView);
        cardView = itemView.findViewById(R.id.cardView);
        tvGrowerID = itemView.findViewById(R.id.tvGrowerID);
        tvBales = itemView.findViewById(R.id.tvBales);
        tvSaleDate = itemView.findViewById(R.id.tvSaleDate);
        tvSalesFloor = itemView.findViewById(R.id.tvSalesFloor);
    }
}
