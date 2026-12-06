package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

/** Keeps one editable layout file for each of the two control options. */
public class OvControls {
    public static final int OPTION_SIMPLE = 1;
    public static final int OPTION_CLASSIC = 2;
    private static final String PREF_KEY = "ovControlStyle";

    public static boolean hasChosen() {
        return LauncherPreferences.DEFAULT_PREF.contains(PREF_KEY);
    }

    public static int getOption() {
        return LauncherPreferences.DEFAULT_PREF.getInt(PREF_KEY, OPTION_SIMPLE);
    }

    public static void setOption(int option) {
        LauncherPreferences.DEFAULT_PREF.edit().putInt(PREF_KEY, option).apply();
    }

    /**
     * @param context used to read the bundled layout
     * @param classicSource layout copied the first time option 2 is used
     * @return path of the layout file for the current option
     */
    public static String getLayoutPath(Context context, String classicSource) throws IOException {
        int option = getOption();
        String fileName = "ov_option" + option + "_v3.json";
        File file = new File(Tools.CTRLMAP_PATH, fileName);
        if (!file.exists()) {
            if (option == OPTION_SIMPLE) {
                Tools.copyAssetFile(context, "ov_controls_1.json", Tools.CTRLMAP_PATH, fileName, false);
            } else {
                FileUtils.copyFile(new File(classicSource), file);
            }
        }
        return file.getAbsolutePath();
    }
}
