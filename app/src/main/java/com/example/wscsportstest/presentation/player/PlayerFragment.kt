package com.example.wscsportstest.presentation.player

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.example.wscsportstest.R
import com.example.wscsportstest.databinding.FragmentPlayerBinding
import com.example.wscsportstest.domain.model.Match
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PlayerFragment : Fragment() {

    private var _binding: FragmentPlayerBinding? = null
    private val binding get() = _binding!!

    private var adapter: PlayerAdapter? = null
    private var lastPosition = -1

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

        // Force light icons because background is black
        val window = requireActivity().window
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false

        // Handle system bar insets for the progress container
        ViewCompat.setOnApplyWindowInsetsListener(binding.llProgressContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = systemBars.top + resources.getDimensionPixelSize(R.dimen.progress_container_margin_top)
            }
            insets
        }

        val match = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("match", Match::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("match")
        } ?: return

        setupViewPager(match)
        setupProgressBars(match.pages.size)
        
        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        // Ensure the first page starts playing
        binding.viewPager.post {
            if (lastPosition == -1) {
                handlePageChange(0)
            }
        }
    }

    private fun setupViewPager(match: Match) {
        adapter = PlayerAdapter(this, match.pages)
        binding.viewPager.adapter = adapter
        binding.viewPager.orientation = ViewPager2.ORIENTATION_VERTICAL
        binding.viewPager.offscreenPageLimit = 1 // Prefetch next/previous page

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                handlePageChange(position)
            }
        })
    }

    private fun handlePageChange(position: Int) {
        updateProgressState(position)
        
        // Pause previous fragment
        if (lastPosition != -1 && lastPosition != position) {
            val prevFragment = childFragmentManager.findFragmentByTag("f$lastPosition") as? VideoPageFragment
            prevFragment?.pause()
        }

        // Play current fragment
        val currentFragment = childFragmentManager.findFragmentByTag("f$position") as? VideoPageFragment
        currentFragment?.play()
        attachProgressUpdater(position, currentFragment)
        
        lastPosition = position
    }

    private fun attachProgressUpdater(position: Int, fragment: VideoPageFragment?) {
        val activeFragment = fragment ?: (childFragmentManager.findFragmentByTag("f$position") as? VideoPageFragment)
        activeFragment?.onProgressUpdate = { progress ->
            val activeView = binding.llProgressContainer.getChildAt(position)
            activeView?.background?.level = (progress * 10000).toInt()
        }
        activeFragment?.onVideoEnded = {
            val nextItem = binding.viewPager.currentItem + 1
            if (nextItem < (adapter?.itemCount ?: 0)) {
                binding.viewPager.currentItem = nextItem
            }
        }
    }

    private fun setupProgressBars(size: Int) {
        binding.llProgressContainer.removeAllViews()
        val margin = resources.getDimensionPixelSize(R.dimen.progress_segment_margin)
        for (i in 0 until size) {
            val progressView = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
                ).apply {
                    setMargins(margin, 0, margin, 0)
                }
                setBackgroundResource(R.drawable.bg_progress_segment_empty)
            }
            binding.llProgressContainer.addView(progressView)
        }
        updateProgressState(0)
    }

    private fun updateProgressState(currentPosition: Int) {
        for (i in 0 until binding.llProgressContainer.childCount) {
            val view = binding.llProgressContainer.getChildAt(i)
            when {
                i < currentPosition -> {
                    view.setBackgroundResource(R.drawable.bg_progress_segment_full)
                    view.background.level = 10000
                }
                i == currentPosition -> {
                    view.setBackgroundResource(R.drawable.bg_progress_segment_active)
                    view.background.level = 0
                }
                else -> {
                    view.setBackgroundResource(R.drawable.bg_progress_segment_empty)
                    view.background.level = 0
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
