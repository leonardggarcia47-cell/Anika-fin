package com.example.engine
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
class FirebaseAiLogicEngine {
 suspend fun generateFinancialInsight(prompt: String): String = withContext(Dispatchers.IO) {
  val key = BuildConfig.GEMINI_API_KEY
  if (key.isBlank()) return@withContext "Gemini key not configured in AI Studio Secrets."
  try {
   val conn = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent").openConnection() as HttpURLConnection
   conn.requestMethod="POST"; conn.setRequestProperty("Content-Type","application/json"); conn.setRequestProperty("x-goog-api-key",key); conn.doOutput=true
   val body=JSONObject().put("contents",JSONArray().put(JSONObject().put("parts",JSONArray().put(JSONObject().put("text","You are META MUSE, AI coordinator for ANIKA INC / Anika Nexus. $prompt")))))
   conn.outputStream.use{it.write(body.toString().toByteArray())}
   val text=(if(conn.responseCode in 200..299) conn.inputStream else conn.errorStream).bufferedReader().readText()
   JSONObject(text).optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)?.optString("text") ?: text
  } catch(e:Exception){ "Gemini error: ${e.message}" }
 }
}
