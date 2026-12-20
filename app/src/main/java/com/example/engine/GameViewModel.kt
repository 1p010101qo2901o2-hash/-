package com.example.engine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.data.LevelProgress
import com.example.hardware.BlowingDetector
import com.example.hardware.DeviceSensorManager
import com.example.hardware.SensorManagerProvider
import com.example.hardware.HapticFeedbackHelper
import com.example.hardware.SoundFXHelper
import com.example.hardware.NarratorSpeechHelper
import com.example.ui.components.getSamSpeech
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScreenState {
    HOME,
    LEVEL_SELECT,
    PLAYING
}

enum class PlayStatus {
    IDLE,
    WON,
    FAILED,
    HINT_OPEN
}

data class InteractivePuzzleState(
    val dragX: Float = 0f,
    val dragY: Float = 0f,
    val isItemCombined: Boolean = false,
    val tapCount: Int = 0,
    val customValue: Float = 0f,
    val timerProgress: Float = 0f
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = GameDatabase.getInstance(application)
    val repository = GameRepository(db.gameDao())

    val sensorManager: SensorManagerProvider = DeviceSensorManager(application)
    val blowingDetector = BlowingDetector(application)
    val hapticHelper = HapticFeedbackHelper(application)
    val speechHelper = NarratorSpeechHelper(application)
    val isNarratorSpeaking: StateFlow<Boolean> = speechHelper.isSpeaking
    val soundHelper = SoundFXHelper()

    // Default directly to PLAYING so the game starts immediately without restarting from beginning
    private val _currentScreen = MutableStateFlow(ScreenState.PLAYING)
    val currentScreen: StateFlow<ScreenState> = _currentScreen.asStateFlow()

    private val _currentLevelId = MutableStateFlow(1)
    val currentLevelId: StateFlow<Int> = _currentLevelId.asStateFlow()

    private val _playStatus = MutableStateFlow(PlayStatus.IDLE)
    val playStatus: StateFlow<PlayStatus> = _playStatus.asStateFlow()

    private val _activeStage = MutableStateFlow(StageRegistry.getStage(1))
    val activeStage: StateFlow<Stage> = _activeStage.asStateFlow()

    private val _puzzleState = MutableStateFlow(InteractivePuzzleState())
    val puzzleState: StateFlow<InteractivePuzzleState> = _puzzleState.asStateFlow()

    private val _showSensorHUD = MutableStateFlow(true)
    val showSensorHUD: StateFlow<Boolean> = _showSensorHUD.asStateFlow()

    // Micro-hint tracking: after 10 failed attempts on current stage, unlock subtle pity spark
    private val _stageFailCount = MutableStateFlow(0)
    val stageFailCount: StateFlow<Int> = _stageFailCount.asStateFlow()

    private val _showMicroClueDialog = MutableStateFlow(false)
    val showMicroClueDialog: StateFlow<Boolean> = _showMicroClueDialog.asStateFlow()

    // Troll IQ System: Starts at 90, dynamically changes based on smartness and fails
    private val _trollIQ = MutableStateFlow(90)
    val trollIQ: StateFlow<Int> = _trollIQ.asStateFlow()

    private val _iqTitle = MutableStateFlow("🌱 مغز در حال لود")
    val iqTitle: StateFlow<String> = _iqTitle.asStateFlow()

    // Screen Shake trigger on Fail
    private val _isScreenShaking = MutableStateFlow(false)
    val isScreenShaking: StateFlow<Boolean> = _isScreenShaking.asStateFlow()

    // Easter Egg
    private val _easterEggFound = MutableStateFlow(false)
    val easterEggFound: StateFlow<Boolean> = _easterEggFound.asStateFlow()

    // Survival 333 Mode
    private val _isSurvivalMode = MutableStateFlow(false)
    val isSurvivalMode: StateFlow<Boolean> = _isSurvivalMode.asStateFlow()

    private val _survivalSecondsLeft = MutableStateFlow(333)
    val survivalSecondsLeft: StateFlow<Int> = _survivalSecondsLeft.asStateFlow()
    private var survivalTimerJob: Job? = null


    val allProgress: StateFlow<List<LevelProgress>> = repository.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private var stageTimerJob: Job? = null
    private var autoNextJob: Job? = null
    private var isEvaluating = false

    init {
        // Auto-resume from last saved level directly
        viewModelScope.launch {
            repository.initDefaultDataIfNeeded()
            val savedSettings = repository.settings.firstOrNull()
            val resumeLevel = savedSettings?.currentLevel ?: savedSettings?.highestLevelUnlocked ?: 1
            loadLevel(resumeLevel)
        }

        // Sync sound and vibration preferences
        viewModelScope.launch {
            settings.collect { s ->
                s?.let {
                    soundHelper.isEnabled = it.soundEnabled
                    hapticHelper.isEnabled = it.vibrationEnabled
                }
            }
        }

        // Start sensors
        sensorManager.startListening()
        startSensorEvaluator()
    }

    private fun startSensorEvaluator() {
        viewModelScope.launch {
            combine(
                _activeStage,
                _playStatus,
                blowingDetector.intensity,
                sensorManager.isUpsideDown,
                sensorManager.isDark
            ) { stage, status, blow, upsideDown, isDark ->
                EvaluationInput(stage, status, blow, upsideDown, sensorManager.shakeCount.value, isDark)
            }.collect { input ->
                if (input.status == PlayStatus.IDLE && !isEvaluating) {
                    evaluateDynamicLogic(input)
                }
            }
        }

        viewModelScope.launch {
            sensorManager.shakeCount.collect { count ->
                if (_playStatus.value == PlayStatus.IDLE && !isEvaluating) {
                    val stage = _activeStage.value
                    if (stage.type == StageType.SHAKE_PHONE && count >= stage.targetThreshold.toInt()) {
                        onSuccess()
                    }
                }
            }
        }
    }

    private data class EvaluationInput(
        val stage: Stage,
        val status: PlayStatus,
        val blowIntensity: Float,
        val isUpsideDown: Boolean,
        val shakeCount: Int,
        val isDark: Boolean
    )

    private fun evaluateDynamicLogic(input: EvaluationInput) {
        val stage = input.stage

        when (stage.type) {
            StageType.MIC_BLOW -> {
                if (input.blowIntensity >= stage.targetThreshold) {
                    onSuccess()
                }
            }
            StageType.UPSIDE_DOWN -> {
                if (input.isUpsideDown) {
                    onSuccess()
                }
            }
            StageType.SHAKE_PHONE -> {
                if (input.shakeCount >= stage.targetThreshold.toInt()) {
                    onSuccess()
                }
            }
            StageType.COVER_LIGHT -> {
                if (input.isDark) {
                    onSuccess()
                }
            }
            else -> {}
        }
    }

    fun loadLevel(levelId: Int) {
        autoNextJob?.cancel()
        val safeId = levelId.coerceIn(1, StageRegistry.TOTAL_LEVELS)
        _currentLevelId.value = safeId
        _activeStage.value = StageRegistry.getStage(safeId)
        _playStatus.value = PlayStatus.IDLE
        _puzzleState.value = InteractivePuzzleState()
        _stageFailCount.value = 0
        _showMicroClueDialog.value = false
        sensorManager.resetSensors()
        isEvaluating = false

        viewModelScope.launch {
            repository.saveCurrentLevel(safeId)
        }

        // Start blowing detector if mic blow stage
        if (_activeStage.value.type == StageType.MIC_BLOW) {
            blowingDetector.start()
        } else {
            blowingDetector.stop()
        }

        // Start patience timer if patience stage
        stageTimerJob?.cancel()
        if (_activeStage.value.type == StageType.PATIENCE_WAIT) {
            startPatienceTimer(_activeStage.value.targetThreshold.toLong())
        }
    }

    private fun startPatienceTimer(seconds: Long) {
        stageTimerJob = viewModelScope.launch {
            val totalSteps = (seconds * 10).toInt()
            for (i in 1..totalSteps) {
                delay(100)
                if (_playStatus.value != PlayStatus.IDLE) break
                _puzzleState.value = _puzzleState.value.copy(
                    timerProgress = i.toFloat() / totalSteps
                )
            }
            if (_playStatus.value == PlayStatus.IDLE) {
                onSuccess()
            }
        }
    }

    fun onSuccess() {
        if (_playStatus.value == PlayStatus.WON) return
        isEvaluating = true
        _playStatus.value = PlayStatus.WON
        hapticHelper.successBuzz()
        soundHelper.playWinFanfare()
        updateTrollIQ(true)

        viewModelScope.launch {
            repository.completeLevel(_currentLevelId.value)
        }

        // Auto-progress to next level without stopping!
        autoNextJob?.cancel()
        autoNextJob = viewModelScope.launch {
            delay(1200) // Brief celebration feedback
            if (_currentLevelId.value < StageRegistry.TOTAL_LEVELS) {
                nextLevel()
            }
        }
    }

    fun onFail(customMessage: String? = null) {
        if (_playStatus.value == PlayStatus.FAILED || _playStatus.value == PlayStatus.WON) return
        _playStatus.value = PlayStatus.FAILED
        _stageFailCount.value += 1
        hapticHelper.trollFailBuzz()
        soundHelper.playFailBuzzer()

        updateTrollIQ(false)
        _isScreenShaking.value = true
        viewModelScope.launch {
            delay(400)
            _isScreenShaking.value = false
        }


        viewModelScope.launch {
            repository.recordTrollFail(_currentLevelId.value)
        }
    }

    fun onVolumeKeyPressed(isUp: Boolean) {
        if (_playStatus.value != PlayStatus.IDLE) return
        val stage = _activeStage.value
        if (stage.type == StageType.VOLUME_TRIGGER) {
            val required = stage.extraParam
            if (required == "UP" && isUp) {
                val current = _puzzleState.value.customValue + 1f
                _puzzleState.value = _puzzleState.value.copy(customValue = current)
                soundHelper.playClick()
                hapticHelper.tick()
                if (current >= stage.targetThreshold) {
                    onSuccess()
                }
            } else if (required == "DOWN" && !isUp) {
                soundHelper.playClick()
                hapticHelper.tick()
                onSuccess()
            } else if (required.isEmpty()) {
                soundHelper.playClick()
                onSuccess()
            }
        }
    }

    fun updateDrag(deltaX: Float, deltaY: Float) {
        val cur = _puzzleState.value
        _puzzleState.value = cur.copy(dragX = cur.dragX + deltaX, dragY = cur.dragY + deltaY)
    }

    fun setPuzzleState(newState: InteractivePuzzleState) {
        _puzzleState.value = newState
    }

    
    fun speakSamClue() {
        soundHelper.playDing()
        hapticHelper.tick()
        speechHelper.speak(getSamSpeech(_activeStage.value))
    }

    fun toggleSensorHUD() {
        _showSensorHUD.value = !_showSensorHUD.value
    }

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun requestHint() {
        viewModelScope.launch {
            val success = repository.spendCoinsForHint(100)
            if (success) {
                soundHelper.playDing()
                _playStatus.value = PlayStatus.HINT_OPEN
            } else {
                hapticHelper.trollFailBuzz()
                soundHelper.playFailBuzzer()

        updateTrollIQ(false)
        _isScreenShaking.value = true
        viewModelScope.launch {
            delay(400)
            _isScreenShaking.value = false
        }

                _toastMessage.value = "سکه ناکافی! برای راهنمایی ۱۰۰ سکه نیاز است!"
                delay(2500)
                _toastMessage.value = null
            }
        }
    }

    fun closeHint() {
        if (_playStatus.value == PlayStatus.HINT_OPEN) {
            _playStatus.value = PlayStatus.IDLE
        }
    }

    fun openMicroClue() {
        if (_stageFailCount.value >= 10) {
            _showMicroClueDialog.value = true
            hapticHelper.tick()
            soundHelper.playDing()
        }
    }

    fun closeMicroClue() {
        _showMicroClueDialog.value = false
    }

    /**
     * Subtle micro-hint (Pity spark after 10 failed attempts)
     * Provides a 1-phrase cryptic whisper without giving away the full answer
     */
    fun getMicroClueText(): String {
        val stage = _activeStage.value
        return when (stage.id) {
            1 -> "پوشش سرخ، تله فریبنده است؛ هسته اصلی را بیرون بکش."
            2 -> "تنفس آرام و مداوم بر دهانه میکروفون گوشی..."
            3 -> "دنیا را ۱۸۰ درجه وارونه کن تا جاذبه معکوس شود."
            4 -> "شتاب شدید جنبشی؛ گوشی را مکرر تکان بده."
            5 -> "حسگر بالای نمایشگر را کاملاً بپوشان تا تاریکی مطلق شود."
            6 -> "دکمه‌های فیزیکی صدای گوشی را پی‌درپی لمس کن."
            7 -> "دمش سرد بر سنسور، حرارت هسته را پایین می‌آورد."
            8 -> "تعادل دقیق در نقطه صفر؛ زاویه گوشی را ثابت نگه‌دار."
            9 -> "کلید طلایی را مستقیماً به سمت قفل بکش."
            10 -> "ابعاد تصویر فریب است؛ جرم واقعی موجود را انتخاب کن."
            else -> when (stage.type) {
                StageType.CLICK_TROLL -> "دکمه واقعی در زیر لایه‌ها پنهان شده است."
                StageType.MIC_BLOW -> "جریان باد بر پورت میکروفون گوشی مؤثر است."
                StageType.UPSIDE_DOWN -> "جهت چرخش فیزیکی گوشی به زاویه ۱۸۰ درجه."
                StageType.SHAKE_PHONE -> "نیروی شتاب حاصل از تکان دادن شدید گوشی."
                StageType.COVER_LIGHT -> "انسداد کامل نور محیط در سنسور مجاورت."
                StageType.VOLUME_TRIGGER -> "کلیدهای سخت‌افزاری بدنه گوشی را تست کن."
                StageType.TILT_BALANCE -> "کج کردن گوشی برای حفظ تعادل فیزیکی."
                StageType.DRAG_COMBINE -> "عناصر صفحه را به یکدیگر متصل کن."
                StageType.MATH_TROLL -> "قواعد اولویت عملگرها را بررسی کن."
                StageType.PATIENCE_WAIT -> "سکون مطلق؛ زمان بدون لمس سپری می‌شود."
                StageType.LONG_PRESS -> "لمس ممتد و نگه داشتن انگشت روی هسته انرژی."
                StageType.RAPID_TAP -> "ضربه زدن‌های بسیار سریع و متوالی."
                StageType.SCRATCH_CLEAN -> "کشیدن دست روی صفحه برای پاک کردن لایه کدر."
                StageType.ODD_ONE_OUT -> "یافتن عنصر متمایز و متفاوتی که با بقیه همخوانی ندارد."
                StageType.MULTI_TOUCH -> "لمس همزمان با دو یا چند انگشت."
            }
        }
    }

    
    fun unlockEasterEgg() {
        if (_easterEggFound.value) return
        _easterEggFound.value = true
        soundHelper.playWinFanfare()
        updateTrollIQ(true)
        hapticHelper.successBuzz()
        viewModelScope.launch {
            repository.addCoins(500)
        }
    }

    fun dismissEasterEgg() {
        _easterEggFound.value = false
    }

    fun startSurvivalMode() {
        _isSurvivalMode.value = true
        _survivalSecondsLeft.value = 333
        loadLevel(1)
        _currentScreen.value = ScreenState.PLAYING
        survivalTimerJob?.cancel()
        survivalTimerJob = viewModelScope.launch {
            while (_survivalSecondsLeft.value > 0 && _isSurvivalMode.value) {
                delay(1000)
                _survivalSecondsLeft.value -= 1
            }
            if (_survivalSecondsLeft.value <= 0) {
                soundHelper.playFailBuzzer()

        updateTrollIQ(false)
        _isScreenShaking.value = true
        viewModelScope.launch {
            delay(400)
            _isScreenShaking.value = false
        }

                hapticHelper.trollFailBuzz()
                _isSurvivalMode.value = false
            }
        }
    }

    fun exitSurvivalMode() {
        _isSurvivalMode.value = false
        survivalTimerJob?.cancel()
    }

    private fun updateTrollIQ(isWin: Boolean) {
        val current = _trollIQ.value
        val newIQ = if (isWin) {
            (current + 2).coerceAtMost(333)
        } else {
            (current - 1).coerceAtLeast(40)
        }
        _trollIQ.value = newIQ
        _iqTitle.value = when {
            newIQ < 70 -> "🥔 سیب‌زمینی خواب‌آلود"
            newIQ < 100 -> "🌱 مغز در حال لود"
            newIQ < 140 -> "💡 هکر تازه‌کار سنسورها"
            newIQ < 190 -> "🔥 شکارچی تله‌های ترول"
            newIQ < 250 -> "⚡ استاد فیزیک دیوانه"
            newIQ < 300 -> "🧠 نابغه فراروان‌شناختی"
            else -> "👑 ترول‌مستر کوانتومی"
        }
    }

    fun restartCurrentLevel() {
        loadLevel(_currentLevelId.value)
    }

    fun nextLevel() {
        autoNextJob?.cancel()
        val next = (_currentLevelId.value + 1).coerceAtMost(StageRegistry.TOTAL_LEVELS)
        loadLevel(next)
    }

    fun navigateTo(screen: ScreenState) {
        autoNextJob?.cancel()
        _currentScreen.value = screen
        if (screen == ScreenState.PLAYING) {
            loadLevel(_currentLevelId.value)
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val current = settings.value?.soundEnabled ?: true
            val vibe = settings.value?.vibrationEnabled ?: true
            repository.updateSoundAndVibe(!current, vibe)
        }
    }

    fun toggleVibration() {
        viewModelScope.launch {
            val sound = settings.value?.soundEnabled ?: true
            val current = settings.value?.vibrationEnabled ?: true
            repository.updateSoundAndVibe(sound, !current)
        }
    }

    override fun onCleared() {
        speechHelper.release()
        super.onCleared()
        sensorManager.stopListening()
        blowingDetector.stop()
        stageTimerJob?.cancel()
        autoNextJob?.cancel()
    }
}
