package com.edurole.ibuy.Input;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.InputType;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    public List<InputType> InputTypes;
    private Context context;
    InvSelector invSelector;

    public InventoryAdapter(Context context, List<InputType> InputTypes, InvSelector invSelector) {
        this.context = context;
        this.InputTypes = InputTypes;
        this.invSelector = invSelector;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.inventory_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InputType item = InputTypes.get(position);

        holder.etQuantity.removeTextChangedListener(holder.textWatcher);
        holder.etQuantity.setText(String.valueOf(item.quantity));

//        holder.tvInventoryCode.setText(item.InventoryCode);
        holder.tvInventoryName.setText(item.InventoryName);
        holder.tvUnit.setText(item.Unit);
//        holder.tvSellingPrice.setText(String.format("$%.2f", item.SellingPrice));
        holder.tvItemCategory.setText(item.ItemCategory);

        try {
            double sellingPrice = Double.parseDouble(item.SellingPrice);
            holder.tvSellingPrice.setText(String.format("$%.2f", sellingPrice));
        } catch (NumberFormatException e) {
            // Handle invalid number format
            holder.tvSellingPrice.setText("$0.00"); // or show the original string
            e.printStackTrace();
        }


        // Set category chip background color based on category
        setCategoryChipStyle(holder.tvItemCategory, item.ItemCategory);

        holder.invMinus.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                float currentQuantity = parseQuantity(holder.etQuantity.getText().toString());
                if (currentQuantity > 0) {
                    currentQuantity--;
                    holder.etQuantity.setText(String.valueOf(currentQuantity));
                    item.quantity = currentQuantity;
                    invSelector.updateQty(currentQuantity, position);
                }
            }
        });

        holder.invPlus.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                float currentQuantity = parseQuantity(holder.etQuantity.getText().toString());
                currentQuantity++;
                holder.etQuantity.setText(String.valueOf(currentQuantity));
                item.quantity = currentQuantity;
                invSelector.updateQty(currentQuantity, position);
            }
        });

        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void afterTextChanged(Editable editable) {
                String text = editable.toString();
                if (text.isEmpty()) return;
                float currentQuantity = parseQuantity(text);
                item.quantity = currentQuantity;
                invSelector.updateQty(currentQuantity, holder.getAdapterPosition());
            }
        };
        holder.etQuantity.addTextChangedListener(holder.textWatcher);
    }

    private static float parseQuantity(String text) {
        try {
            return (float) Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    private void setCategoryChipStyle(TextView textView, String category) {
        int backgroundColor;
        int textColor = Color.WHITE;

        switch (category.toLowerCase()) {
            case "fertilizer":
                backgroundColor = ContextCompat.getColor(context, R.color.green);
                break;
            case "seed":
                backgroundColor = ContextCompat.getColor(context, R.color.blue);
                break;
            case "nails":
                backgroundColor = ContextCompat.getColor(context, R.color.orange);
                break;
            case "rental":
                backgroundColor = ContextCompat.getColor(context, R.color.purple);
                break;
            default:
                backgroundColor = ContextCompat.getColor(context, R.color.colorAccent);
                break;
        }

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(16 * context.getResources().getDisplayMetrics().density);
        drawable.setColor(backgroundColor);

        textView.setBackground(drawable);
        textView.setTextColor(textColor);
    }

    @Override
    public int getItemCount() {
        return InputTypes.size();
    }

    public void updateList(List<InputType> newList) {
        InputTypes = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView  tvInventoryName, tvUnit, tvSellingPrice, tvItemCategory;
//        TextView tvInventoryCode, tvAdditionalInfo;
        ImageButton invMinus, invPlus;
        EditText etQuantity;
        TextWatcher textWatcher;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
//            tvInventoryCode = itemView.findViewById(R.id.tvInventoryCode);
            tvInventoryName = itemView.findViewById(R.id.tvInventoryName);
            tvUnit = itemView.findViewById(R.id.tvUnit);
            tvSellingPrice = itemView.findViewById(R.id.tvSellingPrice);
//            tvAdditionalInfo = itemView.findViewById(R.id.tvAdditionalInfo);
            tvItemCategory = itemView.findViewById(R.id.tvItemCategory);
            invMinus = itemView.findViewById(R.id.inv_minus_btn);
            invPlus = itemView.findViewById(R.id.inv_plus_btn);
            etQuantity = itemView.findViewById(R.id.etQuantity);
        }
    }
}

interface InvSelector {
    void updateQty(float value, int pos);
}