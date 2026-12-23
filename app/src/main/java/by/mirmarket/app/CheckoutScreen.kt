
package by.mirmarket.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun CheckoutScreen(
    cart: MutableMap<Int, Int>,
    onBack: () -> Unit,
    onAddressClick: () -> Unit,
    onOrderCreated: () -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    val db = FirebaseFirestore.getInstance()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    var country by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var house by remember { mutableStateOf("") }
    var apartment by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    var orderCreated by remember { mutableStateOf(false) }
    var createdOrderId by remember { mutableStateOf("") }

    LaunchedEffect(user?.uid) {
        if (user != null) {
            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { document ->
                    name = document.getString("name") ?: ""
                    phone = document.getString("phone") ?: ""

                    val address = document.get("address") as? Map<*, *>

                    country = address?.get("country") as? String ?: ""
                    city = address?.get("city") as? String ?: ""
                    street = address?.get("street") as? String ?: ""
                    house = address?.get("house") as? String ?: ""
                    apartment = address?.get("apartment") as? String ?: ""

                    loading = false
                }
                .addOnFailureListener {
                    message = "Не удалось загрузить данные"
                    loading = false
                }
        } else {
            loading = false
            message = "Необходимо войти в аккаунт"
        }
    }

    val items = products.filter {
        (cart[it.id] ?: 0) > 0
    }

    val total = items.sumOf {
        it.price * (cart[it.id] ?: 0)
    }

    // Экран успешного оформления заказа
    if (orderCreated) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "✓",
                fontSize = 64.sp,
                color = Color(0xFF2E9D61),
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Text(
                "Заказ оформлен!",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "Спасибо за покупку!",
                fontSize = 16.sp,
                color = Muted
            )

            Spacer(Modifier.height(16.dp))

            Text(
                "Номер заказа:",
                color = Muted
            )

            Text(
                createdOrderId,
                fontWeight = FontWeight.Bold,
                color = Blue
            )

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = onOrderCreated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "Продолжить покупки",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null)
            }

            Text(
                "Оформление заказа",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        }

        Spacer(Modifier.height(20.dp))

        if (loading) {
            CircularProgressIndicator(color = Blue)
        } else {
            Text(
                "Получатель",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Spacer(Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Имя: $name", color = Ink)

                    Spacer(Modifier.height(8.dp))

                    Text("Телефон: $phone", color = Ink)
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    null,
                    tint = Blue
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Адрес доставки",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
            }

            Spacer(Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        listOf(country, city, street, house, apartment)
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                            .ifBlank { "Адрес не указан" },
                        color = Ink
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onAddressClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Изменить адрес")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Ваш заказ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Spacer(Modifier.height(10.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    items.forEach { product ->
                        val quantity = cart[product.id] ?: 0

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                product.emoji,
                                fontSize = 24.sp
                            )

                            Spacer(Modifier.width(10.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    product.title,
                                    color = Ink,
                                    fontWeight = FontWeight.Medium
                                )

                                Text(
                                    "$quantity × ${money(product.price)} BYN",
                                    color = Muted,
                                    fontSize = 12.sp
                                )
                            }

                            Text(
                                "${money(product.price * quantity)} BYN",
                                color = Blue,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider(
                            color = Color(0xFFE8ECEE)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Итого",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )

                        Spacer(Modifier.weight(1f))

                        Text(
                            "${money(total)} BYN",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Blue
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            if (message.isNotBlank()) {
                Text(
                    message,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(Modifier.height(10.dp))
            }

            Button(
                onClick = {
                    message = when {
                        user == null ->
                            "Войдите в аккаунт"

                        name.isBlank() ->
                            "Укажите имя в профиле"

                        phone.isBlank() ->
                            "Укажите телефон в профиле"

                        country.isBlank() ||
                                city.isBlank() ||
                                street.isBlank() ||
                                house.isBlank() ->
                            "Заполните адрес доставки"

                        items.isEmpty() ->
                            "Корзина пуста"

                        else -> ""
                    }

                    if (message.isBlank() && !saving) {
                        saving = true

                        val orderItems = items.map { product ->
                            mapOf(
                                "productId" to product.id,
                                "title" to product.title,
                                "supplier" to product.supplier,
                                "price" to product.price,
                                "quantity" to (cart[product.id] ?: 0),
                                "emoji" to product.emoji
                            )
                        }

                        val addressData = mapOf(
                            "country" to country,
                            "city" to city,
                            "street" to street,
                            "house" to house,
                            "apartment" to apartment
                        )

                        val orderRef = db.collection("orders").document()

                        val orderData = hashMapOf<String, Any>(
                            "userId" to user!!.uid,
                            "customerName" to name,
                            "phone" to phone,
                            "address" to addressData,
                            "items" to orderItems,
                            "total" to total,
                            "status" to "pending",
                            "createdAt" to FieldValue.serverTimestamp()
                        )

                        orderRef.set(orderData)
                            .addOnSuccessListener {
                                // Очищаем корзину после успешного сохранения заказа
                                cart.clear()

                                saving = false
                                createdOrderId = orderRef.id
                                orderCreated = true
                                message = ""
                            }
                            .addOnFailureListener { error ->
                                saving = false
                                message = "Не удалось оформить заказ. Попробуйте ещё раз."
                            }
                    }
                },
                enabled = !saving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "Подтвердить заказ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}
