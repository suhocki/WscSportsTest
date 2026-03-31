package com.example.wscsportstest.presentation.scores

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.wscsportstest.R
import com.example.wscsportstest.ui.theme.WscSportsTestTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ScoresFragment : Fragment() {

    private val viewModel: ScoresViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                val darkTheme = isSystemInDarkTheme()
                SideEffect {
                    val window = requireActivity().window
                    WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = !darkTheme
                }

                WscSportsTestTheme(darkTheme = darkTheme) {
                    ScoresScreen(
                        viewModel = viewModel,
                        onMatchClick = { match ->
                            val bundle = Bundle().apply {
                                putParcelable("match", match)
                            }
                            findNavController().navigate(
                                R.id.action_scoresFragment_to_playerFragment,
                                bundle
                            )
                        }
                    )
                }
            }
        }
    }
}
