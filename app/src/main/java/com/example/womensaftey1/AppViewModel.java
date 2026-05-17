package com.example.womensaftey1;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import android.content.SharedPreferences;
import android.content.Context;

public class AppViewModel extends AndroidViewModel {
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isVoiceMonitoringActive = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLocationTrackingActive = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isEmergencyModeActive = new MutableLiveData<>();
    
    private static final String PREFS_NAME = "AppState";
    private static final String KEY_VOICE_MONITORING = "voice_monitoring";
    private static final String KEY_LOCATION_TRACKING = "location_tracking";
    private static final String KEY_EMERGENCY_MODE = "emergency_mode";
    
    private final SharedPreferences prefs;

    public AppViewModel(Application application) {
        super(application);
        prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadPersistedState();
    }

    private void loadPersistedState() {
        isVoiceMonitoringActive.setValue(prefs.getBoolean(KEY_VOICE_MONITORING, false));
        isLocationTrackingActive.setValue(prefs.getBoolean(KEY_LOCATION_TRACKING, false));
        isEmergencyModeActive.setValue(prefs.getBoolean(KEY_EMERGENCY_MODE, false));
    }

    private void persistState() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_VOICE_MONITORING, isVoiceMonitoringActive.getValue() != null ? 
            isVoiceMonitoringActive.getValue() : false);
        editor.putBoolean(KEY_LOCATION_TRACKING, isLocationTrackingActive.getValue() != null ? 
            isLocationTrackingActive.getValue() : false);
        editor.putBoolean(KEY_EMERGENCY_MODE, isEmergencyModeActive.getValue() != null ? 
            isEmergencyModeActive.getValue() : false);
        editor.apply();
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public LiveData<Boolean> getVoiceMonitoringStatus() {
        return isVoiceMonitoringActive;
    }

    public LiveData<Boolean> getLocationTrackingStatus() {
        return isLocationTrackingActive;
    }

    public LiveData<Boolean> getEmergencyModeStatus() {
        return isEmergencyModeActive;
    }

    public void setError(String error) {
        errorLiveData.postValue(error);
    }

    public void setVoiceMonitoringStatus(boolean isActive) {
        isVoiceMonitoringActive.postValue(isActive);
        persistState();
    }

    public void setLocationTrackingStatus(boolean isActive) {
        isLocationTrackingActive.postValue(isActive);
        persistState();
    }

    public void setEmergencyModeStatus(boolean isActive) {
        isEmergencyModeActive.postValue(isActive);
        persistState();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        persistState();
    }
} 