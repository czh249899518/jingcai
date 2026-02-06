package com.scroll.jingcai.restful.entity

import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

/**
 * @author : windy
 * @version :1.0
 * @date : 2021/7/8 9:04
 * @mobile : 17756595878
 */
@Entity
class ApplayShuangsq {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = -1
    //开奖编码
    var code ="" ;
    var red = ""
    var blue = ""
    var date = ""
    var week = ""
}