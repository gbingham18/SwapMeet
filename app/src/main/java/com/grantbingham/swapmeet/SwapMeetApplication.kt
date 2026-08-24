package com.grantbingham.swapmeet

import android.app.Application
import coil3.ComponentRegistry
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.video.VideoFrameDecoder

class SwapMeetApplication : Application(), SingletonImageLoader.Factory {

    // Coil's default loader only decodes still images; registering
    // VideoFrameDecoder lets AsyncImage render a frame from video URIs
    // (listing thumbnails for uploaded videos).
    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components(
                ComponentRegistry.Builder()
                    .add(VideoFrameDecoder.Factory())
                    .build()
            )
            .build()
    }
}
