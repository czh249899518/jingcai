package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

@Entity
class Marks {
    var matchCode: String  = ""
    var createDate: Date  = Date()

    var dashen: String  = ""
    var recommend: String  = ""
    var conservative: String = ""
    var reason: String = ""
    var tag: String = "JC"
    var seq:Int = 1
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    val id: Long  = -1
}