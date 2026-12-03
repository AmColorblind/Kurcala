package io.github.amcolorblind.kurcala.cekirdek

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Fikirleri tek bir dosyada tutar. Yazma yarıda kesilse de eski dosya bozulmaz. */
class Depo(private val dosya: File) {

    fun oku(): List<Fikir> {
        if (!dosya.exists()) return emptyList()
        return try {
            coz(dosya.readText())
        } catch (e: Exception) {
            // Okunamayan kaydın üstüne yazmadan önce bir kopyasını sakla.
            dosya.copyTo(File(dosya.path + ".bozuk"), overwrite = true)
            emptyList()
        }
    }

    fun yaz(fikirler: List<Fikir>) {
        val gecici = File(dosya.path + ".tmp")
        gecici.writeText(kodla(fikirler))
        Files.move(gecici.toPath(), dosya.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    private fun kodla(fikirler: List<Fikir>): String = buildJsonArray {
        fikirler.forEach { f ->
            addJsonObject {
                put("id", f.id)
                put("metin", f.metin)
                put("olusturma", f.olusturma)
                putJsonObject("cevaplar") {
                    f.cevaplar.forEach { (soruId, c) ->
                        putJsonObject(soruId) {
                            c.secenek?.let { put("secenek", it) }
                            put("not", c.not)
                            put("bilmiyorum", c.bilmiyorum)
                        }
                    }
                }
            }
        }
    }.toString()

    private fun coz(metin: String): List<Fikir> = Json.parseToJsonElement(metin).jsonArray.map { e ->
        val o = e.jsonObject
        Fikir(
            id = o.getValue("id").jsonPrimitive.content,
            metin = o.getValue("metin").jsonPrimitive.content,
            olusturma = o.getValue("olusturma").jsonPrimitive.long,
            cevaplar = (o["cevaplar"] as? JsonObject).orEmpty().mapValues { (_, v) ->
                val c = v.jsonObject
                Cevap(
                    secenek = c["secenek"]?.jsonPrimitive?.contentOrNull,
                    not = c["not"]?.jsonPrimitive?.contentOrNull ?: "",
                    bilmiyorum = c["bilmiyorum"]?.jsonPrimitive?.booleanOrNull ?: false,
                )
            },
        )
    }
}
