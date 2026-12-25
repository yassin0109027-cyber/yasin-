package com.example.data

import com.example.R

object SalonCatalog {

    val categories: List<ServiceCategory> = listOf(
        ServiceCategory(
            id = ServiceCategoryId.HAIR,
            titleAr = "قسم الشعر",
            subtitleAr = "قص، صبغات، علاج",
            imageRes = R.drawable.img_hair_service,
        ),
        ServiceCategory(
            id = ServiceCategoryId.SKINCARE,
            titleAr = "العناية بالبشرة",
            subtitleAr = "هيدرافيشل، ديرما بن",
            imageRes = R.drawable.img_makeup_skincare,
        ),
        ServiceCategory(
            id = ServiceCategoryId.MAKEUP,
            titleAr = "المكياج",
            subtitleAr = "سواريه، خطوبة، ناعم",
            imageRes = R.drawable.img_hijab_gallery,
        ),
        ServiceCategory(
            id = ServiceCategoryId.NAILS,
            titleAr = "العناية بالأظافر",
            subtitleAr = "مانيكير، باديكير، جيل",
            imageRes = R.drawable.img_makeup_skincare,
        ),
        ServiceCategory(
            id = ServiceCategoryId.BRIDAL,
            titleAr = "باقات العرايس",
            subtitleAr = "تجهيز كامل ويوم الفرح",
            imageRes = R.drawable.img_bridal_banner,
        ),
    )

