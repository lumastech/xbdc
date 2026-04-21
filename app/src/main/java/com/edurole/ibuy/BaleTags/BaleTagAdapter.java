package com.edurole.ibuy.BaleTags;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.BaleTagsRequest;
import com.edurole.ibuy.R;

import java.util.List;

public class BaleTagAdapter extends RecyclerView.Adapter<BaleTagViewHolder> {
    private List<BaleTagsRequest> baleTagList;
    private SelectBaleTag selectListener;

    public BaleTagAdapter(List<BaleTagsRequest> baleTagList, SelectBaleTag selectListener) {
        this.baleTagList = baleTagList;
        this.selectListener = selectListener;
    }

    @NonNull
    @Override
    public BaleTagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bale_tag, parent, false);
        return new BaleTagViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BaleTagViewHolder holder, int position) {
        BaleTagsRequest item = baleTagList.get(position);

        holder.tvGrowerID.setText("Grower ID: " + item.getGrowerID());
        holder.tvBales.setText("Bales: " + item.getBales());
        holder.tvType.setText("Type: " + item.getType());
        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectListener.onClicked(baleTagList.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return baleTagList.size();
    }
}
