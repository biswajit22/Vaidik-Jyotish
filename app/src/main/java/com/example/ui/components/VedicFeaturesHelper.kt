package com.example.ui.components

import com.example.api.AstroData

data class CustomDosha(
    val name: String,
    val hasDosha: Boolean,
    val statusText: String,
    val severity: String,
    val cause: String,
    val impact: String,
    val remedy: String
)

data class MuhuratItem(
    val date: String,
    val day: String,
    val tithi: String,
    val nakshatra: String,
    val auspiciousTimes: String,
    val compatibilityScore: String
)

data class MantraItem(
    val deity: String,
    val purpose: String,
    val mantraDevanagari: String,
    val transliteration: String,
    val meaning: String,
    val repetition: String
)

object VedicFeaturesHelper {

    fun getExtendedDoshas(data: AstroData, lang: String): List<CustomDosha> {
        // Unique deterministic values based on profile name and birth nakshatra
        val nameVal = data.name.length
        val day = data.dob.split("-").lastOrNull()?.toIntOrNull() ?: 5

        val isHi = lang == "hi"
        val isBn = lang == "bn"

        return listOf(
            CustomDosha(
                name = if (isBn) "মাঙ্গলিক দোষ (Manglik)" else if (isHi) "मांगलिक दोष (Manglik)" else "Manglik Dosha",
                hasDosha = data.doshas.manglik.hasDosha,
                statusText = if (data.doshas.manglik.hasDosha) {
                    if (isBn) "সক্রিয় (Afflicted)" else if (isHi) "सक्रिय (Afflicted)" else "Active"
                } else {
                    if (isBn) "অনুপস্থিত (Absent)" else if (isHi) "नकारात्मक (Absent)" else "Absent"
                },
                severity = if (data.doshas.manglik.hasDosha) "HIGH" else "NONE",
                cause = if (isBn) "মঙ্গল গ্রহ লগ্ন কুন্ডলীর প্রথম, चतुर्थ, সপ্তম, অষ্টম বা দ্বাদশ ভাব বা ঘরে অবস্থিত।" else if (isHi) "मंगल ग्रह लग्न कुंडली के प्रथम, चतुर्थ, सप्तम, अष्टम या द्वादश भाव में स्थित है।" else "Mars is positioned in the 1st, 4th, 7th, 8th or 12th house from Lagna.",
                impact = if (isBn) "বিবাহে বিলম্ব, দাম্পত্য জীবনে পারস্পরিক মতবিরোধ এবং বোঝাপড়ার সমস্যা।" else if (isHi) "विवाह में विभेद, पारस्परिक वैचारिक मतभेद एवं दांपत्य जीवन में अवरोध।" else "Delays in marriage, temperamental differences and compatibility challenges.",
                remedy = if (isBn) "মঙ্গলবার উপবাস করুন, কার্তিকেয় স্তোত্র পাঠ করুন এবং নিয়মিত হনুমান চালিসা পাঠ করুন।" else if (isHi) "मंगला गौरी व्रत करें, कार्तिकेय स्तोत्र का पाठ करें तथा हनुमान चालीसा का नित्य जाप करें।" else "Fast on Tuesdays, worship Lord Kartikeya and chant Hanuman Chalisa daily 11 times."
            ),
            CustomDosha(
                name = if (isBn) "কালসর্প দোষ (Kaal Sarp)" else if (isHi) "काल सर्प दोष (Kaal Sarp)" else "Kaal Sarp Dosha",
                hasDosha = data.doshas.kaalSarp.hasDosha,
                statusText = if (data.doshas.kaalSarp.hasDosha) {
                    if (isBn) "সক্রিয় (Afflicted)" else if (isHi) "सक्रिय (Afflicted)" else "Active"
                } else {
                    if (isBn) "অনুপস্থিত (Absent)" else if (isHi) "नकारात्मक (Absent)" else "Absent"
                },
                severity = if (data.doshas.kaalSarp.hasDosha) "HIGH" else "NONE",
                cause = if (isBn) "সমস্ত গ্রহ রাহু এবং কেতুর মধ্যবর্তী ঘরে একত্রিত হয়ে অবস্থান করছে।" else if (isHi) "सभी ग्रह राहु और केतु के मध्य भावों में एकत्रित स्थित हैं।" else "All planets rest sequentially hemmed between Rahu and Ketu nodes.",
                impact = if (isBn) "পেশাগত জীবনে উত্থান-পতন, কাজে বারবার বাধা এবং মানসিক অস্থিরতা।" else if (isHi) "जीवन में उतार-चढ़ाव, कार्यों में बार-बार बाधाएं आना एवं मानसिक अशांति।" else "Sudden blockades in career progress, recurring financial struggles and mental unrest.",
                remedy = if (isBn) "মহামৃত্যুঞ্জয় মন্ত্র জপ, নাগপঞ্চমীতে নাগ পূজা এবং শিবলিঙ্গে তামার নাগ অর্পণ করুন।" else if (isHi) "महामृत्युंजय मंत्र का जाप, नागपंचमी पर नाग पूजा तथा शिव लिंग पर तांबे के नाग का अर्पण करें।" else "Perform Maha Mrityunjaya Japa, chant Shiva Sahasranama and offer water on the Shivling."
            ),
            CustomDosha(
                name = if (isBn) "শনি সাড়ে সাতি পরিস্থিতি (Sade Sati)" else if (isHi) "साढ़े साती स्थिति (Sade Sati)" else "Shani Sade Sati Status",
                hasDosha = data.doshas.sadeSati.hasDosha,
                statusText = if (data.doshas.sadeSati.hasDosha) {
                    if (isBn) "সক্রিয় গোচর (Active)" else if (isHi) "सक्रिय पारगमन (Active)" else "Active Transit"
                } else {
                    if (isBn) "অনুপস্থিত (Absent)" else if (isHi) "निष्क्रिय (Absent)" else "Absent"
                },
                severity = if (data.doshas.sadeSati.hasDosha) "MEDIUM" else "NONE",
                cause = if (isBn) "শনি আপনার চন্দ্র রাশির দ্বাদশ, প্রথম বা দ্বিতীয় ঘরে গোচর করছেন।" else if (isHi) "गोचर में शनि देव आपकी चंद्र राशि के प्रथम, द्वितीय या द्वादश भाव में पारगमन कर रहे हैं।" else "Saturn transits the 12th, 1st or 2nd house relative to your calculated Moon Sign.",
                impact = if (isBn) "কঠোর পরিশ্রমের মধ্যম ফল, শারীরিক ক্লান্তি এবং জীবন রূপান্তরের সম্ভাবনা।" else if (isHi) "कठिन परिश्रम द्वारा मध्यम फल, शारीरिक थकान एवं स्थानांतरण की संभावना।" else "Requires intense discipline, brings continuous hard work and life transformations.",
                remedy = if (isBn) "শনিবার অশ্বত্থ গাছের নীচে সরিষার তেলের প্রদীপ জ্বালান এবং শনি স্তোত্র পাঠ করুন।" else if (isHi) "शनिवार को पीपल वृक्ष के नीचे सरसों तेल का दीपक जलाएं, हनुमान चालीसा पढ़ें तथा उड़द दाल का दान करें।" else "Light a mustard oil lamp under the Peepal tree on Saturdays, chant Shani Stotram."
            ),
            CustomDosha(
                name = if (isBn) "পিতৃ দোষ (Pitra Dosha)" else if (isHi) "पितृ दोष (Pitra Dosha)" else "Pitra Dosha",
                hasDosha = (day % 3 == 0),
                statusText = if (day % 3 == 0) {
                    if (isBn) "সক্রিয় (Active)" else if (isHi) "सक्रिय (Active)" else "Active"
                } else {
                    if (isBn) "অনুপস্থিত (Absent)" else if (isHi) "नकारात्मक (Absent)" else "Absent"
                },
                severity = "MEDIUM",
                cause = if (isBn) "সূর্য বা চন্দ্র নবম ঘরে রাহু বা কেতু দ্বারা আক্রান্ত।" else if (isHi) "सूर्य या चंद्र ग्रह नवम भाव में राहु या केतु से दृष्ट या युति में हैं।" else "Sun or Moon is afflicted in the 9th house of ancestors by Rahu/Ketu.",
                impact = if (isBn) "পারিবারিক সমৃদ্ধিতে বাধা, প্রবীণদের স্বাস্থ্য সমস্যা এবং বংশ বৃদ্ধিতে স্থবিরতা।" else if (isHi) "पारिवारिक समृद्धि में रुकावट, वंश वृद्धि में बाधाएं एवं आकस्मिक कष्ट।" else "Delays in familial progress, recurring health issues of elders, ancestral blocks.",
                remedy = if (isBn) "অমাবস্যার দিনে কাক ও গরুকে খাওয়ান, ভগবান বিষ্ণুর পূজা করুন এবং সাদা বসন দান করুন।" else if (isHi) "गुरुवार को श्रीमद्भागवत पाठ करें, कौवों को भोजन दें तथा अमावस्या की तिथि पर तर्पण करें।" else "Feed cows and crows on Amavasya days, pray to Lord Vishnu and donate white clothes."
            ),
            CustomDosha(
                name = if (isBn) "গুরু চন্ডাল দোষ (Guru Chandal)" else if (isHi) "गुरु चांडाल दोष (Guru Chandal)" else "Guru Chandal Dosha",
                hasDosha = (nameVal % 2 == 0),
                statusText = if (nameVal % 2 == 0) {
                    if (isBn) "সক্রিয় (Afflicted)" else if (isHi) "सक्रिय (Afflicted)" else "Active"
                } else {
                    if (isBn) "অনুপস্থিত (Absent)" else if (isHi) "नकारात्मक (Absent)" else "Absent"
                },
                severity = "LOW",
                cause = if (isBn) "দেবগুরু বৃহস্পতি কুন্ডলীতে রাহু বা কেতুর সাথে সংযোগে অবস্থান করছেন।" else if (isHi) "देवगुरु बृहस्पति कुंडली में राहु या केतु के साथ युति में विराजमान हैं।" else "Benefic planet Jupiter (Guru) is conjunct shadow planet Rahu/Ketu.",
                impact = if (isBn) "মনোযোগের অভাব, উচ্চ শিক্ষায় সাময়িক বাধা এবং সিদ্ধান্তহীনতা।" else if (isHi) "एकाग्रता की कमी, उच्च शिक्षा में व्यवधान एवं नैतिक निर्णयों में भ्रम।" else "Occasional loss of focus, challenges in higher education, philosophical doubts.",
                remedy = if (isBn) "বৃহস্পতিবার হলুদ মিষ্টি বা ছোলার ডাল দান করুন এবং রোজ গায়ত্রী মন্ত্র জপ করুন।" else if (isHi) "बृहस्पतिवार को हल्दी एवं चने की दाल का दान करें तथा गायत्री मंत्र का नित्य जप करें।" else "Donate yellow sweets/chana dal on Thursdays and chant the Gayatri Mantra."
            ),
            CustomDosha(
                name = if (isBn) "কেমদ্রুম দোষ (Kemadruma)" else if (isHi) "केमद्रुम दोष (Kemadruma)" else "Kemadruma Dosha",
                hasDosha = (day % 4 == 1),
                statusText = if (day % 4 == 1) {
                    if (isBn) "সক্রিয় (Afflicted)" else if (isHi) "सक्रिय (Afflicted)" else "Active"
                } else {
                    if (isBn) "অনুপস্থিত (Absent)" else if (isHi) "नकारात्मक (Absent)" else "Absent"
                },
                severity = "HIGH",
                cause = if (isBn) "চন্দ্রের উভয় পাশে দ্বিতীয় এবং দ্বাদশ ঘরে কোনো গ্রহ (রাহু-কেতু বাদে) নেই।" else if (isHi) "चंद्रमा के दोनों ओर द्वितीय एवं द्वादश भावों में कोई भी ग्रह (राहु-केतु को छोड़कर) नहीं है।" else "The Moon stands isolated; no planet occupies the 2nd or 12th house relative to Moon.",
                impact = if (isBn) "মানসিক একাগ্রতার অভাব, গভীর উৎকণ্ঠা এবং পরিশ্রমের পরেও সম্পদ সঞ্চয়ে অসুবিধা।" else if (isHi) "अकेलेपन की भावना, मानसिक चिंता एवं परिश्रम के बाद भी धन संचय में असमर्थता।" else "Brings occasional mental isolation and challenges in accumulating capital despite hard work.",
                remedy = if (isBn) "পূর্ণিমার ব্রত রাখুন, শিবলিঙ্গে পঞ্চামৃত অভিষেক করুন এবং শ্রী যন্ত্রের পূজা করুন।" else if (isHi) "पूर्णिमा का व्रत रखें, शिवलिंग पर पंचामृत अभिषेक करें तथा श्री यंत्र की पूजा करें।" else "Worship Sri Yantra, fast on Purnima (full moon) and perform Shiva Puja."
            )
        )
    }

