package com.pasa.audioeffectstestapp;

import static com.pasa.audioeffectstestapp.AudioConstants.TAG_ZONE;

import android.annotation.SuppressLint;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class BalanceFadeFragment extends Fragment {

    private FrameLayout touchPadArea;
    private ImageView thumbCircle;
    private TextView tvBalanceVal, tvFadeVal;

    private CarAudioSyncManager syncManager;

    private AudioPreferenceUtil audioPreferenceUtil;

    private AudioManager audioManager;

    private int padWidth = 0;
    private int padHeight = 0;
    private int thumbSize = 0;

    public static BalanceFadeFragment newInstance() { return new BalanceFadeFragment(); }

    @SuppressLint("ClickableViewAccessibility")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        MainActivity mainActivity = (MainActivity) requireActivity();
        syncManager = mainActivity.getAudioSyncManager();
        audioPreferenceUtil = mainActivity.getAudioPreferenceUtil();
        audioManager = mainActivity.getAudioManager();

        View view = inflater.inflate(R.layout.fragment_balance_fade, container, false);

        touchPadArea = view.findViewById(R.id.touchPadArea);
        thumbCircle = view.findViewById(R.id.thumbCircle);
        tvBalanceVal = view.findViewById(R.id.tvBalanceVal);
        tvFadeVal = view.findViewById(R.id.tvFadeVal);

        // Wait for Android to draw the screen so we can get the exact pixel sizes of the box
        touchPadArea.post(() -> {
            padWidth = touchPadArea.getWidth();
            padHeight = touchPadArea.getHeight();
            thumbSize = thumbCircle.getWidth();

            loadDefaultValue();
        });

        // The buttery-smooth custom touch logic
        touchPadArea.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                case MotionEvent.ACTION_UP:
                    float x = event.getX();
                    float y = event.getY();

                    // Prevent the circle from being dragged outside the box limits
                    x = Math.max(0, Math.min(x, padWidth));
                    y = Math.max(0, Math.min(y, padHeight));

                    // Convert exact pixel position into a percentage (0.0 to 1.0)
                    float percentX = x / padWidth;
                    float percentY = y / padHeight;

                    updateThumbPosition(percentX, percentY);
                    return true;
            }
            return false;
        });

        return view;
    }

    public void loadDefaultValue() {
        float percentX, percentY;
        if(audioPreferenceUtil.hasIndexAudioParameter(5)) {
            percentX = audioPreferenceUtil.getAudioIndexParameter(5)/10.0f;
        } else {
            percentX = 0.5f;
        }

        if(audioPreferenceUtil.hasIndexAudioParameter(6)) {
            percentY = audioPreferenceUtil.getAudioIndexParameter(6)/10.0f;
        } else {
            percentY = 0.5f;
        }

        updateThumbPosition(percentX, percentY);
    }

    private void updateThumbPosition(float percentX, float percentY) {
        // Move the physical circle image to center exactly under the finger
        float thumbX = (percentX * padWidth) - (thumbSize / 2f);
        float thumbY = (percentY * padHeight) - (thumbSize / 2f);

        thumbCircle.setTranslationX(thumbX);
        thumbCircle.setTranslationY(thumbY);

        // Convert the 0.0-1.0 percentage strictly into 0 to 10 integer values
        int balanceVal = Math.round(percentX * 10f); // 0 is Left, 10 is Right
        int fadeVal = Math.round(percentY * 10f);    // 0 is Front, 10 is Rear

        saveBalanceAndFade(balanceVal, fadeVal);

        tvBalanceVal.setText("Balance: " + balanceVal);
        tvFadeVal.setText("Fade: " + fadeVal);
    }

    public void saveBalanceAndFade(int balance, int fade) {
        try {
            audioManager.setParameters("reg5=" + balance);
            audioManager.setParameters("reg6=" + fade);
            audioPreferenceUtil.saveAudioIndexParameter(5, balance);
            audioPreferenceUtil.saveAudioIndexParameter(6, fade);
        } catch (Exception e) {
            Log.d(TAG_ZONE, "ZONE_DRIVER : setParameters zone Failed due to " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

}
