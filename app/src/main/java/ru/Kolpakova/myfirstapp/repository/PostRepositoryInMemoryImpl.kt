package ru.Kolpakova.myfirstapp.repository
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import ru.Kolpakova.myfirstapp.dto.Post
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostRepositoryInMemoryImpl : PostRepository {

    // Счетчик для генерации ID
    private var nextId = 5L

    // Текущий пользователь (для демонстрации)
    private val currentUserId = 1L
    private val currentUserName = "Я"

    private var posts = listOf(
        Post(
            id = 1,
            author = "Отель Версаль Элит",
            authorId = 2,
            content = "Уважаемые гости, приглашаем вас ознакомиться с нашим новым отелем «Версаль Элит», открывшим двери для тех, кто стремится к высокому уровню комфорта и индивидуальному обслуживанию. Наш отель находится в центре города с удобным транспортным сообщением и близостью основных достопримечательностей. Будем рады видеть вас среди первых посетителей нашего нового проекта!",
            published = "17 февраля в 11:30",
            likedByMe = false,
            likes = 999,
            shares = 25,
            views = 5700,
            video = null
        ),
        Post(
            id = 2,
            author = "Городской_исследователь",
            authorId = 3,
            content = "Сегодня гулял по старым улочкам Москвы и наткнулся на дворик с граффити. Такие места — настоящая находка для фотографа! Атмосфера, цвета, детали... Снял целую серию, делюсь лучшими кадрами.",
            published = "2 марта в 10:15",
            likedByMe = false,
            likes = 342,
            shares = 89,
            views = 2300,
            video = "https://www.youtube.com/watch?v=WhWc3b3KhnY"
        ),
        Post(
            id = 3,
            author = "Домашний_повар",
            authorId = 4,
            content = "Делюсь рецептом идеальных сырников! Главный секрет — творог не слишком влажный и немного манки. Получаются нежные, румяные, без лишнего масла. Кто пробовал — пишите, как у вас получилось!",
            published = "19 марта в 09:42",
            likedByMe = false,
            likes = 1250,
            shares = 420,
            views = 8900,
            video = null
        ),
        Post(
            id = 4,
            author = "Книголюб",
            authorId = 5,
            content = "Закончил «Пикник на обочине» Стругацких. Книга цепляет не сюжетом, а атмосферой и вопросами о человечестве. После прочтения долго не отпускает. Кто читал — делитесь впечатлениями!",
            published = "11 марта в 20:00",
            likedByMe = false,
            likes = 5678,
            shares = 1234,
            views = 45000,
            video = null
        ),

        Post(
            id = 5,
            author = "Геймер_про",
            authorId = 6,
            content = "Прошёл новую часть любимой RPG. Открытый мир, интересные квесты, но боевка местами подкачала. В целом — 8 из 10, есть над чем поработать разработчикам. Обсуждаем в комментариях!",
            published = "11 апреля в 16:00",
            likedByMe = false,
            likes = 578,
            shares = 124,
            views = 5000,
            video = null
        ),

        Post(
            id = 6,
            author = "Мама_кота",
            authorId = 7,
            content = "Мой кот опять устроил фотосессию на подоконнике. Кажется, он знает, что красив, и специально позирует для сторис. У кого ещё такие фотомодели дома?",
            published = "19 марта в 10:00",
            likedByMe = false,
            likes = 168,
            shares = 2234,
            views = 42000,
            video = null
        ),
        Post(
            id = 7,
            author = "Эко_лайфхак",
            authorId = 8,
            content = "Попробовала делать домашний скраб из кофе и кокосового масла. Кожа после него — бархат! Дёшево, экологично и очень приятно. Делюсь пропорциями и лайфхаками.",
            published = "9 мая в 13:40",
            likedByMe = false,
            likes = 12678,
            shares = 12234,
            views = 453000,
            video = null
        ),

        Post(
            id = 8,
            author = "Художник_по_натуре",
            authorId = 9,
            content = "Вдохновляюсь осенними пейзажами! Сегодня нарисовала акварелью золотую аллею в парке. Люблю, когда природа сама подсказывает палитру. Покажу процесс в сторис.",
            published = "2 ноября в 17:20",
            likedByMe = false,
            likes = 5678,
            shares = 1234,
            views = 45000,
            video = null
        ),

        Post(
            id = 9,
            author = "Велолюбитель",
            authorId = 10,
            content = "Проехал сегодня 30 км по велодорожке вдоль реки. Осенний воздух бодрит, виды завораживают. Велосипед — лучшее средство от осенней хандры!",
            published = "11 сентября в 22:00",
            likedByMe = false,
            likes = 5678,
            shares = 1234,
            views = 45000,
            video = null
        ),

        Post(
            id = 10,
            author = "Дзен_и_кофе",
            authorId = 11,
            content = "Утро началось с медитации и чашки ароматного кофе. Научилась не спешить, наслаждаться моментом. Маленькие ритуалы делают день особенным. А как вы начинаете своё утро?",
            published = "21 июня в 10:00",
            likedByMe = false,
            likes = 5678,
            shares = 1234,
            views = 45000,
            video = null
        ),

        Post(
            id = 11,
            author = "Звездочёт_из_подмосковья",
            authorId = 12,
            content = "Вчера ночью выбрался за город, чтобы посмотреть на звёздное небо. Млечный Путь был виден как на ладони! Сделал пару кадров на длинной выдержке — получилось волшебно. Кто тоже любит астрономию, делитесь своими снимками!",
            published = "12 мая в 20:10",
            likedByMe = false,
            likes = 5678,
            shares = 1234,
            views = 45000,
            video = null
        ),

        Post(
            id = 12,
            author = "Вяжу_и_мечтаю",
            authorId = 13,
            content = "Связала себе уютный шарф на осень. Пряжа мягкая, цвета осенних листьев. Теперь думаю, не замахнуться ли на свитер? Вязание — это такой медитативный процесс, помогает расслабиться после рабочего дня. А вы чем любите заниматься вечерами?",
            published = "30 августа в 15:33",
            likedByMe = false,
            likes = 5678,
            shares = 1234,
            views = 45000,
            video = null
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

    override fun save(post: Post) {
        if (post.id == 0L) {
            // Создание нового поста
            val newPost = post.copy(
                id = nextId++,
                author = currentUserName,
                authorId = currentUserId,
                published = formatDate(Date()),
                likedByMe = false,
                likes = 0,
                shares = 0,
                views = 0
            )
            posts = listOf(newPost) + posts
        } else {
            // Обновление существующего поста
            posts = posts.map { existingPost ->
                if (existingPost.id == post.id) {
                    // Сохраняем автора, дату и счетчики, обновляем только контент
                    existingPost.copy(content = post.content)
                } else {
                    existingPost
                }
            }
        }
        _data.value = posts
    }

    override fun removeById(id: Long) {
        posts = posts.filter { it.id != id }
        _data.value = posts
    }

    private fun formatDate(date: Date): String {
        val format = SimpleDateFormat("d MMM в HH:mm", Locale("ru"))
        return format.format(date)
    }
}
