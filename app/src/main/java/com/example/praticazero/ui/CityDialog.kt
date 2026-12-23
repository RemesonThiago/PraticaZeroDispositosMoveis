package com.example.praticazero.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.praticazero.ui.model.City

@Composable
fun CityDialog(onDismiss: () -> Unit, onConfirm: (city: City) -> Unit, viewModel: CityDialogViewModel) {
    LaunchedEffect(Unit) {
        viewModel.reset() // limpa a consulta anterior
    }
    val query by viewModel.query.collectAsStateWithLifecycle("")
    val loading by viewModel.loading.collectAsStateWithLifecycle(false)
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle(emptyList())

    Dialog(onDismissRequest = { onDismiss() }) {
        Surface(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Adicionar cidade favorita:")
                    Icon(imageVector = Icons.Filled.Close,
                        contentDescription = "Fechar",
                        modifier = Modifier.clickable { onDismiss() })
                }
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedTextField(modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = "Nome da cidade") },
                    value = query,
                    onValueChange = { viewModel.changeQuery(it) })
                if (loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                LazyColumn {
                    items(suggestions) { city ->
                        ListItem(
                            headlineContent = { Text(city.name) },
                            modifier = Modifier.clickable { onConfirm(city) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { onConfirm(City(query.trim())) },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text(text = "OK") }
            }
        }
    }
}