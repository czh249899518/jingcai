package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.LisanResult
import com.scroll.jingcai.restful.entity.MatchResult
import com.scroll.jingcai.restful.entity.RqLisanResult
import org.springframework.data.repository.CrudRepository

interface RqLisanResultService : CrudRepository<RqLisanResult, Long> {

    fun findByMatchCodeAndRateSeq(matchCode:String,rateSeq:Int):RqLisanResult?
}

