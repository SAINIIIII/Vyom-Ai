package com.vyom.assistant;
import android.content.Context;
import android.os.Build;
import com.google.mediapipe.tasks.genai.llminference.LlmInference;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
final class LocalAi {
 static final String MODEL_URL="https://huggingface.co/litert-community/Qwen2.5-0.5B-Instruct/resolve/main/Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task";
 static final String SHA="e608953f169aeb1bd7b9155fec2559825e08453fc209b84eda3a781ed0452fd2";
 static final AtomicBoolean busy=new AtomicBoolean(false);
 interface Progress {void update(String text);}
 static File model(Context c){return new File(c.getFilesDir(),"qwen-verified.task");}
 static boolean ready(Context c){return model(c).length()>500_000_000L;}
 static boolean compatible(){return android.os.Process.is64Bit()&&Build.VERSION.SDK_INT>=28;}
 static void download(Context c,Progress p)throws Exception {
  if(!compatible())throw new IOException("A 64-bit Android device is required for this AI runtime.");
  if(!busy.compareAndSet(false,true))throw new IOException("AI is busy.");
  File target=model(c),part=new File(c.getFilesDir(),"qwen-model.part");
  HttpURLConnection connection=null;
  try{
   if(ready(c)){p.update("Model already installed");return;}
   if(c.getFilesDir().getUsableSpace()<650_000_000L)throw new IOException("Free at least 650 MB storage first.");
   connection=(HttpURLConnection)new URL(MODEL_URL).openConnection();connection.setConnectTimeout(20000);connection.setReadTimeout(45000);connection.setInstanceFollowRedirects(true);
   if(connection.getResponseCode()!=200)throw new IOException("Model download failed: HTTP "+connection.getResponseCode());
   long total=connection.getContentLengthLong(),done=0,last=0;MessageDigest digest=MessageDigest.getInstance("SHA-256");
   try(InputStream in=new BufferedInputStream(connection.getInputStream());FileOutputStream out=new FileOutputStream(part)){
    byte[] b=new byte[131072];int n;while((n=in.read(b))!=-1){out.write(b,0,n);digest.update(b,0,n);done+=n;if(done>600_000_000L)throw new IOException("Unexpected model size");if(done-last>4_000_000L){last=done;p.update(total>0?"Downloading "+(done*100/total)+"%":"Downloaded "+(done/1000000)+" MB");}}
   }
   StringBuilder hex=new StringBuilder();for(byte b:digest.digest())hex.append(String.format(Locale.ROOT,"%02x",b&255));
   if(!SHA.equals(hex.toString()))throw new IOException("Model integrity check failed. Try again later.");
   if(!part.renameTo(target))throw new IOException("Could not save model.");
   p.update("Model installed • offline ready");
  }finally{if(connection!=null)connection.disconnect();part.delete();busy.set(false);}
 }
 static String ask(Context context,String input)throws Exception{
  if(!compatible())throw new IOException("64-bit Android required");
  if(!ready(context))return "Download the AI model first.";
  if(!busy.compareAndSet(false,true))return "AI is busy. Try again after this response.";
  try{
   String question=input.trim();if(question.length()>600)question=question.substring(0,600);
   question=question.replace("<|","").replace("|>","");
   String prompt="You are VYOM, a helpful family-friendly assistant. Answer in the user's language, briefly and accurately. Admit uncertainty. Do not give harmful instructions, sexual content involving minors, or advice to evade safety controls. For urgent health or safety issues, suggest a trusted adult or professional. Never claim you can operate phone controls or access live internet. Question: "+question;
   LlmInference.LlmInferenceOptions options=LlmInference.LlmInferenceOptions.builder().setModelPath(model(context).getAbsolutePath()).setMaxTokens(1280).setPreferredBackend(LlmInference.Backend.CPU).build();
   try(LlmInference llm=LlmInference.createFromOptions(context.getApplicationContext(),options)){
    String answer=llm.generateResponse(prompt);return answer==null||answer.trim().isEmpty()?"I could not generate an answer. Try a shorter question.":answer.trim();
   }
  }finally{busy.set(false);}
 }
}
