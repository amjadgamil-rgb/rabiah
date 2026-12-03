package com.example.data.quran

import com.example.data.model.MushafAyah
import com.example.data.model.MushafPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AlQuranApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchPage(pageNumber: Int): Result<MushafPage> = withContext(Dispatchers.IO) {
        runCatching {
            val safePage = pageNumber.coerceIn(1, 604)
            val request = Request.Builder()
                .url("https://api.alquran.cloud/v1/page/$safePage/quran-uthmani")
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val body = response.body?.string() ?: error("Empty response body")
                val root = JSONObject(body)
                val data = root.getJSONObject("data")
                val ayahsArr = data.getJSONArray("ayahs")
                val ayahs = List(ayahsArr.length()) { index ->
                    val obj = ayahsArr.getJSONObject(index)
                    val surahObj = obj.getJSONObject("surah")
                    val surahNum = surahObj.getInt("number")
                    val meta = QuranMetadata.surahByNumber(surahNum)
                    val rawText = obj.getString("text")
                        .replace("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ", "")
                        .trim()
                    val ayahNumber = obj.getInt("numberInSurah")
                    val finalText = if (surahNum == 1 && ayahNumber == 1) {
                        obj.getString("text").trim()
                    } else {
                        rawText.ifEmpty { obj.getString("text").trim() }
                    }
                    MushafAyah(
                        surahNumber = surahNum,
                        surahNameAr = meta.nameAr,
                        surahNameEn = meta.nameEn,
                        ayahNumber = ayahNumber,
                        text = finalText
                    )
                }
                MushafPage(
                    pageNumber = safePage,
                    ayahs = ayahs,
                    isFromCacheOrOffline = false
                )
            }
        }
    }
}
