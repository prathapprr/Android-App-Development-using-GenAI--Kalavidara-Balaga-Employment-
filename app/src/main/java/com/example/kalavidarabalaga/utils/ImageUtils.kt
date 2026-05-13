package com.example.kalavidarabalaga.utils

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.facebook.shimmer.Shimmer
import com.facebook.shimmer.ShimmerDrawable

/**
 * Utility extension to load images with a Shimmer effect and persistent disk caching.
 * DiskCacheStrategy.ALL ensures that once downloaded, the image is never downloaded again
 * unless the cache is cleared, providing excellent network resilience.
 */
fun ImageView.loadWithShimmer(url: String) {
    val shimmer = Shimmer.AlphaHighlightBuilder()
        .setDuration(1800)
        .setBaseAlpha(0.7f)
        .setHighlightAlpha(0.9f)
        .setDirection(Shimmer.Direction.LEFT_TO_RIGHT)
        .setAutoStart(true)
        .build()

    val shimmerDrawable = ShimmerDrawable().apply {
        setShimmer(shimmer)
    }

    Glide.with(this.context)
        .load(url)
        .placeholder(shimmerDrawable)
        .error(android.R.drawable.ic_menu_gallery)
        .diskCacheStrategy(DiskCacheStrategy.ALL)
        .transition(DrawableTransitionOptions.withCrossFade())
        .into(this)
}
