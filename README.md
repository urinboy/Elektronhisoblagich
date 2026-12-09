# Elektron hisoblagich

Elektr, gaz va suv hisoblagichi ko'rsatkichini kamera orqali o'qib, sarf va to'lovni hisoblaydigan, internetsiz ishlaydigan Android ilovasi.

**Fan:** Mobil ilovalar yaratish (mavzu №91)
**Muallif:** Tursunboyev O'rinboy, MM103-TAT-26 guruhi

## Imkoniyatlar

- Hisoblagich qo'shish va o'chirish (elektr, gaz, suv), uylar bo'yicha guruhlash va hisob raqamini yashirish/ko'rsatish
- Kamera ramkasi orqali ko'rsatkichni suratga olish va raqamni tanish (chiroq bilan)
- Tanilgan raqamni tasdiqlash yoki qo'lda kiritish; oldingisidan kichik qiymat saqlanmaydi
- Split-Flap mexanik tablo + qizil kasr ko'rinishidagi ko'rsatkich kartalari
- Bir yoki ikki bosqichli tarif bo'yicha sarf va to'lov hisobi
- Ko'rsatkichlar tarixi, suratlar va oylik sarf grafigi
- Sozlamalar bo'limi (til, tizim/yorug'/qorong'i mavzu, standart OCR usuli, hisob raqamini avtomatik yashirish, oflayn JSON zaxira/tiklash, surat keshini tozalash)
- Muallif va topshiriq ma'lumotlari bo'limi
- Uch til: o'zbek, qoraqalpoq, rus
- Yorug' va qorong'i rejim
- Birinchi ishga tushirishda til tanlash va zamonaviy tanishtiruv
- Raqam tanishning ikki usulini solishtiradigan tajriba rejimi

## Versiya

Joriy versiya: **1.3.0** (`versionCode = 4`). Batafsil o'zgarishlar tarixi uchun [CHANGELOG.md](CHANGELOG.md) fayliga qarang.

## Texnologiyalar

| Yo'nalish | Vosita |
| --- | --- |
| Til va interfeys | Java 11, XML, Material Components |
| Ma'lumotlar | Room (SQLite), SharedPreferences |
| Kamera | CameraX |
| Raqam tanish | ML Kit Text Recognition (model ilova ichida) |
| Testlar | JUnit 4 |
| Android | minSdk 24 (Android 7.0), targetSdk 37 |

TZ'da interfeys HTML (WebView) sifatida yozilgan; hozirgi ilovada ekranlar XML'da.

## Loyiha tuzilishi

```
app/src/main/java/uz/urinboydev/elektronhisoblagich/
├── data/    Room bazasi, repository, JSON zaxira, sozlamalar
├── model/   hisoblagich turlari va to'lov hisobi
├── ocr/     rasmni tayyorlash, ML Kit, raqam filtri, tajriba CSV
└── ui/      splash, onboarding, main (sozlamalar va muallif bilan), scanner, experiment, common
docs/        texnik topshiriq va HTML prototiplar
```

## Ishga tushirish

1. Loyihani Android Studio'da oching va Gradle sinxronlanishini kuting (Android SDK 37 kerak).
2. Telefon yoki emulyatorni tanlab **Run** bosing.

Buyruq qatoridan (Windows):

```
gradlew.bat testDebugUnitTest
gradlew.bat assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

Ilova faqat kamera ruxsatini so'raydi. Ruxsat berilmasa, ko'rsatkichni qo'lda kiritish mumkin.

Birinchi ishga tushirishda namuna hisoblagichlar yaratiladi. Tariflar ham namuna, ular haqiqiy narx emas.

## Tajriba rejimi (A/B)

Tadqiqot savoli: suratni oldindan tayyorlash tanish aniqligini qanchaga oshiradi?

- **A usul:** to'liq surat to'g'ridan-to'g'ri ML Kit'ga beriladi.
- **B usul:** surat ramka bo'yicha kesiladi, kontrasti oshiriladi va raqam qoidalari bilan saralanadi.

Rejim **Sozlamalar** (yuqori o'ng burchakdagi tishli g'ildirak) yoki **Skaner** bo'limidan ochiladi. Har bir surat ikkala usulda sinaladi. Haqiqiy qiymat, hisoblagich turi (mexanik yoki elektron) va yorug'lik qo'lda belgilanadi.

Reja: 2 tur × 2 yorug'lik × 10 = 40 ta surat.

O'lchanadi: to'liq o'qish aniqligi, raqam aniqligi, ishlov vaqti, qo'lda tuzatish ulushi. Natijalar CSV, suratlar ZIP ko'rinishida eksport qilinadi.

> Haqiqiy qiymatni hisoblagichda ko'ringanidek, boshidagi nollari bilan kiriting: to'liq moslik belgima-belgi tekshiriladi.

## Maxfiylik

Server va akkaunt yo'q. Ma'lumot va suratlar telefonda saqlanadi, tashqariga faqat foydalanuvchi o'zi eksport qilganda chiqadi.

## AI'dan foydalanish

Loyihani ishlab chiqishda AI yordamchilari (Gemini, Claude) ishlatilgan.
