package io.github.guohangbk.tally.data.notify

import io.github.guohangbk.tally.TallyApplication

/** 免费版没有通知监听服务，启动时不需要重绑。 */
@Suppress("UNUSED_PARAMETER")
suspend fun ensureNotificationCaptureBound(application: TallyApplication) = Unit
