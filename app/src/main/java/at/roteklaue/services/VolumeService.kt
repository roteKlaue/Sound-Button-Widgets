package at.roteklaue.services

import android.graphics.drawable.Icon
import android.media.AudioManager
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import at.roteklaue.R

class VolumeService: TileService() {
    // @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()

        /*val intent = Intent(this, MainActivity::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            startActivityAndCollapse(intent)
        }*/

        val audio = getSystemService(AUDIO_SERVICE) as AudioManager
        audio.adjustVolume(AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
    }

    override fun onStartListening() {
        super.onStartListening()

        qsTile?.apply {
            label = getString(R.string.volume)
            state = Tile.STATE_INACTIVE
            icon = Icon.createWithResource(baseContext, R.drawable.volume_up_24dp)
            updateTile()
        }
    }
}
