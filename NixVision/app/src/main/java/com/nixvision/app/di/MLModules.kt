package com.nixvision.app.di

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.google.mlkit.barcode.scanning.BarcodeScanning
import com.google.mlkit.text.recognition.TextRecognition
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import java.util.concurrent.ExecutorService

/**
 * Hilt module for providing ML Kit dependencies
 */
@Module
@InstallIn(ViewModelComponent::class)
object MlKitModule {

    @Provides
    @ViewModelScoped
    fun provideBarcodeScanner() = BarcodeScanning.getClient()

    @Provides
    @ViewModelScoped
    fun provideTextRecognizer() = TextRecognition.getClient()
}

/**
 * Hilt module for providing CameraX dependencies
 */
@Module
@InstallIn(ViewModelComponent::class)
object CameraXModule {

    @Provides
    @ViewModelScoped
    fun provideCameraExecutor(@ApplicationContext context: Context): ExecutorService {
        return ContextCompat.getMainExecutor(context)
    }

    @Provides
    @ViewModelScoped
    fun provideBackCameraSelector(): CameraSelector {
        return CameraSelector.DEFAULT_BACK_CAMERA
    }

    @Provides
    @ViewModelScoped
    fun provideFrontCameraSelector(): CameraSelector {
        return CameraSelector.DEFAULT_FRONT_CAMERA
    }
}
