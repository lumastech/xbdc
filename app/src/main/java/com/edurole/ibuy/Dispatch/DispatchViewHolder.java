package com.edurole.ibuy.Dispatch;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.Dispatch;
import com.edurole.ibuy.R;

public class DispatchViewHolder extends RecyclerView.ViewHolder {
    TextView tvDriverName, tvStatus, tvMaterialType, tvFrom, tvTo, tvTransporter, tvCreatedDate;
    View mainCont;

    public DispatchViewHolder(@NonNull View itemView) {
        super(itemView);
        tvStatus = itemView.findViewById(R.id.tvStatus);
        tvDriverName = itemView.findViewById(R.id.tvDriverName);
        tvMaterialType = itemView.findViewById(R.id.tvMaterialType);
        tvFrom = itemView.findViewById(R.id.tvFrom);
        tvTo = itemView.findViewById(R.id.tvTo);
        tvTransporter = itemView.findViewById(R.id.tvTransporter);
        tvCreatedDate = itemView.findViewById(R.id.tvCreatedDate);
        mainCont = itemView.findViewById(R.id.main_cont);
    }
}
