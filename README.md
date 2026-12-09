# Elektron hisoblagich

Elektr, tabiiy gaz va ichimlik suvi hisoblagichlari ko‘rsatkichini kamera orqali o‘qib, sarf va to‘lovni hisoblaydigan, **100% internetsiz** ishlaydigan Android ilovasi.

[![Versiya](https://img.shields.io/badge/Versiya-1.4.0-01875f)](#versiya)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024–37)-3b48e0)](#texnologiyalar)
[![Oflayn](https://img.shields.io/badge/Rejim-100%25%20Oflayn-15803d)](#maxfiylik)

- **Ilova sahifasi va APK yuklab olish:** [urinboydev.uz/apps/elektron-hisoblagich](https://urinboydev.uz/apps/elektron-hisoblagich/)
- **O‘zgarishlar tarixi:** [CHANGELOG.md](CHANGELOG.md)
- **Texnik topshiriq (TZ):** [TZ Elektron hisoblagich mobil ilovasi.md](docs/TZ%20Elektron%20hisoblagich%20mobil%20ilovasi.md)

**Fan:** Mobil ilovalar yaratish (mavzu №91)  
**Muallif:** Tursunboyev O‘rinboy, MM103-TAT-26 guruhi

---

## Ilova ekranlari

| Bosh sahifa | Skaner (OCR) | Tarix va grafik | Tariflar | Sozlamalar |
| :---: | :---: | :---: | :---: | :---: |
| ![Bosh sahifa](docs/images/01-home.png) | ![Skaner](docs/images/03-scanner.png) | ![Tarix](docs/images/02-history.png) | ![Tariflar](docs/images/04-tariff.png) | ![Sozlamalar](docs/images/05-settings.png) |

---

## Imkoniyatlar

- **Hisoblagichlar boshqaruvi:** Elektr, gaz va suv hisoblagichlarini qo‘shish va o‘chirish, uylar bo‘yicha guruhlash (`Hammasi`, `Asosiy uy`, `Ijaradagi uy`) hamda hisob raqamini bir tegishda yashirish/ko‘rsatish.
- **Split-Flap ko‘rsatkich kartalari:** 3D mexanik barabanli tablo va skanerga mos qizil kasr katakchasi.
- **Kamera skaneri (CameraX + ML Kit):** Ramka orqali ko‘rsatkichni suratga olish (chiroq bilan) va raqamlarni internetsiz tanish; rad etilgan kamera ruxsatida ham qo‘lda kiritish to‘liq ishlaydi.
- **Tasdiqlash va himoya:** Tanilgan raqamni tasdiqlash yoki tuzatish; oldingi ko‘rsatkichdan kichik qiymat saqlanishining oldini olish.
- **Tarif va to‘lov hisobi:** Bir yoki ikki bosqichli tariflar asosida oylik sarf va to‘lov summasini avtomatik hisoblash.
- **Tarix va tahlil:** Ko‘rsatkichlar tarixi, saqlangan suratlar va oylik sarf grafigi.
- **Sozlamalar (`SettingsFragment`):** Til tanlash (`O‘zbek`, `Qaraqalpoq`, `Русский`), 3 bosqichli mavzu (`Tizim`, `Yorug‘`, `Qorong‘i`), standart OCR usuli (`Usul B` / `Usul A`), hisob raqamini avtomatik yashirish, oflayn JSON zaxira eksport/import hamda surat keshini tozalash.
- **Navigatsiya va tanishtiruv:** 5 bo‘limli suzuvchi pastki panel (*Asosiy · Tariflar · Skaner · Sozlamalar · Muallif*), planshetlar uchun yon panel va birinchi ishga tushirishdagi til tanlash hamda 4 slaydli tanishtiruv (`OnboardingActivity`).
- **Tajriba rejimi (A/B):** Raqam tanishning ikki usulini real suratlarda taqqoslash va natijalarni CSV/ZIP ko‘rinishida eksport qilish.

---

## Versiya

Joriy versiya: **1.4.0** (`versionCode = 5`). Batafsil o‘zgarishlar tarixi uchun [CHANGELOG.md](CHANGELOG.md) fayliga qarang.

---

## Texnologiyalar

| Yo‘nalish | Vosita |
| --- | --- |
| Til va interfeys | Java 11, XML, Material Components (Material 3) |
| Ma’lumotlar bazasi | Room (SQLite), SharedPreferences, JSON zaxira |
| Kamera | CameraX (`Preview`, `ImageCapture`, `UseCaseGroup`) |
| Raqam tanish | ML Kit Text Recognition v2 (model ilova ichida, oflayn) |
| Testlar | JUnit 4 |
| Android mosligi | `minSdk 24` (Android 7.0), `targetSdk 37` |

> TZ’da interfeys HTML (WebView) sifatida ko‘rsatilgan; yakuniy ilovada barcha ekranlar mahalliy Android XML va Material 3 komponentlarida ishlab chiqilgan.

---

## Loyiha tuzilishi

```text
app/src/main/java/uz/urinboydev/elektronhisoblagich/
├── data/        Room bazasi, repository, JSON zaxira, sozlamalar
├── model/       hisoblagich turlari va 1/2 bosqichli to‘lov hisobi
├── ocr/         rasmni tayyorlash, ML Kit, raqam filtri, tajriba CSV
└── ui/          splash, onboarding, main (sozlamalar va muallif bilan), scanner, experiment, common

docs/
├── index.html                                  Play Market uslubidagi landing sahifa (ichki TZ ko‘rish oynasi bilan)
├── elektron-hisoblagich.apk                    Tayyor o‘rnatiladigan APK (v1.4.0)
├── images/                                     Ilova ekran rasmlari (01–07)
├── TZ Elektron hisoblagich mobil ilovasi.md    Asosiy texnik topshiriq
├── Elektron hisoblagich prototipi.html         Brauzer uchun asosiy HTML prototip
└── Hisoblagich splash va onboarding.html       Splash va tanishtiruv prototipi
```

---

## Ishga tushirish

1. Loyihani Android Studio’da oching va Gradle sinxronlanishini kuting (Android SDK 37 kerak).
2. Telefon yoki emulyatorni tanlab **Run** tugmasini bosing.

Buyruq qatoridan (Windows):

```bat
gradlew.bat testDebugUnitTest
gradlew.bat assembleDebug
```

Tayyor APK fayl manzili: `app/build/outputs/apk/debug/app-debug.apk` (shuningdek `docs/elektron-hisoblagich.apk`).

> Ilova faqat kamera ruxsatini so‘raydi. Ruxsat berilmasa, ko‘rsatkichni qo‘lda kiritish mumkin. Birinchi ishga tushirishda namuna hisoblagichlar va namuna tariflar yaratiladi.

---

## Tajriba rejimi (A/B)

**Tadqiqot savoli:** Suratni oldindan tayyorlash hisoblagich ko‘rsatkichini tanish aniqligini qanchaga oshiradi?

- **A usul:** To‘liq surat to‘g‘ridan-to‘g‘ri ML Kit’ga beriladi.
- **B usul:** Surat ramka bo‘yicha kesiladi, kontrasti oshiriladi va raqam qoidalari bilan saralanadi.

Rejim pastki navigatsiyadagi **Sozlamalar** yoki **Skaner** bo‘limidan ochiladi. Har bir surat ikkala usulda sinaladi; haqiqiy qiymat, hisoblagich turi (mexanik/elektron) va yorug‘lik darajasi qo‘lda belgilanadi.

- **Tajriba rejasi:** 2 tur × 2 yorug‘lik × 10 = 40 ta surat.
- **O‘lchanadigan ko‘rsatkichlar:** to‘liq o‘qish aniqligi (%), raqam aniqligi (%), ishlov vaqti (ms) va qo‘lda tuzatish ulushi (%). Natijalar CSV, suratlar ZIP ko‘rinishida eksport qilinadi.

> Haqiqiy qiymatni hisoblagichda ko‘ringanidek, boshidagi nollari bilan kiriting — to‘liq moslik belgima-belgi tekshiriladi.

---

## Maxfiylik

Server va akkaunt yo‘q. Barcha ko‘rsatkichlar, suratlar va tarif sozlamalari faqat qurilmangizda saqlanadi; tashqariga faqat foydalanuvchi o‘zi JSON zaxira yoki tajriba CSV/ZIP eksport qilgandagina chiqadi.

## AI’dan foydalanish

Loyihani ishlab chiqish jarayonida AI yordamchilaridan (Gemini, Claude) kod karkasi, UI maketlar, testlar va hujjatlashtirishda foydalanilgan.
