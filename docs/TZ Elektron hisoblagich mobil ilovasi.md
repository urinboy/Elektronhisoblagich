# Texnik topshiriq: Elektron hisoblagich mobil ilovasi

@O'rinboy · MM103-TAT-26 · Dec 7, 2026

## 1. Umumiy ma'lumot

Ilova elektr, gaz va suv hisoblagichi ko'rsatkichini kamera orqali o'qiydi, sarf va to'lovni hisoblaydi. U internetsiz ishlaydigan Android ilovasi bo'ladi. Interfeys HTML'da yoziladi va brauzerda namoyish versiyasi ham ochiladi.

**Fan:** Mobil ilovalar yaratish (kichik loyiha, mavzu №91: Elektron hisoblagich mobil ilovasi).

### Muammo

Ko'rsatkich odatda qo'lda yozib boriladi: raqamda xato qilish oson, oylik sarfni solishtirish va to'lovni oldindan bilish qiyin.

### Maqsad

Ko'rsatkichni suratdan olib, sarf tarixi va to'lovni hisoblaydigan ilova yaratish hamda suratdan o'qish aniqligini tajribada baholash.

### Vazifalar

1. Matnni tanish texnologiyasini o'rganish.
2. Ma'lumotlar modeli va arxitekturani loyihalash.
3. Suratdan raqam o'qish modulini yaratish.
4. Tarif bo'yicha to'lov hisobi va tarixni amalga oshirish.
5. Aniqlik bo'yicha tajriba o'tkazish va natijalarni tahlil qilish.

## 2. Foydalanuvchilar va funksional talablar

Asosiy foydalanuvchi: uy egasi yoki ijarachi, jumladan bir nechta xonadon hisoblagichini yuritadigan kishi. Ro'yxatdan o'tish talab qilinmaydi.

