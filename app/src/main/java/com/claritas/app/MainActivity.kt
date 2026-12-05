package com.claritas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.claritas.app.ui.navigation.ClaritasNavGraph
import com.claritas.app.ui.theme.Background
import com.claritas.app.ui.theme.ClaritasTheme
import com.claritas.app.ui.viewmodel.FocusViewModel
import com.claritas.app.ui.viewmodel.HomeViewModel
import com.claritas.app.ui.viewmodel.NoteViewModel
import com.claritas.app.ui.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ClaritasApp

        setContent {
            ClaritasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    val homeVm: HomeViewModel = viewModel(
                        factory = HomeViewModel.Factory(app.repository)
                    )
                    val taskVm: TaskViewModel = viewModel(
                        factory = TaskViewModel.Factory(app.repository)
                    )
                    val focusVm: FocusViewModel = viewModel(
                        factory = FocusViewModel.Factory(app.repository)
                    )
                    val noteVm: NoteViewModel = viewModel(
                        factory = NoteViewModel.Factory(app.repository)
                    )

                    ClaritasNavGraph(
                        homeViewModel = homeVm,
                        taskViewModel = taskVm,
                        focusViewModel = focusVm,
                        noteViewModel = noteVm
                    )
                }
            }
        }
    }
}
