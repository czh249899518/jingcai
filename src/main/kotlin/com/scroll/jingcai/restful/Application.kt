package com.scroll.jingcai.restful

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
@EnableJpaRepositories(basePackages = ["com.scroll.jingcai.restful.biz","com.scroll.jingcai.restful.repository"]) // 显式指定Repository包
@EntityScan(basePackages = ["com.scroll.jingcai.restful.entity"]) // 显式指定实体类包
class Application {

}

fun main(args: Array<String>) {
    SpringApplication.run(Application::class.java, *args)
}
