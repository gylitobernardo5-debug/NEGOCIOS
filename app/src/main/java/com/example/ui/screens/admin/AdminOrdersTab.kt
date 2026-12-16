package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.ui.components.OrderStatusChip
import com.example.ui.theme.ConfirmedEmerald
import com.example.ui.util.Formatters

@Composable
fun AdminOrdersTab(
    orders: List<OrderEntity>,
    onConfirmOrder: (orderId: String, note: String) -> Unit,
    onRejectOrder: (orderId: String, reason: String) -> Unit
) {
    var statusFilter by remember { mutableStateOf<OrderStatus?>(OrderStatus.PENDING) }
    var dialogOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var dialogActionConfirm by remember { mutableStateOf(true) }
    var actionNote by remember { mutableStateOf("") }

    val filtered = remember(orders, statusFilter) {
        if (statusFilter == null) orders else orders.filter { it.status == statusFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Validação de Encomendas",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Confirme manualmente após verificar a transferência real no seu M-Pesa / e-Mola.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = statusFilter == OrderStatus.PENDING,
                    onClick = { statusFilter = OrderStatus.PENDING },
                    label = { Text("Pendentes (${orders.count { it.status == OrderStatus.PENDING }})") }
                )
                FilterChip(
                    selected = statusFilter == OrderStatus.CONFIRMED,
                    onClick = { statusFilter = OrderStatus.CONFIRMED },
                    label = { Text("Confirmadas (${orders.count { it.status == OrderStatus.CONFIRMED }})") }
                )
                FilterChip(
                    selected = statusFilter == OrderStatus.REJECTED,
                    onClick = { statusFilter = OrderStatus.REJECTED },
                    label = { Text("Rejeitadas (${orders.count { it.status == OrderStatus.REJECTED }})") }
                )
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { statusFilter = null },
                    label = { Text("Todas (${orders.size})") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nenhuma encomenda nesta categoria.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${order.orderCode} • ${Formatters.formatMzn(order.amountMzn)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OrderStatusChip(status = order.status)
                        }

                        Text(text = order.productTitle, style = MaterialTheme.typography.titleSmall)

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Método: ${order.paymentMethod.displayName} -> ${order.destinationNumber}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Referência SMS: ${order.transactionReference}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Cliente: ${order.customerName} • Tel: ${order.customerPhone}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (order.customerEmail.isNotBlank()) {
                                    Text(
                                        text = "E-mail: ${order.customerEmail}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    text = "Submetido: ${Formatters.formatDateTime(order.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = order.verificationNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (order.status != OrderStatus.CONFIRMED) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        dialogOrder = order
                                        dialogActionConfirm = true
                                        actionNote = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ConfirmedEmerald),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_confirm_order_${order.orderCode}")
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Confirmar")
                                }
                                if (order.status == OrderStatus.PENDING) {
                                    OutlinedButton(
                                        onClick = {
                                            dialogOrder = order
                                            dialogActionConfirm = false
                                            actionNote = ""
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_reject_order_${order.orderCode}")
                                    ) {
                                        Icon(Icons.Filled.Cancel, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Rejeitar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (dialogOrder != null) {
        val target = dialogOrder!!
        AlertDialog(
            onDismissRequest = { dialogOrder = null },
            title = {
                Text(if (dialogActionConfirm) "Confirmar Pagamento ${target.orderCode}" else "Rejeitar ${target.orderCode}")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (dialogActionConfirm) {
                            "Confirma que recebeu ${Formatters.formatMzn(target.amountMzn)} via ${target.paymentMethod.displayName} com a referência ${target.transactionReference}? Isto vai liberar o produto digital ao cliente."
                        } else {
                            "Indique o motivo da rejeição para registo do cliente:"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = actionNote,
                        onValueChange = { actionNote = it },
                        label = { Text(if (dialogActionConfirm) "Nota (opcional)" else "Motivo da rejeição") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dialogActionConfirm) {
                            onConfirmOrder(target.id, actionNote)
                        } else {
                            onRejectOrder(target.id, actionNote)
                        }
                        dialogOrder = null
                    }
                ) {
                    Text(if (dialogActionConfirm) "Confirmar e Liberar" else "Rejeitar Encomenda")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogOrder = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
