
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private val AuthBlue = Color(0xFF347BCB)
private val AuthInk = Color(0xFF17212B)
private val AuthMuted = Color(0xFF78838D)

@Composable
fun AuthScreen(onAuthenticated: () -> Unit) {
    var isRegister by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "IRVIN",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = AuthBlue
        )

        Spacer(Modifier.height(8.dp))

        Text(
            if (isRegister) "Создать аккаунт" else "Войти в аккаунт",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AuthInk
        )

        Spacer(Modifier.height(20.dp))

        if (isRegister) {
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

            Spacer(Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        if (error.isNotBlank()) {
            Text(error, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(10.dp))
        }

        Button(
            onClick = {
                error = ""

                if (email.isBlank() || password.isBlank()) {
                    error = "Заполни email и пароль"
                    return@Button
                }

                if (isRegister && (name.isBlank() || phone.isBlank())) {
                    error = "Заполни имя и номер телефона"
                    return@Button
                }

                if (isRegister && password.length < 6) {
                    error = "Пароль должен содержать минимум 6 символов"
                    return@Button
                }

                loading = true

                if (isRegister) {
                    auth.createUserWithEmailAndPassword(
                        email.trim(),
                        password
                    ).addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val user = auth.currentUser

                            if (user == null) {
                                loading = false
                                error = "Не удалось получить данные аккаунта"
                                return@addOnCompleteListener
                            }

                            val profile = hashMapOf(
                                "name" to name.trim(),
                                "email" to email.trim(),
                                "phone" to phone.trim(),
                                "role" to "customer",
                                "createdAt" to FieldValue.serverTimestamp()
                            )

                            db.collection("users")
                                .document(user.uid)
                                .set(profile)
                                .addOnSuccessListener {
                                    loading = false
                                    onAuthenticated()
                                }
                                .addOnFailureListener { exception ->
                                    loading = false
                                    error = "Аккаунт создан, но профиль не сохранён: ${exception.localizedMessage}"
                                }
                        } else {
                            loading = false
                            error = task.exception?.localizedMessage
                                ?: "Ошибка регистрации"
                        }
                    }
                } else {
                    auth.signInWithEmailAndPassword(
                        email.trim(),
                        password
                    ).addOnCompleteListener { task ->
                        loading = false

                        if (task.isSuccessful) {
                            onAuthenticated()
                        } else {
                            error = task.exception?.localizedMessage
                                ?: "Ошибка входа"
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = AuthBlue
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White
                )
            } else {
                Text(
                    if (isRegister) "Зарегистрироваться" else "Войти",
                    fontSize = 16.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        TextButton(
            onClick = {
                isRegister = !isRegister
                error = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isRegister)
                    "Уже есть аккаунт? Войти"
                else
                    "Нет аккаунта? Зарегистрироваться",
                color = AuthBlue
            )
        }
    }
}
