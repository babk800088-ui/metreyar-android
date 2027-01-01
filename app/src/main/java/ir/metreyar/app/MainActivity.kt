package ir.metreyar.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.DecimalFormat
import kotlin.math.PI

class MainActivity : Activity() {
    private val navy = Color.rgb(19, 38, 62)
    private val teal = Color.rgb(0, 137, 123)
    private val ink = Color.rgb(35, 48, 62)
    private val muted = Color.rgb(105, 119, 134)
    private val df = DecimalFormat("#,##0.###")
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        showHome()
    }

    private fun base(title: String, subtitle: String): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(246, 248, 251))
            setPadding(dp(18), dp(18), dp(18), dp(24))
        }
        root.addView(text(title, 25f, Color.WHITE, true).apply { setPadding(dp(4), dp(16), dp(4), dp(4)) }.also {
            it.setBackgroundColor(navy)
        }, LinearLayout.LayoutParams(-1, dp(65)))
        root.addView(text(subtitle, 13f, muted, false).apply { setPadding(dp(4), dp(12), dp(4), dp(18)) })
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        return root
    }

    private fun showHome() {
        val root = base("متره‌یار حرفه‌ای", "ابزار محاسبات و برآورد ساختمان • نسخه ۱")
        content.addView(card("مدیریت پروژه و ریزمتره", "ثبت پروژه، افزودن ردیف متره و مشاهده جمع مقادیر", "ذخیره آفلاین روی گوشی") { startActivity(Intent(this, ProjectActivity::class.java)) })
        content.addView(card("محاسبه حجم بتن", "حجم دال، فونداسیون، تیر و ستون", "ورود طول، عرض و ضخامت / ارتفاع") { showConcrete() })
        content.addView(card("وزن میلگرد", "محاسبه وزن تقریبی میلگرد بر اساس قطر و طول", "فرمول استاندارد وزن واحد طول") { showRebar() })
        content.addView(card("حجم استوانه و چاه", "محاسبه حجم مقاطع دایره‌ای", "بر اساس قطر و عمق") { showCylinder() })
        content.addView(card("حجم خاک‌برداری", "محاسبه حجم گود یا ترانشه مستطیلی", "طول × عرض × عمق") { showExcavation() })
        content.addView(card("سطح اندود و گچ‌کاری", "محاسبه مساحت سطوح دیوار", "طول × ارتفاع − بازشوها") { showPlaster() })
        content.addView(card("حجم دیوارچینی", "برآورد حجم هندسی دیوار", "طول × ارتفاع × ضخامت − بازشوها") { showMasonry() })
        content.addView(card("راهنمای ضرایب", "فرض‌ها و فرمول‌های استفاده‌شده در محاسبات", "مقادیر تقریبی؛ کنترل با نقشه و مشخصات پروژه الزامی است") { showGuide() })
        content.addView(card("تنظیم ضرایب برآورد", "درصد پرت بتن و اضافه خاک‌برداری را متناسب با پروژه تنظیم کنید", "ذخیره تنظیمات روی همین گوشی") { showFactors() })
        content.addView(text("محاسبات در همین گوشی انجام می‌شوند و برای استفاده از ابزارها اینترنت لازم نیست.", 13f, muted).apply { setPadding(4, dp(18), 4, 4) })
        setContentView(root)
    }

    private fun card(title: String, desc: String, hint: String, action: () -> Unit): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(Color.WHITE)
            elevation = dp(2).toFloat()
        }
        box.addView(text(title, 18f, navy, true))
        box.addView(text(desc, 14f, ink).apply { setPadding(0, dp(7), 0, dp(3)) })
        box.addView(text(hint, 12f, muted))
        box.setOnClickListener { action() }
        val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
        box.layoutParams = lp
        return box
    }

    private fun showConcrete() {
        calculator("محاسبه حجم بتن", "حجم = طول × عرض × ضخامت یا ارتفاع",
            listOf("طول (متر)", "عرض (متر)", "ضخامت / ارتفاع (متر)"),
            "محاسبه حجم") { v ->
            require(v.all { it > 0 }) { "ابعاد بتن باید بزرگ‌تر از صفر باشند." }
            val volume = v[0] * v[1] * v[2]
            "حجم خالص بتن: ${df.format(volume)} مترمکعب\nبا ۵٪ پرت پیشنهادی: ${df.format(volume * 1.05)} مترمکعب"
        }
    }

    private fun showRebar() {
        calculator("محاسبه وزن میلگرد", "وزن تقریبی هر متر = قطر² ÷ ۱۶۲",
            listOf("قطر میلگرد (میلی‌متر)", "طول هر شاخه / قطعه (متر)", "تعداد شاخه"),
            "محاسبه وزن") { v ->
            require(v[0] > 0 && v[1] > 0 && v[2] > 0) { "همه مقادیر باید بزرگ‌تر از صفر باشند." }
            val unit = v[0] * v[0] / 162.0
            val total = unit * v[1] * v[2]
            "وزن واحد طول: ${df.format(unit)} کیلوگرم بر متر\nوزن کل: ${df.format(total)} کیلوگرم\nوزن کل: ${df.format(total / 1000)} تن"
        }
    }

    private fun showCylinder() {
        calculator("حجم استوانه / چاه", "حجم = π × (قطر ÷ ۲)² × عمق",
            listOf("قطر (متر)", "عمق / ارتفاع (متر)"),
            "محاسبه حجم") { v ->
            require(v[0] > 0 && v[1] > 0) { "قطر و عمق باید بزرگ‌تر از صفر باشند." }
            val volume = PI * (v[0] / 2) * (v[0] / 2) * v[1]
            "حجم: ${df.format(volume)} مترمکعب\nبا ۵٪ پرت پیشنهادی: ${df.format(volume * 1.05)} مترمکعب"
        }
    }

    private fun showExcavation() {
        calculator("حجم خاک‌برداری", "حجم هندسی = طول × عرض × عمق",
            listOf("طول (متر)", "عرض (متر)", "عمق متوسط (متر)"), "محاسبه حجم") { v ->
            require(v.all { it > 0 }) { "طول، عرض و عمق باید بزرگ‌تر از صفر باشند." }
            val volume = v[0] * v[1] * v[2]
            "حجم هندسی خاک‌برداری: ${df.format(volume)} مترمکعب\nحجم با ۱۰٪ اضافه پیشنهادی برای برآورد اولیه: ${df.format(volume * 1.10)} مترمکعب\nتورم خاک و شیب جداره‌ها باید جداگانه محاسبه شود."
        }
    }

    private fun showPlaster() {
        calculator("سطح اندود و گچ‌کاری", "مساحت خالص = طول × ارتفاع − مجموع مساحت بازشوها",
            listOf("طول دیوار (متر)", "ارتفاع دیوار (متر)", "مجموع مساحت در و پنجره (مترمربع)"), "محاسبه مساحت") { v ->
            require(v[0] > 0 && v[1] > 0 && v[2] >= 0) { "ابعاد دیوار باید مثبت و مساحت بازشوها نمی‌تواند منفی باشد." }
            val gross = v[0] * v[1]
            val net = gross - v[2]
            require(net >= 0) { "مساحت بازشوها نمی‌تواند از مساحت کل دیوار بیشتر باشد." }
            "مساحت ناخالص: ${df.format(gross)} مترمربع\nمساحت خالص قابل اندود: ${df.format(net)} مترمربع"
        }
    }

    private fun showMasonry() {
        calculator("حجم دیوارچینی", "حجم خالص = طول × ارتفاع × ضخامت − حجم بازشوها",
            listOf("طول دیوار (متر)", "ارتفاع دیوار (متر)", "ضخامت دیوار (متر)", "حجم بازشوها (مترمکعب)"), "محاسبه حجم") { v ->
            require(v[0] > 0 && v[1] > 0 && v[2] > 0 && v[3] >= 0) { "ابعاد دیوار باید مثبت و حجم بازشوها نمی‌تواند منفی باشد." }
            val gross = v[0] * v[1] * v[2]
            val net = gross - v[3]
            require(net >= 0) { "حجم بازشوها نمی‌تواند از حجم کل دیوار بیشتر باشد." }
            "حجم ناخالص دیوار: ${df.format(gross)} مترمکعب\nحجم خالص دیوارچینی: ${df.format(net)} مترمکعب"
        }
    }
    private fun calculator(title: String, formula: String, labels: List<String>, button: String, calculate: (List<Double>) -> String) {
        val root = base(title, formula)
        val fields = labels.map { label ->
            val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            wrap.addView(text(label, 14f, ink, true))
            val input = EditText(this).apply {
                hint = "مقدار را وارد کنید"
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                textSize = 16f
                setSingleLine(true)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                setBackgroundColor(Color.WHITE)
            }
            wrap.addView(input, LinearLayout.LayoutParams(-1, dp(52)))
            content.addView(wrap, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
            input
        }
        val result = text("نتیجه محاسبه اینجا نمایش داده می‌شود.", 15f, ink, true).apply {
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(Color.WHITE)
        }
        val calc = Button(this).apply {
            text = button
            setTextColor(Color.WHITE)
            setBackgroundColor(teal)
            setOnClickListener {
                try {
                    val values = fields.map { parseNumber(it.text.toString()) }
                    val answer = calculate(values)
                    result.text = answer
                } catch (e: Exception) {
                    result.text = e.message ?: "مقادیر واردشده را بررسی کنید."
                }
            }
        }
        content.addView(calc, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(14) })
        content.addView(result)
        content.addView(backButton())
        setContentView(root)
    }

    private fun concreteWaste() = getSharedPreferences("metreyar_settings", MODE_PRIVATE).getFloat("concrete_waste", 5f).toDouble()
    private fun cylinderWaste() = getSharedPreferences("metreyar_settings", MODE_PRIVATE).getFloat("cylinder_waste", 5f).toDouble()
    private fun excavationExtra() = getSharedPreferences("metreyar_settings", MODE_PRIVATE).getFloat("excavation_extra", 10f).toDouble()

    private fun showFactors() {
        val root = base("تنظیم ضرایب برآورد", "ضرایب فقط برای برآورد اولیه‌اند؛ مقادیر را با شرایط واقعی کارگاه تطبیق دهید.")
        fun field(label: String, value: Double): EditText {
            content.addView(text(label, 14f, ink, true).apply { setPadding(0, dp(8), 0, dp(5)) })
            return EditText(this).apply {
                setText(value.toString())
                hint = "درصد"
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                setSingleLine(true)
                textSize = 16f
                setPadding(dp(12), dp(10), dp(12), dp(10))
                setBackgroundColor(Color.WHITE)
                content.addView(this, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(12) })
            }
        }
        val concrete = field("درصد پرت بتن (پیش‌فرض ۵٪)", concreteWaste())
        val cylinder = field("درصد اضافه حجم استوانه / چاه (پیش‌فرض ۵٪)", cylinderWaste())
        val excavation = field("درصد اضافه برآورد خاک‌برداری (پیش‌فرض ۱۰٪)", excavationExtra())
        content.addView(text("این درصدها قیمت یا مقدار قطعی اجرا نیستند. تورم خاک، شیب جداره، روش حمل و شرایط بتن‌ریزی باید جداگانه بررسی شوند.", 13f, muted).apply { setPadding(0, dp(8), 0, dp(12)) })
        content.addView(Button(this).apply {
            text = "ذخیره ضرایب"
            setTextColor(Color.WHITE)
            setBackgroundColor(teal)
            setOnClickListener {
                try {
                    fun read(e: EditText): Float {
                        val n = parseNumber(e.text.toString())
                        require(n in 0.0..100.0) { "درصد باید بین صفر تا ۱۰۰ باشد." }
                        return n.toFloat()
                    }
                    getSharedPreferences("metreyar_settings", MODE_PRIVATE).edit()
                        .putFloat("concrete_waste", read(concrete))
                        .putFloat("cylinder_waste", read(cylinder))
                        .putFloat("excavation_extra", read(excavation))
                        .apply()
                    Toast.makeText(this@MainActivity, "ضرایب ذخیره شدند.", Toast.LENGTH_SHORT).show()
                    showHome()
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, e.message ?: "درصدها را بررسی کنید.", Toast.LENGTH_LONG).show()
                }
            }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(12) })
        content.addView(backButton())
        setContentView(root)
    }

    private fun showGuide() {
        val root = base("راهنمای محاسبات", "فرمول‌ها و محدودیت‌های فنی")
        val notes = listOf(
            "بتن: حجم هندسی از حاصل‌ضرب ابعاد به دست می‌آید. پرت ۵٪ صرفاً مقدار پیشنهادی اولیه است و باید با شرایط اجرا اصلاح شود.",
            "میلگرد: وزن تقریبی هر متر بر حسب کیلوگرم از تقسیم مربع قطر بر ۱۶۲ محاسبه می‌شود. وزن نهایی خرید را با جدول وزنی کارخانه کنترل کنید.",
            "مقاطع دایره‌ای: حجم از رابطه πr²h محاسبه می‌شود.",
            "این نسخه جایگزین نقشه‌های مصوب، مشخصات فنی، مقررات ملی ساختمان یا تأیید مهندس مسئول نیست."
        )
        notes.forEach { content.addView(text("• $it", 15f, ink).apply { setPadding(dp(4), dp(8), dp(4), dp(14)) }) }
        content.addView(backButton())
        setContentView(root)
    }

    private fun backButton() = Button(this).apply {
        text = "بازگشت به صفحه اصلی"
        setOnClickListener { showHome() }
    }

    private fun parseNumber(raw: String): Double {
        val normalized = raw.trim()
            .replace('۰','0').replace('۱','1').replace('۲','2').replace('۳','3').replace('۴','4')
            .replace('۵','5').replace('۶','6').replace('۷','7').replace('۸','8').replace('۹','9')
            .replace('٫','.').replace(',','.')
        val value = normalized.toDoubleOrNull() ?: throw IllegalArgumentException("لطفاً همه مقادیر را به‌درستی وارد کنید.")
        if (!value.isFinite() || value < 0) throw IllegalArgumentException("مقادیر نمی‌توانند منفی باشند.")
        return value
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        gravity = Gravity.RIGHT
        textDirection = View.TEXT_DIRECTION_RTL
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
