package com.example.mobileappminggu2

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewsItem(val id: Int, val title: String, val category: String, val author: String, val summary: String) {
    val displayTitle: String get() = "[$category] $title"
}

data class NewsDetail(val id: Int, val text: String)

class NewsFeedRepository {
    private val stories = listOf(
        NewsItem(1, "Kotlin Flow mempermudah data real-time", "Teknologi", "Nadia", "Flow membantu UI menerima data secara reaktif."),
        NewsItem(2, "Tim lokal memenangkan pertandingan akhir", "Olahraga", "Raka", "Pertandingan berlangsung sengit hingga menit terakhir."),
        NewsItem(3, "Festival film independen dibuka minggu ini", "Hiburan", "Sinta", "Puluhan film pendek karya sineas muda akan diputar."),
        NewsItem(4, "Perangkat pintar baru fokus pada efisiensi energi", "Teknologi", "Bima", "Teknologi hemat energi menjadi perhatian utama tahun ini."),
        NewsItem(5, "Atlet muda memecahkan rekor nasional", "Olahraga", "Dewi", "Rekor baru tercipta setelah latihan intensif berbulan-bulan.")
    )

    fun newsStream(): Flow<NewsItem> = kotlinx.coroutines.flow.flow {
        var index = 0
        while (true) {
            delay(2_000)
            emit(stories[index % stories.size])
            index++
        }
    }
}

class NewsFeedViewModel(private val repository: NewsFeedRepository = NewsFeedRepository()) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val allNews = MutableStateFlow<List<NewsItem>>(emptyList())
    private val readIds = MutableStateFlow<Set<Int>>(emptySet())
    private val _readCount = MutableStateFlow(0)
    val readCount = _readCount.asStateFlow()

    init {
        scope.launch {
            repository.newsStream().catch { /* UI tetap hidup bila sumber data gagal */ }.collect { news ->
                allNews.update { (it + news).takeLast(20) }
            }
        }
    }

    fun filteredNews(category: String): Flow<List<NewsItem>> = allNews.map { items ->
        if (category == "Semua") items else items.filter { it.category == category }
    }

    fun markAsRead(id: Int) {
        readIds.update { ids -> ids + id }
        _readCount.value = readIds.value.size
    }

    suspend fun fetchDetailAsync(item: NewsItem): NewsDetail = coroutineScope {
        val parts = listOf(
            async(Dispatchers.Default) { delay(450); "${item.title}. " },
            async(Dispatchers.Default) { delay(350); "Ditulis oleh ${item.author}; detail diambil async." }
        ).awaitAll()
        NewsDetail(item.id, parts.joinToString(""))
    }
}
