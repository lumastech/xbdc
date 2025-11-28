package com.edurole.ibuy;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;

import androidx.annotation.NonNull;

public interface NavListener {
    void onNavigate(int id);
    void onNavigate(int id, Bundle bundle);

    void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater);

}
