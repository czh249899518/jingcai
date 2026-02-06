package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.RangQiuZhi
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import java.util.*

interface RangQiuZhiService : CrudRepository<RangQiuZhi, Long> {

    @Query("from #{#entityName} t where t.matchCode = :machCode order by company,rangNum,rateSeq")
    fun findByMatchCode(@Param("machCode")machCode: Int): List<RangQiuZhi>

    fun findByMatchCodeAndRateSeq(matchCode: Int, rateSeq: Int): List<RangQiuZhi>
    fun findByMatchCodeAndRateSeqAndCompany(matchCode: Int, rateSeq: Int,company:String): List<RangQiuZhi>
    fun findByMatchCodeAndRateSeqAndRangNum(matchCode: Int, rateSeq: Int,rangNum:Double): List<RangQiuZhi>

    fun findByMatchCodeAndCompanyAndRangNumOrderByIdAsc(machCode: Int,company: String,rqnum:Double): List<RangQiuZhi>
    fun findByMatchCodeAndCompanyOrderByIdAsc(machCode: Int,company: String): List<RangQiuZhi>


    @Query("select rateSeq from #{#entityName} t where t.matchCode = :machCode and rangNum=:rangNum group by rateSeq")
    fun getSeqByMatchcode(@Param("machCode")machCode: Int,@Param("rangNum")rangNum: Double): List<Int>


    fun findOneByMatchCodeAndCompany(matchCode: Int, company: String): List<RangQiuZhi>


    @Query("select max(rateSeq) from #{#entityName} t where t.matchCode = :machCode")
    fun getMaxRateSeq(@Param("machCode")machCode: Int):Int?

    @Query("select distinct company from odds_companys t", nativeQuery = true)
    fun queryAllCompany():List<String>


    //计算赔率平均值
    @Query("select avg(odds_win) from (select odds_win from rang_qiu_zhi where match_code=?1 and rate_seq=?2 and rang_num=?3 limit ?4) a",nativeQuery = true)
    fun getAvgWinOdds(matchCode:String,rateSeq: Int,rangqiuNum:Double,limit:Int?=30):Double?
    @Query("select avg(odds_draw) from (select odds_draw from rang_qiu_zhi where match_code=?1 and rate_seq=?2 and rang_num=?3 limit ?4) a",nativeQuery = true)
    fun getAvgDrawOdds(matchCode:String,rateSeq: Int,rangqiuNum:Double,limit:Int?=30):Double?
    @Query("select avg(odds_lose) from (select odds_lose from rang_qiu_zhi where match_code=?1 and rate_seq=?2 and rang_num=?3 limit ?4) a",nativeQuery = true)
    fun getAvgLoseOdds(matchCode:String,rateSeq: Int,rangqiuNum:Double,limit:Int?=30):Double?
}
