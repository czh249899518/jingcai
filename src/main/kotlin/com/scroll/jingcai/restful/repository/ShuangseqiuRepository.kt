package com.scroll.jingcai.restful.repository

import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.Shuangseqiu
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param

interface ShuangseqiuRepository : CrudRepository<Shuangseqiu, Long> {


    fun findAllByCode(code:String):Shuangseqiu?

}
