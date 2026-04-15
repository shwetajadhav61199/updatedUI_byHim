package com.pasa.audioeffectstestapp;

import static com.pasa.audioeffectstestapp.AudioConstants.TAG_VOLUME;
import static com.pasa.audioeffectstestapp.AudioConstants.TAG_ZONE;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class EqualizerFragment extends Fragment {

    private AudioManager audioManager;
    private AudioPreferenceUtil audioPreferenceUtil;

    private VerticalSeekBar seekBar;
    public static EqualizerFragment newInstance() { return new EqualizerFragment(); }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_equalizer, container, false);
        LinearLayout eqContainer = view.findViewById(R.id.eqContainer);
        MainActivity mainActivity = (MainActivity) requireActivity();
        audioManager = mainActivity.getAudioManager();
        audioPreferenceUtil = mainActivity.getAudioPreferenceUtil();

        eqContainer.setClipChildren(false);
        int paddingPx = dpToPx(20);

        // ==========================================
        // 1. BUILD THE STATIC Y-AXIS (-10 to +10)
        // ==========================================
        LinearLayout yAxis = new LinearLayout(getContext());
        yAxis.setOrientation(LinearLayout.VERTICAL);
        yAxis.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(30), ViewGroup.LayoutParams.MATCH_PARENT));

        // Spacer to align with the top values
        View ySpacer = new View(getContext());
        ySpacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(30)));
        yAxis.addView(ySpacer);

        // Layout holding the scale numbers
        LinearLayout scaleLayout = new LinearLayout(getContext());
        scaleLayout.setOrientation(LinearLayout.VERTICAL);
        scaleLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
        scaleLayout.setPadding(0, dpToPx(14), 0, dpToPx(14)); // Align centers with thumb bounds

        String[] yLabels = {"+10", "+5", "0", "-5", "-10"};
        for (int i = 0; i < yLabels.length; i++) {
            TextView tvScale = new TextView(getContext());
            tvScale.setText(yLabels[i]);
            tvScale.setTextColor(Color.parseColor("#58A6FF"));
            tvScale.setTextSize(10f);
            tvScale.setGravity(Gravity.CENTER);
            scaleLayout.addView(tvScale);

            // Add flexible space between numbers (except after the last one)
            if (i < yLabels.length - 1) {
                View space = new View(getContext());
                space.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
                scaleLayout.addView(space);
            }
        }
        yAxis.addView(scaleLayout);
        eqContainer.addView(yAxis); // Add Y-axis to the far left


        // ==========================================
        // 2. BUILD THE 10 EQUALIZER BANDS
        // ==========================================
        for (int i = 0; i < 10; i++) {
            final int regNumber = 17 + i;

            LinearLayout bandLayout = new LinearLayout(getContext());
            bandLayout.setOrientation(LinearLayout.VERTICAL);
            bandLayout.setGravity(Gravity.CENTER_HORIZONTAL);
            bandLayout.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f));
            bandLayout.setClipChildren(false);

            // Top TextView (Always shows 0 to 27)
            TextView tvValTop = new TextView(getContext());
            tvValTop.setTextColor(Color.parseColor("#58A6FF"));
            tvValTop.setTextSize(12f);
            tvValTop.setGravity(Gravity.CENTER);
            tvValTop.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dpToPx(30)));

            // Middle FrameLayout for Tracks
            FrameLayout trackContainer = new FrameLayout(getContext());
            LinearLayout.LayoutParams trackParams = new LinearLayout.LayoutParams(dpToPx(40), 0);
            trackParams.weight = 1;
            trackContainer.setLayoutParams(trackParams);
            trackContainer.setClipChildren(false);

            // Background Track (Made thicker: 24dp)
            View bgTrack = new View(getContext());
            bgTrack.setBackgroundResource(R.drawable.bg_eq_track);
            FrameLayout.LayoutParams bgParams = new FrameLayout.LayoutParams(dpToPx(24), ViewGroup.LayoutParams.MATCH_PARENT);
            bgParams.gravity = Gravity.CENTER_HORIZONTAL;
            bgParams.topMargin = paddingPx;
            bgParams.bottomMargin = paddingPx;
            bgTrack.setLayoutParams(bgParams);

            // Center Zero-Line Marker (Made wider: 32dp)
            View centerLine = new View(getContext());
            centerLine.setBackgroundColor(Color.parseColor("#4A4D55"));
            FrameLayout.LayoutParams centerParams = new FrameLayout.LayoutParams(dpToPx(32), dpToPx(2));
            centerParams.gravity = Gravity.CENTER;
            centerLine.setLayoutParams(centerParams);

            // Dynamic Fill Track (Thicker: 24dp)
            View fillTrack = new View(getContext());
            fillTrack.setBackgroundResource(R.drawable.bg_eq_fill);
            FrameLayout.LayoutParams fillParams = new FrameLayout.LayoutParams(dpToPx(24), 0);
            fillTrack.setLayoutParams(fillParams);

            // Using the custom VerticalSeekBar
            seekBar = new VerticalSeekBar(getContext());
            seekBar.setMax(27); // Set max strictly to 27
            seekBar.setProgressDrawable(new ColorDrawable(Color.TRANSPARENT));
            seekBar.setThumb(getResources().getDrawable(R.drawable.custom_thumb, null));
            seekBar.setSplitTrack(false);

            FrameLayout.LayoutParams seekParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            seekParams.gravity = Gravity.CENTER;
            seekBar.setLayoutParams(seekParams);

            // Animation logic
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                    // Lock the text at the top to strictly show the raw value (0 to 27)
                    saveEqParameter(regNumber, progress);
                    tvValTop.setText(String.valueOf(progress));

                    // Math for the center-fill animation (14 is the visual center point)
                    int actualVal = progress - 14;

                    trackContainer.post(() -> {
                        int totalHeight = bgTrack.getHeight();
                        if (totalHeight <= 0) return;

                        int halfHeight = totalHeight / 2;
                        // 14f represents the steps from center to top/bottom
                        float percentage = Math.abs(actualVal) / 14f;
                        int fillHeight = (int) (halfHeight * percentage);

                        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) fillTrack.getLayoutParams();
                        params.height = fillHeight;

                        if (actualVal > 0) {
                            params.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
                            params.topMargin = bgParams.topMargin + (halfHeight - fillHeight);
                        } else if (actualVal < 0) {
                            params.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
                            params.topMargin = bgParams.topMargin + halfHeight;
                        } else {
                            params.height = 0;
                        }
                        fillTrack.setLayoutParams(params);
                    });
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {
                    Log.d(TAG_VOLUME, "onStartTrackingTouch");
                    seekBar.getParent().requestDisallowInterceptTouchEvent(true);
                }
                @Override public void onStopTrackingTouch(SeekBar seekBar) {
                    int finalProgress = seekBar.getProgress();
                    Log.d(TAG_VOLUME, "onStopTrackingTouch");
                    saveEqParameter(regNumber, finalProgress);
                }
            });

            trackContainer.addView(bgTrack);
            trackContainer.addView(centerLine);
            trackContainer.addView(fillTrack);
            trackContainer.addView(seekBar);

            // Assemble layout: Top Text -> Track (No bottom text needed)
            bandLayout.addView(tvValTop);
            bandLayout.addView(trackContainer);

            eqContainer.addView(bandLayout);

            // Set default position to 14 (center)
            int eqValue = loadDefaultValue(regNumber);
            seekBar.setProgress(eqValue);
            tvValTop.setText(String.valueOf(eqValue));
        }
        return view;
    }

    public int loadDefaultValue(int regNum) {
        int retValue;
        if(audioPreferenceUtil.hasIndexAudioParameter(regNum)) {
            Log.d(TAG_VOLUME, "loadDefaultEqualizer");
            retValue = audioPreferenceUtil.getAudioIndexParameter(regNum);
            saveEqParameter(regNum, retValue);
        } else {
            Log.d(TAG_VOLUME, "DefaultEqualizer");
            retValue = 14;
            saveEqParameter(regNum, retValue);
        }

        return retValue;
    }

    public void saveEqParameter(int regNumber, int value) {
        Log.d(TAG_VOLUME, "SaveEqParameter"+regNumber+ "Value"+value);
        try {
            audioManager.setParameters("reg"+regNumber+"="+value);
            audioPreferenceUtil.saveAudioIndexParameter(regNumber, value);
        } catch (Exception e) {
            Log.d(TAG_ZONE, "ZONE_REAR_TWO : setParameters zone Failed due to " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}