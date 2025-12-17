package com.edurole.ibuy;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.edurole.ibuy.Adapters.FileAdapter;

import java.io.File;
import java.util.Arrays;
import java.util.List;


public class FilesFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView fileCountText;
    private Utility utility;
    private Context context;

    public FilesFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = getContext();
        utility = new Utility(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_files, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.files_recycler_view);
        fileCountText = view.findViewById(R.id.file_count_text);

        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        File appDir = new File(context.getFilesDir().toURI());

        if (!appDir.exists() || !appDir.isDirectory()) {
            utility.showToast("Directory not found");
            return;
        }
        File[] jpgFiles = appDir.listFiles((d, name) -> name.toLowerCase().endsWith(".jpg"));
        if(jpgFiles != null) {
            List<File> fileList = Arrays.asList(jpgFiles);
            FileAdapter adapter = new FileAdapter(context, fileList);
            recyclerView.setAdapter(adapter);
            fileCountText.setText("Total files: " + fileList.size());
        } else {
            fileCountText.setText("Total files: 0");
        }
    }
}
