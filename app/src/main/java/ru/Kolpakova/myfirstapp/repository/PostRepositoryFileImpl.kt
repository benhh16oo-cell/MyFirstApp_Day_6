package ru.Kolpakova.myfirstapp.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ru.Kolpakova.myfirstapp.dto.Post
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostRepositoryFileImpl(
    private val context: Context
) : PostRepository {

    private val gson = Gson()
    private val filename = "posts.json"

    // Тип для десериализации списка постов
    private val type = object : TypeToken<List<Post>>() {}.type

    // Счетчик для генерации ID
    private var nextId = 1L

    // Текущий пользователь
    private val currentUserId = 1L
    private val currentUserName = "Я"

    // Данные в памяти
    private var posts = emptyList<Post>()
    private val _data = MutableLiveData(posts)

    init {
        // При создании репозитория пытаемся загрузить данные из файла
        loadData()
    }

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
        saveData()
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
        saveData()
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
        saveData()
    }

    override fun save(post: Post) {
        posts = if (post.id == 0L) {
            // Создание нового поста
            val newPost = post.copy(
                id = generateNextId(),
                author = currentUserName,
                authorId = currentUserId,
                published = formatDate(Date()),
                likedByMe = false,
                likes = 0,
                shares = 0,
                views = 0
            )
            listOf(newPost) + posts
        } else {
            // Обновление существующего поста
            posts.map { existingPost ->
                if (existingPost.id == post.id) {
                    existingPost.copy(content = post.content)
                } else {
                    existingPost
                }
            }
        }
        _data.value = posts
        saveData()
    }

    override fun removeById(id: Long) {
        posts = posts.filter { it.id != id }
        _data.value = posts
        saveData()
    }

    private fun loadData() {
        val file = getPostsFile()
        if (!file.exists()) {
            // Если файла нет, создаем начальные данные
            createInitialData()
            saveData()
            return
        }

        try {
            context.openFileInput(filename).bufferedReader().use { reader ->
                val loadedPosts: List<Post> = gson.fromJson(reader, type)
                if (loadedPosts.isNotEmpty()) {
                    posts = loadedPosts
                    // Вычисляем следующий ID на основе максимального существующего
                    nextId = (posts.maxOfOrNull { it.id } ?: 0) + 1
                    _data.value = posts
                } else {
                    createInitialData()
                    saveData()
                }
            }
        } catch (e: Exception) {
            // В случае ошибки создаем начальные данные
            e.printStackTrace()
            createInitialData()
            saveData()
        }
    }

    private fun saveData() {
        try {
            context.openFileOutput(filename, Context.MODE_PRIVATE).bufferedWriter().use { writer ->
                gson.toJson(posts, writer)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getPostsFile(): File = context.filesDir.resolve(filename)


    private fun createInitialData() {
        posts = listOf(
            Post(
                id = 13,
                author = "Отель Версаль Элит",
                content = "Уважаемые гости, приглашаем вас ознакомиться с нашим новым отелем «Версаль Элит», открывшим двери для тех, кто стремится к высокому уровню комфорта и индивидуальному обслуживанию. Наш отель находится в центре города с удобным транспортным сообщением и близостью основных достопримечательностей. Будем рады видеть вас среди первых посетителей нашего нового проекта!",
                published = "17 февраля в 11:30",
                likedByMe = false,
                likes = 999,
                shares = 25,
                views = 5700
            ),
            Post(
                id = 2,
                author = "Городской_исследователь",
                content = "Сегодня гулял по старым улочкам Москвы и наткнулся на дворик с граффити. Такие места — настоящая находка для фотографа! Атмосфера, цвета, детали... Снял целую серию, делюсь лучшими кадрами.",
                published = "2 марта в 10:15",
                likedByMe = false,
                likes = 342,
                shares = 89,
                views = 2300
            ),
            Post(
                id = 3,
                author = "Домашний_повар",
                content = "Делюсь рецептом идеальных сырников! Главный секрет — творог не слишком влажный и немного манки. Получаются нежные, румяные, без лишнего масла. Кто пробовал — пишите, как у вас получилось!",
                published = "19 марта в 09:42",
                likedByMe = false,
                likes = 1250,
                shares = 420,
                views = 8900
            ),
            Post(
                id = 4,
                author = "Книголюб",
                content = "Закончил «Пикник на обочине» Стругацких. Книга цепляет не сюжетом, а атмосферой и вопросами о человечестве. После прочтения долго не отпускает. Кто читал — делитесь впечатлениями!",
                published = "11 марта в 20:00",
                likedByMe = false,
                likes = 5678,
                shares = 1234,
                views = 45000
            ),

            Post(
                id = 5,
                author = "Геймер_про",
                content = "Прошёл новую часть любимой RPG. Открытый мир, интересные квесты, но боевка местами подкачала. В целом — 8 из 10, есть над чем поработать разработчикам. Обсуждаем в комментариях!",
                published = "11 апреля в 16:00",
                likedByMe = false,
                likes = 578,
                shares = 124,
                views = 5000
            ),

            Post(
                id = 6,
                author = "Мама_кота",
                content = "Мой кот опять устроил фотосессию на подоконнике. Кажется, он знает, что красив, и специально позирует для сторис. У кого ещё такие фотомодели дома?",
                published = "19 марта в 10:00",
                likedByMe = false,
                likes = 168,
                shares = 2234,
                views = 42000
            ),
            Post(
                id = 7,
                author = "Эко_лайфхак",
                content = "Попробовала делать домашний скраб из кофе и кокосового масла. Кожа после него — бархат! Дёшево, экологично и очень приятно. Делюсь пропорциями и лайфхаками.",
                published = "9 мая в 13:40",
                likedByMe = false,
                likes = 12678,
                shares = 12234,
                views = 453000
            ),

            Post(
                id = 8,
                author = "Художник_по_натуре",
                content = "Вдохновляюсь осенними пейзажами! Сегодня нарисовала акварелью золотую аллею в парке. Люблю, когда природа сама подсказывает палитру. Покажу процесс в сторис.",
                published = "2 ноября в 17:20",
                likedByMe = false,
                likes = 5678,
                shares = 1234,
                views = 45000
            ),

            Post(
                id = 9,
                author = "Велолюбитель",
                content = "Проехал сегодня 30 км по велодорожке вдоль реки. Осенний воздух бодрит, виды завораживают. Велосипед — лучшее средство от осенней хандры!",
                published = "11 сентября в 22:00",
                likedByMe = false,
                likes = 5678,
                shares = 1234,
                views = 45000
            ),

            Post(
                id = 10,
                author = "Дзен_и_кофе",
                content = "Утро началось с медитации и чашки ароматного кофе. Научилась не спешить, наслаждаться моментом. Маленькие ритуалы делают день особенным. А как вы начинаете своё утро?",
                published = "21 июня в 10:00",
                likedByMe = false,
                likes = 5678,
                shares = 1234,
                views = 45000
            ),

            Post(
                id = 11,
                author = "Звездочёт_из_подмосковья",
                content = "Вчера ночью выбрался за город, чтобы посмотреть на звёздное небо. Млечный Путь был виден как на ладони! Сделал пару кадров на длинной выдержке — получилось волшебно. Кто тоже любит астрономию, делитесь своими снимками!",
                published = "12 мая в 20:10",
                likedByMe = false,
                likes = 5678,
                shares = 1234,
                views = 45000
            ),

            Post(
                id = 12,
                author = "Вяжу_и_мечтаю",
                content = "Связала себе уютный шарф на осень. Пряжа мягкая, цвета осенних листьев. Теперь думаю, не замахнуться ли на свитер? Вязание — это такой медитативный процесс, помогает расслабиться после рабочего дня. А вы чем любите заниматься вечерами?",
                published = "30 августа в 15:33",
                likedByMe = false,
                likes = 5678,
                shares = 1234,
                views = 45000
            )


        )

        _data.value = posts
    }

    private fun generateNextId(): Long {
        return nextId.also {
            nextId++
        }
    }

    private fun formatDate(date: Date): String {
        val format = SimpleDateFormat("d MMM в HH:mm", Locale("ru"))
        return format.format(date)
    }
}
