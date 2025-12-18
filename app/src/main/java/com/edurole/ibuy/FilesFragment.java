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
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.edurole.ibuy.Adapters.FileAdapter;
import com.edurole.ibuy.Models.ResponseData;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class FilesFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView fileCountText;
    private Utility utility;
    private Context context;
    private File[] jpgFiles;
    private Button uploadBtn;
    private File appDir;
    private ProgressBar progressBar;
    private TextView progressText;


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
        uploadBtn = view.findViewById(R.id.upload_button);
        progressBar = view.findViewById(R.id.progress_bar);
        progressText = view.findViewById(R.id.progress_text);


        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        appDir = new File(context.getFilesDir().toURI());

        if (!appDir.exists() || !appDir.isDirectory()) {
            utility.showToast("Directory not found");
            return;
        }
        jpgFiles = appDir.listFiles((d, name) -> name.toLowerCase().endsWith(".jpg"));
        setViews();
        
        uploadBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (jpgFiles != null || !(jpgFiles.length == 0)) {
                    fileSync();
                }
            }
        });
    }
    
    private void fileSync(){
        if (!appDir.exists() || !appDir.isDirectory()) {
            utility.showToast("Directory not found");
            return;
        }

        File[] jpgFiles = appDir.listFiles((d, name) -> name.toLowerCase().endsWith(".jpg"));
        if (!(jpgFiles == null || jpgFiles.length == 0)) {
            fileUpload(jpgFiles[0]);
        }
    }

    public void fileUpload(File file){
        try {
            MultipartBody.Part imagePart = prepareFilePart(file);
            showProgressBar("Uploading " + file.getName());
            Call<ResponseData> call = Api.apiCall().uploadImage(imagePart, utility.token());
            call.enqueue(new Callback<ResponseData>() {
                @Override
                public void onResponse(@NonNull Call<ResponseData> call, @NonNull Response<ResponseData> response) {
                    hideProgressBar();
                    if (response.isSuccessful() && response.body() != null && response.body().success) {
                        utility.showToast("Uploaded: " + file.getName());
                        file.delete();
                    } else {
                        utility.showToast("Upload failed: " + file.getName());
                        if (response.code() == 401) utility.logout();
                    }

                    jpgFiles = appDir.listFiles((d, name) -> name.toLowerCase().endsWith(".jpg"));
                    setViews();
                    fileSync();
                }

                @Override
                public void onFailure(@NonNull Call<ResponseData> call, @NonNull Throwable t) {
                    String messge = t.getMessage();
                    if(messge != null && messge.contains("Unable to resolve host")){
                        messge = "Please check your internet connection and try again.";
                    }
                    utility.dialog("Error uploading " + file.getName() + ": \n\n" + messge);
                    hideProgressBar();
                }
            });

        } catch (Exception e) {
            utility.showToast("Error: " + e.getMessage());
            hideProgressBar();
        }
    }

    private void hideProgressBar() {
        progressText.setVisibility(View.GONE);
        progressText.setText("");
        progressBar.setVisibility(View.GONE);
        uploadBtn.setVisibility(View.VISIBLE);
    }

    private void showProgressBar(String s) {
        progressText.setText(s);
        progressBar.setVisibility(View.VISIBLE);
        uploadBtn.setVisibility(View.GONE);
    }

    private MultipartBody.Part prepareFilePart(File file) {
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        return MultipartBody.Part.createFormData("image", file.getName(), requestFile);
    }

    private void setViews(){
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
