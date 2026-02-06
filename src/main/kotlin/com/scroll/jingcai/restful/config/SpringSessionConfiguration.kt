package com.scroll.jingcai.restful.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession
import org.springframework.session.web.http.HeaderHttpSessionIdResolver
import org.springframework.session.web.http.HttpSessionIdResolver

/**
 * Spring Session 配置，使用 Redis 作为 Session 存储
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 2700) // session过期时间2700秒（45分钟）
class SpringSessionConfiguration {

    /**
     * 用 HTTP Header 传递 session id 的策略，header名为 "x-auth-token"
     */
    @Bean
    fun httpSessionIdResolver(): HttpSessionIdResolver {
        return HeaderHttpSessionIdResolver.xAuthToken()
    }

}
