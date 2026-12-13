package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun AddressEditorDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        phone: String,
        street: String,
        city: String,
        state: String,
        pincode: String,
        addressType: String,
        makeDefault: Boolean
    ) -> Unit
) {
    var fullName by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var addressType by remember { mutableStateOf("HOME") }
    var makeDefault by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = "Add Delivery Address",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; validationError = null },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("addr_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15); validationError = null },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("addr_phone_input")
                )
                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it; validationError = null },
                    label = { Text("House No., Building, Street") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("addr_street_input")
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it; validationError = null },
                        label = { Text("City") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("addr_city_input")
                    )
                    OutlinedTextField(
                        value = pincode,
                        onValueChange = { pincode = it.filter { ch -> ch.isDigit() }.take(8); validationError = null },
                        label = { Text("Pincode") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("addr_pincode_input")
                    )
                }
                OutlinedTextField(
                    value = state,
                    onValueChange = { state = it; validationError = null },
                    label = { Text("State") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("addr_state_input")
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = addressType == "HOME",
                        onClick = { addressType = "HOME" },
                        label = { Text("Home") }
                    )
                    FilterChip(
                        selected = addressType == "WORK",
                        onClick = { addressType = "WORK" },
                        label = { Text("Work") }
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = makeDefault,
                        onCheckedChange = { makeDefault = it }
                    )
                    Text(
                        text = "Set as default delivery address",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = when {
                        fullName.trim().length < 2 -> "Enter full name (min 2 characters)"
                        phone.trim().length < 7 -> "Enter a valid phone number (min 7 digits)"
                        street.trim().length < 4 -> "Enter complete street address"
                        city.trim().length < 2 -> "Enter city"
                        state.trim().length < 2 -> "Enter state"
                        pincode.trim().length < 4 -> "Enter valid pincode"
                        else -> null
                    }
                    if (err != null) {
                        validationError = err
                    } else {
                        onSave(fullName, phone, street, city, state, pincode, addressType, makeDefault)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_address_button")
            ) {
                Text("Save Address")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
