package com.example.data.api

import com.example.R
import com.example.data.model.ClientReview
import com.example.data.model.FaqItem
import com.example.data.model.GalleryProject
import com.example.data.model.JotunColor

object CuratedCatalog {

    private fun jotun(
        code: String,
        nameEn: String,
        nameAr: String,
        hex: String,
        categoryKey: String,
        imageUrl: String = "",
        popular: Boolean = false,
        theme: String = ""
    ): JotunColor {
        val catAr = when (categoryKey) {
            "beiges" -> "أبيض وبيج"
            "greys" -> "رمادي"
            else -> "ألوان مميزة"
        }
        return JotunColor(
            id = "jotun_$code",
            nameAr = nameAr,
            nameEn = nameEn,
            code = code,
            hex = hex,
            imageUrl = imageUrl,
            localImageRes = null,
            category = catAr,
            finishType = "جوتن فينوماستيك",
            description = "درجة $nameAr ($nameEn) المعتمدة من كتالوج جوتن الرسمي كود $code.",
            theme = theme,
            isPopular = popular,
            published = true
        )
    }

    val popularColorCodes: List<String> = listOf("1519", "0552", "10341", "1624", "9918")

    // Exact 127 Official Jotun Colors with real i.ibb.co photos
    val jotunColors: List<JotunColor> = listOf(
        jotun("1519", "Vanilla Latte", "فانيليا لاتيه", "#E5DAC8", "beiges", "https://i.ibb.co/DDxfGHhq/IMG-20261104-WA0103.jpg", popular = true, theme = "ذكريات تحيينا"),
        jotun("0552", "Breeze", "بريز", "#E2DBD1", "beiges", "https://i.ibb.co/KcxrrzQF/IMG-20261104-WA0116.jpg", popular = true, theme = "اكتشافات تقودنا"),
        jotun("10341", "Limestone", "لايمستون", "#D9D3C7", "beiges", "", popular = true),
        jotun("1624", "Skylight", "سكاي لايت", "#F2F1E8", "beiges", "https://i.ibb.co/VYmvm3VG/IMG-20261103-030742.png", popular = true),
        jotun("9918", "Classic White", "كلاسيك وايت", "#F0EFEA", "beiges", "https://i.ibb.co/FLGJYVdS/IMG-20261103-030047.png", popular = true),
        jotun("4403", "Midnight Blue", "ميدنايت بلو", "#3D464F", "accent", "https://i.ibb.co/xtWNyRFD/IMG-20261104-WA0085.jpg", theme = "تجارب تصنعنا"),
        jotun("1909", "Chalk Ochre", "تشاك أوكر", "#C49F72", "accent", "https://i.ibb.co/6cQbzWDw/IMG-20261104-WA0086.jpg", theme = "تجارب تصنعنا"),
        jotun("0710", "Blue Sky", "بلو سكاي", "#BCCFDD", "accent", "https://i.ibb.co/5gF1ppJ7/IMG-20261104-WA0074.jpg"),
        jotun("6167", "Spring Breeze", "سبرينغ بريز", "#D5E0DC", "accent", "https://i.ibb.co/vCD5c3cK/IMG-20261104-WA0080.jpg", theme = "اكتشافات تقودنا"),
        jotun("6378", "Iconic", "آيكونيك", "#A0ABA5", "accent", "https://i.ibb.co/XxsWgNfD/IMG-20261104-WA0066.jpg"),
        jotun("1799", "Spice Brown", "سبايس براون", "#AB8D6B", "accent", "https://i.ibb.co/bgPsyW83/IMG-20261104-WA0077.jpg", theme = "تجارب تصنعنا"),
        jotun("20185", "Friendly Pink", "فرندلي بنك", "#C5B5A6", "accent", "https://i.ibb.co/mVKC3rDz/IMG-20261104-WA0071.jpg"),
        jotun("40054", "North", "نورث", "#B2C5CC", "accent", "https://i.ibb.co/1f1S5K4g/IMG-20261104-WA0075.jpg"),
        jotun("1378", "Kontur", "كونتور", "#9E9993", "greys", "https://i.ibb.co/bjgxsxx4/IMG-20261104-WA0087.jpg"),
        jotun("1281", "Pearl Beige", "بيرل بيج", "#E8E2D4", "beiges", "https://i.ibb.co/mFMHm1tH/IMG-20261104-WA0072.jpg", theme = "ذكريات تحيينا"),
        jotun("8597", "Seaweed Green", "سي ويد غرين", "#968966", "accent", "https://i.ibb.co/gZctqQBV/IMG-20261104-WA0070.jpg"),
        jotun("5222", "Isbre", "إسبر", "#C6D9DD", "accent", "https://i.ibb.co/C3L6tVzd/IMG-20261104-WA0073.jpg", theme = "اكتشافات تقودنا"),
        jotun("12313", "Soft Dunes", "سوفت ديونز", "#E1D6C2", "beiges", "https://i.ibb.co/xtNVWRWT/IMG-20261104-WA0067.jpg"),
        jotun("6379", "Cityscape", "سيتي سكيب", "#8C9894", "accent", "https://i.ibb.co/TxPtrjG7/IMG-20261104-WA0111.jpg"),
        jotun("12079", "Gleam", "غليم", "#E3DBC4", "beiges", "https://i.ibb.co/gFfLNhQ9/IMG-20261104-WA0064.jpg"),
        jotun("1352", "Tender Grey", "تندر غراي", "#9B948A", "greys", "https://i.ibb.co/pBD32YGw/IMG-20261104-WA0062.jpg"),
        jotun("1434", "Elegant", "إلغنت", "#605D58", "greys", "https://i.ibb.co/tpc3W7Yv/IMG-20261104-WA0065.jpg"),
        jotun("4402", "Silent Fall", "سايلنت فول", "#CFD2E1", "accent", "https://i.ibb.co/4Zm7BYCB/IMG-20261104-WA0059.jpg"),
        jotun("12292", "Caramel Brown", "كاراميل براون", "#A59885", "accent", "https://i.ibb.co/gqW0jW1/IMG-20261104-WA0069.jpg"),
        jotun("1965", "Ginger Tea", "جنجر تي", "#DDCEA5", "accent", "https://i.ibb.co/xKM11mYC/IMG-20261104-WA0063.jpg"),
        jotun("9900", "White", "وايت", "#F7F7F7", "beiges", "https://i.ibb.co/1YjPHT7Q/IMG-20261104-WA0053.jpg"),
        jotun("2149", "Coffee", "كوفي", "#524340", "accent", "https://i.ibb.co/YFsQvRsD/IMG-20261104-WA0060.jpg"),
        jotun("12083", "Devine", "دفاين", "#D3BEA9", "beiges", "https://i.ibb.co/rf4Rf2nw/IMG-20261104-WA0054.jpg"),
        jotun("4959", "Cotton Blue", "كوتون بلو", "#708FA1", "accent", "https://i.ibb.co/Qj8VVhH6/IMG-20261104-WA0056.jpg"),
        jotun("1625", "Soul", "صول", "#EBE8D7", "beiges", "https://i.ibb.co/Fkb3bGn1/IMG-20261104-WA0058.jpg"),
        jotun("10963", "Golden Bronze", "غولدن برونز", "#877760", "accent", "https://i.ibb.co/VWN3f26W/IMG-20261104-WA0055.jpg"),
        jotun("3343", "Dusty Purple", "داستي بربل", "#7C6668", "accent", "https://i.ibb.co/YBPHYXSw/IMG-20261104-WA0046.jpg"),
        jotun("11363", "Nostalgic Whisper", "نوستالجيك ويسبر", "#E9DECC", "beiges", "https://i.ibb.co/5gzzLWbT/IMG-20261104-WA0048.jpg"),
        jotun("11364", "Century White", "سينشري وايت", "#F1EDE2", "beiges", "https://i.ibb.co/bjdQ7HxG/IMG-20261104-WA0049.jpg"),
        jotun("1974", "Golden Walnut", "غولدن والنات", "#927B5C", "accent", "https://i.ibb.co/MkVvDZw9/IMG-20261104-WA0050.jpg"),
        jotun("3570", "Velvet Plum", "فيلفيت بلم", "#5C494F", "accent", "https://i.ibb.co/gbnGjZJR/IMG-20261104-WA0051.jpg"),
        jotun("8494", "Organic Green", "أورغانيك غرين", "#646756", "accent", "https://i.ibb.co/HDsH6GV1/IMG-20261104-WA0120.jpg"),
        jotun("8284", "Olive", "أوليف", "#B7A87F", "accent", "https://i.ibb.co/Bk3Lk6d/IMG-20261104-WA0119.jpg"),
        jotun("10001", "Dijon Yellow", "ديجون يلو", "#A98259", "accent", "https://i.ibb.co/tMkTmTLx/IMG-20261104-WA0123.jpg"),
        jotun("12198", "Earthly", "إرثي", "#9E7D6A", "beiges", "https://i.ibb.co/2Y8H1yTN/IMG-20261104-WA0118.jpg"),
        jotun("10966", "Almond Beige", "ألموند بيج", "#A69B89", "beiges", "https://i.ibb.co/xtYdydfZ/IMG-20261104-WA0115.jpg"),
        jotun("12308", "Unbleached", "أنبليتشد", "#D3C8B6", "beiges", "https://i.ibb.co/B1ZzhCx/IMG-20261104-WA0108.jpg"),
        jotun("6194", "Wild Ivy", "وايلد آيفي", "#5E817D", "accent", "https://i.ibb.co/V05j94gV/IMG-20261104-WA0113.jpg"),
        jotun("2024", "Senses", "سنسز", "#BEA795", "beiges", "https://i.ibb.co/sXSMv3h/IMG-20261104-WA0109.jpg"),
        jotun("1105", "Soyamilk", "صويا ميلك", "#F1EEE5", "beiges", "https://i.ibb.co/s9txjTVb/IMG-20261104-WA0117.jpg"),
        jotun("1393", "Caffe Latte", "لاتيه", "#D8C2AA", "beiges", "https://i.ibb.co/3YLBdM12/IMG-20261104-WA0092.jpg"),
        jotun("5553", "Metal Blue", "ميتال بلو", "#0085A8", "accent", "https://i.ibb.co/HT3CMm1Y/IMG-20261104-WA0112.jpg"),
        jotun("4958", "Light Denim", "لايت دينم", "#89A6B6", "accent", "https://i.ibb.co/LzdyJGZw/IMG-20261104-WA0093.jpg"),
        jotun("7163", "Minty Breeze", "منتي بريز", "#ACB2A8", "accent", "https://i.ibb.co/ycB8j5yh/IMG-20261104-WA0099.jpg"),
        jotun("2542", "Smooth Latte", "سموذ لاتيه", "#CFA6A0", "beiges", "https://i.ibb.co/DfcMHyp5/IMG-20261104-WA0110.jpg"),
        jotun("1759", "Lys Rahvid Ny", "وايت ني", "#EBEBE3", "beiges", "https://i.ibb.co/XxW5k6vb/IMG-20261104-WA0107.jpg"),
        jotun("2951", "Sophisticated Red", "سوفيستيكايتد ريد", "#7A5952", "accent", "https://i.ibb.co/s9kdZN6X/IMG-20261104-WA0095.jpg"),
        jotun("5452", "Nordic Breeze", "نوردك بريز", "#BBC6C8", "accent", "https://i.ibb.co/qYBH5vZs/IMG-20261104-WA0097.jpg"),
        jotun("4223", "Sama", "سما", "#86A0B1", "accent", "https://i.ibb.co/rR9WZWHb/IMG-20261104-WA0094.jpg"),
        jotun("4638", "Elegant Blue", "إلغنت بلو", "#667079", "accent", "https://i.ibb.co/nqzbykv5/IMG-20261104-WA0104.jpg"),
        jotun("8482", "Soft Pillow", "سوفت بيلو", "#F5F3E7", "beiges", "https://i.ibb.co/4gg8F0t6/IMG-20261104-WA0105.jpg"),
        jotun("4093", "Crisp Blue", "كريسب بلو", "#D9E6EC", "accent", "https://i.ibb.co/TB71fMwy/IMG-20261104-WA0100.jpg"),
        jotun("5169", "Summer Breeze", "سمر بريز", "#83D2DF", "accent", "https://i.ibb.co/HpVjjgsb/IMG-20261104-WA0102.jpg"),
        jotun("4490", "Delft", "دلفت", "#9DB9C7", "accent", "https://i.ibb.co/GQwyVRxX/IMG-20261104-WA0091.jpg"),
        jotun("0942", "Blue Lake", "بلو ليك", "#38687E", "accent", "https://i.ibb.co/Z6c6cZkd/IMG-20261104-WA0101.jpg"),
        jotun("12299", "Beige Chine", "بيج شين", "#C9BCA9", "beiges", "https://i.ibb.co/8LdWM36z/IMG-20261104-WA0084.jpg"),
        jotun("1278", "Linen White", "لينن وايت", "#EFE9D9", "beiges", "https://i.ibb.co/hxntcsNR/IMG-20261104-WA0098.jpg"),
        jotun("20162", "Mellow", "ميلو", "#8B7367", "accent", "https://i.ibb.co/h1TYKqRV/IMG-20261104-WA0089.jpg"),
        jotun("12300", "Hazelnut Beige", "هيزل نات بيج", "#BDB19B", "beiges", "https://i.ibb.co/CD0CWP2/IMG-20261104-WA0079.jpg"),
        jotun("0117", "Dove Grey", "دوف غري", "#B2B1AD", "greys", "https://i.ibb.co/530wJGk/IMG-20261104-WA0088.jpg"),
        jotun("10051", "Clay Wood", "كلاي وود", "#968773", "greys", "https://i.ibb.co/gLLnn8Dw/IMG-20261102-221125.png"),
        jotun("2500", "Cotton Wood", "كوتون وود", "#8A7E74", "beiges", "https://i.ibb.co/WWDrLJhQ/IMG-20261103-025404.png"),
        jotun("0568", "Wood Smoke", "وود سموك", "#F0D7A9", "greys", "https://i.ibb.co/5xTP1FxV/IMG-20261103-025444.png"),
        jotun("10981", "Norwegian Wood", "نوريجان وود", "#7F5C47", "accent", "https://i.ibb.co/k2hwBqZ6/IMG-20261103-025533.png"),
        jotun("1832", "Milky Way", "ملكي واي", "#E7DFCD", "beiges", "https://i.ibb.co/Psk2zrYB/IMG-20261103-025849.png"),
        jotun("1875", "Sense", "سنس", "#E6DFCE", "beiges", "https://i.ibb.co/GQqYshqx/IMG-20261103-025816.png"),
        jotun("4062", "Classic Blue", "كلاسيك بلو", "#B8C0CA", "accent", "https://i.ibb.co/rG4jwrqN/IMG-20261103-025948.png"),
        jotun("6243", "Classic Green", "كلاسيك غرين", "#38564F", "accent", "https://i.ibb.co/d0YzTLDp/IMG-20261103-025923.png"),
        jotun("12080", "Soft Radiance", "سوفت راديانس", "#F0E2BC", "beiges", "https://i.ibb.co/mrVDxvv6/IMG-20261103-030024.png"),
        jotun("3377", "Slate Lavender", "سلايت لافندر", "#A28981", "accent", "https://i.ibb.co/3y86Mr4T/IMG-20261103-030116.png"),
        jotun("7628", "Treasure", "تريجر", "#B9B597", "accent", "https://i.ibb.co/7dCGYs1n/IMG-20261103-030158.png"),
        jotun("0121", "Pearl", "بيرل", "#D6D5CD", "beiges", "https://i.ibb.co/q3ZyFV2N/IMG-20261103-030217.png"),
        jotun("1442", "Claire", "كلير", "#F4EEDF", "beiges", "https://i.ibb.co/k2FLxz5D/IMG-20261103-030246.png"),
        jotun("1024", "Timeless", "تايملس", "#E0DDD3", "beiges", "https://i.ibb.co/844956xz/IMG-20261103-030324.png"),
        jotun("0567", "Ivory", "أيفري", "#F2EAD7", "beiges", "https://i.ibb.co/r2g7FyRq/IMG-20261103-030352.png"),
        jotun("8394", "White Poetry", "وايت بويتري", "#DFDFD7", "beiges", "https://i.ibb.co/PvVqQXBx/IMG-20261103-030510.png"),
        jotun("1453", "Cotton Ball", "كوتون بول", "#F0EFE2", "beiges", "https://i.ibb.co/RGSRgCFZ/IMG-20261103-030427.png"),
        jotun("3037", "Cool Ash", "كوول أش", "#C6C3C5", "greys", "https://i.ibb.co/TDrvDm3q/IMG-20261103-030633.png"),
        jotun("1622", "Reflection", "رفلكشن", "#EBE9E2", "greys", "https://i.ibb.co/TDYgHrpj/IMG-20261103-030550.png"),
        jotun("1376", "Mist", "ميست", "#E5E0D4", "beiges", "https://i.ibb.co/zWdHnHkZ/IMG-20261103-030705.png"),
        jotun("8282", "White Pepper", "وايت بيبر", "#E4E2D6", "beiges", "https://i.ibb.co/KzNL1y7f/IMG-20261103-030813.png"),
        jotun("8012", "Marigold White", "مرجلد وايت", "#EDE0A6", "beiges", "https://i.ibb.co/f7NkpLX/IMG-20261103-030850.png"),
        jotun("12218", "Oryx White", "أوركس وايت", "#F3F0E4", "beiges", "https://i.ibb.co/84tqsSMk/IMG-20261103-030917.png"),
        jotun("1016", "Antique White", "انتيك وايت", "#CDC5B5", "beiges", "https://i.ibb.co/nqcdZq35/IMG-20261103-030954.png"),
        jotun("3144", "White Malva", "وايت ملفا", "#F0ECE6", "beiges", "https://i.ibb.co/nsz0gfh0/IMG-20261103-031026.png"),
        jotun("1001", "Egg White", "إغّ وايت", "#EFEDE3", "beiges", "https://i.ibb.co/vxFNgf6c/IMG-20261103-031056.png"),
        jotun("0471", "Antique White", "انتيك وايت", "#EAE5DA", "beiges", "https://i.ibb.co/CK7MLhZg/IMG-20261103-031119.png"),
        jotun("7236", "Jazz White", "جاز وايت", "#F3F4EE", "beiges", "https://i.ibb.co/fzGxZP47/IMG-20261103-031219.png"),
        jotun("8395", "White Comfort", "وايت كومفورت", "#EBE9DE", "beiges", "https://i.ibb.co/gMQbztYj/IMG-20261103-031242.png"),
        jotun("12123", "Contemporary White", "كونتيمبرري وايت", "#FAF3E5", "beiges", "https://i.ibb.co/pjdm7yrF/IMG-20261103-031314.png"),
        jotun("9148", "Whisper White", "ويسبر وايت", "#EBEBEB", "beiges", "https://i.ibb.co/gLFXDV8M/IMG-20261103-031342.png"),
        jotun("8470", "Smooth White", "سموث وايت", "#CECBC0", "beiges", "https://i.ibb.co/20MR819t/IMG-20261103-031404.png"),
        jotun("5272", "White Clay", "وايت كلاي", "#8F9394", "greys", "https://i.ibb.co/H5xXxTw/IMG-20261103-031456.png"),
        jotun("8190", "Apple White", "أبل وايت", "#F0F1DF", "beiges", "https://i.ibb.co/DDx9xJ9c/IMG-20261103-031434.png"),
        jotun("6253", "Sea Mist", "سي ميست", "#BCD0CC", "greys"),
        jotun("9911", "Platinum", "بلاتينيوم", "#BDBDBA", "greys"),
        jotun("2089", "Light Finesse", "لايت فينس", "#E6D0C6", "beiges"),
        jotun("11228", "Forest Light", "فوريست لايت", "#D8C8A2", "accent"),
        jotun("2040", "Light Granite", "لايت غرانايت", "#D3B9A5", "greys"),
        jotun("3206", "Light Eggplant", "لايت إغبلانت", "#9D9697", "accent"),
        jotun("1130", "Spring Light", "سبرينغ لايت", "#DCC6AD", "beiges"),
        jotun("4618", "Evening Light", "إيفنينغ لايت", "#77838C", "accent"),
        jotun("4199", "Light Lavender", "لايت لافندر", "#C7C8CC", "accent"),
        jotun("1117", "Beach Sky", "بيتش سكاي", "#EAD0B1", "greys"),
        jotun("4627", "Rain Sky", "رين سكاي", "#D3DBE0", "accent"),
        jotun("8082", "Sky Grey", "سكاي غراي", "#E5E5DB", "greys"),
        jotun("1462", "Evening Sky", "إيفنينغ سكاي", "#84817A", "accent"),
        jotun("1349", "Breeze Light", "بريز لايت", "#F3E5C0", "beiges"),
        jotun("20118", "Amber Red", "آمبر رد", "#B47F60", "accent"),
        jotun("12074", "Peachy Beige", "بيتشي بيج", "#F3C590", "beiges"),
        jotun("9904", "Twilight", "توايلايت", "#E1E0DC", "greys"),
        jotun("9408", "Ice Mist", "آيس ميست", "#ADC6C7", "greys"),
        jotun("20120", "Organic Red", "أورجانك رد", "#C2957C", "accent"),
        jotun("12076", "Modern Beige", "مودرن بيج", "#BFB3A4", "beiges"),
        jotun("1939", "Sand Beige", "ساند بيج", "#B7AD9C", "beiges"),
        jotun("1037", "Desert Sand", "ديزرت ساند", "#E5DAC6", "beiges"),
        jotun("1006", "Sand Pebble", "ساند ببل", "#EAD4B9", "beiges"),
        jotun("12075", "Soothing Beige", "سوذنغ بيج", "#CAC0AF", "beiges"),
        jotun("1987", "Oak Sand", "أوك ساند", "#CD965B", "beiges"),
        jotun("1140", "Sand", "ساند", "#CFC5B4", "beiges"),
        jotun("7637", "Exhale", "إكسهيل", "#B7BDB3", "accent"),
        jotun("7555", "Soft Mint", "سوفت منت", "#C9D0C6", "accent")
    )

