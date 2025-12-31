package peak.chao.imagekit

class NativeLib {

    /**
     * A native method that is implemented by the 'imagekit' native library,
     * which is packaged with this application.
     */
    external fun stringFromJNI(): String

    companion object {
        // Used to load the 'imagekit' library on application startup.
        init {
            System.loadLibrary("imagekit")
        }
    }
}