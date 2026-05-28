package com.callerid.call.blocker.security.ui.intro

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.nlbn.ads.util.Admob

class ViewPagerSlideAdapter(fa: FragmentActivity, private val pos: Int) : FragmentStateAdapter(
    fa,
) {
    override fun getItemId(position: Int): Long {
        return when (pos) {
            0 -> when (position) {
                IntroPage.FIRST.ordinal -> 1L
                IntroPage.SECOND.ordinal -> 2L
                IntroPage.THIRD.ordinal -> 3L
                IntroPage.FOURTH.ordinal -> 4L
                IntroPage.FIFTH.ordinal -> 5L
                IntroPage.SIXTH.ordinal -> 6L
                else -> position.toLong()
            }

            1 -> when (position) {
                0 -> 1L
                1 -> 2L
                2 -> 3L
                3 -> 4L
                4 -> 6L
                else -> position.toLong()
            }

            2 -> when (position) {
                0 -> 1L
                1 -> 2L
                2 -> 4L
                3 -> 5L
                4 -> 6L
                else -> position.toLong()
            }

            3 -> when (position) {
                0 -> 1L
                1 -> 2L
                2 -> 4L
                3 -> 6L
                else -> position.toLong()
            }

            else -> position.toLong()
        }
    }

    override fun getItemCount(): Int {
        return when (pos) {
            0 -> 6
            1 -> 5
            2 -> 5
            3 -> 4
            else -> 4
        }
    }


    override fun createFragment(position: Int): Fragment {
        return when (pos) {
            0 -> {
                when (position) {
                    IntroPage.FIRST.ordinal -> FragmentIntro.Companion.newInstance(
                        IntroPage.FIRST.ordinal
                    )

                    IntroPage.SECOND.ordinal -> FragmentIntro.Companion.newInstance(
                        IntroPage.SECOND.ordinal
                    )

                    IntroPage.THIRD.ordinal -> FragmentIntro.Companion.newInstance(
                        IntroPage.THIRD.ordinal
                    )

                    IntroPage.FOURTH.ordinal -> FragmentIntro.Companion.newInstance(
                        IntroPage.FOURTH.ordinal
                    )

                    IntroPage.FIFTH.ordinal -> FragmentIntro.Companion.newInstance(
                        IntroPage.FIFTH.ordinal
                    )

                    IntroPage.SIXTH.ordinal -> FragmentIntro.Companion.newInstance(
                        IntroPage.SIXTH.ordinal
                    )

                    else -> throw IllegalStateException()
                }
            }

            1 -> {
                when (position) {
                    0 -> FragmentIntro.Companion.newInstance(IntroPage.FIRST.ordinal)
                    1 -> FragmentIntro.Companion.newInstance(IntroPage.SECOND.ordinal)
                    2 -> FragmentIntro.Companion.newInstance(IntroPage.THIRD.ordinal)
                    3 -> FragmentIntro.Companion.newInstance(IntroPage.FOURTH.ordinal)
                    4 -> FragmentIntro.Companion.newInstance(IntroPage.SIXTH.ordinal)
                    else -> throw IllegalStateException()
                }
            }

            2 -> {
                when (position) {
                    0 -> FragmentIntro.Companion.newInstance(IntroPage.FIRST.ordinal)
                    1 -> FragmentIntro.Companion.newInstance(IntroPage.SECOND.ordinal)
                    2 -> FragmentIntro.Companion.newInstance(IntroPage.FOURTH.ordinal)
                    3 -> FragmentIntro.Companion.newInstance(IntroPage.FIFTH.ordinal)
                    4 -> FragmentIntro.Companion.newInstance(IntroPage.SIXTH.ordinal)
                    else -> throw IllegalStateException()
                }
            }

            3 -> {
                when (position) {
                    0 -> FragmentIntro.Companion.newInstance(IntroPage.FIRST.ordinal)
                    1 -> FragmentIntro.Companion.newInstance(IntroPage.SECOND.ordinal)
                    2 -> FragmentIntro.Companion.newInstance(IntroPage.FOURTH.ordinal)
                    3 -> FragmentIntro.Companion.newInstance(IntroPage.SIXTH.ordinal)
                    else -> throw IllegalStateException()
                }
            }

            else -> {
                when (position) {
                    0 -> FragmentIntro.Companion.newInstance(IntroPage.FIRST.ordinal)
                    1 -> FragmentIntro.Companion.newInstance(IntroPage.SECOND.ordinal)
                    2 -> FragmentIntro.Companion.newInstance(IntroPage.FOURTH.ordinal)
                    3 -> FragmentIntro.Companion.newInstance(IntroPage.SIXTH.ordinal)
                    else -> throw IllegalStateException()
                }
            }
        }

    }

    enum class IntroPage {
        FIRST,
        SECOND,
        THIRD,
        FOURTH,
        FIFTH,
        SIXTH
        ;

        companion object {
            fun getImageResId(position: Int): Int {
                return when (position) {
                    FIRST.ordinal -> {
//                        if (Admob.getInstance().isLoadFullAds) R.drawable.ic_slide_intro_1 else R.drawable.ic_intro_1_nor
                        R.drawable.ic_slide_intro_1
                    }

                    SECOND.ordinal -> {
                        if (Admob.getInstance().isLoadFullAds) R.drawable.ic_slide_intro_2 else R.drawable.ic_intro_2_nor
                    }

                    THIRD.ordinal -> {
                        R.drawable.ic_slide_intro_3
                    }

                    FOURTH.ordinal -> {
                        R.drawable.ic_slide_intro_3
                    }

                    FIFTH.ordinal -> {
                        if (Admob.getInstance().isLoadFullAds) R.drawable.ic_slide_intro_3 else R.drawable.ic_intro_3_nor
                    }
                    SIXTH.ordinal -> {
                        if (Admob.getInstance().isLoadFullAds) R.drawable.ic_slide_intro_4 else R.drawable.ic_intro_4_nor
                    }
                    else -> {
                        if (Admob.getInstance().isLoadFullAds) R.drawable.ic_slide_intro_4 else R.drawable.ic_intro_4_nor
                    }
                }
            }

            fun getIntroduceTitle(position: Int): Int {
                return when (position) {
                    FIRST.ordinal -> {
                        R.string.title_intro_1
                    }

                    SECOND.ordinal -> {
                        R.string.title_intro_2
                    }

                    THIRD.ordinal -> {
                        R.string.title_intro_3
                    }

                    FOURTH.ordinal -> {
                        R.string.title_intro_3
                    }

                    FIFTH.ordinal -> {
                        R.string.title_intro_3
                    }
                    SIXTH.ordinal -> {
                        R.string.title_intro_4
                    }

                    else -> {
                        R.string.title_intro_4
                    }
                }
            }

            fun getIntroduceDescription(position: Int): Int {
                return when (position) {
                    FIRST.ordinal -> {
                        R.string.content_intro_1
                    }

                    SECOND.ordinal -> {
                        R.string.content_intro_2
                    }

                    THIRD.ordinal -> {
                        R.string.content_intro_3
                    }

                    FOURTH.ordinal -> {
                        R.string.content_intro_3
                    }

                    FIFTH.ordinal -> {
                        R.string.content_intro_3
                    }
                    SIXTH.ordinal -> {
                        R.string.content_intro_4
                    }

                    else -> {
                        R.string.content_intro_4
                    }
                }
            }
        }
    }
}
