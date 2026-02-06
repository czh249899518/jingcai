package com.scroll.jingcai.restful.authority

import com.scroll.jingcai.restful.AccessForbiddenException
import com.scroll.jingcai.restful.UnauthorizedException
import com.yfjr.constants.SessionFeilds
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse

/**
 * 权限校验拦截器
 */
class AuthorityInterceptor : HandlerInterceptorAdapter() {

//    private final val log = LoggerFactory.getLogger(AuthorityControl::class.java)

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, obj: Any): Boolean {
        val method = obj as HandlerMethod
        //方法注解
        val methodAnnotation = method.getMethodAnnotation(AuthorityControl::class.java)
        // 类注解
        val classAnnotaiion = method.method.declaringClass.getAnnotation(AuthorityControl::class.java)
        //println("Authority control intercepter, url = ${request.requestURI}")
        val annotation = methodAnnotation ?: classAnnotaiion
        if (annotation != null) {
            //println("Authority control intercepter, url = ${request.requestURI}")
            // 检查是否登录
            request.session.getUserId() ?: throw UnauthorizedException()
            //println(request.session.getUserId())
            // 检查权限
            if (!annotation.allowedApp.contains(request.session.getAttribute(SessionFeilds.LOGIN_APP))) {
                throw AccessForbiddenException()
            }
            // TODO 校验后管权限代码
        }
        return true
    }
}
