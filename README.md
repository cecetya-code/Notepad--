# Notepad--

> *"Notepad++ itu plus-plus. Kami minus-minus, tapi fiturnya nggak minus."*
>
> *"Ketik saja. Tutup aplikasinya. Besok dibuka, ketikanmu masih di sana —
> karena ide bagus tidak seharusnya hilang gara-gara lupa menekan Simpan."*

![Editor Dark Mode](screenshots/editor-dark-mode.png)

![Mindmap Teks](screenshots/mindmap-teks-font.png)

![Preferences](screenshots/preferences.png)

Kebalikan Notepad++ 😄 Editor teks/kode Android gaya Notepad++ — original, bukan port Notepad++, tidak berafiliasi dengan Notepad++.
Dark Mode default, multi-tab, autosave sesi (tab + isi + kursor balik saat dibuka lagi),
syntax highlighting 13 bahasa, cari & ganti, Preferences ala Notepad++ PC,
mindmap teks (pohon ├── └── │), dan pilihan font monospace.

## Fitur

- Multi-tab mungil bisa digeser, ikon floppy merah/hijau penanda simpan
- Autosave sesi ala Notepad++: ketik, tutup, buka lagi, semua nongol lagi
- Menu bar File/Edit/Cari/Lihat/Bahasa/Pengaturan + toolbar klasik
- Preferences: Umum, Editor, Tab, Backup, Bahasa & Encoding, Tampilan
- Mindmap Teks: outline jadi pohon teks berwarna, edit dua arah ke sumber
- Font: JetBrains Mono, Fira Code, Source Code Pro, IBM Plex Mono,
  Roboto Mono, Space Mono, Ubuntu Mono (OFL, lihat FONT-LICENSES.txt)
- Tema Dark Mode / Light / Monokai, encoding UTF-8 & UTF-16

## Build

Butuh JDK + Android SDK (build-tools 36, platform android-36).
Sesuaikan path toolchain di `build.sh`, lalu jalankan `./build.sh`.

Package: `com.crismas.coconpad`, minSdk 24.

## Lisensi

Kode aplikasi: bebas dipakai untuk keperluan pribadi.
Font bundled: SIL Open Font License 1.1 (FONT-LICENSES.txt).
Notepad++ adalah merek dagang pemiliknya; proyek ini tidak berafiliasi.
