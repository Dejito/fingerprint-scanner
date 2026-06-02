package com.mobile.waxedscannerpoc

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.scanner.utils.enums.ScanningType

//@OptIn(ExperimentalMaterial3Api::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerBottomSheet(
    type: ScanningType,
    onDismiss: () -> Unit,
    onSubmit: (
        bvn: String,
        phone: String,
        name: String,
        amount: String,
        key: String
    ) -> Unit
) {

    var bvn by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }

    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedTextField(
                value = bvn,
                onValueChange = { bvn = it },
                label = { Text("BVN") }
            )

            if (type == ScanningType.REGISTRATION) {

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") }
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") }
                )
            }

            if (type == ScanningType.VERIFICATION) {

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    label = { Text("Amount") }
                )
            }

            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                label = { Text("Encryption Key") }
            )

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {

                    if (
                        type == ScanningType.VERIFICATION &&
                        amount.isBlank()
                    ) {
                        Toast.makeText(
                            context,
                            "Amount is required",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    onSubmit(
                        bvn,
                        phone,
                        name,
                        amount,
                        key
                    )
                }
            ) {
                Text("Done")
            }
        }
    }
}