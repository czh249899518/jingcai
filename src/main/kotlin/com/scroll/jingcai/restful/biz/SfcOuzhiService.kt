package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.SfcOuzhi
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param

interface SfcOuzhiService : CrudRepository<SfcOuzhi, Long> {

    @Query("from #{#entityName} t where t.matchCode = :machCode order by company,rateSeq")
    fun findByMatchCode(@Param("machCode")machCode: String): List<SfcOuzhi>

    @Query("select max(rateSeq) from #{#entityName} t where t.matchCode = :machCode")
    fun getMaxRateSeq(@Param("machCode")machCode: String):Int?

    @Query("select max(substr(t.match_idx,1,5)) from sfc_ouzhi t ", nativeQuery = true)
    fun getMaxIdx():String



    fun findByMatchCodeAndRateSeq(machCode: String,rateSeq:String): List<SfcOuzhi>

    fun findByMatchCodeAndRateSeq(matchCode: String, rateSeq: Int): List<SfcOuzhi>
    fun findByMatchCodeAndRateSeqAndCompany(matchCode: String, rateSeq: Int,company:String): List<SfcOuzhi>
    fun findByMatchCodeAndCompanyOrderByIdAsc(matchcode: String, company: String): List<SfcOuzhi>
    @Query("select distinct 0 as id, matchCode,matchIdx,matchTeam,matchTime,matchType from #{#entityName} t where t.matchIdx like %:matchIdx% order by matchIdx")
    fun queryMatchByMatchIdx(@Param("matchIdx")matchIdx: String):List<SfcOuzhi>

    @Query("select distinct company from #{#entityName} t where t.matchCode like %:matchCode% ")
    fun queryCompany(@Param("matchCode")matchCode: String):List<String>


    //统计凯利超过预警胜平负，传入及时或者初始
    fun countByKlWinGreaterThanAndRateSeqAndMatchCode(kl: Double,rateSeq: Int,matchCode:String): Int
    fun countByKlDrawGreaterThanAndRateSeqAndMatchCode(kl: Double,rateSeq: Int,matchCode:String): Int
    fun countByKlLoseGreaterThanAndRateSeqAndMatchCode(kl: Double,rateSeq: Int,matchCode:String): Int


    //计算最大值凯利d
    @Query("select max(kl_win) from (select kl_win from sfc_ouzhi t where t.kl_win > ?1 and rate_seq = ?2 and match_code=?3 limit ?4) a",nativeQuery = true)
    fun getMaxKlWin(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?
    @Query("select max(kl_draw) from (select kl_draw from sfc_ouzhi t where t.kl_draw > ?1 and rate_seq = ?2 and match_code=?3 limit ?4) a ",nativeQuery = true)
    fun getMaxKlDraw(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?
    @Query("select max(kl_Lose) from (select kl_Lose from sfc_ouzhi t where t.kl_lose > ?1 and rate_seq = ?2 and match_code=?3 limit ?4) a ",nativeQuery = true)
    fun getMaxKlLose(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?

    //计算平均超出预警的凯利值
    @Query("select avg(kl_win) from (select kl_win from sfc_ouzhi t where t.kl_win > ?1 and rate_seq = ?2 and match_code=?3 limit ?4) a ",nativeQuery = true)
    fun getAvgKlWin(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?
    @Query("select avg(kl_draw) from (select kl_draw from sfc_ouzhi t where t.kl_draw > ?1 and rate_seq = ?2 and match_code=?3 limit ?4) a ",nativeQuery = true)
    fun getAvgKlDraw(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?
    @Query("select avg(kl_Lose) from (select kl_Lose from sfc_ouzhi t where t.kl_Lose > ?1 and rate_seq = ?2 and match_code=?3 limit ?4) a ",nativeQuery = true)
    fun getAvgKlLose(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?

    @Query("select *  from sfc_ouzhi where company = '威廉希尔' and match_team like ?1 and create_date > DATE_ADD(DATE_SUB(CURDATE(),INTERVAL 2 DAY),INTERVAL 23 HOUR) limit 1 ",nativeQuery = true)
    fun getMatch(matchTeam:String):SfcOuzhi?



    @Query("from #{#entityName} t where t.matchCode = :matchCode   and rateSeq=:rateSeq and company in (select company from Companys)")
    fun getByMatchCodeAndRateSeq(@Param("matchCode")matchCode: String, @Param("rateSeq")rateSeq: Int): List<SfcOuzhi>

    //计算赔率平均值
    @Query("select avg(odds_win) from (select odds_win from sfc_ouzhi where match_code=?1 and rate_seq=?2 and company in (select company from companys)) a",nativeQuery = true)
    fun getAvgWinOdds(matchCode:String,rateSeq: Int):Double?
    @Query("select avg(odds_draw) from (select odds_draw from sfc_ouzhi where match_code=?1 and rate_seq=?2 and company in (select company from companys)) a",nativeQuery = true)
    fun getAvgDrawOdds(matchCode:String,rateSeq: Int):Double?
    @Query("select avg(odds_lose) from (select odds_lose from sfc_ouzhi where match_code=?1 and rate_seq=?2 and company in (select company from companys)) a",nativeQuery = true)
    fun getAvgLoseOdds(matchCode:String,rateSeq: Int):Double?//,limit:Int?=60


}
