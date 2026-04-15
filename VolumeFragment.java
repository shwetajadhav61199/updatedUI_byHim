package com.pasa.audioeffectstestapp;

import static android.media.AudioAttributes.USAGE_MEDIA;
import static android.media.AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE;
import static android.media.AudioAttributes.USAGE_VOICE_COMMUNICATION;

import static com.pasa.audioeffectstestapp.AudioConstants.TAG_VOLUME;
import static com.pasa.audioeffectstestapp.AudioConstants.TAG_ZONE;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_DRIVER;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_FRONT_PASS;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_REAR_FOUR;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_REAR_ONE;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_REAR_THREE;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_REAR_TWO;

import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class VolumeFragment extends Fragment {
    private static final String ARG_ZONE = "current_zone";
    private int currentZone = 0;
    private boolean isMuted = false;

    boolean valueChangedApk = false;

    private CarAudioSyncManager syncManager;

    private AudioPreferenceUtil audioPreferenceUtil;

    private AudioManager audioManager;

    private SeekBar seekMedia;
    private TextView tvMediaVal;

    private SeekBar seekNav;
    private TextView tvNavVal;

    private SeekBar seekPhone;
    private TextView tvPhoneVal;

    private final String[] zoneDescs = {
            "Driver — media, navigation, phone & mute",
            "Front Passenger — per-zone volume & mute",
            "Rear One — per-zone volume & mute",
            "Rear Two — per-zone volume & mute",
            "Rear Three — per-zone volume & mute",
            "Rear Four — per-zone volume & mute"
    };

    public static VolumeFragment newInstance(int zone) {
        VolumeFragment fragment = new VolumeFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_ZONE, zone);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) currentZone = getArguments().getInt(ARG_ZONE);
        MainActivity mainActivity = (MainActivity) requireActivity();
        syncManager = mainActivity.getAudioSyncManager();
        audioPreferenceUtil = mainActivity.getAudioPreferenceUtil();
        audioManager = mainActivity.getAudioManager();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_volume, container, false);

        ((TextView) view.findViewById(R.id.tvZoneDesc)).setText(zoneDescs[currentZone]);

        // Hide Nav and Phone sliders if it's not the Driver zone
        if (currentZone != 0) {
            view.findViewById(R.id.navContainer).setVisibility(View.GONE);
            view.findViewById(R.id.phoneContainer).setVisibility(View.GONE);
        }

        // MEDIA SLIDER
        seekMedia = view.findViewById(R.id.seekMedia);
        tvMediaVal = view.findViewById(R.id.tvMediaVal);

        seekNav = view.findViewById(R.id.seekNav);
        tvNavVal = view.findViewById(R.id.tvNavVal);

        seekPhone = view.findViewById(R.id.seekPhone);
        tvPhoneVal = view.findViewById(R.id.tvPhoneVal);

        loadDefaultValues();
        seekMedia.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) { tvMediaVal.setText(String.valueOf(progress)); }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                Log.d(TAG_VOLUME, " media onStopTracking");
                int finalVolume = seekBar.getProgress();
                onMediaVolumeChanged(finalVolume);
                valueChangedApk = true;
            }
        });

        // NAVIGATION SLIDER

        seekNav.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) { tvNavVal.setText(String.valueOf(progress)); }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                Log.d(TAG_VOLUME, " nav onStopTracking");
                int finalVolume = seekBar.getProgress();
                onNavigationVolumeChange(finalVolume);
                valueChangedApk = true;
            }
        });

        //PHONE SLIDER
        seekPhone.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) { tvPhoneVal.setText(String.valueOf(progress)); }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                Log.d(TAG_VOLUME, "onStopTracking");
                int finalVolume = seekBar.getProgress();
                onVoiceCallVolumeChange(finalVolume);
                valueChangedApk = true;
            }
        });

        // MUTE Button
        Button btnMute = view.findViewById(R.id.btnMute);
        btnMute.setOnClickListener(v -> {
            isMuted = !isMuted;

            btnMute.setText(isMuted ? "Unmute Zone" : "Mute Zone");

            int iconResource = isMuted ? R.drawable.ic_mute : R.drawable.ic_unmute;

            btnMute.setCompoundDrawablesWithIntrinsicBounds(iconResource, 0, 0, 0);

        });

        return view;
    }

    public void onNavigationVolumeChange(int volume) {
        Log.d(TAG_VOLUME, "onNav" +volume);
        int systemVol = convertAppToSystemVolume(currentZone, volume, USAGE_ASSISTANCE_NAVIGATION_GUIDANCE);
        syncManager.setVolumeFromApp(currentZone, systemVol, USAGE_ASSISTANCE_NAVIGATION_GUIDANCE);
        audioManager.setParameters("reg30=" +volume);
        audioPreferenceUtil.saveAudioIndexParameter(30, volume);
    }

    public void onVoiceCallVolumeChange(int volume) {
        Log.d(TAG_VOLUME, "onVoice" +volume);
        int systemVol = convertAppToSystemVolume(currentZone, volume, USAGE_VOICE_COMMUNICATION);
        syncManager.setVolumeFromApp(currentZone, systemVol, USAGE_VOICE_COMMUNICATION);
        audioManager.setParameters("reg31=" +volume);
        audioPreferenceUtil.saveAudioIndexParameter(31, volume);
    }

    public void onMediaVolumeChanged(int volume) {
        switch (currentZone) {
            case ZONE_DRIVER:
                try {
                    audioManager.setParameters("reg2=" + volume);
                    audioManager.setParameters("reg7=" + volume);
                    // Notify hardware of zone switch
                    Log.d(TAG_ZONE, " ZONE_DRIVER : setParameters zone1=" + currentZone);
                } catch (Exception e) {
                    Log.d(TAG_ZONE, "ZONE_DRIVER : setParameters zone Failed due to " + e.getMessage());
                    throw new RuntimeException(e);
                }
                break;
            case ZONE_FRONT_PASS:
                try {

                    audioManager.setParameters("reg8=" + volume);
                    // Notify hardware of zone switch
                    Log.d(TAG_ZONE, " ZONE_FRONT_PASS : setParameters zone2=" + currentZone);
                } catch (Exception e) {
                    Log.d(TAG_ZONE, "ZONE_FRONT_PASS : setParameters zone Failed due to " + e.getMessage());
                    throw new RuntimeException(e);
                }
                break;
            case ZONE_REAR_FOUR:
                try {
                    audioManager.setParameters("reg12=" + volume);
                    // Notify hardware of zone switch
                    Log.d(TAG_ZONE, " ZONE_REAR_FOUR : setParameters zone3=" + currentZone);
                } catch (Exception e) {
                    Log.d(TAG_ZONE, "ZONE_REAR_FOUR : setParameters zone Failed due to " + e.getMessage());
                    throw new RuntimeException(e);
                }
                break;
            case ZONE_REAR_THREE:
                try {
                    audioManager.setParameters("reg11=" + volume);
                    // Notify hardware of zone switch
                    Log.d(TAG_ZONE, " ZONE_REAR_THREE : setParameters zone4=" + currentZone);
                } catch (Exception e) {
                    Log.d(TAG_ZONE, "ZONE_REAR_THREE : setParameters zone Failed due to " + e.getMessage());
                    throw new RuntimeException(e);
                }
                break;
            case ZONE_REAR_TWO:
                try {
                    audioManager.setParameters("reg10=" + volume);
                    // Notify hardware of zone switch
                    Log.d(TAG_ZONE, " ZONE_REAR_TWO : setParameters zone5=" + currentZone);
                } catch (Exception e) {
                    Log.d(TAG_ZONE, "ZONE_REAR_TWO : setParameters zone Failed due to " + e.getMessage());
                    throw new RuntimeException(e);
                }
                break;
            case ZONE_REAR_ONE:
                try {
                    audioManager.setParameters("reg9=" + volume);
                    // Notify hardware of zone switch
                    Log.d(TAG_ZONE, " ZONE_REAR_TWO : setParameters zone6=" + currentZone);
                } catch (Exception e) {
                    Log.d(TAG_ZONE, "ZONE_REAR_TWO : setParameters zone Failed due to " + e.getMessage());
                    throw new RuntimeException(e);
                }
                break;
        }
        int systemVol = convertAppToSystemVolume(currentZone, volume, USAGE_MEDIA);
        syncManager.setVolumeFromApp(currentZone, systemVol, USAGE_MEDIA);
        audioPreferenceUtil.saveAudioParameter(currentZone, volume);
    }

    private void loadDefaultValues() {
        if(audioPreferenceUtil.hasAudioParameter(currentZone)) {
            int mediaVolume = audioPreferenceUtil.getAudioParameter(currentZone);
            Log.d(TAG_VOLUME, "hasAudioParameter" +mediaVolume);
            seekMedia.setProgress(mediaVolume);
            tvMediaVal.setText(String.valueOf(mediaVolume));
            onMediaVolumeChanged(mediaVolume);
        } else {
            Log.d(TAG_VOLUME, "else part");
            audioPreferenceUtil.saveAudioParameter(currentZone, 20);
            seekMedia.setProgress(20);
            tvMediaVal.setText(String.valueOf(20));
            onMediaVolumeChanged(20);
        }

        if(audioPreferenceUtil.hasIndexAudioParameter(30)) {
            int navVolume = audioPreferenceUtil.getAudioIndexParameter(30);
            Log.d(TAG_VOLUME, "hasAudioParameter nav" +navVolume);
            seekNav.setProgress(navVolume);
            tvNavVal.setText(String.valueOf(navVolume));
            onNavigationVolumeChange(navVolume);
        } else {
            audioPreferenceUtil.saveAudioParameter(30, 20);
            Log.d(TAG_VOLUME, "hasAudioParameter nav else");
            seekNav.setProgress(20);
            tvNavVal.setText(String.valueOf(20));
            onNavigationVolumeChange(20);
        }

        if(audioPreferenceUtil.hasIndexAudioParameter(31)) {
            int phoneVolume = audioPreferenceUtil.getAudioIndexParameter(31);
            Log.d(TAG_VOLUME, "hasAudioParameter phone" +phoneVolume);
            seekPhone.setProgress(phoneVolume);
            tvPhoneVal.setText(String.valueOf(phoneVolume));
            onVoiceCallVolumeChange(phoneVolume);
        } else {
            audioPreferenceUtil.saveAudioParameter(31, 20);
            Log.d(TAG_VOLUME, "hasAudioParameter phone else");
            seekPhone.setProgress(20);
            tvPhoneVal.setText(String.valueOf(20));
            onVoiceCallVolumeChange(20);
        }
    }

    public void onVolumeChangedFromOS(int updatedZoneId, int newVolume, int groupId) {
        requireActivity().runOnUiThread(() -> {
            Log.d(TAG_VOLUME, "Entered onVolumeChangedFromOS");
            // Only move the slider if the hardware knob turned for the seat we are currently looking at
            int mediaGroupId = syncManager.getGroupIdForUsage(currentZone, android.media.AudioAttributes.USAGE_MEDIA);
            int navGroupId = syncManager.getGroupIdForUsage(currentZone, android.media.AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE);
            int phoneGroupId = syncManager.getGroupIdForUsage(currentZone, android.media.AudioAttributes.USAGE_VOICE_COMMUNICATION);
            if(!valueChangedApk && groupId == mediaGroupId) {
                int osVolume = convertSystemToAppVolume(currentZone, newVolume, USAGE_MEDIA);
                seekMedia.setProgress(osVolume);
                tvMediaVal.setText(String.valueOf(osVolume));
                onMediaVolumeChanged(osVolume);
            } else if (!valueChangedApk && groupId == navGroupId) {
                int osVolume = convertSystemToAppVolume(currentZone, newVolume, USAGE_ASSISTANCE_NAVIGATION_GUIDANCE);
                seekNav.setProgress(osVolume);
                tvNavVal.setText(String.valueOf(osVolume));
                onNavigationVolumeChange(osVolume);
            } else if (!valueChangedApk && groupId == phoneGroupId) {
                int osVolume = convertSystemToAppVolume(currentZone, newVolume, USAGE_ASSISTANCE_NAVIGATION_GUIDANCE);
                seekPhone.setProgress(osVolume);
                tvPhoneVal.setText(String.valueOf(osVolume));
                onVoiceCallVolumeChange(osVolume);
            } else {
                valueChangedApk = false;
            }
        });
    }

    /**
     * Converts the SeekBar (App) volume to the CarAudioManager (System) volume.
     * this is used when the user drags the slider and you need to tell the system.
     */
    public int convertAppToSystemVolume(int currentZone, int settingVolume, int usage) {
        // Calculate the ratio and apply it to the system max
        float ratio = (float) settingVolume / 39;
        int MAX_SYSTEM_VOLUME = syncManager.getMaxVolume(currentZone, usage);
        return Math.round(ratio * MAX_SYSTEM_VOLUME);
    }

    /**
     * Converts the CarAudioManager (System) volume to the SeekBar (App) volume.
     * this is used when reading the current volume from the system to set the slider position.
     */
    public int convertSystemToAppVolume(int currentZone, int systemVolume, int usage) {
        // Calculate the ratio and apply it to the app max
        int MAX_SYSTEM_VOLUME = syncManager.getMaxVolume(currentZone, usage);
        float ratio = (float) systemVolume / MAX_SYSTEM_VOLUME;
        return Math.round(ratio * 39);
    }

}