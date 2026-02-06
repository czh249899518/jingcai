package com.scroll.jingcai.restful.authority

import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpSession

/**
 * 从session中获取登录用户id
 */
fun HttpSession.getUserId() = this.getAttribute(com.yfjr.constants.SessionFeilds.LOGIN_USER_ID) as String?

/**
 * 根据请求获取域名
 */
fun HttpServletRequest.getDomain(): String {
    val schema = this.scheme
    val port = this.serverPort
    return if ((schema == "http" && port == 80) || (schema == "https" && port == 443)) "$schema://${this.serverName}"
    else "$schema://${this.serverName}:$port"
}