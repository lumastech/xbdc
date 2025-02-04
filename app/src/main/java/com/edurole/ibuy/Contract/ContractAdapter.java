package com.edurole.ibuy.Contract;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.R;

import java.util.List;

public class ContractAdapter extends RecyclerView.Adapter<ContractViewHolder> {
    List<Contract> contracts;
    Context context;
    SelectContractListener selectContractListener;


    public ContractAdapter(Context context, List<Contract> contracts, SelectContractListener selectContractListener) {
        this.contracts = contracts;
        this.context = context;
        this.selectContractListener = selectContractListener;
    }

    @NonNull
    @Override
    public ContractViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ContractViewHolder(LayoutInflater.from(context).inflate(R.layout.crop_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ContractViewHolder holder, int position) {
        holder.name.setText(contracts.get(position).nrc);
        holder.status.setText(contracts.get(position).sync_status);
        holder.itemCont.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectContractListener.onItemClicked(contracts.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return contracts.size();
    }
}
