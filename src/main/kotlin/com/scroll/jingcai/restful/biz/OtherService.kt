package com.scroll.jingcai.restful.biz

import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import com.scroll.jingcai.restful.ReturnResponse
import com.scroll.jingcai.restful.schedule.DownloadUtils
import org.hibernate.SQLQuery
import org.hibernate.transform.Transformers
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.jsoup.UncheckedIOException
import org.jsoup.nodes.Document
import org.springframework.cache.annotation.CachePut
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import java.net.SocketTimeoutException
import javax.persistence.EntityManager

interface OtherService {

    /**
     *  开始计算结果,传入结果批次参数
     *  matchTime:08-22
     *  year:2018年
     */
    fun queryMatchByMatchIdx(matchIdx: String): List<Map<String, String>>

    fun queryMatchByMatchIdxNocache(matchIdx: String): List<Map<String, String>>
    fun putMatchByMatchIdx(matchIdx: String, week: String): List<Map<String, String>>

    fun querySfcMatchByMatchIdx(matchIdx: String): List<Map<String, String>>

    fun queryRecommends(matchIdx: String, dashen: String): List<Map<String, String>>
    fun queryDashen(matchIdx: String): List<Map<String, String>>
    fun querySfcRecommends(matchIdx: String, dashen: String): List<Map<String, String>>
    fun querySfcDashen(matchIdx: String): List<Map<String, String>>
    fun querySfccq(): List<Map<String, String>>
    //获取球队信息
    fun getTeamInfo(fid: String): String
}
//
//fun main(args: Array<String>) {
//    val fid = 732593
//    var teamWorthUrl="https://ews.500.com/score/zq/teamworth?fid=$fid"
//    val teamWorthDoc = com.scroll.jingcai.restful.biz.jsoupConnectResponse(teamWorthUrl)
//    var teamWorthMap= JSONObject()
//    try {
//        teamWorthMap = JSON.parseObject(teamWorthDoc.body())
//        println(JSON.parseObject(JSON.parseObject(teamWorthMap.getString("data")).getString("worth")).get("aworth"))
//    } catch (e: SocketTimeoutException) {
//        teamWorthMap = JSON.parseObject(teamWorthDoc.body())
//    } catch (e: UncheckedIOException) {
//        e.printStackTrace()
//    }
//
//
//}
//

