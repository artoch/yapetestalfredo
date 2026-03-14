package com.yape.securedocs.presentation.ui.screens

import android.graphics.BitmapFactory
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.yape.securedocs.domain.model.DocumentType
import com.yape.securedocs.util.BiometricPromptManager
import com.yape.securedocs.presentation.ui.components.PdfViewer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailScreen(
    documentId: String,
    onNavigateBack: () -> Unit,
    viewModel: DocumentDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var isFullscreen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    DisposableEffect(Unit) {
        activity?.window?.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            viewModel.cleanupAndClose()
        }
    }

    val biometricManager = remember { activity?.let { BiometricPromptManager(it) } }
    
    LaunchedEffect(documentId) {
        viewModel.loadDocumentAndLogs(documentId)
        biometricManager?.showBiometricPrompt(
            title = "Autenticación Requerida",
            description = "Confirma tu identidad para ver el documento seguro."
        )
    }

    LaunchedEffect(biometricManager) {
        biometricManager?.promptResults?.collect { result ->
            when (result) {
                is BiometricPromptManager.BiometricResult.AuthenticationSuccess,
                is BiometricPromptManager.BiometricResult.HardwareUnavailable,
                is BiometricPromptManager.BiometricResult.FeatureUnavailable,
                is BiometricPromptManager.BiometricResult.AuthenticationNotSet -> {
                    viewModel.documentAuthenticated()
                }
                is BiometricPromptManager.BiometricResult.AuthenticationError -> {
                    onNavigateBack()
                }
                else -> {
                    // Stay or handle failed auth attempts (e.g show retry)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            AnimatedVisibility(
                visible = !isFullscreen,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                TopAppBar(
                    title = { Text(uiState.document?.name ?: "Detalle", color = MaterialTheme.colorScheme.onPrimary) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack, 
                                contentDescription = "Regresar",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            viewModel.removeDocument()
                            onNavigateBack()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Delete, 
                                contentDescription = "Eliminar Documento",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    )
                )
            }
        }
    ) { padding ->
        val animatedPaddingTop by animateDpAsState(
            targetValue = if (isFullscreen) 0.dp else padding.calculateTopPadding(),
            animationSpec = tween(durationMillis = 300)
        )
        val animatedPaddingBottom by animateDpAsState(
            targetValue = if (isFullscreen) 0.dp else padding.calculateBottomPadding(),
            animationSpec = tween(durationMillis = 300)
        )
        if (uiState.isLoading || !uiState.isAuthenticated) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = animatedPaddingTop, bottom = animatedPaddingBottom)
                    .animateContentSize()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    val file = uiState.decryptedFile
                    val doc = uiState.document
                    
                    if (file != null && doc != null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (doc.type == DocumentType.IMAGE) {
                                var scale by remember { mutableStateOf(1f) }
                                var offsetX by remember { mutableStateOf(0f) }
                                var offsetY by remember { mutableStateOf(0f) }
                                
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(file)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Documento Seguro",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer(
                                                scaleX = scale,
                                                scaleY = scale,
                                                translationX = offsetX,
                                                translationY = offsetY
                                            )
                                            .pointerInput(Unit) {
                                                detectTransformGestures { _, pan, zoom, _ ->
                                                    scale = (scale * zoom).coerceIn(1f, 5f)
                                                    offsetX += pan.x
                                                    offsetY += pan.y
                                                }
                                            }
                                    )
                                    
                                    Text(
                                        text = "Ubicación: ${doc.locationName ?: "Desconocida"}",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .graphicsLayer(rotationZ = -45f)
                                    )
                                }
                            } else if (doc.type == DocumentType.PDF) {
                                PdfViewer(file = file)
                            }

                            // Fullscreen Toggle Button
                            IconButton(
                                onClick = { isFullscreen = !isFullscreen },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), shape = MaterialTheme.shapes.small)
                            ) {
                                Icon(
                                    imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                    contentDescription = "Pantalla Completa",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
                
                AnimatedVisibility(
                    visible = !isFullscreen,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        Text(
                            "Accesos recientes:", 
                            modifier = Modifier.padding(16.dp), 
                            fontWeight = FontWeight.Bold
                        )
                        LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                            items(uiState.accessLogs) { log ->
                                val dateString = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(log.accessTime))
                                ListItem(
                                    headlineContent = { Text("App abrió el documento") },
                                    supportingContent = { Text(dateString) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
