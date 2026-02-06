package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.Companys
import com.scroll.jingcai.restful.entity.Marks
import com.scroll.jingcai.restful.entity.Result
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface CompanyService : CrudRepository<Companys, Long> {

    fun findByIsshow(isshow:String): List<Companys>
    fun findByKltjshow(isshow:String): List<Companys>

}

