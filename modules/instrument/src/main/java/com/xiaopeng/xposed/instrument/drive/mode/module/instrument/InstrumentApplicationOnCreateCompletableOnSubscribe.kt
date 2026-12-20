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

package com.xiaopeng.xposed.instrument.drive.mode.module.instrument

import com.xiaopeng.xposed.instrument.drive.mode.module.instrument.managers.IDriveModeTextManager
import com.xiaopeng.xposed.instrument.drive.mode.module.instrument.managers.impls.ImplDriveModeTextManager
import com.xiaopeng.xposed.instrument.drive.mode.module.instrument.modules.CommonViewUpdateDrivingModeCompletableOnSubscribe
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.CompletableEmitter
import io.reactivex.rxjava3.core.CompletableOnSubscribe
import io.reactivex.rxjava3.observers.DisposableCompletableObserver
import org.koin.core.component.KoinComponent
import org.koin.core.context.loadKoinModules
import org.koin.core.module.Module
import org.koin.dsl.module

object InstrumentApplicationOnCreateCompletableOnSubscribe : CompletableOnSubscribe, KoinComponent {

    override fun subscribe(emitter: CompletableEmitter) {
        loadKoinModules(mInstrumentKoinModule)

        val modules: Array<Completable> = arrayOf(
            Completable.create(CommonViewUpdateDrivingModeCompletableOnSubscribe),
        )

        Completable.complete()
            .andThen(Completable.mergeArrayDelayError(*modules))
            .subscribe(ObserverToCompletableEmitter(mEmitter = emitter))
    }

    private val mInstrumentKoinModule: Module = module {
        // @formatter:off
        single<IDriveModeTextManager> { ImplDriveModeTextManager() }
        // @formatter:on
    }

    private class ObserverToCompletableEmitter(private val mEmitter: CompletableEmitter) : DisposableCompletableObserver() {
        override fun onComplete() {
            mEmitter.onComplete()
        }

        override fun onError(e: Throwable) {
            mEmitter.onError(e)
        }
    }

}
