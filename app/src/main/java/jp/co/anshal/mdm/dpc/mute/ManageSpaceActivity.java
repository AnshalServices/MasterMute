package jp.co.anshal.mdm.dpc.mute;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

public class ManageSpaceActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean shown = LauncherVisibility.setVisible(this, true);
        Toast.makeText(this, shown ? R.string.toast_launcher_shown : R.string.toast_failed, Toast.LENGTH_SHORT).show();
        finish();
    }
}
