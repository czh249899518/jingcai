package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.MatchList
import com.scroll.jingcai.restful.entity.Ouzhi
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param

interface MatchListService : CrudRepository<MatchList, Int> {

    fun findByMatchCodeAndMatchIdx(matchCode:Int,matchIdx:String):MatchList?
    fun findTopByMatchTeamLikeAndMatchIdxLike(matchTeam:String,matchIdx:String):MatchList?
    fun findTopByMatchTeamLikeAndMatchIdxLikeOrderByIdDesc(matchTeam:String,matchIdx:String):MatchList?
    fun findTopByMatchCode(matchCode:Int):MatchList?
    fun findAllByMatchCode(matchCode:Int):List<MatchList>?
}
