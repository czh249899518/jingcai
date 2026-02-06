package com.scroll.jingcai.restful.biz

import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import com.scroll.jingcai.restful.ReturnListResponse
import com.scroll.jingcai.restful.ReturnResponse
import com.scroll.jingcai.restful.entity.LqResult
import com.scroll.jingcai.restful.schedule.DownloadUtils
import com.scroll.jingcai.restful.utils.NumberUtil
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.springframework.stereotype.Service
import kotlin.math.absoluteValue
import kotlin.system.exitProcess

interface LqComputerService {

    fun downloadResult(riqi: String)


    fun fenxiAllScore(saiji: String)
}

fun getAvgScore(matchId: String,
                homeTeamId: String, homeTeamName: String,
                awayTeamId: String, awayTeamName: String

) {

    val matchNum = 15
    val nearNum = 10

    val resultMap = linkedMapOf<String, Any>()

    //获取近期比赛数据：http://odds.500.com/lq/shuju_ajax.php?num=10&id=134528&teamid=892&t=1539852223975

    //==================================主队近期数据统计=============================================
    val homeLastDateString = "http://odds.500.com/lq/shuju_ajax.php?num=${matchNum}&id=${matchId}&teamid=${homeTeamId}"
    var homeDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
    try {
        homeDateDoc = Jsoup.connect(homeLastDateString)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .timeout(10000).ignoreContentType(true).execute();
    } catch (e: Exception) {
        e.printStackTrace()
        homeDateDoc = Jsoup.connect(homeLastDateString)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .timeout(10000).ignoreContentType(true).execute();
    }
    // println(homeDateDoc.body())

    val homeMap = JSON.parse(homeDateDoc.body()) as Map<*, *>
    //println(homeMap.get("content"))
    val homeDoc = Jsoup.parse(homeMap.get("content").toString())

    //println(homeDoc.html())
    //近期所有比赛
    val homeNearMatchs = homeDoc.select("div.lq_toolTips")
    //println(homeTeamName)
    var homeAllScore = 0
    val homeNearScoreArray = arrayListOf<Int>()
    homeNearMatchs.forEachIndexed { index, element ->
        //println("${index}======${element.attr("awayscore")}")

        //客队名称
        val homeNear_awayTeam = element.attr("awayteamname")
        //主队名称
        val homeNear_homeTeam = element.attr("hometeamname")

        //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
        //当场得分
        var score = 0
        if (homeTeamName == homeNear_homeTeam) {
            score = element.attr("homescore").toInt()
        }
        if (homeTeamName == homeNear_awayTeam) {
            score = element.attr("awayscore").toInt()
        }
        homeAllScore += score

        if (index < nearNum) {
            homeNearScoreArray.add(score)
        }
    }

    val homeAvgScore = NumberUtil.formatDouble2Num(homeAllScore.div(matchNum).toDouble())
    resultMap.put("主队名称", homeTeamName)
    resultMap.put("主队近【${nearNum}场得分】", homeNearScoreArray)
    resultMap.put("主队近【${matchNum}场平均分】", NumberUtil.formatDouble2Num(homeAllScore.div(matchNum).toDouble()))


    //统计主队近期在主队的比分  http://odds.500.com/lq/shuju_ajax.php?hoa=1&id=134528&teamid=892&t=1539917880075
    val home_HomeDateString = "http://odds.500.com/lq/shuju_ajax.php?hoa=1&id=${matchId}&teamid=${homeTeamId}"
    var home_HomeDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
    try {
        home_HomeDateDoc = Jsoup.connect(home_HomeDateString)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .timeout(10000).ignoreContentType(true).execute();
    } catch (e: Exception) {
        e.printStackTrace()
        home_HomeDateDoc = Jsoup.connect(home_HomeDateString)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .timeout(10000).ignoreContentType(true).execute();
    }

    val home_HomeMap = JSON.parse(home_HomeDateDoc.body()) as Map<*, *>
    //println(homeMap.get("content"))
    val home_HomeDoc = Jsoup.parse(home_HomeMap.get("content").toString())

    //println(home_HomeDoc.html())
    //近期所有比赛
    val home_HomeNearMatchs = home_HomeDoc.select("div.lq_toolTips")
    var home_HomeAllScore = 0
    val home_HomeNearScoreArray = arrayListOf<Int>()
    home_HomeNearMatchs.forEachIndexed { index, element ->
        //println("${index}======${element.attr("awayscore")}")

        //客队名称
        val homeNear_awayTeam = element.attr("awayteamname")
        //主队名称
        val homeNear_homeTeam = element.attr("hometeamname")

        //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
        //当场在主队得分
        var score = 0
        score = element.attr("homescore").toInt()
        home_HomeAllScore += score
        if (index < nearNum) {
            home_HomeNearScoreArray.add(score)
        }
    }
    resultMap.put("主队近10场【主场作战】平均分", NumberUtil.formatDouble2Num(home_HomeAllScore.div(10).toDouble()))
    resultMap.put("主队近10场【主场作战】得分", home_HomeNearScoreArray)

    //==================================主队近期数据统计END=============================================
    resultMap.put("=============", "=================")
    //==================================客队近期数据统计START=============================================

    val awayLastDateString = "http://odds.500.com/lq/shuju_ajax.php?num=${matchNum}&id=${matchId}&teamid=${awayTeamId}"
    var awayDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
    try {
        awayDateDoc = Jsoup.connect(awayLastDateString)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .timeout(10000).ignoreContentType(true).execute();
    } catch (e: Exception) {
        e.printStackTrace()
        awayDateDoc = Jsoup.connect(awayLastDateString)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .timeout(10000).ignoreContentType(true).execute();
    }
    // println(homeDateDoc.body())

    val awayMap = JSON.parse(awayDateDoc.body()) as Map<*, *>
    //println(awayMap.get("content"))
    val awayDoc = Jsoup.parse(awayMap.get("content").toString())

    println(awayDoc.html())
    //近期所有比赛
    val awayNearMatchs = awayDoc.select("div.lq_toolTips")

    var awayAllScore = 0
    val awayNearScoreArray = arrayListOf<Int>()
    awayNearMatchs.forEachIndexed { index, element ->
        //println("${index}======${element.attr("awayteamname")}")
        //客队名称
        val homeNear_awayTeam = element.attr("awayteamname")
        //主队名称
        val homeNear_homeTeam = element.attr("hometeamname")

        //println("客队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
        //当场得分
        var score = 0
        if (awayTeamName == homeNear_homeTeam) {
            score = element.attr("homescore").toInt()
        }
        if (awayTeamName == homeNear_awayTeam) {
            score = element.attr("awayscore").toInt()
        }
        awayAllScore += score
        if (index < nearNum) {
            awayNearScoreArray.add(score)
        }
    }
    resultMap.put("客队名称", awayTeamName)
    val awayAvgScore = NumberUtil.formatDouble2Num(awayAllScore.div(matchNum).toDouble())
    resultMap.put("客队近【${matchNum}场平均分】", awayAvgScore)
    resultMap.put("客队近【${nearNum}场得分】", awayNearScoreArray)

    //统计主队近期在主队的比分  http://odds.500.com/lq/shuju_ajax.php?hoa=2&id=134528&teamid=892&t=1539917880075
    val away_awayDateString = "http://odds.500.com/lq/shuju_ajax.php?hoa=2&id=${matchId}&teamid=${awayTeamId}"
    var away_awayDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
    try {
        away_awayDateDoc = Jsoup.connect(away_awayDateString)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .timeout(10000).ignoreContentType(true).execute();
    } catch (e: Exception) {
        e.printStackTrace()
        away_awayDateDoc = Jsoup.connect(away_awayDateString)
                .header("Accept", "*/*")
                .header("Accept-Encoding", "gzip, deflate")
                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                .timeout(10000).ignoreContentType(true).execute();
    }

    val away_awayMap = JSON.parse(away_awayDateDoc.body()) as Map<*, *>
    //println(away_awayMap.get("content"))
    val away_awayeDoc = Jsoup.parse(away_awayMap.get("content").toString())

    //println(away_awayeDoc.html())
    //近期所有比赛
    val away_awayNearMatchs = away_awayeDoc.select("div.lq_toolTips")
    var away_awayAllScore = 0
    val awayawayNearScoreArray = arrayListOf<Int>()
    away_awayNearMatchs.forEachIndexed { index, element ->
        //println("${index}======${element.attr("awayscore")}")

        //客队名称
        val homeNear_awayTeam = element.attr("awayteamname")
        //主队名称
        val homeNear_homeTeam = element.attr("hometeamname")

        //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
        //当场在主队得分
        var score = 0
        score = element.attr("homescore").toInt()
        away_awayAllScore += score
        if (index < nearNum) {
            awayawayNearScoreArray.add(score)
        }
    }
    resultMap.put("客队近10场【客场作战】平均分", NumberUtil.formatDouble2Num(away_awayAllScore.div(10).toDouble()))
    resultMap.put("客队近10场【客场作战】得分", awayawayNearScoreArray)

    //==================================客队近期数据统计END============================================

    resultMap.put("=================================", "")
    resultMap.put("双方平均进球总和", homeAvgScore + awayAvgScore)
    resultMap.put("avgScore", homeAvgScore + awayAvgScore)
    resultMap.put("haAvgScore", homeAvgScore + awayAvgScore)
    resultMap.put("home15AvgScore", homeAvgScore )
    resultMap.put("homeHome10AvgScore", NumberUtil.formatDouble2Num(home_HomeAllScore.div(10).toDouble()) )
    resultMap.put("away15AvgScore", awayAvgScore )
    resultMap.put("awayAway10AvgScore", NumberUtil.formatDouble2Num(away_awayAllScore.div(10).toDouble()) )
    for (i in 0..nearNum - 1) {
        if(awayNearScoreArray.size>i&&homeNearScoreArray[i]>i){
            resultMap.put("双方最近进球总和【${i}】", awayNearScoreArray[i] + homeNearScoreArray[i])
        }
    }
    println("=============下载欧赔完成==================")

    println(JSONObject.toJSONString(resultMap))
}

