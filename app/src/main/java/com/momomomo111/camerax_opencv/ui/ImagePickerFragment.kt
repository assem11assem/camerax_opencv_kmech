package com.momomomo111.camerax_opencv.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.momomomo111.camerax_opencv.R
import com.momomomo111.camerax_opencv.data.Params
import com.momomomo111.camerax_opencv.databinding.FragmentImagePickerBinding
import com.momomomo111.camerax_opencv.util.ImageProcessorUtil
import java.io.InputStream

class ImagePickerFragment : Fragment() {
    private var _binding: FragmentImagePickerBinding? = null
    private val binding get() = _binding!!
    
    private var originalBitmap: Bitmap? = null
    private var selectedFilterIndex: Int = 0
    
    private val filterNames = arrayOf(
        "None",
        "GrayScale",
        "GaussianBlur",
        "Threshold",
        "Canny",
        "RGB Extraction",
        "HSV Extraction",
        "Erode",
        "Dilate"
    )
    
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            loadImage(it)
        }
    }
    
    private val requestPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImagePickerBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Setup filter spinner
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, filterNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.filterSpinner.adapter = adapter
        
        binding.selectImageButton.setOnClickListener {
            checkPermissionAndOpenPicker()
        }
        
        binding.applyFilterButton.setOnClickListener {
            applySelectedFilter()
        }
    }
    
    private fun checkPermissionAndOpenPicker() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                permission
            ) == PackageManager.PERMISSION_GRANTED -> {
                openImagePicker()
            }
            else -> {
                requestPermission.launch(permission)
            }
        }
    }
    
    private fun openImagePicker() {
        pickImage.launch("image/*")
    }
    
    private fun loadImage(uri: Uri) {
        try {
            requireContext().contentResolver.openInputStream(uri)?.use { inputStream ->
                originalBitmap = BitmapFactory.decodeStream(inputStream)
            }
            
            originalBitmap?.let {
                binding.imageView.setImageBitmap(it)
                selectedFilterIndex = 0
                binding.filterSpinner.setSelection(0)
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Failed to load image", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun applySelectedFilter() {
        val bitmap = originalBitmap ?: run {
            Toast.makeText(requireContext(), "Please select an image first", Toast.LENGTH_SHORT).show()
            return
        }
        
        selectedFilterIndex = binding.filterSpinner.selectedItemPosition
        
        val params = when (selectedFilterIndex) {
            0 -> { // None
                binding.imageView.setImageBitmap(bitmap)
                return
            }
            1 -> Params.GrayScaleParams(null) // GrayScale
            2 -> Params.GaussianBlurParams(5.0, 0.0, 0.0) // GaussianBlur
            3 -> Params.ThresholdParams(128.0, 255.0) // Threshold
            4 -> Params.CannyParams(100.0, 200.0) // Canny
            5 -> Params.RgbExtractionParams(255.0, 255.0, 255.0, 0.0, 0.0, 0.0) // RGB Extraction (upper then lower)
            6 -> Params.HsvExtractionParams(180.0, 255.0, 255.0, 0.0, 0.0, 0.0) // HSV Extraction (upper then lower)
            7 -> Params.ErodeParams(3, 1) // Erode
            8 -> Params.DilateParams(3, 1) // Dilate
            else -> return
        }
        
        try {
            val processedBitmap = ImageProcessorUtil.processBitmap(bitmap, params)
            binding.imageView.setImageBitmap(processedBitmap)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Failed to apply filter: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        originalBitmap?.recycle()
        originalBitmap = null
        _binding = null
    }
}
