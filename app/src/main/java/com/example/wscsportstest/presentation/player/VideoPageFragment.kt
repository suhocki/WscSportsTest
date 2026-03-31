package com.example.wscsportstest.presentation.player

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.example.wscsportstest.R
import com.example.wscsportstest.databinding.FragmentVideoPageBinding
import com.example.wscsportstest.domain.model.MatchPage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class VideoPageFragment : Fragment() {

    private var _binding: FragmentVideoPageBinding? = null
    private val binding get() = _binding!!

    private var player: ExoPlayer? = null
    private var matchPage: MatchPage? = null
    
    @Inject
    lateinit var dataSourceFactory: DataSource.Factory

    var onProgressUpdate: ((Float) -> Unit)? = null
    var onVideoEnded: (() -> Unit)? = null

    private var isActive = false

    companion object {
        private const val ARG_PAGE = "arg_page"

        fun newInstance(page: MatchPage): VideoPageFragment {
            val fragment = VideoPageFragment()
            val args = Bundle()
            args.putParcelable(ARG_PAGE, page)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        matchPage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable(ARG_PAGE, MatchPage::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable(ARG_PAGE)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()

        // Handle system bar insets for the score text
        ViewCompat.setOnApplyWindowInsetsListener(binding.tvScore) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                // Should be below status bar + progress container area
                // Progress container is at systemBars.top + 8dp margin + 4dp height + 8dp spacing
                topMargin = systemBars.top + resources.getDimensionPixelSize(R.dimen.video_page_score_margin_top)
            }
            insets
        }
    }

    private fun setupUI() {
        matchPage?.let { page ->
            binding.tvTitle.text = page.title
            binding.tvScore.text = getString(R.string.score_format, page.homeScore, page.awayScore)
        }
    }

    @OptIn(UnstableApi::class)
    private fun initializePlayer() {
        val page = matchPage ?: return
        if (player == null) {
            player = ExoPlayer.Builder(requireContext()).build().apply {
                val mediaItem = MediaItem.fromUri(page.videoUrl)
                val mediaSource = ProgressiveMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(mediaItem)
                
                setMediaSource(mediaSource)
                prepare()
                repeatMode = Player.REPEAT_MODE_OFF
                playWhenReady = isActive
                
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        _binding?.let { b ->
                            b.progressBar.visibility = if (playbackState == Player.STATE_BUFFERING) View.VISIBLE else View.GONE
                        }
                        when (playbackState) {
                            Player.STATE_READY -> if (isActive) startProgressUpdate()
                            Player.STATE_ENDED -> onVideoEnded?.invoke()
                        }
                    }
                })
            }
            binding.playerView.player = player
        }
    }

    fun play() {
        isActive = true
        player?.playWhenReady = true
        startProgressUpdate()
    }

    fun pause() {
        isActive = false
        player?.playWhenReady = false
        stopProgressUpdate()
    }

    private val progressRunnable = object : Runnable {
        override fun run() {
            player?.let { p ->
                if (p.duration > 0) {
                    val progress = p.currentPosition.toFloat() / p.duration
                    onProgressUpdate?.invoke(progress)
                }
                _binding?.root?.postDelayed(this, 32)
            }
        }
    }

    private fun startProgressUpdate() {
        _binding?.root?.let {
            it.removeCallbacks(progressRunnable)
            it.post(progressRunnable)
        }
    }

    private fun stopProgressUpdate() {
        _binding?.root?.removeCallbacks(progressRunnable)
    }

    private fun releasePlayer() {
        stopProgressUpdate()
        player?.release()
        player = null
    }

    override fun onStart() {
        super.onStart()
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
            initializePlayer()
        }
    }

    override fun onResume() {
        super.onResume()
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.M || player == null) {
            initializePlayer()
        }
    }

    override fun onPause() {
        super.onPause()
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.M) {
            releasePlayer()
        }
    }

    override fun onStop() {
        super.onStop()
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
            releasePlayer()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    @OptIn(UnstableApi::class)
    fun setResizeMode(mode: Int) {
        binding.playerView.resizeMode = mode
    }
}
