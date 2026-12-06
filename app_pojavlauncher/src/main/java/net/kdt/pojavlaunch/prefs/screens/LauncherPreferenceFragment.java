package net.kdt.pojavlaunch.prefs.screens;


import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import net.kdt.pojavlaunch.LauncherActivity;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

/**
 * Preference for the main screen, any sub-screen should inherit this class for consistent behavior,
 * overriding only onCreatePreferences
 */
public class LauncherPreferenceFragment extends PreferenceFragmentCompat implements SharedPreferences.OnSharedPreferenceChangeListener {

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        view.setBackgroundColor(getResources().getColor(R.color.background_app));
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onCreatePreferences(Bundle b, String str) {
        addPreferencesFromResource(R.xml.pref_main);
        setupNotificationRequestPreference();
        setupOptimizePreference();
    }

    private void setupOptimizePreference() {
        Preference optimize = findPreference("ov_optimize");
        if(optimize == null) return;
        optimize.setOnPreferenceClickListener(preference -> {
            android.content.Context ctx = requireContext();
            android.app.ActivityManager.MemoryInfo info = new android.app.ActivityManager.MemoryInfo();
            ((android.app.ActivityManager) ctx.getSystemService(android.content.Context.ACTIVITY_SERVICE)).getMemoryInfo(info);
            int totalMb = (int) (info.totalMem / (1024 * 1024));
            int alloc = Math.min(totalMb * 4 / 10, 4096);
            alloc = Math.min(alloc, Math.max(1024, totalMb - 1536));
            alloc = Math.max(1024, alloc / 256 * 256);
            int res = totalMb < 4096 ? 60 : (totalMb < 6144 ? 75 : 100);
            final int fAlloc = alloc, fRes = res;
            new androidx.appcompat.app.AlertDialog.Builder(ctx)
                    .setTitle(R.string.ov_optimize_title)
                    .setMessage(getString(R.string.ov_optimize_confirm, totalMb, fAlloc, fRes))
                    .setPositiveButton(R.string.ov_optimize_apply, (d, w) -> {
                        LauncherPreferences.DEFAULT_PREF.edit()
                                .putInt("allocation", fAlloc)
                                .putInt("resolutionRatio", fRes)
                                .putBoolean("sustainedPerformance", true)
                                .putBoolean("bigCoreAffinity", true)
                                .apply();
                        LauncherPreferences.loadPreferences(ctx);
                        android.widget.Toast.makeText(ctx, R.string.ov_optimize_done, android.widget.Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            return true;
        });
    }

    private void setupNotificationRequestPreference() {
        Preference mRequestNotificationPermissionPreference = requirePreference("notification_permission_request");
        Preference mMicrophonePermissionPreference = requirePreference("microphone_permission_request");
        Activity activity = getActivity();
        if(activity instanceof LauncherActivity) {
            LauncherActivity launcherActivity = (LauncherActivity)activity;
            mRequestNotificationPermissionPreference.setVisible(!launcherActivity.checkForNotificationPermission());
            mRequestNotificationPermissionPreference.setOnPreferenceClickListener(preference -> {
                launcherActivity.askForNotificationPermission(()->mRequestNotificationPermissionPreference.setVisible(false));
                return true;
            });
            mMicrophonePermissionPreference.setVisible(!launcherActivity.checkForMicrophonePermission());
            mMicrophonePermissionPreference.setOnPreferenceClickListener(preference -> {
                launcherActivity.askForMicrophonePermission(()->mMicrophonePermissionPreference.setVisible(false));
                return true;
            });
        }else{
            mRequestNotificationPermissionPreference.setVisible(false);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences sharedPreferences = getPreferenceManager().getSharedPreferences();
        if(sharedPreferences != null) sharedPreferences.registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onPause() {
        SharedPreferences sharedPreferences = getPreferenceManager().getSharedPreferences();
        if(sharedPreferences != null) sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
        super.onPause();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences p, String s) {
        LauncherPreferences.loadPreferences(getContext());
    }

    protected Preference requirePreference(CharSequence key) {
        Preference preference = findPreference(key);
        if(preference != null) return preference;
        throw new IllegalStateException("Preference "+key+" is null");
    }
    @SuppressWarnings("unchecked")
    protected <T extends Preference> T requirePreference(CharSequence key, Class<T> preferenceClass) {
        Preference preference = requirePreference(key);
        if(preferenceClass.isInstance(preference)) return (T)preference;
        throw new IllegalStateException("Preference "+key+" is not an instance of "+preferenceClass.getSimpleName());
    }
}