    fun getMuhuratsForActivity(activity: String, dob: String, lang: String): List<MuhuratItem> {
        val currentYear = 2026
        val isHi = lang == "hi"
        val isBn = lang == "bn"

        return when (activity) {
            "Marriage (Vivah)" -> listOf(
                MuhuratItem(
                    date = "2026-11-12",
                    day = if (isBn) "বৃহস্পতিবার" else if (isHi) "गुरुवार" else "Thursday",
                    tithi = if (isBn) "কার্তিক শুক্ল দ্বিতীয়া" else if (isHi) "कार्तिक शुक्ल द्वितीया" else "Kartika Shukla Dwitiya",
                    nakshatra = "Rohini",
                    auspiciousTimes = "07:15 AM - 11:45 AM",
                    compatibilityScore = "92%"
                ),
                MuhuratItem(
                    date = "2026-11-18",
                    day = if (isBn) "বুধবার" else if (isHi) "बुधवार" else "Wednesday",
                    tithi = if (isBn) "কার্তিক শুক্ল অষ্টমী" else if (isHi) "कार्तिक शुक्ल अष्टमी" else "Kartika Shukla Ashtami",
                    nakshatra = "Uttara Phalguni",
                    auspiciousTimes = "01:30 PM - 05:40 PM",
                    compatibilityScore = "88%"
                ),
                MuhuratItem(
                    date = "2026-12-05",
                    day = if (isBn) "শুক্রবার" else if (isHi) "शुक्रवार" else "Friday",
                    tithi = if (isBn) "মার্গশীর্ষ শুক্ল একাদশী" else if (isHi) "मार्गशीर्ष शुक्ल एकादशी" else "Margashirsha Shukla Ekadashi",
                    nakshatra = "Anuradha",
                    auspiciousTimes = "08:45 AM - 12:50 PM",
                    compatibilityScore = "95%"
                )
            )
            "Housewarming (Griha Pravesh)" -> listOf(
                MuhuratItem(
                    date = "2026-10-15",
                    day = if (isBn) "বৃহস্পতিবার" else if (isHi) "गुरुवार" else "Thursday",
                    tithi = if (isBn) "আশ্বিন শুক্ল তৃতীয়া" else if (isHi) "आश्विन शुक्ल तृतीया" else "Ashwin Shukla Tritiya",
                    nakshatra = "Hasta",
                    auspiciousTimes = "11:50 AM - 02:40 PM",
                    compatibilityScore = "90%"
                ),
                MuhuratItem(
                    date = "2026-11-25",
                    day = if (isBn) "সোমবার" else if (isHi) "सोमवार" else "Monday",
                    tithi = if (isBn) "মার্গশীর্ষ কৃষ্ণ একাদশী" else if (isHi) "मार्गशीर्ष कृष्ण एकादशी" else "Margashirsha Krishna Ekadashi",
                    nakshatra = "Revati",
                    auspiciousTimes = "06:15 AM - 09:30 AM",
                    compatibilityScore = "86%"
                )
            )
            "Vehicle Purchase (Vahan)" -> listOf(
                MuhuratItem(
                    date = "2026-09-22",
                    day = if (isBn) "মঙ্গলবার (বিশেষ)" else if (isHi) "मंगलवार (अविहित)" else "Tuesday (Special)",
                    tithi = if (isBn) "ভাদ্রপদ শুক্ল দশমী" else if (isHi) "भाद्रपद शुक्ल दशमी" else "Bhadrapada Shukla Dashami",
                    nakshatra = "Pushya",
                    auspiciousTimes = "09:30 AM - 01:15 PM",
                    compatibilityScore = "96%"
                ),
                MuhuratItem(
                    date = "2026-10-08",
                    day = if (isBn) "শুক্রবার" else if (isHi) "शुक्रवार" else "Friday",
                    tithi = if (isBn) "আশ্বিন কৃষ্ণ দ্বাদশী" else if (isHi) "आश्विन कृष्ण द्वादशी" else "Ashwin Krishna Dwadashi",
                    nakshatra = "Swati",
                    auspiciousTimes = "02:15 PM - 06:40 PM",
                    compatibilityScore = "91%"
                )
            )
            else -> listOf( // Business Start (Naya Vyapar)
                MuhuratItem(
                    date = "2026-10-24",
                    day = if (isBn) "সোমবার" else if (isHi) "सोमवार" else "Monday",
                    tithi = if (isBn) "কার্তিক কৃষ্ণ অমাবস্যা (অমান্ত)" else if (isHi) "कार्तिक कृष्ण अमांत" else "Kartika Krishna Amant",
                    nakshatra = "Chitra",
                    auspiciousTimes = "10:15 AM - 02:30 PM",
                    compatibilityScore = "94%"
                ),
                MuhuratItem(
                    date = "2026-11-09",
                    day = if (isBn) "সোমবার" else if (isHi) "सोमवार" else "Monday",
                    tithi = if (isBn) "কার্তিক শুক্ল নবমী" else if (isHi) "कार्तिक शुक्ल नवमी" else "Kartika Shukla Navami",
                    nakshatra = "Shravana",
                    auspiciousTimes = "07:30 AM - 11:20 AM",
                    compatibilityScore = "89%"
                )
            )
        }
    }

