package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.StoreSettingsEntity

@Composable
fun AdminSettingsTab(
    settings: StoreSettingsEntity,
    onSavePaymentNumbers: (String, String, String, String, (Result<Unit>) -> Unit) -> Unit,
    onSaveStoreContent: (String, String, String, String, String, String, (Result<Unit>) -> Unit) -> Unit,
    onSaveGatewayConfig: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onChangeAdminPin: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onNotify: (String) -> Unit
) {
    var mpesaNumber by remember(settings.mpesaNumber) { mutableStateOf(settings.mpesaNumber) }
    var mpesaName by remember(settings.mpesaAccountName) { mutableStateOf(settings.mpesaAccountName) }
    var emolaNumber by remember(settings.emolaNumber) { mutableStateOf(settings.emolaNumber) }
    var emolaName by remember(settings.emolaAccountName) { mutableStateOf(settings.emolaAccountName) }

    var storeTitle by remember(settings.storeTitle) { mutableStateOf(settings.storeTitle) }
    var storeSubtitle by remember(settings.storeSubtitle) { mutableStateOf(settings.storeSubtitle) }
    var heroHeadline by remember(settings.heroHeadline) { mutableStateOf(settings.heroHeadline) }
    var heroDesc by remember(settings.heroDescription) { mutableStateOf(settings.heroDescription) }
    var announcement by remember(settings.announcementBanner) { mutableStateOf(settings.announcementBanner) }
    var supportContact by remember(settings.supportContact) { mutableStateOf(settings.supportContact) }

    var gatewayUrl by remember(settings.autoVerifyEndpointUrl) { mutableStateOf(settings.autoVerifyEndpointUrl) }
    var merchantId by remember(settings.autoVerifyMerchantId) { mutableStateOf(settings.autoVerifyMerchantId) }

    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Payment Numbers Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Números de Recebimento do Administrador",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Atualizados imediatamente na página de pagamento dos clientes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = mpesaNumber,
                        onValueChange = { mpesaNumber = it },
                        label = { Text("Número M-Pesa (84/85)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("admin_mpesa_input")
                    )
                    OutlinedTextField(
                        value = mpesaName,
                        onValueChange = { mpesaName = it },
                        label = { Text("Nome titular M-Pesa") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = emolaNumber,
                        onValueChange = { emolaNumber = it },
                        label = { Text("Número e-Mola (86/87)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("admin_emola_input")
                    )
                    OutlinedTextField(
                        value = emolaName,
                        onValueChange = { emolaName = it },
                        label = { Text("Nome titular e-Mola") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSavePaymentNumbers(mpesaNumber, mpesaName, emolaNumber, emolaName) { res ->
                                res.onSuccess { onNotify("Números M-Pesa e e-Mola atualizados na loja!") }
                                    .onFailure { onNotify(it.localizedMessage ?: "Número inválido.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_payment_numbers_button")
                    ) {
                        Text("Guardar Números de Pagamento")
                    }
                }
            }
        }

        // Site Content Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Conteúdos do Site / Loja", style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = storeTitle,
                        onValueChange = { storeTitle = it },
                        label = { Text("Título da Loja") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeSubtitle,
                        onValueChange = { storeSubtitle = it },
                        label = { Text("Subtítulo / Etiqueta") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = heroHeadline,
                        onValueChange = { heroHeadline = it },
                        label = { Text("Título Principal (Hero)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = heroDesc,
                        onValueChange = { heroDesc = it },
                        label = { Text("Descrição da Loja") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = announcement,
                        onValueChange = { announcement = it },
                        label = { Text("Aviso / Banner informativo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = supportContact,
                        onValueChange = { supportContact = it },
                        label = { Text("Contacto de Suporte") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSaveStoreContent(
                                storeTitle, storeSubtitle, heroHeadline, heroDesc, announcement, supportContact
                            ) { res ->
                                res.onSuccess { onNotify("Conteúdos da loja atualizados!") }
                                    .onFailure { onNotify(it.localizedMessage ?: "Erro ao guardar.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar Conteúdos da Loja")
                    }
                }
            }
        }

        // Honest Automatic Payment Integration Card
        item {
            val isConfigured = settings.autoVerifyEndpointUrl.startsWith("https://", ignoreCase = true)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Integração Automática M-Pesa & e-Mola (HTTPS)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (isConfigured) {
                                "Endpoint HTTPS configurado: o servidor será consultado automaticamente no checkout."
                            } else {
                                "Estado atual: Confirmação Manual Ativa. Para ativar confirmação automática oficial são necessários:\n" +
                                    "1. Conta Comercial / Aprovação KYC na Vodacom M-Pesa Open API e/ou Movitel e-Mola API.\n" +
                                    "2. Credenciais oficiais no servidor (MPESA_API_KEY, MPESA_PUBLIC_KEY, MPESA_SERVICE_PROVIDER_CODE, EMOLA_PARTNER_ID, EMOLA_API_KEY).\n" +
                                    "3. Um servidor backend HTTPS próprio que assina pedidos com RSA/Bearer, recebe webhooks oficiais e devolve { \"verified\": true, \"status\": \"CONFIRMED\" } (nunca guarde chaves privadas na app Android)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = gatewayUrl,
                        onValueChange = { gatewayUrl = it },
                        label = { Text("URL HTTPS de Validação no Servidor (opcional)") },
                        placeholder = { Text("https://api.seudominio.mz/payments/verify") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = merchantId,
                        onValueChange = { merchantId = it },
                        label = { Text("Código Público do Comerciante / Service Provider") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSaveGatewayConfig(gatewayUrl, merchantId) { res ->
                                res.onSuccess { onNotify("Configuração HTTPS guardada!") }
                                    .onFailure { onNotify(it.localizedMessage ?: "URL inválida.") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar Endpoint HTTPS")
                    }
                }
            }
        }

        // Change Admin PIN
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Segurança do Administrador", style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { currentPin = it },
                        label = { Text("PIN atual") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it },
                        label = { Text("Novo PIN (mínimo 6 caracteres)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onChangeAdminPin(currentPin, newPin) { res ->
                                res.onSuccess {
                                    currentPin = ""
                                    newPin = ""
                                    onNotify("PIN de administrador atualizado!")
                                }.onFailure {
                                    onNotify(it.localizedMessage ?: "Erro ao alterar PIN.")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Atualizar PIN de Acesso")
                    }
                }
            }
        }
    }
}
