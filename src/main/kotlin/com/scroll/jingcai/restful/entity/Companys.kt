package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

@Entity
class Companys {
    var company: String  = ""
    var isshow: String  = ""
    var kltjshow: String  = ""
    var companyid: String  = ""
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    val id: Long  = -1
}