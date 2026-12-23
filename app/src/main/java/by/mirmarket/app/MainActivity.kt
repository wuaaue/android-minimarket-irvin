
package by.mirmarket.app

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Ink = Color(0xFF17212B)
val Muted = Color(0xFF78838D)
val Blue = Color(0xFF347BCB)
val Yellow = Color(0xFFF5D52E)
val PaleYellow = Color(0xFFFFF8D8)
val Canvas = Color(0xFFF2F6FC)

val products = listOf(
    Product(1, "Беспроводные наушники", "ЗвукПлюс", 89.90, "🎧", "Bluetooth, зарядный кейс, до 24 часов работы"),
    Product(2, "Умная настольная лампа", "ДомМаркет", 54.50, "💡", "Регулировка яркости, тёплый и холодный свет"),
    Product(3, "Термокружка 450 мл", "Daily Goods", 29.90, "☕", "Нержавеющая сталь, сохраняет температуру"),
    Product(4, "Портативная колонка", "ЗвукПлюс", 119.00, "🔊", "Компактная колонка с Bluetooth"),
    Product(5, "Рюкзак городской", "Urban Way", 74.90, "🎒", "Вместительное отделение и карман для ноутбука"),
    Product(6, "Фитнес-браслет", "TechLine", 99.00, "⌚", "Шагомер, уведомления и мониторинг активности")
)

data class Product(
    val id: Int,
    val title: String,
    val supplier: String,
    val price: Double,
    val emoji: String,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MirMarketApp()
        }
    }
}

