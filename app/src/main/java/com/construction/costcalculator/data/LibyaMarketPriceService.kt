package com.construction.costcalculator.data

import android.content.Context
import com.construction.costcalculator.model.FinishingRates
import com.construction.costcalculator.model.LibyaRegion
import com.construction.costcalculator.model.MaterialPrices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class MarketSyncResult(
    val prices: MaterialPrices,
    val finishingRates: FinishingRates,
    val lastUpdated: String,
    val source: String,
    val isLive: Boolean
)

class LibyaMarketPriceService(private val context: Context) {

    private val prefs = context.getSharedPreferences("libya_market_cache", Context.MODE_PRIVATE)

    companion object {
        private const val FEED_URL =
            "https://raw.githubusercontent.com/huossinlibya-bit/construction-cost-android/main/market_prices_lyd.json"
        private const val KEY_CACHED_JSON = "cached_json"
        private const val KEY_LAST_SYNC_MS = "last_sync_ms"
    }

    suspend fun fetchLatestForRegion(region: LibyaRegion): MarketSyncResult = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(FEED_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                requestMethod = "GET"
                useCaches = false
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val parsed = parseForRegion(body, region, isLive = true)
                if (parsed != null) {
                    prefs.edit()
                        .putString(KEY_CACHED_JSON, body)
                        .putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis())
                        .apply()
                    return@withContext parsed
                }
            }
        } catch (_: Exception) {
            // Fall back to cached or built-in Libyan market defaults
        }

        val cached = prefs.getString(KEY_CACHED_JSON, null)
        if (cached != null) {
            parseForRegion(cached, region, isLive = false)?.let { return@withContext it }
        }

        return@withContext MarketSyncResult(
            prices = MaterialPrices.defaultForLibyaRegion(region),
            finishingRates = FinishingRates.defaultForLibyaRegion(region),
            lastUpdated = "2026-12-29",
            source = "المرجع المحلي للسوق الليبي",
            isLive = false
        )
    }

    private fun parseForRegion(jsonStr: String, region: LibyaRegion, isLive: Boolean): MarketSyncResult? {
        return try {
            val root = JSONObject(jsonStr)
            val lastUpdated = root.optString("lastUpdated", "2026-12-29")
            val source = root.optString("source", "مؤشر السوق الليبي")
            val regions = root.getJSONObject("regions")
            val regionObj = regions.optJSONObject(region.name) ?: regions.getJSONObject("LIBYA_AVG")
            val p = regionObj.getJSONObject("prices")
            val f = regionObj.getJSONObject("finishingRates")

            val prices = MaterialPrices(
                steelPricePerTon = p.getDouble("steelPricePerTon"),
                cementPricePerBag = p.getDouble("cementPricePerBag"),
                sandPricePerCubicMeter = p.getDouble("sandPricePerCubicMeter"),
                gravelPricePerCubicMeter = p.getDouble("gravelPricePerCubicMeter"),
                blockPricePerThousand = p.getDouble("blockPricePerThousand"),
                skeletonLaborPerSqm = p.getDouble("skeletonLaborPerSqm"),
                excavationPerCubicMeter = p.getDouble("excavationPerCubicMeter"),
                waterproofingPerSqm = p.getDouble("waterproofingPerSqm")
            )
            val rates = FinishingRates(
                plasteringPerSqm = f.getDouble("plasteringPerSqm"),
                plumbingPerSqm = f.getDouble("plumbingPerSqm"),
                electricalPerSqm = f.getDouble("electricalPerSqm"),
                flooringPerSqm = f.getDouble("flooringPerSqm"),
                paintingPerSqm = f.getDouble("paintingPerSqm"),
                carpentryAndAluminumPerSqm = f.getDouble("carpentryAndAluminumPerSqm"),
                roofInsulationPerSqm = f.getDouble("roofInsulationPerSqm")
            )
            MarketSyncResult(
                prices = prices,
                finishingRates = rates,
                lastUpdated = lastUpdated,
                source = source,
                isLive = isLive
            )
        } catch (_: Exception) {
            null
        }
    }
}
