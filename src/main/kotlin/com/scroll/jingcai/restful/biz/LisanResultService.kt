package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.LisanResult
import com.scroll.jingcai.restful.entity.MatchResult
import org.springframework.data.repository.CrudRepository

interface LisanResultService : CrudRepository<LisanResult, Long> {

    fun findByMatchCodeAndRateSeq(matchCode:String,rateSeq:Int):LisanResult?
    fun findByMatchCode(matchCode:String):List<LisanResult>
}

