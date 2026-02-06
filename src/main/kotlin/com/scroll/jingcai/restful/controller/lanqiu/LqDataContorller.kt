package com.scroll.jingcai.restful.controller.lanqiu

import com.alibaba.fastjson.JSON
import com.scroll.jingcai.restful.ReturnResponse
import com.scroll.jingcai.restful.biz.LqComputerService
import com.scroll.jingcai.restful.controller.WebResponse
import com.scroll.jingcai.restful.schedule.DownloadUtils
import com.scroll.jingcai.restful.utils.NumberUtil
import com.scroll.jingcai.restful.utils.minus
import com.scroll.jingcai.restful.utils.plus
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.text.SimpleDateFormat
import java.util.*


@RestController
@RequestMapping(value = ["/lq"])
class LqDataContorller(
        private final val lqComputerService: LqComputerService) {

    @GetMapping(value = ["/downloadallresult"])
    fun downloadallresult(): WebResponse {
        val date = Date()
        var startdate = date-365
        for (i in 0 ..365){
            startdate=startdate+1
            lqComputerService.downloadResult(startdate.stringFormat())
            println(startdate.stringFormat()+" 下载完成")
        }
        return WebResponse.success()
    }

    fun Date.stringFormat():String{
        return SimpleDateFormat("yyyy-MM-dd").format(this)
    }
}


