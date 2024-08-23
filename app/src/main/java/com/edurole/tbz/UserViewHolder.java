package com.edurole.tbz;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class UserViewHolder extends RecyclerView.ViewHolder {
    public TextView name;
    public TextView tbz;
    public TextView nrc;
    public UserViewHolder(@NonNull View itemView) {
        super(itemView);
        name = itemView.findViewById(R.id.uname_view);
        tbz = itemView.findViewById(R.id.tbznumber_view);
        nrc = itemView.findViewById(R.id.nrc_view);
    }
}
