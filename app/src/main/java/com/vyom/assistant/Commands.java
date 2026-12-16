package com.vyom.assistant;
import java.util.Locale;
public final class Commands {
 public record Action(String type, String arg) {}
 public static String clean(String s){return s.toLowerCase(Locale.ROOT).replaceAll("[\\p{Punct}।]", " ").trim().replaceAll("\\s+"," ");}
 static String aliases(String s){return s.replaceAll("\\b(?:you tube|youtub|utube)\\b","youtube").replaceAll("\\b(?:whats app|watsapp|watsap|whatsap|wattsapp|whatsup)\\b","whatsapp").replaceAll("\\b(?:insta|instgram|instagaram)\\b","instagram").replaceAll("\\b(?:calclator|calculater|calculatr)\\b","calculator").replaceAll("\\b(?:camra|camara)\\b","camera").replaceAll("\\b(?:blutooth|blu tooth)\\b","bluetooth").replaceAll("\\b(?:seting|settngs|setting)\\b","settings").replaceAll("\\b(?:galary|gallary)\\b","gallery").replaceAll("\\b(?:calender)\\b","calendar").replaceAll("\\b(?:turch|tourch|flash light)\\b","torch").replaceAll("\\b(?:opn|opne|opan)\\b","open");}
 static String dialDigits(String s){StringBuilder b=new StringBuilder();String[] en={"zero","one","two","three","four","five","six","seven","eight","nine"};String[] hi={"शून्य","एक","दो","तीन","चार","पांच","छह","सात","आठ","नौ"};for(String w:s.split("\\s+")){if(w.matches("[0-9]+")){b.append(w);continue;}boolean found=false;for(int n=0;n<10;n++)if(w.equals(en[n])||w.equals(hi[n])){b.append(n);found=true;break;}if(!found)return "";}return b.length()>=3&&b.length()<=15?b.toString():"";}

