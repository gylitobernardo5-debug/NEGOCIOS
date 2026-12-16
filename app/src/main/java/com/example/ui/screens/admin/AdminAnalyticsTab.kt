package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderEntity
import com.example.data.model.StoreAnalytics
import com.example.data.model.StoreSettingsEntity
import com.example.ui.components.OrderStatusChip
import com.example.ui.theme.ConfirmedEmerald
import com.example.ui.theme.PendingAmber
import com.example.ui.util.Formatters

@Composable
fun AdminAnalyticsTab(
    analytics: StoreAnalytics,
    orders: List<OrderEntity>,
    settings: StoreSettingsEntity,
    onSavePromoCounter: (enabled: Boolean, label: String, value: Long, onDone: (Result<Unit>) -> Unit) -> Unit,
    onNotify: (String) -> Unit
) {
    var promoEnabled by remember(settings.promoCounterEnabled) { mutableStateOf(settings.promoCounterEnabled) }
    var promoLabel by remember(settings.promoCounterLabel) { mutableStateOf(settings.promoCounterLabel) }
    var promoValueText by remember(settings.promoCounterValue) { mutableStateOf(settings.promoCounterValue.toString()) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Receitas & Vendas Reais Confirmadas",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Apenas encomendas com estado CONFIRMED contam para as receitas e compras.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    title = "Receita Confirmada",
                    value = Formatters.formatMzn(analytics.totalRevenueMzn),
                    accentColor = ConfirmedEmerald,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "Vendas Confirmadas",
                    value = analytics.confirmedSalesCount.toString(),
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    title = "Encomendas Pendentes",
                    value = analytics.pendingOrdersCount.toString(),
                    accentColor = PendingAmber,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "M-Pesa / e-Mola (Conf.)",
                    value = "${analytics.mpesaConfirmedCount} / ${analytics.emolaConfirmedCount}",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Best Sellers
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Produtos Mais Vendidos (Confirmados)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (analytics.bestSellers.isEmpty()) {
                        Text(
                            text = "Nenhuma venda confirmada registada ainda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        analytics.bestSellers.forEachIndexed { idx, stat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${stat.productTitle}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${stat.confirmedUnits} unidade(s) • ${stat.category.labelPt}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = Formatters.formatMzn(stat.confirmedRevenueMzn),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ConfirmedEmerald
                                )
                            }
                        }
                    }
                }
            }
        }

        // Separate Promotional Counter Config
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Contador Promocional (Separado)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Exibido na loja apenas para fins promocionais. Nunca altera os dados reais acima.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = promoEnabled,
                            onCheckedChange = { promoEnabled = it },
                            modifier = Modifier.testTag("promo_counter_switch")
                        )
                    }

                    OutlinedTextField(
                        value = promoLabel,
                        onValueChange = { promoLabel = it },
                        label = { Text("Legenda na loja") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = promoValueText,
                        onValueChange = { promoValueText = it.filter { c -> c.isDigit() } },
                        label = { Text("Número promocional") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val parsed = promoValueText.toLongOrNull() ?: 0L
                            onSavePromoCounter(promoEnabled, promoLabel, parsed) { res ->
                                res.onSuccess { onNotify("Contador promocional guardado!") }
                                    .onFailure { onNotify(it.localizedMessage ?: "Erro ao guardar.") }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_promo_counter_button")
                    ) {
                        Text("Guardar Contador Promocional")
                    }
                }
            }
        }

        // Payment History Header
        item {
            Text(
                text = "Histórico de Pagamentos (${orders.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (orders.isEmpty()) {
            item {
                Text(
                    text = "Ainda não existem transações registadas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(orders, key = { it.id }) { order ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${order.orderCode} • ${Formatters.formatMzn(order.amountMzn)}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            OrderStatusChip(status = order.status)
                        }
                        Text(
                            text = "${order.productTitle} — ${order.paymentMethod.displayName} (Ref: ${order.transactionReference})",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Cliente: ${order.customerName} (${order.customerPhone}) • ${Formatters.formatDateTime(order.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}
