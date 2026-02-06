package com.scroll.jingcai.restful.schedule

import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import com.scroll.jingcai.restful.biz.*
import com.scroll.jingcai.restful.entity.MatchResult
import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.RangQiuZhi
import com.scroll.jingcai.restful.utils.SfbCal
import com.scroll.jingcai.restful.utils.minus
import org.apache.commons.logging.LogFactory
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.jsoup.UncheckedIOException
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.io.File
import java.net.SocketTimeoutException
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

/**
 * 下载赛果
 */
@Component
class DownloadResult(val matchResultService: MatchResultService, val computerService: ComputerService, val ouzhiService: OuzhiService, val rangQiuZhiService: RangQiuZhiService) {

    val log = LogFactory.getLog(ScheduledTasks::class.java)!!

    private val dateFormat = SimpleDateFormat("HH:mm:ss")


    //@Scheduled(fixedRate = (60 * 1000 * 120).toLong(),initialDelay=1000)
    fun downloadMatchResult(riqi: String? = null) {
        var downloadurl = "http://odds.500.com/"
        riqi?.let {
            downloadurl += "index_jczq_${riqi}.shtml"
        }
        //println("=========================启动下载前一天的赛果${downloadurl}==========================")
        val doc: Document = DownloadUtils.jsoupConnect(downloadurl)
        val matchs: Elements = doc.select("#main-tbody tr")
        var idx = 0
        val objList = ArrayList<MatchResult>()
        while (idx < matchs.size) {
            val matchCode = matchs[idx].attr("data-fid").toInt()
            //查询该数据是否已经保存
            val match = matchResultService.findByMatchCode(matchCode.toString())

            if (match == null) {
                val tds: Elements = matchs[idx].select("td")
                val tds2: Elements = matchs[idx + 1].select("td")
                val matchIdx = riqi?.replace("-", "") + tds[0].select("label").text()
                val matchType = tds[1].select("a").text()
                val matchTime = tds[3].text()
                val matchTeam = tds[4].select("a").text() + "VS" + tds[6].select("a").text()
                val matchScore = tds[5].select("span").text()

                if (matchScore.isNotBlank()) {
                    //查询当前公司赔率(竞彩赔率)
                    val oz_req = ouzhiService.getMaxRateSeq(matchCode) ?: 1
                    val rq_req = rangQiuZhiService.getMaxRateSeq(matchCode) ?: 1
                    val ouzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, oz_req, "竞彩官方")
                    val rqouzhi = rangQiuZhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, rq_req, "竞彩官方")
                    val tmp_arra = matchScore.split(":")

                    val ypplUrl = "http://odds.500.com/json/odds.php?fid=${matchCode}&&cid=3&type=asian&r=1"
                    val yppldoc = DownloadUtils.jsoupConnectResponse(ypplUrl)
                    var yppllist: List<List<*>>?=null
                    try {
                        yppllist = JSON.parse(yppldoc.body()) as List<List<*>>
                    } catch (e: SocketTimeoutException) {
                        yppllist = JSON.parse(yppldoc.body()) as List<List<*>>
                    } catch (e: UncheckedIOException) {
                        e.printStackTrace()
                    }

                    objList.add(MatchResult().apply {
                        this.matchCode = matchCode.toString()
                        this.scoreDesc = matchScore
                        this.scoreZhu = tmp_arra[0]
                        this.matchType = matchType
                        this.scoreKe = tmp_arra[1]
                        this.matchIdx = matchIdx
                        this.matchTeam = matchTeam
                        this.matchTime = matchTime
                        if (tmp_arra[0].toInt() > tmp_arra[1].toInt()) {
                            this.descResult = "主胜"
                        } else if (tmp_arra[0].toInt() == tmp_arra[1].toInt()) {
                            this.descResult = "平"
                        } else if (tmp_arra[0].toInt() < tmp_arra[1].toInt()) {
                            this.descResult = "主负"
                        }
                        yppllist?.let {
                            if(yppllist.isNotEmpty()){
                                this.yapan = it[0][1].toString().toDouble()
                                this.yp_left=it[0][0].toString().toDouble()
                                this.yp_right=it[0][2].toString().toDouble()
                            }
                        }
                        if (ouzhi.isNotEmpty()) {
                            this.pl_win = ouzhi.last().oddsWin
                            this.pl_draw = ouzhi.last().oddsDraw
                            this.pl_lose = ouzhi.last().oddsLose
                            this.createDate = ouzhi.last().createDate
                        }
                        if (rqouzhi.isNotEmpty()) {
                            this.rq_pl_win = rqouzhi.last().oddsWin
                            this.rq_pl_draw = rqouzhi.last().oddsDraw
                            this.rq_pl_lose = rqouzhi.last().oddsLose
                            this.rangqiuNum = rqouzhi.last().rangNum
                        }
                    })
                }
            }

