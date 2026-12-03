# Tugas Pengembangan Aplikasi Mobile - Pertemuan 2 - News Feed Simulator

Nama: Firman Luthfiansyah  
NIM: 124140044  
Kelas: RA

## Deskripsi
News Feed Simulator menggunakan Kotlin Multiplatform, Compose Multiplatform, Coroutines, Flow, dan StateFlow.

Fitur utama:

- `Flow` menghasilkan berita baru setiap 2 detik.
- Filter berita berdasarkan kategori menggunakan operator `map` dan `filter`.
- Transformasi data ke judul tampilan menggunakan property `displayTitle`.
- `StateFlow` menyimpan jumlah berita yang sudah dibaca.
- `async/await` mengambil dua bagian detail berita secara paralel.
- `catch` menangani kegagalan sumber berita agar UI tidak berhenti.