//
//fun main5(args: Array<String>) {
//    val riqi: String? ="2019-04-30"
//    val matchNum = 15
//    val nearNum = 10
//    val resultList = arrayListOf<Map<*, *>>()
//    var matchUrl = "https://ews.500.com/score/lq/info?vtype=all"
//    riqi?.let {
//        matchUrl += "&expect=${riqi}"
//    }
//    println("=========================启动篮球任务${matchUrl}==========================")
//    var matchDateDoc: Connection.Response
//    try {
//        matchDateDoc = DownloadUtils.jsoupConnectResponse(matchUrl)
//    } catch (e: Exception) {
//        e.printStackTrace()
//        matchDateDoc = DownloadUtils.jsoupConnectResponse(matchUrl)
//    }
//    val matchObject = JSON.parseObject(matchDateDoc.body(), ReturnResponse::class.java)
//
//
//    matchObject.data?.also {
//        val matchList = JSON.parse(it.get("matches")) as List<Map<*, *>>
//        matchList.forEach {
//            val resultMap = linkedMapOf<String, Any>()
//
//            val fid = it.get("fid").toString()
//            if (fid.isNullOrBlank()) {
//                return@forEach
//            }
//            var matchTime = it.get("matchdate").toString() + ":00"
//            val matchTeam=it.get("hometeamname").toString()+ " VS " +it.get("awayteamname").toString()
//            resultMap.put("比赛队伍",matchTeam)
//            resultMap.put("比赛时间",matchTime)
//            var homeTeamName =it.get("hometeamname").toString()
//            val awayTeamName=it.get("awayteamname").toString()
//
//            var homeTeamId = it.get("homeid").toString()
//            var awayTeamId = it.get("awayid").toString()
//
//
//            val homeLastDateString = "https://odds.500.com/lq/shuju_ajax.php?num=${matchNum}&id=${fid}&teamid=${homeTeamId}"
//            var homeDateDoc: Connection.Response  // Jsoup.connect("https://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//
//            try {
//                homeDateDoc = DownloadUtils.jsoupConnectResponse(homeLastDateString)
//            } catch (e: Exception) {
//                e.printStackTrace()
//                homeDateDoc =DownloadUtils.jsoupConnectResponse(homeLastDateString)
//            }
//
//            val homeMap = JSON.parse(homeDateDoc.body()) as Map<*, *>
//            val homeDoc = Jsoup.parse(homeMap.get("content").toString())
//            //近期所有比赛
//            val homeNearMatchs = homeDoc.select("div.lq_toolTips")
//            //println(homeTeamName)
//            var homeAllScore = 0
//            val homeNearScoreArray= arrayListOf<Int>()
//
//            homeNearMatchs.forEachIndexed { index, element ->
//                //println("${index}======${element.attr("awayscore")}")
//
//                //客队名称
//                val homeNear_awayTeam = element.attr("awayteamname")
//                //主队名称
//                val homeNear_homeTeam = element.attr("hometeamname")
//
//                //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
//                //当场得分
//                var score = 0
//                if (homeTeamName == homeNear_homeTeam) {
//                    score = element.attr("homescore").toInt()
//                }
//                if (homeTeamName == homeNear_awayTeam) {
//                    score = element.attr("awayscore").toInt()
//                }
//                homeAllScore += score
//
//                if(index<nearNum){
//                    homeNearScoreArray.add(score)
//                }
//            }
//
//            val homeAvgScore = NumberUtil.formatDouble2Num(homeAllScore.div(matchNum).toDouble())
//            resultMap.put("主队名称", homeTeamName)
//            resultMap.put("主队近【${nearNum}场得分】", homeNearScoreArray)
//            resultMap.put("主队近【${matchNum}场平均分】", NumberUtil.formatDouble2Num(homeAllScore.div(matchNum).toDouble()))
//            //统计主队近期在主队的比分  https://odds.500.com/lq/shuju_ajax.php?hoa=1&id=134528&teamid=892&t=1539917880075
//            val home_HomeDateString = "https://odds.500.com/lq/shuju_ajax.php?hoa=1&id=${fid}&teamid=${homeTeamId}"
//            var home_HomeDateDoc: Connection.Response  // Jsoup.connect("https://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//
//            try {
//                home_HomeDateDoc = DownloadUtils.jsoupConnectResponse(home_HomeDateString)
//            } catch (e: Exception) {
//                e.printStackTrace()
//                home_HomeDateDoc = DownloadUtils.jsoupConnectResponse(home_HomeDateString)
//            }
//
//            val home_HomeMap = JSON.parse(home_HomeDateDoc.body()) as Map<*, *>
//            //println(homeMap.get("content"))
//            val home_HomeDoc = Jsoup.parse(home_HomeMap.get("content").toString())
//
//            //println(home_HomeDoc.html())
//            //近期所有比赛
//            val home_HomeNearMatchs = home_HomeDoc.select("div.lq_toolTips")
//            var home_HomeAllScore = 0
//            val home_HomeNearScoreArray= arrayListOf<Int>()
//            home_HomeNearMatchs.forEachIndexed { index, element ->
//                //println("${index}======${element.attr("awayscore")}")
//
//                //客队名称
//                val homeNear_awayTeam = element.attr("awayteamname")
//                //主队名称
//                val homeNear_homeTeam = element.attr("hometeamname")
//
//                //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
//                //当场在主队得分
//                var score = 0
//                score =element.attr("homescore").toInt()
//                home_HomeAllScore +=  score
//                if(index<nearNum){
//                    home_HomeNearScoreArray.add(score)
//                }
//            }
//            resultMap.put("主队近10场【主场作战】平均分", NumberUtil.formatDouble2Num(home_HomeAllScore.div(10).toDouble()))
//            resultMap.put("主队近10场【主场作战】得分", home_HomeNearScoreArray)
//
//            //==================================主队近期数据统计END=============================================
//            resultMap.put("=============", "=================")
//            //==================================客队近期数据统计START=============================================
//
//            val awayLastDateString = "https://odds.500.com/lq/shuju_ajax.php?num=${matchNum}&id=${fid}&teamid=${awayTeamId}"
//            var awayDateDoc: Connection.Response  // Jsoup.connect("https://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()。
//            try {
//                awayDateDoc = DownloadUtils.jsoupConnectResponse(awayLastDateString)
//            } catch (e: Exception) {
//                e.printStackTrace()
//                awayDateDoc = DownloadUtils.jsoupConnectResponse(awayLastDateString)
//            }
//            val awayMap = JSON.parse(awayDateDoc.body()) as Map<*, *>
//            //println(awayMap.get("content"))
//            val awayDoc = Jsoup.parse(awayMap.get("content").toString())
//            //近期所有比赛
//            val awayNearMatchs = awayDoc.select("div.lq_toolTips")
//            var awayAllScore = 0
//            val awayNearScoreArray= arrayListOf<Int>()
//            awayNearMatchs.forEachIndexed { index, element ->
//                //println("${index}======${element.attr("awayteamname")}")
//                //客队名称
//                val homeNear_awayTeam = element.attr("awayteamname")
//                //主队名称
//                val homeNear_homeTeam = element.attr("hometeamname")
//
//                //println("客队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
//                //当场得分
//                var score = 0
//                if (awayTeamName == homeNear_homeTeam) {
//                    score = element.attr("homescore").toInt()
//                }
//                if (awayTeamName == homeNear_awayTeam) {
//                    score = element.attr("awayscore").toInt()
//                }
//                awayAllScore += score
//                if(index<nearNum){
//                    awayNearScoreArray.add(score)
//                }
//            }
//            resultMap.put("客队名称", awayTeamName)
//            val awayAvgScore = NumberUtil.formatDouble2Num(awayAllScore.div(matchNum).toDouble())
//            resultMap.put("客队近【${matchNum}场平均分】", awayAvgScore)
//            resultMap.put("客队近【${nearNum}场得分】", awayNearScoreArray)
//
//            //统计主队近期在主队的比分  https://odds.500.com/lq/shuju_ajax.php?hoa=2&id=134528&teamid=892&t=1539917880075
//            val away_awayDateString = "https://odds.500.com/lq/shuju_ajax.php?hoa=2&id=${fid}&teamid=${awayTeamId}"
//            var away_awayDateDoc: Connection.Response  // Jsoup.connect("https://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//
//            try {
//                away_awayDateDoc = DownloadUtils.jsoupConnectResponse(away_awayDateString)
//            } catch (e: Exception) {
//                e.printStackTrace()
//                away_awayDateDoc =DownloadUtils.jsoupConnectResponse(away_awayDateString)
//            }
//            val away_awayMap = JSON.parse(away_awayDateDoc.body()) as Map<*, *>
//            //println(away_awayMap.get("content"))
//            val away_awayeDoc = Jsoup.parse(away_awayMap.get("content").toString())
//
//            //println(away_awayeDoc.html())
//            //近期所有比赛
//            val away_awayNearMatchs = away_awayeDoc.select("div.lq_toolTips")
//            var away_awayAllScore = 0
//            val awayawayNearScoreArray= arrayListOf<Int>()
//            away_awayNearMatchs.forEachIndexed { index, element ->
//                //println("${index}======${element.attr("awayscore")}")
//
//                //客队名称
//                val homeNear_awayTeam = element.attr("awayteamname")
//                //主队名称
//                val homeNear_homeTeam = element.attr("hometeamname")
//
//                //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
//                //当场在主队得分
//                var score = 0
//                score =element.attr("homescore").toInt()
//                away_awayAllScore +=  score
//                if(index<nearNum){
//                    awayawayNearScoreArray.add(score)
//                }
//            }
//            resultMap.put("客队近10场【客场作战】平均分", NumberUtil.formatDouble2Num(away_awayAllScore.div(10).toDouble()))
//            resultMap.put("客队近10场【客场作战】得分", awayawayNearScoreArray)
//            //==================================客队近期数据统计END============================================
//            resultMap.put("=================================", "")
//            resultMap.put("双方平均进球总和", homeAvgScore + awayAvgScore)
//            for ( i in 0..nearNum-1){
//                resultMap.put("双方最近进球总和【${i}】",awayNearScoreArray[i]+homeNearScoreArray[i])
//            }
//            resultList.add(resultMap)
//        }
//
//    }
//    println(JSON.toJSONString(resultList))
//}