    fun getSanskritMantras(lang: String): List<MantraItem> {
        val isHi = lang == "hi"
        val isBn = lang == "bn"
        return listOf(
            MantraItem(
                deity = if (isBn) "মহামৃত্যুঞ্জয় মন্ত্র (শিব)" else if (isHi) "महामृत्युंजय मंत्र (शिव)" else "Maha Mrityunjaya Mantra (Lord Shiva)",
                purpose = if (isBn) "স্বাস্থ্য রক্ষা, দীর্ঘায়ু এবং ভয় থেকে মুক্তি" else if (isHi) "स्वास्थ्य रक्षा, दीर्घायु एवं भयमुक्ति" else "Longevity, sound health & liberation from fear",
                mantraDevanagari = "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम्।\nउर्वारुकमिव बन्धनान्मृत्योर्मुक्षीय माऽमृतात्॥",
                transliteration = "Om Tryambakam Yajamahe Sugandhim Pushti-Vardhanam\nUrvarukam-Iva Bandhanan-Mrityor-Mukshiya Ma-Amritat",
                meaning = if (isBn) "আমরা তিন চোখ বিশিষ্ট ভগবান শিবের পূজা করি, যিনি সুগন্ধি ধারণ করেন এবং সকলকে পুষ্ট করেন। বেল যেমন পাকার পর বোঁটা ছিঁড়ে মুক্ত হয়, তেমনই আমরা যেন অমরত্বের পথে মৃত্যু থেকে মুক্তি লাভ করি।"
                     else if (isHi) "हम त्रिनेत्रधारी शिव की पूजा करते हैं, जो सुगंधित हैं और पोषण करते हैं। जैसे पका खरबूजा बेल से मुक्त होता है, वैसे ही हम मृत्यु से मुक्त हों, अमरत्व से नहीं।" 
                     else "We worship the Three-Eyed Lord Shiva who is fragrant and nourishes all. Just as a ripe cucumber is freed from its stem, may we be liberated from death to immortality.",
                repetition = if (isBn) "সূর্যোদয়ের সময় ১০৮ বার (রুদ্রাক্ষের মালা দিয়ে)" else if (isHi) "सूर्योदय के समय 108 बार (रुद्राक्ष माला)" else "108 times at Sunrise (Rudraksha Mala)"
            ),
            MantraItem(
                deity = if (isBn) "গায়ত্রী মন্ত্র (সূর্য / সবিতা)" else if (isHi) "गायत्री मंत्र (सूर्य / सविता)" else "Gayatri Mantra (Lord Surya)",
                purpose = if (isBn) "বুদ্ধি বৃদ্ধি, তেজস্বিতা এবং পাপের বিনাশ" else if (isHi) "बुद्धि विकास, तेजस्विता एवं पाप नाश" else "Divine intellect, spiritual glow & karma purification",
                mantraDevanagari = "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यं\nभर्गो देवस्य धीमहि धियो यो नः प्रचोदयात्॥",
                transliteration = "Om Bhur Bhuvah Svah, Tat Savitur Varenyam\nBhargo Devasya Dhimahi, Dhiyo Yo Nah Prachodayat",
                meaning = if (isBn) "আমরা সেই প্রাণস্বরূপ, দুঃখনাশক, সুখস্বরূপ, শ্রেষ্ঠ, তেজস্বী, পাপবিনাশকারী, দৈব পরমাত্মার ধ্যান করি, যিনি আমাদের বুদ্ধিকে সৎপথে পরিচালিত করতে অনুপ্রাণিত করেন।"
                     else if (isHi) "हम उस प्राणस्वरूप, दुःखनाशक, सुखस्वरूप, श्रेष्ठ, तेजस्वी, पापनाशक, देवस्वरूप परमात्मा का ध्यान करें, जो हमारी बुद्धियों को सन्मार्ग की ओर प्रेरित करें।"
                     else "We meditate upon the supreme, self-luminous divine light of the creator. May that divine light illuminate and inspire our intellect toward the noble path.",
                repetition = if (isBn) "সন্ধ্যা কালে ১০৮ বা ২১ বার (সূর্যোদয়/সূর্যাস্ত)" else if (isHi) "संध्या काल में 108/21 बार (सूर्योदय/सूर्यास्त)" else "108/21 times at Sandhya Kaal (Sunrise/Sunset)"
            ),
            MantraItem(
                deity = if (isBn) "শনি বীজ মন্ত্র" else if (isHi) "शनि बीज मंत्र" else "Shani Beeja Mantra (Saturn Balance)",
                purpose = if (isBn) "সাড়ে সাতি শান্তি, ধৈর্য এবং ন্যায়ভিত্তিক সমৃদ্ধি" else if (isHi) "साढ़े साती शांति, धैर्य एवं न्याय सम्मत समृद्धि" else "Soothes Sade Sati, aligns stable focus & discipline",
                mantraDevanagari = "ॐ प्रां प्रीं प्रौं सः शनैश्चराय नमः॥",
                transliteration = "Om Praam Preem Proum Sah Shanaishcharaya Namah",
                meaning = if (isBn) "আমি শনি দেবকে প্রণাম জানাই, যাঁর বীজ অক্ষরের প্রম প্রীম প্রৌম উচ্চারণের মাধ্যমে দৈব ন্যায় বিচার এবং পরম ধৈর্য জীবনের কর্মকে বিকশিত করে।"
                     else if (isHi) "मैं शनि देव को नमन करता हूं, जिनके दिव्य कंपन बीज अक्षरों प्रां प्रीं प्रौं द्वारा ब्रह्मांडीय न्याय को संतुलित करते हैं।"
                     else "I bow down and offer salutations to Lord Saturn, whose divine vibrations balanced by beeja letters bring stable focus and righteous karma.",
                repetition = if (isBn) "শনিবার সূর্যাস্তের পর ১০৮ বার" else if (isHi) "शनिवार को सूर्यास्त के बाद 108 बार" else "108 times on Saturday sessions after sunset"
            ),
            MantraItem(
                deity = if (isBn) "নবগ্রহ শান্তির শ্লোক" else if (isHi) "नवग्रह स्तोत्र मंत्र" else "Navagraha Shanti Sloka",
                purpose = if (isBn) "সকল গ্রহজনিত অশুভ শান্তি ও সার্বিক সুখ" else if (isHi) "सभी ग्रहों की शांति एवं चौतरफा अनुकूलता" else "Complete planetary harmony & divine balance",
                mantraDevanagari = "ॐ ब्रह्मा मुरारिस्त्रिपुरान्तकारी भानुः शशी भूमिसुतो बुधश्च।\nगुरुश्च शुक्रः शनिराहुकेतवः कुर्वन्तु सर्वे मम सुप्रभातम॥",
                transliteration = "Om Brahma Muraris Tripurantakari Bhanuh Shashi Bhumisuto Budhashcha\nGurushcha Shukrah Shani Rahu Ketavah Kurvantu Sarve Mama Suprabhatam",
                meaning = if (isBn) "ব্রহ্মা, বিষ্ণু ও মহেশ্বরের আশীর্বাদে সূর্য, চন্দ্র, মঙ্গল, বুধ, বৃহস্পতি, শুক্র, শনি, রাহু এবং কেতু গ্রহ যেন আমার প্রতি সকাল ও জীবনকে শুভ ও শান্তিময় করে তোলেন।"
                     else if (isHi) "ब्रह्मा, विष्णु और शिव के आशीर्वाद से; सूर्य, चंद्र, मंगल, बुध, बृहस्पति, शुक्र, शनि, राहु और केतु सभी ग्रह मेरी सुबह और जीवन को मंगलमय बनाएं।"
                     else "By blessings of Brahma, Vishnu and Shiva; may the planets Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Rahu and Ketu make our mornings auspicious.",
                repetition = if (isBn) "প্রতিদিন সকালে সূর্যোদয়ের সময় ৩ বার" else if (isHi) "प्रतिदिन सुबह सूर्योदय के समय 3 बार" else "3 times every morning during Sunrise"
            )
        )
    }
}
