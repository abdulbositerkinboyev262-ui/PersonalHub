package com.abdulbosit.personalhub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private enum class LockMode {
    UNLOCK,
    SETUP,
    RECOVERY
}

@Composable
fun LockScreen(
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val initialMode = if (SecurityHelper.isPinSet(context)) LockMode.UNLOCK else LockMode.SETUP
    var mode by remember { mutableStateOf(initialMode) }

    var pin by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Maxfiy oyna",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = when (mode) {
                LockMode.UNLOCK -> "Davom etish uchun PIN-kodni kiriting"
                LockMode.SETUP -> "PIN-kod va tiklash uchun maxfiy savol o‘rnating"
                LockMode.RECOVERY -> "Maxfiy javob orqali yangi PIN yarating"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (mode) {
                    LockMode.UNLOCK -> {
                        OutlinedTextField(
                            value = pin,
                            onValueChange = {
                                pin = it.filter { ch -> ch.isDigit() }.take(6)
                                errorMessage = ""
                            },
                            label = { Text("PIN-kod (4–6 raqam)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (SecurityHelper.verifyPin(context, pin)) {
                                    pin = ""
                                    errorMessage = ""
                                    onUnlocked()
                                } else {
                                    errorMessage = "PIN-kod noto‘g‘ri"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ochish")
                        }

                        TextButton(
                            onClick = {
                                errorMessage = ""
                                answer = ""
                                newPin = ""
                                mode = LockMode.RECOVERY
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("PIN esdan chiqdimi? Tiklash")
                        }
                    }

                    LockMode.SETUP -> {
                        OutlinedTextField(
                            value = pin,
                            onValueChange = {
                                pin = it.filter { ch -> ch.isDigit() }.take(6)
                                errorMessage = ""
                            },
                            label = { Text("Yangi PIN-kod (4–6 raqam)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = question,
                            onValueChange = {
                                question = it
                                errorMessage = ""
                            },
                            label = { Text("Maxfiy savol (masalan: Sevimli shahar)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = answer,
                            onValueChange = {
                                answer = it
                                errorMessage = ""
                            },
                            label = { Text("Maxfiy javob") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                when {
                                    pin.length < 4 -> errorMessage = "PIN kamida 4 raqam bo‘lsin"
                                    question.isBlank() -> errorMessage = "Maxfiy savolni kiriting"
                                    answer.isBlank() -> errorMessage = "Maxfiy javobni kiriting"
                                    else -> {
                                        SecurityHelper.setupPinAndRecovery(context, pin, question, answer)
                                        pin = ""
                                        answer = ""
                                        errorMessage = ""
                                        onUnlocked()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Saqlash va ochish")
                        }
                    }

                    LockMode.RECOVERY -> {
                        val savedQuestion = remember { SecurityHelper.getRecoveryQuestion(context) }
                        Text(
                            text = if (savedQuestion.isBlank()) "Maxfiy savol topilmadi" else "Savol: $savedQuestion",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )

                        OutlinedTextField(
                            value = answer,
                            onValueChange = {
                                answer = it
                                errorMessage = ""
                            },
                            label = { Text("Javobingiz") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = newPin,
                            onValueChange = {
                                newPin = it.filter { ch -> ch.isDigit() }.take(6)
                                errorMessage = ""
                            },
                            label = { Text("Yangi PIN-kod (4–6 raqam)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                when {
                                    !SecurityHelper.verifyRecoveryAnswer(context, answer) ->
                                        errorMessage = "Javob noto‘g‘ri"
                                    newPin.length < 4 ->
                                        errorMessage = "Yangi PIN kamida 4 raqam bo‘lsin"
                                    else -> {
                                        SecurityHelper.resetPin(context, newPin)
                                        answer = ""
                                        newPin = ""
                                        errorMessage = ""
                                        onUnlocked()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("PIN’ni tiklash")
                        }

                        OutlinedButton(
                            onClick = {
                                errorMessage = ""
                                mode = LockMode.UNLOCK
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Orqaga")
                        }
                    }
                }

                if (errorMessage.isNotBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
