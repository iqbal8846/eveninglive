package com.app.eveninglive.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.app.eveninglive.R;
import com.app.eveninglive.databinding.LiveFragmentBinding;


public class LiveFragment extends Fragment {
    private static final String TAG = "LiveFragment";
    private LiveFragmentBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        binding = DataBindingUtil.inflate(inflater, R.layout.live_fragment, container, false);
        return binding.getRoot();
    }


}
