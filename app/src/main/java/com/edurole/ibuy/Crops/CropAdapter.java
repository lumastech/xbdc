package com.edurole.ibuy.Crops;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.R;

import java.util.List;

public class CropAdapter extends RecyclerView.Adapter<CropViewHolder> {
    List<Crop> contracts;
    Context context;

    public CropAdapter(Context context, List<Crop> contracts) {
        this.contracts = contracts;
        this.context = context;
    }

    @NonNull
    @Override
    public CropViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CropViewHolder(LayoutInflater.from(context).inflate(R.layout.grower_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CropViewHolder holder, int position) {
        holder.name.setText(contracts.get(position).nrc);
        holder.status.setText(contracts.get(position).sync_status);
    }

    @Override
    public int getItemCount() {
        return contracts.size();
    }
}
