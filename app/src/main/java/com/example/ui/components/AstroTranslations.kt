package com.example.ui.components

import java.util.Locale

object AstroTranslations {
    private val en = mapOf(
        "app_title" to "VedaJyotish",
        "select_language" to "LANGUAGE",
        "home" to "Home",
        "kundli" to "Kundli",
        "ai_guru" to "AI Guru",
        "tools" to "Tools",
        "remedies" to "Upayas",
        "select_profile" to "SELECT ACTIVE KUNDLI PROFILE",
        "add_profile" to "ADD BIRTH DETAILS",
        "welcome" to "Welcome to VedaJyotish",
        "welcome_desc" to "Configure your birth details to generate authentic Vedic Kundli charts and live star analysis.",
        "shubh_yoga" to "Auspicious: Shula Yoga",
        "birth_details_title" to "Vedic Star Alignments",
        "ascendant" to "Ascendant (Lagna)",
        "moon_sign" to "Moon Sign (Rashi)",
        "sun_sign" to "Sun Sign",
        "nakshatra" to "Nakshatra",
        "rashi_lord" to "Rashi Lord (Swami)",
        "nakshatra_lord" to "Nakshatra Lord",
        "tithi" to "Tithi",
        "yoga" to "Yoga",
        "karana" to "Karana",
        "vara" to "Vara",
        "ayanamsa" to "Ayanamsa",
        "sidereal_time" to "SIDEREAL TIME",
        "sunrise_sunset" to "SUNRISE / SUNSET",
        "moonrise_moonset" to "MOONRISE / MOONSET",
        "vedic_kaalas" to "VEDIC PLANETARY ELECTIVE KAALAS",
        "abhijit_muhurat" to "Abhijit Muhurat",
        "rahu_kaal" to "Rahu Kaal",
        "gulika_kaal" to "Gulika Kaal",
        "yamaganda_kaal" to "Yamaganda Kaal",
        "abhijit_status" to "Highly recommended for major actions",
        "rahu_status" to "Inauspicious node-ruled interval",
        "gulika_status" to "Routine activities approved",
        "yamaganda_status" to "Financial block period"
    )

    private val hi = mapOf(
        "app_title" to "वेदज्योतिष",
        "select_language" to "भाषा चुनें",
        "home" to "मुख्य",
        "kundli" to "कुंडली",
        "ai_guru" to "एआई गुरु",
        "tools" to "साधन",
        "remedies" to "उपाय",
        "select_profile" to "सक्रिय कुण्डली प्रोफाइल चुनें",
        "add_profile" to "जन्म विवरण दर्ज करें",
        "welcome" to "वेदज्योतिष में आपका स्वागत है",
        "welcome_desc" to "अपनी कुंडली और ग्रहों की ब्रह्मांडीय स्थिति का आकलन करने के लिए जन्म विवरण दर्ज करें।",
        "shubh_yoga" to "शुभ योग: शूल योग",
        "birth_details_title" to "वैदिक ग्रह स्थिति",
        "ascendant" to "लग्न (Ascendant)",
        "moon_sign" to "चन्द्र राशि (Moon Sign)",
        "sun_sign" to "सूर्य राशि (Sun Sign)",
        "nakshatra" to "नक्षत्र (Nakshatra)",
        "rashi_lord" to "राशि स्वामी (Rashi Lord)",
        "nakshatra_lord" to "नक्षत्र स्वामी",
        "tithi" to "तिथि (Tithi)",
        "yoga" to "योग (Yoga)",
        "karana" to "करण (Karana)",
        "vara" to "वार (Vara)",
        "ayanamsa" to "अयनांश",
        "sidereal_time" to "नाक्षत्र समय",
        "sunrise_sunset" to "सूर्योदय / सूर्यास्त",
        "moonrise_moonset" to "चन्द्रोदय / चन्द्रास्त",
        "vedic_kaalas" to "काल एवं मुहूर्त",
        "abhijit_muhurat" to "अभिजीत मुहूर्त",
        "rahu_kaal" to "राहू काल",
        "gulika_kaal" to "गुलिका काल",
        "yamaganda_kaal" to "यमगण्ड काल",
        "abhijit_status" to "शुभ समय - नवीन कार्य",
        "rahu_status" to "अशुभ समय - कार्यों से बचें",
        "gulika_status" to "मध्यम फलदायक",
        "yamaganda_status" to "बाधा जनक"
    )

