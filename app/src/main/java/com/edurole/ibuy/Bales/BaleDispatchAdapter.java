package com.edurole.ibuy.Bales;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.BaleDispatch;
import com.edurole.ibuy.R;

import java.util.List;

public class BaleDispatchAdapter extends RecyclerView.Adapter<BaleDispatchViewHolder> {
    private List<BaleDispatch> baleDispatchList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(BaleDispatch baleDispatch);
    }

    public BaleDispatchAdapter(List<BaleDispatch> baleDispatchList) {
        this.baleDispatchList = baleDispatchList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BaleDispatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bale_dispatch, parent, false);
        return new BaleDispatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BaleDispatchViewHolder holder, int position) {
        BaleDispatch baleDispatch = baleDispatchList.get(position);
        holder.bind(baleDispatch);

//        holder.itemView.setOnClickListener(v -> {
//            if (listener != null) {
//                listener.onClick(baleDispatch);
//            }
//        });
    }

    @Override
    public int getItemCount() {
        return baleDispatchList.size();
    }

    public void updateData(List<BaleDispatch> newList) {
        baleDispatchList = newList;
        notifyDataSetChanged();
    }
}