    val services: List<SalonService> = listOf(
        // Hair Services
        SalonService(
            id = "hair_cut_style",
            categoryId = ServiceCategoryId.HAIR,
            nameAr = "قص وتسريح وسيشوار",
            descriptionAr = "قصة عصرية تناسب ملامح وجهك مع سيشوار لامع وتثبيت طبيعي.",
            priceSar = 150,
            durationMinutes = 60,
            rating = 4.9,
            reviewCount = 124,
            imageRes = R.drawable.img_hair_service,
            popular = true,
        ),
        SalonService(
            id = "hair_balayage",
            categoryId = ServiceCategoryId.HAIR,
            nameAr = "صبغة بالياج أو أومبريه",
            descriptionAr = "تدرج لوني طبيعي خالي من الأمونيا مع ماسك ترطيب وحماية للأطراف.",
            priceSar = 420,
            durationMinutes = 120,
            rating = 4.9,
            reviewCount = 96,
            imageRes = R.drawable.img_hair_service,
            popular = true,
        ),
        SalonService(
            id = "hair_protein",
            categoryId = ServiceCategoryId.HAIR,
            nameAr = "جلسة بروتين علاجي",
            descriptionAr = "تنعيم وإصلاح عميق للشعر التالف بمكونات عضوية ولمعان حريري.",
            priceSar = 350,
            durationMinutes = 90,
            rating = 4.8,
            reviewCount = 82,
            imageRes = R.drawable.img_hair_service,
        ),
        SalonService(
            id = "hair_filler_caviar",
            categoryId = ServiceCategoryId.HAIR,
            nameAr = "فيلر وكافيار للشعر",
            descriptionAr = "جلسة علاجية فاخرة لإعادة الكثافة والمرونة واللمعان الفوري.",
            priceSar = 280,
            durationMinutes = 60,
            rating = 4.9,
            reviewCount = 61,
            imageRes = R.drawable.img_hair_service,
        ),

        // Skincare Services
        SalonService(
            id = "skin_hydra",
            categoryId = ServiceCategoryId.SKINCARE,
            nameAr = "تنظيف بشرة هيدرافيشل",
            descriptionAr = "تنظيف عميق للمسام، تقشير لطيف وترطيب مكثف بسيروم الفيتامينات.",
            priceSar = 250,
            durationMinutes = 45,
            rating = 4.9,
            reviewCount = 148,
            imageRes = R.drawable.img_makeup_skincare,
            popular = true,
        ),
        SalonService(
            id = "skin_dermapen",
            categoryId = ServiceCategoryId.SKINCARE,
            nameAr = "جلسة ديرما بن للنضارة",
            descriptionAr = "تحفيز الكولاجين وتوحيد لون البشرة مع أمبولات هيالورونيك أسيد.",
            priceSar = 320,
            durationMinutes = 60,
            rating = 4.8,
            reviewCount = 74,
            imageRes = R.drawable.img_makeup_skincare,
        ),
        SalonService(
            id = "skin_glow",
            categoryId = ServiceCategoryId.SKINCARE,
            nameAr = "جلسة نضارة وترطيب عميق",
            descriptionAr = "ماسك ذهب وكولاجين مع مساج استرخائي للوجه لتجديد الإشراقة.",
            priceSar = 210,
            durationMinutes = 45,
            rating = 4.9,
            reviewCount = 89,
            imageRes = R.drawable.img_makeup_skincare,
        ),

        // Makeup Services
        SalonService(
            id = "makeup_soiree",
            categoryId = ServiceCategoryId.MAKEUP,
            nameAr = "مكياج سواريه فاخر",
            descriptionAr = "إطلالة متكاملة تدوم طوال السهرة مع تركيب رموش طبيعية وتجهيز بشرة.",
            priceSar = 290,
            durationMinutes = 60,
            rating = 5.0,
            reviewCount = 112,
            imageRes = R.drawable.img_hijab_gallery,
            popular = true,
        ),
        SalonService(
            id = "makeup_engagement",
            categoryId = ServiceCategoryId.MAKEUP,
            nameAr = "مكياج خطوبة ملكي",
            descriptionAr = "تنسيق ألوان راقي يبرز جمال الملامح مع تجربة سابقة ولفة طرحة اختيارية.",
            priceSar = 480,
            durationMinutes = 90,
            rating = 4.9,
            reviewCount = 67,
            imageRes = R.drawable.img_bridal_banner,
        ),
        SalonService(
            id = "makeup_soft",
            categoryId = ServiceCategoryId.MAKEUP,
            nameAr = "مكياج خفيف للمناسبات",
            descriptionAr = "لمسة ناعمة طبيعية ومشرقة مثالية للتجمعات الصباحية والعائلية.",
            priceSar = 190,
            durationMinutes = 45,
            rating = 4.8,
            reviewCount = 95,
            imageRes = R.drawable.img_hijab_gallery,
        ),

        // Nails Services
        SalonService(
            id = "nails_manicure",
            categoryId = ServiceCategoryId.NAILS,
            nameAr = "مانيكير كلاسيك وسبا",
            descriptionAr = "عناية كاملة بالأظافر وإزالة الجلد الميت مع تقشير وترطيب لليدين.",
            priceSar = 110,
            durationMinutes = 30,
            rating = 4.8,
            reviewCount = 104,
            imageRes = R.drawable.img_makeup_skincare,
        ),
        SalonService(
            id = "nails_pedicure",
            categoryId = ServiceCategoryId.NAILS,
            nameAr = "باديكير علاجي واسترخائي",
            descriptionAr = "حمام أملاح عطرية وتنعيم عميق مع مساج لطيف للقدمين.",
            priceSar = 130,
            durationMinutes = 45,
            rating = 4.9,
            reviewCount = 131,
            imageRes = R.drawable.img_makeup_skincare,
            popular = true,
        ),
        SalonService(
            id = "nails_hardgel",
            categoryId = ServiceCategoryId.NAILS,
            nameAr = "هارد جيل مع لون ثابت",
            descriptionAr = "تقوية طبيعية للأظافر بهارد جيل شفاف أو ألوان نيود وفرنش أنيقة.",
            priceSar = 220,
            durationMinutes = 75,
            rating = 4.9,
            reviewCount = 78,
            imageRes = R.drawable.img_makeup_skincare,
        ),
        SalonService(
            id = "nails_acrylic",
            categoryId = ServiceCategoryId.NAILS,
            nameAr = "أكريليك بتصميم خاص",
            descriptionAr = "إطالة وتشكيل أظافر بدقة عالية مع خيارات تزيين راقية.",
            priceSar = 260,
            durationMinutes = 90,
            rating = 4.8,
            reviewCount = 59,
            imageRes = R.drawable.img_makeup_skincare,
        ),

        // Bridal Packages
        SalonService(
            id = "bridal_royal",
            categoryId = ServiceCategoryId.BRIDAL,
            nameAr = "باقة العروس الملكية",
            descriptionAr = "تجهيز كامل ليوم الزفاف: مكياج عروس، تسريحة أو لفة طرحة فاخرة، عناية بشرة وأظافر.",
            priceSar = 1800,
            durationMinutes = 240,
            rating = 5.0,
            reviewCount = 64,
            imageRes = R.drawable.img_bridal_banner,
            popular = true,
            bridalDiscountPercent = 20,
        ),
        SalonService(
            id = "bridal_pre_wedding",
            categoryId = ServiceCategoryId.BRIDAL,
            nameAr = "باقة تجهيز قبل الفرح",
            descriptionAr = "جلسة هيدرافيشل، نضارة، فيلر شعر، ومانيكير وباديكير قبل الموعد بـ 3 أيام.",
            priceSar = 950,
            durationMinutes = 180,
            rating = 4.9,
            reviewCount = 48,
            imageRes = R.drawable.img_bridal_banner,
        ),
        SalonService(
            id = "bridal_hijab_wrap",
            categoryId = ServiceCategoryId.BRIDAL,
            nameAr = "لفة طرحة وحجاب ملكية",
            descriptionAr = "تصميم لفة طرحة متقنة بالتاج أو اللؤلؤ تناسب فستان الزفاف أو الخطوبة.",
            priceSar = 240,
            durationMinutes = 45,
            rating = 5.0,
            reviewCount = 87,
            imageRes = R.drawable.img_hijab_gallery,
        ),
    )

