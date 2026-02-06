package com.scroll.jingcai.restful.controller

import com.alibaba.fastjson.JSON
import com.scroll.jingcai.restful.authority.AuthorityApp
import com.scroll.jingcai.restful.authority.AuthorityControl
import com.scroll.jingcai.restful.biz.UserService
import com.yfjr.constants.SessionFeilds
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import javax.persistence.EntityManager
import javax.servlet.http.HttpSession


@RestController
@RequestMapping(value = ["/user"])
class UserContorller(
        private final val redisTemplate: RedisTemplate<String, String>,
        private final val userService: UserService,
        private final val em: EntityManager) {

    @PostMapping(value = ["/login"])
    fun login(username: String, password: String, session: HttpSession): WebResponse {

        val user = userService.findByUserNameAndPassword(username, password)
        user?.also {
            if (user.endDate.before(Date())) {
                return WebResponse.error("您的会员费用已于${SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(user.endDate)}到期，请联系管理员续费！")
            }
            session.setAttribute(SessionFeilds.LOGIN_USER_ID, it.id.toString())
            session.setAttribute(SessionFeilds.LOGIN_APP, AuthorityApp.ADMIN)
            val ticket = UUID.randomUUID().toString()
            redisTemplate.opsForValue().set(
                    "jc.auth.ticket:${username}",
                    JSON.toJSONString(
                            mapOf(
                                    "ticket" to ticket,
                                    "userid" to session.getAttribute(SessionFeilds.LOGIN_USER_ID)
                            )
                    ),
                    1,
                    TimeUnit.DAYS
            )
            return WebResponse.success(mapOf("token" to session.id, "ticket" to ticket))
        }
        return WebResponse.error("您输入的用户名/手机号或者密码错误，请重新输入！")
    }


    @GetMapping(value = ["/testlog"])
    @AuthorityControl(allowedApp = [AuthorityApp.ADMIN])
    fun testlog(): WebResponse {
        return WebResponse.error("进来了！")
    }
}