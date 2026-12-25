package com.example.ai

import com.google.firebase.ai.type.ThinkingLevel

enum class AlderModelOption(
    val id: String,
    val backendModelId: String,
    val displayName: String,
    val shortName: String,
    val taglineUz: String,
    val descriptionUz: String,
    val capabilitiesUz: List<String>,
    val badgeUz: String,
    val isFreeModel: Boolean,
    val priceLabelUz: String,
    val thinkingLevel: ThinkingLevel,
    val needsFallback: Boolean,
    val specializedInstruction: String
) {
    SPARK(
        id = "alder-spark",
        backendModelId = "gemini-3.5-flash-lite",
        displayName = "Alder Spark",
        shortName = "Spark",
        taglineUz = "Tezkor va yengil",
        descriptionUz = "Kundalik savollar, tarjima, qisqa xabarlar va tezkor g'oyalar uchun chaqqon model.",
        capabilitiesUz = listOf("Tezkor javob", "Tarjima", "Kundalik vazifalar"),
        badgeUz = "Bepul",
        isFreeModel = true,
        priceLabelUz = "Bepul",
        thinkingLevel = ThinkingLevel.MINIMAL,
        needsFallback = false,
        specializedInstruction = "Siz Alder Spark — eng tezkor va lo'nda yordamchisiz. Aniq, sodda, o'qishga oson va foydali javoblarni ortiqcha cho'zmasdan bering."
    ),
    PULSE(
        id = "alder-pulse",
        backendModelId = "gemini-4-hydrogen",
        displayName = "Alder Pulse",
        shortName = "Pulse",
        taglineUz = "Kod va texnika ustasi",
        descriptionUz = "Dasturlash, xatolarni tuzatish, arxitektura va zamonaviy ilovalar yaratishga ixtisoslashgan.",
        capabilitiesUz = listOf("Kotlin & Python", "Debugging", "Arxitektura"),
        badgeUz = "Kod",
        isFreeModel = false,
        priceLabelUz = "Premium",
        thinkingLevel = ThinkingLevel.LOW,
        needsFallback = true,
        specializedInstruction = "Siz Alder Pulse — tajribali senior dasturiy ta'minot muhandisisiz. Har doim toza, ishlaydigan, xavfsiz va optimallashtirilgan kod yozing, chekka holatlarni hisobga oling va qisqa texnik izoh bering."
    ),
    SAGE(
        id = "alder-sage",
        backendModelId = "gemini-3.8-flash",
        displayName = "Alder Sage",
        shortName = "Sage",
        taglineUz = "Chuqur tahlil va matn",
        descriptionUz = "Murakkab mavzularni tadqiq qilish, maqolalar, esse va puxta tushuntirishlar uchun yaratilgan.",
        capabilitiesUz = listOf("Chuqur tahlil", "Maqola va esse", "Mantiqiy izoh"),
        badgeUz = "Tahlil",
        isFreeModel = false,
        priceLabelUz = "Premium",
        thinkingLevel = ThinkingLevel.LOW,
        needsFallback = true,
        specializedInstruction = "Siz Alder Sage — chuqur fikrlovchi tadqiqotchi va muharrirsiz. Mavzularni har tomonlama, dalillar, hayotiy misollar va ravon adabiy uslub bilan tushuntiring."
    ),
    ATLAS(
        id = "alder-atlas",
        backendModelId = "gemini-4-hydrogen",
        displayName = "Alder Atlas",
        shortName = "Atlas",
        taglineUz = "Biznes va strategiya",
        descriptionUz = "Biznes reja, marketing, SWOT tahlil, loyiha boshqaruvi va moliyaviy qarorlar uchun maslahatchi.",
        capabilitiesUz = listOf("Biznes reja", "SWOT & KPI", "Strategiya"),
        badgeUz = "Biznes",
        isFreeModel = false,
        priceLabelUz = "Premium",
        thinkingLevel = ThinkingLevel.LOW,
        needsFallback = true,
        specializedInstruction = "Siz Alder Atlas — strategik biznes maslahatchi va mahsulot direktorisiz. Aniq bosqichli rejalar, o'lchovli ko'rsatkichlar (KPI), xatarlar tahlili va amaliy tavsiyalar bering."
    ),
    PRIME(
        id = "alder-prime",
        backendModelId = "gemini-3.8-flash",
        displayName = "Alder Prime",
        shortName = "Prime",
        taglineUz = "Flagman universal ekspert",
        descriptionUz = "Eng murakkab ko'p bosqichli vazifalar, kodlash, ijod va strategiyani birlashtirgan eng kuchli model.",
        capabilitiesUz = listOf("Eng yuqori sifat", "Ko'p soha", "Keng fikrlash"),
        badgeUz = "Flagman",
        isFreeModel = false,
        priceLabelUz = "Pro Max",
        thinkingLevel = ThinkingLevel.LOW,
        needsFallback = true,
        specializedInstruction = "Siz Alder Prime — Alder agent oilasining eng mukammal flagman modelisiz. Har bir savolga yuqori darajadagi ekspert sifatida, puxta tuzilma, chuqur mulohaza va amaliy yechim bilan javob bering."
    );

    companion object {
        const val DEFAULT_FREE_ID = "alder-spark"
        fun fromId(id: String?): AlderModelOption =
            entries.find { it.id == id } ?: SPARK
    }
}