    val specialists: List<Specialist> = listOf(
        Specialist(
            id = "rania",
            nameAr = "أ. رانيا",
            titleAr = "خبيرة شعر",
            primaryCategory = ServiceCategoryId.HAIR,
            rating = 4.9,
            reviewCount = 120,
            initials = "ر",
            portraitRes = R.drawable.img_hair_service,
        ),
        Specialist(
            id = "mira",
            nameAr = "أ. ميرا",
            titleAr = "خبيرة بشرة",
            primaryCategory = ServiceCategoryId.SKINCARE,
            rating = 4.9,
            reviewCount = 108,
            initials = "م",
            portraitRes = R.drawable.img_makeup_skincare,
        ),
        Specialist(
            id = "leen",
            nameAr = "أ. لين",
            titleAr = "خبيرة مكياج",
            primaryCategory = ServiceCategoryId.MAKEUP,
            rating = 5.0,
            reviewCount = 142,
            initials = "ل",
            portraitRes = R.drawable.img_hijab_gallery,
        ),
        Specialist(
            id = "dana",
            nameAr = "أ. دانا",
            titleAr = "فنية أظافر",
            primaryCategory = ServiceCategoryId.NAILS,
            rating = 4.8,
            reviewCount = 94,
            initials = "د",
            portraitRes = null,
        ),
        Specialist(
            id = "salma",
            nameAr = "أ. سلمى",
            titleAr = "عرايس وحجاب",
            primaryCategory = ServiceCategoryId.BRIDAL,
            rating = 5.0,
            reviewCount = 88,
            initials = "س",
            portraitRes = R.drawable.img_bridal_banner,
        ),
    )