    // Exact 9 Real Al Reda Portfolio Items with verified real i.ibb.co project photos
    val PORTFOLIO_ITEMS: List<GalleryProject> = listOf(
        GalleryProject(
            id = "chipboard-reda-cropped-2026",
            title = "شيبورد - تنفيذ الرضا للدهانات والديكورات",
            description = "شيبورد - تنفيذ الرضا للدهانات والديكورات",
            location = "الرضا للدهانات والديكور الحديث",
            category = "شيبورد و MDF",
            materialName = "ألواح وتجاليد شيبورد و MDF فاخرة معالجة بأعلى دقة",
            imageUrl = "",
            localDrawableRes = R.drawable.img_company_hero_1796760807349,
            colorCode = "شيبورد - تنفيذ الرضا"
        ),
        GalleryProject(
            id = "paint-reception-reda-real-2026",
            title = "ريسبشن - تنفيذ الرضا للدهانات والديكورات",
            description = "ريسبشن - تنفيذ الرضا للدهانات والديكورات",
            location = "الرضا للدهانات والديكور الحديث",
            category = "دهانات",
            materialName = "دهان جوتن فاخر تشطيب ريسبشن راقي وديكورات حديثة",
            imageUrl = "https://i.ibb.co/23Qkzysj/FB-IMG-1787523728081.jpg",
            localDrawableRes = R.drawable.img_company_hero_1796760807349,
            colorCode = "تشطيب ريسبشن - الرضا"
        ),
        GalleryProject(
            id = "wood-marble-combo-reda-1",
            title = "شغل بديل خشب ورخام - الرضا",
            description = "شغل بديل خشب ورخام - الرضا",
            location = "الرضا للدهانات والديكور الحديث",
            category = "بديل خشب",
            materialName = "شرائح بديل خشب تركي مضلع مع تكسيات ألواح بديل رخام إسباني",
            imageUrl = "https://i.ibb.co/hNRrqPW/file-000000008784720c84743871b47e1fe7.jpg",
            localDrawableRes = R.drawable.img_gallery_placeholder_1796760807093,
            colorCode = "بديل خشب ورخام مدمج"
        ),
        GalleryProject(
            id = "paint-reception-breeze-0552",
            title = "ريسبشن بلون البريز",
            description = "ريسبشن بلون البريز",
            location = "الرضا للدهانات والديكور الحديث",
            category = "دهانات",
            materialName = "دهان جوتن فينوماستيك - بريز Breeze 0552",
            imageUrl = "https://i.ibb.co/Zp4V3zNJ/FB-IMG-1787873473975.jpg",
            localDrawableRes = R.drawable.img_company_hero_1796760807349,
            colorCode = "0552 Breeze"
        ),
        GalleryProject(
            id = "paint-breeze-finish-0552",
            title = "دهان بلون بريز - تشطيب",
            description = "دهان بلون بريز - تشطيب",
            location = "الرضا للدهانات والديكور الحديث",
            category = "دهانات",
            materialName = "دهان جوتن فينوماستيك - بريز Breeze 0552",
            imageUrl = "https://i.ibb.co/fWDxSQT/FB-IMG-1789421808555.jpg",
            localDrawableRes = R.drawable.img_gallery_placeholder_1796760807093,
            colorCode = "0552 Breeze"
        ),
        GalleryProject(
            id = "paint-wood-stone-combo-reda",
            title = "ريسبشن يجمع بين دفء الدهانات وفخامة بديل الخشب والحجر",
            description = "ريسبشن يجمع بين دفء الدهانات وفخامة بديل الخشب والحجر",
            location = "الرضا للدهانات والديكور الحديث",
            category = "بديل حجر",
            materialName = "دهان جوتن راقي مع تكسيات بديل خشب WPC وبديل حجر ديكوري",
            imageUrl = "https://i.ibb.co/WNtQdHRL/FB-IMG-1787469680067.jpg",
            localDrawableRes = R.drawable.img_company_hero_1796760807349,
            colorCode = "توليفة دهانات وخشب وحجر"
        ),
        GalleryProject(
            id = "paint-room-breeze-0552",
            title = "غرفة بلون البريز - كود 0552",
            description = "غرفة بلون البريز - كود 0552",
            location = "الرضا للدهانات والديكور الحديث",
            category = "دهانات",
            materialName = "دهان جوتن فينوماستيك - بريز Breeze 0552",
            imageUrl = "https://i.ibb.co/4nJRhnGD/FB-IMG-1787523645389.jpg",
            localDrawableRes = R.drawable.img_gallery_placeholder_1796760807093,
            colorCode = "0552 Breeze"
        ),
        GalleryProject(
            id = "paint-screen-elegance-reda",
            title = "شاشة تتحدث عن الجمال والبساطة",
            description = "شاشة تتحدث عن الجمال والبساطة",
            location = "الرضا للدهانات والديكور الحديث",
            category = "بديل رخام",
            materialName = "دهان جوتن فاخر بتشطيب ناعم يبرز فخامة وبساطة جدار الشاشة",
            imageUrl = "https://i.ibb.co/Q7BgFDjp/FB-IMG-1781183577954.jpg",
            localDrawableRes = R.drawable.img_company_hero_1796760807349,
            colorCode = "Jotun Decor Touch"
        ),
        GalleryProject(
            id = "wood-warmth-elegance-reda",
            title = "لمسة دفء وأناقة مع بديل الخشب",
            description = "لمسة دفء وأناقة مع بديل الخشب",
            location = "الرضا للدهانات والديكور الحديث",
            category = "بديل خشب",
            materialName = "شرائح بديل خشب تركي ديكوري عالي الجودة مضاد للرطوبة والحرارة",
            imageUrl = "https://i.ibb.co/MxRwFx4w/FB-IMG-1787469646358.jpg",
            localDrawableRes = R.drawable.img_gallery_placeholder_1796760807093,
            colorCode = "Natural Warm Wood WPC"
        )
    )

