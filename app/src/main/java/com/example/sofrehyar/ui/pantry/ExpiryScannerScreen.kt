package com.example.sofrehyar.ui.pantry

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.sofrehyar.core.network.RetrofitClient
import com.example.sofrehyar.core.util.JalaliDateUtils
import com.example.sofrehyar.core.util.toFaDigits
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText
import java.io.ByteArrayOutputStream
import java.util.Calendar
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

private val CameraBg = Color(0xFF2C201C)
private val CameraCard = Color(0xFF3A2B26)
private val CameraBtn = Color(0xFF4A3832)

@Composable
fun ExpiryScannerScreen(
    pantryItemId: Long? = null,
    onBackClick: () -> Unit,
    onCaptureClick: () -> Unit = {},
    onFlashToggle: (Boolean) -> Unit = {},
    onGalleryPickClick: () -> Unit = {},
    onDateScanned: (Long) -> Unit = {},
    onContinueClick: (Long?) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val pantryApi = remember(context) { RetrofitClient.getPantryApiService(context) }
    var scanError by remember { mutableStateOf<String?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }

    var scannedDateMillis by remember { mutableStateOf<Long?>(null) }
    var scannedDateText by remember { mutableStateOf<String?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var isFlashOn by remember { mutableStateOf(false) }

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var showConfirmScreen by remember { mutableStateOf(false) }

    if (showConfirmScreen) {
        val defaultCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 60) }
        val millis = scannedDateMillis ?: defaultCal.timeInMillis
        val initialJalali = scannedDateText ?: JalaliDateUtils.formatDate(millis).toFaDigits()
        val initialGregorian = JalaliDateUtils.formatMillisToIsoDate(millis)

        ExpiryConfirmScreen(
            previewBitmap = capturedBitmap,
            initialJalali = initialJalali,
            initialGregorian = initialGregorian,
            onBackClick = {
                showConfirmScreen = false
            },
            onConfirm = { jalali, gregorian ->
                val millisFromJalali = JalaliDateUtils.parseJalaliStringToMillis(jalali)
                val millisFromGregorian = try {
                    val cleanG = JalaliDateUtils.convertPersianToEnglishDigits(gregorian.trim())
                    val parts = cleanG.split("-", "/", ".").mapNotNull { it.toIntOrNull() }
                    if (parts.size == 3) {
                        val (y, m, d) = if (parts[0] > 1000) Triple(parts[0], parts[1], parts[2]) else Triple(parts[2], parts[1], parts[0])
                        val cal = Calendar.getInstance().apply {
                            set(y, m - 1, d, 12, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        cal.timeInMillis
                    } else null
                } catch (_: Exception) {
                    null
                }

                val finalMillis = millisFromJalali ?: millisFromGregorian ?: millis
                onContinueClick(finalMillis)
            },
            onRescan = {
                capturedBitmap = null
                scannedDateMillis = null
                scannedDateText = null
                showConfirmScreen = false
            },
        )
        return
    }

    fun analyzeWithBackend(bitmap: Bitmap) {
        if (pantryItemId == null) {
            isAnalyzing = false
            scanError = "برای اسکن، ابتدا کالا باید در یخچال ثبت شده باشد؛ سپس از صفحه ویرایش همان کالا اسکن کنید."
            return
        }
        coroutineScope.launch {
            isAnalyzing = true
            scanError = null
            try {
                val maxDimension = 1600
                val scale = minOf(1f, maxDimension.toFloat() / maxOf(bitmap.width, bitmap.height))
                val uploadBitmap = if (scale < 1f) {
                    Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
                } else {
                    bitmap
                }
                val output = ByteArrayOutputStream()
                uploadBitmap.compress(Bitmap.CompressFormat.JPEG, 82, output)
                val requestBody = output.toByteArray().toRequestBody("image/jpeg".toMediaType())
                val imagePart = MultipartBody.Part.createFormData("image", "expiry.jpg", requestBody)
                val response = pantryApi.scanExpiry(pantryItemId, imagePart)
                if (response.isSuccessful) {
                    val rawDate = response.body()?.expiryDate?.trim()
                    val parsedMillis = rawDate?.let { parseOcrDateToMillis(it) }
                    if (parsedMillis != null) {
                        scannedDateMillis = parsedMillis
                        scannedDateText = JalaliDateUtils.formatDate(parsedMillis).toFaDigits()
                        onDateScanned(parsedMillis)
                    } else {
                        val candidates = response.body()?.dateCandidates.orEmpty().joinToString("، ")
                        scanError = if (candidates.isNotBlank()) {
                            "تاریخ قطعی تشخیص داده نشد. تاریخ‌های خوانده‌شده: $candidates؛ لطفاً دستی وارد کنید."
                        } else {
                            "تاریخی از تصویر تشخیص داده نشد. عکس واضح‌تری بگیرید یا تاریخ را دستی وارد کنید."
                        }
                    }
                } else {
                    scanError = when (response.code()) {
                        401 -> "نشست شما منقضی شده؛ دوباره وارد شوید."
                        404 -> "کالای انتخاب‌شده در یخچال پیدا نشد."
                        413 -> "حجم عکس بیشتر از ۵ مگابایت است."
                        422 -> "فرمت یا اطلاعات عکس معتبر نیست."
                        else -> "خطا در پردازش عکس توسط سرور (کد ${response.code()})."
                    }
                }
            } catch (e: Exception) {
                Log.e("EXPIRY_OCR", "Backend OCR failed", e)
                scanError = "ارتباط با سرور برقرار نشد. اتصال اینترنت و آدرس بک‌اند را بررسی کنید."
            } finally {
                isAnalyzing = false
            }
        }
    }

    fun capturePhoto() {
        val capture = imageCapture ?: return
        val mainExecutor = ContextCompat.getMainExecutor(context)
        isAnalyzing = true
        capture.takePicture(
            mainExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    val bitmap = imageProxy.toRotatedBitmap()
                    capturedBitmap = bitmap
                    imageProxy.close()
                    analyzeWithBackend(bitmap)
                    onCaptureClick()
                }

                override fun onError(exception: ImageCaptureException) {
                    isAnalyzing = false
                    Log.e("EXPIRY_SCANNER", "Image capture failed", exception)
                }
            },
        )
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            onGalleryPickClick()
            try {
                val bitmap = getCorrectlyOrientedBitmap(context, uri)
                if (bitmap != null) {
                    capturedBitmap = bitmap
                    isAnalyzing = true
                    analyzeWithBackend(bitmap)
                }
            } catch (e: Exception) {
                Log.e("EXPIRY_SCANNER", "Error reading image uri", e)
                isAnalyzing = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    if (!hasCameraPermission) {
        CameraPermissionDeniedScreen(
            onBackClick = onBackClick,
            onOpenSettings = {},
            onGalleryPick = { galleryLauncher.launch("image/*") },
        )
        return
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CameraBg)
                .systemBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 430.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top Camera Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = CameraBtn,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "بستن دوربین",
                                tint = SofrehColors.Paper,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Text(
                        text = "اسکن برچسب تاریخ انقضا",
                        style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Paper),
                    )

                    Surface(
                        onClick = {
                            isFlashOn = !isFlashOn
                            onFlashToggle(isFlashOn)
                            boundCamera?.cameraControl?.enableTorch(isFlashOn)
                        },
                        shape = CircleShape,
                        color = if (isFlashOn) SofrehColors.Rose else CameraBtn,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFlashOn) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                                contentDescription = "فلش",
                                tint = if (isFlashOn) SofrehColors.Ink else SofrehColors.Paper,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Camera Viewfinder & Label Guide Frame
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(CameraCard)
                            .border(2.dp, SofrehColors.Rose, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx).apply {
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                }
                                val mainExecutor = ContextCompat.getMainExecutor(ctx)
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                                cameraProviderFuture.addListener({
                                    val cameraProvider = cameraProviderFuture.get()
                                    val rotation = previewView.display?.rotation ?: Surface.ROTATION_0

                                    val preview = Preview.Builder()
                                        .setTargetRotation(rotation)
                                        .build().also {
                                            it.setSurfaceProvider(previewView.surfaceProvider)
                                        }

                                    val capture = ImageCapture.Builder()
                                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                        .setTargetRotation(rotation)
                                        .build()
                                    imageCapture = capture

                                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                                    try {
                                        cameraProvider.unbindAll()
                                        boundCamera = cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            cameraSelector,
                                            preview,
                                            capture,
                                        )
                                        boundCamera?.cameraControl?.enableTorch(isFlashOn)
                                    } catch (e: Exception) {
                                        Log.e("EXPIRY_SCANNER", "Camera binding failed", e)
                                    }
                                }, mainExecutor)

                                previewView
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        if (capturedBitmap != null) {
                            Image(
                                bitmap = capturedBitmap!!.asImageBitmap(),
                                contentDescription = "تصویر گرفته‌شده",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        // Sample Label Preview Inside Frame
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .height(130.dp)
                                .align(Alignment.Center),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 2.dp.toPx()
                                val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                                drawRoundRect(
                                    color = SofrehColors.Rose,
                                    style = Stroke(width = strokeWidth, pathEffect = dashPathEffect),
                                    cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                                )
                            }

                            if (isAnalyzing) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        color = SofrehColors.Rose,
                                        modifier = Modifier.size(32.dp),
                                        strokeWidth = 3.dp,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "در حال تحلیل هوشمند تصویر...",
                                        color = SofrehColors.Paper,
                                        fontSize = 13.sp,
                                    )
                                }
                            } else if (scannedDateText != null) {
                                Surface(
                                    color = Color(0xFF1E7E4A).copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.clickable { showConfirmScreen = true },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = SofrehColors.Paper,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "تاریخ کشف شده: ${scannedDateText.orEmpty().toFaDigits()}",
                                            color = SofrehColors.Paper,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "تاریخ تولید یا انقضای روی بسته‌بندی را داخل کادر صورتی قرار بده تا خودکار خوانده شود.",
                        style = SofrehText.Body.copy(color = SofrehColors.Paper, fontSize = 12.sp, lineHeight = 22.sp),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 280.dp),
                    )

                    scanError?.let { message ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = message,
                            color = SofrehColors.Coral,
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                        )
                    }
                }

                // Bottom Controls: Gallery + Capture Shutter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Gallery Button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { galleryLauncher.launch("image/*") },
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CameraBtn,
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoLibrary,
                                    contentDescription = "گالری",
                                    tint = SofrehColors.Paper,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Text(
                            text = "گالری",
                            style = SofrehText.Caption.copy(color = SofrehColors.Paper, fontSize = 12.sp),
                        )
                    }

                    // Shutter Capture Button
                    Box(
                        modifier = Modifier
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            onClick = {
                                if (capturedBitmap != null || scannedDateText != null) {
                                    capturedBitmap = null
                                    scannedDateMillis = null
                                    scannedDateText = null
                                } else {
                                    capturePhoto()
                                }
                            },
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(4.dp, SofrehColors.Paper),
                            modifier = Modifier.size(72.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .background(SofrehColors.Rose, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (capturedBitmap != null || scannedDateText != null) Icons.Outlined.Refresh else Icons.Outlined.PhotoCamera,
                                    contentDescription = "ثبت تصویر برچسب",
                                    tint = SofrehColors.Ink,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }

                    // Empty placeholder spacer for balance
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private fun ImageProxy.toRotatedBitmap(): Bitmap {
    val bitmap = this.toBitmap()
    val rotationDegrees = this.imageInfo.rotationDegrees
    if (rotationDegrees == 0) return bitmap
    val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

private fun parseOcrDateToMillis(raw: String): Long? {
    val normalized = JalaliDateUtils.convertPersianToEnglishDigits(raw)
    val parts = Regex("\\d{1,4}").findAll(normalized).mapNotNull { it.value.toIntOrNull() }.toList()
    if (parts.size < 3) return null
    val year: Int
    val month: Int
    val day: Int
    if (parts[0] > 1700 || parts[2] > 1700) {
        if (parts[0] > 1700) {
            year = parts[0]; month = parts[1]; day = parts[2]
        } else {
            day = parts[0]; month = parts[1]; year = parts[2]
        }
        if (month !in 1..12 || day !in 1..31) return null
        return Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    if (parts[0] in 1300..1500) {
        year = parts[0]; month = parts[1]; day = parts[2]
    } else if (parts[2] in 1300..1500) {
        day = parts[0]; month = parts[1]; year = parts[2]
    } else return null
    if (month !in 1..12 || day !in 1..31) return null
    return JalaliDateUtils.parseJalaliStringToMillis("$year/$month/$day")
}

private fun getCorrectlyOrientedBitmap(context: Context, uri: Uri): Bitmap? {
    val inputStream = context.contentResolver.openInputStream(uri) ?: return null
    val bitmap = BitmapFactory.decodeStream(inputStream)
    inputStream.close()

    val exifInputStream = context.contentResolver.openInputStream(uri) ?: return bitmap
    val exif = ExifInterface(exifInputStream)
    val orientation = exif.getAttributeInt(
        ExifInterface.TAG_ORIENTATION,
        ExifInterface.ORIENTATION_NORMAL,
    )
    exifInputStream.close()

    val rotationDegrees = when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
    }

    if (rotationDegrees == 0) return bitmap

    val matrix = Matrix().apply {
        postRotate(rotationDegrees.toFloat())
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}