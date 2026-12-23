
package by.mirmarket.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyOrdersScreen(
    onBack: () -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    val db = FirebaseFirestore.getInstance()

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var orders by remember { mutableStateOf<List<OrderItem>>(emptyList()) }

    LaunchedEffect(user?.uid) {
        if (user == null) {
            loading = false
            error = "Войдите в аккаунт, чтобы увидеть заказы"
        } else {
            db.collection("orders")
                .whereEqualTo("userId", user.uid)
                .get()
                .addOnSuccessListener { result ->
                    orders = result.documents.map { document ->
                        val address = document.get("address") as? Map<*, *>
                        val items = document.get("items") as? List<Map<String, Any>>

                        OrderItem(
                            id = document.id,
                            status = document.getString("status") ?: "pending",
                            total = document.getDouble("total") ?: 0.0,
                            createdAt = document.getTimestamp("createdAt"),
                            address = listOf(
                                address?.get("city") as? String ?: "",
                                address?.get("street") as? String ?: "",
                                address?.get("house") as? String ?: ""
                            ).filter { it.isNotBlank() }.joinToString(", "),
                            products = items?.map { item ->
                                OrderProduct(
                                    title = item["title"] as? String ?: "Товар",
                                    quantity = (item["quantity"] as? Number)?.toInt() ?: 1,
                                    price = (item["price"] as? Number)?.toDouble() ?: 0.0,
                                    emoji = item["emoji"] as? String ?: "📦"
                                )
                            } ?: emptyList()
                        )
                    }.sortedByDescending {
                        it.createdAt?.toDate()?.time ?: 0L
                    }

                    loading = false
                }
                .addOnFailureListener {
                    error = "Не удалось загрузить заказы"
                    loading = false
                }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Canvas)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null)
            }

            Text(
                "Мои заказы",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        }

        Spacer(Modifier.height(16.dp))

        when {
            loading -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Blue)
                }
            }

            error.isNotBlank() -> {
                Text(error, color = MaterialTheme.colorScheme.error)
            }

            orders.isEmpty() -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📦", fontSize = 52.sp)

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "У вас пока нет заказов",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink
                        )

                        Text(
                            "Оформленные покупки появятся здесь",
                            color = Muted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(orders) { order ->
                        OrderCard(order)
                    }
                }
            }
        }
    }
}

private data class OrderItem(
    val id: String,
    val status: String,
    val total: Double,
    val createdAt: Timestamp?,
    val address: String,
    val products: List<OrderProduct>
)

private data class OrderProduct(
    val title: String,
    val quantity: Int,
    val price: Double,
    val emoji: String
)

@Composable
private fun OrderCard(order: OrderItem) {
    val statusText = when (order.status) {
        "pending" -> "Ожидает обработки"
        "processing" -> "В обработке"
        "shipped" -> "Отправлен"
        "delivered" -> "Доставлен"
        "cancelled" -> "Отменён"
        else -> order.status
    }

    val date = order.createdAt?.toDate()?.let {
        SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale("ru")).format(it)
    } ?: "Дата уточняется"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Заказ № ${order.id.take(8).uppercase()}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Ink
            )

            Spacer(Modifier.height(5.dp))

            Text(date, color = Muted, fontSize = 12.sp)

            Spacer(Modifier.height(10.dp))

            Text(
                statusText,
                color = Blue,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )

            HorizontalDivider(
                Modifier.padding(vertical = 12.dp),
                color = Color(0xFFE8ECEE)
            )

            order.products.forEach { product ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(product.emoji, fontSize = 23.sp)

                    Spacer(Modifier.width(10.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            product.title,
                            color = Ink,
                            fontSize = 13.sp
                        )

                        Text(
                            "${product.quantity} × ${money(product.price)} BYN",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        "${money(product.price * product.quantity)} BYN",
                        color = Blue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            HorizontalDivider(
                Modifier.padding(vertical = 12.dp),
                color = Color(0xFFE8ECEE)
            )

            if (order.address.isNotBlank()) {
                Text(
                    "Адрес: ${order.address}",
                    color = Muted,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(8.dp))
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Итого",
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Spacer(Modifier.weight(1f))

                Text(
                    "${money(order.total)} BYN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Blue
                )
            }
        }
    }
}