//
//fun main6(args: Array<String>) {
//    var mainUrl = "http://liansai.500.com/lq/472/proc"
//    val mainDoc: Document = Jsoup.connect(mainUrl).get()
//    //println(mainDoc.html())
//    //查询赛季类型
//    val saijiTypeEle: Elements = mainDoc.select("ul.m-tab").select("a")
//
//    //
//    saijiTypeEle.forEach {
//
//        if (it.text() == "新秀赛" || it.text() == "全明星赛") {
//            return@forEach
//        }
//        val curUrl = "http://liansai.500.com" + it.attr("href")
//        var saijiType = it.text()
//        println(it.text() + "===>>" + curUrl)
//        val saijiMainDoc: Document = Jsoup.connect(curUrl).get()
//        //时间划分
//        val timeZoneEle = saijiMainDoc.select("span.t-n-w").select("a")
//
//        timeZoneEle.forEach {
//            var timeUrl = "http://liansai.500.com" + it.attr("href")
//
//            var timeHref = it.attr("href")
//            //println(it.text() + "======>>>" + timeUrl)
//            var arrHref = timeHref.split("/")
//            //2为总赛季（例如2018-2019赛季），4为赛季ID（例如季前赛，常规赛，季后赛），5为比赛日期
//            //println(arrHref)
//            val timeMatchsDoc: Document = Jsoup.connect(timeUrl).get()
//
//            val table = timeMatchsDoc.select("table.tb")
//            val trs = table.select("tr")
//
//            trs.forEachIndexed { index, element ->
//                if (index == 0) {
//                    return@forEachIndexed
//                }
//                println("index:${index}")
//                //println(element.html())
//                val tds = element.select("td")
//
//                val homeTeamUrl = tds[3].select("a").attr("href")
//                val homeTeamId  = homeTeamUrl.substring(homeTeamUrl.indexOf("team/")+5).replace("/","")
//                val homeTeamName = tds[3].text()
//
//                val awayTeamUrl = tds[1].select("a").attr("href")
//                val awayTeamId  = awayTeamUrl.substring(awayTeamUrl.indexOf("team/")+5).replace("/","")
//                val awayTeamName = tds[1].text()
//
//                val fidUrl = (tds[10].select("a")[0]).attr("href")
//                val fid = fidUrl.substring(fidUrl.indexOf("?id=")+4)
//                println("fid：" + fid)
//                println("比赛时间：" + tds[0].text())
//                println("主队${homeTeamId}：" + tds[3].text())
//                println("客队${awayTeamId}：" + tds[1].text())
//                println("赛果：" + tds[2].text())
//                println("大小分盘口：" + tds[8].text())
//                getAvgScore(fid,homeTeamId,homeTeamName,awayTeamId,awayTeamName)
//                exitProcess(1)
//            }
//
//        }
//    }
//}

