package br.edu.uftpr.racha_conta.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.uftpr.racha_conta.model.entity.PessoasRateio
import br.edu.uftpr.racha_conta.utils.converterBrl
import br.edu.uftpr.racha_conta.utils.toBrl
import br.edu.uftpr.racha_conta.view.components.AppTopBar
import br.edu.uftpr.racha_conta.viewmodel.RachaContaViewModel
import kotlinx.coroutines.launch


@Composable
fun DespesasScreen(viewModel: RachaContaViewModel, onNavigateBack: () -> Unit) {
    var valor by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue("0,00", TextRange(4)))
    }
    var despesaCompartilhada by rememberSaveable { mutableStateOf(false) }
    val pessoas by viewModel.pessoaRateio.collectAsStateWithLifecycle()
    val despesas by viewModel.despesas.collectAsStateWithLifecycle()
    var pessoaSelecionadaId by rememberSaveable { mutableStateOf<Int?>(null) }
    val pessoaSelecionada = pessoas.find { it.id == pessoaSelecionadaId }
    val valorDouble = (valor.text.filter { it.isDigit() }.toLongOrNull() ?: 0L) / 100.0
    val podeSalvar = valorDouble > 0.0 && (despesaCompartilhada || pessoaSelecionada != null)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        AppTopBar("Registro de Despesas", onNavigateBack = onNavigateBack)
    }, snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = valor,
                        onValueChange = { novoValor ->
                            val formatado = converterBrl(novoValor.text)
                            valor = TextFieldValue(
                                text = formatado, selection = TextRange(formatado.length)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Valor") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        prefix = { Text("R$ ") },
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { despesaCompartilhada = !despesaCompartilhada }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = despesaCompartilhada, onCheckedChange = null
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Despesa compartilhada")
                    }

                    QuemPagaDropDown(
                        pessoas = pessoas,
                        pessoaSelecionada = pessoaSelecionada,
                        enabled = !despesaCompartilhada,
                        onPessoaSelected = { pessoaSelecionadaId = it.id })

                    Button(
                        enabled = podeSalvar,
                        onClick = {
                            viewModel.adicionarDespesa(
                                valor = valorDouble,
                                compartilhada = despesaCompartilhada,
                                pagadorId = pessoaSelecionada?.id
                            )
                            valor = TextFieldValue("0,00", TextRange(4))
                            pessoaSelecionadaId = null
                            scope.launch {
                                snackbarHostState.showSnackbar("Despesa adicionada!")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text("Adicionar despesa")
                    }

                }
            }
            if (despesas.isNotEmpty()) {
                item {
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Despesas lançadas (${despesas.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                items(despesas, key = { it.id }) { despesa ->
                    val quemPagou = if (despesa.compartilhada) {
                        "Compartilhada"
                    } else {
                        pessoas.find { it.id == despesa.pagadorId }?.nome ?: "Individual"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = if (despesa.compartilhada) Icons.Default.Groups else Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = despesa.valor.toBrl(),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = quemPagou,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(onClick = { viewModel.removerDespesa(despesa) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remover despesa",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun QuemPagaDropDown(
    pessoas: List<PessoasRateio>,
    pessoaSelecionada: PessoasRateio?,
    enabled: Boolean,
    onPessoaSelected: (PessoasRateio) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled, onExpandedChange = { if (enabled) expanded = it }) {
        OutlinedTextField(
            value = if (enabled) (pessoaSelecionada?.nome ?: "") else "Dividindo entre todos",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Quem paga?") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled
                )
        )

        ExposedDropdownMenu(
            expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
            if (pessoas.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Nenhuma pessoa rachando") },
                    onClick = { expanded = false },
                    enabled = false
                )
            } else {
                pessoas.forEach { pessoa ->
                    DropdownMenuItem(text = { Text(pessoa.nome) }, onClick = {
                        onPessoaSelected(pessoa)
                        expanded = false
                    })
                }
            }
        }
    }
}