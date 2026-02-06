package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.User
import org.springframework.data.repository.CrudRepository

interface UserService : CrudRepository<User, Long> {

    fun findByUserNameAndPassword(userName:String,pass:String):User?
    fun findByMobile(mobile:String)
}

