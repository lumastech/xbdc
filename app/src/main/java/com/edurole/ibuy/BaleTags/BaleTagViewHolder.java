package com.edurole.ibuy.BaleTags;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.R;

public class BaleTagViewHolder extends RecyclerView.ViewHolder {
    TextView tvGrowerID, tvBales, tvType;
    CardView cardView;

    public BaleTagViewHolder(@NonNull View itemView) {
        super(itemView);
        cardView = itemView.findViewById(R.id.cardView);
        tvGrowerID = itemView.findViewById(R.id.tvGrowerID);
        tvBales = itemView.findViewById(R.id.tvBales);
        tvType = itemView.findViewById(R.id.tvType);
    }
}