    private val bn = mapOf(
        "app_title" to "বেদজ্যোতিষ",
        "select_language" to "ভাষা নির্বাচন",
        "home" to "হোম",
        "kundli" to "কুন্ডলী",
        "ai_guru" to "এআই গুরু",
        "tools" to "টুলস",
        "remedies" to "প্রতিকার (উপায়)",
        "select_profile" to "সক্রিয় কুন্ডলী প্রোফাইল নির্বাচন করুন",
        "add_profile" to "জন্ম বিবরণী যোগ করুন",
        "welcome" to "বেদজ্যোতিষে আপনাকে স্বাগত জানাই",
        "welcome_desc" to "আপনার লগ্ন ও রাশির সঠিক বিশ্লেষণ ও কুন্ডলী ছক দেখতে সঠিক জন্ম বিবরণী কনফিগার করুন।",
        "shubh_yoga" to "শুভ যোগ: শূল যোগ",
        "birth_details_title" to "বৈদিক রাশি ও নক্ষত্র অবস্থান",
        "ascendant" to "লগ্ন (Ascendant)",
        "moon_sign" to "চন্দ্র রাশি (Moon Sign)",
        "sun_sign" to "সূর্য রাশি (Sun Sign)",
        "nakshatra" to "নক্ষত্র (Nakshatra)",
        "rashi_lord" to "রাশি অধিপতি (Rashi Lord)",
        "nakshatra_lord" to "নক্ষত্র অধিপতি",
        "tithi" to "তিথি (Tithi)",
        "yoga" to "যোগ (Yoga)",
        "karana" to "করণ (Karana)",
        "vara" to "বার (Vara)",
        "ayanamsa" to "অয়নাংশ",
        "sidereal_time" to "সিডেরিয়াল সময়",
        "sunrise_sunset" to "সূর্যোদয় / সূর্যাস্ত",
        "moonrise_moonset" to "চন্দ্রোদয় / চন্দ্রাস্ত",
        "vedic_kaalas" to "দৈনিক গতিশীল কাল ও মুহূর্ত (VEDIC KAALAS)",
        "abhijit_muhurat" to "অভিজিৎ মুহূর্ত",
        "rahu_kaal" to "রাহু কাল",
        "gulika_kaal" to "গুলিকা কাল",
        "yamaganda_kaal" to "যমগণ্ড কাল",
        "abhijit_status" to "অত্যন্ত শুভ সময় - নতুন কাজ শুরু করার জন্য উপযুক্ত",
        "rahu_status" to "রাহু-শাসিত অশুভ সময় - শুভ কাজ বর্জনীয়",
        "gulika_status" to "দৈনন্দিন সাধারণ কাজ অনুমোদিত",
        "yamaganda_status" to "আর্থিক লেনদেন বাধার সময়"
    )

    fun get(key: String, lang: String): String {
        return when (lang) {
            "hi" -> hi[key] ?: en[key] ?: key
            "bn" -> bn[key] ?: en[key] ?: key
            else -> en[key] ?: key
        }
    }

    val rashiMaps = mapOf(
        "aries" to Pair("मेष", "মেষ"),
        "mesha" to Pair("मेष", "মেষ"),
        "taurus" to Pair("वृषभ", "বৃষ"),
        "vrishabha" to Pair("वृषभ", "বৃষ"),
        "vrishabh" to Pair("वृषभ", "বৃষ"),
        "gemini" to Pair("मिथुन", "মিথুন"),
        "mithuna" to Pair("मिथुन", "মিথুন"),
        "cancer" to Pair("कर्क", "কর্কট"),
        "karka" to Pair("कर्क", "কর্কট"),
        "leo" to Pair("सिंह", "সিংহ"),
        "simha" to Pair("सिंह", "সিংহ"),
        "virgo" to Pair("कन्या", "कन्या"),
        "kanya" to Pair("कन्या", "কন্যা"),
        "libra" to Pair("तुला", "তুলা"),
        "tula" to Pair("तुला", "তুলা"),
        "scorpio" to Pair("वृश्चिक", "বৃশ্চিক"),
        "vrishchika" to Pair("वृश्चिक", "বৃশ্চিক"),
        "vrischika" to Pair("वृश्चिक", "বৃশ্চিক"),
        "sagittarius" to Pair("धनु", "ধনু"),
        "dhanu" to Pair("धनु", "ধনু"),
        "capricorn" to Pair("मकर", "मकर"),
        "makara" to Pair("मकर", "মকর"),
        "aquarius" to Pair("कुंभ", "কুম্ভ"),
        "kumbha" to Pair("कुंभ", "কুম্ভ"),
        "pisces" to Pair("मीन", "মীন"),
        "meena" to Pair("मीन", "মীন")
    )

