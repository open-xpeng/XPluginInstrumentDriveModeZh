/*
 * Copyright 2026 OpenXpeng
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.xiaopeng.xposed.instrument.drive.mode

import android.app.Application
import android.os.Handler
import android.os.Looper
import com.xiaopeng.xposed.instrument.drive.mode.managers.ILoggerManager
import com.xiaopeng.xposed.instrument.drive.mode.managers.impls.ImplLoggerManager
import com.xiaopeng.xposed.instrument.drive.mode.module.instrument.InstrumentApplicationOnCreateCompletableOnSubscribe
import com.xiaopeng.xposed.instrument.drive.mode.xposed.logger.LoggerKoin
import com.xiaopeng.xposed.instrument.drive.mode.xposed.wrappers.IXposedHookLoadPackageCatching
import com.xiaopeng.xposed.instrument.drive.mode.xposed.wrappers.XCMethodHookWrapper
import com.xiaopeng.xposed.instrument.drive.mode.xposed.wrappers.XposedHelpersWrapper
import de.robv.android.xposed.callbacks.XC_LoadPackage
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.CompletableOnSubscribe
import io.reactivex.rxjava3.observers.DisposableCompletableObserver
import io.reactivex.rxjava3.schedulers.Schedulers
import org.koin.android.ext.koin.androidContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class XposedMain constructor() : IXposedHookLoadPackageCatching {

    override fun handleLoadPackageCatching(loadPackageParam: XC_LoadPackage.LoadPackageParam) {
        XposedHelpersWrapper.findAndHookMethod(clazz = Application::class.java, methodName = "onCreate", XposedCallbackApplicationOnCreate(mLoadPackageParam = loadPackageParam))
    }

    private class XposedCallbackApplicationOnCreate(private val mLoadPackageParam: XC_LoadPackage.LoadPackageParam) : XCMethodHookWrapper(), KoinComponent {

        private val mLoggerManager: ILoggerManager by inject()

        override fun beforeHookedMethodCatching(methodHookParam: MethodHookParam) {
            super.beforeHookedMethodCatching(methodHookParam)
            val application = methodHookParam.thisObject as Application
            onApplicationOnCreate(application)
        }

        private fun onApplicationOnCreate(application: Application) {
            // 只处理仪表盘进程，其它进程直接放行，避免误装 Hook。
            val module: CompletableOnSubscribe? = when (mLoadPackageParam.packageName) {
                "com.xiaopeng.instrument" -> InstrumentApplicationOnCreateCompletableOnSubscribe
                else                      -> null
            }

            if (module == null) {
                return
            }

            initKoin(application)

            mLoggerManager.init()
                .subscribeOn(Schedulers.io())
                .andThen(Completable.create(module))
                .subscribe(ModuleLoadCompletableObserver())
        }

        private fun initKoin(application: Application) {
            val mKoinCommonModule: Module = module {
                // @formatter:off
                single           { mLoadPackageParam }
                single<Handler > { Handler(Looper.getMainLooper()) }
                single<Long>     { BuildConfig.APPLICATION_ID.hashCode().toUInt().toLong() }
                // @formatter:on
            }

            val mKoinModuleManager: Module = module {
                // @formatter:off
                single<ILoggerManager        > { ImplLoggerManager       ()  }
                // @formatter:on
            }

            startKoin {
                logger(logger = LoggerKoin)
                androidContext(androidContext = application)
                modules(listOf(mKoinCommonModule, mKoinModuleManager))
            }
        }

        private class ModuleLoadCompletableObserver : DisposableCompletableObserver(), KoinComponent {

            private val mLogger: Logger = LoggerFactory.getLogger(this.javaClass.simpleName)

            override fun onStart() {
                super.onStart()
            }

            override fun onComplete() {
                mLogger.info("XposedHookApplicationOnCreate =========================[START]=========================")
                mLogger.info("XposedHookApplicationOnCreate versionName={}, versionCode={}", BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
            }

            override fun onError(e: Throwable) {
                mLogger.error("XposedHookApplicationOnCreate =========================[ERROR]=========================")
                mLogger.error("XposedHookApplicationOnCreate:onError", e)
            }
        }

    }


}
