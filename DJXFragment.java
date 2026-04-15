package com.pasa.audioeffectstestapp;

import android.media.AudioManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

public class DJXFragment extends Fragment {

    private AudioPreferenceUtil audioPreferenceUtil;

    private AudioManager audioManager;

    private SwitchCompat switchDjx;
    public static DJXFragment newInstance() { return new DJXFragment(); }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_djx, container, false);
        MainActivity mainActivity = (MainActivity) requireActivity();
        audioPreferenceUtil = mainActivity.getAudioPreferenceUtil();
        audioManager = mainActivity.getAudioManager();
        switchDjx = view.findViewById(R.id.switchDjx);
        TextView tvDjxState = view.findViewById(R.id.tvDjxState);

        switchDjx.setOnCheckedChangeListener((buttonView, isChecked) -> {
            tvDjxState.setText(isChecked ? "On" : "Off");
            if(isChecked) {
                audioManager.setParameters("reg4=" + 1);
                audioPreferenceUtil.saveAudioIndexParameter(4, 1);
            } else {
                audioManager.setParameters("reg4=" + 0);
                audioPreferenceUtil.saveAudioIndexParameter(4, 0);
            }

        });

        loadDefaultValue();
        return view;
    }

    public void loadDefaultValue() {
        if(audioPreferenceUtil.hasIndexAudioParameter(4)) {
            switchDjx.setChecked(1 == audioPreferenceUtil.getAudioIndexParameter(4));
        } else {
            switchDjx.setChecked(false);
            audioManager.setParameters("reg4=" + 0);
            audioPreferenceUtil.saveAudioIndexParameter(4, 0);
        }
    }
}
