package com.example.wscsportstest.presentation.player

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.wscsportstest.domain.model.MatchPage

class PlayerAdapter(
    fragment: Fragment,
    private val pages: List<MatchPage>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = pages.size

    override fun createFragment(position: Int): Fragment {
        return VideoPageFragment.newInstance(pages[position])
    }
}
