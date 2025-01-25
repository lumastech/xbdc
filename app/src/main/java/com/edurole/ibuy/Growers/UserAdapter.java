package com.edurole.ibuy.Growers;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserViewHolder> {
    Context context;
    List<User> users;
    SelectGrowerInterface sgInterface;

    public UserAdapter(Context context, List<User> users, SelectGrowerInterface sgInterface) {
        this.context = context;
        this.users = users;
        this.sgInterface = sgInterface;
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
