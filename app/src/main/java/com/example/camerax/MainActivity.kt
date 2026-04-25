package com.example.camerax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.camerax.ui.theme.CameraXTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CameraXTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                     permission(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun permission(modifier: Modifier = Modifier){
    val  permission = listOf(
        android.Manifest.permission.CAMERA
    )
    val isGranted =  remember { mutableStateOf(false) }

    val launch =  rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = {isGranted.value = true}
    )

            if (isGranted.value){
              CameraScreen()

            }else{
                Column {
                    Button(
                        onClick = {
                            launch.launch(permission.toTypedArray())
                        }
                    ) {
                        Text(text = "Request Permission")
                    }
                }

            }

}

