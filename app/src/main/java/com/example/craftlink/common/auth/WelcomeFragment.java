package com.example.craftlink.common.auth;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.craftlink.R;

public class WelcomeFragment extends Fragment {


    public WelcomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_welcome, container, false);
        view.findViewById(R.id.tvGoLogin).setOnClickListener(v -> open(new LoginFragment()));
        view.findViewById(R.id.btnCreateAccount).setOnClickListener(v -> open(new Register1Fragment()));

        return view;
    }

    private void open(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.page, fragment)
                .addToBackStack(null)
                .commit();
    }
}