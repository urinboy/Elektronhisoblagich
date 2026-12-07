# TEXNIK TOPSHIRIQ (MVP)
## «Elektron hisoblagich» mobil ilovasi

---

## 1. Umumiy ma’lumotlar

| Parametr | Qiymat |
|---|---|
| Loyiha nomi | Elektron hisoblagich (Counter) |
| Ijrochi | Tursunboyev O‘rinboy, MM103-TAT-26 guruhi (91-raqam) |
| Fan | Java dasturlash tili va mobil ilovalar |
| Platforma | Android |
| Loyiha turi | Kichik loyiha, MVP (minimal ishlaydigan versiya) |

## 2. Loyihaning maqsadi

Foydalanuvchi istalgan narsani tez va qulay sanashi uchun oddiy Android ilova yaratish. Masalan, tasbeh, sport mashqlari, odamlar yoki mahsulotlar soni. Sanalgan natija ilova yopilganda ham yo‘qolmasligi kerak.

## 3. Foydalanuvchilar

Har qanday yoshdagi oddiy telefon foydalanuvchisi. Ro‘yxatdan o‘tish va internet talab qilinmaydi.

## 4. Funksional talablar (MVP)

| Kod | Nomi | Tavsif |
|---|---|---|
| FT-1 | Oshirish | «+» tugmasi bosilganda son 1 taga oshadi. |
| FT-2 | Kamaytirish | «−» tugmasi bosilganda son 1 taga kamayadi. Son 0 dan pastga tushmaydi. |
| FT-3 | Nolga qaytarish | «Reset» tugmasi bosilganda «Rostdan ham nolga qaytarilsinmi?» degan tasdiqlash oynasi chiqadi. «Ha» tanlansa, son 0 bo‘ladi. |
| FT-4 | Saqlash | Joriy son avtomatik saqlanadi. Ilova yopilib qayta ochilganda yoki telefon o‘chib yonganda oxirgi qiymat ko‘rsatiladi. |
| FT-5 | Maqsad (limit) | Foydalanuvchi maqsad sonini kiritadi (masalan, 33). Son unga yetganda telefon titraydi va «Maqsadga yetildi!» xabari (Toast) chiqadi. |
| FT-6 | Titrash | Har bir bosishda qisqa titrash bo‘ladi. Sozlamalarda uni yoqish yoki o‘chirish mumkin. |
| FT-7 | Ekran burilishi | Telefon gorizontal holatga burilganda son yo‘qolmaydi. |

## 5. Nofunksional talablar

- Ilova internetsiz to‘liq ishlaydi.
- Tugma bosilgandan keyin javob 100 ms dan oshmaydi.
- Interfeys o‘zbek tilida (lotin yozuvida) bo‘ladi.
- Raqam katta va aniq ko‘rinadi (kamida 72sp), tugmalar katta (kamida 64dp).
- Qo‘llab-quvvatlanadigan versiyalar: Android 7.0 (API 24) va undan yuqori.
- Ilova ishlayotganda to‘satdan yopilib qolmasligi (crash bo‘lmasligi) kerak.

## 6. Interfeys (ekranlar)

### 6.1. Asosiy ekran — `MainActivity`

- yuqorida ilova nomi va maqsad ko‘rsatkichi (masalan, «Maqsad: 33»);
- markazda joriy son (katta raqam);
- pastda **«−»**, **«+»** va **«Reset»** tugmalari;
- burchakda sozlamalarga o‘tish tugmasi (⚙).

### 6.2. Sozlamalar ekrani — `SettingsActivity`

- maqsad sonini kiritish maydoni (`EditText`, faqat raqam qabul qiladi);
- titrashni yoqish/o‘chirish uchun `Switch`;
- **«Saqlash»** tugmasi.

## 7. Texnologiyalar

| Yo‘nalish | Vosita |
|---|---|
| Ishlab chiqish muhiti | Android Studio |
| Dasturlash tili | Java |
| Maket | XML, ConstraintLayout |
| Ma’lumot saqlash | SharedPreferences |
| Qo‘shimcha | Vibrator, AlertDialog, Toast |

## 8. Saqlanadigan ma’lumotlar (SharedPreferences)

| Kalit | Turi | Tavsif |
|---|---|---|
| `count` | int | Joriy son |
| `goal` | int | Maqsad soni (0 bo‘lsa maqsad qo‘yilmagan) |
| `vibration` | boolean | Titrash yoqilgan yoki o‘chirilgan |

## 9. MVP ga kirmaydigan funksiyalar (keyingi versiyalar uchun)

- bir nechta nomlangan hisoblagich;
- sanash tarixi va statistika;
- +5 yoki +10 qadam bilan sanash;
- ovoz tugmalari bilan sanash;
- tungi rejim, vidjet.

## 10. Qabul qilish mezonlari

Loyiha quyidagi hollarda qabul qilinadi:

1. FT-1 dan FT-7 gacha bo‘lgan barcha talablar real telefonda yoki emulyatorda ishlaydi.
2. Ilova yopilib qayta ochilganda son saqlanib qolgan.
3. Maqsadga yetilganda titrash va xabar ishlaydi.
4. Ilova sinov paytida bir marta ham yopilib qolmagan.
5. APK fayl o‘rnatiladi va ishga tushadi.

## 11. Ish bosqichlari

| Bosqich | Ish mazmuni |
|---|---|
| 1 | Loyihani yaratish, asosiy ekran maketini tayyorlash |
| 2 | +, − va Reset tugmalari mantig‘i, sonni SharedPreferences orqali saqlash |
| 3 | Sozlamalar ekrani, maqsad va titrash funksiyalari |
| 4 | Sinovdan o‘tkazish, xatolarni tuzatish, APK tayyorlash va namoyishga tayyorlanish |

## 12. Topshiriladigan natijalar

- [ ] Android Studio loyihasining manba kodi
- [ ] O‘rnatiladigan APK fayl
- [ ] Qisqa tushuntirish xati (2–3 bet, ekran rasmlari bilan)
- [ ] Loyihani amalda namoyish etish
