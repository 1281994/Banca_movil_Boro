@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package it.ioon.bancamovilboro.notifications.sound

import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.Foundation.NSURL

actual object NotificationSoundPlayer {
    actual fun init() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
    }

    actual fun playMp3(bytes: ByteArray) {
        if (!NotificationSoundCache.ensureCached(bytes)) return
        val path = NotificationSoundCache.cachedSoundPath() ?: return
        val url = NSURL.fileURLWithPath(path) ?: return
        val player = AVAudioPlayer(contentsOfURL = url, error = null) ?: return
        player.prepareToPlay()
        player.play()
    }
}
