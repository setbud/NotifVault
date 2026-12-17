package com.notifvault.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.notifvault.app.data.NotificationCategory
import com.notifvault.app.data.NotificationStatus
import com.notifvault.app.ui.theme.LocalVaultColors

/**
 * Loads authentic installed Android app icons directly from PackageManager with an LRU cache.
 */
object AppIconCache {
    private val cache = LruCache<String, ImageBitmap>(64)

    fun load(context: Context, packageName: String): ImageBitmap? {
        cache.get(packageName)?.let { return it }
        val drawable: Drawable = runCatching {
            context.packageManager.getApplicationIcon(packageName)
        }.getOrNull() ?: return null

        val bmp = drawableToBitmap(drawable, 96)
        val img = bmp.asImageBitmap()
        cache.put(packageName, img)
        return img
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}

@Composable
fun RealAppIconBadge(
    packageName: String,
    category: NotificationCategory,
    status: NotificationStatus,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = LocalVaultColors.current
    val iconBitmap = remember(packageName) { AppIconCache.load(context, packageName) }

    if (iconBitmap != null) {
        Image(
            bitmap = iconBitmap,
            contentDescription = null,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp)),
        )
    } else {
        val (vec, tint, bg) = when {
            status == NotificationStatus.DELETED_RECOVERED ->
                Triple(Icons.Rounded.ChatBubble, Color.White, Color(0xFF25D366))
            status == NotificationStatus.PASSED_PRIORITY || category == NotificationCategory.COURIER_OTP ->
                Triple(Icons.Rounded.LocalShipping, colors.blue, colors.blueSoft)
            status == NotificationStatus.SILENCED_SPAM || category == NotificationCategory.PROMO_SPAM ->
                Triple(Icons.AutoMirrored.Rounded.VolumeOff, colors.accent, colors.accentSoft)
            category == NotificationCategory.CHAT ->
                Triple(Icons.Rounded.ChatBubble, colors.blue, colors.blueSoft)
            else ->
                Triple(Icons.Rounded.Notifications, colors.inkSecondary, colors.surfaceSubtle)
        }
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vec,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.52f),
            )
        }
    }
}
