package com.presencecraft.client

import org.slf4j.LoggerFactory

object Log {
    private val logger = LoggerFactory.getLogger("PresenceCraft")

    fun info(msg: String) = logger.info(msg)
    fun warn(msg: String, t: Throwable? = null) = if (t != null) logger.warn(msg, t) else logger.warn(msg)
    fun debug(msg: String) {
        if (DiscordManager.config.debugLogging) logger.info("[debug] $msg")
    }
}