    val galleryItems: List<GalleryItem> = listOf(
        GalleryItem(
            id = "gal_hijab_1",
            titleAr = "لفة حجاب حرير شامبين",
            category = GalleryCategoryId.HIJAB,
            specialistName = "أ. سلمى",
            consentLabel = "تصوير موديل بموافقة الصالون",
            linkedServiceId = "bridal_hijab_wrap",
            imageRes = R.drawable.img_hijab_gallery,
            aspectHeightRatio = 1.25f,
        ),
        GalleryItem(
            id = "gal_bridal_1",
            titleAr = "إطلالة عروس ملكية بالتاج",
            category = GalleryCategoryId.BRIDAL,
            specialistName = "أ. سلمى",
            consentLabel = "بموافقة العميلة للنشر",
            linkedServiceId = "bridal_royal",
            imageRes = R.drawable.img_bridal_banner,
            aspectHeightRatio = 1.0f,
        ),
        GalleryItem(
            id = "gal_hair_1",
            titleAr = "ويفي كراميل بالياج",
            category = GalleryCategoryId.HAIR,
            specialistName = "أ. رانيا",
            consentLabel = "تصوير موديل الصالون",
            linkedServiceId = "hair_balayage",
            imageRes = R.drawable.img_hair_service,
            aspectHeightRatio = 1.15f,
        ),
        GalleryItem(
            id = "gal_makeup_1",
            titleAr = "مكياج ناعم بألوان دافئة",
            category = GalleryCategoryId.MAKEUP,
            specialistName = "أ. لين",
            consentLabel = "بموافقة الموديل",
            linkedServiceId = "makeup_soiree",
            imageRes = R.drawable.img_hijab_gallery,
            aspectHeightRatio = 1.2f,
        ),
        GalleryItem(
            id = "gal_hijab_2",
            titleAr = "لفة طرحة لؤلؤية للمناسبات",
            category = GalleryCategoryId.HIJAB,
            specialistName = "أ. سلمى",
            consentLabel = "تصوير موديل بموافقة الصالون",
            linkedServiceId = "bridal_hijab_wrap",
            imageRes = R.drawable.img_bridal_banner,
            aspectHeightRatio = 1.05f,
        ),
        GalleryItem(
            id = "gal_nails_1",
            titleAr = "ألوان نيود ولمعة سيروم",
            category = GalleryCategoryId.NAILS,
            specialistName = "أ. دانا",
            consentLabel = "تصوير خاص بالصالون",
            linkedServiceId = "nails_hardgel",
            imageRes = R.drawable.img_makeup_skincare,
            aspectHeightRatio = 0.95f,
        ),
    )

    val upcomingDates: List<DateOption> = listOf(
        DateOption("2026-12-26", "السبت", "٢٦", "ديسمبر", "السبت ٢٦ ديسمبر"),
        DateOption("2026-12-27", "الأحد", "٢٧", "ديسمبر", "الأحد ٢٧ ديسمبر"),
        DateOption("2026-12-28", "الإثنين", "٢٨", "ديسمبر", "الإثنين ٢٨ ديسمبر"),
        DateOption("2026-12-29", "الثلاثاء", "٢٩", "ديسمبر", "الثلاثاء ٢٩ ديسمبر"),
        DateOption("2026-12-30", "الأربعاء", "٣٠", "ديسمبر", "الأربعاء ٣٠ ديسمبر"),
        DateOption("2026-12-31", "الخميس", "٣١", "ديسمبر", "الخميس ٣١ ديسمبر"),
        DateOption("2027-01-01", "الجمعة", "١", "يناير", "الجمعة ١ يناير"),
    )

    private val closingMinutes = 22 * 60 // 10:00 PM

    fun buildAvailableSlots(totalDurationMinutes: Int): List<TimeSlotOption> {
        val starts = listOf(11 * 60, 12 * 60 + 30, 14 * 60, 16 * 60 + 30, 18 * 60, 19 * 60 + 30)
        val safeDuration = totalDurationMinutes.coerceAtLeast(30)
        return starts.map { start ->
            val fitsBeforeClose = (start + safeDuration) <= closingMinutes
            TimeSlotOption(
                minutesFromMidnight = start,
                labelAr = formatTimeAr(start),
                available = fitsBeforeClose,
            )
        }
    }

    fun formatTimeAr(minutesFromMidnight: Int): String {
        val normalized = minutesFromMidnight % (24 * 60)
        val hour24 = normalized / 60
        val min = normalized % 60
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = min.toString().padStart(2, '0')
        return "$hour12:$minStr $period"
    }

    fun formatArabicDuration(totalMinutes: Int): String {
        if (totalMinutes <= 0) return "لم يتم الاختيار"
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        val hoursPart = when (hours) {
            0 -> ""
            1 -> "ساعة"
            2 -> "ساعتان"
            in 3..10 -> "$hours ساعات"
            else -> "$hours ساعة"
        }
        val minsPart = if (mins > 0) "$mins دقيقة" else ""
        return when {
            hoursPart.isNotEmpty() && minsPart.isNotEmpty() -> "$hoursPart و$minsPart"
            hoursPart.isNotEmpty() -> hoursPart
            else -> minsPart
        }
    }

    fun findService(id: String): SalonService? = services.firstOrNull { it.id == id }

    fun categoryTitle(id: ServiceCategoryId): String =
        categories.firstOrNull { it.id == id }?.titleAr ?: "خدمات الصالون"

    fun servicesForCategory(id: ServiceCategoryId): List<SalonService> =
        services.filter { it.categoryId == id }
}
