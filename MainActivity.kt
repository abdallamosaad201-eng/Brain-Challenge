package com.brainchallenge.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import org.json.JSONArray

data class Q(val cat:String,val en:String,val ar:String,val optsEn:List<String>,val optsAr:List<String>,val answer:Int,val expEn:String,val expAr:String)
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); MobileAds.initialize(this){}
 val a=JSONArray(assets.open("questions.json").bufferedReader().readText())
 val qs=(0 until a.length()).map{ i-> val o=a.getJSONObject(i)
 fun strings(k:String)=(0 until o.getJSONArray(k).length()).map{o.getJSONArray(k).getString(it)}
 Q(o.getString("category"),o.getString("question_en"),o.getString("question_ar"),strings("options_en"),strings("options_ar"),o.getInt("answer"),o.getString("explanation_en"),o.getString("explanation_ar"))}
 setContent { Game(qs) }
 }
}
@Composable fun Game(qs:List<Q>){
 var ar by remember{mutableStateOf(false)}; var cat by remember{mutableStateOf("All")}; var ix by remember{mutableIntStateOf(0)}
 var chosen by remember{mutableIntStateOf(-1)}; var score by remember{mutableIntStateOf(0)}; var done by remember{mutableIntStateOf(0)}
 val list=qs.filter{cat=="All"||it.cat==cat}; val q=list.getOrNull(ix)
 val bg=Color(0xFF11152A); val panel=Color(0xFF252B49); val accent=Color(0xFFAA96FF)
 MaterialTheme(colorScheme=darkColorScheme(primary=accent,background=bg,surface=panel)){
 Surface(Modifier.fillMaxSize(),color=bg){Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
 Column{Text("BRAIN CHALLENGE",color=accent);Text(if(ar)"اختبر ذكاءك" else "Train your brain",fontSize=25.sp,color=Color.White)}
 TextButton(onClick={ar=!ar}){Text(if(ar)"EN" else "عربي")}
 }
 Spacer(Modifier.height(14.dp)); Text((if(ar)"النقاط: " else "Score: ")+score+"   "+(if(ar)"الإجابات: " else "Answered: ")+done,color=Color.White)
 Spacer(Modifier.height(12.dp))
 Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf("All","Logic","Math","General").forEach{c->FilterChip(selected=cat==c,onClick={cat=c;ix=0;chosen=-1},label={Text(if(ar) when(c){"All"->"الكل";"Logic"->"منطق";"Math"->"رياضيات";else->"عام"} else c)})}}
 Spacer(Modifier.height(16.dp))
 if(q==null){Text(if(ar)"لا توجد أسئلة" else "No questions",color=Color.White)}
 else{
 Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(18.dp)){
 Text("${ix+1} / ${list.size}",color=accent);Spacer(Modifier.height(12.dp))
 Text(if(ar)q.ar else q.en,color=Color.White,fontSize=21.sp)
 Spacer(Modifier.height(12.dp))
 (if(ar)q.optsAr else q.optsEn).forEachIndexed{i,s->Button(onClick={if(chosen<0){chosen=i;done++;if(i==q.answer)score++}},modifier=Modifier.fillMaxWidth().padding(vertical=3.dp),colors=ButtonDefaults.buttonColors(containerColor=if(chosen>=0&&i==q.answer)Color(0xFF17634F) else if(chosen==i)Color(0xFF783D50) else Color(0xFF3B4262))){Text(s)}}
 if(chosen>=0){Text(if(ar)q.expAr else q.expEn,color=Color(0xFF5DE0C1));Button(onClick={if(ix+1<list.size)ix++ else ix=0;chosen=-1}){Text(if(ar)"التالي" else "Next")}}
 }
 }
 }
 Spacer(Modifier.height(18.dp));Text(if(ar)"إعلان تجريبي" else "TEST ADVERTISEMENT",color=Color.Gray,fontSize=11.sp)
 AndroidView(factory={ctx->AdView(ctx).apply{setAdSize(AdSize.BANNER);adUnitId="ca-app-pub-3940256099942544/6300978111";loadAd(AdRequest.Builder().build())}},modifier=Modifier.fillMaxWidth().height(60.dp))
 Text(if(ar)"تعلّم وفكّر وتقدّم كل يوم" else "Learn, think, improve every day",color=Color.LightGray)
 }}
 }
}
