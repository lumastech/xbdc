package com.edurole.ibuy.Dispatch;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.net.ConnectivityManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.edurole.ibuy.Api;
import com.edurole.ibuy.Booking.FloorBookingAdapter;
import com.edurole.ibuy.Booking.SelectBookingFloor;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Dispatch;
import com.edurole.ibuy.Models.FloorBooking;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class DispatchFragment extends Fragment {
    private FloatingActionButton addFab;
    Utility utility;
    Context context;
    private NavListener listener;

    private RecyclerView recyclerView;
    private DispatchAdapter dispatchAdapter;

    ArrayList<Dispatch> dispatches;

    public DispatchFragment() {
        // Required empty public constructor
    }

    public static DispatchFragment newInstance() {
        return new DispatchFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_dispatch, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);


        recyclerView = view.findViewById(R.id.rvDispatchList);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        addFab = view.findViewById(R.id.fabAddDispatch);

        if (Utility.DISPATCH_MODE != null && Utility.DISPATCH_MODE.equals("receiving")){
            if (getActivity() != null && ((AppCompatActivity) getActivity()).getSupportActionBar() != null) {
                ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle("Receiving");
                addFab.setVisibility(View.GONE);
            }
        }


        addFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onButtonClicked(R.id.nav_dispatch_edit);
                }
            }
        });

        getDispatches();
    }

    public void getDispatches(){

        Dispatch dispatch = new Dispatch();
        dispatch.action = Utility.DISPATCH_MODE;
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        AlertDialog alertDialog;

        alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "",
                "Please wait...", true);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()){
            Call<ApiResponse> registerResponseCall = Api.apiCall().getDispatches(dispatch, utility.token());
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {

                    if (response.isSuccessful()){
                        assert response.body() != null;
                        if (response.body().isSuccess()){
                            dispatches = response.body().getDispatches();
                            // Set up adapter
                            Log.e("debug", String.valueOf(dispatches.size()));
                            dispatchAdapter = new DispatchAdapter(dispatches, new SelectDispatchListener() {
                                @Override
                                public void onSelected(Dispatch item) {
                                    Utility.SELECT_DISPATCH = item;
                                    if (listener != null){
                                        listener.onButtonClicked(R.id.nav_bale_dispatch);
                                    }
                                }
                            });
                            recyclerView.setAdapter(dispatchAdapter);
                        }else{
                            utility.generalDialog("We received an expected response! Please try again");
                        }
                        dialog.dismiss();
                    }else {
                        dialog.dismiss();
                        utility.generalDialog("We received an expected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        }else{
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
//        getDispatches();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof NavListener) {
            listener = (NavListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }
}