package com.example.wscsportstest.presentation.player

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.wscsportstest.R
import com.example.wscsportstest.databinding.FragmentVideoPageBinding
import com.example.wscsportstest.domain.model.MatchPage

class VideoPageFragment : Fragment() {

    private var _binding: FragmentVideoPageBinding? = null
    private val binding get() = _binding!!

    private var player: ExoPlayer? = null
    private var matchPage: MatchPage? = null
    
    var onProgressUpdate: ((Float) -> Unit)? = null
    var onVideoEnded: (() -> Unit)? = null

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
    }

    private fun setupUI() {
        matchPage?.let { page ->
            binding.tvTitle.text = page.title
            binding.tvScore.text = getString(R.string.score_format, page.homeScore, page.awayScore)
        }
    }

    private fun initializePlayer() {
        val page = matchPage ?: return
        if (player == null) {
            player = ExoPlayer.Builder(requireContext()).build().apply {
                setMediaItem(MediaItem.fromUri(page.videoUrl))
                prepare()
                // Repeat mode is OFF to detect end of video for auto-advance
                repeatMode = Player.REPEAT_MODE_OFF
                playWhenReady = true
                
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_READY -> startProgressUpdate()
                            Player.STATE_ENDED -> onVideoEnded?.invoke()
                        }
                    }
                })
            }
            binding.playerView.player = player
        }
    }

    private val progressRunnable = object : Runnable {
        override fun run() {
            player?.let { p ->
                if (p.duration > 0) {
                    val progress = p.currentPosition.toFloat() / p.duration
                    onProgressUpdate?.invoke(progress)
                }
                binding.root.postDelayed(this, 32)
            }
        }
    }

    private fun startProgressUpdate() {
        binding.root.removeCallbacks(progressRunnable)
        binding.root.post(progressRunnable)
    }

    private fun stopProgressUpdate() {
        binding.root.removeCallbacks(progressRunnable)
    }

    private fun releasePlayer() {
        stopProgressUpdate()
        player?.release()
        player = null
    }

    override fun onResume() {
        super.onResume()
        initializePlayer()
    }

    override fun onPause() {
        super.onPause()
        releasePlayer()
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
