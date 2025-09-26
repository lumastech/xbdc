package com.edurole.ibuy.Growers;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.R;

public class UserViewHolder extends RecyclerView.ViewHolder {
    TextView name, contract, crop, input, bank, profile, nrc;
    ImageView imageView, icon;
    CardView cont;
    public UserViewHolder(@NonNull View itemView) {
        super(itemView);

        name = itemView.findViewById(R.id.nameView);
        imageView = itemView.findViewById(R.id.pImage);
        cont = itemView.findViewById(R.id.gcard);
        icon = itemView.findViewById(R.id.icon);
        contract = itemView.findViewById(R.id.contractView);
        crop = itemView.findViewById(R.id.cropView);
        input = itemView.findViewById(R.id.inputView);
        bank = itemView.findViewById(R.id.bankView);
        profile = itemView.findViewById(R.id.profileView);
        nrc = itemView.findViewById(R.id.nrcView);
    }
}
