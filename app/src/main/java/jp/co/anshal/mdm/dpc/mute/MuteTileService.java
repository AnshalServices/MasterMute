package jp.co.anshal.mdm.dpc.mute;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class MuteTileService extends TileService {
    @Override
    public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile != null && MasterMute.hasLastKnownMuted()) {
            applyState(tile, MasterMute.getLastKnownMuted());
            tile.updateTile();
        }
        refreshTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!MasterMute.canToggle(this)) {
            openMuteActivity();
            return;
        }
        if (MasterMute.hasLastKnownMuted()) {
            updateTile(!MasterMute.getLastKnownMuted());
        }
        MasterMute.toggle(this, true, (muted, available) -> {
            if (available) {
                updateTile(muted);
            }
        });
    }

    private void refreshTile() {
        MasterMute.queryMuted(this, (muted, available) -> {
            Tile tile = getQsTile();
            if (tile == null) {
                return;
            }
            if (!available) {
                if (MasterMute.hasLastKnownMuted()) {
                    applyState(tile, MasterMute.getLastKnownMuted());
                } else {
                    tile.setState(Tile.STATE_INACTIVE);
                    tile.setIcon(Icon.createWithResource(this, R.drawable.ic_tile_unmuted));
                }
            } else {
                applyState(tile, muted);
            }
            tile.updateTile();
        });
    }

    private void updateTile(boolean muted) {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        applyState(tile, muted);
        tile.updateTile();
    }

    private void applyState(Tile tile, boolean muted) {
        tile.setState(muted ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setIcon(Icon.createWithResource(this, muted ? R.drawable.ic_tile_muted : R.drawable.ic_tile_unmuted));
        tile.setLabel(getString(R.string.activity_label));
    }

    private void openMuteActivity() {
        Intent intent = new Intent(this, MuteActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            startActivityAndCollapse(pendingIntent);
        } else {
            startActivityAndCollapse(intent);
        }
    }
}
