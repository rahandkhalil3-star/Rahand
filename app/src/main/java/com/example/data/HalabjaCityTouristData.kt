package com.example.data

import com.example.R
import com.example.model.TouristCategory
import com.example.model.TouristPlace
import com.example.model.TouristRegion

object HalabjaCityTouristData {
    val places: List<TouristPlace> = listOf(
        TouristPlace(
            id = "halabja_monument",
            nameKu = "مۆنۆمێنتی هەڵەبجە و مۆزەخانەی ئاشتی",
            subtitleKu = "ناونیشانی نەمری و هێمای ئاشتی هەڵەبجەی شەهید",
            region = TouristRegion.CITY_HERITAGE,
            category = TouristCategory.HERITAGE_MONUMENT,
            bestSeasonKu = "هەموو وەرزەکانی ساڵ",
            distanceFromCenterKu = "٢ کم خۆرئاوای ناوشار",
            latitude = 35.1825,
            longitude = 45.9694,
            isFeatured = true,
            descriptionKu = "مۆنۆمێنتی شەهیدانی هەڵەبجە لە ساڵی ٢٠٠٣ دروست کراوە و گرنگترین شوێنی مێژوویی و کولتووریی شارە. قوبە شێوە چەترەکەی، دیواری ناوی ٥٠٠٠ شەهید، مۆزەخانەی ئەرشیف و باخچە ئارامەکەی هەموو میوانێکی کوردستان و جیهان ڕادەکێشێت.",
            guideOverviewKu = "هەر کەسێک ڕوو لە هەڵەبجە بکات، یەکەم وێستگەی مۆنۆمێنتی هەڵەبجەیە؛ لێرە چیرۆکی خۆڕاگری و ئاشتیی گەلێک دەبینیت.",
            highlightsKu = listOf(
                "هۆڵی ناوی شەهیدانی ١٦ی ئاداری ١٩٨٨ و تابلۆ ئەرشیفییەکان.",
                "مۆزەخانەی کەلوپەلی مێژوویی و وێنە دۆکیومێنتارییەکان.",
                "باخچەی ئاشتی و گڵکۆی سیمبولی."
            ),
            visitorTipsKu = "لە کاتی سەرداندا سەردانی هەموو بەشەکانی مۆزەخانەی ئاشتی بکە و گوێ لە گێڕانەوە مێژووییەکانی ڕێبەرانی مۆنۆمێنت بگرە.",
            bannerRes = R.drawable.img_halabja_monument
        ),
        TouristPlace(
            id = "martyrs_cemetery",
            nameKu = "گۆڕستانی شەهیدانی هەڵەبجە",
            subtitleKu = "مەزارگەی بەکۆمەڵی قوربانیانی کیمیاباران",
            region = TouristRegion.CITY_HERITAGE,
            category = TouristCategory.HERITAGE_MONUMENT,
            bestSeasonKu = "هەموو وەرزەکانی ساڵ",
            distanceFromCenterKu = "٢.٥ کم خۆرئاوای ناوشار",
            latitude = 35.1770,
            longitude = 45.9735,
            descriptionKu = "مەزارگەی بەکۆمەڵی شەهیدانی کارەساتی ١٦ی ئادار کە لە نزیک مۆنۆمێنت هەڵکەوتووە و میوانانی ناوخۆیی و نێودەوڵەتی بۆ ڕێزگرتن سەردانی دەکەن.",
            guideOverviewKu = "لێرە بێدەنگییەکی پڕ لە ڕێز و وەفاداری هەیە؛ هەر گەشتیارێک بێتە هەڵەبجە لێرە فاتحایەک بۆ گیانی پاکان دەنێرێت.",
            highlightsKu = listOf(
                "گۆڕی بەکۆمەڵی شەهیدان و باخچەی دەوروبەری.",
                "سەردانیکردنی ساڵانە لە ١٦ی ئاداردا."
            ),
            visitorTipsKu = "شوێنێکی پیرۆزە و بە هێمنی و ڕێزەوە سەردانی دەکرێت.",
            bannerRes = R.drawable.img_halabja_monument
        ),
        TouristPlace(
            id = "omar_khawar_square",
            nameKu = "مەیدان و پەیکەری عومەری خاوەر",
            subtitleKu = "سیمبولی جیهانیی سۆزی باوکایەتی",
            region = TouristRegion.CITY_HERITAGE,
            category = TouristCategory.HERITAGE_MONUMENT,
            bestSeasonKu = "هەموو وەرزەکانی ساڵ",
            distanceFromCenterKu = "ناوەندی شار",
            latitude = 35.1778,
            longitude = 45.9830,
            descriptionKu = "مەیدانی عومەری خاوەر لە دڵی شاری هەڵەبجەدایە و پەیکەرە مێژووییەکەی باوەشی مام عومەری خاوەر و کۆرپەکەی لەخۆدەگرێت کە بووەتە هێمایەکی جیهانی.",
            guideOverviewKu = "مەیدانی عومەری خاوەر خاڵی کۆبوونەوەی ناوشارە و هێمای سۆز و قوربانیدانی هەڵەبجەیە.",
            highlightsKu = listOf(
                "پەیکەری ناوداری عومەری خاوەر.",
                "نزیکە لە بازاڕ و پارکە سەرەکییەکانی شار."
            ),
            visitorTipsKu = "زۆر نزیکە لە بازاڕی قەیسەری و دەتوانیت بە پێ پیاسە بکەیت.",
            bannerRes = R.drawable.img_halabja_monument
        ),
        TouristPlace(
            id = "old_bazaar_qaysari",
            nameKu = "بازاڕی کۆن و قەیسەری هەڵەبجە",
            subtitleKu = "گەرموگوڕی بازاڕ، جلوبەرگی کوردی و چایخانە دێرینەکان",
            region = TouristRegion.CITY_HERITAGE,
            category = TouristCategory.HISTORIC_QUARTER,
            bestSeasonKu = "هەموو وەرزەکانی ساڵ",
            distanceFromCenterKu = "ناوەندی شار",
            latitude = 35.1785,
            longitude = 45.9868,
            isFeatured = true,
            descriptionKu = "بازاڕە سەرەکی و مێژووییەکەی هەڵەبجە کە تێیدا دەتوانیت بەرهەمە خۆماڵییەکان وەک دۆشاوی هەنار، هەنگوینی هەورامان، گوێز، کڵاش، شاڵ و جلوبەرگی کوردی بکڕیت و لە چایخانە کۆنەکاندا پشوو بدەیت.",
            guideOverviewKu = "لە بازاڕی هەڵەبجەدا تەنها شتومەک ناکڕیت، بەڵکو گوێبیستی قسە خۆشەکان و ڕووی گەشی هەڵەبجەییەکان دەبیت!",
            highlightsKu = listOf(
                "دووکانی بەرهەمە سروشتی و خۆماڵییەکانی هەڵەبجە و هەورامان.",
                "چایخانە مێژووییەکان و چێشتخانەکانی خواردنی کوردەواری."
            ),
            visitorTipsKu = "باشترین شوێنە بۆ کڕینی دۆشاوی هەنار و هەنگوین و دیاریی گەشتەکەت.",
            bannerRes = R.drawable.img_halabja_bazaar
        ),
        TouristPlace(
            id = "pasha_mosque",
            nameKu = "مزگەوتی گەورە (مزگەوتی پاشا)",
            subtitleKu = "شوێنەواری دێرینی ئایینی و زانستی ناوشار",
            region = TouristRegion.CITY_HERITAGE,
            category = TouristCategory.MOSQUE_CULTURE,
            bestSeasonKu = "هەموو وەرزەکانی ساڵ",
            distanceFromCenterKu = "ناوەندی شار",
            latitude = 35.1795,
            longitude = 45.9882,
            descriptionKu = "مزگەوتی گەورە یەکێکە لە کۆنترین مزگەوتەکانی شاری هەڵەبجە کە چەندین زانا و شاعیری ناسراوی کورد لە حوجرەکانیدا خوێندوویانە.",
            guideOverviewKu = "مزگەوتی پاشا یادەوەریی سەدەیەک لە فێرکردنی زانست و ئەدەب و کۆبوونەوەی خەڵکی هەڵەبجەیە.",
            highlightsKu = listOf(
                "تەلارسازییە کلاسیک و حەوشە سەرنجڕاکێشەکەی.",
                "مێژووی حوجرە و زانایانی هەڵەبجە."
            ),
            visitorTipsKu = "دەکەوێتە تەنیشت بازاڕی کۆن و دەتوانیت بە ئاسانی سەردانی بکەیت.",
            bannerRes = R.drawable.img_halabja_bazaar
        ),
        TouristPlace(
            id = "public_park",
            nameKu = "پارکی گشتیی هەڵەبجە و پارکی بامۆک",
            subtitleKu = "باخچە سەوزەکان و دیمەنی پانۆرامای سەر شار",
            region = TouristRegion.CITY_HERITAGE,
            category = TouristCategory.ORCHARD_NATURE,
            bestSeasonKu = "بەهار و ئێوارانی هاوین",
            distanceFromCenterKu = "ناوشار و باکووری شار",
            latitude = 35.1842,
            longitude = 45.9845,
            descriptionKu = "پارکی گشتیی هەڵەبجە لە ناوشار و پارکی بەرزایی بامۆک لە باکووری شار دوو شوێنی سەوز و دڵگیرن بۆ پیاسەی ئێواران، خێزانان و بینینی دیمەنی تەواوی شار و شاخی شنروێ.",
            guideOverviewKu = "لە بەرزایی بامۆکەوە سەیری هەموو شاری هەڵەبجە بکە لە کاتی خۆرئاوابووندا؛ دیمەنێکی بێوێنەیە!",
            highlightsKu = listOf(
                "سەوزایی و نافورە و یاریی منداڵان.",
                "دیمەنی پانۆرامای تەواوی هەڵەبجە لە بامۆکەوە."
            ),
            visitorTipsKu = "ئێواران کاتی گونجاوە بۆ پیاسە و وێنەگرتن لە پارکی بامۆک.",
            bannerRes = R.drawable.img_halabja_monument
        ),
        TouristPlace(
            id = "adila_khanum_sera",
            nameKu = "گەڕەکی سەرا و میراتی عادیلە خانم",
            subtitleKu = "کۆڵانە کۆنەکان و مێژووی خاتوونی ئازای شارەزوور",
            region = TouristRegion.OLD_QUARTERS,
            category = TouristCategory.HISTORIC_QUARTER,
            bestSeasonKu = "بەهار و پاییز",
            distanceFromCenterKu = "ناوەندی کۆنی شار",
            latitude = 35.1765,
            longitude = 45.9905,
            isFeatured = true,
            descriptionKu = "گەڕەکی سەرا کۆنترین ناوەندی کارگێڕی و نیشتەجێبوونی هەڵەبجەیە کە بە ناوی سەرای مێژوویی عادیلە خانم (١٨٥٩–١٩٢٤) دەناسرێتەوە؛ ئەو خانمە حەکیمەی بازاڕ و قەیسەری و باخچە و دادگای لە هەڵەبجەدا دروست کرد.",
            guideOverviewKu = "گەڕان لە کۆڵانەکانی گەڕەکی سەرادا تۆ دەگەڕێنێتەوە بۆ سەردەمی شکۆمەندیی عادیلە خانم و شاعیرانی وەک تاهیر بەگی جاف.",
            highlightsKu = listOf(
                "کۆڵان و خانووە کۆنەکانی ناوەندی مێژوویی.",
                "گێڕانەوەی مێژووی عادیلە خانم و ئاوەدانکردنەوەی هەڵەبجە."
            ),
            visitorTipsKu = "بە پێ پیاسە بە ناو سەرا و قەیسەری و مزگەوتی پاشادا بکە.",
            bannerRes = R.drawable.img_halabja_bazaar
        ),
        TouristPlace(
            id = "kani_ashqan",
            nameKu = "گەڕەکی کانی عاشقان و پیرمحەمەد",
            subtitleKu = "کانییە مێژووییەکە و بەرزاییەکانی خۆرهەڵاتی شار",
            region = TouristRegion.OLD_QUARTERS,
            category = TouristCategory.HISTORIC_QUARTER,
            bestSeasonKu = "بەهار و پاییز",
            distanceFromCenterKu = "١.٥ کم خۆرهەڵاتی ناوشار",
            latitude = 35.1748,
            longitude = 45.9945,
            descriptionKu = "کانی عاشقان و پیرمحەمەد و کانی قوڵکە گەڕەکە هەرە ڕەسەن و خۆشەویستەکانی هەڵەبجەن کە بە ناوە شیعرییەکانیان و کانییە سەرچاوەییەکانیان و میوانداریی خەڵکەکەیان ناوبانگیان هەیە.",
            guideOverviewKu = "ئەم گەڕەکانە ڕۆحی ڕەسەنی هەڵەبجەیان تێدایە؛ کانی عاشقان وەک شیعرێکی نەمرە لە دڵی شاردا.",
            highlightsKu = listOf(
                "کانی و سەرچاوە مێژووییەکانی گەڕەک.",
                "دیمەنی جوانی دەشتی شارەزوور لە بەرزاییەکانی پیرمحەمەدەوە."
            ),
            visitorTipsKu = "بۆ بینینی تێکەڵەی ژیانی ڕەسەنی شار و سروشتی دامێنی چیا سەردانی بکە.",
            bannerRes = R.drawable.img_halabja_bazaar
        ),
        TouristPlace(
            id = "pomegranate_orchards",
            nameKu = "باخەکانی هەناری هەڵەبجە",
            subtitleKu = "بەهەشتی هەناری یاقووتی و فیستیڤاڵی پاییزی هەڵەبجە",
            region = TouristRegion.ORCHARDS_VILLAGES,
            category = TouristCategory.ORCHARD_NATURE,
            bestSeasonKu = "پاییز (ئۆکتۆبەر و نۆڤەمبەر)",
            distanceFromCenterKu = "٦ کم باشووری خۆرئاوا",
            latitude = 35.1460,
            longitude = 45.9510,
            isFeatured = true,
            descriptionKu = "هەناری هەڵەبجە بەناوبانگترین هەناری کوردستان و عێراقە. باخە گەورەکانی هەنار لە دەوروبەری هەڵەبجە و عەنەب لە وەرزی پاییزدا پڕ دەبن لە هەناری سوور و گەشتیاران بۆ بەشداریکردن لە فیستیڤاڵی هەنار و کڕینی بەرهەمی تازە سەردانیان دەکەن.",
            guideOverviewKu = "کاتێک پاییز دێت، هەڵەبجە بە هەنارە یاقووتییەکانی هەموو کوردستان کۆدەکاتەوە؛ تامی هەناری هەڵەبجە هاوتای نییە!",
            highlightsKu = listOf(
                "فیستیڤاڵی ساڵانەی هەنار و بەرهەمە خۆماڵییەکان لە پاییزدا.",
                "تاقیکردنەوەی ئاوی هەناری تازە، ڕوبەهەنار و سرکەی خۆماڵی."
            ),
            visitorTipsKu = "لە کۆتایی مانگی ١٠ و سەرەتای مانگی ١١ باشترین کاتە بۆ سەردانی باخەکان و فیستیڤاڵ.",
            bannerRes = R.drawable.img_halabja_bazaar
        ),
        TouristPlace(
            id = "anab_ababili_villages",
            nameKu = "گوندەکانی عەنەب و عەبابەیلێ",
            subtitleKu = "باخە سەوزەکانی میوە و سروشتی دامێنی شاخ",
            region = TouristRegion.ORCHARDS_VILLAGES,
            category = TouristCategory.ORCHARD_NATURE,
            bestSeasonKu = "بەهار و پاییز",
            distanceFromCenterKu = "٦ بۆ ٩ کم",
            latitude = 35.1585,
            longitude = 46.0180,
            descriptionKu = "عەنەب و عەبابەیلێ دوو گوندی دێرین و سەرنجڕاکێشی دەوروبەری هەڵەبجەن؛ بە باخەکانی هەنجیر، هەنار، ترێ و دیمەنی جوانی دامێنی چیاکان دەناسرێنەوە.",
            guideOverviewKu = "دەوروبەری هەڵەبجە پڕە لە گوندی ڕەنگین و خاوەن بەرهەم، کە هەر یەکەیان جوانییەکی تایبەت بە پارێزگاکە دەبەخشن.",
            highlightsKu = listOf(
                "باخی هەنار و هەنجیر و بەرهەمی جوتیاران.",
                "دیمەنی ئارام و دوور لە قەرەباڵغیی شار."
            ),
            visitorTipsKu = "لە وەرزی میوەدا سەردانیان بکە بۆ کڕینی هەنجیر و هەناری تازە ڕاستەوخۆ لە باخەکان.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "sirwan_river",
            nameKu = "ڕووباری سیروان و یەکگرتنی زەڵم",
            subtitleKu = "گەشتیاری سەر ڕووبار و دیمەنی ئاو و دەشت",
            region = TouristRegion.SIRWAN_PLAIN,
            category = TouristCategory.WATERFALL_SPRING,
            bestSeasonKu = "بەهار و پاییز",
            distanceFromCenterKu = "١٦ کم باشووری خۆرئاوا",
            latitude = 35.1185,
            longitude = 45.8450,
            isFeatured = true,
            descriptionKu = "ڕووباری گەورەی سیروان بە سنووری خۆرئاوا و باشووری پارێزگای هەڵەبجەدا تێدەپەڕێت و لە نزیک ناحیەی سیروان لەگەڵ چەمی زەڵمدا تێکەڵ دەبێت بەرەو دەریاچەی دەربەندیخان. کەنارەکانی شوێنێکی خۆشن بۆ گەشتی سروشتی و وێنەگرتن.",
            guideOverviewKu = "بڕوانە هێز و جوانی ڕووباری سیروان؛ بە تەنیشت دەشتە زێڕینەکەی هەڵەبجەدا دەڕوات و ژیان دەبەخشێتە ناوچەکە.",
            highlightsKu = listOf(
                "خاڵی بەیەکگەیشتنی ئاوی زەڵم و سیروان.",
                "دیمەنی فراوانی دەشتی شارەزوور و شاخی باڵامبۆ."
            ),
            visitorTipsKu = "بۆ سەلامەتی، لە کاتی وەرزی لافاو و زۆربوونی ئاوی بەهاردا لە کەنارە مەترسیدارەکان دووربکەوەرەوە.",
            bannerRes = R.drawable.img_hawraman_ahmadawa
        ),
        TouristPlace(
            id = "sirwan_subdistrict",
            nameKu = "ناحیەی سیروان و دەشتی شارەزوور",
            subtitleKu = "سەبەتەی کشتوکاڵ و هەڵەبجەی کۆن",
            region = TouristRegion.SIRWAN_PLAIN,
            category = TouristCategory.ORCHARD_NATURE,
            bestSeasonKu = "بەهار (تەواوی دەشت سەوز دەبێت)",
            distanceFromCenterKu = "١٢ کم خۆرئاوا",
            latitude = 35.1630,
            longitude = 45.8615,
            descriptionKu = "ناحیەی سیروان لە ناو دڵی دەشتی بەپیتی شارەزووردا هەڵکەوتووە و بە کێڵگە سەوزەکانی بەهار و گوڵەبەڕۆژەی هاوین و باخەکانی دەناسرێتەوە.",
            guideOverviewKu = "لە بەهاردا دەشتی سیروان و شارەزوور وەک فەرشێکی سەوز و گوڵاڵەسوورە دێتە بەرچاو.",
            highlightsKu = listOf(
                "کێڵگەی بەرفراوانی گوڵەبەڕۆژە، گەنم و سەوزایی بەهار.",
                "ڕێگای سەرەکی بەرەو ڕووباری سیروان."
            ),
            visitorTipsKu = "لە مانگی نیسان و ئایاردا دیمەنی گوڵزارەکانی دەشتەکە زۆر ناوازەیە.",
            bannerRes = R.drawable.img_halabja_monument
        )
    )
}
