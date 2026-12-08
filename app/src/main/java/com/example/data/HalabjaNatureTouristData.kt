package com.example.data

import com.example.R
import com.example.model.TouristCategory
import com.example.model.TouristPlace
import com.example.model.TouristRegion

object HalabjaNatureTouristData {
    val places: List<TouristPlace> = listOf(
        TouristPlace(
            id = "ahmad_awa_waterfall",
            nameKu = "تاڤگە و سەیرانگای ئەحمەدئاوا",
            subtitleKu = "بەناوبانگترین هاوینەهەوار و تاڤگەی هەڵەبجە و کوردستان",
            region = TouristRegion.AHMADAWA_ZALM,
            category = TouristCategory.WATERFALL_SPRING,
            bestSeasonKu = "بەهار و هاوین",
            distanceFromCenterKu = "٢٢ کم باکووری خۆرهەڵات",
            latitude = 35.3086,
            longitude = 46.0667,
            isFeatured = true,
            descriptionKu = "سەیرانگا و تاڤگەی ئەحمەدئاوا گەوهەری گەشتیاری پارێزگای هەڵەبجەیە. ئاوی تاڤگەکە لە دڵی چیای هەورامانەوە بە نێو تاشەبەردی سپی و درەختی گوێز و چناردا دەڕژێتە خوارەوە و کەشێکی فێنک و سەرنجڕاکێش لە گەرمترین ڕۆژەکانی هاویندا دەبەخشێت.",
            guideOverviewKu = "ئێرە سەیرانگای ئەحمەدئاوایە؛ کاتێک هاژەی تاڤگەکە و فێنکیی باخە گوێزەکان تێکەڵ دەبن، هەر گەشتیارێک لێرە هەست دەکات لە ناو دڵی بەهەشتی کوردستاندایە.",
            highlightsKu = listOf(
                "تاڤگە سەرەکییەکە و پلیکانەکانی سەرکەوتن بۆ سەر سەرچاوەکە.",
                "کەپری گەشتیاری و چێشتخانە خۆماڵییەکان بە تەنیشت ئاوەکەوە.",
                "بازاڕی گەشتیاری بەرهەمەکانی هەورامان (گوێز، هەنار، هەنجیر، سماق، کەلەپوور)."
            ),
            visitorTipsKu = "بەیانی زوو یان ڕۆژانی ئاسایی هەفتە سەردانی بکە بۆ ئارامی زیاتر؛ پێڵاوی گونجاو بۆ سەرکەوتنی پلیکانەکانی تاڤگەکە لەپێ بکە.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "zalm_spring",
            nameKu = "سەرچاوە و هاوینەهەواری زەڵم",
            subtitleKu = "ئاوە زوڵاڵ و ساردەکەی داوێنی هەورامان",
            region = TouristRegion.AHMADAWA_ZALM,
            category = TouristCategory.WATERFALL_SPRING,
            bestSeasonKu = "بەهار، هاوین و پاییز",
            distanceFromCenterKu = "١٨ کم باکوور",
            latitude = 35.3033,
            longitude = 46.0211,
            isFeatured = true,
            descriptionKu = "سەرچاوەی ئاوی زەڵم لە نزیک ناحیەی خورماڵ هەڵدەقوڵێت و بە یەکێک لە گەورەترین و پاکترین سەرچاوە ئاوییەکانی هەرێمی کوردستان دادەنرێت. دۆڵەکەی پڕە لە باخ و شوێنی حەوانەوەی گەشتیاری.",
            guideOverviewKu = "ئاوی زەڵم تەنها سەرچاوەیەکی سروشتی نییە، بەڵکو شادەماری ژیان و فێنکاییە بۆ هەموو ناوچەی خورماڵ و دەشتی شارەزوور.",
            highlightsKu = listOf(
                "کانی و ئەشکەوتی هەڵقوڵانی ئاوی سارد و زوڵاڵ.",
                "باخە چڕەکانی دەوروبەری چەمی زەڵم و سێبەری دارچنار.",
                "پێشوازیکردن لە گەشتیاران لە کاتی پشوو و گەرمادا."
            ),
            visitorTipsKu = "پێش چوون بۆ ئەحمەدئاوا دەتوانیت وێستگەیەکی پشوو لە زەڵم بگریت و چای خۆماڵی بخۆیتەوە.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "tawela_town",
            nameKu = "شارۆچکەی گەشتیاری تەوێڵە",
            subtitleKu = "شاری پێپلیکەیی و سەربانە جوانەکانی هەورامان",
            region = TouristRegion.HAWRAMAN,
            category = TouristCategory.MOUNTAIN_RESORT,
            bestSeasonKu = "بەهار، هاوین و سەرەتای پاییز",
            distanceFromCenterKu = "٣٦ کم باکووری خۆرهەڵات",
            latitude = 35.2067,
            longitude = 46.1856,
            isFeatured = true,
            descriptionKu = "تەوێڵە لە ناو دڵی چیاکانی هەوراماندا هەڵکەوتووە و بە تەلارسازییە بەردینە پێپلیکەییەکەی دەناسرێتەوە، کە سەربانی هەر ماڵێک حەوشەی ماڵی سەرەوەیە. بە کەشوهەوای فێنک و باخەکانی گوێز و توو و ئاوی ساردەوە یەکێکە لە ناوازەترین شوێنە گەشتیارییەکانی کوردستان.",
            guideOverviewKu = "لە تەوێڵەدا مرۆڤ سەرسام دەبێت بە داهێنانی خەڵکی هەورامان؛ خانووە بەردینەکان و دارگوێزە سەدان ساڵەکان تابلۆیەکی جیهانییان دروست کردووە.",
            highlightsKu = listOf(
                "تەلارسازیی پێپلیکەیی (بێ بەکارهێنانی چیمەنتۆ لە خانووە کۆنەکاندا).",
                "باخە بەرفراوانەکانی گوێز، توو، ترێ و هەڵوژە.",
                "بازاڕی کڵاشچێتی، شاڵی هەورامی و خواردنی ڕەسەنی وەک کلانە و دۆینە."
            ),
            visitorTipsKu = "کڵاشی دەستچنی تەوێڵە و گوێزی تازەی هەورامان وەک دیاری لەگەڵ خۆت بهێنەرەوە.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "biyara_town",
            nameKu = "ناحیەی بیارە و باخەکانی",
            subtitleKu = "ئاوێتەبوونی سروشتی هەورامان، گوێز و فەرهەنگ",
            region = TouristRegion.HAWRAMAN,
            category = TouristCategory.MOUNTAIN_RESORT,
            bestSeasonKu = "بەهار، هاوین و پاییز",
            distanceFromCenterKu = "٢٩ کم خۆرهەڵات",
            latitude = 35.2264,
            longitude = 46.1181,
            isFeatured = true,
            descriptionKu = "بیارە دڵی هەورامانە لە پارێزگای هەڵەبجە. شارۆچکەکە بە دۆڵە سەوزەکانی و کانیاوە زۆرەکانی و دارگوێز و توو و هەنجیرەوە، وێستگەیەکی سەرەکیی هەموو گەشتیارێکە کە ڕوو لە هەڵەبجە دەکات.",
            guideOverviewKu = "هەر کاتێک بە ڕێگای بیارەدا سەر دەکەویت، بۆنی گوێز و گەڵای تەڕ و دەنگی ئاو پێشوازیت لێ دەکەن؛ میواندۆستی خەڵکی بیارە لە هەموو جێیەک دەنگی داوەتەوە.",
            highlightsKu = listOf(
                "باخە چڕەکانی گوێز و هەنجیر و توو.",
                "سەیرانگاکانی سەر ڕێگای بیارە – تەوێڵە.",
                "پیشەی دەستی کڵاش و جلوبەرگی ڕەسەنی هەورامی."
            ),
            visitorTipsKu = "ڕێگای نێوان بیارە و تەوێڵە چەندین شوێنی وەستانی تێدایە بۆ وێنەگرتن و چاخواردنەوە.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "khanqah_biyara",
            nameKu = "خانەقای بیارە",
            subtitleKu = "مەڵبەندی دێرینی عیرفان، زانست و ئەدەبی کوردی",
            region = TouristRegion.HAWRAMAN,
            category = TouristCategory.MOSQUE_CULTURE,
            bestSeasonKu = "هەموو وەرزەکانی ساڵ",
            distanceFromCenterKu = "٣٠ کم خۆرهەڵات",
            latitude = 35.2252,
            longitude = 46.1205,
            descriptionKu = "خانەقای بیارە یەکێکە لە گرنگترین مەڵبەندە ئایینی و مەعنەوی و مێژووییەکانی کوردستان، کە لە سەدەی نۆزدەیەمدا بنیاد نراوە و خزمەتێکی گەورەی بە فەرهەنگ و دەستنووس و ئەدەبی کوردی کردووە.",
            guideOverviewKu = "سەردانیکردنی خانەقای بیارە گەشتێکە بۆ ناو ئارامی و مێژووی زانست و ئەدەبی کوردی لە هەورامان.",
            highlightsKu = listOf(
                "تەلارسازییە ڕەسەن و حەوشە ئارامەکەی خانەقا.",
                "مێژووی پەیوەندیی لەگەڵ شاعیر و زانایانی وەک مەولەوی و قانع."
            ),
            visitorTipsKu = "ڕێز لە ئارامی و تایبەتمەندیی ئەم مەڵبەندە ئایینییە بگرە و جلوبەرگی گونجاو بپۆشە.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "gulp_hanay_din",
            nameKu = "گوندەکانی گوڵپ و هانەی دن",
            subtitleKu = "دۆڵە ئارام و سروشتییەکانی هەورامان",
            region = TouristRegion.HAWRAMAN,
            category = TouristCategory.ORCHARD_NATURE,
            bestSeasonKu = "بەهار و پاییز",
            distanceFromCenterKu = "٢٤ کم خۆرهەڵات",
            latitude = 35.2110,
            longitude = 46.0820,
            descriptionKu = "دوو گوندی ڕەسەنی هەورامانن کە لە نێو تاشەبەردە سپییەکان و باخە سەوزەکانی هەنار و گوێز و هەنجیردا هەڵکەوتوون و شوێنێکی بێدەنگ و نایابن بۆ سروشتدۆستان و پیادەڕەوی.",
            guideOverviewKu = "بۆ ئەوانەی بەدوای بێدەنگی سروشت و دیمەنی ڕەسەنی گوندەکانی هەوراماندا دەگەڕێن، گوڵپ و هانەی دن باشترین بژاردەن.",
            highlightsKu = listOf(
                "دیمەنی تاشەبەرد و دارستانە سروشتییەکانی هەورامان.",
                "بەرهەمی خۆماڵیی وەک ڕوبەهەنار، هەنجیر، سماق و مێوژ."
            ),
            visitorTipsKu = "ڕێگاکان پیچاوپێچن؛ بە هێواشی شۆفێری بکە و چێژ لە دیمەنی دۆڵەکان وەربگرە.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "sargat_village",
            nameKu = "گوندی سەرگەت",
            subtitleKu = "گوندە فێنک و جوانەکەی بناری چیا",
            region = TouristRegion.HAWRAMAN,
            category = TouristCategory.ORCHARD_NATURE,
            bestSeasonKu = "بەهار و هاوین",
            distanceFromCenterKu = "٢١ کم باکووری خۆرهەڵات",
            latitude = 35.2572,
            longitude = 46.0778,
            descriptionKu = "سەرگەت گوندێکی دڵگیری داوێنی هەورامانە لە نێوان خورماڵ و بیارەدا، کە بە باخی میوە و ئاوی سازگار و هەوای فێنکی شاخاوییەکەی دەناسرێتەوە.",
            guideOverviewKu = "سەرگەت نموونەی جوانی و زیندوویی گوندەکانی پارێزگای هەڵەبجەیە کە هەموو وەرزێک جێگەی سەرنجی میوانانە.",
            highlightsKu = listOf(
                "کانی و ئاوی خاوێنی ناو دۆڵەکە.",
                "ئاڕاستەی ڕاستەوخۆ بەرەو هەوارگە بەرزەکانی هەورامان."
            ),
            visitorTipsKu = "گونجاوە بۆ وەستانی کورت و گرتنی وێنەی پانۆرامای دۆڵەکە.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "chawg_resort",
            nameKu = "سەیرانگای چاوگ",
            subtitleKu = "نزیكترین هاوینەهەوار و کانی فێنک لە ناوشاری هەڵەبجەوە",
            region = TouristRegion.MOUNTAINS_RESORTS,
            category = TouristCategory.MOUNTAIN_RESORT,
            bestSeasonKu = "بەهار و هاوین",
            distanceFromCenterKu = "٥ کم باشووری خۆرهەڵات",
            latitude = 35.1492,
            longitude = 45.9958,
            isFeatured = true,
            descriptionKu = "سەیرانگای چاوگ لە بناری شاخی شنروێ هەڵکەوتووە و بە کانییە ساردەکەی، سێبەری چنارە بەرزەکان و نزیکییەکەی لە ناوشارەوە بووە بە خۆشەویستترین سەیرانگای خێزانانی هەڵەبجە لە ڕۆژانی پشوو و نەورۆزدا.",
            guideOverviewKu = "سەیرانگای چاوگ بە چەند خولەکێک لە ناوشارەوە دوورە و یەکسەر دەتباتە ناو سێبەر و هەوای فێنکی بناری شنروێ.",
            highlightsKu = listOf(
                "ئاوی کانیی سارد و دارچنارە دێرینەکان.",
                "شوێنی دانیشتنی خێزانی و کەپرەکان."
            ),
            visitorTipsKu = "باشترین شوێنە بۆ گەشتی ئێواران و پشووی خێزانی لەگەڵ چای سەر خەڵووز.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "mount_shnroy",
            nameKu = "شاخی شنروێ",
            subtitleKu = "هێمای سەربەرزی هەڵەبجە و بەهەشتی شاخەوانان",
            region = TouristRegion.MOUNTAINS_RESORTS,
            category = TouristCategory.MOUNTAIN_RESORT,
            bestSeasonKu = "بەهار و پاییز (بۆ شاخەوانی)",
            distanceFromCenterKu = "٧ کم باشوور",
            latitude = 35.1342,
            longitude = 46.0125,
            isFeatured = true,
            descriptionKu = "شاخی شنروێ (نزیکەی ٢٣٠٠ مەتر بەرز) وەک پاسەوانێکی مەزن بەسەر شاری هەڵەبجەدا دەڕوانێت. لە بەهاردا بە گوڵ و ڕێواس و گیای بەهاری دەڕازێتەوە و لە زستانیشدا بەرگی سپی بەفر دەپۆشێت.",
            guideOverviewKu = "لە هەر شوێنێکی هەڵەبجەوە ڕوو بکەیتە ئاسمان، شنروێ دەبینیت؛ سەرکەوتن بۆ لوتکەکانی وێنەیەکی لەبیرنەکراوی تەواوی شارەزوورت پێ دەبەخشێت.",
            highlightsKu = listOf(
                "دیمەنی پانۆرامای تەواوی شاری هەڵەبجە و دەشتی شارەزوور.",
                "گژوگیای بەهاری وەک ڕێواس، کەنگر و گوڵی کێوی."
            ),
            visitorTipsKu = "بۆ شاخەوانی، لەگەڵ ڕێبەر یان گرووپی شاخەوانی سەربکەوە و ئاوی پێویست هەڵبگرە.",
            bannerRes = R.drawable.img_halabja_monument
        ),
        TouristPlace(
            id = "mount_balambo",
            nameKu = "شاخی باڵامبۆ",
            subtitleKu = "لوتکەی سەرکەشی سەر ڕووباری سیروان و دەربەندیخان",
            region = TouristRegion.MOUNTAINS_RESORTS,
            category = TouristCategory.MOUNTAIN_RESORT,
            bestSeasonKu = "بەهار و پاییز",
            distanceFromCenterKu = "١٦ کم باشووری خۆرئاوا",
            latitude = 35.0980,
            longitude = 45.8850,
            descriptionKu = "شاخی باڵامبۆ یەکێکە لە چیا بەناوبانگەکانی باشووری پارێزگای هەڵەبجە کە دیمەنێکی بێوێنەی بەسەر پێچاوپێچەکانی ڕووباری سیروان و دەریاچەی دەربەندیخاندا هەیە.",
            guideOverviewKu = "دیمەنی تێکەڵبوونی چیا و ئاو لە باڵامبۆوە یەکێکە لە جوانترین گۆشەکانی سروشتی پارێزگای هەڵەبجە.",
            highlightsKu = listOf(
                "ڕوانگەی سروشتی بەسەر ڕووباری سیروان و دەشتی شارەزووردا.",
                "سەیران و گەشتی شاخەوانان."
            ),
            visitorTipsKu = "کاتی خۆرئاوابوون دیمەنێکی سەرسوڕهێنەری هەیە بۆ وێنەگرتن.",
            bannerRes = R.drawable.img_halabja_monument
        ),
        TouristPlace(
            id = "khurmal_town",
            nameKu = "ناحیەی خورماڵ و گەرماوەکانی",
            subtitleKu = "شارۆچکەیەکی دێرینی هەزاران ساڵە و دەروازەی هەورامان",
            region = TouristRegion.AHMADAWA_ZALM,
            category = TouristCategory.HERITAGE_MONUMENT,
            bestSeasonKu = "بەهار و پاییز",
            distanceFromCenterKu = "١٤ کم باکوور",
            latitude = 35.2994,
            longitude = 45.9986,
            descriptionKu = "خورماڵ شارۆچکەیەکی مێژوویی دێرینە و خاڵی بەیەکگەیشتنی دەشتی شارەزوور و چیاکانی هەورامانە. بە کانیاو و شوێنەوارە دێرینەکانی و خواردنە خۆماڵییەکانی ناسراوە.",
            guideOverviewKu = "لە خورماڵ هەموو شتێک بۆنی مێژوو و ڕەسەنایەتی لێدێت؛ وێستگەی یەکەمی هەموو گەشتیارێکە بەرەو زەڵم و ئەحمەدئاوا.",
            highlightsKu = listOf(
                "منارە کۆنەکەی خورماڵ و گەڕەکە دێرینەکان.",
                "کانی و سەرچاوە ئاوییەکان و باخە میوەکان."
            ),
            visitorTipsKu = "لە ڕێگای خورماڵەوە سەردانی منارەی مێژوویی و سەرچاوەی زەڵم پێکەوە بکە.",
            bannerRes = R.drawable.img_halabja_bazaar
        ),
        TouristPlace(
            id = "khurmal_minaret",
            nameKu = "منارەی مێژوویی خورماڵ",
            subtitleKu = "شوێنەوارە بەنرخەکەی خشتی سوور لە سنووری هەڵەبجە",
            region = TouristRegion.AHMADAWA_ZALM,
            category = TouristCategory.HERITAGE_MONUMENT,
            bestSeasonKu = "هەموو وەرزەکانی ساڵ",
            distanceFromCenterKu = "١٥ کم باکوور",
            latitude = 35.3012,
            longitude = 46.0045,
            descriptionKu = "منارەی کۆنی خورماڵ بە خشتی سوور و نەخش و نیگاری سەردەمی کۆن دروست کراوە و یەکێکە لە گرنگترین شوێنەوارە مێژووییەکانی پارێزگای هەڵەبجە.",
            guideOverviewKu = "ئەم منارە دێرینە سەدان ساڵە وەک شایەتحاڵی شارستانیەتی ناوچەکە بە پێوە وەستاوە.",
            highlightsKu = listOf(
                "تەلارسازیی خشتی سوور و نەخشە هندەسییە دێرینەکان.",
                "نزیکە لە مزگەوتی کۆن و بازاڕی خورماڵ."
            ),
            visitorTipsKu = "بۆ حەزکردووانی مێژوو و وێنەگرتنی شوێنەواری زۆر سەرنجڕاکێشە.",
            bannerRes = R.drawable.img_halabja_bazaar
        )
    )
}
