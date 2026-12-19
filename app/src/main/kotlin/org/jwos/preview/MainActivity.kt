package org.jwos.preview

import android.app.Activity
import android.app.AlertDialog
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.view.MotionEvent
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.concurrent.thread
import jwos.DailyTextService

class MainActivity : Activity() {
    private val prefs by lazy { getPreferences(0) }
    private val jw = "org.jw.jwlibrary.mobile"
    private val pt = Locale.forLanguageTag("pt-BR")
    private val dayFormat = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", pt)
    private lateinit var home: HomeView
    private var today: LocalDate? = null
    private var reading: DailyTextService.Leitura? = null
    private var request = 0
    private var dialog: AlertDialog? = null
    private var downY = 0f
    private val language get() = prefs.getString("idioma", "T") ?: "T"
    private val languages by lazy { LanguageCatalog(resources.openRawResource(R.raw.idiomas)) }
    private val meeting by lazy { MeetingMode(this) }
    private val notifications by lazy { getSystemService(NotificationManager::class.java)!! }
    private var hideStatusBar = false
    private val modeChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = updateMeeting()
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED).apply {
            if (Build.VERSION.SDK_INT >= 30) {
                addAction(NotificationManager.ACTION_AUTOMATIC_ZEN_RULE_STATUS_CHANGED)
            }
        }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(modeChanges, filter, RECEIVER_NOT_EXPORTED)
        else registerReceiver(modeChanges, filter)
    }

    override fun onStop() {
        unregisterReceiver(modeChanges)
        super.onStop()
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        home = HomeView(this)
        setContentView(home)
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        if (Build.VERSION.SDK_INT >= 30) {
            window.insetsController?.setSystemBarsAppearance(0,
                android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS)
        }
    }

    private val tick = object : Runnable {
        override fun run() {
            val day = LocalDate.now()
            if (day != today) {
                today = day
                home.showDate(day.format(dayFormat).replaceFirstChar { it.titlecase(pt) })
                load(language)
            }
            updateMeeting()
            home.postDelayed(this, 15000)
        }
    }

    override fun onResume() {
        super.onResume()
        tick.run()
    }

    override fun onPause() {
        home.removeCallbacks(tick)
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        dialog?.dismiss()
        home.scroll.scrollTo(0, 0)
        updateMeeting()
    }

    private fun load(code: String) {
        val id = ++request
        val day = LocalDate.now()
        val key = "$day/$code"
        if (prefs.getString("key", null) == key) {
            showReading(DailyTextService.Leitura(day, "", prefs.getString("verse", "")!!,
                prefs.getString("body", "")!!, DailyTextService(code).link(day)))
            return
        }
        if (reading?.dia != day) {
            reading = null
            home.showVerse("Carregando a leitura…")
        }
        thread {
            val result = runCatching { DailyTextService(code).hoje() }
            runOnUiThread {
                if (isDestroyed || id != request || day != LocalDate.now()) return@runOnUiThread
                result.onSuccess {
                    prefs.edit().putString("key", key).putString("idioma", code)
                        .putString("verse", it.versiculo).putString("body", it.comentario).apply()
                    showReading(it)
                }.onFailure {
                    if (reading == null) home.showVerse("Toque para tentar novamente")
                    toast(getString(R.string.language_failed, languages.find(code)?.label ?: code))
                }
            }
        }
    }

    private fun showReading(item: DailyTextService.Leitura) {
        reading = item
        home.showVerse(item.versiculo)
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    private fun show(builder: AlertDialog.Builder) {
        dialog?.dismiss()
        dialog = builder.show()
        if (hideStatusBar) dialog?.window?.applyStatusBar(true)
    }

    fun comment() {
        val item = reading ?: return load(language)
        show(AlertDialog.Builder(this).setTitle("Texto diário")
            .setMessage("${item.versiculo}\n\n${item.comentario}")
            .setPositiveButton("Abrir no JW Library") { _, _ -> openDaily() }
            .setNegativeButton("Fechar", null))
    }

    private fun launch(intent: Intent?) {
        if (intent == null || runCatching { startActivity(intent) }.isFailure)
            toast("Não foi possível abrir o aplicativo.")
    }

    fun openLibrary() {
        val intent = packageManager.getLaunchIntentForPackage(jw)
            ?: return toast("JW Library não encontrado.")
        launch(intent)
        toast("No JW Library, toque em Início.")
    }
    private fun libraryLink(url: String) =
        launch(Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(jw))
    fun openDaily() = libraryLink(DailyTextService(language).link(LocalDate.now()))
    fun openBible() = libraryLink(LibraryLinks.BIBLE)
    fun openMeetings() = libraryLink(LibraryLinks.meetings(LocalDate.now()))

    private fun updateMeeting() {
        val state = if (Build.VERSION.SDK_INT >= 35) runCatching { meeting.status() }.getOrNull() else null
        home.showMode(state)

        val filter = notifications.currentInterruptionFilter
        val hidden = state?.active == true || filter == NotificationManager.INTERRUPTION_FILTER_PRIORITY ||
            filter == NotificationManager.INTERRUPTION_FILTER_ALARMS ||
            filter == NotificationManager.INTERRUPTION_FILTER_NONE
        if (hidden != hideStatusBar) {
            hideStatusBar = hidden
            window.applyStatusBar(hidden)
            dialog?.takeIf { it.isShowing }?.window?.applyStatusBar(hidden)
        }
    }

    @Suppress("DEPRECATION")
    private fun Window.applyStatusBar(hidden: Boolean) {
        if (Build.VERSION.SDK_INT >= 30) {
            val bars = insetsController ?: return
            if (hidden) {
                bars.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                bars.hide(WindowInsets.Type.statusBars())
            } else {
                bars.show(WindowInsets.Type.statusBars())
                if (Build.VERSION.SDK_INT >= 31) {
                    bars.systemBarsBehavior = WindowInsetsController.BEHAVIOR_DEFAULT
                }
            }
        } else {
            val flag = WindowManager.LayoutParams.FLAG_FULLSCREEN
            if (hidden) addFlags(flag) else clearFlags(flag)
        }
    }

    private fun changeMeeting(minutes: Int) {
        if (Build.VERSION.SDK_INT < 35) return
        runCatching {
            if (minutes == 0) meeting.stop() else meeting.start(minutes)
        }.onFailure { toast("Não foi possível alterar o modo. Confira as permissões do Android.") }
        home.postDelayed({ updateMeeting() }, 400)
    }

    fun meetingMode() {
        if (Build.VERSION.SDK_INT < 35) return launch(Intent("android.settings.ZEN_MODE_SETTINGS"))
        if (!meeting.permitted) {
            show(AlertDialog.Builder(this).setTitle("Modo Reunião")
                .setMessage("Autorize o JW OS a usar o Não perturbe. Depois, volte aqui e escolha a duração. O Android mantém as exceções da regra, como alarmes e contatos prioritários.")
                .setPositiveButton("Abrir ajustes") { _, _ ->
                    launch(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                }.setNegativeButton("Cancelar", null))
        } else if (runCatching { meeting.active() }.getOrDefault(false)) {
            changeMeeting(0)
        } else {
            val times = intArrayOf(30, 60, 105, 120)
            show(AlertDialog.Builder(this).setTitle("Duração da reunião")
                .setItems(arrayOf("30 minutos", "1 hora", "1 hora e 45 minutos", "2 horas")) { _, i ->
                    changeMeeting(times[i])
                }.setNegativeButton("Cancelar", null))
        }
    }

    fun settings() {
        val selected = languages.find(language)?.label ?: language
        val options = arrayOf(getString(R.string.language_setting, selected), "Escolher tela inicial", "Configurações do Android")
        show(AlertDialog.Builder(this).setTitle("Ajustes do JW OS").setItems(options) { _, index ->
            when (index) {
                0 -> languageDialog()
                1 -> launch(Intent(Settings.ACTION_HOME_SETTINGS))
                2 -> launch(Intent(Settings.ACTION_SETTINGS))
            }
        }.setNegativeButton("Fechar", null))
    }

    private fun languageDialog() {
        val picker = languagePicker(languages, language) { selected ->
            dialog?.dismiss()
            if (selected.code != language) toast(getString(R.string.language_loading, selected.label))
            load(selected.code)
        }
        show(AlertDialog.Builder(this).setTitle(R.string.language_title)
            .setView(picker).setNegativeButton(R.string.language_cancel, null))
        @Suppress("DEPRECATION")
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> downY = event.y
            MotionEvent.ACTION_UP -> if (downY - event.y > dp(75) &&
                !home.scroll.canScrollVertically(-1) && !home.scroll.canScrollVertically(1)) {
                val cancel = MotionEvent.obtain(event)
                cancel.action = MotionEvent.ACTION_CANCEL
                super.dispatchTouchEvent(cancel)
                cancel.recycle()
                drawer()
                return true
            }
        }
        return super.dispatchTouchEvent(event)
    }

    fun drawer() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        thread {
            val apps = packageManager.queryIntentActivities(intent, 0)
                .filter { it.activityInfo.packageName != packageName }
                .map { it.loadLabel(packageManager).toString() to it.activityInfo }
                .sortedBy { it.first.lowercase(pt) }
            runOnUiThread {
                if (isFinishing || isDestroyed || !hasWindowFocus()) return@runOnUiThread
                show(AlertDialog.Builder(this).setTitle("Aplicativos")
                    .setItems(apps.map { it.first }.toTypedArray()) { _, pos ->
                        val info = apps[pos].second
                        launch(Intent.makeMainActivity(android.content.ComponentName(info.packageName, info.name)))
                    }.setNegativeButton("Fechar", null))
            }
        }
    }
}
