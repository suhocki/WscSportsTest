package com.example.wscsportstest.presentation.player

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.RecyclerView
import com.example.wscsportstest.R
import com.example.wscsportstest.databinding.ItemVideoPageBinding
import com.example.wscsportstest.domain.model.MatchPage

class PlayerAdapter(
    private val pages: List<MatchPage>
) : RecyclerView.Adapter<PlayerAdapter.PlayerViewHolder>() {

    private val players = mutableMapOf<Int, ExoPlayer>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayerViewHolder {
        val binding = ItemVideoPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PlayerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlayerViewHolder, position: Int) {
        holder.bind(pages[position], position)
    }

    override fun onViewRecycled(holder: PlayerViewHolder) {
        super.onViewRecycled(holder)
        val position = holder.bindingAdapterPosition
        players[position]?.release()
        players.remove(position)
    }

    override fun getItemCount(): Int = pages.size

    inner class PlayerViewHolder(val binding: ItemVideoPageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(page: MatchPage, position: Int) {
            binding.tvTitle.text = page.title
            binding.tvScore.text = binding.root.context.getString(
                R.string.score_format,
                page.homeScore,
                page.awayScore
            )
            
            val context = binding.root.context
            val player = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(page.videoUrl))
                prepare()
                repeatMode = ExoPlayer.REPEAT_MODE_ONE
                playWhenReady = false
            }
            
            binding.playerView.player = player
            players[position] = player
        }
    }

    fun getPlayer(position: Int): ExoPlayer? = players[position]

    fun releaseAll() {
        players.values.forEach { it.release() }
        players.clear()
    }
}
