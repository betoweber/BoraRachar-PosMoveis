package br.edu.uftpr.racha_conta.view

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.uftpr.racha_conta.model.entity.PessoaHistorico
import br.edu.uftpr.racha_conta.view.components.AppTopBar
import br.edu.uftpr.racha_conta.viewmodel.RachaContaViewModel

@Composable
fun PessoasScreen(viewModel: RachaContaViewModel, onNavigateBack: () -> Unit) {
    val historico by viewModel.historicoPessoas.collectAsStateWithLifecycle()
    val pessoasRateio by viewModel.pessoaRateio.collectAsStateWithLifecycle()

    var mostrarDialogLimpar by rememberSaveable { mutableStateOf(false) }
    var mostrarSheet by rememberSaveable { mutableStateOf(false) }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        AppTopBar(
            title = when (pessoasRateio.size) {
                0 -> "Adicionar pessoas"
                1 -> "1 Pessoa rachando"
                else -> "${pessoasRateio.size} Pessoas rachando"
            }, onNavigateBack = onNavigateBack, actions = {
                if (pessoasRateio.isNotEmpty()) {
                    IconButton(onClick = { mostrarDialogLimpar = true }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Limpar lista")
                    }
                }
            })
    }, bottomBar = {
        if (!isLandscape || pessoasRateio.isEmpty()) {
            Button(
                onClick = { mostrarSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(52.dp)
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null)
                Spacer(Modifier.width(16.dp))
                Text("Adicionar pessoa")
            }
        }
    }) { innerPadding ->
        if (pessoasRateio.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Nenhuma pessoa no rateio ainda.\nToque em \"Adicionar pessoa\" para começar.",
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
            ) {
                items(pessoasRateio, key = { it.id }) { pessoa ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = 8.dp, horizontal = 16.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = pessoa.nome,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = { viewModel.removerPessoa(pessoa) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remover ${pessoa.nome}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }

                if (isLandscape) {
                    item {
                        Button(
                            onClick = { mostrarSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .height(52.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null)
                            Spacer(Modifier.width(16.dp))
                            Text("Adicionar pessoa")
                        }
                    }
                }
            }
        }
    }
    if (mostrarSheet) {
        CadastrarPessoaSheet(
            historico = historico,
            onDismiss = { mostrarSheet = false },
            onCadastrar = { viewModel.cadastrarPessoa(it) })
    }

    if (mostrarDialogLimpar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogLimpar = false },
            title = { Text("Limpar participantes?") },
            text = { Text("Isso remove todas as pessoas do rateio atual (e as despesas individuais delas). O histórico de sugestões será mantido.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.limparPessoasRateio()
                    mostrarDialogLimpar = false
                }) {
                    Text("Limpar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogLimpar = false }) {
                    Text("Cancelar")
                }
            })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastrarPessoaSheet(
    historico: List<PessoaHistorico>, onDismiss: () -> Unit, onCadastrar: (String) -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    var nome by rememberSaveable { mutableStateOf("") }

    val sugestoes = remember(nome, historico) {
        if (nome.isBlank()) emptyList()
        else historico.filter { it.nome.contains(nome.trim(), ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Adicionar pessoa", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nome") },
                placeholder = { Text("Digite o nome") },
                singleLine = true
            )

            if (sugestoes.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 168.dp)
                ) {
                    items(sugestoes, key = { it.id }) { pessoa ->
                        ListItem(leadingContent = {
                            Icon(Icons.Default.History, contentDescription = null)
                        }, modifier = Modifier.clickable {
                            nome = pessoa.nome
                        }) {
                            Text(pessoa.nome)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    onCadastrar(nome)
                    nome = ""
                    onDismiss()
                }, enabled = nome.isNotBlank(), modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Cadastrar")
            }
        }
    }
}