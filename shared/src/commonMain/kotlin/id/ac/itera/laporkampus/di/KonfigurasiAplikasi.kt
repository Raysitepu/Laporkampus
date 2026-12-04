package id.ac.itera.laporkampus.di

import id.ac.itera.laporkampus.ai.MODEL_GEMINI_DEFAULT
import id.ac.itera.laporkampus.data.BASE_URL

data class KonfigurasiAplikasi(val apiUrl: String = BASE_URL, val kunciGemini: String = "", val modelGemini: String = MODEL_GEMINI_DEFAULT)
