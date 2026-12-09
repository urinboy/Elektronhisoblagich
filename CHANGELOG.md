# O'zgarishlar tarixi (Changelog)

Loyiha [Semantic Versioning (SemVer)](https://semver.org/) tamoyili asosida versiyalanadi.

## [1.4.0] — 2026-12-09 (`versionCode = 5`)

### Qo'shildi
- **Sozlamalar (`SettingsFragment`) bo'limi:** suzuvchi pastki navigatsiya paneli hamda planshet yon paneliga 5-bo'lim sifatida (`Asosiy · Tariflar · Skaner · Sozlamalar · Muallif` tartibida) qo'shildi; simmetrik `ic_nav_settings` / `ic_nav_settings_filled` ikonkasi chizildi.
- **Ko'rinish, skaner va ma'lumotlar boshqaruvi:** til tanlash, 3 bosqichli mavzu (`Tizim` / `Yorug'` / `Qorong'i`), sukut bo'yicha OCR usuli (`Usul B` / `Usul A`), hisob raqamlarini avtomatik yashirish tugmasi, oflayn JSON zaxira eksport/import (`MeterBackupHelper`), saqlangan ko'rsatkich suratlarini tozalash va tanishtiruvni (`OnboardingActivity`) qayta ko'rish qo'shildi.

### Yangilandi
- **Soddalashtirilgan yuqori panel (Top Bar):** `MainActivity` yuqori o'ng burchagidan bayroq (`btnLanguage`), mavzu (`btnTheme`) va sozlamalar (`btnSettings`) tugmalari olib tashlandi; ular `SettingsFragment` ichida jamlandi.
- **Faol bo'limda to'liq doira (`bottomNavBar`):** telefon pastki navigatsiya panelida tanlangan bo'lim matni yashirilib, `54dp × 54dp` o'lchamdagi to'liq aksent rangli doira ichida markazlashtirilgan oq ikonka ko'rinishiga o'tkazildi; panelning ikki cheti (`32dp` radius) faol doira bilan konsentrik (`5dp` teng chekinish) qilib moslandi, barcha yorliqlar bir tekis o'lchamga keltirildi va birinchi bo'lim **Asosiy** (`Tiykarǵı` / `Главная`) deb nomlandi.
- **Tarif ekrani tartibi:** `Tajriba rejimi (A/B)` va `Namuna ma'lumotni tiklash` amallari `TarifFragment` dan `SettingsFragment` ga ko'chirildi.

## [1.3.0] — 2026-12-09 (`versionCode = 4`)

### Qo'shildi
- **Muallif (`AuthorFragment`) bo'limi:** suzuvchi pastki navigatsiya paneli va planshet yon paneliga 4-bo'lim sifatida muallif profili, doiraviy portret, magistratura topshiriq ma'lumotlari, ilova haqida va texnologiyalar kartalari qo'shildi (`uz`, `kaa`, `ru`).
- **Dinamik versiya nishoni:** Muallif ekranidagi versiya nishoni endi tizim `PackageInfo` dan real `versionName` qiymatini o'qib ko'rsatadi.
- **Tugmalarga ikonkalar:** skaner, tarix, tarif va hisoblagich kartalaridagi barcha harakat tugmalariga vektor ikonkalar biriktirildi.

### Yangilandi
- **Split-Flap + Qizil kasr ko'rsatkichi (Variant 2):** `DrumCounterView` 3D mexanik tablo va skanerga mos qizil `,0` kasr katakchasi bilan yangilandi.
- **Zamonaviy tanishtiruv (Onboarding):** 3 qadamli tanishtiruv (`2027` emblema, mavzu almashtirgich, 4 ta animatsiyali slayd va tezkor boshlash ro'yxati) ilovaning yangi dizayniga moslab qayta ishlandi.
- **Guruhlangan harakat kartalari:** `TarifFragment` va `HistoryFragment` pastki tugmalari yagona zamonaviy harakat kartalariga birlashtirildi.
- **Bayroq tugmalari:** til tanlash bayroqlaridagi ortiqcha fon, ramka va burchak radiusi olib tashlandi.

## [1.2.0] — 2026-12-09 (`versionCode = 3`)

### Qo'shildi
- **Uylar bo'yicha guruhlash va hisob raqami:** Room DB v2 migratsiyasi bilan hisoblagichlarni uylar bo'yicha filtrlash (`Hammasi`, `Asosiy uy`, `Ijaradagi uy`) va hisob raqamini ko'rish/yashirish tugmasi qo'shildi.
- **Zamonaviy Bosh sahifa Hero kartasi:** gradient fon, kommunal xizmatlar ulushi chizig'i va bento statistika bloklari joriy etildi.
- **Concept 2 ikonkasi va Splash:** `2027` stilidagi adaptiv ilova ikonkasi, splash ekrani va oflayn PNG bayroqlar qo'shildi.
- **Maxsus Material Bottom Sheet modallar:** standart menyu va dialoglar `AppBottomSheet` modallariga almashtirildi.

### Yangilandi
- **Suzuvchi pastki navigatsiya:** tabletka (pill) ko'rinishidagi oq navigatsiya paneli va faol ikonka holatlari joriy qilindi.
- **Hisoblagich qo'shish va Tajriba ekrani:** tur tanlash kartalariga ikonkalar qo'shildi va tugma o'lchamlari tartibga solindi.

## [1.1.0] — 2026-12-07 (`versionCode = 2`)

### Qo'shildi
- **A/B Tajriba rejimi:** `A usul` (to'liq kadr ML Kit) va `B usul` (kesish + kontrast + raqam filtri) ni solishtirish, CSV/ZIP eksport va 21 ta JUnit birlik testi qo'shildi.
- **CameraX `UseCaseGroup` + `ViewPort`:** oldindan ko'rish (`Preview`) va suratga olish (`ImageCapture`) ramkalari moslashtirildi; gorizontal (landscape) skaner maketi qo'shildi.
- **Skaner yo'riqnomasi va fotosurat tozalash:** faqat butun qism raqamlarini ramkaga olish eslatmasi hamda o'chirilgan/tasdiqlanmagan suratlarni avtomatik tozalash qo'shildi.
- **Tasdiqlash dialogi va maxfiylik:** namuna ma'lumotlarni tiklashdan oldin tasdiqlash so'rovi qo'shildi; Android bulutli zaxiralash (backup) va qurilma ko'chirishdan chiqarildi.

## [1.0.0] — 2026-12-07 (`versionCode = 1`)

### Qo'shildi
- **Dastlabki MVP relizi:** `Elektron hisoblagich` Android loyihasi (`minSdk 24`, `targetSdk 37`, Java 11).
- Room SQLite bazasi, `TariffCalculator` (1 va 2 bosqichli tariflar), ML Kit offline OCR va raqam filtri.
- Splash, Onboarding, Bosh sahifa, Hisoblagich qo'shish, Tarix, Tarif, Skaner va Tasdiqlash ekranlari.
- 3 til (`uz`, `kaa`, `ru`) hamda yorug'/qorong'i mavzu qo'llab-quvvatlovi.
