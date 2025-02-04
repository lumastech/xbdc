package com.edurole.ibuy.Crops;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.R;

import java.util.List;

public class CropAdapter extends RecyclerView.Adapter<CropViewHolder> {
    List<Crop> crops;
    Context context;
    private SelectCropListener selectCropListener;

    public CropAdapter(Context context, List<Crop> crops, SelectCropListener selectCropListener) {
        this.crops = crops;
        this.context = context;
        this.selectCropListener = selectCropListener;
    }

    @NonNull
    @Override
    public CropViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CropViewHolder(LayoutInflater.from(context).inflate(R.layout.crop_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CropViewHolder holder, int position) {
        holder.name.setText(crops.get(position).nrc);
        holder.status.setText(crops.get(position).sync_status);
        holder.itemCont.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectCropListener.onItemClicked(crops.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return crops.size();
    }
}
