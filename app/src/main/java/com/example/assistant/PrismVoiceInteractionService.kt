package com.example.assistant

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import android.service.voice.VoiceInteractionService
import com.example.MainActivity

class PrismVoiceInteractionService : VoiceInteractionService()

class PrismVoiceInteractionSessionService : VoiceInteractionSessionService() {
    override fun onNewSession(args: Bundle?): VoiceInteractionSession {
        return PrismVoiceSession(this)
    }
}

private class PrismVoiceSession(private val sessionContext: Context) : VoiceInteractionSession(sessionContext) {
    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        val launchIntent = Intent(sessionContext, MainActivity::class.java).apply {
            action = Intent.ACTION_ASSIST
            putExtra(MainActivity.EXTRA_OPEN_VOICE_ASSISTANT, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        runCatching {
            sessionContext.startActivity(launchIntent)
        }
        hide()
    }
}
