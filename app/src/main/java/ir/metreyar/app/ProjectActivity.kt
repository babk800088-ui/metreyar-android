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

class ProjectActivity : Activity() {
    private val navy=Color.rgb(19,38,62)
    private val teal=Color.rgb(0,137,123)
    private val df=DecimalFormat("#,##0.###")
    private lateinit var body: LinearLayout
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); window.statusBarColor=navy; showProjects() }
    private fun data():JSONArray {
        val raw=getSharedPreferences("metreyar_data",MODE_PRIVATE).getString("projects","[]") ?: "[]"
        return try { JSONArray(raw) } catch (_:Exception) { JSONArray() }
    }
    private fun save(a:JSONArray) { getSharedPreferences("metreyar_data",MODE_PRIVATE).edit().putString("projects",a.toString()).apply() }
    private fun page(title:String, sub:String) {
        val root=LinearLayout(this).apply { orientation=1; setPadding(18,16,18,20); setBackgroundColor(Color.rgb(246,248,251)) }
        root.addView(txt(title,23f,Color.WHITE,true).apply { setPadding(12,18,12,18); setBackgroundColor(navy) })
        root.addView(txt(sub,13f,Color.DKGRAY).apply { setPadding(4,12,4,14) })
        val scroll=ScrollView(this); body=LinearLayout(this).apply { orientation=1 }; scroll.addView(body)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f)); setContentView(root)
    }
    private fun btn(caption:String, action:()->Unit)=Button(this).apply {
        text=caption; setTextColor(Color.WHITE); setBackgroundColor(teal); setOnClickListener { action() }
        layoutParams=LinearLayout.LayoutParams(-1,52).apply { bottomMargin=12 }
    }
    private fun txt(s:String,size:Float,color:Int,bold:Boolean=false)=TextView(this).apply {
        text=s; textSize=size; setTextColor(color); gravity=Gravity.RIGHT
        textDirection=android.view.View.TEXT_DIRECTION_RTL
        if(bold) setTypeface(typeface,android.graphics.Typeface.BOLD)
    }
    private fun showProjects() {
        page("مدیریت پروژه‌ها","پروژه‌ها و ردیف‌های متره به‌صورت آفلاین ذخیره می‌شوند.")
        body.addView(btn("＋ ایجاد پروژه جدید") { createProject() })
        val a=data()
        if(a.length()==0) body.addView(txt("هنوز پروژه‌ای ثبت نشده است.",15f,Color.DKGRAY))
        for(i in 0 until a.length()) {
            val p=a.getJSONObject(i); val id=p.optString("id")
            val card=LinearLayout(this).apply { orientation=1; setPadding(14,14,14,14); setBackgroundColor(Color.WHITE); elevation=3f }
            card.addView(txt(p.optString("name"),18f,navy,true))
            card.addView(txt((p.optJSONArray("items")?.length() ?: 0).toString()+" ردیف متره",13f,Color.DKGRAY))
            card.setOnClickListener { showProject(id) }
            body.addView(card,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=12 })
        }
        body.addView(btn("بازگشت به ابزارهای محاسباتی") { finish() })
    }
    private fun createProject() {
        val field=EditText(this).apply { hint="نام پروژه" }
        android.app.AlertDialog.Builder(this).setTitle("پروژه جدید").setView(field)
            .setPositiveButton("ایجاد") { _,_ ->
                val name=field.text.toString().trim()
                if(name.isNotEmpty()) { val a=data(); a.put(JSONObject().put("id",System.currentTimeMillis().toString()).put("name",name).put("items",JSONArray())); save(a); showProjects() }
                else Toast.makeText(this,"نام پروژه را وارد کنید.",Toast.LENGTH_SHORT).show()
            }.setNegativeButton("انصراف",null).show()
    }
    private fun showProject(id:String) {
        val a=data(); var p:JSONObject?=null
        for(i in 0 until a.length()) if(a.getJSONObject(i).optString("id")==id) p=a.getJSONObject(i)
        if(p==null) { showProjects(); return }
        val rows=p!!.optJSONArray("items") ?: JSONArray()
        page(p!!.optString("name"),"ریز‌متره پروژه - "+rows.length()+" ردیف")
        body.addView(btn("＋ افزودن ردیف متره") { addRow(id) })
        val sums=linkedMapOf<String,Double>()
        for(i in 0 until rows.length()) {
            val r=rows.getJSONObject(i); val unit=r.optString("unit")
            sums[unit]=(sums[unit] ?: 0.0)+r.optDouble("qty")
            val card=LinearLayout(this).apply { orientation=1; setPadding(12,10,12,10); setBackgroundColor(Color.WHITE) }
            card.addView(txt(r.optString("name"),16f,navy,true))
            card.addView(txt(df.format(r.optDouble("qty"))+" "+unit,14f,Color.DKGRAY))
            card.addView(btn("حذف این ردیف") { removeRow(id,i) })
            body.addView(card,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=9 })
        }
        body.addView(txt("جمع مقادیر به تفکیک واحد",17f,navy,true).apply { setPadding(2,14,2,8) })
        if(sums.isEmpty()) body.addView(txt("هنوز ردیفی اضافه نشده است.",14f,Color.DKGRAY))
        sums.forEach { (unit,total) -> body.addView(txt("• "+df.format(total)+" "+unit,15f,Color.DKGRAY)) }
        body.addView(btn("حذف کل پروژه") {
            android.app.AlertDialog.Builder(this).setMessage("پروژه و ردیف‌های آن حذف شود؟")
                .setPositiveButton("حذف") { _,_ -> removeProject(id) }.setNegativeButton("انصراف",null).show()
        })
        body.addView(btn("بازگشت به فهرست پروژه‌ها") { showProjects() })
    }
    private fun addRow(id:String) {
        val panel=LinearLayout(this).apply { orientation=1; setPadding(18,8,18,0) }
        val name=EditText(this).apply { hint="شرح آیتم؛ مانند بتن فونداسیون" }
        val qty=EditText(this).apply { hint="مقدار"; inputType=InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val unit=Spinner(this).apply { adapter=ArrayAdapter(this@ProjectActivity,android.R.layout.simple_spinner_dropdown_item,listOf("مترمکعب","مترمربع","متر","کیلوگرم","تن","عدد","دستگاه")) }
        panel.addView(name); panel.addView(qty); panel.addView(unit)
        android.app.AlertDialog.Builder(this).setTitle("افزودن ردیف متره").setView(panel)
            .setPositiveButton("ذخیره") { _,_ ->
                try {
                    val title=name.text.toString().trim(); val amount=parse(qty.text.toString())
                    require(title.isNotEmpty()) { "شرح آیتم را وارد کنید." }; require(amount>0) { "مقدار باید بزرگ‌تر از صفر باشد." }
                    val a=data()
                    for(i in 0 until a.length()) { val p=a.getJSONObject(i); if(p.optString("id")==id) {
                        val items=p.optJSONArray("items") ?: JSONArray()
                        items.put(JSONObject().put("name",title).put("qty",amount).put("unit",unit.selectedItem.toString())); p.put("items",items)
                    } }
                    save(a); showProject(id)
                } catch(e:Exception) { Toast.makeText(this,e.message ?: "اطلاعات نامعتبر است.",Toast.LENGTH_LONG).show() }
            }.setNegativeButton("انصراف",null).show()
    }
    private fun removeRow(id:String,index:Int) {
        val a=data()
        for(i in 0 until a.length()) { val p=a.getJSONObject(i); if(p.optString("id")==id) {
            val old=p.optJSONArray("items") ?: JSONArray(); val next=JSONArray()
            for(j in 0 until old.length()) if(j!=index) next.put(old.getJSONObject(j))
            p.put("items",next)
        } }
        save(a); showProject(id)
    }
    private fun removeProject(id:String) {
        val old=data(); val next=JSONArray()
        for(i in 0 until old.length()) if(old.getJSONObject(i).optString("id")!=id) next.put(old.getJSONObject(i))
        save(next); showProjects()
    }
    private fun parse(raw:String):Double {
        val s=raw.trim().replace('۰','0').replace('۱','1').replace('۲','2').replace('۳','3').replace('۴','4')
            .replace('۵','5').replace('۶','6').replace('۷','7').replace('۸','8').replace('۹','9').replace('٫','.').replace(',','.')
        val v=s.toDoubleOrNull() ?: throw IllegalArgumentException("مقدار را به‌درستی وارد کنید.")
        require(v.isFinite() && v>=0) { "مقدار نامعتبر است." }; return v
    }
}