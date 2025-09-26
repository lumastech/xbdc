package com.edurole.ibuy.Growers;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;

import java.time.Year;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserViewHolder> {
    Context context;
    List<User> users;
    SelectGrowerInterface sgInterface;
    DataSync dataSync;

    public UserAdapter(Context context, List<User> users, SelectGrowerInterface sgInterface) {
        this.context = context;
        this.users = users;
        this.sgInterface = sgInterface;
        dataSync = new DataSync(context);
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new UserViewHolder(LayoutInflater.from(context).inflate(R.layout.grower_item, parent, false));
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        String nrc = user.nrc;
        if (nrc == null){
            nrc = user.uid;
        }
        String initial = users.get(position).getName().replace(" ", "+");
        initial = initial.replace("++", "+");
        holder.name.setText(users.get(position).getName());
        Glide.with(context).load("https://ui-avatars.com/api/?name="+initial+"&background=random&length=2&rounded=true&font-size=0.33").into(holder.imageView);

        String curreYear = "2025";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }

        Crop crop = dataSync.getCrop(nrc);
        if (crop != null && crop.Season != null && crop.Season.equals(curreYear)){
            holder.crop.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_check_24), null);
        }else {
            holder.crop.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_close_24), null);
        }

        Input input = dataSync.validateInput(nrc);
        if (input != null){
            holder.crop.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_check_24), null);
        }else {
            holder.crop.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_close_24), null);
        }

        Contract contract = dataSync.getContract(nrc);
        if (contract != null && contract.Season != null && contract.Season.equals(curreYear)){
            holder.contract.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_check_24), null);
        }else {
            holder.contract.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_close_24), null);
        }

        Bank bank = dataSync.getBank(nrc);
        if (bank != null){
            holder.bank.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_check_24), null);
        }else {
            holder.bank.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_close_24), null);
        }

        if (user.profile != null){
            holder.profile.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_check_24), null);
        }else {
            holder.profile.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_close_24), null);
        }

        if (user.nrcImage != null || user.nrcBackImage != null){
            holder.nrc.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_check_24), null);
        }else {
            holder.nrc.setCompoundDrawables(null, null, context.getResources().getDrawable(R.drawable.baseline_close_24), null);
        }



        // (users.get(position).updated == null || users.get(position).updated.equals("0")) && !users.get(position).sync_status.equals("Local")
        if (users.get(position).updated != null && users.get(position).updated.equals(curreYear)){
            holder.name.setTextColor(context.getResources().getColor(R.color.colorAccent));
            holder.cont.setBackgroundTintList(context.getResources().getColorStateList(R.color.green_100));
            holder.icon.setColorFilter(context.getResources().getColor(R.color.green));
        }else {
            holder.name.setTextColor(context.getResources().getColor(R.color.red));
            holder.cont.setBackgroundTintList(context.getResources().getColorStateList(R.color.red_100));
            holder.icon.setColorFilter(context.getResources().getColor(R.color.red));
        }
        holder.cont.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sgInterface.onItemClicked(users.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }
}
