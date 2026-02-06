package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

@Entity
class User {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    val id: Long  = -1

    var userName: String  = ""
    var realName: String  = ""
    var mobile: String  = ""
    var password: String  = ""

    //注册日期
    var createDate: Date = Date()
    //会员开始日期
    var startDate: Date = Date()
    //会员截止日期
    var endDate: Date = Date()

    //邀请人
    var yqr:String=""

    //折扣1-10
    var zhekou:String="10"
}