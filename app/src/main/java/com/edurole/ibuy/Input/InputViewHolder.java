package com.edurole.ibuy.Input;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.R;

public class InputViewHolder extends RecyclerView.ViewHolder {
    TextView tvGrowerId, tvSeason, tvInputName, tvQuantity, tvAssignedBy, tvDateAssigned;
    CardView inputCont;

    public InputViewHolder(@NonNull View itemView) {
        super(itemView);
        tvGrowerId = itemView.findViewById(R.id.tvGrowerId);
        tvSeason = itemView.findViewById(R.id.tvSeason);
        tvInputName = itemView.findViewById(R.id.tvInputName);
        tvQuantity = itemView.findViewById(R.id.tvQuantity);
        tvAssignedBy = itemView.findViewById(R.id.tvAssignedBy);
        tvDateAssigned = itemView.findViewById(R.id.tvDateAssigned);
        inputCont = itemView.findViewById(R.id.input_cont);
    }
}
