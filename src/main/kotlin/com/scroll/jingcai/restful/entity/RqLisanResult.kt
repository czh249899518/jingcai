package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

@Entity
class RqLisanResult {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    val id: Long  = -1

    var matchCode: String  = ""
    var createDate: Date = Date()
    var rateSeq: Int  = 0
    var rqNum: Double  = 0.0


    //统计公司离散数
    var tjWin:Int=0
    var tjDraw:Int=0
    var tjLose:Int=0

    //离散值
    var lszWin:Double=0.0
    var lszDraw:Double=0.0
    var lszLose:Double=0.0

}