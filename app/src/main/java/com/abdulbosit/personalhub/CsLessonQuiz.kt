package com.abdulbosit.personalhub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CsLessonQuiz(
    question: String,
    options: List<String>,
    selectedIndex: Int?,
    correctIndex: Int,
    isSubmitted: Boolean,
    onSelectOption: (Int) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Test",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            options.forEachIndexed { index, option ->
                val prefix = when {
                    isSubmitted && index == correctIndex -> "✓ "
                    isSubmitted && index == selectedIndex && index != correctIndex -> "✗ "
                    selectedIndex == index -> "● "
                    else -> "○ "
                }

                OutlinedButton(
                    onClick = { if (!isSubmitted) onSelectOption(index) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$prefix$option",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!isSubmitted) {
                Button(
                    onClick = onSubmit,
                    enabled = selectedIndex != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tekshirish")
                }
            } else {
                val isCorrect = selectedIndex == correctIndex
                Text(
                    text = if (isCorrect) "To‘g‘ri javob!" else "Noto‘g‘ri. To‘g‘ri variant belgilanib qo‘yildi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isCorrect) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}
