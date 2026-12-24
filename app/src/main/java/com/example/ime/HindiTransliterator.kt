package com.example.ime

/**
 * Genuine phonetic Hindi transliterator (Romanized input -> Devanagari script) plus
 * conversational Hinglish quick suggestions. Used in HI mode so users get real
 * Devanagari typing, never English characters falsely labeled as Hindi.
 */
object HindiTransliterator {

  private val commonWords =
    mapOf(
      "namaste" to "नमस्ते",
      "kaise" to "कैसे",
      "kaisi" to "कैसी",
      "kya" to "क्या",
      "kyun" to "क्यों",
      "kyunki" to "क्योंकि",
      "haan" to "हाँ",
      "han" to "हाँ",
      "nahi" to "नहीं",
      "nahin" to "नहीं",
      "na" to "ना",
      "theek" to "ठीक",
      "thik" to "ठीक",
      "hai" to "है",
      "hain" to "हैं",
      "ho" to "हो",
      "hun" to "हूँ",
      "hoon" to "हूँ",
      "main" to "मैं",
      "mein" to "में",
      "hum" to "हम",
      "tum" to "तुम",
      "aap" to "आप",
      "bhai" to "भाई",
      "yaar" to "यार",
      "dost" to "दोस्त",
      "acha" to "अच्छा",
      "accha" to "अच्छा",
      "achha" to "अच्छा",
      "bahut" to "बहुत",
      "badiya" to "बढ़िया",
      "badhiya" to "बढ़िया",
      "shukriya" to "शुक्रिया",
      "dhanyavaad" to "धन्यवाद",
      "dhanyawad" to "धन्यवाद",
      "kal" to "कल",
      "aaj" to "आज",
      "abhi" to "अभी",
      "baad" to "बाद",
      "pehle" to "पहले",
      "sab" to "सब",
      "kuch" to "कुछ",
      "kaam" to "काम",
      "ghar" to "घर",
      "chalo" to "चलो",
      "aao" to "आओ",
      "jao" to "जाओ",
      "bolo" to "बोलो",
      "sun" to "सुन",
      "suno" to "सुनो",
      "dekho" to "देखो",
      "samajh" to "समझ",
      "samjhe" to "समझे",
      "batao" to "बताओ",
      "bata" to "बता",
      "milte" to "मिलते",
      "pyar" to "प्यार",
      "khush" to "खुश",
      "mubarak" to "मुबारक",
      "shubh" to "शुभ",
      "rat" to "रात",
      "raat" to "रात",
      "subah" to "सुबह",
      "din" to "दिन",
      "time" to "टाइम",
      "phone" to "फ़ोन",
      "msg" to "मैसेज",
      "sorry" to "सॉरी",
      "please" to "प्लीज़",
      "ji" to "जी",
      "mera" to "मेरा",
      "meri" to "मेरी",
      "tera" to "तेरा",
      "teri" to "तेरी",
      "uska" to "उसका",
      "unki" to "उनकी",
      "yeh" to "यह",
      "ye" to "ये",
      "woh" to "वह",
      "wo" to "वो",
      "kahan" to "कहाँ",
      "kab" to "कब",
      "kaun" to "कौन",
      "kitna" to "कितना",
      "zaroor" to "ज़रूर",
      "bilkul" to "बिल्कुल",
      "matlab" to "मतलब",
      "baat" to "बात",
      "saath" to "साथ",
      "paas" to "पास",
      "liye" to "लिए",
      "par" to "पर",
      "aur" to "और",
      "lekin" to "लेकिन",
      "agar" to "अगर",
      "toh" to "तो",
      "to" to "तो",
      "bhi" to "भी",
      "hi" to "ही",
      "se" to "से",
      "ko" to "को",
      "ka" to "का",
      "ki" to "की",
      "ke" to "के",
    )

  private val independentVowels =
    listOf(
      "aa" to "आ",
      "ai" to "ऐ",
      "au" to "औ",
      "ee" to "ई",
      "oo" to "ऊ",
      "a" to "अ",
      "i" to "इ",
      "u" to "उ",
      "e" to "ए",
      "o" to "ओ",
    )

  private val vowelMatras =
    listOf(
      "aa" to "ा",
      "ai" to "ै",
      "au" to "ौ",
      "ee" to "ी",
      "oo" to "ू",
      "a" to "",
      "i" to "ि",
      "u" to "ु",
      "e" to "े",
      "o" to "ो",
    )

  private val consonants =
    listOf(
      "ksh" to "क्ष",
      "gya" to "ज्ञ",
      "kh" to "ख",
      "gh" to "घ",
      "chh" to "छ",
      "ch" to "च",
      "jh" to "झ",
      "th" to "थ",
      "dh" to "ध",
      "ph" to "फ",
      "bh" to "भ",
      "sh" to "श",
      "k" to "क",
      "g" to "ग",
      "j" to "ज",
      "t" to "त",
      "d" to "द",
      "n" to "न",
      "p" to "प",
      "f" to "फ़",
      "b" to "ब",
      "m" to "म",
      "y" to "य",
      "r" to "र",
      "l" to "ल",
      "v" to "व",
      "w" to "व",
      "s" to "स",
      "h" to "ह",
    )

  fun transliterateWord(roman: String): String {
    if (roman.isBlank()) return roman
    val lower = roman.lowercase()
    commonWords[lower]?.let { return it }

    val out = StringBuilder()
    var i = 0
    while (i < lower.length) {
      var matchedConsonant: Pair<String, String>? = null
      for (pair in consonants) {
        if (lower.startsWith(pair.first, i)) {
          matchedConsonant = pair
          break
        }
      }

      if (matchedConsonant != null) {
        out.append(matchedConsonant.second)
        i += matchedConsonant.first.length

        // Check following vowel matra
        var matchedMatra: Pair<String, String>? = null
        for (matra in vowelMatras) {
          if (lower.startsWith(matra.first, i)) {
            matchedMatra = matra
            break
          }
        }
        if (matchedMatra != null) {
          out.append(matchedMatra.second)
          i += matchedMatra.first.length
        } else if (i < lower.length && lower[i].isLetter()) {
          // Consonant cluster -> halant unless at word end
          out.append("्")
        }
      } else {
        var matchedVowel: Pair<String, String>? = null
        for (vowel in independentVowels) {
          if (lower.startsWith(vowel.first, i)) {
            matchedVowel = vowel
            break
          }
        }
        if (matchedVowel != null) {
          out.append(matchedVowel.second)
          i += matchedVowel.first.length
        } else {
          out.append(roman[i])
          i++
        }
      }
    }
    return out.toString()
  }

  fun candidatesFor(word: String): List<String> {
    if (word.isBlank()) return listOf("नमस्ते", "क्या", "ठीक है", "हाँ", "धन्यवाद")
    val primary = transliterateWord(word)
    val prefixMatches =
      commonWords.entries
        .filter { it.key.startsWith(word.lowercase()) }
        .map { it.value }
        .distinct()
    return (listOf(primary) + prefixMatches + listOf(word)).distinct().take(4)
  }

  val hinglishQuickWords =
    listOf("haan", "nahi", "acha", "bhai", "yaar", "theek hai", "kal milte hain", "kya haal hai")
}