 public static boolean wake(String s){return s.matches(".*(?:\\b(?:vyom|viyom|jarvis|jar ves)\\b|व्योम|वियोम|जार्विस|जारविस|जार्वीस|जारविस).*" );}
 public static String strip(String s){return s.replaceAll("\\b(?:hey|hello|vyom|viyom|jarvis|jar ves)\\b|हे|व्योम|वियोम|जार्विस|जारविस|जार्वीस", " ").trim().replaceAll("\\s+"," ");}
 static boolean has(String s,String... a){for(String v:a)if(s.contains(v))return true;return false;}
 public static Action parse(String raw){String s=aliases(strip(clean(raw)));
 if(s.isEmpty())return new Action("WAKE", "");
 if(has(s,"stop listening","pause listening","सुनना बंद","सुनना बन्द","listening band"))return new Action("STOP", "");
 if(has(s,"unlock","अनलॉक","अन लॉक","खोलो फोन","फोन खोलो"))return new Action("UNLOCK", "");
 if(has(s,"lock phone","lock the phone","phone lock","फोन लॉक","फोन बंद करो","लॉक करो"))return new Action("LOCK", "");
 if(has(s,"torch","flashlight","फ्लैशलाइट","टॉर्च","टोर्च"))return new Action(has(s,"off","band","बंद","बन्द","ऑफ")?"TORCH_OFF":"TORCH_ON", "");
 if(has(s,"volume","वॉल्यूम","वॉल्युम","आवाज","आवाज़")){
 if(has(s,"down","kam","कम","घटा","lower"))return new Action("VOL_DOWN", "");
 if(has(s,"mute","म्यूट","silent","चुप"))return new Action("MUTE", "");
 if(has(s,"up","badhao","badh","बढ़ा","बढा","increase","ज्यादा"))return new Action("VOL_UP", "");}
 if(has(s,"battery","बैटरी","बेटरी"))return new Action("BATTERY", "");
 if(has(s,"time","समय","बजे","टाइम"))return new Action("TIME", "");
 if(has(s,"date","तारीख","दिनांक"))return new Action("DATE", "");
 if(has(s,"wi fi","wifi","वाईफाई","वाई फाई"))return new Action("SETTINGS","wifi");
 if(has(s,"bluetooth","ब्लूटूथ"))return new Action("SETTINGS","bluetooth");
 if(has(s,"brightness","ब्राइटनेस","रोशनी"))return new Action("SETTINGS","display");
 if(has(s,"airplane mode","flight mode","एयरप्लेन मोड"))return new Action("SETTINGS","airplane");
 if(has(s,"sound settings","audio settings","साउंड सेटिंग"))return new Action("SETTINGS","sound");
 if(has(s,"app settings","manage apps","ऐप सेटिंग"))return new Action("SETTINGS","apps");
 if(has(s,"storage settings","स्टोरेज"))return new Action("SETTINGS","storage");
 if(has(s,"alarm","अलार्म"))return new Action("CLOCK", "");
 if(s.matches("^(?:call|dial|phone|कॉल|फोन लगाओ)\\b.*")||s.endsWith(" को कॉल करो")||s.endsWith(" ko call karo")||s.endsWith(" को फोन लगाओ")){
 String target=s.replaceFirst("^(?:call|dial|phone|कॉल|फोन लगाओ)\\s*","").replaceFirst("\\s*(?:को कॉल करो|ko call karo|को फोन लगाओ|ko call|please|करो|karo)$","").trim();String digits=dialDigits(target);return new Action("DIAL",digits.isEmpty()?target:digits);}

 if(has(s,"youtube","यूट्यूब","यूटुब"))return new Action("APP","com.google.android.youtube");
 if(has(s,"whatsapp","व्हाट्सएप","व्हाट्सऐप","वाट्सएप"))return new Action("APP","com.whatsapp");
 if(has(s,"chrome","क्रोम"))return new Action("APP","com.android.chrome");
 if(has(s,"instagram","इंस्टाग्राम"))return new Action("APP","com.instagram.android");
 if(has(s,"spotify","स्पॉटिफाई"))return new Action("APP","com.spotify.music");
 if(has(s,"telegram","टेलीग्राम"))return new Action("APP","org.telegram.messenger");
 if(has(s,"photos","gallery","गैलरी","फोटो"))return new Action("APP","com.google.android.apps.photos");
 if(has(s,"play store","प्ले स्टोर"))return new Action("APP","com.android.vending");
 if(has(s,"facebook","फेसबुक"))return new Action("APP","com.facebook.katana");
 if(has(s,"contacts","कॉन्टैक्ट","संपर्क"))return new Action("APP","com.google.android.contacts");
 if(has(s,"messages","sms","मैसेज"))return new Action("APP","com.google.android.apps.messaging");
 if(has(s,"file manager","files","फाइल"))return new Action("APP","com.google.android.documentsui");
 if(has(s,"calendar","कैलेंडर"))return new Action("APP","com.google.android.calendar");
 if(has(s,"maps","मैप्स","नक्शा"))return new Action("APP","com.google.android.apps.maps");
 if(has(s,"gmail","जीमेल"))return new Action("APP","com.google.android.gm");
 if(has(s,"camera","कैमरा"))return new Action("CAMERA", "");
 if(has(s,"calculator","कैलकुलेटर"))return new Action("CALC", "");
 if(has(s,"settings","सेटिंग"))return new Action("SETTINGS", "main");
 if(has(s,"hello","namaste","नमस्ते","नमस्कार","how are you","कैसे हो"))return new Action("CHAT", "greeting");
 if(has(s,"who are you","तुम कौन हो","आप कौन हो","your name","नाम क्या"))return new Action("CHAT", "identity");
 if(has(s,"thank","धन्यवाद","शुक्रिया"))return new Action("CHAT", "thanks");
 String app=s.replaceFirst("^(?:open|launch|start|खोलो|ओपन)\\s+","").replaceFirst("\\s+(?:खोलो|खोल दो|open karo|kholo|chalao)$","").trim();if(!app.equals(s)&&!app.isEmpty())return new Action("APP_NAME",app);
 return new Action("UNKNOWN", ""); }
}
