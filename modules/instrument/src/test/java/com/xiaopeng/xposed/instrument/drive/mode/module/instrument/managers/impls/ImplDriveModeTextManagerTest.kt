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

package com.xiaopeng.xposed.instrument.drive.mode.module.instrument.managers.impls

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImplDriveModeTextManagerTest {

    private val mManager: ImplDriveModeTextManager = ImplDriveModeTextManager()

    @Test
    fun translate_hostDrivingModeNames() {
        // 宿主 assets/driving_mode.json 当前实际放出的 5 个文案。
        assertEquals("标准", mManager.translate("STANDARD"))
        assertEquals("经济", mManager.translate("ECO"))
        assertEquals("运动", mManager.translate("SPORT"))
        assertEquals("单踏板", mManager.translate("XPEDAL"))
        assertEquals("舒适", mManager.translate("COMFORT"))
    }

    @Test
    fun translate_aliasAndDefensiveNames() {
        assertEquals("标准", mManager.translate("NORMAL"))
        assertEquals("运动+", mManager.translate("SPORT+"))
        assertEquals("自适应", mManager.translate("ADAPTIVE"))
        assertEquals("越野", mManager.translate("OFFROAD"))
        assertEquals("超增压", mManager.translate("BOOST"))
        assertEquals("极客", mManager.translate("TUNING"))
        assertEquals("极客", mManager.translate("GEEK"))
        assertEquals("雪地", mManager.translate("SNOW"))
        assertEquals("泥地", mManager.translate("MUD"))
        assertEquals("沙地", mManager.translate("SAND"))
    }

    @Test
    fun translate_trimsWhitespace() {
        assertEquals("运动", mManager.translate(" SPORT "))
        assertEquals("标准", mManager.translate("\nSTANDARD\t"))
    }

    @Test
    fun translate_passesThroughUnknownOrChineseText() {
        assertNull(mManager.translate("READY"))
        assertNull(mManager.translate("km/h"))
        assertNull(mManager.translate("D"))
        assertNull(mManager.translate(""))
        assertNull(mManager.translate("标准"))
    }

}
