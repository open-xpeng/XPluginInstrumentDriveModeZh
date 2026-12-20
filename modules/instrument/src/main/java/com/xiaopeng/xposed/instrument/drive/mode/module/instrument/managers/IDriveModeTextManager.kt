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

package com.xiaopeng.xposed.instrument.drive.mode.module.instrument.managers

interface IDriveModeTextManager {

    /**
     * 把仪表盘文案翻译成中文。
     *
     * @param text 宿主原本要显示的文案
     * @return 中文文案；`null` 表示不需要替换，宿主文案原样显示
     */
    fun translate(text: CharSequence): CharSequence?

}
