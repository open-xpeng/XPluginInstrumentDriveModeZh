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

package com.xiaopeng.xposed.instrument.drive.mode.module.instrument.modules

import android.content.Context
import android.view.ViewGroup
import android.widget.TextView
import com.xiaopeng.xposed.instrument.drive.mode.module.instrument.commons.XC_MethodHookSafe
import com.xiaopeng.xposed.instrument.drive.mode.module.instrument.managers.IDriveModeTextManager
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import io.reactivex.rxjava3.core.CompletableEmitter
import io.reactivex.rxjava3.core.CompletableOnSubscribe
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.slf4j.Logger
import org.slf4j.LoggerFactory

internal object CommonViewUpdateDrivingModeCompletableOnSubscribe : CompletableOnSubscribe, KoinComponent {

    private val mAppContext: Context by inject()
    private val mDriveModeTextManager: IDriveModeTextManager by inject()

    private var mHookHandle: XC_MethodHook.Unhook? = null
    private val mLogger: Logger = LoggerFactory.getLogger(this.javaClass.simpleName)

    override fun subscribe(emitter: CompletableEmitter) {
        if (mHookHandle != null) {
            emitter.onComplete()
            return
        }

        mHookHandle = XposedHelpers.findAndHookMethod(
            /* className         = */ "com.xiaopeng.instrument.widget.CommonView",
            /* classLoader       = */ mAppContext.classLoader,
            /* methodName        = */ "updateDrivingMode",
            /* parameterTypes    = */ Int::class.javaPrimitiveType,
            /* callback          = */ mOnUpdateDrivingModeHook,
        )
        emitter.onComplete()
    }

    private val mOnUpdateDrivingModeHook: XC_MethodHookSafe = object : XC_MethodHookSafe() {

        override fun afterHookedMethodCatching(param: MethodHookParam) {
            val commonView: ViewGroup = param.thisObject as? ViewGroup ?: run {
                mLogger.warn("CommonViewUpdateDrivingModeCompletableOnSubscribe:afterHookedMethodCatching thisObject can not convter ViewGroup, thisObject={}", param.thisObject)
                return
            }

            val view: TextView = XposedHelpers.getObjectField(commonView, "mDrivingModeIv") as? TextView ?: run {
                mLogger.warn("CommonViewUpdateDrivingModeCompletableOnSubscribe:afterHookedMethodCatching mDrivingModeIv is null")
                return
            }

            val text: CharSequence? = mDriveModeTextManager.translate(view.text)
            if (text.isNullOrBlank()) {
                return
            }
            view.text = text
        }
    }

}