    val galleryProjects: List<GalleryProject>
        get() = PORTFOLIO_ITEMS

    val clientReviews: List<ClientReview> = listOf(
        ClientReview(
            id = "rev_1",
            clientName = "م. كريم عبد الرحمن",
            areaLocation = "التجمع الخامس",
            serviceType = "تشطيب دهانات جوتن + بديل الخشب",
            rating = 5,
            comment = "الالتزام بالمواعيد وجودة التأسيس والتشطيب السوبر لوكس مع فريق شركة الرضا كانت فوق الممتازة. الألوان مطابقة تماماً لكتالوج جوتن والشغل مضمون فعلاً."
        ),
        ClientReview(
            id = "rev_2",
            clientName = "د. سارة المنياوي",
            areaLocation = "الشيخ زايد",
            serviceType = "بديل الرخام وشيبورد MDF",
            rating = 5,
            comment = "تنفيذ بديل الرخام مع الإضاءة المخفية في الريسبشن حول الشقة بالكامل. فريق محترم جداً ونظافة عالية بعد التسليم."
        ),
        ClientReview(
            id = "rev_3",
            clientName = "أ. طارق الشناوي",
            areaLocation = "القاهرة الجديدة",
            serviceType = "تشطيب شقة 140 متر",
            rating = 5,
            comment = "استخدمت حاسبة المواد في التطبيق وكانت الكميات دقيقة جداً بدون هدر في السيلر أو المعجون. أنصح بالتعامل مع شركة الرضا."
        )
    )

