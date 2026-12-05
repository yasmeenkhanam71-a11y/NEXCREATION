package com.example

import com.example.service.MasterDeviceMode
import com.example.service.NexarvisCommandEngine
import com.example.service.NexarvisCommandParser
import com.example.service.NexarvisIntent
import com.example.service.NexarvisPluginCategory
import com.example.service.NexarvisPluginUriBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NexarvisCommandEngineTest {

    @Test
    fun wakePhraseStripping_handlesJarvisAndNexarvisPrefixes() {
        assertEquals("status report", NexarvisCommandParser.stripWakePhrase("Hey Nexarvis, status report"))
        assertEquals("flashlight on", NexarvisCommandParser.stripWakePhrase("Jarvis: flashlight on"))
        assertEquals("open flashcards", NexarvisCommandParser.stripWakePhrase("OK NEXARVIS open flashcards"))
    }

    @Test
    fun tacticalProtocols_parseAllJarvisModesAccurately() {
        val overdrive = NexarvisCommandParser.parse("Hey Nexarvis engage protocol overdrive")
        assertTrue(overdrive is NexarvisIntent.ApplyProtocol)
        assertEquals(MasterDeviceMode.TURBO_GAMING, (overdrive as NexarvisIntent.ApplyProtocol).mode)

        val stealth = NexarvisCommandParser.parse("Activate stealth mode")
        assertEquals(MasterDeviceMode.MEETING_FOCUS, (stealth as NexarvisIntent.ApplyProtocol).mode)

        val lockdown = NexarvisCommandParser.parse("Protocol lockdown")
        assertEquals(MasterDeviceMode.NIGHT_LOCKDOWN, (lockdown as NexarvisIntent.ApplyProtocol).mode)

        val eco = NexarvisCommandParser.parse("Switch to eco mode")
        assertEquals(MasterDeviceMode.SUPER_BATTERY_SAVER, (eco as NexarvisIntent.ApplyProtocol).mode)

        val sos = NexarvisCommandParser.parse("Red alert emergency SOS")
        assertEquals(MasterDeviceMode.EMERGENCY_SOS, (sos as NexarvisIntent.ApplyProtocol).mode)

        val standby = NexarvisCommandParser.parse("Stand down")
        assertEquals(MasterDeviceMode.NORMAL, (standby as NexarvisIntent.ApplyProtocol).mode)
    }

    @Test
    fun hardwareAndAudioCommands_parseTorchStrobeVolumeRamAndWakeLock() {
        assertEquals(NexarvisIntent.SetFlashlight(true), NexarvisCommandParser.parse("Turn flashlight on"))
        assertEquals(NexarvisIntent.SetFlashlight(false), NexarvisCommandParser.parse("Torch off"))
        assertEquals(NexarvisIntent.ToggleFlashlight, NexarvisCommandParser.parse("Flashlight"))
        assertEquals(NexarvisIntent.SetStrobe(true), NexarvisCommandParser.parse("Engage strobe"))
        assertEquals(NexarvisIntent.SetStrobe(false), NexarvisCommandParser.parse("Stop strobe"))

        assertEquals(NexarvisIntent.SetVolumePercent(75), NexarvisCommandParser.parse("Set volume to 75%"))
        assertEquals(NexarvisIntent.MuteAudio, NexarvisCommandParser.parse("Mute audio"))
        assertEquals(NexarvisIntent.MaxAudio, NexarvisCommandParser.parse("Max volume"))
        assertEquals(NexarvisIntent.AdjustVolume(20), NexarvisCommandParser.parse("Volume up"))
        assertEquals(NexarvisIntent.OptimizeMemory, NexarvisCommandParser.parse("Optimize RAM now"))
        assertEquals(NexarvisIntent.SetWakeLock(true), NexarvisCommandParser.parse("Keep screen awake"))
    }

    @Test
    fun timersAlarmsModulesWorkflowsAndMath_parseCleanly() {
        val timer = NexarvisCommandParser.parse("Set a timer for 5 minutes") as NexarvisIntent.SetTimer
        assertEquals(300, timer.durationSeconds)

        val alarm = NexarvisCommandParser.parse("Set alarm for 7:30 pm") as NexarvisIntent.SetAlarm
        assertEquals(19, alarm.hour24)
        assertEquals(30, alarm.minute)

        val flashcards = NexarvisCommandParser.parse("Open flashcards") as NexarvisIntent.OpenModule
        assertEquals("flashcards", flashcards.route)

        val vision = NexarvisCommandParser.parse("Open camera vision") as NexarvisIntent.OpenModule
        assertEquals("camera_vision", vision.route)

        val wf = NexarvisCommandParser.parse("Run workflow morning briefing") as NexarvisIntent.RunWorkflow
        assertEquals("morning briefing", wf.query)

        val calc = NexarvisCommandParser.parse("Calculate 256 * 18 + sqrt(144)") as NexarvisIntent.CalculateExpression
        val evaluated = NexarvisCommandParser.evaluateMathExpression(calc.expression)
        assertNotNull(evaluated)
        assertEquals(4620.0, evaluated!!, 1e-6)
        assertNull(NexarvisCommandParser.evaluateMathExpression("10 / 0"))
    }

    @Test
    fun backgroundDaemonAndPluginManagement_parseAccurately() {
        assertEquals(NexarvisIntent.SetBackgroundDaemon(true), NexarvisCommandParser.parse("Enable background mode"))
        assertEquals(NexarvisIntent.SetBackgroundDaemon(false), NexarvisCommandParser.parse("Stop background service"))
        assertEquals(NexarvisIntent.ListPlugins, NexarvisCommandParser.parse("List plugins"))
        assertEquals(NexarvisIntent.TogglePlugin("whatsapp", true), NexarvisCommandParser.parse("Enable plugin whatsapp"))
        assertEquals(NexarvisIntent.TogglePlugin("instagram", false), NexarvisCommandParser.parse("Disable plugin instagram"))
    }

    @Test
    fun universalAppAndPhonePlugins_parseWhatsAppCallSmsMapsYoutubeSpotifyEmail() {
        val waOpen = NexarvisCommandParser.parse("Open WhatsApp") as NexarvisIntent.ExecutePlugin
        assertEquals("whatsapp", waOpen.pluginId)
        assertEquals("launch", waOpen.actionId)

        val waMsg = NexarvisCommandParser.parse("WhatsApp +15551234567 On my way") as NexarvisIntent.ExecutePlugin
        assertEquals("whatsapp", waMsg.pluginId)
        assertEquals("send_message", waMsg.actionId)
        assertEquals("+15551234567", waMsg.params["phone"])
        assertEquals("On my way", waMsg.params["message"])

        val dial = NexarvisCommandParser.parse("Call +15551234567") as NexarvisIntent.ExecutePlugin
        assertEquals("phone_dialer", dial.pluginId)
        assertEquals("dial_number", dial.actionId)
        assertEquals("+15551234567", dial.params["phone"])

        val sms = NexarvisCommandParser.parse("SMS +15551234567 Meeting starts now") as NexarvisIntent.ExecutePlugin
        assertEquals("sms_messages", sms.pluginId)
        assertEquals("send_sms", sms.actionId)
        assertEquals("+15551234567", sms.params["phone"])
        assertEquals("Meeting starts now", sms.params["message"])

        val tg = NexarvisCommandParser.parse("Telegram @nexora_hq") as NexarvisIntent.ExecutePlugin
        assertEquals("telegram", tg.pluginId)
        assertEquals("open_handle", tg.actionId)
        assertEquals("nexora_hq", tg.params["username"])

        val yt = NexarvisCommandParser.parse("YouTube quantum physics") as NexarvisIntent.ExecutePlugin
        assertEquals("youtube", yt.pluginId)
        assertEquals("search_video", yt.actionId)
        assertEquals("quantum physics", yt.params["query"])

        val sp = NexarvisCommandParser.parse("Spotify focus lofi") as NexarvisIntent.ExecutePlugin
        assertEquals("spotify", sp.pluginId)
        assertEquals("play_music", sp.actionId)
        assertEquals("focus lofi", sp.params["query"])

        val nav = NexarvisCommandParser.parse("Navigate to Airport Terminal 2") as NexarvisIntent.ExecutePlugin
        assertEquals("google_maps", nav.pluginId)
        assertEquals("navigate", nav.actionId)
        assertEquals("Airport Terminal 2", nav.params["destination"])

        val email = NexarvisCommandParser.parse("Email ops@nexora.ai about Weekly status") as NexarvisIntent.ExecutePlugin
        assertEquals("gmail", email.pluginId)
        assertEquals("compose_email", email.actionId)
        assertEquals("ops@nexora.ai", email.params["to"])
        assertEquals("Weekly status", email.params["subject"])
    }

    @Test
    fun pluginUriBuilder_constructsValidUrisAndInfersCategories() {
        assertEquals(
            "https://api.whatsapp.com/send?phone=15551234567&text=Hello+world",
            NexarvisPluginUriBuilder.buildWhatsAppUri("+1 555-123-4567", "Hello world")
        )
        assertEquals("smsto:+15551234567", NexarvisPluginUriBuilder.buildSmsUri("+1 (555) 123-4567"))
        assertEquals("tel:+15551234567", NexarvisPluginUriBuilder.buildDialUri("+1 555-123-4567"))
        assertEquals("https://t.me/nexora_ai", NexarvisPluginUriBuilder.buildTelegramHandleUri("@nexora_ai"))
        assertEquals("https://openai.com", NexarvisPluginUriBuilder.buildWebUri("openai.com"))
        assertTrue(NexarvisPluginUriBuilder.buildWebUri("kotlin compose").startsWith("https://www.google.com/search?q="))
        assertEquals(
            NexarvisPluginCategory.COMMUNICATION,
            NexarvisPluginUriBuilder.inferInstalledAppCategory("com.whatsapp", "WhatsApp")
        )
        assertEquals(
            NexarvisPluginCategory.MEDIA,
            NexarvisPluginUriBuilder.inferInstalledAppCategory("com.spotify.music", "Spotify")
        )
        assertEquals(
            NexarvisPluginCategory.NAVIGATION,
            NexarvisPluginUriBuilder.inferInstalledAppCategory("com.google.android.apps.maps", "Maps")
        )
    }

    @Test
    fun generalQuestions_routeToAiIntelligence_andFormattingHelpersWork() {
        val intel = NexarvisCommandParser.parse("Hey Nexarvis, explain orbital mechanics briefly")
        assertTrue(intel is NexarvisIntent.AiIntelligenceQuery)
        assertEquals("explain orbital mechanics briefly", (intel as NexarvisIntent.AiIntelligenceQuery).query)

        assertEquals("5 min", NexarvisCommandEngine.formatDuration(300))
        assertEquals("1h 05m 02s", NexarvisCommandEngine.formatDuration(3902))
        assertEquals("OVERDRIVE", NexarvisCommandEngine.protocolCallsign(MasterDeviceMode.TURBO_GAMING))
    }
}
