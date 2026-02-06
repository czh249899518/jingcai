package com.scroll.jingcai.restful.controller

import com.alibaba.fastjson.JSON
import com.google.gson.Gson
import com.scroll.jingcai.restful.entity.ApplayShuangsq
import com.scroll.jingcai.restful.entity.Shuangseqiu
import com.scroll.jingcai.restful.repository.ApplySsqRepository
import com.scroll.jingcai.restful.repository.ShuangseqiuRepository
import org.hibernate.SQLQuery
import org.hibernate.transform.Transformers
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.jsoup.UncheckedIOException
import org.springframework.beans.BeanUtils
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal
import java.util.*
import javax.persistence.EntityManager
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

/**
 * @author : windy
 * @version :1.0
 * @date : 2021/7/8 9:00
 * @mobile : 17756595878
 */

@RestController
@RequestMapping(value = ["/shuangseqiu"])
class ShuangseqiuController(
    private final val shuangseqiuRepository: ShuangseqiuRepository,
    private final val applySsqRepository: ApplySsqRepository,
    private final val redisTemplate: RedisTemplate<String, String>,
    private final val em: EntityManager

) {

    //插入历史数据
    @GetMapping("/addhistory")
    fun listAll(dayStart:String?,dayEnd:String?): String {
        //val dayStart = "2021" + '-' + "07-11"
        //val dayEnd = "2021" + '-' + "07-09"
        val pageNo = 1
        val allList: ArrayList<Shuangseqiu> = ArrayList()
        val res =
            ssqJsoupConnect("http://www.cwl.gov.cn/cwl_admin/front/cwlkj/search/kjxx/findDrawNotice?name=ssq&issueCount=&issueStart=&issueEnd=&dayStart=$dayStart&dayEnd=$dayEnd&pageNo=$pageNo&pageSize=30&week=&systemType=PC")
        println(res.body())
        val jsonResult = JSON.parseObject(res.body(), GfjcBody::class.java)
        //获取第一页数据
        jsonResult.result.forEach {
            val newShuangseqiu: Shuangseqiu = JSON.parseObject(JSON.toJSONString(it), Shuangseqiu::class.java)
            val oldssq = shuangseqiuRepository.findAllByCode(newShuangseqiu.code)
            if(oldssq==null){
                allList.add(newShuangseqiu)
            }
        }
        //开始获取第二页数据
        if (jsonResult.pageNum.toInt() > 1) {
            for (curpage in 2..jsonResult.pageNum.toInt()) {
                val pageRes =
                    ssqJsoupConnect("http://www.cwl.gov.cn/cwl_admin/front/cwlkj/search/kjxx/findDrawNotice?name=ssq&issueCount=&issueStart=&issueEnd=&dayStart=$dayStart&dayEnd=$dayEnd&pageNo=$curpage&pageSize=30&week=&systemType=PC")
                val pageJsonResult = JSON.parseObject(pageRes.body(), GfjcBody::class.java)
                //获取新数据
                pageJsonResult.result.forEach {
                    val newShuangseqiu: Shuangseqiu = JSON.parseObject(JSON.toJSONString(it), Shuangseqiu::class.java)
                    val oldssq = shuangseqiuRepository.findAllByCode(newShuangseqiu.code)
                    if(oldssq==null){
                        allList.add(newShuangseqiu)
                    }
                }
            }
        }
        shuangseqiuRepository.saveAll<Shuangseqiu>(allList)
        return "success"
    }

    @GetMapping("/suiji")
    fun suijizhu(suijicishu: Int?,matchcode:String?): WebResponse {

        var result: ArrayList<HashMap<String, String>> = ArrayList()
        var tempsuijicishu=1
        if (suijicishu != null) {
            tempsuijicishu=suijicishu
        }
        if (tempsuijicishu != null) {
            if(tempsuijicishu>10000){
                return WebResponse.error("你买的太多了，别扯了，你没钱！")
            }
            //查询篮球概率
            val sql ="SELECT COUNT(1)/(SELECT COUNT(1) FROM shuangseqiu )*100 AS 'gailv',blue  FROM `shuangseqiu`  GROUP BY  blue  "
            val query = em.createNativeQuery(sql)
            query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
            val blueRand = query.resultList as MutableList<MutableMap<String, String>>

            //查询红色球概率
            val redGailvList = ArrayList<HashMap<String, Any>>()
            var suijiallcount = 0.0
            for (redno in 1..33) {
                var temp = "" + redno
                if (redno < 10) {
                    temp = "0" + redno
                }
                val redsql ="SELECT COUNT(1)/(SELECT COUNT(1) FROM shuangseqiu )*100  AS gailv FROM shuangseqiu WHERE red LIKE '%$temp%'"
                val redquery = em.createNativeQuery(redsql)
                redquery.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
                val redRand = redquery.resultList as MutableList<MutableMap<String, BigDecimal>>
                suijiallcount += redRand[0]["gailv"]!!.toDouble()
                redGailvList.add(
                    hashMapOf(
                        "red" to temp, "gailv" to redRand[0]["gailv"]!!.toDouble()
                    )
                )
            }

            //查询所有历史数据

            var historyred = arrayListOf<String>()
             shuangseqiuRepository.findAll().forEach{
                historyred.add(it.red)
            }
            //-----------------------开始随机----------------------------------------
            for (i in 1..tempsuijicishu) {
                println("正在计算第[$i]条")

                //蓝色球随机
                val suijishuBlue = Math.random() * 100
                var temp = 0.0
                var blueNo = "00"
                for (shuzi in blueRand) {
                    temp += shuzi["gailv"].toString().toDouble()
                    if (suijishuBlue <= temp) {
                        blueNo = shuzi["blue"].toString()
                        break;
                    }
                }

                val redRs = ArrayList<String>()
                //红色球,随机六次
                for ( i in 0..1000) {
                    val suijishuRed = Math.random() * suijiallcount
                    var temp = 0.0
                    for (redshuzi in redGailvList) {
                        temp += redshuzi["gailv"].toString().toDouble()
                        if (suijishuRed <= temp) {
                            if (redRs.contains(redshuzi["red"].toString())) {
                                //如果存在重新循环
                                break
                            }
                            redRs.add(redshuzi["red"].toString())
                            break
                        }
                    }
                    if (redRs.size == 6) {
                        redRs.sort()
                        break
                    }
                }

                var redResultNo = ""
                var redResSave = ""

                redRs.forEach {
                    redResultNo += "【$it】"
                    redResSave += it+","
                }
                redResSave = redResSave.substring(0,redResSave.length-1)

               val panduan = applySsqRepository.findTopByRed(redResSave)



                result.add(
                    linkedMapOf(
                        "红色球号码：" to redResultNo,
                        "蓝色球号码" to "【$blueNo】",
                        "此号码是否在曾经开奖中出现过" to ""+historyred.contains(redResSave),
                        "此号码是否在历史购买中出现过"  to  if ( panduan!=null) "true" else "false",
                        "blue" to blueNo,
                        "red" to redResSave
                    )
                )
            }
        }

        val saveList = ArrayList<ApplayShuangsq>()
        result.forEach {
            saveList.add(ApplayShuangsq().apply {
                this.blue=it["blue"]!!
                this.red=it["red"]!!
                matchcode?.let {
                    this.code=it
                }
            })
        }
        applySsqRepository.saveAll<ApplayShuangsq>(saveList)
        return WebResponse.success(result);
    }

    fun ssqJsoupConnect(url: String): Connection.Response {
        //println(url)
        var pageDoc: Connection.Response
        try {
            pageDoc = Jsoup.connect(url)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .header("Referer", "http://www.cwl.gov.cn/kjxx/ssq/kjgg/")
                .timeout(1000).ignoreContentType(true).execute()
        } catch (e: Exception) {
            pageDoc = ssqJsoupConnect(url)
        } catch (e: UncheckedIOException) {
            println("===>>>遇到文件流错误===${url}")
            pageDoc = ssqJsoupConnect(url)
        }

        return pageDoc
    }

    class GfjcBody() {
        var state = "";
        var message = "";
        var pageNo = "";
        var pageNum = "";
        var Tflag = "";
        var result: ArrayList<HashMap<String, String>> = ArrayList()
    }

//
//    fun main333(args: Array<String>) {
//
//        var blueRand = ArrayList<HashMap<String, Any>>()
//
//        blueRand.add(hashMapOf("no" to "01", "gailv" to 7.0258))
//        blueRand.add(hashMapOf("no" to "02", "gailv" to 5.6987))
//        blueRand.add(hashMapOf("no" to "03", "gailv" to 6.0109))
//        blueRand.add(hashMapOf("no" to "04", "gailv" to 6.0109))
//        blueRand.add(hashMapOf("no" to "05", "gailv" to 5.1522))
//        blueRand.add(hashMapOf("no" to "06", "gailv" to 6.2451))
//        blueRand.add(hashMapOf("no" to "07", "gailv" to 7.7283))
//        blueRand.add(hashMapOf("no" to "08", "gailv" to 6.0109))
//        blueRand.add(hashMapOf("no" to "09", "gailv" to 5.8548))
//        blueRand.add(hashMapOf("no" to "10", "gailv" to 5.8548))
//        blueRand.add(hashMapOf("no" to "11", "gailv" to 6.0890))
//        blueRand.add(hashMapOf("no" to "12", "gailv" to 7.4941))
//        blueRand.add(hashMapOf("no" to "13", "gailv" to 5.3084))
//        blueRand.add(hashMapOf("no" to "14", "gailv" to 6.4012))
//        blueRand.add(hashMapOf("no" to "15", "gailv" to 6.0890))
//        blueRand.add(hashMapOf("no" to "16", "gailv" to 7.0259))
//
//        var random: Random = Random()
//
//
//        val suijishu = Math.random() * 100
//        var temp = 0.0
//        var blueNo = "00"
//        for (shuzi in blueRand) {
//            temp += shuzi["gailv"].toString().toDouble()
//            if (suijishu <= temp) {
//                println("当前蓝球为：" + shuzi["no"])
//                blueNo = shuzi["no"].toString()
//                break;
//            }
//        }
//
//    }
}