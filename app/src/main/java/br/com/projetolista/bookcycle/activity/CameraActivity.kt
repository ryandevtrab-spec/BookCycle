package br.com.projetolista.bookcycle.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import br.com.projetolista.bookcycle.R
import br.com.projetolista.bookcycle.databinding.ActivityCameraBinding
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CameraActivity : AppCompatActivity() {
    //----------------------------------------------------------------------------------------------
    val launcherPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ){isPermitido ->
        if (isPermitido){
            //INICIAR CAMERA
            iniciarCamera()
        }else {
            Toast.makeText(
                MainActivity@this,
                getString(R.string.msg_erro_permissao_negado),
                Toast.LENGTH_LONG
            ).show()
        }

    }
    //----------------------------------------------------------------------------------------------
    private lateinit var cameraExecutor: ExecutorService
    private var jaDetectado = false
    //----------------------------------------------------------------------------------------------
    private val binding by lazy {
        ActivityCameraBinding.inflate(layoutInflater)
    }
    //----------------------------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        cameraExecutor = Executors.newSingleThreadExecutor()
        solicitarPermissaoCamera()

    }
    //----------------------------------------------------------------------------------------------
    override fun onResume() {
        super.onResume()
        jaDetectado = false
    }
    //----------------------------------------------------------------------------------------------
    private fun solicitarPermissaoCamera(){
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA)== PackageManager.PERMISSION_GRANTED
        ){
            iniciarCamera()
        } else{
            launcherPermission.launch(Manifest.permission.CAMERA)
        }
    }
    //----------------------------------------------------------------------------------------------
    private fun iniciarCamera(){
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }
            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build().also {
                    it.setAnalyzer(cameraExecutor, BarcodeAnalyzer { codigoLido ->
                        runOnUiThread {

                            if (!jaDetectado) {
                                jaDetectado = true

                                // Salva o ISBN lido no SharedPreferences
                                val sharedPreferences = getSharedPreferences("PREF_ISBN", MODE_PRIVATE)
                                sharedPreferences.edit().putString("CH_ISBN", codigoLido).apply()

                                // Exibe o valor lido na tela com segurança
                                /*Toast.makeText(
                                    this@CameraActivity,
                                    "ISBN lido: $codigoLido",
                                    Toast.LENGTH_SHORT
                                ).show()*/


                                // Abre a tela de cadastro do livro
                                val intent = Intent(this@CameraActivity, CadLivroActivity::class.java)
                                startActivity(intent)
                            }
                        }
                    })
                }
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageAnalyzer
                )
            } catch (exc: Exception) {
                Log.e("Camerax", "Erro ao vincular os casos de uso", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }
    //----------------------------------------------------------------------------------------------
}
//--------------------------------------------------------------------------------------------------
class BarcodeAnalyzer(private val onBarcodeDetected : (String) -> Unit): ImageAnalysis.Analyzer{
    private  val  scanner = BarcodeScanning.getClient()

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage!= null){
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            scanner.process(image).addOnSuccessListener { barcodes ->
                for (barcode in barcodes){
                    barcode.rawValue?.let { valor ->
                        onBarcodeDetected(valor)
                    }
                }
            }
                .addOnFailureListener {
                    Log.e("BarcodeAnalyzer", "Erro ao processar imagem", it)
                }
                .addOnCompleteListener {
                    // Ã‰ obrigatÃ³rio fechar p proxy para a camera continuar enviando frames
                    imageProxy.close()
                }
        }else{
            imageProxy.close()
        }
    }
}