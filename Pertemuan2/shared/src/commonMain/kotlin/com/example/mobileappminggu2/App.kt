package com.example.mobileappminggu2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun App() {
    val viewModel = remember { NewsFeedViewModel() }
    val scope = rememberCoroutineScope()
    val categories = listOf("Semua", "Teknologi", "Olahraga", "Hiburan")
    var selectedCategory by remember { mutableStateOf("Semua") }
    var selectedDetail by remember { mutableStateOf<NewsDetail?>(null) }
    var loadingId by remember { mutableStateOf<Int?>(null) }

    val news by viewModel.filteredNews(selectedCategory).collectAsState(emptyList())
    val readCount by viewModel.readCount.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("News Feed Simulator") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Berita baru masuk setiap 2 detik", style = MaterialTheme.typography.bodyMedium)
            Text("Sudah dibaca: $readCount berita", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { category ->
                    FilterChip(category == selectedCategory, { selectedCategory = category }, label = { Text(category) })
                }
            }
            if (news.isEmpty()) {
                Text("Menunggu berita pertama...", modifier = Modifier.padding(top = 24.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(news, key = { it.id }) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.displayTitle, style = MaterialTheme.typography.titleMedium)
                                Text("${item.category} • ${item.author}", style = MaterialTheme.typography.labelMedium)
                                Text(item.summary)
                                Button(onClick = {
                                    viewModel.markAsRead(item.id)
                                    loadingId = item.id
                                    scope.launch {
                                        selectedDetail = viewModel.fetchDetailAsync(item)
                                        loadingId = null
                                    }
                                }) {
                                    if (loadingId == item.id) CircularProgressIndicator() else Text("Lihat detail")
                                }
                                selectedDetail?.takeIf { it.id == item.id }?.let { Text(it.text, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
            }
        }
    }
}
