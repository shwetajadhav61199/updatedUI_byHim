package com.pasa.audioeffectstestapp;

import static androidx.core.content.ContextCompat.getSystemService;

import android.health.connect.datatypes.units.Volume;
import android.media.AudioManager;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity implements CarAudioSyncManager.AudioChangeListener {
    private int masterVol = 63;
    private static int currentZone = 0;
    private TextView tvMasterVolume, tvFooter;
    private TabLayout zoneTabLayout;
    private SidebarAdapter sidebarAdapter;

    private CarAudioSyncManager syncManager;

    private AudioPreferenceUtil audioPreferenceUtil;

    private AudioManager audioManager;

    private final List<Feature> driverFeatures = Arrays.asList(
            new Feature(R.drawable.ic_zone_music, "Volume", "Media / Nav / Phone + Mute"),
            new Feature(R.drawable.ic_balance, "Balance & Fade", "Front / Rear & Left / Right"),
            new Feature(R.drawable.ic_speedometer, "Speed Volume", "SVC"),
            new Feature(R.drawable.ic_eq, "Equalizer", "10-Band"),
            new Feature(R.drawable.ic_surround, "Output Mode", "Stereo / Dolby"),
            new Feature(R.drawable.ic_expand, "DJX", "Sound Expansion")
    );

    private final List<Feature> zoneFeatures = Arrays.asList(
            new Feature(R.drawable.ic_zone_music, "Volume", "Media + Mute"),
            new Feature(R.drawable.ic_balance, "Balance & Fade", "Front / Rear & Left / Right")
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvMasterVolume = findViewById(R.id.tvMasterVolume);
        tvFooter = findViewById(R.id.tvFooter);
        zoneTabLayout = findViewById(R.id.zoneTabLayout);
        syncManager = new CarAudioSyncManager();
        syncManager.init(this, this);
        audioPreferenceUtil = new AudioPreferenceUtil(this);
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        setupMasterVolume();
        setupSidebar();
        setupTabs();
    }

    public CarAudioSyncManager getAudioSyncManager() {
        return syncManager;
    }

    public AudioPreferenceUtil getAudioPreferenceUtil() {
        return audioPreferenceUtil;
    }

    public AudioManager getAudioManager() {
        return  audioManager;
    }

    @Override
    public void onVolumeChangedFromOS(int updatedZoneId, int newVolume, int groupId) {
        androidx.fragment.app.Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.contentContainer);
        if(currentFragment instanceof VolumeFragment) {
            VolumeFragment volumeFragment = (VolumeFragment) currentFragment;
            volumeFragment.onVolumeChangedFromOS(updatedZoneId, newVolume, groupId);
        }
    }

    private void setupMasterVolume() {
        ImageButton btnMasterMinus = findViewById(R.id.btnMasterMinus);
        ImageButton btnMasterPlus = findViewById(R.id.btnMasterPlus);
        tvMasterVolume.setText(String.valueOf(masterVol));

        btnMasterMinus.setOnClickListener(v -> {
            masterVol = Math.max(0, masterVol - 1);
            tvMasterVolume.setText(String.valueOf(masterVol));
        });

        btnMasterPlus.setOnClickListener(v -> {
            masterVol = Math.min(100, masterVol + 1);
            tvMasterVolume.setText(String.valueOf(masterVol));
        });
    }

    private void setupSidebar() {
        RecyclerView sidebarRecyclerView = findViewById(R.id.sidebarRecyclerView);
        sidebarRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        sidebarAdapter = new SidebarAdapter(driverFeatures, (position, feature) -> {
            switchContentForFeature(feature.name);
        });
        sidebarRecyclerView.setAdapter(sidebarAdapter);
    }

    private void setupTabs() {
        String[] zones = {"Zone 1\nDriver", "Zone 2\nFront Passenger", "Zone 3\nRear One",
                "Zone 4\nRear Two", "Zone 5\nRear Three", "Zone 6\nRear Four"};

        for (String zone : zones) {
            zoneTabLayout.addTab(zoneTabLayout.newTab().setText(zone));
        }

        zoneTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentZone = tab.getPosition();
                updateZoneUI();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        updateZoneUI();
    }

    private void updateZoneUI() {
        if (currentZone == 0) {
            tvFooter.setText("Driver only: SVC / Equalizer / Output Mode / DJX — Zones-on-top build v4");
            sidebarAdapter.updateFeatures(driverFeatures);
        } else {
            tvFooter.setText("Zone " + (currentZone + 1) + " — Volume & Balance — Zones-on-top build v4");
            sidebarAdapter.updateFeatures(zoneFeatures);
        }
        switchContentForFeature("Volume");
    }
    private void switchContentForFeature(String featureName) {
        Fragment fragment;
        switch (featureName) {
            case "Balance & Fade": fragment = BalanceFadeFragment.newInstance(); break;
            case "Speed Volume": fragment = SVCFragment.newInstance(); break;
            case "Equalizer": fragment = EqualizerFragment.newInstance(); break;
            case "Output Mode": fragment = OutputModeFragment.newInstance(); break;
            case "DJX": fragment = DJXFragment.newInstance(); break;
            case "Volume":
            default: fragment = VolumeFragment.newInstance(currentZone); break;
        }

        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.contentContainer, fragment)
                .commit();
    }
}
