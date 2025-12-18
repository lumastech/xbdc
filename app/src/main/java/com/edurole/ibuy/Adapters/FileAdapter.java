package com.edurole.ibuy.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.edurole.ibuy.R;

import java.io.File;
import java.util.List;

public class FileAdapter extends RecyclerView.Adapter<FileAdapter.ViewHolder> {

    private final List<File> files;
    private final Context context;

    public FileAdapter(Context context, List<File> files) {
        this.context = context;
        this.files = files;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_file, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        File file = files.get(position);
        String fileName = file.getName();
        String fileSizeUnit = " KB";
        holder.fileName.setText(file.getName());
        long fileSizeInBytes = file.length();
        long fileSizeInKB = fileSizeInBytes / 1024;
        if(fileSizeInKB > 1024){
            fileSizeInKB = fileSizeInKB / 1024;
            fileSizeUnit = " MB";
        }
        holder.fileSize.setText(fileSizeInKB + fileSizeUnit);

        if (fileName.contains("nrc")){
            holder.fileIcon.setImageResource(R.drawable.outline_article_person_24);
            holder.fileIcon.setColorFilter(context.getResources().getColor(R.color.green));
        }
    }

    @Override
    public int getItemCount() {
        return files.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView fileIcon;
        public TextView fileName;
        public TextView fileSize;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            fileIcon = itemView.findViewById(R.id.file_icon);
            fileName = itemView.findViewById(R.id.file_name);
            fileSize = itemView.findViewById(R.id.file_size);
        }
    }
}
