package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.CommentEntity
import com.example.data.model.CommentStatus
import com.example.data.model.ProductEntity
import com.example.ui.components.StarRatingDisplay
import com.example.ui.util.Formatters

@Composable
fun AdminModerationTab(
    comments: List<CommentEntity>,
    products: List<ProductEntity>,
    onReplyAsAdmin: (productId: String, parentCommentId: String, content: String, onDone: (Result<Unit>) -> Unit) -> Unit,
    onSetVisibility: (String, CommentStatus) -> Unit,
    onDeleteComment: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val productsById = remember(products) { products.associateBy { it.id } }
    var replyTarget by remember { mutableStateOf<CommentEntity?>(null) }
    var replyText by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Moderação de Comentários (${comments.size})",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Responda oficialmente aos clientes, oculte ou apague comentários inadequados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (comments.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ainda não existem comentários publicados pelos clientes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(comments, key = { it.id }) { comment ->
                val productName = productsById[comment.productId]?.title ?: "Produto"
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${comment.authorName} • $productName",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = Formatters.formatDateTime(comment.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (comment.status == CommentStatus.PUBLISHED) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.errorContainer
                                }
                            ) {
                                Text(
                                    text = comment.status.labelPt.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (comment.rating in 1..5) {
                            StarRatingDisplay(rating = comment.rating.toDouble())
                        }

                        Text(text = comment.content, style = MaterialTheme.typography.bodyMedium)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    replyTarget = comment
                                    replyText = ""
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Responder")
                            }
                            OutlinedButton(
                                onClick = {
                                    val next = if (comment.status == CommentStatus.PUBLISHED) {
                                        CommentStatus.HIDDEN
                                    } else {
                                        CommentStatus.PUBLISHED
                                    }
                                    onSetVisibility(comment.id, next)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (comment.status == CommentStatus.PUBLISHED) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (comment.status == CommentStatus.PUBLISHED) "Ocultar" else "Mostrar")
                            }
                            IconButton(onClick = { onDeleteComment(comment.id) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Apagar comentário",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (replyTarget != null) {
        val target = replyTarget!!
        AlertDialog(
            onDismissRequest = { replyTarget = null },
            title = { Text("Responder como Administrador") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Em resposta a ${target.authorName}: \"${target.content}\"",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text("Resposta oficial") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReplyAsAdmin(target.productId, target.parentCommentId ?: target.id, replyText) { res ->
                            res.onSuccess {
                                replyTarget = null
                                onNotify("Resposta oficial publicada!")
                            }.onFailure {
                                onNotify(it.localizedMessage ?: "Erro ao responder.")
                            }
                        }
                    }
                ) {
                    Text("Publicar Resposta")
                }
            },
            dismissButton = {
                TextButton(onClick = { replyTarget = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