| Kod | Talab |
| --- | --- |
| F1 | Hisoblagich qo'shish va o'chirish (turi, nomi, o'lchov birligi) |
| F2 | Kamera ramkasi orqali ko'rsatkichni suratga olish va raqamni tanish |
| F3 | Raqamni tasdiqlash yoki tuzatish, oldingi qiymatdan kichik bo'lsa ogohlantirish |
| F4 | Tarifni foydalanuvchi kiritishi (bir yoki ikki bosqichli), sarf va to'lovni hisoblash |
| F5 | Ko'rsatkichlar tarixi, surati bilan |
| F6 | Interfeys tilini tanlash: o'zbek, qoraqalpoq, rus |
| F7 | Birinchi ishga tushirishda splash, til tanlash va 3 ta tanishtiruv ekrani |
| F8 | Yorug' va qorong'i rejim |

**Vaqt qolsa:** oylik sarf grafigi va oy oxiri prognozi.

**Keyingi bosqich:** eslatma, PDF/CSV eksport, zaxira nusxa.

**Qamrovga kirmaydi:** onlayn to'lov, ta'minotchi tizimlari bilan integratsiya, server va akkauntlar, iOS.

## 3. Ekranlar va nofunksional talablar

Birinchi o'rnatishda splash, til tanlash va tanishtiruv ko'rsatiladi. Keyingi safar ilova splash'dan to'g'ri bosh sahifaga o'tadi.

| Ekran | Mazmuni |
| --- | --- |
| Splash | logotip va aylanuvchi raqamlar, 2–3 soniya |
| Til tanlash | o'zbek, qoraqalpoq, rus (faqat birinchi marta) |
| Tanishtiruv | suratga olish, to'lov, internetsiz ishlash; o'tkazib yuborish mumkin |
| Bosh sahifa | jami to'lov, hisoblagichlar, bu oy ko'rsatkich olingan yoki kutilayotgani |
| Skaner va tasdiqlash | kamera ramkasi, chiroq, tanilgan raqam, tuzatish yoki qo'lda kiritish |
| Tarix | ko'rsatkichlar, suratlar, sarf va to'lov |
| Tarif | narxlar va bosqich chegarasi |

Pastki menyu: Bosh sahifa, Skaner, Tarif. Til va rejim yuqori panelda almashtiriladi.

### Tasdiqlangan prototiplar

- [Asosiy ilova prototipi](https://claude.ai/artifact/2LgF1vKiLZRKty8PZzejRW)
- [Splash va tanishtiruv prototipi](https://claude.ai/artifact/HpFzK4vfxHD31GyFiwTCxr)

Prototiplarda kamera taqlid qilingan, narxlar namuna.

### Nofunksional talablar

- **Oflayn:** barcha funksiyalar internetsiz ishlaydi.
- **Maxfiylik:** surat va ma'lumotlar faqat telefonda saqlanadi.
- **Ruxsatlar:** faqat kamera, kerak bo'lgan paytda so'raladi. Rad etilsa, qo'lda kiritish ishlayveradi.
- **Tezlik:** suratdan natijagacha 3 soniyadan oshmasligi (maqsadli ko'rsatkich).
- **Moslik:** Android 7.0 (API 24) va undan yuqori.
- **Interfeys:** uch tilda, prototipdagi dizayn, katta va o'qiladigan raqamlar. Shriftlar APK ichida saqlanadi.

## 4. Arxitektura va texnologiyalar

Ilova gibrid tuzilishda: ekranlar HTML'da bo'lib, Android WebView ichida ishlaydi; kamera, raqam tanish, baza va hisob-kitob Java'da yoziladi. Ikki qism JavaScript ko'prigi orqali bog'lanadi.

&#91;embedded content: ko'rsatkich olish jarayoni · 7 bosqich\]

| Vazifa | Texnologiya |
| --- | --- |
| Interfeys | HTML, CSS, JavaScript, Android WebView |
| Ko'prik | JavascriptInterface (Java) |
| Ma'lumotlar qatlami | Repository, Room (SQLite) |
| Kamera | CameraX |
| Raqamni tanish | [ML Kit Text Recognition v2](https://developers.google.com/ml-kit/vision/text-recognition/v2/android), ilova ichiga joylangan model |
| Testlar | JUnit |

Brauzer versiyasida kamera taqlid qilinadi, ma'lumotlar brauzer xotirasida saqlanadi.

### Ma'lumotlar modeli

| Jadval | Asosiy maydonlar |
| --- | --- |
| Meter | id, turi, nomi, birligi |
| Reading | id, meterId, qiymat, sana, surat yo'li, tanilgan qiymat, sarf, to'lov summasi |
| Tariff | id, hisoblagich turi, 1-narx, bosqich chegarasi, 2-narx |

## 5. Ilmiy-tadqiqot qismi

Tadqiqot savoli: suratni oldindan tayyorlash hisoblagich ko'rsatkichini tanish aniqligini qanchaga oshiradi?

**Gipoteza:** ramka bo'yicha kesish, kontrastni oshirish va faqat raqamlarni saralash to'liq ko'rsatkichni to'g'ri o'qish ulushini oshiradi.

### Solishtiriladigan usullar

- **A:** to'liq surat to'g'ridan-to'g'ri ML Kit'ga beriladi.
- **B:** surat kesiladi va tayyorlanadi, natija raqam qoidalari bilan saralanadi.

### Tajriba tartibi

40 ta surat olinadi: 2 hisoblagich turi (mexanik, elektron) × 2 yorug'lik (yorug', xira) × 10 surat. Har bir surat ikkala usulda sinaladi, haqiqiy qiymat qo'lda yoziladi, natijalar jadvalga kiritiladi.

| Ko'rsatkich | Ma'nosi |
| --- | --- |
| To'liq o'qish aniqligi, % | barcha raqami to'g'ri chiqqan suratlar ulushi |
| Raqam aniqligi, % | to'g'ri tanilgan alohida raqamlar ulushi |
| Ishlov vaqti, ms | suratdan natijagacha o'rtacha vaqt |
| Qo'lda tuzatish ulushi, % | foydalanuvchi aralashuvi kerak bo'lgan holatlar |

## 6. Qabul qilish, bosqichlar va xavflar

Loyiha quyidagi shartlar bajarilganda tayyor hisoblanadi.

- [ ] F1–F8 real telefonda internetsiz ishlaydi
- [ ] To'lov hisob-kitobi JUnit testlaridan o'tadi
- [ ] Kamera ruxsati rad etilganda ilova yopilib qolmaydi
- [ ] 40 ta surat bo'yicha A va B usul natijalari jadvalda berilgan

### Bosqichlar (7–20-dekabr 2026)

| Sana | Ish | Natija |
| --- | --- | --- |
| 7–8-dekabr | TZ va prototiplar, domla tasdig'i | tasdiqlangan TZ |
| 9–10-dekabr | Android loyihasi, WebView, baza va ko'prik; hisoblagich suratlarini yig'ish boshlanadi | qo'lda kiritish telefonda ishlaydi |
| 11–13-dekabr | kamera va raqam tanish | skaner ishlaydi |
| 14–15-dekabr | to'lov hisobi, tarix, tillar, splash va tanishtiruv, testlar | to'liq ilova |
| 16–17-dekabr | 40 ta surat bo'yicha tajriba | o'lchov natijalari |
| 18-dekabr | hisobot va taqdimot | hujjatlar tayyor |
| 19-dekabr | tuzatish, himoya mashqi (zaxira kun) | yakuniy APK |
| 20-dekabr (yakshanba) | topshirish | himoya |

### Xavflar

| Xavf | Yechim |
| --- | --- |
| Mexanik yoki segmentli raqamlar yomon tanilishi mumkin | 11-dekabrda birinchi bo'lib real suratlarda sinash; qo'lda tuzatish doim mavjud, past aniqlik ham tajriba natijasi sifatida beriladi |
| Shisha yaltirashi va qorong'i joy | chiroq tugmasi, qayta suratga olish |
| Eski WebView'da dizaynning bir qismi boshqacha ko'rinishi mumkin | 9-dekabrdan real telefonda sinash, zaxira ranglar berish |
| Domla XML interfeys talab qilishi mumkin | 8-dekabrgacha aniqlash, shunda ekranlar XML'da yoziladi |
| Muddat qisqa | avval F1–F5, keyin F6–F8; qo'shimchalar faqat vaqt qolsa |

### Topshiriladigan natijalar

APK fayl, manba kodi, hisobot (arxitektura va tajriba natijalari) va taqdimot.

### AI bilan birga ishlash

- **AI yordamida:** kod karkasi, ekranlar, testlar, xatolarni topish, hisobot qoralamasi.
- **Talaba zimmasida:** qarorlar, kodni telefonda tekshirish va tushuntira olish, suratlarni yig'ish, tajriba o'tkazish.
- AI'dan foydalanilgani hisobotda qayd etiladi.

### Aniqlashtirish kerak

- Domla HTML (WebView) interfeys va Java qismidan iborat ilovani qabul qiladimi, yoki ekranlar XML'da bo'lishi shartmi?