    val planetMaps = mapOf(
        "sun" to Pair("सूर्य", "সূর্য"),
        "surya" to Pair("सूर्य", "সূর্য"),
        "moon" to Pair("चंद्र", "চন্দ্র"),
        "chandra" to Pair("चंद्र", "চন্দ্র"),
        "mars" to Pair("मंगल", "मंगल"),
        "mangala" to Pair("मंगल", "मंगल"),
        "mangal" to Pair("मंगल", "मंगल"),
        "mercury" to Pair("बुध", "বুধ"),
        "budha" to Pair("बुध", "বুধ"),
        "jupiter" to Pair("गुरु", "বৃহস্পতি / গুরু"),
        "guru" to Pair("गुरु", "বৃহস্পতি / গুরু"),
        "venus" to Pair("शुक्र", "শুক্র"),
        "shukra" to Pair("शुक्र", "শুক্র"),
        "saturn" to Pair("शनि", "শনি"),
        "shani" to Pair("शनि", "শনি"),
        "rahu" to Pair("राहु", "রাहु"),
        "ketu" to Pair("केतु", "কেতু")
    )

    val nakshatraMaps = mapOf(
        "ashwini" to Pair("अश्विनी", "অশ্বিনী"),
        "asvini" to Pair("अश्विनी", "অশ্বিনী"),
        "bharani" to Pair("भरणी", "ভরনী"),
        "krittika" to Pair("कृत्तिका", "কৃত্তিকা"),
        "rohini" to Pair("रोहिणी", "রোহিণী"),
        "mrigashira" to Pair("मृगशिरा", "মৃগশিরা"),
        "mrigasira" to Pair("मृगशिरा", "মৃগশিরা"),
        "ardra" to Pair("आर्द्रा", "আর্দ্রা"),
        "punarvasu" to Pair("पुनर्वसु", "পুনর্বসু"),
        "pushya" to Pair("पुष्य", "পুষ্য"),
        "ashlesha" to Pair("आश्लेषा", "অশ্লেষা"),
        "aslesha" to Pair("आश्लेषा", "অশ্লেষা"),
        "magha" to Pair("मघा", "মঘা"),
        "purva phalguni" to Pair("पूर्वाफाल्गुनी", "পূর্ব ফল্গুনী"),
        "poorvaphalguni" to Pair("पूर्वाफाल्गुनी", "পূর্ব ফল্গুনী"),
        "uttara phalguni" to Pair("उत्तराफाल्गुनी", "উত্তর ফল্গুনী"),
        "uttaraphalguni" to Pair("उत्तराफाल्गुनी", "উত্তর ফল্গুনী"),
        "hasta" to Pair("हस्त", "হস্ত"),
        "chitra" to Pair("चित्रा", "চিত্রা"),
        "svati" to Pair("स्वाति", "স্বাতী"),
        "swati" to Pair("स्वाति", "স্বাতী"),
        "visakha" to Pair("विशाखा", "বিশাখা"),
        "vishakha" to Pair("विशाखा", "বিশাখা"),
        "anuradha" to Pair("अनुराधा", "অনুরাধা"),
        "jyeshtha" to Pair("ज्येष्ठा", "জ্যেষ্ঠা"),
        "jyestha" to Pair("ज्येष्ठा", "জ্যেষ্ঠা"),
        "mula" to Pair("मूल", "মূলা"),
        "moola" to Pair("मूल", "মূলা"),
        "purva ashadha" to Pair("पूर्वाषाढ़ा", "পূর্বাষাঢ়া"),
        "poorvashadha" to Pair("पूर्वाषाढ़ा", "পূর্বাষাঢ়া"),
        "uttara ashadha" to Pair("उत्तराषाढ़ा", "উত্তরাষাঢ়া"),
        "uttarashadha" to Pair("उत्तराषाढ़ा", "উত্তরাষাঢ়া"),
        "shravana" to Pair("श्रवण", "শ্রবণা"),
        "sravana" to Pair("श्रवण", "শ্রবণা"),
        "dhanishta" to Pair("धनिष्ठा", "ধনিষ্ঠা"),
        "dhanishtha" to Pair("धनिष्ठा", "ধনিষ্ঠা"),
        "shatabhisha" to Pair("शतभिषा", "শতভিষা"),
        "satabhisha" to Pair("शतभिषा", "শতভিষা"),
        "purva bhadrapada" to Pair("पूर्वभाद्रपद", "পূর্ব ভাদ্রপদ"),
        "poorvabhadrapada" to Pair("पूर्वभाद्रपद", "পূর্ব ভাদ্রপদ"),
        "uttara bhadrapada" to Pair("उत्तरभाद्रपद", "উত্তর ভাদ্রপদ"),
        "uttarabhadrapada" to Pair("उत्तरभाद्रपद", "উত্তর ভাদ্রপদ"),
        "revati" to Pair("रेवती", "রেবতী")
    )

