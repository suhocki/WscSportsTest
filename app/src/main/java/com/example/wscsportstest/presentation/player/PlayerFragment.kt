package com.example.wscsportstest.presentation.player

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.wscsportstest.databinding.FragmentPlayerBinding
import com.example.wscsportstest.domain.model.Match
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PlayerFragment : Fragment() {

    private var _binding: FragmentPlayerBinding? = null
    private val binding get() = _binding!!

    private var adapter: PlayerAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val match = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("match", Match::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("match")
        } ?: return

        setupViewPager(match.pages)
    }

    private fun setupViewPager(pages: List<com.example.wscsportstest.domain.model.MatchPage>) {
        adapter = PlayerAdapter(pages)
        binding.viewPager.adapter = adapter
        binding.viewPager.orientation = ViewPager2.ORIENTATION_VERTICAL // TikTok style

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                // Stop other players, play current
                for (i in 0 until (adapter?.itemCount ?: 0)) {
                    val player = adapter?.getPlayer(i)
                    if (i == position) {
                        player?.seekTo(0)
                        player?.playWhenReady = true
                    } else {
                        player?.playWhenReady = false
                    }
                }
            }
        })
    }

    override fun onPause() {
        super.onPause()
        adapter?.getPlayer(binding.viewPager.currentItem)?.playWhenReady = false
    }

    override fun onResume() {
        super.onResume()
        adapter?.getPlayer(binding.viewPager.currentItem)?.playWhenReady = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        adapter?.releaseAll()
        _binding = null
    }
}
