package com.scroll.jingcai.restful.authority

/**
 * 权限控制配置
 */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class AuthorityControl(

    /**
     * 允许访问的应用
     */
    val allowedApp: Array<AuthorityApp> = [AuthorityApp.P2P, AuthorityApp.ADMIN],
    /**
     * 是否需要登录
     */
    @Deprecated(message = "使用该注解的接口必须登录")
    val needLogin: Boolean = true,
    /**
     * 权限码(对接后台管理平台的权限系统)
     */
    val permissionCode: String = ""
)

/**
 * 权限应用
 */
enum class AuthorityApp {
    /**
     * P2P用户
     */
    P2P,
    /**
     * 管理系统用户
     */
    ADMIN
}