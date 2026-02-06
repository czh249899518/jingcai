package com.psjy.api.exception

import org.slf4j.LoggerFactory


/**
 * 自定义APP出现的异常，用于返回Json
 * @author Windy
 */
class SimpleException(var errorCode: String, errorMessage: String) : RuntimeException(errorMessage) {
    companion object {
        private val serialVersionUID = -1944546464L

        private val log = LoggerFactory.getLogger(SimpleException::class.java)
    }

}
