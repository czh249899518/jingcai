package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.LqResult
import org.springframework.data.repository.CrudRepository

interface LqResultService : CrudRepository<LqResult, Long> {

        fun findByMatchCode(matchCode:String):LqResult?
}

