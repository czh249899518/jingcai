package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

@Entity
class SfcRangQiuZhi(
        var matchCode: String = "",
        var company: String = "",
        var rateSeq: Int = 0,
        var rangNum: Double = 0.0,

        var oddsWin: Double = 0.0,
        var oddsDraw: Double = 0.0,
        var oddsLose: Double = 0.0,

        var probWin: String = "",
        var probDraw: String = "",
        var probLose: String = "",
        var returnRates: String = "",

        var klWin: Double = 0.0,
        var klDraw: Double = 0.0,
        var klLose: Double = 0.0,

        var createDate: Date = Date(),
        var matchDate: Date = Date(),
        var matchTime: String = "",
        var matchTeam: String = "",
        var matchType: String = "",
        var matchIdx: String = "",
        @Id @GeneratedValue(strategy = GenerationType.AUTO)
        val id: Long = -1) {
    override fun toString(): String {
        return "SfcRangQiuZhi(matchCode='$matchCode', company='$company', rateSeq=$rateSeq, rangNum=$rangNum, oddsWin=$oddsWin, oddsDraw=$oddsDraw, oddsLose=$oddsLose, probWin='$probWin', probDraw='$probDraw', probLose='$probLose', returnRates='$returnRates', klWin=$klWin, klDraw=$klDraw, klLose=$klLose, createDate=$createDate, matchDate=$matchDate, matchTime='$matchTime', matchTeam='$matchTeam', matchType='$matchType', matchIdx='$matchIdx', id=$id)"
    }
}