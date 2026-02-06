package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.MatchResult
import org.springframework.data.repository.CrudRepository

interface MatchResultService : CrudRepository<MatchResult, Long> {

        fun findByMatchCode(matchCode:String):MatchResult?
}

