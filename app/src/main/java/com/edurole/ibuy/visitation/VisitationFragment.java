package com.edurole.ibuy.visitation;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.edurole.ibuy.Models.User;
import com.edurole.ibuy.R;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link VisitationFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class VisitationFragment extends Fragment {

    private static final String GROWER = "grower";

    private User grover;

    public VisitationFragment() {
        // Required empty public constructor
    }

    /**
     * @param grower Parameter 1.
     * @return A new instance of fragment VisitationFragment.
     */
    public static VisitationFragment newInstance(String grower) {
        VisitationFragment fragment = new VisitationFragment();
        Bundle args = new Bundle();
        args.putString(GROWER, grower);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            grover = getArguments().getParcelable(GROWER);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_visitation, container, false);
    }
}