package com.halabja.admin.data

import com.halabja.admin.model.AdminBannerOption
import com.halabja.admin.model.AdminCategory
import com.halabja.admin.model.AdminPlaceItem
import com.halabja.admin.model.AdminRegion

object HalabjaDefaultPlacesSeed {
    val defaultPlaces: List<AdminPlaceItem> by lazy {
        listOf(
            AdminPlaceItem(
                id = "ahmad_awa_waterfall",
                nameKu = "تاڤگە و سەیرانگای ئەحمەدئاوا",
                subtitleKu = "بەناوبانگترین هاوینەهەوار و تاڤگەی هەڵەبجە و کوردستان",
                region = AdminRegion.AHMADAWA_ZALM,
                category = AdminCategory.WATERFALL_SPRING,
                bestSeasonKu = "بەهار و هاوین",
                distanceFromCenterKu = "٢٢ کم باکووری خۆرهەڵات",
                latitude = 35.3086,
                longitude = 46.0667,
                featured = true,
                published = true,
                descriptionKu = "سەیرانگا و تاڤگەی ئەحمەدئاوا گەوهەری گەشتیاری پارێزگای هەڵەبجەیە. ئاوی تاڤگەکە لە دڵی چیای هەورامانەوە بە نێو تاشەبەردی سپی و درەختی گوێز و چناردا دەڕژێتە خوارەوە و کەشێکی فێنک و سەرنجڕاکێش لە گەرمترین ڕۆژەکانی هاویندا دەبەخشێت.",
                guideOverviewKu = "ئێرە سەیرانگای ئەحمەدئاوایە؛ کاتێک هاژەی تاڤگەکە و فێنکیی باخە گوێزەکان تێکەڵ دەبن، هەر گەشتیارێک لێرە هەست دەکات لە ناو دڵی بەهەشتی کوردستاندایە.",
                highlightsKu = listOf(
                    "تاڤگە سەرەکییەکە و پلیکانەکانی سەرکەوتن بۆ سەر سەرچاوەکە.",
                    "کەپری گەشتیاری و چێشتخانە خۆماڵییەکان بە تەنیشت ئاوەکەوە.",
                    "بازاڕی گەشتیاری بەرهەمەکانی هەورامان (گوێز، هەنار، هەنجیر، سماق، کەلەپوور)."
                ),
                visitorTipsKu = "بەیانی زوو یان ڕۆژانی ئاسایی هەفتە سەردانی بکە بۆ ئارامی زیاتر؛ پێڵاوی گونجاو بۆ سەرکەوتنی پلیکانەکانی تاڤگەکە لەپێ بکە.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 1L
            ),
            AdminPlaceItem(
                id = "zalm_spring",
                nameKu = "سەرچاوە و هاوینەهەواری زەڵم",
                subtitleKu = "ئاوە زوڵاڵ و ساردەکەی داوێنی هەورامان",
                region = AdminRegion.AHMADAWA_ZALM,
                category = AdminCategory.WATERFALL_SPRING,
                bestSeasonKu = "بەهار، هاوین و پاییز",
                distanceFromCenterKu = "١٨ کم باکوور",
                latitude = 35.3033,
                longitude = 46.0211,
                featured = true,
                published = true,
                descriptionKu = "سەرچاوەی ئاوی زەڵم لە نزیک ناحیەی خورماڵ هەڵدەقوڵێت و بە یەکێک لە گەورەترین و پاکترین سەرچاوە ئاوییەکانی هەرێمی کوردستان دادەنرێت. دۆڵەکەی پڕە لە باخ و شوێنی حەوانەوەی گەشتیاری.",
                guideOverviewKu = "ئاوی زەڵم تەنها سەرچاوەیەکی سروشتی نییە، بەڵکو شادەماری ژیان و فێنکاییە بۆ هەموو ناوچەی خورماڵ و دەشتی شارەزوور.",
                highlightsKu = listOf(
                    "کانی و ئەشکەوتی هەڵقوڵانی ئاوی سارد و زوڵاڵ.",
                    "باخە چڕەکانی دەوروبەری چەمی زەڵم و سێبەری دارچنار.",
                    "پێشوازیکردن لە گەشتیاران لە کاتی پشوو و گەرمادا."
                ),
                visitorTipsKu = "پێش چوون بۆ ئەحمەدئاوا دەتوانیت وێستگەیەکی پشوو لە زەڵم بگریت و چای خۆماڵی بخۆیتەوە.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 2L
            ),
            AdminPlaceItem(
                id = "tawela_town",
                nameKu = "شارۆچکەی گەشتیاری تەوێڵە",
                subtitleKu = "شاری پێپلیکەیی و سەربانە جوانەکانی هەورامان",
                region = AdminRegion.HAWRAMAN,
                category = AdminCategory.MOUNTAIN_RESORT,
                bestSeasonKu = "بەهار، هاوین و سەرەتای پاییز",
                distanceFromCenterKu = "٣٦ کم باکووری خۆرهەڵات",
                latitude = 35.2067,
                longitude = 46.1856,
                featured = true,
                published = true,
                descriptionKu = "تەوێڵە لە ناو دڵی چیاکانی هەوراماندا هەڵکەوتووە و بە تەلارسازییە بەردینە پێپلیکەییەکەی دەناسرێتەوە، کە سەربانی هەر ماڵێک حەوشەی ماڵی سەرەوەیە. بە کەشوهەوای فێنک و باخەکانی گوێز و توو و ئاوی ساردەوە یەکێکە لە ناوازەترین شوێنە گەشتیارییەکانی کوردستان.",
                guideOverviewKu = "لە تەوێڵەدا مرۆڤ سەرسام دەبێت بە داهێنانی خەڵکی هەورامان؛ خانووە بەردینەکان و دارگوێزە سەدان ساڵەکان تابلۆیەکی جیهانییان دروست کردووە.",
                highlightsKu = listOf(
                    "تەلارسازیی پێپلیکەیی (بێ بەکارهێنانی چیمەنتۆ لە خانووە کۆنەکاندا).",
                    "باخە بەرفراوانەکانی گوێز، توو، ترێ و هەڵوژە.",
                    "بازاڕی کڵاشچێتی، شاڵی هەورامی و خواردنی ڕەسەنی وەک کلانە و دۆینە."
                ),
                visitorTipsKu = "کڵاشی دەستچنی تەوێڵە و گوێزی تازەی هەورامان وەک دیاری لەگەڵ خۆت بهێنەرەوە.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 3L
            ),
            AdminPlaceItem(
                id = "biyara_town",
                nameKu = "ناحیەی بیارە و باخەکانی",
                subtitleKu = "ئاوێتەبوونی سروشتی هەورامان، گوێز و فەرهەنگ",
                region = AdminRegion.HAWRAMAN,
                category = AdminCategory.MOUNTAIN_RESORT,
                bestSeasonKu = "بەهار، هاوین و پاییز",
                distanceFromCenterKu = "٢٩ کم خۆرهەڵات",
                latitude = 35.2264,
                longitude = 46.1181,
                featured = true,
                published = true,
                descriptionKu = "بیارە دڵی هەورامانە لە پارێزگای هەڵەبجە. شارۆچکەکە بە دۆڵە سەوزەکانی و کانیاوە زۆرەکانی و دارگوێز و توو و هەنجیرەوە، وێستگەیەکی سەرەکیی هەموو گەشتیارێکە کە ڕوو لە هەڵەبجە دەکات.",
                guideOverviewKu = "هەر کاتێک بە ڕێگای بیارەدا سەر دەکەویت، بۆنی گوێز و گەڵای تەڕ و دەنگی ئاو پێشوازیت لێ دەکەن؛ میواندۆستی خەڵکی بیارە لە هەموو جێیەک دەنگی داوەتەوە.",
                highlightsKu = listOf(
                    "باخە چڕەکانی گوێز و هەنجیر و توو.",
                    "سەیرانگاکانی سەر ڕێگای بیارە – تەوێڵە.",
                    "پیشەی دەستی کڵاش و جلوبەرگی ڕەسەنی هەورامی."
                ),
                visitorTipsKu = "ڕێگای نێوان بیارە و تەوێڵە چەندین شوێنی وەستانی تێدایە بۆ وێنەگرتن و چاخواردنەوە.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 4L
            ),
            AdminPlaceItem(
                id = "khanqah_biyara",
                nameKu = "خانەقای بیارە",
                subtitleKu = "مەڵبەندی دێرینی عیرفان، زانست و ئەدەبی کوردی",
                region = AdminRegion.HAWRAMAN,
                category = AdminCategory.MOSQUE_CULTURE,
                bestSeasonKu = "هەموو وەرزەکانی ساڵ",
                distanceFromCenterKu = "٣٠ کم خۆرهەڵات",
                latitude = 35.2252,
                longitude = 46.1205,
                featured = false,
                published = true,
                descriptionKu = "خانەقای بیارە یەکێکە لە گرنگترین مەڵبەندە ئایینی و مەعنەوی و مێژووییەکانی کوردستان، کە لە سەدەی نۆزدەیەمدا بنیاد نراوە و خزمەتێکی گەورەی بە فەرهەنگ و دەستنووس و ئەدەبی کوردی کردووە.",
                guideOverviewKu = "سەردانیکردنی خانەقای بیارە گەشتێکە بۆ ناو ئارامی و مێژووی زانست و ئەدەبی کوردی لە هەورامان.",
                highlightsKu = listOf(
                    "تەلارسازییە ڕەسەن و حەوشە ئارامەکەی خانەقا.",
                    "مێژووی پەیوەندیی لەگەڵ شاعیر و زانایانی وەک مەولەوی و قانع."
                ),
                visitorTipsKu = "ڕێز لە ئارامی و تایبەتمەندیی ئەم مەڵبەندە ئایینییە بگرە و جلوبەرگی گونجاو بپۆشە.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 5L
            ),
            AdminPlaceItem(
                id = "gulp_hanay_din",
                nameKu = "گوندەکانی گوڵپ و هانەی دن",
                subtitleKu = "دۆڵە ئارام و سروشتییەکانی هەورامان",
                region = AdminRegion.HAWRAMAN,
                category = AdminCategory.ORCHARD_NATURE,
                bestSeasonKu = "بەهار و پاییز",
                distanceFromCenterKu = "٢٤ کم خۆرهەڵات",
                latitude = 35.2110,
                longitude = 46.0820,
                featured = false,
                published = true,
                descriptionKu = "دوو گوندی ڕەسەنی هەورامانن کە لە نێو تاشەبەردە سپییەکان و باخە سەوزەکانی هەنار و گوێز و هەنجیردا هەڵکەوتوون و شوێنێکی بێدەنگ و نایابن بۆ سروشتدۆستان و پیادەڕەوی.",
                guideOverviewKu = "بۆ ئەوانەی بەدوای بێدەنگی سروشت و دیمەنی ڕەسەنی گوندەکانی هەوراماندا دەگەڕێن، گوڵپ و هانەی دن باشترین بژاردەن.",
                highlightsKu = listOf(
                    "دیمەنی تاشەبەرد و دارستانە سروشتییەکانی هەورامان.",
                    "بەرهەمی خۆماڵیی وەک ڕوبەهەنار، هەنجیر، سماق و مێوژ."
                ),
                visitorTipsKu = "ڕێگاکان پیچاوپێچن؛ بە هێواشی شۆفێری بکە و چێژ لە دیمەنی دۆڵەکان وەربگرە.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 6L
            ),
            AdminPlaceItem(
                id = "sargat_village",
                nameKu = "گوندی سەرگەت",
                subtitleKu = "گوندە فێنک و جوانەکەی بناری چیا",
                region = AdminRegion.HAWRAMAN,
                category = AdminCategory.ORCHARD_NATURE,
                bestSeasonKu = "بەهار و هاوین",
                distanceFromCenterKu = "٢١ کم باکووری خۆرهەڵات",
                latitude = 35.2572,
                longitude = 46.0778,
                featured = false,
                published = true,
                descriptionKu = "سەرگەت گوندێکی دڵگیری داوێنی هەورامانە لە نێوان خورماڵ و بیارەدا، کە بە باخی میوە و ئاوی سازگار و هەوای فێنکی شاخاوییەکەی دەناسرێتەوە.",
                guideOverviewKu = "سەرگەت نموونەی جوانی و زیندوویی گوندەکانی پارێزگای هەڵەبجەیە کە هەموو وەرزێک جێگەی سەرنجی میوانانە.",
                highlightsKu = listOf(
                    "کانی و ئاوی خاوێنی ناو دۆڵەکە.",
                    "ئاڕاستەی ڕاستەوخۆ بەرەو هەوارگە بەرزەکانی هەورامان."
                ),
                visitorTipsKu = "گونجاوە بۆ وەستانی کورت و گرتنی وێنەی پانۆرامای دۆڵەکە.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 7L
            ),
            AdminPlaceItem(
                id = "chawg_resort",
                nameKu = "سەیرانگای چاوگ",
                subtitleKu = "نزیكترین هاوینەهەوار و کانی فێنک لە ناوشاری هەڵەبجەوە",
                region = AdminRegion.MOUNTAINS_RESORTS,
                category = AdminCategory.MOUNTAIN_RESORT,
                bestSeasonKu = "بەهار و هاوین",
                distanceFromCenterKu = "٥ کم باشووری خۆرهەڵات",
                latitude = 35.1492,
                longitude = 45.9958,
                featured = true,
                published = true,
                descriptionKu = "سەیرانگای چاوگ لە بناری شاخی شنروێ هەڵکەوتووە و بە کانییە ساردەکەی، سێبەری چنارە بەرزەکان و نزیکییەکەی لە ناوشارەوە بووە بە خۆشەویستترین سەیرانگای خێزانانی هەڵەبجە لە ڕۆژانی پشوو و نەورۆزدا.",
                guideOverviewKu = "سەیرانگای چاوگ بە چەند خولەکێک لە ناوشارەوە دوورە و یەکسەر دەتباتە ناو سێبەر و هەوای فێنکی بناری شنروێ.",
                highlightsKu = listOf(
                    "ئاوی کانیی سارد و دارچنارە دێرینەکان.",
                    "شوێنی دانیشتنی خێزانی و کەپرەکان."
                ),
                visitorTipsKu = "باشترین شوێنە بۆ گەشتی ئێواران و پشووی خێزانی لەگەڵ چای سەر خەڵووز.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 8L
            ),
            AdminPlaceItem(
                id = "mount_shnroy",
                nameKu = "شاخی شنروێ",
                subtitleKu = "هێمای سەربەرزی هەڵەبجە و بەهەشتی شاخەوانان",
                region = AdminRegion.MOUNTAINS_RESORTS,
                category = AdminCategory.MOUNTAIN_RESORT,
                bestSeasonKu = "بەهار و پاییز (بۆ شاخەوانی)",
                distanceFromCenterKu = "٧ کم باشوور",
                latitude = 35.1342,
                longitude = 46.0125,
                featured = true,
                published = true,
                descriptionKu = "شاخی شنروێ (نزیکەی ٢٣٠٠ مەتر بەرز) وەک پاسەوانێکی مەزن بەسەر شاری هەڵەبجەدا دەڕوانێت. لە بەهاردا بە گوڵ و ڕێواس و گیای بەهاری دەڕازێتەوە و لە زستانیشدا بەرگی سپی بەفر دەپۆشێت.",
                guideOverviewKu = "لە هەر شوێنێکی هەڵەبجەوە ڕوو بکەیتە ئاسمان، شنروێ دەبینیت؛ سەرکەوتن بۆ لوتکەکانی وێنەیەکی لەبیرنەکراوی تەواوی شارەزوورت پێ دەبەخشێت.",
                highlightsKu = listOf(
                    "دیمەنی پانۆرامای تەواوی شاری هەڵەبجە و دەشتی شارەزوور.",
                    "گژوگیای بەهاری وەک ڕێواس، کەنگر و گوڵی کێوی."
                ),
                visitorTipsKu = "بۆ شاخەوانی، لەگەڵ ڕێبەر یان گرووپی شاخەوانی سەربکەوە و ئاوی پێویست هەڵبگرە.",
                bannerKey = AdminBannerOption.MONUMENT.key,
                sortOrder = 9L
            ),
            AdminPlaceItem(
                id = "mount_balambo",
                nameKu = "شاخی باڵامبۆ",
                subtitleKu = "لوتکەی سەرکەشی سەر ڕووباری سیروان و دەربەندیخان",
                region = AdminRegion.MOUNTAINS_RESORTS,
                category = AdminCategory.MOUNTAIN_RESORT,
                bestSeasonKu = "بەهار و پاییز",
                distanceFromCenterKu = "١٦ کم باشووری خۆرئاوا",
                latitude = 35.0980,
                longitude = 45.8850,
                featured = false,
                published = true,
                descriptionKu = "شاخی باڵامبۆ یەکێکە لە چیا بەناوبانگەکانی باشووری پارێزگای هەڵەبجە کە دیمەنێکی بێوێنەی بەسەر پێچاوپێچەکانی ڕووباری سیروان و دەریاچەی دەربەندیخاندا هەیە.",
                guideOverviewKu = "دیمەنی تێکەڵبوونی چیا و ئاو لە باڵامبۆوە یەکێکە لە جوانترین گۆشەکانی سروشتی پارێزگای هەڵەبجە.",
                highlightsKu = listOf(
                    "ڕوانگەی سروشتی بەسەر ڕووباری سیروان و دەشتی شارەزووردا.",
                    "سەیران و گەشتی شاخەوانان."
                ),
                visitorTipsKu = "کاتی خۆرئاوابوون دیمەنێکی سەرسوڕهێنەری هەیە بۆ وێنەگرتن.",
                bannerKey = AdminBannerOption.MONUMENT.key,
                sortOrder = 10L
            ),
            AdminPlaceItem(
                id = "khurmal_town",
                nameKu = "ناحیەی خورماڵ و گەرماوەکانی",
                subtitleKu = "شارۆچکەیەکی دێرینی هەزاران ساڵە و دەروازەی هەورامان",
                region = AdminRegion.AHMADAWA_ZALM,
                category = AdminCategory.HERITAGE_MONUMENT,
                bestSeasonKu = "بەهار و پاییز",
                distanceFromCenterKu = "١٤ کم باکوور",
                latitude = 35.2994,
                longitude = 45.9986,
                featured = false,
                published = true,
                descriptionKu = "خورماڵ شارۆچکەیەکی مێژوویی دێرینە و خاڵی بەیەکگەیشتنی دەشتی شارەزوور و چیاکانی هەورامانە. بە کانیاو و شوێنەوارە دێرینەکانی و خواردنە خۆماڵییەکانی ناسراوە.",
                guideOverviewKu = "لە خورماڵ هەموو شتێک بۆنی مێژوو و ڕەسەنایەتی لێدێت؛ وێستگەی یەکەمی هەموو گەشتیارێکە بەرەو زەڵم و ئەحمەدئاوا.",
                highlightsKu = listOf(
                    "منارە کۆنەکەی خورماڵ و گەڕەکە دێرینەکان.",
                    "کانی و سەرچاوە ئاوییەکان و باخە میوەکان."
                ),
                visitorTipsKu = "لە ڕێگای خورماڵەوە سەردانی منارەی مێژوویی و سەرچاوەی زەڵم پێکەوە بکە.",
                bannerKey = AdminBannerOption.BAZAAR.key,
                sortOrder = 11L
            ),
            AdminPlaceItem(
                id = "khurmal_minaret",
                nameKu = "منارەی مێژوویی خورماڵ",
                subtitleKu = "شوێنەوارە بەنرخەکەی خشتی سوور لە سنووری هەڵەبجە",
                region = AdminRegion.AHMADAWA_ZALM,
                category = AdminCategory.HERITAGE_MONUMENT,
                bestSeasonKu = "هەموو وەرزەکانی ساڵ",
                distanceFromCenterKu = "١٥ کم باکوور",
                latitude = 35.3012,
                longitude = 46.0045,
                featured = false,
                published = true,
                descriptionKu = "منارەی کۆنی خورماڵ بە خشتی سوور و نەخش و نیگاری سەردەمی کۆن دروست کراوە و یەکێکە لە گرنگترین شوێنەوارە مێژووییەکانی پارێزگای هەڵەبجە.",
                guideOverviewKu = "ئەم منارە دێرینە سەدان ساڵە وەک شایەتحاڵی شارستانیەتی ناوچەکە بە پێوە وەستاوە.",
                highlightsKu = listOf(
                    "تەلارسازیی خشتی سوور و نەخشە هندەسییە دێرینەکان.",
                    "نزیکە لە مزگەوتی کۆن و بازاڕی خورماڵ."
                ),
                visitorTipsKu = "بۆ حەزکردووانی مێژوو و وێنەگرتنی شوێنەواری زۆر سەرنجڕاکێشە.",
                bannerKey = AdminBannerOption.BAZAAR.key,
                sortOrder = 12L
            ),
            AdminPlaceItem(
                id = "halabja_monument",
                nameKu = "مۆنۆمێنتی هەڵەبجە و مۆزەخانەی ئاشتی",
                subtitleKu = "ناونیشانی نەمری و هێمای ئاشتی هەڵەبجەی شەهید",
                region = AdminRegion.CITY_HERITAGE,
                category = AdminCategory.HERITAGE_MONUMENT,
                bestSeasonKu = "هەموو وەرزەکانی ساڵ",
                distanceFromCenterKu = "٢ کم خۆرئاوای ناوشار",
                latitude = 35.1825,
                longitude = 45.9694,
                featured = true,
                published = true,
                descriptionKu = "مۆنۆمێنتی شەهیدانی هەڵەبجە لە ساڵی ٢٠٠٣ دروست کراوە و گرنگترین شوێنی مێژوویی و کولتووریی شارە. قوبە شێوە چەترەکەی، دیواری ناوی ٥٠٠٠ شەهید، مۆزەخانەی ئەرشیف و باخچە ئارامەکەی هەموو میوانێکی کوردستان و جیهان ڕادەکێشێت.",
                guideOverviewKu = "هەر کەسێک ڕوو لە هەڵەبجە بکات، یەکەم وێستگەی مۆنۆمێنتی هەڵەبجەیە؛ لێرە چیرۆکی خۆڕاگری و ئاشتیی گەلێک دەبینیت.",
                highlightsKu = listOf(
                    "هۆڵی ناوی شەهیدانی ١٦ی ئاداری ١٩٨٨ و تابلۆ ئەرشیفییەکان.",
                    "مۆزەخانەی کەلوپەلی مێژوویی و وێنە دۆکیومێنتارییەکان.",
                    "باخچەی ئاشتی و گڵکۆی سیمبولی."
                ),
                visitorTipsKu = "لە کاتی سەرداندا سەردانی هەموو بەشەکانی مۆزەخانەی ئاشتی بکە و گوێ لە گێڕانەوە مێژووییەکانی ڕێبەرانی مۆنۆمێنت بگرە.",
                bannerKey = AdminBannerOption.MONUMENT.key,
                sortOrder = 13L
            ),
            AdminPlaceItem(
                id = "martyrs_cemetery",
                nameKu = "گۆڕستانی شەهیدانی هەڵەبجە",
                subtitleKu = "مەزارگەی بەکۆمەڵی قوربانیانی کیمیاباران",
                region = AdminRegion.CITY_HERITAGE,
                category = AdminCategory.HERITAGE_MONUMENT,
                bestSeasonKu = "هەموو وەرزەکانی ساڵ",
                distanceFromCenterKu = "٢.٥ کم خۆرئاوای ناوشار",
                latitude = 35.1770,
                longitude = 45.9735,
                featured = false,
                published = true,
                descriptionKu = "مەزارگەی بەکۆمەڵی شەهیدانی کارەساتی ١٦ی ئادار کە لە نزیک مۆنۆمێنت هەڵکەوتووە و میوانانی ناوخۆیی و نێودەوڵەتی بۆ ڕێزگرتن سەردانی دەکەن.",
                guideOverviewKu = "لێرە بێدەنگییەکی پڕ لە ڕێز و وەفاداری هەیە؛ هەر گەشتیارێک بێتە هەڵەبجە لێرە فاتحایەک بۆ گیانی پاکان دەنێرێت.",
                highlightsKu = listOf(
                    "گۆڕی بەکۆمەڵی شەهیدان و باخچەی دەوروبەری.",
                    "سەردانیکردنی ساڵانە لە ١٦ی ئاداردا."
                ),
                visitorTipsKu = "شوێنێکی پیرۆزە و بە هێمنی و ڕێزەوە سەردانی دەکرێت.",
                bannerKey = AdminBannerOption.MONUMENT.key,
                sortOrder = 14L
            ),
            AdminPlaceItem(
                id = "omar_khawar_square",
                nameKu = "مەیدان و پەیکەری عومەری خاوەر",
                subtitleKu = "سیمبولی جیهانیی سۆزی باوکایەتی",
                region = AdminRegion.CITY_HERITAGE,
                category = AdminCategory.HERITAGE_MONUMENT,
                bestSeasonKu = "هەموو وەرزەکانی ساڵ",
                distanceFromCenterKu = "ناوەندی شار",
                latitude = 35.1778,
                longitude = 45.9830,
                featured = false,
                published = true,
                descriptionKu = "مەیدانی عومەری خاوەر لە دڵی شاری هەڵەبجەدایە و پەیکەرە مێژووییەکەی باوەشی مام عومەری خاوەر و کۆرپەکەی لەخۆدەگرێت کە بووەتە هێمایەکی جیهانی.",
                guideOverviewKu = "مەیدانی عومەری خاوەر خاڵی کۆبوونەوەی ناوشارە و هێمای سۆز و قوربانیدانی هەڵەبجەیە.",
                highlightsKu = listOf(
                    "پەیکەری ناوداری عومەری خاوەر.",
                    "نزیکە لە بازاڕ و پارکە سەرەکییەکانی شار."
                ),
                visitorTipsKu = "زۆر نزیکە لە بازاڕی قەیسەری و دەتوانیت بە پێ پیاسە بکەیت.",
                bannerKey = AdminBannerOption.MONUMENT.key,
                sortOrder = 15L
            ),
            AdminPlaceItem(
                id = "old_bazaar_qaysari",
                nameKu = "بازاڕی کۆن و قەیسەری هەڵەبجە",
                subtitleKu = "گەرموگوڕی بازاڕ، جلوبەرگی کوردی و چایخانە دێرینەکان",
                region = AdminRegion.CITY_HERITAGE,
                category = AdminCategory.HISTORIC_QUARTER,
                bestSeasonKu = "هەموو وەرزەکانی ساڵ",
                distanceFromCenterKu = "ناوەندی شار",
                latitude = 35.1785,
                longitude = 45.9868,
                featured = true,
                published = true,
                descriptionKu = "بازاڕە سەرەکی و مێژووییەکەی هەڵەبجە کە تێیدا دەتوانیت بەرهەمە خۆماڵییەکان وەک دۆشاوی هەنار، هەنگوینی هەورامان، گوێز، کڵاش، شاڵ و جلوبەرگی کوردی بکڕیت و لە چایخانە کۆنەکاندا پشوو بدەیت.",
                guideOverviewKu = "لە بازاڕی هەڵەبجەدا تەنها شتومەک ناکڕیت، بەڵکو گوێبیستی قسە خۆشەکان و ڕووی گەشی هەڵەبجەییەکان دەبیت!",
                highlightsKu = listOf(
                    "دووکانی بەرهەمە سروشتی و خۆماڵییەکانی هەڵەبجە و هەورامان.",
                    "چایخانە مێژووییەکان و چێشتخانەکانی خواردنی کوردەواری."
                ),
                visitorTipsKu = "باشترین شوێنە بۆ کڕینی دۆشاوی هەنار و هەنگوین و دیاریی گەشتەکەت.",
                bannerKey = AdminBannerOption.BAZAAR.key,
                sortOrder = 16L
            ),
            AdminPlaceItem(
                id = "pasha_mosque",
                nameKu = "مزگەوتی گەورە (مزگەوتی پاشا)",
                subtitleKu = "شوێنەواری دێرینی ئایینی و زانستی ناوشار",
                region = AdminRegion.CITY_HERITAGE,
                category = AdminCategory.MOSQUE_CULTURE,
                bestSeasonKu = "هەموو وەرزەکانی ساڵ",
                distanceFromCenterKu = "ناوەندی شار",
                latitude = 35.1795,
                longitude = 45.9882,
                featured = false,
                published = true,
                descriptionKu = "مزگەوتی گەورە یەکێکە لە کۆنترین مزگەوتەکانی شاری هەڵەبجە کە چەندین زانا و شاعیری ناسراوی کورد لە حوجرەکانیدا خوێندوویانە.",
                guideOverviewKu = "مزگەوتی پاشا یادەوەریی سەدەیەک لە فێرکردنی زانست و ئەدەب و کۆبوونەوەی خەڵکی هەڵەبجەیە.",
                highlightsKu = listOf(
                    "تەلارسازییە کلاسیک و حەوشە سەرنجڕاکێشەکەی.",
                    "مێژووی حوجرە و زانایانی هەڵەبجە."
                ),
                visitorTipsKu = "دەکەوێتە تەنیشت بازاڕی کۆن و دەتوانیت بە ئاسانی سەردانی بکەیت.",
                bannerKey = AdminBannerOption.BAZAAR.key,
                sortOrder = 17L
            ),
            AdminPlaceItem(
                id = "public_park",
                nameKu = "پارکی گشتیی هەڵەبجە و پارکی بامۆک",
                subtitleKu = "باخچە سەوزەکان و دیمەنی پانۆرامای سەر شار",
                region = AdminRegion.CITY_HERITAGE,
                category = AdminCategory.ORCHARD_NATURE,
                bestSeasonKu = "بەهار و ئێوارانی هاوین",
                distanceFromCenterKu = "ناوشار و باکووری شار",
                latitude = 35.1842,
                longitude = 45.9845,
                featured = false,
                published = true,
                descriptionKu = "پارکی گشتیی هەڵەبجە لە ناوشار و پارکی بەرزایی بامۆک لە باکووری شار دوو شوێنی سەوز و دڵگیرن بۆ پیاسەی ئێواران، خێزانان و بینینی دیمەنی تەواوی شار و شاخی شنروێ.",
                guideOverviewKu = "لە بەرزایی بامۆکەوە سەیری هەموو شاری هەڵەبجە بکە لە کاتی خۆرئاوابووندا؛ دیمەنێکی بێوێنەیە!",
                highlightsKu = listOf(
                    "سەوزایی و نافورە و یاریی منداڵان.",
                    "دیمەنی پانۆرامای تەواوی هەڵەبجە لە بامۆکەوە."
                ),
                visitorTipsKu = "ئێواران کاتی گونجاوە بۆ پیاسە و وێنەگرتن لە پارکی بامۆک.",
                bannerKey = AdminBannerOption.MONUMENT.key,
                sortOrder = 18L
            ),
            AdminPlaceItem(
                id = "adila_khanum_sera",
                nameKu = "گەڕەکی سەرا و میراتی عادیلە خانم",
                subtitleKu = "کۆڵانە کۆنەکان و مێژووی خاتوونی ئازای شارەزوور",
                region = AdminRegion.OLD_QUARTERS,
                category = AdminCategory.HISTORIC_QUARTER,
                bestSeasonKu = "بەهار و پاییز",
                distanceFromCenterKu = "ناوەندی کۆنی شار",
                latitude = 35.1765,
                longitude = 45.9905,
                featured = true,
                published = true,
                descriptionKu = "گەڕەکی سەرا کۆنترین ناوەندی کارگێڕی و نیشتەجێبوونی هەڵەبجەیە کە بە ناوی سەرای مێژوویی عادیلە خانم (١٨٥٩–١٩٢٤) دەناسرێتەوە؛ ئەو خانمە حەکیمەی بازاڕ و قەیسەری و باخچە و دادگای لە هەڵەبجەدا دروست کرد.",
                guideOverviewKu = "گەڕان لە کۆڵانەکانی گەڕەکی سەرادا تۆ دەگەڕێنێتەوە بۆ سەردەمی شکۆمەندیی عادیلە خانم و شاعیرانی وەک تاهیر بەگی جاف.",
                highlightsKu = listOf(
                    "کۆڵان و خانووە کۆنەکانی ناوەندی مێژوویی.",
                    "گێڕانەوەی مێژووی عادیلە خانم و ئاوەدانکردنەوەی هەڵەبجە."
                ),
                visitorTipsKu = "بە پێ پیاسە بە ناو سەرا و قەیسەری و مزگەوتی پاشادا بکە.",
                bannerKey = AdminBannerOption.BAZAAR.key,
                sortOrder = 19L
            ),
            AdminPlaceItem(
                id = "kani_ashqan",
                nameKu = "گەڕەکی کانی عاشقان و پیرمحەمەد",
                subtitleKu = "کانییە مێژووییەکە و بەرزاییەکانی خۆرهەڵاتی شار",
                region = AdminRegion.OLD_QUARTERS,
                category = AdminCategory.HISTORIC_QUARTER,
                bestSeasonKu = "بەهار و پاییز",
                distanceFromCenterKu = "١.٥ کم خۆرهەڵاتی ناوشار",
                latitude = 35.1748,
                longitude = 45.9945,
                featured = false,
                published = true,
                descriptionKu = "کانی عاشقان و پیرمحەمەد و کانی قوڵکە گەڕەکە هەرە ڕەسەن و خۆشەویستەکانی هەڵەبجەن کە بە ناوە شیعرییەکانیان و کانییە سەرچاوەییەکانیان و میوانداریی خەڵکەکەیان ناوبانگیان هەیە.",
                guideOverviewKu = "ئەم گەڕەکانە ڕۆحی ڕەسەنی هەڵەبجەیان تێدایە؛ کانی عاشقان وەک شیعرێکی نەمرە لە دڵی شاردا.",
                highlightsKu = listOf(
                    "کانی و سەرچاوە مێژووییەکانی گەڕەک.",
                    "دیمەنی جوانی دەشتی شارەزوور لە بەرزاییەکانی پیرمحەمەدەوە."
                ),
                visitorTipsKu = "بۆ بینینی تێکەڵەی ژیانی ڕەسەنی شار و سروشتی دامێنی چیا سەردانی بکە.",
                bannerKey = AdminBannerOption.BAZAAR.key,
                sortOrder = 20L
            ),
            AdminPlaceItem(
                id = "pomegranate_orchards",
                nameKu = "باخەکانی هەناری هەڵەبجە",
                subtitleKu = "بەهەشتی هەناری یاقووتی و فیستیڤاڵی پاییزی هەڵەبجە",
                region = AdminRegion.ORCHARDS_VILLAGES,
                category = AdminCategory.ORCHARD_NATURE,
                bestSeasonKu = "پاییز (ئۆکتۆبەر و نۆڤەمبەر)",
                distanceFromCenterKu = "٦ کم باشووری خۆرئاوا",
                latitude = 35.1460,
                longitude = 45.9510,
                featured = true,
                published = true,
                descriptionKu = "هەناری هەڵەبجە بەناوبانگترین هەناری کوردستان و عێراقە. باخە گەورەکانی هەنار لە دەوروبەری هەڵەبجە و عەنەب لە وەرزی پاییزدا پڕ دەبن لە هەناری سوور و گەشتیاران بۆ بەشداریکردن لە فیستیڤاڵی هەنار و کڕینی بەرهەمی تازە سەردانیان دەکەن.",
                guideOverviewKu = "کاتێک پاییز دێت، هەڵەبجە بە هەنارە یاقووتییەکانی هەموو کوردستان کۆدەکاتەوە؛ تامی هەناری هەڵەبجە هاوتای نییە!",
                highlightsKu = listOf(
                    "فیستیڤاڵی ساڵانەی هەنار و بەرهەمە خۆماڵییەکان لە پاییزدا.",
                    "تاقیکردنەوەی ئاوی هەناری تازە، ڕوبەهەنار و سرکەی خۆماڵی."
                ),
                visitorTipsKu = "لە کۆتایی مانگی ١٠ و سەرەتای مانگی ١١ باشترین کاتە بۆ سەردانی باخەکان و فیستیڤاڵ.",
                bannerKey = AdminBannerOption.BAZAAR.key,
                sortOrder = 21L
            ),
            AdminPlaceItem(
                id = "anab_ababili_villages",
                nameKu = "گوندەکانی عەنەب و عەبابەیلێ",
                subtitleKu = "باخە سەوزەکانی میوە و سروشتی دامێنی شاخ",
                region = AdminRegion.ORCHARDS_VILLAGES,
                category = AdminCategory.ORCHARD_NATURE,
                bestSeasonKu = "بەهار و پاییز",
                distanceFromCenterKu = "٦ بۆ ٩ کم",
                latitude = 35.1585,
                longitude = 46.0180,
                featured = false,
                published = true,
                descriptionKu = "عەنەب و عەبابەیلێ دوو گوندی دێرین و سەرنجڕاکێشی دەوروبەری هەڵەبجەن؛ بە باخەکانی هەنجیر، هەنار، ترێ و دیمەنی جوانی دامێنی چیاکان دەناسرێنەوە.",
                guideOverviewKu = "دەوروبەری هەڵەبجە پڕە لە گوندی ڕەنگین و خاوەن بەرهەم، کە هەر یەکەیان جوانییەکی تایبەت بە پارێزگاکە دەبەخشن.",
                highlightsKu = listOf(
                    "باخی هەنار و هەنجیر و بەرهەمی جوتیاران.",
                    "دیمەنی ئارام و دوور لە قەرەباڵغیی شار."
                ),
                visitorTipsKu = "لە وەرزی میوەدا سەردانیان بکە بۆ کڕینی هەنجیر و هەناری تازە ڕاستەوخۆ لە باخەکان.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 22L
            ),
            AdminPlaceItem(
                id = "sirwan_river",
                nameKu = "ڕووباری سیروان و یەکگرتنی زەڵم",
                subtitleKu = "گەشتیاری سەر ڕووبار و دیمەنی ئاو و دەشت",
                region = AdminRegion.SIRWAN_PLAIN,
                category = AdminCategory.WATERFALL_SPRING,
                bestSeasonKu = "بەهار و پاییز",
                distanceFromCenterKu = "١٦ کم باشووری خۆرئاوا",
                latitude = 35.1185,
                longitude = 45.8450,
                featured = true,
                published = true,
                descriptionKu = "ڕووباری گەورەی سیروان بە سنووری خۆرئاوا و باشووری پارێزگای هەڵەبجەدا تێدەپەڕێت و لە نزیک ناحیەی سیروان لەگەڵ چەمی زەڵمدا تێکەڵ دەبێت بەرەو دەریاچەی دەربەندیخان. کەنارەکانی شوێنێکی خۆشن بۆ گەشتی سروشتی و وێنەگرتن.",
                guideOverviewKu = "بڕوانە هێز و جوانی ڕووباری سیروان؛ بە تەنیشت دەشتە زێڕینەکەی هەڵەبجەدا دەڕوات و ژیان دەبەخشێتە ناوچەکە.",
                highlightsKu = listOf(
                    "خاڵی بەیەکگەیشتنی ئاوی زەڵم و سیروان.",
                    "دیمەنی فراوانی دەشتی شارەزوور و شاخی باڵامبۆ."
                ),
                visitorTipsKu = "بۆ سەلامەتی، لە کاتی وەرزی لافاو و زۆربوونی ئاوی بەهاردا لە کەنارە مەترسیدارەکان دووربکەوەرەوە.",
                bannerKey = AdminBannerOption.HAWRAMAN.key,
                sortOrder = 23L
            ),
            AdminPlaceItem(
                id = "sirwan_subdistrict",
                nameKu = "ناحیەی سیروان و دەشتی شارەزوور",
                subtitleKu = "سەبەتەی کشتوکاڵ و هەڵەبجەی کۆن",
                region = AdminRegion.SIRWAN_PLAIN,
                category = AdminCategory.ORCHARD_NATURE,
                bestSeasonKu = "بەهار (تەواوی دەشت سەوز دەبێت)",
                distanceFromCenterKu = "١٢ کم خۆرئاوا",
                latitude = 35.1630,
                longitude = 45.8615,
                featured = false,
                published = true,
                descriptionKu = "ناحیەی سیروان لە ناو دڵی دەشتی بەپیتی شارەزووردا هەڵکەوتووە و بە کێڵگە سەوزەکانی بەهار و گوڵەبەڕۆژەی هاوین و باخەکانی دەناسرێتەوە.",
                guideOverviewKu = "لە بەهاردا دەشتی سیروان و شارەزوور وەک فەرشێکی سەوز و گوڵاڵەسوورە دێتە بەرچاو.",
                highlightsKu = listOf(
                    "کێڵگەی بەرفراوانی گوڵەبەڕۆژە، گەنم و سەوزایی بەهار.",
                    "ڕێگای سەرەکی بەرەو ڕووباری سیروان."
                ),
                visitorTipsKu = "لە مانگی نیسان و ئایاردا دیمەنی گوڵزارەکانی دەشتەکە زۆر ناوازەیە.",
                bannerKey = AdminBannerOption.MONUMENT.key,
                sortOrder = 24L
            )
        )
    }
}
