package com.pasa.audioeffectstestapp;

import static com.pasa.audioeffectstestapp.AudioConstants.TAG_ZONE;

import android.graphics.Color;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SVCFragment extends Fragment {

    private Button[] svcButtons;
    private TextView tvSvcDesc;

    private AudioPreferenceUtil audioPreferenceUtil;

    private AudioManager audioManager;

    public static SVCFragment newInstance() { return new SVCFragment(); }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_svc, container, false);

        MainActivity mainActivity = (MainActivity) requireActivity();
        audioPreferenceUtil = mainActivity.getAudioPreferenceUtil();
        audioManager = mainActivity.getAudioManager();

        tvSvcDesc = view.findViewById(R.id.tvSvcDesc);
        svcButtons = new Button[]{
                view.findViewById(R.id.btnSvcOff),
                view.findViewById(R.id.btnSvcLow),
                view.findViewById(R.id.btnSvcMed),
                view.findViewById(R.id.btnSvcHigh)
        };

        for (int i = 0; i < svcButtons.length; i++) {
            final int index = i;
            svcButtons[i].setOnClickListener(v -> setSvcState(index));

        }

        // Initialize the default state to "OFF" when the view loads
        loadDefaultValue();

        return view;
    }

    public void loadDefaultValue() {
        if(audioPreferenceUtil.hasIndexAudioParameter(27)) {
            setSvcState(audioPreferenceUtil.getAudioIndexParameter(27));
        } else {
            setSvcState(0);
        }
    }

    private void setSvcState(int selectedIndex) {
        for (int i = 0; i < svcButtons.length; i++) {
            if (i == selectedIndex) {
                try {
                    audioManager.setParameters("reg27=" + selectedIndex);
                    audioPreferenceUtil.saveAudioIndexParameter(27, selectedIndex);
                } catch (Exception e) {
                    Log.d(TAG_ZONE, "ZONE_DRIVER : setParameters zone Failed due to " + e.getMessage());
                    throw new RuntimeException(e);
                }
                // Apply Active Blue
                svcButtons[i].setBackgroundColor(Color.parseColor("#58A6FF"));
                svcButtons[i].setTextColor(Color.WHITE);
            } else {
                // Apply Inactive Transparent
                svcButtons[i].setBackgroundColor(Color.TRANSPARENT);
                svcButtons[i].setTextColor(Color.parseColor("#AAAAAA"));
            }
        }

        tvSvcDesc.setText(selectedIndex == 0 ? "Speed-based adjustment disabled." : "Auto-adjusts volume based on vehicle speed.");
    }
}