package com.scroll.jingcai.restful.entity

import java.util.*
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

/**
 * 比赛赛果表
 */
@Entity
class MatchResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = -1

    var matchCode: String = ""
    var matchIdx: String = ""
    var matchTeam: String = ""
    var yapan: Double =0.00
    var scoreZhu: String = ""
    var scoreKe: String = ""
    var scoreDesc: String = ""
    var descResult: String = ""
    var matchTime: String = ""
    var matchType: String = ""

    var pl_win: Double = 0.0
    var pl_draw: Double = 0.0
    var pl_lose: Double = 0.0

    var yp_left:Double = 0.0
    var yp_right:Double = 0.0

    var rangqiuNum: Double = 0.0
    var rq_pl_win: Double = 0.0
    var rq_pl_draw: Double = 0.0
    var rq_pl_lose: Double = 0.0
    var createDate: Date? = null
}