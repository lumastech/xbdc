package com.edurole.ibuy.Dispatch;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Booking.FloorBookingViewHolder;
import com.edurole.ibuy.Booking.SelectBookingFloor;
import com.edurole.ibuy.Models.Dispatch;
import com.edurole.ibuy.Models.FloorBooking;
import com.edurole.ibuy.R;

import java.util.List;

public class DispatchAdapter extends RecyclerView.Adapter<DispatchViewHolder> {
    private List<Dispatch> dispatches;
    private SelectDispatchListener selectListener;
    private CardView cardView;

    public DispatchAdapter(List<Dispatch> dispatches, SelectDispatchListener selectLister) {
        this.dispatches = dispatches;
        this.selectListener = selectLister;
    }

    @NonNull
    @Override
    public DispatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dispatch, parent, false);
        return new DispatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DispatchViewHolder holder, int position) {
        Dispatch dispatch = dispatches.get(position);

        holder.tvStatus.setText(dispatch.Status);
        holder.tvDriverName.setText(dispatch.DriverName);
        holder.tvMaterialType.setText(dispatch.MaterialType);
        holder.tvFrom.setText(dispatch.From);
        holder.tvTo.setText(dispatch.To);
        holder.tvTransporter.setText(dispatch.Transporter);
        holder.tvCreatedDate.setText(dispatch.CreatedDate);

        // Set status color
        switch (dispatch.Status) {
            case "Pending":
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.gold));
                break;
            case "In Transit":
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.light_blue_600));
                break;
            case "Delivered":
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.green));
                break;
            case "Cancelled":
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.red));
                break;
            case "Received":
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.red));
                break;
        }

        holder.mainCont.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectListener.onSelected(dispatch);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dispatches.size();
    }
}