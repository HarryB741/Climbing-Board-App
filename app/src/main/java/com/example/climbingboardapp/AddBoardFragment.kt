package com.example.climbingboardapp

import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.navigation.fragment.findNavController
import java.io.File
import java.io.FileOutputStream


class AddBoardFragment : Fragment() {

    private var selectedImageUri: Uri? = null

    // Choose from gallery
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val permanentUri = copyImageToAppStorage(uri)
            if (permanentUri != null) {
                selectedImageUri = permanentUri
                val imageView = view?.findViewById<ImageView>(R.id.ivBoardPreview)
                imageView?.setImageURI(permanentUri)
                imageView?.visibility = View.VISIBLE
            }
        }
    }

    private fun copyImageToAppStorage(sourceUri: Uri): Uri? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(sourceUri)
            val fileName = "board_${System.currentTimeMillis()}.jpg"
            val outputFile = File(requireContext().filesDir, fileName)
            val outputStream = FileOutputStream(outputFile)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            Uri.fromFile(outputFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Take a picture
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            val imageView = view?.findViewById<ImageView>(R.id.ivBoardPreview)
            imageView?.setImageURI(selectedImageUri)
            imageView?.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_board, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnTakePhoto = view.findViewById<Button>(R.id.btnTakePhoto)
        val btnChooseGallery = view.findViewById<Button>(R.id.btnChooseGallery)
        val btnSaveBoard = view.findViewById<Button>(R.id.btnSaveBoard)
        val etBoardName = view.findViewById<EditText>(R.id.etBoardName)

        btnChooseGallery.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnTakePhoto.setOnClickListener {
            val photoFile = createImageFile()
            val photoUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                photoFile
            )
            selectedImageUri = photoUri
            takePictureLauncher.launch(photoUri)
        }

        btnSaveBoard.setOnClickListener {
            val boardName = etBoardName.text.toString()
            if (boardName.isEmpty()) {
                etBoardName.error = "Please enter a board name"
                return@setOnClickListener
            }
            if (selectedImageUri == null) {
                Toast.makeText(requireContext(),
                    "Please select or take a photo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bundle = Bundle().apply {
                putString("imageUri", selectedImageUri.toString())
                putString("boardName", boardName)
            }
            findNavController().navigate(R.id.holdMappingFragment, bundle)
        }
    }

    private fun createImageFile(): File {
        val storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("board_", ".jpg", storageDir)
    }

}