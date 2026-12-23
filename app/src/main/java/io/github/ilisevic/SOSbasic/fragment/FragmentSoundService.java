package io.github.ilisevic.SOSbasic.fragment;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ToggleButton;

import io.github.ilisevic.SOSbasic.R;
import io.github.ilisevic.SOSbasic.service.SoundService;

public class FragmentSoundService extends Fragment {

    private ToggleButton toggleButton;
    private ImageView imageView;

    public FragmentSoundService() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_audio, container, false);

        imageView = view.findViewById(R.id.imageview_audio);
        toggleButton = view.findViewById(R.id.btn_audio_toggle_service);

        toggleButton.setChecked(false);
        imageView.setBackgroundResource(R.drawable.audiow_off);

        toggleButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Intent serviceIntent = new Intent(
                    requireContext(), SoundService.class);

            if (isChecked) {
                requireContext().startService(serviceIntent);
                imageView.setBackgroundResource(R.drawable.audiow);
            } else {
                requireContext().stopService(serviceIntent);
                imageView.setBackgroundResource(R.drawable.audiow_off);
            }
        });

        return view;
    }

    @Override
    public void onDetach() {
        if (getContext() != null) {
            getContext().stopService(
                    new Intent(getContext(), SoundService.class));
        }
        super.onDetach();
    }
}