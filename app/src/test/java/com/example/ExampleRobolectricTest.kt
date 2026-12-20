package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.FeatureRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("گوشی+", appName)
    }

    @Test
    fun `verify all 50 phone plus features exist and valid`() {
        assertEquals(50, FeatureRegistry.allFeatures.size)
        for (feat in FeatureRegistry.allFeatures) {
            assertNotNull(feat)
            assertTrue(feat.id in 1..50)
            assertTrue(feat.titleFa.isNotEmpty())
            assertTrue(feat.titleEn.isNotEmpty())
            assertTrue(feat.summaryFa.isNotEmpty())
            assertTrue(feat.tutorialSteps.isNotEmpty())
        }
    }
}
