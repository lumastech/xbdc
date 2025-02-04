package com.edurole.ibuy.Input;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.R;

import java.util.List;

public class InputAdapter extends RecyclerView.Adapter<InputViewHolder> {
    private List<Input> inputList;
    private InputSelectListener inputSelectListener;

    public InputAdapter(List<Input> inputList, InputSelectListener inputSelectListener) {
        this.inputList = inputList;
        this.inputSelectListener = inputSelectListener;
    }

    @NonNull
    @Override
    public InputViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_input, parent, false);
        return new InputViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InputViewHolder holder, int position) {
        Input input = inputList.get(position);

        holder.tvGrowerId.setText("Grower ID: " + input.GrowerID);
        holder.tvSeason.setText("Season: " + input.Season);
        holder.tvInputName.setText("Input Name: " + input.InputName);
        holder.tvQuantity.setText("Quantity: " + input.Quantity + " " + input.Unit);
        holder.tvAssignedBy.setText("Assigned By: " + input.AssignedBy);
        holder.tvDateAssigned.setText("Date Assigned: " + input.DateAssigned);

        holder.inputCont.setOnClickListener(v -> inputSelectListener.onItemClicked(input));
    }

    @Override
    public int getItemCount() {
        return inputList.size();
    }
}
