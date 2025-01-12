package com.edurole.ibuy.Contract;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.R;

public class ContractViewHolder extends RecyclerView.ViewHolder {
    TextView name, status;
    ImageView imageView;
    public ContractViewHolder(@NonNull View itemView) {
        super(itemView);
        name = itemView.findViewById(R.id.nameView);
        status = itemView.findViewById(R.id.statusView);
        imageView = itemView.findViewById(R.id.pImage);
    }
}
