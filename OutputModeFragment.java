package com.pasa.audioeffectstestapp;

import android.media.AudioManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class OutputModeFragment extends Fragment {
    private LinearLayout cardStereo, cardDolby;
    private AudioPreferenceUtil audioPreferenceUtil;

    private AudioManager audioManager;
    public static OutputModeFragment newInstance() { return new OutputModeFragment(); }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_output_mode, container, false);

        MainActivity mainActivity = (MainActivity) requireActivity();
        audioPreferenceUtil = mainActivity.getAudioPreferenceUtil();
        audioManager = mainActivity.getAudioManager();

        cardStereo = view.findViewById(R.id.cardStereo);
        cardDolby = view.findViewById(R.id.cardDolby);
        setSelection(true);

        cardStereo.setOnClickListener(v -> setSelection(true));
        cardDolby.setOnClickListener(v -> setSelection(false));
        return view;
    }

    private void setSelection(boolean isStereo) {
        if (isStereo) {
            cardStereo.setBackgroundResource(R.drawable.bg_card_selected);
            cardDolby.setBackgroundResource(R.drawable.bg_card_default);
        } else {
            cardDolby.setBackgroundResource(R.drawable.bg_card_selected);
            cardStereo.setBackgroundResource(R.drawable.bg_card_default);
        }
    }
}