package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.Marks
import com.scroll.jingcai.restful.entity.Result
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface MarksService : CrudRepository<Marks, Long> {

    fun findByMatchCodeOrderByCreateDate(matchCode: String): List<MarksService>

}