@Composable
fun MirMarketApp() {

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var currentUser by remember {
        mutableStateOf(auth.currentUser)
    }

    var tab by remember {
        mutableStateOf(0)
    }

    var search by remember {
        mutableStateOf("")
    }

    var selected by remember {
        mutableStateOf<Product?>(null)
    }

    var showAddressScreen by remember {
        mutableStateOf(false)
    }

    var showOrdersScreen by remember {
        mutableStateOf(false)
    }

    var showCheckoutScreen by remember {
        mutableStateOf(false)
    }

    val cart = remember { mutableStateMapOf<Int, Int>() }

    val count = cart.values.sum()

    val total = products.sumOf { p ->
        p.price * (cart[p.id] ?: 0)
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }

        auth.addAuthStateListener(listener)

        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            background = Canvas,
            surface = Color.White,
            onBackground = Ink
        )
    ) {

        Scaffold(
            containerColor = Canvas,

            bottomBar = {
                NavigationBar(
                    containerColor = Color.White
                ) {

                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = {
                            tab = 0
                            selected = null
                            showAddressScreen = false
                            showCheckoutScreen = false
                        },
                        icon = {
                            Icon(Icons.Default.Home, null)
                        },
                        label = {
                            Text("Главная")
                        }
                    )

                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = {
                            tab = 1
                            selected = null
                            showAddressScreen = false
                            showCheckoutScreen = false
                        },
                        icon = {
                            Icon(Icons.Default.GridView, null)
                        },
                        label = {
                            Text("Каталог")
                        }
                    )

                    NavigationBarItem(
                        selected = tab == 2,
                        onClick = {
                            tab = 2
                            selected = null
                            showAddressScreen = false
                        },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (count > 0) {
                                        Badge {
                                            Text(count.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.ShoppingBag,
                                    null
                                )
                            }
                        },
                        label = {
                            Text("Корзина")
                        }
                    )

                    NavigationBarItem(
                        selected = tab == 3,
                        onClick = {
                            tab = 3
                            selected = null
                            showAddressScreen = false
                            showCheckoutScreen = false
                        },
                        icon = {
                            Icon(Icons.Default.Person, null)
                        },
                        label = {
                            Text("Профиль")
                        }
                    )
                }
            }

        ) { padding ->

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                if (selected != null) {

                    ProductDetails(
                        selected!!,
                        onBack = {
                            selected = null
                        },
                        onAdd = { p ->
                            cart[p.id] = (cart[p.id] ?: 0) + 1
                        }
                    )

                } else {

                    when (tab) {

                        0 -> HomeScreen(
                            search,
                            { search = it },
                            { selected = it },
                            { tab = 1 }
                        )

                        1 -> CatalogScreen(
                            search,
                            { search = it },
                            { selected = it }
                        )

                        2 -> {

                            if (showCheckoutScreen) {


                                CheckoutScreen(
                                    cart = cart,
                                    onBack = {
                                        showCheckoutScreen = false
                                    },
                                    onAddressClick = {
                                        showCheckoutScreen = false
                                        tab = 3
                                        showAddressScreen = true
                                    },
                                    onOrderCreated = {
                                        cart.clear()
                                        showCheckoutScreen = false
                                        tab = 2
                                    }
                                )

                            } else {

                                CartScreen(
                                    cart = cart,
                                    onChange = { id, delta ->

                                        val next = (cart[id] ?: 0) + delta

                                        if (next <= 0) {
                                            cart.remove(id)
                                        } else {
                                            cart[id] = next
                                        }
                                    },
                                    onCheckoutClick = {
                                        showCheckoutScreen = true
                                    }
                                )
                            }
                        }

                        else -> {

                            if (currentUser == null) {

                                AuthScreen(
                                    onAuthenticated = {
                                        currentUser = auth.currentUser
                                    }
                                )

                            } else {

                                if (showAddressScreen) {
                                    AddressScreen(
                                        onBack = { showAddressScreen = false }
                                    )
                                } else if (showOrdersScreen) {
                                    MyOrdersScreen(
                                        onBack = { showOrdersScreen = false }
                                    )
                                } else {
                                    ProfileScreen(
                                        onAddressClick = {
                                            showAddressScreen = true
                                        },
                                        onOrdersClick = {
                                            showOrdersScreen = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrandHeader() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Image(
                painter = painterResource(id = R.drawable.irvin_logo),
                contentDescription = "IRVIN",
                modifier = Modifier
                    .width(112.dp)
                    .height(50.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                "ПОКУПКИ С УДОВОЛЬСТВИЕМ",
                color = Muted,
                fontSize = 7.sp,
                letterSpacing = 0.8.sp
            )
        }

        Spacer(Modifier.weight(1f))

        Icon(
            Icons.Default.LocationOn,
            null,
            tint = Blue
        )

        Text(
            "Беларусь",
            color = Ink,
            fontSize = 12.sp
        )
    }
}

@Composable
fun SearchBox(
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value,
        onChange,
        Modifier.fillMaxWidth(),
        placeholder = {
            Text("Найти товары и бренды…")
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                null,
                tint = Muted
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFE7ECEF),
            focusedBorderColor = Blue,
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White
        )
    )
}

@Composable
fun HomeScreen(
    search: String,
    onSearch: (String) -> Unit,
    onProduct: (Product) -> Unit,
    onCatalog: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            BrandHeader()

            Column(
                Modifier.padding(horizontal = 18.dp)
            ) {
                SearchBox(search, onSearch)

                Spacer(Modifier.height(18.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(Ink, RoundedCornerShape(22.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            "IRVIN",
                            color = Yellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Всё нужное —\nв одном месте",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 31.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Товары от проверенных поставщиков",
                            color = Color(0xFFD7E2F0),
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        Button(
                            onClick = onCatalog,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Yellow,
                                contentColor = Ink
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Перейти в каталог",
                                fontWeight = FontWeight.Bold
                            )

                            Icon(
                                Icons.Default.ArrowForward,
                                null,
                                Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                SectionTitle(
                    "Категории",
                    "Скоро расширим",
                    {}
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryChip("Электроника", "🎧")
                    CategoryChip("Для дома", "🏠")
                    CategoryChip("Аксессуары", "🎒")
                }

                Spacer(Modifier.height(22.dp))

                SectionTitle(
                    "Популярные товары",
                    "Смотреть все",
                    onCatalog
                )
            }
        }

        items(products.take(4).chunked(2)) { row ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach {
                    ProductCard(
                        it,
                        onProduct,
                        Modifier.weight(1f)
                    )
                }

                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun CatalogScreen(
    search: String,
    onSearch: (String) -> Unit,
    onProduct: (Product) -> Unit
) {
    Column(
        Modifier.fillMaxSize()
    ) {
        Text(
            "Каталог",
            Modifier.padding(
                start = 20.dp,
                top = 20.dp,
                bottom = 12.dp
            ),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )

        Box(
            Modifier.padding(horizontal = 18.dp)
        ) {
            SearchBox(search, onSearch)
        }

        Text(
            "Товары от наших поставщиков",
            Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            color = Muted,
            fontSize = 12.sp
        )

        val filtered = products.filter {
            it.title.contains(search, true) ||
                    it.supplier.contains(search, true)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                horizontal = 18.dp,
                vertical = 4.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered) {
                ProductCard(
                    it,
                    onProduct,
                    Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    action: String,
    onAction: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )

        Spacer(Modifier.weight(1f))

        Text(
            action,
            color = Blue,
            fontSize = 11.sp,
            modifier = Modifier.clickable {
                onAction()
            }
        )
    }
}

@Composable
fun CategoryChip(
    title: String,
    emoji: String
) {
    Column(
        Modifier
            .background(PaleYellow, RoundedCornerShape(14.dp))
            .padding(horizontal = 13.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 22.sp)

        Spacer(Modifier.height(5.dp))

        Text(
            title,
            fontSize = 10.sp,
            color = Ink,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ProductCard(
    p: Product,
    onClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .background(Color.White, RoundedCornerShape(18.dp))
            .clickable {
                onClick(p)
            }
            .padding(12.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(104.dp)
                .background(
                    Color(0xFFEAF2FC),
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(p.emoji, fontSize = 46.sp)
        }

        Spacer(Modifier.height(10.dp))

        Text(
            p.supplier,
            color = Muted,
            fontSize = 10.sp
        )

        Text(
            p.title,
            color = Ink,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(7.dp))

        Text(
            "${money(p.price)} BYN",
            color = Blue,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
fun ProductDetails(
    p: Product,
    onBack: () -> Unit,
    onAdd: (Product) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Canvas)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null)
            }

            Text(
                "Товар",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .background(Color.White, RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(
                        Color(0xFFEAF2FC),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(p.emoji, fontSize = 76.sp)
            }

            Spacer(Modifier.height(18.dp))

            Text(
                p.supplier,
                color = Muted,
                fontSize = 12.sp
            )

            Text(
                p.title,
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Text(
                "${money(p.price)} BYN",
                color = Blue,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                p.description,
                color = Muted,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    onAdd(p)
                },
                Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.AddShoppingCart, null)

                Spacer(Modifier.width(8.dp))

                Text("Добавить в корзину")
            }
        }
    }
}

@Composable
fun CartScreen(
    cart: Map<Int, Int>,
    onChange: (Int, Int) -> Unit,
    onCheckoutClick: () -> Unit
) {
    val items = products.filter {
        (cart[it.id] ?: 0) > 0
    }

    val total = items.sumOf {
        it.price * (cart[it.id] ?: 0)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "Корзина",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )

        Spacer(Modifier.height(16.dp))

        if (items.isEmpty()) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.ShoppingBag,
                        null,
                        tint = Muted,
                        modifier = Modifier.size(54.dp)
                    )

                    Text(
                        "Пока здесь пусто",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text(
                        "Добавьте товары из каталога",
                        color = Muted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items.size) { i ->
                    val p = items[i]

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.emoji, fontSize = 30.sp)

                        Spacer(Modifier.width(12.dp))

                        Column(Modifier.weight(1f)) {
                            Text(
                                p.title,
                                fontWeight = FontWeight.SemiBold,
                                color = Ink,
                                fontSize = 13.sp
                            )

                            Text(
                                "${money(p.price)} BYN",
                                color = Blue,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    onChange(p.id, -1)
                                }
                            ) {
                                Icon(Icons.Default.Remove, null)
                            }

                            Text((cart[p.id] ?: 0).toString())

                            IconButton(
                                onClick = {
                                    onChange(p.id, 1)
                                }
                            ) {
                                Icon(Icons.Default.Add, null)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Итого",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.weight(1f))

                Text(
                    "${money(total)} BYN",
                    color = Blue,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onCheckoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Перейти к оформлению")
            }
        }
    }
}

@Composable
fun ProfileScreen(
    onAddressClick: () -> Unit,
    onOrdersClick: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val db = FirebaseFirestore.getInstance()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var editing by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(user?.uid) {
        if (user != null) {
            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { document ->
                    name = document.getString("name") ?: ""
                    phone = document.getString("phone") ?: ""
                    loading = false
                }
                .addOnFailureListener {
                    message = "Не удалось загрузить профиль"
                    loading = false
                }
        } else {
            loading = false
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "Профиль",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )

        Spacer(Modifier.height(20.dp))

        Box(
            Modifier
                .size(64.dp)
                .background(PaleYellow, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Person,
                null,
                tint = Blue,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            if (name.isNotBlank()) name else "Покупатель IRVIN",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = Ink
        )

        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Blue
            )
        } else {
            Text(
                user?.email ?: "",
                color = Muted,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(12.dp))

            if (editing) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ваше имя") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Номер телефона") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank()) {
                            message = "Заполните имя и телефон"
                            return@Button
                        }

                        saving = true
                        message = ""

                        user?.let { currentUser ->
                            db.collection("users")
                                .document(currentUser.uid)
                                .update(
                                    mapOf(
                                        "name" to name.trim(),
                                        "phone" to phone.trim()
                                    )
                                )
                                .addOnSuccessListener {
                                    saving = false
                                    editing = false
                                    message = "Данные успешно сохранены"
                                }
                                .addOnFailureListener { exception ->
                                    saving = false
                                    message = "Ошибка сохранения: ${exception.localizedMessage}"
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !saving
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White
                        )
                    } else {
                        Text("Сохранить изменения")
                    }
                }

                TextButton(
                    onClick = {
                        editing = false
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Отмена", color = Muted)
                }
            } else {
                Text(
                    "Телефон: $phone",
                    color = Muted,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        editing = true
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Редактировать профиль", color = Blue)
                }
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(8.dp))

            Text(
                message,
                color = if (message == "Данные успешно сохранены")
                    Color(0xFF218838)
                else
                    MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(22.dp))

        listOf(
            "Мои заказы",
            "Адреса доставки",
            "Избранное",
            "Помощь и поддержка"
        ).forEach { item ->

            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        when (item) {
                            "Адреса доставки" -> onAddressClick()
                            "Мои заказы" -> onOrdersClick()
                        }
                    }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    item,
                    Modifier.weight(1f),
                    color = Ink
                )

                Icon(
                    Icons.Default.ChevronRight,
                    null,
                    tint = Muted
                )
            }

            HorizontalDivider(color = Color(0xFFE8ECEE))
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                auth.signOut()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Выйти из аккаунта", color = Blue)
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "IRVIN · версия 1.0",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

fun money(value: Double): String {
    return String.format(
        java.util.Locale("ru", "RU"),
        "%.2f",
        value
    )
}