    fun translateValue(input: String?, lang: String): String {
        if (input.isNullOrBlank()) return ""
        if (lang != "hi" && lang != "bn") return input

        val parts = input.split("/")
        val translatedParts = parts.map { part ->
            val clean = part.trim().lowercase(Locale.ROOT)
            
            // 1. Check exact maps
            val rashiMatch = rashiMaps[clean]
            if (rashiMatch != null) {
                return@map if (lang == "hi") rashiMatch.first else rashiMatch.second
            }
            val planetMatch = planetMaps[clean]
            if (planetMatch != null) {
                return@map if (lang == "hi") planetMatch.first else planetMatch.second
            }
            val nakMatch = nakshatraMaps[clean]
            if (nakMatch != null) {
                return@map if (lang == "hi") nakMatch.first else nakMatch.second
            }
            
            // 2. Try partial maps (in case they are composite)
            for ((eng, pair) in rashiMaps) {
                if (clean.contains(eng)) return@map if (lang == "hi") pair.first else pair.second
            }
            for ((eng, pair) in planetMaps) {
                if (clean.contains(eng)) return@map if (lang == "hi") pair.first else pair.second
            }
            for ((eng, pair) in nakshatraMaps) {
                if (clean.contains(eng)) return@map if (lang == "hi") pair.first else pair.second
            }

            // Other general translatables
            when (clean) {
                "yellow" -> if (lang == "hi") "पीला" else "হলুদ"
                "red" -> if (lang == "hi") "लाल" else "লাল"
                "green" -> if (lang == "hi") "हरा" else "সবুজ"
                "blue" -> if (lang == "hi") "नीला" else "নীল"
                "white" -> if (lang == "hi") "सफेद" else "সাদা"
                "black" -> if (lang == "hi") "काला" else "কালো"
                "golden" -> if (lang == "hi") "सुनहरा" else "সোনালী"
                "silver" -> if (lang == "hi") "चांदी" else "রূপালী"
                "saffron" -> if (lang == "hi") "केसरिया" else "গেরুয়া"
                "shukla ekadashi" -> if (lang == "hi") "शुक्ल एकादशी" else "শুক্ল একাদশী"
                "shukla" -> if (lang == "hi") "शुक्ल" else "শুক্ল"
                "krishna" -> if (lang == "hi") "कृष्ण" else "কৃষ্ণ"
                "ekadashi" -> if (lang == "hi") "एकादशी" else "একাদশী"
                "shubha" -> if (lang == "hi") "शुभ" else "শুভ"
                "shula" -> if (lang == "hi") "शूल" else "শূল"
                "bava" -> if (lang == "hi") "बव" else "বব"
                "somavara" -> if (lang == "hi") "सोमवार" else "সোমবার"
                "mangalavara" -> if (lang == "hi") "मंगलवार" else "মঙ্গলবার"
                "budhavara" -> if (lang == "hi") "बुधवार" else "বুধবার"
                "guruvara" -> if (lang == "hi") "गुरुवार" else "বৃহস্পতিবার"
                "shukravara" -> if (lang == "hi") "शुक्रवार" else "শুক্রবার"
                "shanivara" -> if (lang == "hi") "शनिवार" else "শনিবার"
                "ravivara" -> if (lang == "hi") "रविवार" else "রবিবার"
                "lahiri" -> if (lang == "hi") "लाहिड़ी" else "লাহিড়ী"
                "lord vishnu ruled" -> if (lang == "hi") "विष्णु प्रिया" else "শ্রীবিষ্ণু প্রিয়"
                "success ruled" -> if (lang == "hi") "इन्द्र देव" else "সাফল্য অধিপতি"
                "cosmic balance" -> if (lang == "hi") "सौम्य योग" else "মহাজাগতিক ভারসাম্য"
                "moon's day" -> if (lang == "hi") "चन्द्र दिवस" else "চন্দ্র দিবস"
                else -> part.trim()
            }
        }

        val uniqueParts = translatedParts.distinct()
        return uniqueParts.joinToString(" / ")
    }
}
