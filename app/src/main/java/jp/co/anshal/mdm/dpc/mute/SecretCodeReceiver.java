package jp.co.anshal.mdm.dpc.mute;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public class SecretCodeReceiver extends BroadcastReceiver {
    private static final String ACTION_SECRET_CODE = "android.provider.Telephony.SECRET_CODE";
    private static final String ACTION_SECRET_CODE_NEW = "android.telephony.action.SECRET_CODE";
    private static final String CODE_MUTE = "6883";
    private static final String CODE_UNMUTE = "866883";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (!ACTION_SECRET_CODE.equals(action) && !ACTION_SECRET_CODE_NEW.equals(action)) {
            return;
        }
        Uri data = intent.getData();
        String code = data == null ? null : data.getHost();
        if (CODE_MUTE.equals(code)) {
            try {
                context.startActivity(new Intent(context, MuteActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Throwable ignored) {
                Toast.makeText(context, R.string.toast_failed, Toast.LENGTH_SHORT).show();
            }
        } else if (CODE_UNMUTE.equals(code)) {
            boolean hidden = LauncherVisibility.setVisible(context, false);
            Toast.makeText(context, hidden ? R.string.toast_launcher_hidden : R.string.toast_failed, Toast.LENGTH_SHORT).show();
        }
    }
}
