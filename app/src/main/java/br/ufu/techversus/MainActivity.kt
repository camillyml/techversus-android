package br.ufu.techversus

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.ufu.techversus.ui.navigation.TechVersusNavHost
import br.ufu.techversus.ui.theme.TechVersusTheme
import br.ufu.techversus.viewmodel.DecisionViewModel

/** Activity única: aplica o tema e hospeda o NavHost com todas as telas. */
class MainActivity : ComponentActivity() {

    private val viewModel: DecisionViewModel by viewModels {
        viewModelFactory {
            initializer { DecisionViewModel((application as TechVersusApp).container.catalogRepository) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            TechVersusTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    TechVersusNavHost(viewModel)
                }
            }
        }
    }
}
