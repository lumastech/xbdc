package com.edurole.ibuy;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class UserViewHolder extends RecyclerView.ViewHolder {
    public TextView name;
    public TextView ibuy;
    public TextView nrc;

    public UserViewHolder(@NonNull View itemView) {
        super(itemView);
        name = itemView.findViewById(R.id.uname_view);
        ibuy = itemView.findViewById(R.id.ibuynumber_view);
        nrc = itemView.findViewById(R.id.nrc_view);
    }
}
