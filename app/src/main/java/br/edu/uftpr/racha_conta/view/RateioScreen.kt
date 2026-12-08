package br.edu.uftpr.racha_conta.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.uftpr.racha_conta.utils.toBrl
import br.edu.uftpr.racha_conta.view.components.AppTopBar
import br.edu.uftpr.racha_conta.viewmodel.RachaContaViewModel

@Composable
fun RateioScreen(viewModel: RachaContaViewModel, onNavigateBack: () -> Unit) {
    val itensRateio by viewModel.rateio.collectAsStateWithLifecycle()
    val totalGeral = itensRateio.sumOf { it.total }
    var mostrarDialogNovoRateio by rememberSaveable { mutableStateOf(false) }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        AppTopBar("Rachar Conta", onNavigateBack = onNavigateBack)
    }, bottomBar = {
        if (!isLandscape && itensRateio.isNotEmpty()) {
            FilledTonalButton(
                onClick = { mostrarDialogNovoRateio = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(52.dp)
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Fazer um novo rateio?")
            }
        }
    }) { innerPadding ->
        if (itensRateio.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Nenhuma pessoa cadastrada no rateio ainda.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Total da conta", style = MaterialTheme.typography.labelLarge)
                            Text(
                                totalGeral.toBrl(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (itensRateio.size == 1) "1 pessoa" else "${itensRateio.size} pessoas",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                items(itensRateio, key = { it.pessoa.id }) { item ->
                    val detalhe = if (item.valorIndividual > 0) {
                        "Rateio: ${item.valorCompartilhado.toBrl()} + \nIndividual: ${item.valorIndividual.toBrl()}"
                    } else {
                        "Rateio: ${item.valorCompartilhado.toBrl()}"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.pessoa.nome, style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = detalhe,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = item.total.toBrl(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HorizontalDivider()
                }

                if (isLandscape) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        FilledTonalButton(
                            onClick = { mostrarDialogNovoRateio = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Fazer um novo rateio?")
                        }
                    }
                }
            }
        }
    }
    if (mostrarDialogNovoRateio) {
        AlertDialog(
            onDismissRequest = { mostrarDialogNovoRateio = false },
            title = { Text("Iniciar novo rateio?") },
            text = { Text("Isso vai apagar as pessoas e as despesas da conta atual. O histórico de nomes para sugestões será mantido.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.novoRateio()
                    mostrarDialogNovoRateio = false
                    onNavigateBack()
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    mostrarDialogNovoRateio = false
                }) { Text("Cancelar") }
            })
    }
}