            idx += 2
        }
        matchResultService.saveAll<MatchResult>(objList)
    }

    /**
     * 自动分析，延迟1秒启动
     */
    @Scheduled(fixedRate = (60 * 1000 * 20).toLong(), initialDelay = 1000)
    fun autoComputer() {
        println("======================自动下载赛果========================")
        //下载数据
        this.downloadMatchResult(SimpleDateFormat("yyyy-MM-dd").format(Date().minus(1)))
        this.downloadMatchResult()
    }

}

//
//fun main(args: Array<String>) {
//    var downloadurl = "http://odds.500.com/"
//    var riqi = "2019-04-25"
//    riqi?.let {
//        downloadurl += "index_jczq_${riqi}.shtml"
//    }
//    println("=========================启动下载前一天的赛果${downloadurl}==========================")
//    val doc: Document = Jsoup.connect(downloadurl).get()
//    val matchs: Elements = doc.select("#main-tbody tr")
//    var idx = 0
//    val objList = ArrayList<MatchResult>()
//    while (idx < matchs.size) {
//        val matchCode = matchs[idx].attr("data-fid").toInt()
//        //查询该数据是否已经保存
//        //val match = matchResultService.findByMatchCode(matchCode.toString())
//
//        val tds: Elements = matchs[idx].select("td")
//        //http://odds.500.com/json/odds.php?_=1556264470607&fid=765071&cid=3&type=asian&r=1
//        //获取亚盘信息
//        val ypplUrl = "http://odds.500.com/json/odds.php?fid=${matchCode}&&cid=3&type=asian&r=1"
//        val yppldoc = jsoupConnectResponse(ypplUrl)
//        var yppllist: List<List<*>>?=null
//        try {
//            yppllist = JSON.parse(yppldoc.body()) as List<List<*>>
//        } catch (e: SocketTimeoutException) {
//            yppllist = JSON.parse(yppldoc.body()) as List<List<*>>
//        } catch (e: UncheckedIOException) {
//            e.printStackTrace()
//        }
//
//        val matchIdx = riqi?.replace("-", "") + tds[0].select("label").text()
//        val matchType = tds[1].select("a").text()
//        val matchTime = tds[3].text()
//        val matchTeam = tds[4].select("a").text() + "VS" + tds[6].select("a").text()
//        val matchScore = tds[5].select("span").text()
//
//        val tmp_arra = matchScore.split(":")
//        var matchResult= MatchResult().apply {
//            this.matchCode = matchCode.toString()
//            this.scoreDesc = matchScore
//            this.scoreZhu = tmp_arra[0]
//            this.matchType = matchType
//            this.scoreKe = tmp_arra[1]
//            this.matchIdx = matchIdx
//            this.matchTeam = matchTeam
//            this.matchTime = matchTime
//            this.yapan = yapan
//            yppllist?.let {
//                this.yapan = it[0][1].toString().toDouble()
//                this.yp_left=it[0][0].toString().toDouble()
//                this.yp_right=it[0][2].toString().toDouble()
//            }
//            if (tmp_arra[0].toInt() > tmp_arra[1].toInt()) {
//                this.descResult = "主胜"
//            } else if (tmp_arra[0].toInt() == tmp_arra[1].toInt()) {
//                this.descResult = "平"
//            } else if (tmp_arra[0].toInt() < tmp_arra[1].toInt()) {
//                this.descResult = "主负"
//            }
//        }
//        println(JSONObject.toJSONString(matchResult))
//
//        idx += 2
//    }
//}
