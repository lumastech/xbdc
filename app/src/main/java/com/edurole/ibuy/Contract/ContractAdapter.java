package com.edurole.ibuy.Contract;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.R;

import java.util.List;

public class ContractAdapter extends RecyclerView.Adapter<ContractViewHolder> {
    List<Contract> contracts;
    Context context;

    public ContractAdapter(Context context, List<Contract> contracts) {
        this.contracts = contracts;
        this.context = context;
    }

    @NonNull
    @Override
    public ContractViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ContractViewHolder(LayoutInflater.from(context).inflate(R.layout.grower_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ContractViewHolder holder, int position) {
        holder.name.setText(contracts.get(position).nrc);
        holder.status.setText(contracts.get(position).sync_status);
    }

    @Override
    public int getItemCount() {
        return contracts.size();
    }
}
