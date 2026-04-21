package com.edurole.ibuy.BaleTags;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.net.ConnectivityManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.edurole.ibuy.Api;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.BaleTagsRequest;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;

import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BaleTagsFragment extends Fragment {

    private RecyclerView recyclerView;
    private BaleTagAdapter baleTagAdapter;
    private Context context;
    Utility utility;
    List<BaleTagsRequest> baleTagList;
    NavListener NavListener;

    public BaleTagsFragment() {
        // Required empty public constructor
    }

    public static BaleTagsFragment newInstance() {
        return new BaleTagsFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bale_tags, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        getBaleTagRequests();
    }

    private void getBaleTagRequests() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        AlertDialog alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "", "Please wait...", true);

        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
            Call<ApiResponse> call = Api.apiCall().getBaleTagRequests(utility.token());
            call.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()) {
                        if (response.body() != null && Objects.equals(response.body().getMessage(), "Unauthorized")) {
                            utility.logout();
                            return;
                        }
                        if (response.body() != null && response.body().isSuccess()) {
                            baleTagList = response.body().getBaleTagRequests();
                            baleTagAdapter = new BaleTagAdapter(baleTagList, new SelectBaleTag() {
                                @Override
                                public void onClicked(BaleTagsRequest item) {
                                    Utility.selectedBaleTagRequest = item;
                                    if (NavListener != null) {
                                        NavListener.onNavigate(R.id.nav_add_bale_tag);
                                    }
                                }
                            });
                            recyclerView.setAdapter(baleTagAdapter);
                        } else {
                            utility.dialog("We received an unexpected response! Please try again");
                        }
                        dialog.dismiss();
                    } else {
                        dialog.dismiss();
                        utility.dialog("We received an unexpected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : " + t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")) {
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.dialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        } else {
            dialog.dismiss();
            utility.dialog("There is no Internet connection!");
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof NavListener) {
            NavListener = (NavListener) context;
        }
    }
}
