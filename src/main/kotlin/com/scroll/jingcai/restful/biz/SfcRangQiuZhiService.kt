package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.SfcRangQiuZhi
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param

interface SfcRangQiuZhiService : CrudRepository<SfcRangQiuZhi, Long> {

    @Query("from #{#entityName} t where t.matchCode = :machCode order by company,rangNum,rateSeq")
    fun findByMatchCode(@Param("machCode")machCode: String): List<SfcRangQiuZhi>

    @Query("select max(rateSeq) from #{#entityName} t where t.matchCode = :machCode")
    fun getMaxRateSeq(@Param("machCode")machCode: String):Int?


    fun findByMatchCodeAndRateSeq(matchCode: String, rateSeq: Int): List<SfcRangQiuZhi>

}