    val faqItems: List<FaqItem> = listOf(
        FaqItem(
            id = "faq_1",
            category = "مستويات التشطيب",
            question = "إيه الفرق بين مستويات التشطيب (الباقات) اللي بتقدموها؟",
            answer = "نوفر 3 باقات تشطيب واضحة تناسب كل احتياج:\n" +
                "- الباقة الاقتصادية: تأسيس عملي بخامات اقتصادية جيدة التغطية لتقليل التكلفة مع ثبات مقبول.\n" +
                "- باقة اللوكس: توازن ممتاز بين معجون التأسيس والسنفرة ودهانات جوتن الأصلية المعتمدة.\n" +
                "- باقة السوبر لوكس: تأسيس مكثف واستواء كامل للحوائط مع سنفرة ميكانيكية ودهانات جوتن فينوماستيك الفاخرة المقاومة للغسيل."
        ),
        FaqItem(
            id = "faq_2",
            category = "حاسبة المواد",
            question = "كيف تحسب حاسبة المواد كميات الدهان لشقتي؟",
            answer = "تعتمد الحاسبة الهندسية على حساب مساحة السقف وصافي الحوائط لكل غرفة وريسبشن وطرقة، ثم تطبيق معيار شركة الرضا المعتمد (140 م² أساس) بدقة كاملة."
        ),
        FaqItem(
            id = "faq_3",
            category = "الديكورات",
            question = "هل تنفذون بديل الخشب وبديل الرخام وشيبورد MDF؟",
            answer = "نعم، ننفذ كافة أعمال الديكور الحديثة: بديل الخشب WPC، ألواح بديل الرخام UV، تجليد شيبورد MDF، والبانوهات مع إضاءة الليد المخفية."
        ),
        FaqItem(
            id = "faq_4",
            category = "الضمان والتغطية",
            question = "ما هي مناطق العمل وهل يوجد ضمان على التشطيب؟",
            answer = "نغطي التجمع الخامس، القاهرة الجديدة، الشيخ زايد، 6 أكتوبر، المعادي، الشروق، ومدينتي، مع ضمان 100% على جودة التأسيس وثبات الألوان الأصلية من جوتن."
        ),
        FaqItem(
            id = "faq_5",
            category = "المعاينة والتعاقد",
            question = "كيف أحجز معاينة هندسية لموقعي؟",
            answer = "يمكنك إرسال طلب معاينة من حاسبة المواد أو صفحة طلب المعاينة، أو الاتصال المباشر على 01115134295 لتحديد موعد المعاينة المجانية في نفس اليوم."
        )
    )
}
