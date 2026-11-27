package jp.co.anshal.mdm.dpc.mute;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

final class LauncherVisibility {
    private static final String ALIAS_NAME = LauncherAlias.class.getName();

    private LauncherVisibility() {
    }

    static boolean setVisible(Context context, boolean visible) {
        try {
            ComponentName alias = new ComponentName(context.getPackageName(), ALIAS_NAME);
            context.getPackageManager().setComponentEnabledSetting(alias, visible ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