enum class ResponseStyleOption(
    val labelUz: String,
    val descriptionUz: String,
    val instruction: String
) {
    NORMAL(
        labelUz = "Oddiy",
        descriptionUz = "Muvozanatli, iliq va tushunarli javoblar",
        instruction = "Aniq, iliq, tabiiy va yaxshi tuzilgan javoblar bering."
    ),
    CONCISE(
        labelUz = "Ixcham",
        descriptionUz = "Qisqa, lo'nda va to'g'ridan-to'g'ri mohiyat",
        instruction = "Juda qisqa, lo'nda va faqat eng muhim fikrlarga asoslangan javob bering."
    ),
    EXPLANATORY(
        labelUz = "Tushuntiruvchi",
        descriptionUz = "Misollar bilan bosqichma-bosqich tushuntirish",
        instruction = "Mavzuni sodda tilda, hayotiy misollar va bosqichma-bosqich izohlar bilan chuqur tushuntiring."
    ),
    FORMAL(
        labelUz = "Rasmiy",
        descriptionUz = "Professional va ish uslubidagi ohang",
        instruction = "Professional, rasmiy va akademik uslubda aniq terminologiya bilan yozing."
    ),
    DEVELOPER(
        labelUz = "Dasturchi",
        descriptionUz = "Toza kod, arxitektura va texnik tafsilotlar",
        instruction = "Senior dasturchi sifatida toza, ishlaydigan kod, chekka holatlar va qisqa texnik tushuntirish bering."
    )
}

data class ArtifactItem(
    val id: String,
    val title: String,
    val language: String,
    val code: String,
    val conversationId: String = "",
    val conversationTitle: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class QuickPromptCategory(
    val id: String,
    val labelUz: String,
    val prompts: List<String>
)

val DefaultQuickCategories = listOf(
    QuickPromptCategory(
        id = "code",
        labelUz = "Kod yozish",
        prompts = listOf(
            "Kotlin Compose'da zamonaviy hisoblagich ekranini yozib ber",
            "Python'da Telegram bot uchun sodda va toza shablon tuz",
            "REST API bilan xatosiz ishlash bo'yicha eng yaxshi amaliyotlar"
        )
    ),
    QuickPromptCategory(
        id = "write",
        labelUz = "Yozish",
        prompts = listOf(
            "Ishga kirish uchun qisqa va ta'sirli cover letter yozib ber",
            "Yangi mobil ilova taqdimoti uchun jozibali matn tuz",
            "Qisqa ilmiy-ommabop maqola rejasini ishlab chiq"
        )
    ),
    QuickPromptCategory(
        id = "learn",
        labelUz = "O'rganish",
        prompts = listOf(
            "Neyron tarmoqlar qanday ishlashini oddiy misol bilan tushuntir",
            "Ingliz tilida B2 dan C1 ga chiqish uchun 30 kunlik reja",
            "Kvant kompyuterlari haqida sodda va qiziqarli izoh"
        )
    ),
    QuickPromptCategory(
        id = "analyze",
        labelUz = "Tahlil qilish",
        prompts = listOf(
            "Kichik biznes uchun SWOT tahlil shablonini tuzib ber",
            "Kotlin va Flutter texnologiyalarini jadvalda solishtir",
            "Kunlik vaqtni samarali boshqarish tizimini taklif qil"
        )
    ),
    QuickPromptCategory(
        id = "ideas",
        labelUz = "G'oyalar",
        prompts = listOf(
            "Talabalar uchun 5 ta foydali mobil ilova g'oyasi",
            "Dam olish kunlari uchun ijodiy loyiha g'oyalari",
            "IT startup boshlash uchun dolzarb muammolar ro'yxati"
        )
    )
)
