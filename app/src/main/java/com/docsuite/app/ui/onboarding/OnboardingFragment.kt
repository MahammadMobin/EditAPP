package com.docsuite.app.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.docsuite.app.R
import com.docsuite.app.domain.repository.SettingsRepository
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingFragment : Fragment() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_onboarding, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val viewPager = view.findViewById<ViewPager2>(R.id.view_pager)
        val tabLayout = view.findViewById<TabLayout>(R.id.tab_layout)
        val btnNext = view.findViewById<MaterialButton>(R.id.btn_next)
        val btnSkip = view.findViewById<MaterialButton>(R.id.btn_skip)
        val btnGetStarted = view.findViewById<MaterialButton>(R.id.btn_get_started)

        val adapter = OnboardingPagerAdapter(this)
        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == adapter.itemCount - 1) {
                    btnNext.gone()
                    btnSkip.gone()
                    btnGetStarted.show()
                } else {
                    btnNext.show()
                    btnSkip.show()
                    btnGetStarted.gone()
                }
            }
        })

        btnNext.setOnClickListener {
            viewPager.currentItem = viewPager.currentItem + 1
        }

        val finishOnboarding = {
            viewLifecycleOwner.lifecycleScope.launch {
                settingsRepository.setOnboardingCompleted(true)
                findNavController().navigate(R.id.action_onboardingFragment_to_homeFragment)
            }
        }

        btnSkip.setOnClickListener { finishOnboarding() }
        btnGetStarted.setOnClickListener { finishOnboarding() }
    }

    inner class OnboardingPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int = 3

        override fun createFragment(position: Int): Fragment {
            return OnboardingPageFragment.newInstance(position)
        }
    }

    class OnboardingPageFragment : Fragment() {
        companion object {
            fun newInstance(position: Int): OnboardingPageFragment {
                return OnboardingPageFragment().apply {
                    arguments = Bundle().apply { putInt("position", position) }
                }
            }
        }

        override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
            val view = inflater.inflate(R.layout.fragment_onboarding_page, container, false)
            val position = arguments?.getInt("position") ?: 0

            val ivIcon = view.findViewById<ImageView>(R.id.iv_icon)
            val tvTitle = view.findViewById<TextView>(R.id.tv_title)
            val tvDesc = view.findViewById<TextView>(R.id.tv_desc)

            when (position) {
                0 -> {
                    ivIcon.setImageResource(R.drawable.ic_note)
                    tvTitle.text = getString(R.string.onboarding_title_1)
                    tvDesc.text = getString(R.string.onboarding_desc_1)
                }
                1 -> {
                    ivIcon.setImageResource(R.drawable.ic_draw)
                    tvTitle.text = getString(R.string.onboarding_title_2)
                    tvDesc.text = getString(R.string.onboarding_desc_2)
                }
                2 -> {
                    ivIcon.setImageResource(R.drawable.ic_settings)
                    tvTitle.text = getString(R.string.onboarding_title_3)
                    tvDesc.text = getString(R.string.onboarding_desc_3)
                }
            }
            return view
        }
    }
}
