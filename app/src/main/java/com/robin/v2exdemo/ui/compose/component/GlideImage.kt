package com.robin.v2exdemo.ui.compose.component

import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.robin.v2exdemo.R
import com.bumptech.glide.Glide

/**
 * 使用 Glide 加载网络图片，并以 Compose 的形状裁剪。
 * 复用项目已有的 Glide 依赖，避免为占位图再引入图片加载库。
 */
@Composable
fun GlideImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxSize(0.55f)
            )
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    ImageView(context).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        this.contentDescription = contentDescription
                    }
                },
                update = { imageView ->
                    // 避免每次重组都重新发起请求
                    if (imageView.tag != url) {
                        imageView.tag = url
                        val placeholder = ContextCompat.getDrawable(
                            imageView.context,
                            R.drawable.ic_avatar_placeholder
                        )
                        Glide.with(imageView)
                            .load(url)
                            .centerCrop()
                            .placeholder(placeholder)
                            .error(placeholder)
                            .into(imageView)
                    }
                },
                onRelease = { imageView ->
                    Glide.with(imageView.context).clear(imageView)
                }
            )
        }
    }
}
