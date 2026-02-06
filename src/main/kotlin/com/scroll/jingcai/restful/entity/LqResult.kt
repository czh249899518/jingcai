package com.scroll.jingcai.restful.entity

import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id

@Entity
class LqResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = -1
    var matchCode: String? = null
    var matchTeams: String? = null
    var matchIdx: String? = null

    var homeTeamName: String? = null
    var awayTeamName: String? = null

    var homeScore: String? = null
    var awayScore: String? = null

    var allScore : String? = null
    //初盘总分盘口
    var allScoreCp:String?=null
    //终盘总分盘口
    var allScoreZp:String?=null

    var homeTeamId: String? = null
    var awayTeamId: String? = null
    var matchDate: String? = null
    var simpleleague: String? = null

    var fencha:Double?=0.0

}