package com.edurole.ibuy.Bales;

import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.BaleDispatch;
import com.edurole.ibuy.R;

public class BaleDispatchViewHolder extends RecyclerView.ViewHolder {
    public TextView tvBaleID, tvStatus;

    public BaleDispatchViewHolder(@NonNull View itemView) {
        super(itemView);
        tvBaleID = itemView.findViewById(R.id.tvBaleID);
        tvStatus = itemView.findViewById(R.id.tvStatus);
    }

    public void bind(BaleDispatch baleDispatch) {
        tvBaleID.setText(baleDispatch.BaleID);
        tvStatus.setText(baleDispatch.Status);
    }
}