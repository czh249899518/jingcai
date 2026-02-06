package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.Ouzhi
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import java.util.*

interface OuzhiService : CrudRepository<Ouzhi, Long> {

    fun findByMatchCodeAndRateSeq(machCode: Int,rateSeq:String): List<Ouzhi>

    fun findByMatchCodeAndCompanyOrderByIdAsc(machCode: Int,company: String): List<Ouzhi>


    @Query("from #{#entityName} t where t.company in (select company from RangQiuZhi c where c.matchCode=:matchCode) and matchCode=:matchCode  and t.rateSeq=:rateSeq")
    fun queryByRqzhishu(@Param("matchCode") matchCode: Int,@Param("rateSeq")rateSeq:Int): List<Ouzhi>


    @Query("from #{#entityName} t where t.matchCode = :machCode order by company,rateSeq")
    fun findByMatchCode(@Param("machCode")machCode: Int): List<Ouzhi>
    @Query("from #{#entityName} t where t.matchCode = :matchCode   and rateSeq=:rateSeq and company in (select company from Companys)")
    fun getByMatchCodeAndRateSeq(@Param("matchCode")matchCode: Int, @Param("rateSeq")rateSeq: Int): List<Ouzhi>
    @Query("select rateSeq from #{#entityName} t where t.matchCode = :machCode group by rateSeq")
    fun getSeqByMatchcode(@Param("machCode")machCode: Int): List<Int>

    fun findByMatchCodeAndRateSeq(matchCode: Int, rateSeq: Int): List<Ouzhi>
    fun findByMatchCodeAndRateSeqAndCompany(matchCode: Int, rateSeq: Int,company:String): List<Ouzhi>

    @Query("select max(rateSeq) from #{#entityName} t where t.matchCode = :machCode")
    fun getMaxRateSeq(@Param("machCode")machCode: Int):Int?

    @Query("select min(rateSeq) from #{#entityName} t where t.matchCode = :machCode")
    fun getMinRateSeq(@Param("machCode")machCode: Int):Int?

    @Query("select distinct 0 as id, matchCode,matchIdx,matchTeam,matchTime,matchType from #{#entityName} t where t.matchIdx like %:matchIdx% order by matchIdx")
    fun queryMatchByMatchIdx(@Param("matchIdx")matchIdx: String):List<Ouzhi>

    @Query("select distinct company from #{#entityName} t where t.matchCode like %:matchCode% ")
    fun queryCompany(@Param("matchCode")matchCode: String):List<String>

    @Query("select distinct company from odds_companys t", nativeQuery = true)
    fun queryAllCompany():List<String>

    //统计凯利超过预警胜平负，传入及时或者初始
    //and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)

    @Query("select count(1)  from ouzhi t where t.kl_win > ?1 and rate_seq = ?2 and match_code=?3 ",nativeQuery = true)
    fun getCountByKlWinGreaterThanAndRateSeqAndMatchCode(kl: Double,rateSeq: Int,matchCode:String): Int
    @Query("select count(1)  from ouzhi t where t.kl_draw > ?1 and rate_seq = ?2 and match_code=?3  ",nativeQuery = true)
    fun getCountByKlDrawGreaterThanAndRateSeqAndMatchCode(kl: Double,rateSeq: Int,matchCode:String): Int
    @Query("select count(1)  from ouzhi t where t.kl_lose > ?1 and rate_seq = ?2 and match_code=?3  ",nativeQuery = true)
    fun getCountByKlLoseGreaterThanAndRateSeqAndMatchCode(kl: Double,rateSeq: Int,matchCode:String): Int


