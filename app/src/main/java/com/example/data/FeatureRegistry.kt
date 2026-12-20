package com.example.data

import com.example.data.models.DemoType
import com.example.data.models.FeatureCategory
import com.example.data.models.PhoneFeature

object FeatureRegistry {

    val allFeatures: List<PhoneFeature> = listOf(
        // === 1 تا 10: فیزیک و نمایشگر ===
        PhoneFeature(
            id = 1,
            titleFa = "شبیه‌ساز افتادن سنگ در آب ۳ بعدی",
            titleEn = "3D Water Ripple & Falling Stone",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "بصری جادویی",
            summaryFa = "با باز شدن صفحه، یک قلوه‌سنگ ۳ بعدی با صدای شلپ داخل صفحه می‌افتد و امواج آب به اطراف پخش می‌شوند.",
            tutorialSteps = listOf(
                "ویژگی را فعال کنید تا پس‌زمینه زنده آب فعال شود.",
                "با هر لمس روی صفحه، امواج آب با انکسار نور پخش می‌شوند.",
                "با کج کردن گوشی، زاویه موج‌ها با سنسور ژیروسکوپ تغییر می‌کند."
            ),
            demoType = DemoType.WATER_RIPPLE
        ),
        PhoneFeature(
            id = 2,
            titleFa = "آیکون‌های توپی غلتان با جاذبه واقعی",
            titleEn = "Rolling Gravity Icons",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "ترند جهانی",
            summaryFa = "آیکون‌های برنامه‌ها به توپ‌های فیزیکی سنگین تبدیل می‌شوند و با تکان دادن گوشی کف صفحه قل می‌خورند.",
            tutorialSteps = listOf(
                "دکمه شکستن شبکه آیکون‌ها را لمس کنید.",
                "گوشی را به هر سمتی کج کنید؛ آیکون‌ها با شتاب سقوط می‌کنند.",
                "با انگشت آیکون‌ها را شوت کنید تا به دیواره‌ها برخورد کرده و کمانه کنند."
            ),
            demoType = DemoType.ROLLING_ICONS
        ),
        PhoneFeature(
            id = 3,
            titleFa = "سیاه‌چاله گرانشی و انفجار سوپرنوا",
            titleEn = "Black Hole & Supernova Vortex",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "فیزیک فضایی",
            summaryFa = "یک سیاه‌چاله تاریک باز می‌شود که تمام آیکون‌ها را می‌بلعد و با رها کردن دست، شلیک‌شان می‌کند.",
            tutorialSteps = listOf(
                "انگشت خود را روی مرکز صفحه به مدت ۲ ثانیه نگه دارید.",
                "آیکون‌ها با حرکت چرخشی به درون سیاهچاله مکیده می‌شوند.",
                "با برداشتن انگشت، آیکون‌ها با انفجار نور به گوشه‌ها پرتاب می‌شوند."
            ),
            demoType = DemoType.BLACK_HOLE
        ),
        PhoneFeature(
            id = 4,
            titleFa = "چرخش مداری منظومه شمسی آیکون‌ها",
            titleEn = "Planetary Orbit Icons",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "مداری",
            summaryFa = "برنامه‌ها مانند سیارات منظومه شمسی در مدارهای بیضوی دور ساعت گوشی به آرامی می‌چرخند.",
            tutorialSteps = listOf(
                "گزینه مدار سیاره‌ای را فعال کنید.",
                "سرعت چرخش و شعاع مدار را با اسلایدر تنظیم کنید.",
                "با لمس هر سیاره در حال چرخش، برنامه مورد نظر باز می‌شود."
            ),
            demoType = DemoType.PLANET_ORBIT
        ),
        PhoneFeature(
            id = 5,
            titleFa = "موجودات و کاراکترهای زنده روی صفحه",
            titleEn = "Shimeji Desktop Pets",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "تیک‌تاک وایرال",
            summaryFa = "حیوان خانگی مینیاتوری نئونی که آزادانه روی صفحه راه می‌رود و از لبه آیکون‌ها بالا می‌رود.",
            tutorialSteps = listOf(
                "کاراکتر دلخواه (بچه گربه یا ربات) را انتخاب کنید.",
                "کاراکتر روی آیکون‌ها راه می‌رود و از لبه صفحه آویزان می‌شود.",
                "با لمس کاراکتر، او را در هوا پرتاب کنید!"
            ),
            demoType = DemoType.SHIMEJI_PET
        ),
        PhoneFeature(
            id = 6,
            titleFa = "شبیه‌ساز مایعات نئونی روان",
            titleEn = "Fluid Simulation Interactive",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "هیدروکروماتیک",
            summaryFa = "صفحه از مایع روان و دود نئونی پوشیده شده و با هر لمس گرداب‌های رنگین‌کمانی فوران می‌کنند.",
            tutorialSteps = listOf(
                "دست خود را با چند انگشت روی صفحه بکشید.",
                "سیالات با فرمول‌های واقعی هیدرودینامیک با هم ترکیب می‌شوند.",
                "پالت رنگی فسفری یا گدازه آتشین را انتخاب کنید."
            ),
            demoType = DemoType.FLUID_SIMULATION
        ),
        PhoneFeature(
            id = 7,
            titleFa = "شیشه بخارگرفته با امکان پاک‌کردن",
            titleEn = "Steamy Mirror Overlay",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "فیزیک تعاملی",
            summaryFa = "صفحه مثل آینه حمام در زمستان بخار می‌گیرد و با نوک انگشت بخار را پاک می‌کنید تا زیرش دیده شود.",
            tutorialSteps = listOf(
                "لایه بخار را فعال کنید تا قطرات آب شکل بگیرند.",
                "با انگشت بخار روی آیکون‌ها را پاک کنید.",
                "به آرامی بخار دوباره روی صفحه تشکیل می‌شود."
            ),
            demoType = DemoType.STEAMY_GLASS
        ),
        PhoneFeature(
            id = 8,
            titleFa = "ردپای جیوه‌ی مایع متالیک لمس",
            titleEn = "Liquid Mercury Touch Trail",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "افکت تاچ",
            summaryFa = "پشت سر هر لمس، خطی از جیوه‌ی براق متالیک کشیده می‌شود که بعد از دو ثانیه ذوب می‌شود.",
            tutorialSteps = listOf(
                "ردپای جیوه را فعال کنید.",
                "با کشیدن دست روی صفحه، خط نقره‌ای براق دنبال انگشتتان حرکت می‌کند.",
                "قطرات جیوه به آرامی با ارتعاش هپتیک محو می‌شوند."
            ),
            demoType = DemoType.TOUCH_MERCURY_TRAIL
        ),
        PhoneFeature(
            id = 9,
            titleFa = "صفحه شیشه‌ای شفاف و دیدن قطعات گوشی",
            titleEn = "X-Ray Teardown Glass",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "سایبرپانک",
            summaryFa = "صفحه شیشه‌ای می‌شود و ماکت متحرک سه‌بعدی مادربرد و سیم‌پیچ مسی شارژ وایرلس نمایان می‌شود.",
            tutorialSteps = listOf(
                "حالت X-Ray را لمس کنید.",
                "جریان برق و ترانزیستورهای درخشان در پس‌زمینه شروع به حرکت می‌کنند.",
                "با کج کردن گوشی، زاویه نور روی قطعات سخت‌افزاری تغییر می‌کند."
            ),
            demoType = DemoType.XRAY_TEARDOWN_GLASS
        ),
        PhoneFeature(
            id = 10,
            titleFa = "دومینوی فیزیکی آیکون‌ها",
            titleEn = "Domino Knockdown Icons",
            category = FeatureCategory.PHYSICS_VISUALS,
            badgeText = "فیزیک تخریب",
            summaryFa = "آیکون‌ها به صورت دومینو عمودی می‌ایستند و با تلنگر اولی، کل صفحه با صدای تق‌تق فرو می‌ریزد.",
            tutorialSteps = listOf(
                "آیکون‌ها را در حالت ردیف دومینو بچینید.",
                "به اولین آیکون با انگشت ضربه بزنید.",
                "فرو ریختن زنجیره‌ای تمام آیکون‌ها را تماشا کنید."
            ),
            demoType = DemoType.DOMINO_KNOCKDOWN
        ),

        // === 11 تا 20: ژست‌ها و سنسورها ===
        PhoneFeature(
            id = 11,
            titleFa = "ژست ترسیم حرف V برای چراغ‌قوه",
            titleEn = "Draw V Gesture Flashlight",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "کاربردی شاهکار",
            summaryFa = "با رسم حرف V انگلیسی در هر نقطه از صفحه، چراغ‌قوه روشن می‌شود و با رسم دوباره خاموش می‌شود.",
            tutorialSteps = listOf(
                "سرویس تشخیص ژست V را فعال کنید.",
                "روی بوم یا صفحه، حرف V را با یک حرکت پیوسته بکشید.",
                "فلاش دوربین بلافاصله تغییر وضعیت می‌دهد."
            ),
            demoType = DemoType.GESTURE_DRAW_V
        ),
        PhoneFeature(
            id = 12,
            titleFa = "ژست ترسیم دایره O برای دوربین سریع",
            titleEn = "Draw O Gesture Camera",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "میانبر فوری",
            summaryFa = "با کشیدن یک دایره O روی صفحه، دوربین عکاسی فوراً بدون باز کردن قفل فعال می‌شود.",
            tutorialSteps = listOf(
                "سرویس ژست دایره را فعال کنید.",
                "یک دایره تمیز با انگشت روی صفحه رسم کنید.",
                "دوربین در کسری از ثانیه آماده عکاسی می‌شود."
            ),
            demoType = DemoType.DRAW_O_CAMERA
        ),
        PhoneFeature(
            id = 13,
            titleFa = "ژست ترسیم W برای پیام‌رسان",
            titleEn = "Draw W Gesture Chat",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "میانبر چت",
            summaryFa = "با رسم حرف W روی نمایشگر، پیام‌رسان و چت‌های اخیر بلافاصله باز می‌شوند.",
            tutorialSteps = listOf(
                "حرف W را فعال کرده و برنامه پیام‌رسان دلخواه را انتخاب کنید.",
                "حرف W را با انگشت روی صفحه بکشید.",
                "برنامه مستقیماً باز می‌شود."
            ),
            demoType = DemoType.DRAW_W_CHAT
        ),
        PhoneFeature(
            id = 14,
            titleFa = "ژست ترسیم M برای موزیک پلیر",
            titleEn = "Draw M Gesture Music",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "کنترل آهنگ",
            summaryFa = "با رسم حرف M روی صفحه، پخش موسیقی شروع شده یا بین ترک‌ها جابجا می‌شود.",
            tutorialSteps = listOf(
                "ژست M را فعال کنید.",
                "حرف M را با انگشت روی صفحه رسم کنید.",
                "موزیک پلیر شروع به پخش آهنگ می‌کند."
            ),
            demoType = DemoType.DRAW_M_MUSIC
        ),
        PhoneFeature(
            id = 15,
            titleFa = "ضربه به قاب پشت گوشی برای اسکرین‌شات",
            titleEn = "Back Tap Magic (Double Tap)",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "شتاب‌سنج",
            summaryFa = "با دو بار ضربه زدن با انگشت به قاب پشتی گوشی، اسکرین‌شات گرفته شده یا برنامه باز می‌شود.",
            tutorialSteps = listOf(
                "سنسور ضربه به پشت را فعال و حساسیت را تنظیم کنید.",
                "دو ضربه آرام با انگشت اشاره به پشت گوشی بزنید.",
                "عملکرد انتخابی فوراً اجرا می‌شود."
            ),
            demoType = DemoType.BACK_TAP
        ),
        PhoneFeature(
            id = 16,
            titleFa = "روشن کردن چراغ‌قوه با تکان دادن چکش",
            titleEn = "Shake Flashlight (Chop Twice)",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "موتورولا استایل",
            summaryFa = "با دو بار تکان دادن سریع گوشی به شکل ضربه چکش در هوا، چراغ‌قوه روشن و خاموش می‌شود.",
            tutorialSteps = listOf(
                "تکان چکش را فعال کنید.",
                "گوشی را دوبار سریع در هوا مثل چکش تکان دهید.",
                "چراغ‌قوه با یک ویبره تایید روشن می‌شود."
            ),
            demoType = DemoType.SHAKE_FLASHLIGHT
        ),
        PhoneFeature(
            id = 17,
            titleFa = "قطع صدای زنگ با برگرداندن گوشی",
            titleEn = "Flip to Mute (Upside Down)",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "جلسه و کلاس",
            summaryFa = "هنگام زنگ خوردن تلفن در جلسه، کافیست گوشی را روی صفحه برگردانید تا صدا قطع شود.",
            tutorialSteps = listOf(
                "قابلیت Flip to Mute را روشن کنید.",
                "هنگام تماس، گوشی را برعکس روی میز بگذارید.",
                "صدای زنگ بدون رد تماس بلافاصله سایلنت می‌شود."
            ),
            demoType = DemoType.FLIP_TO_MUTE
        ),
        PhoneFeature(
            id = 18,
            titleFa = "روشن شدن صفحه با عبور دست بدون لمس",
            titleEn = "Wave to Wake (Air Gesture)",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "سنسور مجاورت",
            summaryFa = "وقتی دستت خیس است، فقط دستت را از بالای سنسور بالای گوشی رد کن تا ساعت و اعلان‌ها روشن شوند.",
            tutorialSteps = listOf(
                "سنسور موج هوایی را فعال کنید.",
                "دست خود را با فاصله ۵ سانتی‌متری از بالای صفحه عبور دهید.",
                "صفحه بدون نیاز به لمس دکمه پاور روشن می‌شود."
            ),
            demoType = DemoType.WAVE_TO_WAKE
        ),
        PhoneFeature(
            id = 19,
            titleFa = "چرخش مچ دست برای باز شدن دوربین",
            titleEn = "Twist Wrist Quick Lens",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "ژیروسکوپ",
            summaryFa = "با دو بار چرخاندن سریع مچ دست در هوا، دوربین گوشی فوراً آماده عکس‌برداری می‌شود.",
            tutorialSteps = listOf(
                "حسگر چرخش مچ را فعال کنید.",
                "مچ دست را دو بار سریع به چپ و راست بچرخانید.",
                "برنامه دوربین فعال می‌شود."
            ),
            demoType = DemoType.CHOP_TWIST_CAMERA
        ),
        PhoneFeature(
            id = 20,
            titleFa = "تیرکمان کششی آیکون‌ها برای پرتاب",
            titleEn = "Slingshot App Launcher",
            category = FeatureCategory.GESTURES_MOTION,
            badgeText = "پرتاب کشسان",
            summaryFa = "آیکون برنامه را مثل کش تیرکمان به عقب بکشید و رها کنید تا شلیک شده و باز شود.",
            tutorialSteps = listOf(
                "حالت تیرکمان را انتخاب کنید.",
                "آیکون را با انگشت به سمت پایین بکشید تا طناب‌های کشسان ظاهر شوند.",
                "با رها کردن دست، برنامه شلیک شده و باز می‌شود."
            ),
            demoType = DemoType.SLINGSHOT_LAUNCHER
        ),

        // === 21 تا 30: سوپرصوت و اسپیکر ===
        PhoneFeature(
            id = 21,
            titleFa = "خاک‌گیر و آب‌پران صوتی بلندگو",
            titleEn = "Speaker Dust & Water Cleaner",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "فرکانس مکانیکی",
            summaryFa = "پخش امواج فرکانسی ۱۶۵ تا ۴۴۰ هرتز همراه با ضربان دیافراگم که گرد و خاک و آب را از توری اسپیکر خارج می‌کند.",
            tutorialSteps = listOf(
                "صدای گوشی را روی حداکثر بگذارید.",
                "دکمه شروع فرکانس پاک‌سازی را لمس کنید.",
                "گوشی را رو به پایین نگه دارید تا باد دیافراگم ذرات را بیرون براند."
            ),
            demoType = DemoType.SPEAKER_CLEANER
        ),
        PhoneFeature(
            id = 22,
            titleFa = "تم‌های انیمیشنی پنل کنترل صدا",
            titleEn = "Animated Volume Styles",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "شخصی‌سازی ناب",
            summaryFa = "جایگزین کردن پنل ساده صدا با طرح‌های متحرک مایع، نئون سایبرپانک، موج آب و شمشیر نوری.",
            tutorialSteps = listOf(
                "طرح انیمیشنی دلخواه (مایع، نئون، یا iOS) را انتخاب کنید.",
                "دکمه فیزیکی ولوم گوشی را فشار دهید.",
                "اسلایدر انیمیشنی با افکت هپتیک باز می‌شود."
            ),
            demoType = DemoType.VOLUME_STYLES
        ),
        PhoneFeature(
            id = 23,
            titleFa = "اسلایدر صدای شمشیر نوری جنگ ستارگان",
            titleEn = "Lightsaber Sound Slider",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "افکت صوتی لایو",
            summaryFa = "اسلایدر صدا مانند تیغه شمشیر لیزری باز و بسته می‌شود و با کم و زیاد کردن صدا افکت صوتی شمشیر پخش می‌کند.",
            tutorialSteps = listOf(
                "تم شمشیر لیزری را فعال کنید.",
                "با بالا بردن صدا، تیغه لیزر نئونی سبز یا قرمز رشد می‌کند.",
                "صدای باز شدن لیزر پخش می‌شود."
            ),
            demoType = DemoType.LIGHTSABER_VOLUME
        ),
        PhoneFeature(
            id = 24,
            titleFa = "روشن و خاموش کردن چراغ‌قوه با فوت",
            titleEn = "Blow Breath Flashlight",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "سنسور صدا",
            summaryFa = "وقتی دستت بند است، فقط یک فوت محکم به میکروفون پایین گوشی می‌کنی و چراغ روشن یا خاموش می‌شود.",
            tutorialSteps = listOf(
                "حسگر تنفس میکروفون را فعال کنید.",
                "یک فوت محکم و کوتاه به دهانه میکروفون پایین گوشی بکنید.",
                "فلاش دوربین بدون نیاز به لمس صفحه روشن می‌شود."
            ),
            demoType = DemoType.BLOW_FLASHLIGHT
        ),
        PhoneFeature(
            id = 25,
            titleFa = "دست بزن یا سوت بزن تا گوشیت پیدا بشه",
            titleEn = "Clap / Whistle to Find Phone",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "یابنده هوشمند",
            summaryFa = "گوشی گم شده است؛ با دو بار کف زدن یا سوت زدن، گوشی با فلاش و یک صدای بلند خودش را نشان می‌دهد.",
            tutorialSteps = listOf(
                "سرویس شنونده صدای سوت و دست را روشن کنید.",
                "صفحه را قفل کرده و از فاصله دو بار دست بزنید.",
                "گوشی فلاش زده و با آژیر موقعیت خود را اعلام می‌کند."
            ),
            demoType = DemoType.CLAP_WHISTLE
        ),
        PhoneFeature(
            id = 26,
            titleFa = "سمعک هوشمند و تقویت‌کننده زنده صدا",
            titleEn = "Super Hearing / Ear Spy",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "تقویت فرکانسی",
            summaryFa = "میکروفون گوشی صدای محیط را با حذف پارازیت تقویت کرده و مستقیم در هندزفری بلوتوث پخش می‌کند.",
            tutorialSteps = listOf(
                "هندزفری یا هدفون را به گوشی وصل کنید.",
                "تقویت‌کننده زنده را با اسلایدر گین فعال کنید.",
                "صداهای دوردست و زمزمه‌ها را با وضوح بالا بشنوید."
            ),
            demoType = DemoType.EAR_SPY
        ),
        PhoneFeature(
            id = 27,
            titleFa = "بوستر افزایش صدای اسپیکر تا ۱۵۰٪",
            titleEn = "Extra Volume Booster 150%",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "تقویت خروجی",
            summaryFa = "افزایش بلندی صدای فیلم‌ها و آهنگ‌های کم‌صدا فراتر از سقف پیش‌فرض اندروید با اکولایزر ضدپارازیت.",
            tutorialSteps = listOf(
                "بوستر صدا را روی ۱۲۰٪ یا ۱۵۰٪ تنظیم کنید.",
                "آهنگ یا ویدیوی مورد نظر خود را پخش کنید.",
                "بلندی صدا بدون افت کیفیت به طور چشمگیری افزایش می‌یابد."
            ),
            demoType = DemoType.EXTRA_VOLUME_BOOSTER
        ),
        PhoneFeature(
            id = 28,
            titleFa = "رقص‌نور شعله‌های نئونی با بیس آهنگ",
            titleEn = "Edge Music Visualizer",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "اکولایزر لبه",
            summaryFa = "هنگام پخش آهنگ، لبه‌های چپ و راست صفحه شعله‌های نئونی می‌کشند که با بیس موزیک بالا می‌پرند.",
            tutorialSteps = listOf(
                "اکولایزر لبه را فعال کنید.",
                "آهنگی در اسپاتیفای، یوتیوب یا موزیک‌پلیر اجرا کنید.",
                "شعله‌های بنفش و فیروزه‌ای با ضرب درامز رقص نور ایجاد می‌کنند."
            ),
            demoType = DemoType.EDGE_MUSIC_VISUALIZER
        ),
        PhoneFeature(
            id = 29,
            titleFa = "تغییردهنده صدای ضبط‌شده با افکت‌ها",
            titleEn = "Voice FX Changer",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "سرگرمی صوتی",
            summaryFa = "صدایتان را ضبط کنید و با افکت‌های ربات سایبرپانک، هلیوم، روح و هیولا برای دوستانتان ارسال کنید.",
            tutorialSteps = listOf(
                "دکمه ضبط صدا را نگه دارید و صحبت کنید.",
                "افکت مورد نظر (ربات یا هلیوم) را انتخاب کنید.",
                "فایل خروجی را گوش داده یا به اشتراک بگذارید."
            ),
            demoType = DemoType.VOICE_CHANGER
        ),
        PhoneFeature(
            id = 30,
            titleFa = "ژنراتور صداهای آرامش‌بخش خواب و باران",
            titleEn = "Ambient Sleep & Focus Sounds",
            category = FeatureCategory.AUDIO_SOUND,
            badgeText = "آرامش و تمرکز",
            summaryFa = "ترکیب صدای باران پاییزی، شومینه هیزمی، امواج اقیانوس و نویز سفید برای مطالعه و خواب راحت.",
            tutorialSteps = listOf(
                "صداهای دلخواه (باران + آتش) را همزمان تیک بزنید.",
                "میزان بلندی هر صدا را جداگانه ترکیب کنید.",
                "تایمر خواب را برای قطع خودکار تنظیم کنید."
            ),
            demoType = DemoType.AMBIENT_SOUNDS
        ),

        // === 31 تا 40: شارژ و باتری ===
        PhoneFeature(
            id = 31,
            titleFa = "انیمیشن‌های نئونی و پورتال شارژر",
            titleEn = "Dynamic Charging Animations",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "جلوه شارژ",
            summaryFa = "با وصل کردن کابل شارژ، انیمیشن فوق‌العاده برق، مایع درخشان یا پورتال انرژی روی صفحه نمایش داده می‌شود.",
            tutorialSteps = listOf(
                "طرح شارژر (پورتال یا رعدوبرق) را انتخاب کنید.",
                "کابل شارژ را به درگاه گوشی وصل کنید.",
                "انیمیشن شارژ به صورت تمام‌صفحه یا دور ناچ اجرا می‌شود."
            ),
            demoType = DemoType.CHARGING_FX
        ),
        PhoneFeature(
            id = 32,
            titleFa = "تست‌کننده توان، وات و سلامت کابل شارژ",
            titleEn = "Charger Wattage & Speed Meter",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "عیب‌یابی سخت‌افزار",
            summaryFa = "نمایش زنده ولتاژ، آمپر و توان وات واقعی شارژر با گیج نئونی تا سلامت کابل و آداپتور مشخص شود.",
            tutorialSteps = listOf(
                "گوشی را به شارژر متصل کنید.",
                "گیج وات‌متر را باز کنید تا توان لحظه‌ای محاسبه شود.",
                "سرعت شارژ و فیک بودن آداپتور روی نمودار مشخص می‌شود."
            ),
            demoType = DemoType.CHARGER_WATT_METER
        ),
        PhoneFeature(
            id = 33,
            titleFa = "آلارم هوشمند ۸۰٪ عمر باتری",
            titleEn = "Battery 80% Health Protector Alarm",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "حفظ سلامت باتری",
            summaryFa = "برای جلوگیری از باد کردن و استهلاک باتری، به محض رسیدن شارژ به ۸۰٪ با یک آلارم هشدار می‌دهد.",
            tutorialSteps = listOf(
                "محافظ ۸۰ درصد را روشن کنید.",
                "گوشی را در شارژ بگذارید و به کارهای خود برسید.",
                "با رسیدن به ۸۰٪، صدای دینگ و ویبره یادآوری قطع شارژ پخش می‌شود."
            ),
            demoType = DemoType.BATTERY_HEALTH_ALARM
        ),
        PhoneFeature(
            id = 34,
            titleFa = "آژیر دزدگیر کشیده شدن از شارژر",
            titleEn = "Anti-Theft Unplug Siren",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "ضد سرقت",
            summaryFa = "در کافه یا فرودگاه گوشی را به شارژ بزنید؛ اگر کسی کابل را بکشد، گوشی آژیر قرمز با فلاش سر می‌دهد.",
            tutorialSteps = listOf(
                "گوشی را به شارژر وصل کرده و دکمه قفل را بزنید.",
                "اگر کابل از گوشی جدا شود، آژیر بلندی فعال می‌شود.",
                "تنها با وارد کردن پین‌کد شما صدا قطع خواهد شد."
            ),
            demoType = DemoType.UNPLUG_ALARM
        ),
        PhoneFeature(
            id = 35,
            titleFa = "حلقه نوری سطح باتری دور دوربین سلفی",
            titleEn = "Punch-Hole Energy Ring",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "نشانگر ناچ",
            summaryFa = "حلقه نئونی ظریف دور لنز دوربین سلفی که درصد باتری را با رنگ‌های سبز، آبی و قرمز نشان می‌دهد.",
            tutorialSteps = listOf(
                "حلقه نوری ناچ را فعال کنید.",
                "ضخامت و افکت چرخش حلقه را تنظیم کنید.",
                "درصد باتری همیشه به صورت یک هاله نوری زیبا دور دوربین دیده می‌شود."
            ),
            demoType = DemoType.PUNCH_HOLE_RING
        ),
        PhoneFeature(
            id = 36,
            titleFa = "چشم سایبرپانک متحرک دور لنز دوربین",
            titleEn = "Punch-Hole Cyber Eye",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "کاراکتر ناچ",
            summaryFa = "دور سوراخ دوربین سلفی چشمی نئونی تشکیل می‌شود که دنبال حرکت انگشتت روی صفحه می‌چرخد.",
            tutorialSteps = listOf(
                "چشم سایبرپانک را روشن کنید.",
                "انگشت خود را در صفحه حرکت دهید؛ مردمک چشم به همان سمت نگاه می‌کند.",
                "با نزدیک شدن دست به لنز، پلک می‌زند!"
            ),
            demoType = DemoType.PUNCH_HOLE_CYBER_EYE
        ),
        PhoneFeature(
            id = 37,
            titleFa = "کپسول و جزیره پویا بالای صفحه",
            titleEn = "Dynamic Island / Notch FX",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "آیفون استایل",
            summaryFa = "کپسول شناور مشکی دور دوربین که وضعیت پخش موزیک، درصد شارژ، تایمر و تماس‌ها را نشان می‌دهد.",
            tutorialSteps = listOf(
                "سرویس Dynamic Island را فعال کنید.",
                "هنگام شارژ یا پخش موزیک، کپسول نرم باز می‌شود.",
                "با لمس کپسول، کنترل‌های سریع در دسترس قرار می‌گیرند."
            ),
            demoType = DemoType.DYNAMIC_ISLAND
        ),
        PhoneFeature(
            id = 38,
            titleFa = "لبه‌های نوری متحرک دور صفحه برای اعلان",
            titleEn = "Edge Lighting Pulse FX",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "اعلان لبه",
            summaryFa = "با دریافت پیامک یا تماس، خطوط نورانی نئونی دور قاب نمایشگر به زیبایی دور صفحه می‌چرخند.",
            tutorialSteps = listOf(
                "افکت لبه نوری را انتخاب و رنگ دلخواه را تنظیم کنید.",
                "با قفل بودن صفحه، پیام دریافتی حاشیه‌ها را روشن می‌کند.",
                "سرعت و ضخامت نوار نوری قابل تنظیم است."
            ),
            demoType = DemoType.EDGE_LIGHTING
        ),
        PhoneFeature(
            id = 39,
            titleFa = "آیکون‌های بادکنکی هلیومی شناور",
            titleEn = "Helium Floating Balloons",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "فیزیک شناوری",
            summaryFa = "برنامه‌ها به بادکنک‌های گازی سبک تبدیل می‌شوند که در هوا معلق‌اند و با فوت کردن تکان می‌خورند.",
            tutorialSteps = listOf(
                "بادکنک‌های هلیومی را فعال کنید.",
                "نخ بادکنک‌ها را با انگشت به پایین بکشید و رها کنید.",
                "با فوت کردن به میکروفون، بادکنک‌ها به اطراف پخش می‌شوند."
            ),
            demoType = DemoType.HELIUM_BALLOONS
        ),
        PhoneFeature(
            id = 40,
            titleFa = "سوپر استاتوس‌بار برای کنترل سریع نور و صدا",
            titleEn = "Super Status Bar Gestures",
            category = FeatureCategory.BATTERY_POWER,
            badgeText = "میانبر نوار بالا",
            summaryFa = "با کشیدن انگشت روی بالاترین لبه صفحه به چپ و راست، نور صفحه یا صدا با لرزش تق‌تق کم و زیاد می‌شود.",
            tutorialSteps = listOf(
                "سوپراستاتوس‌بار را فعال کنید.",
                "انگشت خود را روی نوار ساعت در بالاترین نقطه صفحه به چپ و راست بکشید.",
                "نور نمایشگر بدون نیاز به باز کردن منو تغییر می‌کند."
            ),
            demoType = DemoType.SUPER_STATUS_BAR
        ),

        // === 41 تا 50: امنیت و ابزارها ===
        PhoneFeature(
            id = 41,
            titleFa = "تماس فیک و نجات‌بخش با صدای پشت خط",
            titleEn = "Fake Emergency Call Rescue",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "فرار از موقعیت",
            summaryFa = "با دو بار زدن دکمه ولوم، گوشی زنگ می‌خورد و صفحه تماس واقعی با اسم رئیس و صدای ضبط‌شده باز می‌شود.",
            tutorialSteps = listOf(
                "نام و شماره تماس‌گیرنده فرضی (مثل رئیس یا مادر) را وارد کنید.",
                "تایمر تاخیر (مثلاً ۱۰ ثانیه بعد) یا کلید مخفی را تنظیم کنید.",
                "گوشی زنگ می‌خورد تا بتوانید مودبانه از جمع عذرخواهی کنید!"
            ),
            demoType = DemoType.FAKE_CALL_RESCUE
        ),
        PhoneFeature(
            id = 42,
            titleFa = "عکاسی سلفی مخفی از فرد فضول",
            titleEn = "Intruder Silent Capture",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "مچ‌گیری مخفی",
            summaryFa = "اگر کسی قفل گوشی را اشتباه بزند، دوربین سلفی بدون فلاش و صدا از چهره او عکس ثبت می‌کند.",
            tutorialSteps = listOf(
                "محافظ فضول را فعال کنید.",
                "اگر فردی رمز را یک‌بار اشتباه بزند، عکسش ثبت می‌شود.",
                "لاگ تصاویر همراه با ساعت دقیق در صندوق امن ذخیره می‌شود."
            ),
            demoType = DemoType.INTRUDER_SELFIE
        ),
        PhoneFeature(
            id = 43,
            titleFa = "سپر ضد کنجکاوی و تیره در اماکن عمومی",
            titleEn = "Privacy Screen Spy Guard",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "دید محدود",
            summaryFa = "یک ماسک مشکی روی صفحه می‌اندازد و فقط یک دایره کوچک متحرک زیر انگشت روشن می‌ماند تا بغل‌دستی‌ها چت را نبینند.",
            tutorialSteps = listOf(
                "سپر حریم خصوصی را با یک ضربه روشن کنید.",
                "اندازه دایره دید را تنظیم کنید.",
                "دایره را با انگشت روی پیام‌ها حرکت دهید تا فقط متن خوانده شود."
            ),
            demoType = DemoType.PRIVACY_SCREEN
        ),
        PhoneFeature(
            id = 44,
            titleFa = "حالت شب فوق‌تاریک کمتر از حداقل نور گوشی",
            titleEn = "Ultra AMOLED Extra Dim",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "محافظ چشم",
            summaryFa = "نور صفحه را حتی ۱۰ برابر کمتر از حداقل نور مجاز گوشی کم می‌کند تا زیر پتو چشم نسوزد.",
            tutorialSteps = listOf(
                "فیلتر فوق‌تاریک را در تاریکی مطلق روشن کنید.",
                "اسلایدر تاریکی را به میزان دلخواه بکشید.",
                "چشم بدون خستگی و سردرد به مطالعه ادامه می‌دهد."
            ),
            demoType = DemoType.EXTRA_DIM_OLED
        ),
        PhoneFeature(
            id = 45,
            titleFa = "کولیس و خط‌کش میلی‌متری لمسی",
            titleEn = "Digital Screen Caliper",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "ابزار مهندسی",
            summaryFa = "پیچ یا شیء کوچک را روی نمایشگر بگذارید؛ با دو خط‌کش لمسی نئونی قطر و طول دقیق به میلی‌متر حساب می‌شود.",
            tutorialSteps = listOf(
                "قطعه را روی نمایشگر گوشی بگذارید.",
                "دو فک متحرک کولیس را با دو انگشت مماس بر قطعه قرار دهید.",
                "اندازه دقیق به میلی‌متر روی صفحه نشان داده می‌شود."
            ),
            demoType = DemoType.SCREEN_CALIPER
        ),
        PhoneFeature(
            id = 46,
            titleFa = "تسبیح و شمارنده نامحسوس جیبی",
            titleEn = "Silent Pocket Haptic Clicker",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "ذکرشمار هپتیک",
            summaryFa = "گوشی توی جیب است؛ با هر بار فشردن کلید ولوم، بدون نگاه کردن به صفحه با ویبره هپتیک شمارش می‌کند.",
            tutorialSteps = listOf(
                "شمارنده جیبی را فعال کرده و گوشی را در جیب بگذارید.",
                "دکمه ولوم بالا را برای هر شماره فشار دهید.",
                "در هر ده شماره، یک ویبره خاص ضربانی وضعیت را اعلام می‌کند."
            ),
            demoType = DemoType.POCKET_CLICKER
        ),
        PhoneFeature(
            id = 47,
            titleFa = "امواج فراصوت دورکننده پشه و حشرات",
            titleEn = "Anti-Mosquito Ultrasonic Frequency",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "دفع پشه",
            summaryFa = "پخش فرکانس‌های صوتی بالای ۱۸ کیلوهرتز که برای گوش انسان نامحسوس ولی برای حشرات آزاردهنده است.",
            tutorialSteps = listOf(
                "فرکانس دورکننده حشرات را روشن کنید.",
                "محدوده فرکانس (۱۸ تا ۲۲ کیلوهرتز) را انتخاب کنید.",
                "در کمپ و شب‌های تابستان گوشی را نزدیک خود بگذارید."
            ),
            demoType = DemoType.ANTI_MOSQUITO
        ),
        PhoneFeature(
            id = 48,
            titleFa = "چشمک زدن فلاش دوربین هنگام زنگ به سبک آیفون",
            titleEn = "Flash Notification on Call",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "فلش هشدار",
            summaryFa = "هنگام زنگ خوردن یا دریافت پیام در حالت سایلنت، فلاش پشت گوشی با ریتم‌های شیک چشمک می‌زند.",
            tutorialSteps = listOf(
                "فلاش اعلان را فعال کنید.",
                "ریتم چشمک‌زن (پالس سریع یا ضربان قلب) را تعیین کنید.",
                "حتی در محیط شلوغ یا سایلنت هیچ تماسی را از دست ندهید."
            ),
            demoType = DemoType.FLASH_ON_CALL
        ),
        PhoneFeature(
            id = 49,
            titleFa = "زلزله‌سنج و لرزه‌نگار زنده ریشتر",
            titleEn = "Seismograph Ground Vibration",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "شتاب‌سنج دقیق",
            summaryFa = "گوشی را روی میز یا زمین بگذارید؛ کوچک‌ترین ارتعاشات را با نمودار زنده موج و ضریب ریشتر ثبت می‌کند.",
            tutorialSteps = listOf(
                "گوشی را روی یک سطح صاف و بدون حرکت بگذارید.",
                "دکمه کالیبره و شروع رصد را لمس کنید.",
                "هر ضربه یا لرزش سطح بلافاصله به شکل موج لرزه‌نگار رسم می‌شود."
            ),
            demoType = DemoType.SEISMOGRAPH_RECORDER
        ),
        PhoneFeature(
            id = 50,
            titleFa = "فلزیاب و ردیاب مغناطیسی سیم‌های برق",
            titleEn = "Magnetic Metal & EMF Finder",
            category = FeatureCategory.SECURITY_TOOLS,
            badgeText = "سنسور مگنتومتر",
            summaryFa = "تبدیل سنسور قطب‌نما به ردیاب فلزات و سیم‌های برق پشت دیوار با بوق هشدار راداری.",
            tutorialSteps = listOf(
                "فلزیاب را فعال کنید.",
                "گوشی را به آرامی به دیوار یا شیء فلزی نزدیک کنید.",
                "با افزایش میدان مغناطیسی، عقربه نئونی پر شده و بوق ممتد می‌زند."
            ),
            demoType = DemoType.MAGNETIC_METAL_FINDER
        )
    )

    fun getFeature(id: Int): PhoneFeature {
        return allFeatures.find { it.id == id } ?: allFeatures.first()
    }

    fun getFeaturesByCategory(category: FeatureCategory): List<PhoneFeature> {
        return allFeatures.filter { it.category == category }
    }
}
