package com.pasa.audioeffectstestapp;

import static com.pasa.audioeffectstestapp.AudioConstants.TAG_VOLUME;
import static com.pasa.audioeffectstestapp.AudioConstants.TAG_ZONE;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_DRIVER;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_FRONT_PASS;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_REAR_FOUR;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_REAR_ONE;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_REAR_THREE;
import static com.pasa.audioeffectstestapp.AudioConstants.ZONE_REAR_TWO;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class AudioPreferenceUtil {

    private static final String PREF_NAME = "car_audio_prefs";

    private final SharedPreferences prefs;

    public AudioPreferenceUtil(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveAudioParameter(int currentZone, int value) {
        int index = getZoneIndex(currentZone);
        Log.d(TAG_VOLUME, "saveAudioParameter currentZone" +currentZone+ "index "+index+ "value "+value);
        prefs.edit()
                .putInt(String.valueOf(index), value)
                .apply();
    }

    public void saveAudioIndexParameter(int index, int value) {
        Log.d(TAG_VOLUME, "saveAudioIndexParameter currentZone" +index+ "value "+value);
        prefs.edit()
                .putInt(String.valueOf(index), value)
                .apply();
    }

    public int getAudioParameter(int currentZone) {
        int index = getZoneIndex(currentZone);
        Log.d(TAG_VOLUME, "getAudioParameter currentZone" +currentZone+ "index "+index+
                "result of value" +prefs.getInt(String.valueOf(index), -1));
        return prefs.getInt(String.valueOf(index), -1);
    }

    public int getAudioIndexParameter(int index) {
        Log.d(TAG_VOLUME, "getAudioParameter index currentZone" + "index "+index+
                "result of value" +prefs.getInt(String.valueOf(index), -1));
        return prefs.getInt(String.valueOf(index), -1);
    }

    int getZoneIndex(int zone) {
        switch (zone) {
            case ZONE_DRIVER:
                return 7; // Primary Zone
            case ZONE_FRONT_PASS:
                return 8;
            case ZONE_REAR_ONE:
                return 9;
            case ZONE_REAR_TWO:
                return 10;
            case ZONE_REAR_THREE:
                return 11;
            case ZONE_REAR_FOUR:
                return 12;
            default:
                return 7; // Fallback safely to primary zone
        }
    }
    public boolean hasAudioParameter(int currentZone) {
        int index = getZoneIndex(currentZone);
        Log.d(TAG_VOLUME, "hasAudioParameter currentZone" +currentZone+ "index "+index+
                "result of value" +prefs.contains(String.valueOf(index)));
        return prefs.contains(String.valueOf(index));
    }

    public boolean hasIndexAudioParameter(int index) {
        Log.d(TAG_VOLUME, "hasAudioParameter index currentZone" +index+
                "result of value" +prefs.contains(String.valueOf(index)));
        return prefs.contains(String.valueOf(index));
    }

    public void clear(int index) {
        prefs.edit()
                .remove(String.valueOf(index))
                .apply();
    }

    public void clearAll() {
        prefs.edit()
                .clear()
                .apply();
    }

}