@Service
class LqComputerServiceImpl(
        private var lqResultService: LqResultService
) : LqComputerService {
    override fun fenxiAllScore(saiji: String) {
        //http://liansai.500.com/lq/472/proc/2593/
        //http://liansai.500.com/lq/366/proc/    366为赛季
        var downloadurl = "http://liansai.500.com/lq/${saiji}/proc"
        val doc: Document = Jsoup.connect(downloadurl).get()


    }

    override fun downloadResult(riqi: String) {
        //https://ews.500.com/score/lq/info?vtype=jclq&expect=2019-04-26
        val matchUrl = "https://ews.500.com/score/lq/info?vtype=jclq&expect=${riqi}"
        var matchDateDoc: Connection.Response
        try {
            matchDateDoc = DownloadUtils.jsoupConnectResponse(matchUrl)
        } catch (e: Exception) {
            e.printStackTrace()
            matchDateDoc = DownloadUtils.jsoupConnectResponse(matchUrl)
        }

        val matchObject = JSON.parseObject(matchDateDoc.body(), ReturnResponse::class.java)
        //println(JSON.toJSONString(matchObject))
        //大小分初盘
        //https://ews.500.com/score/lq/oneodds?fid=143932&cid=3&vtype=zongfen&round=1&matchdate=2019-04-28%2007:30:00
        //println(matchObject.data!!.get("matches"))
        matchObject.data?.also {
            val matchList = JSON.parse(it.get("matches")) as List<Map<*, *>>
            matchList.forEach {
                //println(it)
                var matchDate = it.get("matchdate").toString() + ":00"
                var matchCode = it.get("fid").toString()

                var lqResult = lqResultService.findByMatchCode(matchCode)
                lqResult?.also {
                    return@forEach
                }
                if (!"11".equals(it.get("status").toString())) {
                    return@forEach
                }
                lqResultService.save(LqResult().apply {
                    this.matchCode = matchCode
                    this.homeScore = it.get("homescore").toString()
                    this.homeTeamName = it.get("hometeamname").toString()
                    this.awayScore = it.get("awayscore").toString()
                    this.awayTeamName = it.get("awayteamname").toString()
                    this.matchTeams = this.homeTeamName + " VS " + this.awayTeamName
                    this.allScore = it.get("total")?.toString()
                    this.homeTeamId = it.get("homeid").toString()
                    this.awayTeamId = it.get("awayid").toString()
                    this.matchDate = matchDate
                    this.simpleleague = it.get("simpleleague").toString()

                    var pankouUrl = "https://ews.500.com/score/lq/oneodds?fid=${this.matchCode}&cid=3&vtype=zongfen&round=1&matchdate=${matchDate}"
                    var matchPankouDoc: Connection.Response
                    try {
                        matchPankouDoc = DownloadUtils.jsoupConnectResponse(pankouUrl)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        matchPankouDoc = DownloadUtils.jsoupConnectResponse(pankouUrl)
                    }
                    var scoreObject = JSON.parseObject(matchPankouDoc.body(), ReturnListResponse::class.java)
                    scoreObject.data?.let {
                        if (it.isNotEmpty()) {
                            this.allScoreCp = scoreObject.data?.last()?.get("handi")
                            this.allScoreZp = scoreObject.data?.first()?.get("handi")

                            if (this.allScore?.isNotBlank() ?: false && this.allScoreZp?.isNotBlank() ?: false) {
                                this.fencha = (this.allScoreZp!!.toDouble() - this.allScore!!.toDouble()).absoluteValue
                            }
                        }
                    }

                })
            }
        }

    }

}