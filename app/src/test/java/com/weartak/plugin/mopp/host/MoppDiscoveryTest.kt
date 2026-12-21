package com.weartak.plugin.mopp.host

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.VectorDrawable
import android.util.TypedValue
import com.weartak.plugin.mopp.BuildConfig
import com.weartak.plugin.mopp.R
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MoppDiscoveryTest {
    @Test fun pluginMenuDiscoveryExposesServiceAndExternalActivity() {
        val context = RuntimeEnvironment.getApplication()
        val pluginName = if (BuildConfig.DEV_BUILD) "MOPP Dev" else "MOPP"
        assertEquals(pluginName, context.getString(R.string.app_name))
        assertEquals("WearTAK Plugin $pluginName", context.applicationInfo.loadLabel(context.packageManager).toString())
        assertEquals(R.mipmap.mopp_launcher, context.applicationInfo.icon)
        val services = context.packageManager.queryIntentServices(
            Intent("com.weartak.plugin.action.PLUGIN_SERVICE")
                .addCategory(Intent.CATEGORY_DEFAULT)
                .setPackage(BuildConfig.APPLICATION_ID),
            PackageManager.GET_META_DATA,
        )
        assertEquals(1, services.size)
        val service = services.single().serviceInfo
        assertEquals(MoppPluginService::class.java.name, service.name)
        assertEquals(pluginName, service.metaData.getString("com.weartak.plugin.DISPLAY_NAME"))
        assertTrue(service.exported)
        assertEquals(
            if (BuildConfig.DEV_BUILD) "com.weartak.wearos.dev.permission.BIND_PLUGIN"
            else "com.weartak.plugin.permission.BIND_PLUGIN",
            service.permission,
        )
        assertEquals(
            if (BuildConfig.DEV_BUILD) "Protective posture (Dev)" else "Protective posture",
            service.metaData.getString("com.weartak.plugin.MENU_SUBTITLE"),
        )
        val launcher = context.packageManager.getLaunchIntentForPackage(BuildConfig.APPLICATION_ID)
        assertNotNull(launcher)
        assertEquals("com.weartak.plugin.mopp.MoppActivity", launcher!!.component!!.className)
        val activity = context.packageManager.getActivityInfo(launcher.component!!, 0)
        assertEquals("WearTAK Plugin $pluginName", activity.loadLabel(context.packageManager).toString())
    }

    @Test fun devDoesNotOwnOrRequestProductionBindPermission() {
        if (!BuildConfig.DEV_BUILD) return
        val context = RuntimeEnvironment.getApplication()
        assertEquals("com.weartak.plugin.mopp.dev", context.packageName)
        val info = context.packageManager.getPackageInfo(
            context.packageName, PackageManager.GET_PERMISSIONS,
        )
        assertTrue(info.permissions.orEmpty().none {
            it.name == "com.weartak.plugin.permission.BIND_PLUGIN" ||
                it.name == "com.weartak.wearos.dev.permission.BIND_PLUGIN"
        })
        assertFalse(info.requestedPermissions.orEmpty().contains("com.weartak.plugin.permission.BIND_PLUGIN"))
    }

    @Test fun launcherIconHasNativeRasterForEveryStandardDensity() {
        val context = RuntimeEnvironment.getApplication()
        for ((qualifier, density, size) in listOf(
            Triple("ldpi", 120, 36),
            Triple("mdpi", 160, 48),
            Triple("hdpi", 240, 72),
            Triple("xhdpi", 320, 96),
            Triple("xxhdpi", 480, 144),
            Triple("xxxhdpi", 640, 192),
        )) {
            RuntimeEnvironment.setQualifiers(qualifier)
            val value = TypedValue()
            context.resources.openRawResource(R.mipmap.mopp_launcher, value).use { stream ->
                val signature = ByteArray(8)
                assertEquals(8, stream.read(signature))
                assertArrayEquals(
                    byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a),
                    signature,
                )
            }
            assertEquals(density, value.density)
            val bitmap = BitmapFactory.decodeResource(
                context.resources,
                R.mipmap.mopp_launcher,
                BitmapFactory.Options().apply { inScaled = false },
            )
            assertNotNull(bitmap)
            assertEquals(size, bitmap.width)
            assertEquals(size, bitmap.height)
            assertEquals(0, Color.alpha(bitmap.getPixel(0, 0)))
            for ((x, y, expected) in listOf(
                Triple(24, 4, 0),
                Triple(24, 12, 255),
                Triple(18, 20, 0),
                Triple(30, 20, 0),
                Triple(24, 33, 0),
                Triple(24, 30, 255),
                Triple(24, 35, 255),
            )) {
                val pixel = bitmap.getPixel(x * size / 48, y * size / 48)
                assertEquals(255, Color.alpha(pixel))
                assertEquals(Color.red(pixel), Color.green(pixel))
                assertEquals(Color.red(pixel), Color.blue(pixel))
                assertEquals(expected.toDouble(), Color.red(pixel).toDouble(), 16.0)
            }
            bitmap.recycle()
        }
        assertTrue(context.getDrawable(R.drawable.mopp_launcher) is VectorDrawable)
    }
}
