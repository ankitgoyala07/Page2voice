package com.example.page2voice.utils

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.TotalCaptureResult
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.Size
import android.view.Surface
import android.view.TextureView
import android.view.WindowManager
import com.example.page2voice.repository.ScanSessionStore
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

class DocumentCameraController(
    private val context: Context,
    private val onCameraStateChanged: (ready: Boolean, error: String?) -> Unit
) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var backgroundThread: HandlerThread? = null
    private var backgroundHandler: Handler? = null

    private var textureView: TextureView? = null
    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private var imageReader: ImageReader? = null
    private var previewSize: Size = Size(1280, 720)
    private var sensorOrientation: Int = 90
    private var lensFacing: Int = CameraCharacteristics.LENS_FACING_BACK
    private var flashSupported: Boolean = false
    private var flashEnabled: Boolean = false
    private var isCapturing: Boolean = false
    private var pendingCaptureCallback: ((File?) -> Unit)? = null

    private val surfaceTextureListener = object : TextureView.SurfaceTextureListener {
        override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
            openCameraInternal(width, height)
        }

        override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
            configureTransform(width, height)
        }

        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
            closeCamera()
            return true
        }

        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
    }

    fun attachTextureView(view: TextureView) {
        textureView = view
        view.surfaceTextureListener = surfaceTextureListener
        if (view.isAvailable) {
            openCameraInternal(view.width, view.height)
        }
    }

    fun start() {
        startBackgroundThread()
        val view = textureView ?: return
        if (view.isAvailable && cameraDevice == null) {
            openCameraInternal(view.width, view.height)
        }
    }

    fun stop() {
        closeCamera()
        stopBackgroundThread()
    }

    fun setFlashEnabled(enabled: Boolean) {
        flashEnabled = enabled
        updatePreviewRepeatingRequest()
    }

    fun capturePhoto(onResult: (File?) -> Unit) {
        if (isCapturing) return
        val device = cameraDevice
        val session = captureSession
        val reader = imageReader
        val handler = backgroundHandler

        if (device == null || session == null || reader == null || handler == null) {
            val fallback = captureFromTextureFallback()
            onResult(fallback)
            return
        }

        isCapturing = true
        pendingCaptureCallback = onResult

        try {
            val captureBuilder = device.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE).apply {
                addTarget(reader.surface)
                set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
                set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
                if (flashSupported) {
                    set(
                        CaptureRequest.FLASH_MODE,
                        if (flashEnabled) CaptureRequest.FLASH_MODE_TORCH else CaptureRequest.FLASH_MODE_OFF
                    )
                }
                set(CaptureRequest.JPEG_ORIENTATION, computeJpegOrientation())
                set(CaptureRequest.JPEG_QUALITY, 92.toByte())
            }

            session.capture(
                captureBuilder.build(),
                object : CameraCaptureSession.CaptureCallback() {
                    override fun onCaptureCompleted(
                        session: CameraCaptureSession,
                        request: CaptureRequest,
                        result: TotalCaptureResult
                    ) {
                        // ImageReader.OnImageAvailableListener delivers the saved file.
                    }
                },
                handler
            )
        } catch (_: Exception) {
            isCapturing = false
            val callback = pendingCaptureCallback
            pendingCaptureCallback = null
            val fallback = captureFromTextureFallback()
            mainHandler.post { callback?.invoke(fallback) }
        }
    }

    private fun startBackgroundThread() {
        if (backgroundThread != null) return
        backgroundThread = HandlerThread("Page2VoiceCameraThread").apply { start() }
        backgroundHandler = Handler(backgroundThread!!.looper)
    }

    private fun stopBackgroundThread() {
        backgroundThread?.quitSafely()
        try {
            backgroundThread?.join(500)
        } catch (_: InterruptedException) {
        }
        backgroundThread = null
        backgroundHandler = null
    }

    @SuppressLint("MissingPermission")
    private fun openCameraInternal(viewWidth: Int, viewHeight: Int) {
        startBackgroundThread()
        val handler = backgroundHandler ?: return
        try {
            val cameraId = selectCameraId() ?: run {
                mainHandler.post { onCameraStateChanged(false, "No camera available on this device") }
                return
            }

            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            sensorOrientation = characteristics.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 90
            lensFacing = characteristics.get(CameraCharacteristics.LENS_FACING)
                ?: CameraCharacteristics.LENS_FACING_BACK
            flashSupported = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true

            val map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            val previewChoices = map?.getOutputSizes(SurfaceTexture::class.java)?.toList().orEmpty()
            val jpegChoices = map?.getOutputSizes(ImageFormat.JPEG)?.toList().orEmpty()

            previewSize = chooseOptimalSize(previewChoices, maxOf(viewWidth, 720), maxOf(viewHeight, 960))
            val captureSize = chooseCaptureSize(jpegChoices)

            imageReader?.close()
            imageReader = ImageReader.newInstance(captureSize.width, captureSize.height, ImageFormat.JPEG, 2).apply {
                setOnImageAvailableListener({ reader ->
                    val image = runCatching { reader.acquireLatestImage() }.getOrNull()
                    if (image == null) {
                        finishPendingCapture(captureFromTextureFallback())
                        return@setOnImageAvailableListener
                    }
                    try {
                        val buffer = image.planes[0].buffer
                        val bytes = ByteArray(buffer.remaining())
                        buffer.get(bytes)
                        val file = saveOrientedJpeg(bytes)
                        finishPendingCapture(file)
                    } catch (_: Exception) {
                        finishPendingCapture(captureFromTextureFallback())
                    } finally {
                        image.close()
                    }
                }, handler)
            }

            mainHandler.post { configureTransform(viewWidth, viewHeight) }

            cameraManager.openCamera(
                cameraId,
                object : CameraDevice.StateCallback() {
                    override fun onOpened(camera: CameraDevice) {
                        cameraDevice = camera
                        createPreviewSession()
                    }

                    override fun onDisconnected(camera: CameraDevice) {
                        camera.close()
                        cameraDevice = null
                        mainHandler.post { onCameraStateChanged(false, null) }
                    }

                    override fun onError(camera: CameraDevice, error: Int) {
                        camera.close()
                        cameraDevice = null
                        mainHandler.post { onCameraStateChanged(false, "Camera error ($error)") }
                    }
                },
                handler
            )
        } catch (e: SecurityException) {
            mainHandler.post { onCameraStateChanged(false, "Camera permission required") }
        } catch (e: Exception) {
            mainHandler.post { onCameraStateChanged(false, e.message ?: "Unable to start camera") }
        }
    }

    private fun createPreviewSession() {
        val device = cameraDevice ?: return
        val view = textureView ?: return
        val surfaceTexture = view.surfaceTexture ?: return
        val reader = imageReader ?: return
        val handler = backgroundHandler ?: return

        try {
            surfaceTexture.setDefaultBufferSize(previewSize.width, previewSize.height)
            val previewSurface = Surface(surfaceTexture)

            @Suppress("DEPRECATION")
            device.createCaptureSession(
                listOf(previewSurface, reader.surface),
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        if (cameraDevice == null) return
                        captureSession = session
                        updatePreviewRepeatingRequest(previewSurface)
                        mainHandler.post { onCameraStateChanged(true, null) }
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {
                        mainHandler.post { onCameraStateChanged(false, "Unable to configure camera preview") }
                    }
                },
                handler
            )
        } catch (e: Exception) {
            mainHandler.post { onCameraStateChanged(false, e.message ?: "Camera preview failed") }
        }
    }

    private fun updatePreviewRepeatingRequest(existingSurface: Surface? = null) {
        val device = cameraDevice ?: return
        val session = captureSession ?: return
        val handler = backgroundHandler ?: return
        val surface = existingSurface ?: textureView?.surfaceTexture?.let { Surface(it) } ?: return

        try {
            val builder = device.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                addTarget(surface)
                set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
                set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
                if (flashSupported) {
                    set(
                        CaptureRequest.FLASH_MODE,
                        if (flashEnabled) CaptureRequest.FLASH_MODE_TORCH else CaptureRequest.FLASH_MODE_OFF
                    )
                }
            }
            session.setRepeatingRequest(builder.build(), null, handler)
        } catch (_: Exception) {
        }
    }

    private fun closeCamera() {
        try {
            captureSession?.close()
        } catch (_: Exception) {
        }
        captureSession = null

        try {
            cameraDevice?.close()
        } catch (_: Exception) {
        }
        cameraDevice = null

        try {
            imageReader?.close()
        } catch (_: Exception) {
        }
        imageReader = null
        isCapturing = false
        pendingCaptureCallback = null
    }

    private fun finishPendingCapture(file: File?) {
        isCapturing = false
        val callback = pendingCaptureCallback
        pendingCaptureCallback = null
        mainHandler.post { callback?.invoke(file) }
    }

    private fun captureFromTextureFallback(): File? {
        val bmp = textureView?.bitmap ?: return null
        return try {
            val file = ScanSessionStore.createOutputFile(context)
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            bmp.recycle()
            file
        } catch (_: Exception) {
            null
        }
    }

    private fun saveOrientedJpeg(bytes: ByteArray): File {
        val file = ScanSessionStore.createOutputFile(context)
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        if (decoded == null) {
            FileOutputStream(file).use { it.write(bytes) }
            return file
        }
        // Some devices honor JPEG_ORIENTATION in EXIF rather than rotating pixels; keep pixel orientation upright for BitmapFactory.
        val needsRotation = decoded.width > decoded.height && getDisplayRotationDegrees() % 180 == 0
        val finalBitmap = if (needsRotation) {
            val matrix = Matrix().apply { postRotate(computeJpegOrientation().toFloat()) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }
        FileOutputStream(file).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        finalBitmap.recycle()
        return file
    }

    private fun selectCameraId(): String? {
        val ids = cameraManager.cameraIdList
        val back = ids.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        }
        return back ?: ids.firstOrNull()
    }

    private fun chooseOptimalSize(choices: List<Size>, targetWidth: Int, targetHeight: Int): Size {
        if (choices.isEmpty()) return Size(1280, 720)
        val targetRatio = targetHeight.toFloat() / maxOf(targetWidth, 1)
        return choices
            .filter { it.width <= 1920 && it.height <= 1920 }
            .ifEmpty { choices }
            .minByOrNull { size ->
                val ratio = size.width.toFloat() / maxOf(size.height, 1)
                abs(ratio - targetRatio) + abs(size.width - 1280) / 5000f
            } ?: choices.first()
    }

    private fun chooseCaptureSize(choices: List<Size>): Size {
        if (choices.isEmpty()) return Size(1600, 1200)
        val reasonable = choices.filter { it.width in 1000..2560 && it.height in 800..2560 }
        return (reasonable.ifEmpty { choices }).maxByOrNull { it.width * it.height } ?: choices.first()
    }

    private fun getDisplayRotationDegrees(): Int {
        @Suppress("DEPRECATION")
        val rotation = (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)
            ?.defaultDisplay?.rotation ?: Surface.ROTATION_0
        return when (rotation) {
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }
    }

    private fun computeJpegOrientation(): Int {
        val deviceRotation = getDisplayRotationDegrees()
        return if (lensFacing == CameraCharacteristics.LENS_FACING_FRONT) {
            (sensorOrientation + deviceRotation) % 360
        } else {
            (sensorOrientation - deviceRotation + 360) % 360
        }
    }

    private fun configureTransform(viewWidth: Int, viewHeight: Int) {
        val view = textureView ?: return
        if (viewWidth == 0 || viewHeight == 0) return

        val rotation = getDisplayRotationDegrees()
        val matrix = Matrix()
        val viewRect = RectF(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat())
        val bufferWidth = previewSize.height.toFloat()
        val bufferHeight = previewSize.width.toFloat()
        val centerX = viewRect.centerX()
        val centerY = viewRect.centerY()

        if (rotation == 90 || rotation == 270) {
            val bufferRect = RectF(0f, 0f, previewSize.height.toFloat(), previewSize.width.toFloat())
            bufferRect.offset(centerX - bufferRect.centerX(), centerY - bufferRect.centerY())
            matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL)
            val scale = maxOf(
                viewHeight.toFloat() / previewSize.height,
                viewWidth.toFloat() / previewSize.width
            )
            matrix.postScale(scale, scale, centerX, centerY)
            matrix.postRotate((rotation - 180).toFloat(), centerX, centerY)
        } else {
            // Center-crop preview inside portrait TextureView without distortion
            val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
            val bufferAspect = bufferWidth / bufferHeight
            var scaleX = 1f
            var scaleY = 1f
            if (bufferAspect > viewAspect) {
                scaleX = bufferAspect / viewAspect
            } else {
                scaleY = viewAspect / bufferAspect
            }
            matrix.setScale(scaleX, scaleY, centerX, centerY)
            if (rotation == 180) {
                matrix.postRotate(180f, centerX, centerY)
            }
        }
        view.setTransform(matrix)
    }
}
