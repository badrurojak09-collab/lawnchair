/*
 * Copyright 2026, HyperIOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package app.lawnchair.preferences2

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.android.launcher3.R

/**
 * HyperIOS: applies the iOS icon and folder shape one time on installs that already store a
 * shape, because a saved value wins over a new default. The marker key keeps the shape that
 * the user picks later.
 */
class IosIconShapeMigration(private val context: Context) : DataMigration<Preferences> {

    override suspend fun shouldMigrate(currentData: Preferences): Boolean =
        !currentData.contains(MIGRATION_DONE)

    override suspend fun migrate(currentData: Preferences): Preferences {
        val iconShape = context.getString(R.string.config_default_icon_shape)
        val folderShape = context.getString(R.string.config_default_folder_shape)
        return currentData.toMutablePreferences().apply {
            this[ICON_SHAPE] = iconShape
            this[FOLDER_SHAPE] = folderShape
            this[MIGRATION_DONE] = true
        }.toPreferences()
    }

    override suspend fun cleanUp() = Unit

    companion object {
        private val MIGRATION_DONE = booleanPreferencesKey("ios_icon_shape_migration_v1")
        private val ICON_SHAPE = stringPreferencesKey("icon_shape")
        private val FOLDER_SHAPE = stringPreferencesKey("folder_shape")
    }
}
