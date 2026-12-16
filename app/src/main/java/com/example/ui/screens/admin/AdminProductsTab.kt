package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.data.repository.DigitalFileManager
import com.example.ui.components.CategoryBadge
import com.example.ui.components.ProductCoverImage
import com.example.ui.components.copyToClipboard
import com.example.ui.util.Formatters

@Composable
fun AdminProductsTab(
    products: List<ProductEntity>,
    onSaveProduct: (
        existingId: String?,
        title: String,
        description: String,
        category: ProductCategory,
        priceMzn: Long,
        coverType: String,
        coverUri: String,
        fileName: String,
        fileUri: String,
        fileSizeLabel: String,
        isPublished: Boolean,
        onResult: (Result<ProductEntity>) -> Unit
    ) -> Unit,
    onTogglePublished: (String, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onImportImage: (Uri, (Result<String>) -> Unit) -> Unit,
    onImportDigitalFile: (Uri, (Result<DigitalFileManager.CopiedDigitalFile>) -> Unit) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var showEditor by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<ProductEntity?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Catálogo Digital (${products.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Qualquer criação, edição ou ocultação aparece imediatamente na loja.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingProduct = null
                        showEditor = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("admin_add_product_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Novo")
                }
            }
        }

        items(products, key = { it.id }) { product ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductCoverImage(
                            product = product,
                            modifier = Modifier.size(72.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CategoryBadge(category = product.category)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (product.isPublished) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = if (product.isPublished) "PUBLICADO" else "OCULTO",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (product.isPublished) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(text = product.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${Formatters.formatMzn(product.priceMzn)} • ${product.fileName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                editingProduct = product
                                showEditor = true
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Editar")
                        }
                        OutlinedButton(
                            onClick = { onTogglePublished(product.id, !product.isPublished) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (product.isPublished) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (product.isPublished) "Ocultar" else "Publicar")
                        }
                        IconButton(
                            onClick = {
                                copyToClipboard(context, "Link Produto", product.shareableUrl())
                                onNotify("Link exclusivo copiado!")
                            }
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar link")
                        }
                        IconButton(onClick = { deleteCandidate = product }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Apagar produto",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ProductEditorDialog(
            initial = editingProduct,
            onDismiss = { showEditor = false },
            onSaveProduct = { title, desc, cat, price, coverType, coverUri, fileName, fileUri, fileSize, published, onDone ->
                onSaveProduct(
                    editingProduct?.id,
                    title, desc, cat, price, coverType, coverUri, fileName, fileUri, fileSize, published
                ) { res ->
                    if (res.isSuccess) {
                        showEditor = false
                        onNotify(if (editingProduct == null) "Produto criado na loja!" else "Produto atualizado!")
                    }
                    onDone(res)
                }
            },
            onImportImage = onImportImage,
            onImportDigitalFile = onImportDigitalFile
        )
    }

    if (deleteCandidate != null) {
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Apagar produto?") },
            text = { Text("Tem a certeza que pretende apagar permanentemente \"${deleteCandidate!!.title}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(deleteCandidate!!.id)
                        deleteCandidate = null
                    }
                ) {
                    Text("Apagar")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ProductEditorDialog(
    initial: ProductEntity?,
    onDismiss: () -> Unit,
    onSaveProduct: (
        title: String,
        description: String,
        category: ProductCategory,
        priceMzn: Long,
        coverType: String,
        coverUri: String,
        fileName: String,
        fileUri: String,
        fileSizeLabel: String,
        isPublished: Boolean,
        onDone: (Result<ProductEntity>) -> Unit
    ) -> Unit,
    onImportImage: (Uri, (Result<String>) -> Unit) -> Unit,
    onImportDigitalFile: (Uri, (Result<DigitalFileManager.CopiedDigitalFile>) -> Unit) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: ProductCategory.EBOOK) }
    var priceText by remember { mutableStateOf(initial?.priceMzn?.toString() ?: "") }
    var coverType by remember {
        mutableStateOf(
            initial?.coverType ?: when (category) {
                ProductCategory.EBOOK -> "DRAWABLE_EBOOK"
                ProductCategory.COURSE -> "DRAWABLE_COURSE"
                ProductCategory.DIGITAL_FILE -> "DRAWABLE_FILE"
            }
        )
    }
    var coverUri by remember { mutableStateOf(initial?.coverUri ?: "") }
    var fileName by remember { mutableStateOf(initial?.fileName ?: "") }
    var fileUri by remember { mutableStateOf(initial?.fileUri ?: "") }
    var fileSizeLabel by remember { mutableStateOf(initial?.fileSizeLabel ?: "Digital") }
    var isPublished by remember { mutableStateOf(initial?.isPublished ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportImage(uri) { res ->
                res.onSuccess { path ->
                    coverType = "LOCAL_FILE"
                    coverUri = path
                }.onFailure {
                    errorMsg = it.localizedMessage ?: "Erro ao importar imagem."
                }
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportDigitalFile(uri) { res ->
                res.onSuccess { copied ->
                    fileName = copied.displayName
                    fileUri = copied.absolutePath
                    fileSizeLabel = copied.sizeLabel
                }.onFailure {
                    errorMsg = it.localizedMessage ?: "Erro ao anexar ficheiro."
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Novo Produto Digital" else "Editar Produto") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Título *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("editor_title_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProductCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                if (coverType.startsWith("DRAWABLE_")) {
                                    coverType = when (cat) {
                                        ProductCategory.EBOOK -> "DRAWABLE_EBOOK"
                                        ProductCategory.COURSE -> "DRAWABLE_COURSE"
                                        ProductCategory.DIGITAL_FILE -> "DRAWABLE_FILE"
                                    }
                                }
                            },
                            label = { Text(cat.labelPt) }
                        )
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() }; errorMsg = null },
                    label = { Text("Preço (Meticais - MT) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("editor_price_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMsg = null },
                    label = { Text("Descrição *") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("editor_desc_input")
                )

                // Cover picker (Photo Picker - zero storage permissions)
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (coverType == "LOCAL_FILE") "Capa Selecionada (Alterar)" else "Escolher Capa da Galeria")
                }

                OutlinedTextField(
                    value = if (coverType == "URL") coverUri else "",
                    onValueChange = {
                        if (it.isNotBlank()) {
                            coverType = "URL"
                            coverUri = it
                        }
                    },
                    label = { Text("Ou URL HTTPS da imagem (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Digital deliverable attachment
                OutlinedButton(
                    onClick = { filePicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (fileName.isNotBlank()) "Ficheiro: $fileName" else "Anexar Ficheiro Digital (PDF, ZIP, MP4...)")
                }

                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text("Nome do ficheiro de entrega") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = if (fileUri.startsWith("https://")) fileUri else "",
                    onValueChange = { if (it.isNotBlank()) fileUri = it },
                    label = { Text("Ou link HTTPS externo do ficheiro (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Publicado na loja", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    onSaveProduct(
                        title,
                        description,
                        category,
                        price,
                        coverType,
                        coverUri,
                        fileName,
                        fileUri,
                        fileSizeLabel,
                        isPublished
                    ) { res ->
                        res.onFailure { errorMsg = it.localizedMessage }
                    }
                },
                modifier = Modifier.testTag("editor_save_product_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
