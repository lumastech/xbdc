package com.edurole.ibuy.Growers;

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
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.Models.User_;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.edurole.ibuy.ObjectBox;

import java.util.List;

import io.objectbox.Box;
import io.objectbox.BoxStore;
import io.objectbox.query.Query;

public class GrowersFragment extends Fragment {

    User user = null;
    List<User> users;

    RecyclerView usersListView;
    EditText searchEdit;
    Context context;
    Utility utility;
    TextView noData;
    Button addGrowertBtn;
    NavListener navListener;
    DataSync dataSync;

    public GrowersFragment() {
        // Required empty public constructor
    }


    public static GrowersFragment newInstance(String param1, String param2) {
        return new GrowersFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_growers, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        ObjectBox.init(context);
        usersListView = view.findViewById(R.id.growers_recycler_view);
        searchEdit = view.findViewById(R.id.searchEdit);
        noData = view.findViewById(R.id.no_data);
        addGrowertBtn = view.findViewById(R.id.add_contract_btn);

        dataSync = new DataSync(context);
        getGrowers();
        dataSync.syncGrowers();

        addGrowertBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(navListener != null){
                    navListener.onButtonClicked(R.id.nav_register);
                }
            }
        });
    }

    public void getGrowers(){
        users = dataSync.getAllUsers();

        if (!users.isEmpty()){
            noData.setVisibility(View.GONE);
            usersListView.setLayoutManager(new LinearLayoutManager(context));
            usersListView.setAdapter(new UserAdapter(context, users, new SelectGrowerInterface() {
                @Override
                public void onItemClicked(User user) {
                    if(navListener != null){
                        utility.writeToFile("selectuser", String.valueOf(user.id));
//                        Toast.makeText(context, String.valueOf(user.id), Toast.LENGTH_SHORT).show();
                        navListener.onButtonClicked(R.id.nav_grower);
                    }
                }
            }));
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof NavListener) {
            navListener = (NavListener) context;
        } else {
            utility.generalDialog(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }
}