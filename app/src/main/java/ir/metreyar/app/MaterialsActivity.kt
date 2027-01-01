package ir.metreyar.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.text.InputType
import org.json.JSONArray
import org.json.JSONObject
import java.text.DecimalFormat

class MaterialsActivity : Activity() {
    private val navy = Color.rgb(19,38,62)
    private val teal = Color.rgb(0,137,123)
    private val df = DecimalFormat("#,##0.###")
    private lateinit var body: LinearLayout
    private var projectId = ""
    private var projectName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectId = intent.getStringExtra("project_id") ?: ""
        projectName = intent.getStringExtra("project_name") ?: "پروژه"
        showMaterials()
    }

    private fun materials(): JSONArray {
        val raw = getSharedPreferences("metreyar_materials", MODE_PRIVATE)
            .getString("project_$projectId", "[]") ?: "[]"
        return try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
    }

    private fun save(rows: JSONArray) {
        getSharedPreferences("metreyar_materials", MODE_PRIVATE).edit()
            .putString("project_$projectId", rows.toString()).apply()
    }

    private fun page(subtitle: String) {
        val root = LinearLayout(this).apply {
            orientation = 1
            setPadding(18, 16, 18, 20)
            setBackgroundColor(Color.rgb(246,248,251))
        }
        root.addView(label("جدول مصالح پروژه", 23f, Color.WHITE, true).apply {
            setPadding(12,18,12,18); setBackgroundColor(navy)
        })
        root.addView(label(projectName + "\n" + subtitle, 13f, Color.DKGRAY).apply {
            setPadding(4,12,4,14)
        })
        val scroll = ScrollView(this)
        body = LinearLayout(this).apply { orientation = 1 }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
        window.statusBarColor = navy
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color); gravity = Gravity.RIGHT
            textDirection = android.view.View.TEXT_DIRECTION_RTL
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

    private fun button(caption: String, action: () -> Unit) =
        Button(this).apply {
            text = caption; setTextColor(Color.WHITE); setBackgroundColor(teal)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(-1,52).apply { bottomMargin = 10 }
        }

    private fun showMaterials() {
        val rows = materials()
        page("مقادیر مصرف مصالح را بر اساس نقشه، مشخصات فنی یا دستورالعمل معتبر وارد کنید.")
        body.addView(button("＋ افزودن مصالح دستی") { editMaterial(-1) })
        body.addView(button("محاسبه مصرف از ردیف متره") { calculateFromTakeoff() })
        body.addView(label("مبنای محاسبه: مقدار پایه × (۱ + درصد پرت ÷ ۱۰۰)", 14f, navy, true)
            .apply { setPadding(2,8,2,12) })
        if (rows.length() == 0) {
            body.addView(label("هنوز مصالحی ثبت نشده است.\nبرای شروع، نام مصالح، واحد، مقدار پایه و درصد پرت را وارد کنید.", 14f, Color.DKGRAY))
        }
        for (i in 0 until rows.length()) {
            val item = rows.getJSONObject(i)
            val base = item.optDouble("base")
            val waste = item.optDouble("waste")
            val total = base * (1.0 + waste / 100.0)
            val wasteQty = total - base
            val unitName = item.optString("unit")
            val card = LinearLayout(this).apply {
                orientation = 1; setPadding(14,12,14,12); setBackgroundColor(Color.WHITE); elevation = 2f
            }
            card.addView(label(item.optString("name"),17f,navy,true))
            card.addView(label("مقدار پایه: " + df.format(base) + " " + unitName,14f,Color.DKGRAY))
            card.addView(label("پرت: " + df.format(waste) + "٪  |  مقدار پرت: " + df.format(wasteQty) + " " + unitName,13f,Color.DKGRAY))
            card.addView(label("مقدار نهایی موردنیاز: " + df.format(total) + " " + unitName,15f,teal,true)
                .apply { setPadding(0,6,0,8) })
            if (item.has("source_name")) {
                card.addView(label("مبنای متره: " + item.optString("source_name") + " | ضریب مصرف: " + df.format(item.optDouble("coefficient")),12f,Color.DKGRAY))
            }
            card.addView(button("ویرایش مصالح") { editMaterial(i) })
            card.addView(button("حذف مصالح") { confirmDelete(i) })
            body.addView(card, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = 10 })
        }
        body.addView(button("بازگشت به پروژه") { finish() })
    }

    private fun calculateFromTakeoff() {
        val projectsRaw = getSharedPreferences("metreyar_data", MODE_PRIVATE)
            .getString("projects", "[]") ?: "[]"
        val projects = try { JSONArray(projectsRaw) } catch (_: Exception) { JSONArray() }
        var selectedProject: JSONObject? = null
        for (i in 0 until projects.length()) {
            val p = projects.getJSONObject(i)
            if (p.optString("id") == projectId) selectedProject = p
        }
        val takeoffs = selectedProject?.optJSONArray("items") ?: JSONArray()
        if (takeoffs.length() == 0) {
            Toast.makeText(this, "ابتدا در همین پروژه حداقل یک ردیف متره ثبت کن.", Toast.LENGTH_LONG).show()
            return
        }
        val descriptions = ArrayList<String>()
        for (i in 0 until takeoffs.length()) {
            val row = takeoffs.getJSONObject(i)
            descriptions.add(row.optString("name") + " — " +
                df.format(row.optDouble("qty")) + " " + row.optString("unit"))
        }
        val panel = LinearLayout(this).apply {
            orientation = 1
            setPadding(18, 8, 18, 0)
        }
        val source = Spinner(this).apply {
            adapter = ArrayAdapter(this@MaterialsActivity,
                android.R.layout.simple_spinner_dropdown_item, descriptions)
        }
        val materialName = EditText(this).apply { hint = "نام مصالح؛ مثال: سیمان" }
        val coefficient = EditText(this).apply {
            hint = "ضریب مصرف به ازای یک واحد متره"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val waste = EditText(this).apply {
            hint = "درصد پرت"
            setText("0")
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val units = listOf("کیلوگرم","تن","کیسه","مترمکعب","مترمربع","متر","عدد","شاخه","لیتر")
        val unit = Spinner(this).apply {
            adapter = ArrayAdapter(this@MaterialsActivity,
                android.R.layout.simple_spinner_dropdown_item, units)
        }
        panel.addView(label("ردیف متره مبنا", 13f, navy, true))
        panel.addView(source)
        panel.addView(materialName)
        panel.addView(label("مثال: اگر هر مترمکعب بتن به ۳۵۰ کیلوگرم سیمان نیاز دارد، ضریب را ۳۵۰ وارد کن.", 12f, Color.DKGRAY))
        panel.addView(coefficient)
        panel.addView(label("واحد ضریب باید با واحد مصالح انتخابی یکسان باشد.", 12f, Color.DKGRAY))
        panel.addView(unit)
        panel.addView(waste)
        android.app.AlertDialog.Builder(this)
            .setTitle("محاسبه مصرف مصالح از متره")
            .setMessage("مقدار متره × ضریب مصرف = مقدار پایه مصالح؛ سپس درصد پرت اعمال می‌شود.")
            .setView(panel)
            .setPositiveButton("محاسبه و ثبت") { _, _ ->
                try {
                    val rowIndex = source.selectedItemPosition
                    require(rowIndex in 0 until takeoffs.length()) { "ردیف متره را انتخاب کن." }
                    val title = materialName.text.toString().trim()
                    require(title.isNotEmpty()) { "نام مصالح را وارد کن." }
                    val factor = parse(coefficient.text.toString())
                    require(factor > 0.0) { "ضریب مصرف باید بیشتر از صفر باشد." }
                    val wastePercent = parse(waste.text.toString())
                    require(wastePercent in 0.0..100.0) { "درصد پرت باید بین صفر تا ۱۰۰ باشد." }
                    val takeoff = takeoffs.getJSONObject(rowIndex)
                    val takeoffQty = takeoff.optDouble("qty")
                    val baseQty = takeoffQty * factor
                    require(baseQty.isFinite() && baseQty > 0.0) { "حاصل محاسبه معتبر نیست." }
                    val record = JSONObject()
                        .put("name", title)
                        .put("base", baseQty)
                        .put("unit", unit.selectedItem.toString())
                        .put("waste", wastePercent)
                        .put("source_name", takeoff.optString("name"))
                        .put("source_qty", takeoffQty)
                        .put("source_unit", takeoff.optString("unit"))
                        .put("coefficient", factor)
                    val current = materials()
                    current.put(record)
                    save(current)
                    showMaterials()
                    Toast.makeText(this, "مصرف مصالح محاسبه و ثبت شد.", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(this, e.message ?: "اطلاعات واردشده معتبر نیست.", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun editMaterial(index: Int) {
        val old = if (index >= 0) materials().optJSONObject(index) else null
        val panel = LinearLayout(this).apply { orientation = 1; setPadding(18,8,18,0) }
        val name = EditText(this).apply { hint = "نام مصالح؛ مثال: میلگرد"; setText(old?.optString("name") ?: "") }
        val base = EditText(this).apply {
            hint = "مقدار پایه"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            if (old != null) setText(old.optDouble("base").toString())
        }
        val waste = EditText(this).apply {
            hint = "درصد پرت (در صورت نیاز)"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(old?.optDouble("waste",0.0)?.toString() ?: "0")
        }
        val units = listOf("کیلوگرم","تن","کیسه","مترمکعب","مترمربع","متر","عدد","شاخه","لیتر")
        val unit = Spinner(this).apply {
            adapter = ArrayAdapter(this@MaterialsActivity, android.R.layout.simple_spinner_dropdown_item, units)
            val current = old?.optString("unit") ?: "کیلوگرم"
            setSelection(units.indexOf(current).coerceAtLeast(0))
        }
        panel.addView(name); panel.addView(base); panel.addView(unit); panel.addView(waste)
        android.app.AlertDialog.Builder(this)
            .setTitle(if (old == null) "ثبت مصالح" else "ویرایش مصالح")
            .setMessage("مقدار پایه را خودت از نقشه یا منبع فنی معتبر وارد کن؛ برنامه فقط محاسبه را انجام می‌دهد.")
            .setView(panel)
            .setPositiveButton("ذخیره") { _, _ ->
                try {
                    val title = name.text.toString().trim()
                    val quantity = parse(base.text.toString())
                    val wastePercent = parse(waste.text.toString())
                    require(title.isNotEmpty()) { "نام مصالح را وارد کنید." }
                    require(quantity > 0.0) { "مقدار پایه باید بیشتر از صفر باشد." }
                    require(wastePercent in 0.0..100.0) { "درصد پرت باید بین صفر تا ۱۰۰ باشد." }
                    val currentRows = materials()
                    val record = JSONObject()
                        .put("name", title)
                        .put("base", quantity)
                        .put("unit", unit.selectedItem.toString())
                        .put("waste", wastePercent)
                    if (index >= 0 && index < currentRows.length()) currentRows.put(index, record) else currentRows.put(record)
                    save(currentRows)
                    showMaterials()
                } catch (e: Exception) {
                    Toast.makeText(this, e.message ?: "اطلاعات نامعتبر است.", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun confirmDelete(index: Int) {
        android.app.AlertDialog.Builder(this)
            .setMessage("این ردیف مصالح حذف شود؟")
            .setPositiveButton("حذف") { _, _ ->
                val old = materials()
                val next = JSONArray()
                for (i in 0 until old.length()) if (i != index) next.put(old.getJSONObject(i))
                save(next)
                showMaterials()
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun parse(raw: String): Double {
        val s = raw.trim()
            .replace('۰','0').replace('۱','1').replace('۲','2').replace('۳','3').replace('۴','4')
            .replace('۵','5').replace('۶','6').replace('۷','7').replace('۸','8').replace('۹','9')
            .replace('٫','.').replace(',','.')
        val value = s.toDoubleOrNull() ?: throw IllegalArgumentException("عدد را درست وارد کنید.")
        require(value.isFinite() && value >= 0.0) { "عدد نامعتبر است." }
        return value
    }
}