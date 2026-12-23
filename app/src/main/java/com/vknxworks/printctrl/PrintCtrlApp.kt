package com.vknxworks.printctrl

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory

class PrintCtrlApp : Application(), SingletonImageLoader.Factory {
    lateinit var container: AppContainer
        private set

    /** "Forgot PIN?" is finished here, before Android starts anything else of the app. */
    override fun attachBaseContext(base: android.content.Context) {
        super.attachBaseContext(base)
        com.vknxworks.printctrl.data.lock.LockReset.finish(this)
    }

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        com.vknxworks.printctrl.data.lock.LockReset.tellIfFailed(this)
        // The launcher keeps a widget's last picture: after "Forgot PIN?" no printer or file name stays on it.
        if (com.vknxworks.printctrl.data.lock.LockReset.finished) com.vknxworks.printctrl.widget.ProgressWidget.redraw(this)
    }

    /** Covers go through the app's own clients, so the same rules apply as everywhere else. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { container.imageCalls })) }
            .build()
}
