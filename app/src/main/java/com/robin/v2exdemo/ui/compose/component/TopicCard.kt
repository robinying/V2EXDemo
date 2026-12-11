package com.robin.v2exdemo.ui.compose.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.robin.v2exdemo.R
import com.robin.v2exdemo.app.util.DatetimeUtil
import com.robin.v2exdemo.data.model.bean.HotBean

/**
 * 主题列表卡片。信息层级：标题 > 节点/作者 > 时间/最后回复，回复数作为右上角徽标。
 */
@Composable
fun TopicCard(
    topic: HotBean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val member = topic.member
    val nodeLabel = topic.node?.title?.takeIf { it.isNotBlank() } ?: topic.node?.name
    val timeText = formatTopicTime(topic)

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.Top
        ) {
            GlideImage(
                url = member?.avatar_large ?: member?.avatar_normal ?: member?.avatar_mini,
                contentDescription = member?.username,
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = topic.title?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.untitled),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    topic.replies?.takeIf { it > 0 }?.let { replies ->
                        Spacer(Modifier.width(8.dp))
                        ReplyBadge(replies)
                    }
                }
                Spacer(Modifier.height(7.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!nodeLabel.isNullOrBlank()) {
                        NodeTag(nodeLabel)
                    }
                    Text(
                        text = member?.username ?: stringResource(R.string.anonymous),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (timeText != null) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                if (!topic.last_reply_by.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.last_reply_by, topic.last_reply_by),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ReplyBadge(replies: Int) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = replies.toString(),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun NodeTag(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 1
        )
    }
}

private fun formatTopicTime(topic: HotBean): String? {
    val seconds = topic.last_modified ?: topic.last_touched ?: topic.created?.toLong()
    return seconds
        ?.takeIf { it > 0L }
        ?.let { DatetimeUtil.formatDate(it * 1000, DatetimeUtil.DATE_PATTERN_MM) }
}
