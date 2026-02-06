package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id
import kotlin.collections.HashMap

@Entity
class Result(
        //结果批次
        var resultNo: String = "",

        var matchCode: String = "",
        var matchTeams: String = "",
        var matchIdx: String = "",

        //凯利预警,胜平负的提醒家数
        var klAlarmWin: Int = 0,
        var klAlarmDraw: Int = 0,
        var klAlarmLose: Int = 0,
        var klAlarmDesc:String = "",

        //竞彩赔率
        var jcplWin: Double =0.0,
        var jcplDraw: Double = 0.0,
        var jcplLose: Double =0.0,
        //凯利方差
        //var klfc: String = "",

        //最终统计
        var zztjWin: Int =0,
        var zztjDraw: Int =0,
        var zztjLose: Int =0,

        //最终统计占比
        var zztjzbWin: Double =0.0,
        var zztjzbDraw:Double =0.0,
        var zztjzbLose: Double =0.0,

//        //平均初始
//        var avgFirstSf: String = "",
//        var avgNowSf: String = "",
//        var avgChangeIdx: String = "",
        //TOP40凯莉预警
        var klAlarm40Win: Int = 0,
        var klAlarm40Draw: Int = 0,
        var klAlarm40Lose: Int = 0,
        var klAlarm40Desc:String = "",

        //死水盘凯莉预警
        var klAlarmSspWin: Int = 0,
        var klAlarmSspDraw: Int = 0,
        var klAlarmSspLose: Int = 0,
        var klAlarmSspDesc:String = "",
        //让球公司凯莉预警
        var klAlarmRqgsWin: Int = 0,
        var klAlarmRqgsDraw: Int = 0,
        var klAlarmRqgsLose: Int = 0,
        var klAlarmRqgsDesc:String = "",



        val klfc40: String = "",
        //TOP40最终统计
        var zztj40Win:Int =0,
        var zztj40Draw:Int =0,
        var zztj40Lose: Int =0,
        //最终统计占比
        var zztjzb40Win: Double =0.0,
        var zztjzb40Draw: Double =0.0,
        var zztjzb40Lose:Double =0.0,


        //让球公司最终统计
        var zztjRqgsWin:Int =0,
        var zztjRqgsDraw:Int =0,
        var zztjRqgsLose: Int =0,
        //最终统计占比
        var zztjzbRqgsWin: Double =0.0,
        var zztjzbRqgsDraw: Double =0.0,
        var zztjzbRqgsLose:Double =0.0,


        //死水盘最终统计
        var zztjSspWin:Int =0,
        var zztjSspDraw:Int =0,
        var zztjSspLose: Int =0,
        //死水盘最终统计占比
        var zztjzbSspWin: Double =0.0,
        var zztjzbSspDraw: Double =0.0,
        var zztjzbSspLose:Double =0.0,


        //TOP40和百家统计合计占比
        var total40Win: Double =0.0,
        var total40Draw:  Double =0.0,
        var total40Lose:  Double =0.0,

        //初始凯利分析
        var klAlarmInitial: String = "",
        var klfcInitial: String = "",
        var zztjInitial: String = "",
        var zztjzbInitial: String = "",

        //让球
        var rqNum:Int=0,
        var rqplWin: Double = 0.0,
        var rqplDraw: Double = 0.0,
        var rqplLose: Double = 0.0,
        var rqklyj:String="",

        //反让球
        var frqNum:Int=0,
        var frqzztjWin: Int = 0,
        var frqzztjDraw: Int = 0,
        var frqzztjLose: Int = 0,
        var frqklyj:String="",

        //反让球占比
        var frqzztjzbWin: Double = 0.0,
        var frqzztjzbDraw: Double = 0.0,
        var frqzztjzbLose: Double = 0.0,




        var rqzztjWin: Int=0,
        var rqzztjDraw :Int=0,
        var rqzztjLose:Int=0,

        var rqzztjzbWin: Double =0.0,
        var rqzztjzbDraw: Double =0.0,
        var rqzztjzbLose:Double =0.0,

        //反让球预警
        var frqklAlarm: String = "",
        //反让球最终统计
        var frqzztj: String = "",

        var createDate: Date = Date(),
        var matchDate: Date = Date(),
        @Id @GeneratedValue(strategy = GenerationType.AUTO)
        val id: Long = -1) {

//    override fun toString(): String {
//        return "Result(matchCode='$matchCode', matchTeams='$matchTeams', klAlarm='$klAlarm', jcpl='$jcpl', klfc='$klfc', zztj='$zztj', zztjzb='$zztjzb', avgFirstSf='$avgFirstSf', avgNowSf='$avgNowSf', avgChangeIdx='$avgChangeIdx', klAlarm40='$klAlarm40', klfc40='$klfc40', zztj40='$zztj40', zztjzb40='$zztjzb40', total40='$total40', klAlarmInitial='$klAlarmInitial', klfcInitial='$klfcInitial', zztjInitial='$zztjInitial', zztjzbInitial='$zztjzbInitial', rqpl='$rqpl', rqzztj='$rqzztj', rqzztjzb='$rqzztjzb', frqklAlarm='$frqklAlarm', frqzztj='$frqzztj', createDate=$createDate, matchDate=$matchDate, id=$id)"
//    }

}