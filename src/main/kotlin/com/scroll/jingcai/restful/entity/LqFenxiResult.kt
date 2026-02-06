package com.scroll.jingcai.restful.entity

import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

@Entity
class LqFenxiResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = -1
    var matchCode: String? = null
    var matchTeams: String? = null

    var homeTeamName: String? = null
    var awayTeamName: String? = null

    var homeScore: String? = null
    var awayScore: String? = null
    var home15AvgScore: String? = null
    //主队主场
    var homeHome10AvgScore: String? = null
    var away15AvgScore: String? = null
    //客队客场
    var awayA10AvgScore: String? = null

    var allScore : String? = null
    //总分盘口
    var allScorePankou:String?=null

    var homeTeamId: String? = null
    var awayTeamId: String? = null
    var matchDate: String? = null
    var simpleleague: String? = null

    var fencha:Double?=0.0

}