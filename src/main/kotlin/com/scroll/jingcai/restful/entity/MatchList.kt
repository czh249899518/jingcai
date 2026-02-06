package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

@Entity
class MatchList {
    var matchCode: Int?=0
    //公司ID

    var createDate: Date  = Date()
    var matchDate: Date  = Date()
    var matchTime: String  = ""
    var matchTeam: String  = ""
    var matchType: String  = ""
    var matchIdx: String  = ""
    var cid: String  = ""


    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    val id: Long  = -1
}