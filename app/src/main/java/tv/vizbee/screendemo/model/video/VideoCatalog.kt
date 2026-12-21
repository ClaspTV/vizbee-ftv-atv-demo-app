package tv.vizbee.screendemo.model.video

import tv.vizbee.screendemo.R

object VideoCatalog {
    const val ELEPHANTS_DREAM = "elephants"
    const val TEARS_OF_STEEL = "tears"
    const val AKAMAI_LIVE_STREAM = "akamai-live-stream"
    const val SINTEL = "sintel"
    const val BIG_BUCK_BUNNY = "BIG_BUCK_BUNNY"

    private val videoDataList = listOf(
        Video(
            title = "Elephant's Dream",
            guid = ELEPHANTS_DREAM,
            videoURL = "https://d2zihajmogu5jn.cloudfront.net/elephantsdream/hls/ed_hd.m3u8",
            imageUrl = "https://s3.amazonaws.com/vizbee/images/demoapp/elephants_dream.jpg",
            imageRes = R.drawable.elephantdream_720x1024
        ),
        Video(
            title = "Tears of Steel",
            guid = TEARS_OF_STEEL,
            videoURL = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            imageUrl = "https://s3.amazonaws.com/vizbee/images/demoapp/20732e42e9cec9dcf99dc305cb6615e3.jpg",
            imageRes = R.drawable.tearsofsteel_720x1024
        ),
        Video(
            title = "Akamai Live Stream",
            guid = AKAMAI_LIVE_STREAM,
            videoURL = "https://ireplay.tv/test/blender.m3u8",
            imageUrl = "https://chiefit.me/wp-content/uploads/2018/04/Akamai-Logo835x396.jpg",
            imageRes = R.drawable.akamailive_720x1024,
            isLive = true
        ),
        Video(
            title = "Sintel",
            guid = SINTEL,
            videoURL = "https://www.peach.themazzone.com/durian/movies/sintel-1280-surround.mp4",
            imageUrl = "https://s3.amazonaws.com/vizbee/images/demoapp/sintel.jpg",
            imageRes = R.drawable.sintel_720x1024
        ),
//        Video(
//            title = "Big Buck Bunny",
//            guid = BIG_BUCK_BUNNY,
//            videoURL = "http://commondatastorage.googleapis.com/gtv-videos-bucket/big_buck_bunny_1080p.mp4",
//            imageUrl = "https://s3.amazonaws.com/vizbee/images/demoapp/sintel.jpg",
//            imageRes = R.drawable.bigbuckbunny_720x1024
//        )
    )

    val all: Map<String, Video> = videoDataList.associate { video ->
        video.guid to Video(
            title = video.title,
            guid = video.guid,
            videoURL = video.videoURL,
            imageUrl = video.imageUrl,
            imageRes = video.imageRes,
            isLive = video.isLive
        )
    }
}