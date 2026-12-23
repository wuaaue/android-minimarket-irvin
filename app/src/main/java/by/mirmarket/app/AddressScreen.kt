package by.mirmarket.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val AddressBlue = Color(0xFF347BCB)
private val AddressInk = Color(0xFF17212B)
private val AddressMuted = Color(0xFF78838D)

@Composable
fun AddressScreen(
    onBack: () -> Unit = {}
) {
    val user = FirebaseAuth.getInstance().currentUser
    val db = FirebaseFirestore.getInstance()

    var country by remember { mutableStateOf("Беларусь") }
    var city by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var house by remember { mutableStateOf("") }
    var apartment by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(user?.uid) {
        if (user == null) {
            loading = false
            message = "Войдите в аккаунт"
        } else {
            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { document ->
                    val address = document.get("address")
                            as? Map<*, *>

                    if (address != null) {
                        country = address["country"] as? String ?: "Беларусь"
                        city = address["city"] as? String ?: ""
                        street = address["street"] as? String ?: ""
                        house = address["house"] as? String ?: ""
                        apartment = address["apartment"] as? String ?: ""
                    }

                    loading = false
                }
                .addOnFailureListener {
                    loading = false
                    message = "Не удалось загрузить адрес"
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            "Адрес доставки",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AddressInk
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Укажите адрес, по которому будут доставляться ваши заказы.",
            fontSize = 14.sp,
            color = AddressMuted
        )

        Spacer(Modifier.height(24.dp))

        if (loading) {
            CircularProgressIndicator(color = AddressBlue)
        } else {
            OutlinedTextField(
                value = country,
                onValueChange = { country = it },
                label = { Text("Страна") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Город") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = street,
                onValueChange = { street = it },
                label = { Text("Улица") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = house,
                onValueChange = { house = it },
                label = { Text("Дом") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = apartment,
                onValueChange = { apartment = it },
                label = { Text("Квартира (необязательно)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    message = ""

                    if (country.isBlank() ||
                        city.isBlank() ||
                        street.isBlank() ||
                        house.isBlank()
                    ) {
                        message = "Заполните страну, город, улицу и дом"
                        return@Button
                    }

                    if (user == null) {
                        message = "Сначала войдите в аккаунт"
                        return@Button
                    }

                    saving = true

                    val addressData = mapOf(
                        "country" to country.trim(),
                        "city" to city.trim(),
                        "street" to street.trim(),
                        "house" to house.trim(),
                        "apartment" to apartment.trim()
                    )

                    db.collection("users")
                        .document(user.uid)
                        .update("address", addressData)
                        .addOnSuccessListener {
                            saving = false
                            message = "Адрес успешно сохранён"
                        }
                        .addOnFailureListener { exception ->
                            saving = false
                            message = "Ошибка сохранения: ${exception.localizedMessage}"
                        }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AddressBlue
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White
                    )
                } else {
                    Text("Сохранить адрес", fontSize = 16.sp)
                }
            }

            if (message.isNotBlank()) {
                Spacer(Modifier.height(14.dp))

                Text(
                    message,
                    color = if (message == "Адрес успешно сохранён")
                        Color(0xFF218838)
                    else
                        MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Назад", color = AddressBlue)
            }
        }
    }
}
