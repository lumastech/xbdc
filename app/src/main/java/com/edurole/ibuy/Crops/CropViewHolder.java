package com.edurole.ibuy.Crops;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.R;

public class CropViewHolder extends RecyclerView.ViewHolder {
    TextView name, status;
    ImageView imageView;
    CardView itemCont;
    public CropViewHolder(@NonNull View itemView) {
        super(itemView);
        name = itemView.findViewById(R.id.nameView);
        status = itemView.findViewById(R.id.statusView);
        imageView = itemView.findViewById(R.id.pImage);
        itemCont = itemView.findViewById(R.id.item_cont);
    }
}
