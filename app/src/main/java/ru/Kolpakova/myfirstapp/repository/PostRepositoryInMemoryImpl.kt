package ru.Kolpakova.myfirstapp.repository
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import ru.Kolpakova.myfirstapp.dto.Post

class PostRepositoryInMemoryImpl : PostRepository {

    // Теперь это список, а не один пост
    private var posts = listOf(
        Post(
            id = 1,
            author = "Отель Версаль Элит",
            content = "Уважаемые гости, приглашаем вас ознакомиться с нашим новым отелем «Версаль Элит», открывшим двери для тех, кто стремится к высокому уровню комфорта и индивидуальному обслуживанию. Наш отель находится в центре города с удобным транспортным сообщением и близостью основных достопримечательностей. Будем рады видеть вас среди первых посетителей нашего нового проекта!",
            published = "17 марта в 11:30",
            likedByMe = true,
            likes = 999,
            shares = 25,
            views = 5700
        ),
        Post(
            id = 2,
            author = "Android Dev",
            content = "Вышел новый релиз Android Studio! Теперь с поддержкой Gemini AI и улучшенным композером.",
            published = "22 мая в 10:15",
            likedByMe = false,
            likes = 342,
            shares = 89,
            views = 2300
        ),
        Post(
            id = 3,
            author = "Kotlin Weekly",
            content = "Kotlin 2.0.0 released! Что нового в языке? Смотрим обновления компилятора и стандартной библиотеки.",
            published = "23 мая в 09:42",
            likedByMe = true,
            likes = 1250,
            shares = 420,
            views = 8900
        ),
        Post(
            id = 4,
            author = "Google I/O",
            content = "Анонсированы новые возможности для разработчиков: Compose UI, Wear OS 5, Android 15 Beta",
            published = "20 мая в 20:00",
            likedByMe = false,
            likes = 5678,
            shares = 1234,
            views = 45000
        )
    )

    private val _data = MutableLiveData(posts)

    override fun getAll(): LiveData<List<Post>> = _data

    override fun likeById(id: Long) {
        posts = posts.map { post ->
            if (post.id == id) {
                post.copy(
                    likedByMe = !post.likedByMe,
                    likes = if (post.likedByMe) post.likes - 1 else post.likes + 1
                )
            } else {
                post
            }
        }
        _data.value = posts
    }

    override fun shareById(id: Long) {
        posts = posts.map { post ->
            if (post.id == id) {
                post.copy(shares = post.shares + 1)
            } else {
                post
            }
        }
        _data.value = posts
    }

    override fun increaseViews(id: Long) {
        posts = posts.map { post ->
            if (post.id == id) {
                post.copy(views = post.views + 1)
            } else {
                post
            }
        }
        _data.value = posts
    }
}
