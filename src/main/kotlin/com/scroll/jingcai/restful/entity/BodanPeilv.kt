package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.*

/**
 * @author : windy
 * @version :1.0
 * @date : 2023/2/2 15:31
 * @mobile : 17756595878
 */
@Entity
class BodanPeilv {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    var id: Long  = -1

    var matchTime: String = ""
    var matchTeam: String = ""
    var matchType: String = ""
    var matchIdx: String = ""
    var matchCode: Int=0
    var matchDate: Date = Date()

    var company:String =""
    var bd10:Double =0.00
    var bd20:Double =0.00
    var bd30:Double =0.00
    var bd40:Double =0.00
    var bd00:Double =0.00
    var bd11:Double =0.00
    var bd22:Double =0.00
    var bd33:Double =0.00
    var bd44:Double =0.00
    var bd01:Double =0.00
    var bd02:Double =0.00
    var bd03:Double =0.00
    var bd04:Double =0.00
    var bd21:Double =0.00
    var bd12:Double =0.00
    var bd31:Double =0.00
    var bd13:Double =0.00
    var bd41:Double =0.00
    var bd14:Double =0.00
    var bd23:Double =0.00
    var bd32:Double =0.00
    var bd42:Double =0.00
    var bd24:Double =0.00
    var rateSeq:Int =0

}