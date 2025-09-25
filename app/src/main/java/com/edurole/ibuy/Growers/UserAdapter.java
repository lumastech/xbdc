package com.edurole.ibuy.Growers;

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
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;

import java.time.Year;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserViewHolder> {
    Context context;
    List<User> users;
    SelectGrowerInterface sgInterface;
    Crop crop;
    Contract contract;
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

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        String initial = users.get(position).getName().replace(" ", "+");
        initial = initial.replace("++", "+");
        holder.name.setText(users.get(position).getName());
        holder.status.setText(users.get(position).sync_status);
        Glide.with(context).load("https://ui-avatars.com/api/?name="+initial+"&background=random&length=2&rounded=true&font-size=0.33").into(holder.imageView);

//        crop = dataSync.getCrop(users.get(position).nrc);
//        contract = dataSync.getContract(users.get(position).nrc);
        String curreYear = "2025";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            curreYear  = String.valueOf(Year.now().getValue());
        }
        // (users.get(position).updated == null || users.get(position).updated.equals("0")) && !users.get(position).sync_status.equals("Local")
        if (users.get(position).updated != null && users.get(position).updated.equals(curreYear)){
            holder.name.setTextColor(context.getResources().getColor(R.color.colorAccent));
            holder.status.setTextColor(context.getResources().getColor(R.color.colorAccent));
            holder.cont.setBackgroundTintList(context.getResources().getColorStateList(R.color.green_100));
            holder.icon.setColorFilter(context.getResources().getColor(R.color.green));

            holder.status.setText(users.get(position).sync_status + " | Season : " + users.get(position).updated);
        }else {
            holder.name.setTextColor(context.getResources().getColor(R.color.red));
            holder.status.setTextColor(context.getResources().getColor(R.color.red));
            holder.cont.setBackgroundTintList(context.getResources().getColorStateList(R.color.red_100));
            holder.icon.setColorFilter(context.getResources().getColor(R.color.red));
            holder.status.setText(users.get(position).sync_status + " | Not updated");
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
