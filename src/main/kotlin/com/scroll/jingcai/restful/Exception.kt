package com.scroll.jingcai.restful

import com.scroll.jingcai.restful.controller.WebResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseBody

/**
 * 用户异常(用户操作、输入等页面交互错误)
 * @param message 异常信息
 */
open class UserException(message: String, val code: Int = 9999) : RuntimeException(message)

/**
 * 未授权异常，需要用户登录才能操作
 * @param message 异常信息
 */
class UnauthorizedException(message: String = "您还没有登录") : RuntimeException(message)

/**
 * 禁止访问异常，通常是因权限引发该异常
 * @param message 异常信息
 */
class AccessForbiddenException(message: String = "访问被禁止，您可能没有权限") : RuntimeException(message)

/**
 * 业务异常, 业务逻辑错误
 * @param message 异常信息
 * @param code 异常码 默认 9999
 */
class BusinessException(message: String, val code: Int = 9999) : RuntimeException(message)

class ViewException(message: String, val code: Int = 9999) : RuntimeException(message)

class AdminPermissionException(message: String, val code: Int = 9999) : RuntimeException(message)

/**
 * 系统异常
 */
class SystemException : RuntimeException {

    constructor(message: String, level: Int = 1) : super(message) {
        this.level = level
    }

    constructor(e: Throwable, level: Int = 1) : super(e) {
        this.level = level
    }

    /**
     * 异常严重级别
     */
    var level: Int = 1

}

@ControllerAdvice
class ExceptionInterceptor {

    private final val logger = LoggerFactory.getLogger(ExceptionInterceptor::class.java)



    /**
     * 用户异常处理
     */
    @ExceptionHandler(UserException::class)
    @ResponseBody
    fun handleUserException(exception: UserException): WebResponse {
        logger.warn(exception.message)
        return WebResponse.error(exception.message, exception.code)
    }

    /**
     * 处理未授权异常,返回状态码 401[HttpStatus.UNAUTHORIZED]
     */
    @ExceptionHandler(UnauthorizedException::class)
    @ResponseBody
//    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    fun handleUnauthorizedException(exception: UnauthorizedException) =
        WebResponse.error(exception.message, 401)

    /**
     * 处理访问禁止异常,返回状态码 403[HttpStatus.FORBIDDEN]
     */
    @ExceptionHandler(AccessForbiddenException::class)
    @ResponseBody
//    @ResponseStatus(HttpStatus.FORBIDDEN)
    fun handleAccessForbiddenException(exception: AccessForbiddenException) =
        WebResponse.error(exception.message, 403)

    /**
     * 业务异常处理,返回状态码 500[HttpStatus.INTERNAL_SERVER_ERROR]
     */
    @ExceptionHandler(BusinessException::class)
    @ResponseBody
//    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleBusinessException(exception: BusinessException): WebResponse {
        logger.error("Business Exception: ${exception.code}.", exception)
        return WebResponse.error(exception.message, exception.code)
    }

    /**
     * 系统异常处理,返回状态码 503[HttpStatus.SERVICE_UNAVAILABLE]
     */
    @ExceptionHandler(SystemException::class)
    @ResponseBody
//    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    fun handleSystemException(exception: SystemException): WebResponse {
        logger.error("System Error, Level: ${exception.level}.", exception)
        //TODO 系统异常通知（后期对接运维系统）
        return WebResponse.error("服务器暂不可用，请稍后再试.")
    }

    /**
     * 请求参数校验异常处理
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseBody
    fun handleArgumentNotValidException(exception: MethodArgumentNotValidException): WebResponse {
        logger.warn("Request Parameter Error.", exception)
        return WebResponse.error(exception.bindingResult?.fieldError?.defaultMessage)
    }

    @ExceptionHandler(Exception::class)
    @ResponseBody
    fun handleDefaultException(exception: Exception): WebResponse {
        logger.error("未知异常", exception)
        return WebResponse.error(exception.message, 9998)
    }
}