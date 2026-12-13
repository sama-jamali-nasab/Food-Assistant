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
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.sofrehyar.core.util.JalaliDateUtils
import com.example.sofrehyar.core.util.toFaDigits
import java.util.Calendar
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.example.sofrehyar.core.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

private val BgCream = Color(0xFFFBF8F2)
private val DarkViewfinder = Color(0xFF1E1714)
private val BrandOrange = Color(0xFFE8590C)
private val DashedBorderColor = Color(0xFFE86B1D)

@Composable
fun ExpiryScannerScreen(
    pantryItemId: Long? = null,
    onBackClick: () -> Unit,
    onCaptureClick: () -> Unit = {},
    onFlashToggle: (Boolean) -> Unit = {},
    onGalleryPickClick: () -> Unit = {},
    onDateScanned: (Long) -> Unit = {},
    onContinueClick: (Long?) -> Unit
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
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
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
                } catch (_: Exception) { null }

                val finalMillis = millisFromJalali ?: millisFromGregorian ?: millis
                onContinueClick(finalMillis)
            },
            onRescan = {
                capturedBitmap = null
                scannedDateMillis = null
                scannedDateText = null
                showConfirmScreen = false
            }
        )
        return
    }

    // ارسال تصویر به OCR بک‌اند (EasyOCR)؛ تشخیص محلی روی گوشی حذف شده است.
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
                } else bitmap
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

    // عکاسی دکمه شاتر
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
            }
        )
    }

    // لانچر انتخاب تصویر از گالری
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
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

    // لانچر درخواست مجوز دوربین
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = BgCream,
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .navigationBarsPadding()
                ) {
                    Button(
                        onClick = {
                            showConfirmScreen = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = "ادامه",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. هدر صفحه
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBackIos,
                                contentDescription = "بازگشت",
                                tint = Color.Black,
                                modifier = Modifier
                                    .size(18.dp)
                                    .offset(x = (-2).dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "اسکن تاریخ انقضا",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = Color(0xFF1E1714)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "دوربین را روی لیبل محصول بگیر",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = Color(0xFF7A706A)
                        )
                    }
                }

                // 2. کادر دوربین (Viewfinder)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(DarkViewfinder),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        if (capturedBitmap == null) {
                            // پیش‌نمایش زنده دوربین (CameraX Live Viewfinder)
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
                                                capture
                                            )
                                            boundCamera?.cameraControl?.enableTorch(isFlashOn)
                                        } catch (e: Exception) {
                                            Log.e("EXPIRY_SCANNER", "Camera binding failed", e)
                                        }
                                    }, mainExecutor)

                                    previewView
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            // نمایش عکس گرفته‌شده یا انتخاب‌شده از گالری
                            Image(
                                bitmap = capturedBitmap!!.asImageBitmap(),
                                contentDescription = "تصویر گرفته‌شده",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        // در صورت نداشتن مجوز دوربین
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "برای اسکن زنده، به دسترسی دوربین نیاز است",
                                color = Color.White,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
                            ) {
                                Text("اعطای دسترسی به دوربین", color = Color.White)
                            }
                        }
                    }

                    // کادر مستطیلی خط‌چین روی پیش‌نمایش
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .height(150.dp)
                            .align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 2.dp.toPx()
                            val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                            drawRoundRect(
                                color = DashedBorderColor,
                                style = Stroke(width = strokeWidth, pathEffect = dashPathEffect),
                                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                            )
                        }

                        if (isAnalyzing) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = BrandOrange,
                                    modifier = Modifier.size(32.dp),
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "در حال تحلیل هوشمند تصویر...",
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                        } else if (scannedDateText != null) {
                            Surface(
                                color = Color(0xFF1E7E4A).copy(alpha = 0.94f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "تاریخ کشف شده: ${scannedDateText.orEmpty().toFaDigits()}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    // دکمه شاتر عکاسی یا اسکن مجدد (پایین کادر)
                    if (hasCameraPermission) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                                .size(68.dp)
                                .border(3.dp, BrandOrange, CircleShape)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable {
                                    if (capturedBitmap != null || scannedDateText != null) {
                                        // بازنشانی برای اسکن جدید
                                        capturedBitmap = null
                                        scannedDateMillis = null
                                        scannedDateText = null
                                    } else {
                                        capturePhoto()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (capturedBitmap != null || scannedDateText != null) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "اسکن مجدد",
                                    tint = BrandOrange,
                                    modifier = Modifier.size(28.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = "عکاسی",
                                    tint = BrandOrange,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "دوربین را نزدیک تاریخ روی بسته نگه دار. هوش مصنوعی به طور خودکار تاریخ شمسی و میلادی را تشخیص می‌دهد.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 22.sp,
                        fontSize = 13.sp
                    ),
                    color = Color(0xFF6B635E),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(0.92f)
                )

                scanError?.let { message ->
                    Text(
                        text = message,
                        color = Color(0xFF9B2226),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. دکمه‌های کمکی: فلش و از گالری
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // دکمه فلش
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFECE6DD))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    isFlashOn = !isFlashOn
                                    onFlashToggle(isFlashOn)
                                    boundCamera?.cameraControl?.enableTorch(isFlashOn)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FlashOn,
                                contentDescription = "فلش",
                                tint = if (isFlashOn) BrandOrange else Color(0xFFE8590C),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFlashOn) "فلش روشن" else "فلش",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp
                                ),
                                color = Color(0xFF1E1714)
                            )
                        }
                    }

                    // دکمه انتخاب از گالری
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFECE6DD))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    galleryLauncher.launch("image/*")
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = "از گالری",
                                tint = Color(0xFFE8590C),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "از گالری",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp
                                ),
                                color = Color(0xFF1E1714)
                            )
                        }
                    }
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
            // قالب رایج روز/ماه/سال میلادی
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
        ExifInterface.ORIENTATION_NORMAL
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
