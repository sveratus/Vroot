# Notes — aplicație Android simplă de notițe

Editor de note scris în Kotlin. Notele se salvează local pe telefon (SharedPreferences, JSON).

## Funcționalități

- Listă de notițe cu titlu, previzualizare și dată
- Adăugare notiță nouă (buton +)
- Editare notiță (tap pe notă)
- Ștergere (apasă lung pe notă)
- Salvare automată la ieșire din editor

## Structură

```
notes-app/
├── app/src/main/java/com/sveratus/notes/
│   ├── MainActivity.kt        # lista de notițe
│   ├── NoteEditorActivity.kt  # editorul
│   └── NoteStore.kt           # persistență (SharedPreferences + JSON)
└── app/src/main/res/          # layouts, strings, temă, icon
```

## Cum o compilezi

1. Instalează [Android Studio](https://developer.android.com/studio)
2. Clonează repo-ul și deschide folderul `notes-app/` în Android Studio (File → Open)
3. Așteaptă sincronizarea Gradle (descarcă automat dependențele)
4. Conectează un telefon (cu USB debugging activat) sau pornește un emulator
5. Run ▶ — se instalează și pornește aplicația

Pentru APK: Build → Build Bundle(s) / APK(s) → Build APK(s), apoi `Build` → `locate`.

## Cerințe

- Android Studio (bundle-ul include JDK 17)
- Gradle 8.7 / AGP 8.5.2 / Kotlin 1.9.24 (descărcate automat)
- Android 8.0+ (minSdk 26)
