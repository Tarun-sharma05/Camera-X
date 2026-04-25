package com.example.camerax

import android.content.ContentValues
import android.content.Context
import android.provider.ContactsContract.CommonDataKinds.Im
import android.provider.MediaStore
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.takePicture
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement.Bottom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsetsSides.Companion.Bottom
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Bottom
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.PlaceholderVerticalAlign.Companion.Bottom
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Composable
fun CameraScreen(modifier: Modifier = Modifier){
       val lens = CameraSelector.LENS_FACING_BACK

    val lifecycleOwner = LocalLifecycleOwner.current

    val context = LocalContext.current

     val preview = Preview.Builder().build()

     val PreviewView = remember{ PreviewView(context) }

     val  cameraSelector =  CameraSelector.Builder().requireLensFacing(lens).build()

      val imageCapture = remember {
          ImageCapture.Builder().build()
      }

     LaunchedEffect(lens) {
         val cameraProvider = context.getCameraProvider()
         cameraProvider.unbindAll()

         cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)

         preview.setSurfaceProvider(PreviewView.surfaceProvider)
     }


    Box(modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.TopCenter


    ){
        AndroidView(factory = {PreviewView}, modifier = Modifier.fillMaxSize())

        Button(onClick = {
               takeImage(imageCapture, context)
        },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 780.dp, start = 30.dp, end = 30.dp)
//            colors = ButtonDefaults.buttonColors(
//                    containerColor = Color.Black
//            )


            ){
            Text(text = "Capture")
        }
    }

}

private suspend fun Context.getCameraProvider(): ProcessCameraProvider = suspendCoroutine {
        val listenableFuture = ProcessCameraProvider.getInstance(this).also {
            cameraProvider ->
            cameraProvider.addListener({
                it.resume(cameraProvider.get())
            }, ContextCompat.getMainExecutor(this))
        }
       }

private fun takeImage(imageCapture: ImageCapture, context: Context){
    val name = "cameraX${System.currentTimeMillis()}.jpg"

     val contentValue = ContentValues().apply {
         put(MediaStore.MediaColumns.DISPLAY_NAME, name)
         put(MediaStore.MediaColumns.MIME_TYPE, "image/jpg")
         put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraX-Image")
     }

    val outPutOption = ImageCapture.OutputFileOptions.Builder(
         context.contentResolver,
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValue
    ).build()

    imageCapture.takePicture(
        outPutOption,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback{
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                Toast.makeText(context, "Image Saved", Toast.LENGTH_SHORT).show()
            }

            override fun onError(exception: ImageCaptureException) {
                Toast.makeText(context, "Image Not Saved", Toast.LENGTH_SHORT ).show()
            }
        }

    )
}