@Service
class OtherServiceImpl(
        private var resultService: ResultService,
        private var ouzhiService: OuzhiService,
        private final val em: EntityManager,
        private var rangQiuZhiService: RangQiuZhiService
) : OtherService {
    override fun getTeamInfo(fid: String): String {
        var result=mutableMapOf<String, String>()

        var teamInfoUrl = "https://ews.500.com/score/zq/baseinfo?fid=$fid"
        val teamInfoDoc = DownloadUtils.jsoupConnectResponse(teamInfoUrl)
        var teamInfoMap= ReturnResponse()
        try {
            teamInfoMap = JSON.parseObject(teamInfoDoc.body(), ReturnResponse::class.java)
        } catch (e: SocketTimeoutException) {
            teamInfoMap = JSON.parseObject(teamInfoDoc.body(), ReturnResponse::class.java)
        } catch (e: UncheckedIOException) {
            e.printStackTrace()
        }
        result.put("awayTeamPm",teamInfoMap.data!!.get("awaysxname")+"["+teamInfoMap.data!!.get("astr")+"")
        result.put("HomeTeamPm",teamInfoMap.data!!.get("homesxname")+"["+teamInfoMap.data!!.get("hstr")+"")

        var teamWorthUrl="https://ews.500.com/score/zq/teamworth?fid=$fid"
        val teamWorthDoc = DownloadUtils.jsoupConnectResponse(teamWorthUrl)
        var teamWorthMap= JSONObject()
        try {
            teamWorthMap = JSON.parseObject(teamWorthDoc.body())
        } catch (e: SocketTimeoutException) {
            teamWorthMap = JSON.parseObject(teamWorthDoc.body())
        } catch (e: UncheckedIOException) {
            e.printStackTrace()
        }
        result.put("awayTeamWh",JSON.parseObject(JSON.parseObject(teamWorthMap.getString("data")).getString("worth")).get("aworth").toString())
        result.put("HomeTeamWh",JSON.parseObject(JSON.parseObject(teamWorthMap.getString("data")).getString("worth")).get("hworth").toString())
        return result.get("HomeTeamPm")+"-"+result.get("HomeTeamWh")+"]"+"VS"+result.get("awayTeamPm")+"-"+result.get("awayTeamWh")+"]"
    }

    @Cacheable(cacheNames = ["MATCHS"], key = "'MATCHS:'+#matchIdx")
    override fun queryMatchByMatchIdx(matchIdx: String): List<Map<String, String>> {
        var sql = "select distinct 0 as id,CONCAT(match_code,'') as match_code,substring(match_idx,9) as match_idx,match_team,match_time,match_type from match_list t where t.match_idx like '%${matchIdx}%' order by match_idx "
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        var results =query.resultList as MutableList<MutableMap<String, String>>
        results.forEach {
            try {
                var matchteam = getTeamInfo(it.get("match_code").toString())
                it.put("match_team", matchteam)
            }catch (e:Exception){
            }
        }
        return results
    }

    override fun queryMatchByMatchIdxNocache(matchIdx: String): List<Map<String, String>> {

        var sql = "select distinct 0 as id,CONCAT(match_code,'') as match_code,substring(match_idx,9) as match_idx,match_team,match_time,match_type from match_list t where t.match_idx like '%${matchIdx}%' order by match_idx "
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        var results =query.resultList as MutableList<MutableMap<String, String>>
        results.forEach {
            try {
                var matchteam = getTeamInfo(it.get("match_code").toString())
                it.put("match_team", matchteam)
            }catch (e:Exception){
            }
        }
        return results
    }

    @CachePut(cacheNames = ["MATCHS"], key = "'MATCHS:'+#matchIdx+' '+#week")
    override fun putMatchByMatchIdx(matchIdx: String, week: String): List<Map<String, String>> {
        var sql = "select distinct 0 as id,CONCAT(match_code,'') as match_code,substring(match_idx,9) as match_idx,match_team,match_time,match_type from match_list t where t.match_idx like '%${matchIdx} ${week}%' order by match_idx "
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        var results =query.resultList as MutableList<MutableMap<String, String>>
        results.forEach {
            try {
                var matchteam = getTeamInfo(it.get("match_code").toString())
                it.put("match_team", matchteam)
            }catch (e:Exception){
            }
        }
        return results
    }

    override fun querySfcMatchByMatchIdx(matchIdx: String): List<Map<String, String>> {

        var sql = "select distinct 0 as id,CONCAT(match_code,'') as match_code,match_idx,match_team,match_time,match_type from sfc_ouzhi t where t.match_idx like '${matchIdx}%' order by match_idx"
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        return query.resultList as List<Map<String, String>>
    }

    override fun querySfccq(): List<Map<String, String>> {
        var sql = "select distinct substring(match_idx,1,5) as cq from sfc_ouzhi t order by cq desc limit 10"
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        return query.resultList as List<Map<String, String>>
    }

    override fun queryRecommends(matchIdx: String, dashen: String): List<Map<String, String>> {
        var sql = "select b.* from marks b where match_code in (select distinct match_code from match_list t where t.match_idx like '%${matchIdx}%') and dashen='${dashen}' and tag='JC' order by b.seq"
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        return query.resultList as List<Map<String, String>>
    }

    override fun queryDashen(matchIdx: String): List<Map<String, String>> {
        var sql = "select distinct dashen from marks b where match_code in (select distinct match_code from match_list t where t.match_idx like '%${matchIdx}%') and tag='JC' order by b.seq"
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        return query.resultList as List<Map<String, String>>
    }

    override fun querySfcRecommends(matchIdx: String, dashen: String): List<Map<String, String>> {
        var sql = "select b.* from marks b where match_code in (select distinct match_code from sfc_ouzhi t where t.match_idx like '%${matchIdx}%') and dashen='${dashen}' and tag='SFC' order by b.seq"
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        return query.resultList as List<Map<String, String>>
    }

    override fun querySfcDashen(matchIdx: String): List<Map<String, String>> {
        var sql = "select distinct dashen from marks b where match_code in (select distinct match_code from sfc_ouzhi t where t.match_idx like '%${matchIdx}%') and tag='SFC' order by b.seq"
        val query = em.createNativeQuery(sql)
        query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
        return query.resultList as List<Map<String, String>>
    }


    fun jsoupConnect(url: String): Document {
        //println(url)
        var pageDoc: Document
        try {
            pageDoc = Jsoup.connect(url).timeout(1 * 1000).maxBodySize(0).get()
        } catch (e: Exception) {
            //e.printStackTrace()
            //println("===>>>自动重连===${url}")
            pageDoc = jsoupConnect(url)
        } catch (e: UncheckedIOException) {
            println("===>>>遇到文件流错误===${url}")
            pageDoc = jsoupConnect(url)
        }

        return pageDoc
    }

    fun jsoupConnectResponse(url: String): Connection.Response {
        //println(url)
        var pageDoc: Connection.Response
        try {
            pageDoc = Jsoup.connect(url)
                    .header("Accept", "*/*")
                    .header("Accept-Encoding", "gzip, deflate")
                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                    .header("Content-Type", "application/json;charset=UTF-8")
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                    .timeout(1000).ignoreContentType(true).execute()
        } catch (e: Exception) {
            //e.printStackTrace()
            //println("===>>>自动重连===${url}")
            pageDoc = jsoupConnectResponse(url)
        } catch (e: UncheckedIOException) {
            println("===>>>遇到文件流错误===${url}")
            pageDoc = jsoupConnectResponse(url)
        }

        return pageDoc
    }

}