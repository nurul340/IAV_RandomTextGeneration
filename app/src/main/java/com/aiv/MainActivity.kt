package com.aiv

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aiv.data.repository.RandomTextRepositoryImpl
import com.aiv.databinding.ActivityMainBinding
import com.aiv.presentation.ui.adapter.RandomTextAdapter
import com.aiv.presentation.ui.main.GenerateBottomSheetDialog
import com.aiv.presentation.ui.main.MainViewModel
import com.aiv.presentation.ui.main.MainViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: RandomTextAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupToolbar()
        setupViewModel()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupViewModel() {
        val repository = RandomTextRepositoryImpl(contentResolver)
        val factory = MainViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]
    }

    private fun setupRecyclerView() {
        adapter = RandomTextAdapter(
            onDeleteClick = { item ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("Delete Item")
                    .setMessage("Are you sure you want to delete this random text?")
                    .setPositiveButton("Delete") { _, _ ->
                        adapter.removeItem(item)
                        viewModel.removeItem(item)
                        updateEmptyState(adapter.itemCount == 0)
                        showSnackbar("Item deleted")
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        binding.rvRandomTexts.layoutManager = LinearLayoutManager(this)
        binding.rvRandomTexts.adapter = adapter
    }

    private fun setupFab() {
        binding.fabGenerate.setOnClickListener {
            val bottomSheet = GenerateBottomSheetDialog.newInstance()
            bottomSheet.setOnGenerateListener { length ->
                viewModel.generateRandomText(length)
            }
            bottomSheet.show(supportFragmentManager, GenerateBottomSheetDialog.TAG)
        }
    }

    private fun observeViewModel() {
        viewModel.randomTextItems.observe(this) { items ->
            updateEmptyState(items.isEmpty())
        }

        viewModel.newItem.observe(this) { newItem ->
            newItem?.let {
                adapter.addItemAtTop(it)
                updateEmptyState(false)
                viewModel.clearNewItem()
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.fabGenerate.isEnabled = !isLoading
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                showSnackbar(it)
                viewModel.clearError()
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.layoutEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvRandomTexts.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }


    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {

            R.id.action_clear_all -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Clear All")
                    .setMessage("Are you sure you want to clear all random texts?")
                    .setPositiveButton("Clear") { _, _ ->
                        adapter.updateItems(emptyList())
                        viewModel.clearAllItems()
                        updateEmptyState(true)
                        showSnackbar("All items cleared")
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}