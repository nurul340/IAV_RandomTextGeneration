package com.aiv.presentation.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.aiv.databinding.BottomSheetGenerateBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class GenerateBottomSheetDialog : BottomSheetDialogFragment() {

    private var _binding: BottomSheetGenerateBinding? = null
    private val binding get() = _binding!!

    private var onGenerateListener: ((Int) -> Unit)? = null

    companion object {
        const val TAG = "GenerateBottomSheetDialog"
        fun newInstance(): GenerateBottomSheetDialog {
            return GenerateBottomSheetDialog()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetGenerateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        binding.btnGenerate.setOnClickListener {
            val lengthText = binding.etLength.text?.toString()?.trim()
            
            if (lengthText.isNullOrEmpty()) {
                binding.tilLength.error = "Please enter a length"
                return@setOnClickListener
            }

            val length = lengthText.toIntOrNull()
            if (length == null || length <= 0) {
                binding.tilLength.error = "Please enter a valid positive number"
                return@setOnClickListener
            }

            binding.tilLength.error = null
            onGenerateListener?.invoke(length)
            dismiss()
        }

        binding.etLength.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.tilLength.error = null
            }
        }
    }

    fun setOnGenerateListener(listener: (Int) -> Unit) {
        onGenerateListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
