package io.github.ilisevic.SOSbasic.fragment;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ToggleButton;

import io.github.ilisevic.SOSbasic.R;
import io.github.ilisevic.SOSbasic.service.FlashServiceThread2;

public class FragmentFlashService extends Fragment {

    private ImageView imageView;
    private ToggleButton toggleButton;

    public FragmentFlashService() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment__flash_service, container, false);

        imageView = view.findViewById(R.id.imageview_flash_service);
        toggleButton = view.findViewById(R.id.btn_flash_toggle_service);

        toggleButton.setChecked(false);
        imageView.setBackgroundResource(R.drawable.sosbeaconw_off);

        toggleButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Intent serviceIntent = new Intent(
                    requireContext(), FlashServiceThread2.class);

            if (isChecked) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    requireContext().startService(serviceIntent);
                    imageView.setBackgroundResource(R.drawable.sosbeaconw);
                } else {
                    toggleButton.setChecked(false);
                }
            } else {
                requireContext().stopService(serviceIntent);
                imageView.setBackgroundResource(R.drawable.sosbeaconw_off);
            }
        });

        return view;
    }
}