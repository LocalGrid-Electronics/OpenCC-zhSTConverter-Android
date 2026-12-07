package lkg.softwares.opencc.zhstcvt

import android.app.Application
import com.generalk1ng.sokkuri.Sokkuri
import com.generalk1ng.sokkuri.init

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 初始化 Sokkuri 引擎
        Sokkuri.init(this)
    }
}