    //计算最大值凯利d
    @Query("select max(kl_win) from (select kl_win from ouzhi t where t.kl_win > ?1 and rate_seq = ?2 and match_code=?3 " +
            //"and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)" +
            " limit ?4) a",nativeQuery = true)
    fun getMaxKlWin(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?
    @Query("select max(kl_draw) from (select kl_draw from ouzhi t where t.kl_draw > ?1 and rate_seq = ?2 and match_code=?3 " +
            //"and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)" +
            " limit ?4) a ",nativeQuery = true)
    fun getMaxKlDraw(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?
    @Query("select max(kl_Lose) from (select kl_Lose from ouzhi t where t.kl_lose > ?1 and rate_seq = ?2 and match_code=?3 " +
           // "and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)" +
            " limit ?4) a ",nativeQuery = true)
    fun getMaxKlLose(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?



    // and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win` )
    //计算平均超出预警的凯利值
    @Query("select avg(kl_win) from (select kl_win from ouzhi t where t.kl_win > ?1 and rate_seq = ?2 and match_code=?3  limit ?4 ) a ",nativeQuery = true)
    fun getAvgKlWin(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?

    //and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)
    @Query("select avg(kl_draw) from (select kl_draw from ouzhi t where t.kl_draw > ?1 and rate_seq = ?2 and match_code=?3  limit ?4) a ",nativeQuery = true)
    fun getAvgKlDraw(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?
    //and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)
    @Query("select avg(kl_Lose) from (select kl_Lose from ouzhi t where t.kl_Lose > ?1 and rate_seq = ?2 and match_code=?3  limit ?4) a ",nativeQuery = true)
    fun getAvgKlLose(kl: Double,rateSeq: Int,matchCode:String,limit:Int?=200):Double?


    //计算赔率平均值
    @Query("select avg(odds_win) from (select odds_win from ouzhi where match_code=?1 and rate_seq=?2 and company in (select company from companys)) a",nativeQuery = true)
    fun getAvgWinOdds(matchCode:String,rateSeq: Int):Double?
    @Query("select avg(odds_draw) from (select odds_draw from ouzhi where match_code=?1 and rate_seq=?2 and company in (select company from companys)) a",nativeQuery = true)
    fun getAvgDrawOdds(matchCode:String,rateSeq: Int):Double?
    @Query("select avg(odds_lose) from (select odds_lose from ouzhi where match_code=?1 and rate_seq=?2 and company in (select company from companys)) a",nativeQuery = true)
    fun getAvgLoseOdds(matchCode:String,rateSeq: Int):Double?//,limit:Int?=60


    //=======================以下让球公司凯利值风向========================

    //计算【统计让球公司的】最大值凯利d
    @Query("select max(kl_win) from (select kl_win from ouzhi t where t.kl_win >:kl and rate_seq = :rateSeq and match_code=:matchCode " +
            //" and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)" +
            " and company in (select company from rang_qiu_zhi where match_code=:matchCode) " +
            " limit :limit) a",nativeQuery = true)
    fun getTjMaxKlWin(@Param("kl")kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String,@Param("limit")limit:Int?=200):Double?
    @Query("select max(kl_draw) from (select kl_draw from ouzhi t where t.kl_draw >:kl and rate_seq = :rateSeq and match_code=:matchCode " +
            //"and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`) " +
            " and company in (select company from rang_qiu_zhi where match_code=:matchCode) " +
            "limit :limit) a ",nativeQuery = true)
    fun getTjMaxKlDraw(@Param("kl")kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String,@Param("limit")limit:Int?=200):Double?
    @Query("select max(kl_Lose) from (select kl_Lose from ouzhi t where t.kl_lose >:kl and rate_seq = :rateSeq and match_code=:matchCode " +
            //" and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`) " +
            " and company in (select company from rang_qiu_zhi where match_code=:matchCode)" +
            "limit :limit) a ",nativeQuery = true)
    fun getTjMaxKlLose(@Param("kl")kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String,@Param("limit")limit:Int?=200):Double?

    //计算平均超出预警的凯利值
    @Query("select avg(kl_win) from (select kl_win from ouzhi t where t.kl_win > :kl and rate_seq = :rateSeq and match_code=:matchCode " +
            //"and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win` )" +
            "and company in (select company from rang_qiu_zhi where match_code=:matchCode) " +
            "  limit :limit ) a ",nativeQuery = true)
    fun getTjAvgKlWin(@Param("kl")kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String,@Param("limit")limit:Int?=200):Double?
    @Query("select avg(kl_draw) from (select kl_draw from ouzhi t where t.kl_draw > :kl and rate_seq = :rateSeq and match_code=:matchCode " +
            //"and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`) " +
            "and company in (select company from rang_qiu_zhi where match_code=:matchCode)" +
            "limit :limit) a ",nativeQuery = true)
    fun getTjAvgKlDraw(@Param("kl")kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String,@Param("limit")limit:Int?=200):Double?
    @Query("select avg(kl_Lose) from (select kl_Lose from ouzhi t where t.kl_Lose > :kl and rate_seq = :rateSeq and match_code=:matchCode " +
            //"and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`) " +
            "and company in (select company from rang_qiu_zhi where match_code=:matchCode)" +
            "limit :limit) a ",nativeQuery = true)
    fun getTjAvgKlLose(@Param("kl")kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String,@Param("limit")limit:Int?=200):Double?



    //统计凯利超过预警胜平负，传入及时或者初始
    @Query("select count(1)  from ouzhi t where t.kl_win >:kl and rate_seq = :rateSeq and match_code=:matchCode " +
            // "and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)" +
            " and company in (select company from rang_qiu_zhi where match_code=:matchCode) ",nativeQuery = true)
    fun getTjCountByKlWinGreaterThanAndRateSeqAndMatchCode(@Param("kl")kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String): Int
    @Query("select count(1)  from ouzhi t where t.kl_draw >:kl and rate_seq = :rateSeq and match_code=:matchCode " +
            // "and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`) " +
            " and company in (select company from rang_qiu_zhi where match_code=:matchCode)",nativeQuery = true)
    fun getTjCountByKlDrawGreaterThanAndRateSeqAndMatchCode(@Param("kl")kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String): Int
    @Query("select count(1)  from ouzhi t where t.kl_lose >:kl and rate_seq = :rateSeq and match_code=:matchCode " +
            //   " and company not in ( select company from ouzhi a where a.match_code = t.`match_code` and rate_seq=0 and a.odds_draw = t.`odds_draw` and a.`odds_lose`=t.`odds_lose` and a.`odds_win` = t.`odds_win`)" +
            " and company in (select company from rang_qiu_zhi where match_code=:matchCode) ",nativeQuery = true)
    fun getTjCountByKlLoseGreaterThanAndRateSeqAndMatchCode(@Param("kl") kl: Double,@Param("rateSeq")rateSeq: Int,@Param("matchCode")matchCode:String): Int


}
