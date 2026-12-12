package com.example.menugo.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.menugo.MainActivity
import com.example.menugo.R
import com.example.menugo.domain.model.Branch
import com.example.menugo.util.UiTextMapper
import com.example.menugo.viewmodel.BranchUiState
import com.example.menugo.viewmodel.BranchViewModel
import com.example.menugo.viewmodel.MenuGoViewModelFactory
import kotlinx.coroutines.launch

class BranchActivity : AppCompatActivity() {

    private lateinit var viewModel: BranchViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_branch)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        viewModel = ViewModelProvider(
            this,
            MenuGoViewModelFactory()
        )[BranchViewModel::class.java]

        configureNavigation()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderBranches(state)

                    state.error?.let { error ->
                        Toast.makeText(
                            this@BranchActivity,
                            UiTextMapper.errorMessage(error),
                            Toast.LENGTH_SHORT
                        ).show()

                        viewModel.clearError()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    private fun configureNavigation() {
        findViewById<Button>(R.id.buttonNavBranches).isEnabled = false

        findViewById<Button>(R.id.buttonNavHome).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.buttonNavMenu).setOnClickListener {
            startActivity(Intent(this, CatalogActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.buttonNavCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
            finish()
        }
    }

    private fun renderBranches(state: BranchUiState) {
        findViewById<TextView>(R.id.branchCountText).text =
            state.branches.size.toString()

        val centerBranch = state.branches.firstOrNull {
            it.id == "branch-1"
        }

        val northBranch = state.branches.firstOrNull {
            it.id == "branch-2"
        }

        showBranch(
            branch = centerBranch,
            cardId = R.id.branchCardCentro,
            nameId = R.id.branchCentroName,
            addressId = R.id.branchCentroAddress,
            hoursId = R.id.branchCentroHours,
            statusId = R.id.branchCentroStatus,
            markerId = R.id.branchMarkerA
        )

        showBranch(
            branch = northBranch,
            cardId = R.id.branchCardNorte,
            nameId = R.id.branchNorteName,
            addressId = R.id.branchNorteAddress,
            hoursId = R.id.branchNorteHours,
            statusId = R.id.branchNorteStatus,
            markerId = R.id.branchMarkerB
        )

        configureSelection(
            buttonId = R.id.selectCentroButton,
            branch = centerBranch,
            selectedId = state.selectedBranch?.id
        )

        configureSelection(
            buttonId = R.id.selectNorteButton,
            branch = northBranch,
            selectedId = state.selectedBranch?.id
        )
    }

    private fun showBranch(
        branch: Branch?,
        cardId: Int,
        nameId: Int,
        addressId: Int,
        hoursId: Int,
        statusId: Int,
        markerId: Int
    ) {
        val visibility = if (branch == null) View.GONE else View.VISIBLE

        findViewById<View>(cardId).visibility = visibility
        findViewById<View>(markerId).visibility = visibility

        if (branch == null) {
            return
        }

        findViewById<TextView>(nameId).text = branch.name
        findViewById<TextView>(addressId).text = branch.address
        findViewById<TextView>(hoursId).text = branch.openingHours
        findViewById<TextView>(statusId).setText(R.string.branch_active)
    }

    private fun configureSelection(
        buttonId: Int,
        branch: Branch?,
        selectedId: String?
    ) {
        findViewById<Button>(buttonId).apply {
            isEnabled = branch != null && branch.id != selectedId

            setOnClickListener {
                branch?.let {
                    viewModel.selectBranch(it.id)
                }
            }
        }
    }
}