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

import com.xiaopeng.xposed.instrument.drive.mode.module.instrument.managers.IDriveModeTextManager

class ImplDriveModeTextManager : IDriveModeTextManager {

    override fun translate(text: CharSequence): CharSequence? {
        return when (text.toString().trim()) {
            "NORMAL", "STANDARD" -> "标准"
            "ECO"                -> "经济"
            "SPORT"              -> "运动"
            "SPORT+"             -> "运动+"
            "COMFORT"            -> "舒适"
            "ADAPTIVE"           -> "自适应"
            "OFFROAD"            -> "越野"
            "BOOST"              -> "超增压"
            "TUNING", "GEEK"     -> "极客"
            "XPEDAL"             -> "单踏板"
            "SNOW"               -> "雪地"
            "MUD"                -> "泥地"
            "SAND"               -> "沙地"
            else                 -> null
        }
    }

}
