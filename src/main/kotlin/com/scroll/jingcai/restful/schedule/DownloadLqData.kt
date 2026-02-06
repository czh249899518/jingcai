//package com.scroll.jingcai.restful.schedule
//
//import com.alibaba.fastjson.JSON
//import com.scroll.jingcai.restful.biz.ComputerService
//import com.scroll.jingcai.restful.biz.OuzhiService
//import com.scroll.jingcai.restful.biz.RangQiuZhiService
//import com.scroll.jingcai.restful.biz.ResultService
//import com.scroll.jingcai.restful.entity.Ouzhi
//import com.scroll.jingcai.restful.entity.RangQiuZhi
//import com.scroll.jingcai.restful.utils.NumberUtil
//import org.apache.commons.logging.LogFactory
//import org.jsoup.Connection
//import org.jsoup.Jsoup
//import org.jsoup.UncheckedIOException
//import org.jsoup.nodes.Document
//import org.jsoup.select.Elements
//import org.springframework.scheduling.annotation.Scheduled
//import org.springframework.stereotype.Component
//import java.text.SimpleDateFormat
//import java.util.*
//import java.util.regex.Pattern
//import kotlin.system.exitProcess
//
////
////fun main(args: Array<String>) {
////    val riqi: String? ="2019-04-10"
////
////    val matchNum = 15
////    val nearNum = 10
////    val resultList = arrayListOf<Map<*, *>>()
////    var downloadurl = "http://live.500.com/lq.php?c=jc"
////    riqi?.let {
////        downloadurl += "?e=${riqi}"
////    }
////    println("=========================启动篮球任务${downloadurl}==========================")
////    val doc: Document = Jsoup.connect(downloadurl).get()
////    val matchs: Elements = doc.select("tr")
////    var idx = 0
////    println(doc.html())
////    exitProcess(1)
////
////
////
////    while (idx < matchs.size) {
////        val resultMap = linkedMapOf<String, Any>()
////        val fid = matchs[idx].attr("data-id")
////        //println(fid)
////        if (fid.isNullOrBlank()) {
////            continue
////        }
////        val tds: Elements = matchs[idx].select("td")
////
//////        tds.forEachIndexed { index, el ->
//////            //println("${index}===${el.html()}")
//////        }
////        //比赛编号
////        val matchIdx = SimpleDateFormat("yyyyMMdd").format(Date()) + tds[0].select("a").text()
////        //比赛时间
////        val matchTime = tds[2].text()
////        //对阵双方
////        val matchTeam = tds[3].select("a")[0].text() + "VS" + tds[3].select("a")[1].text()
////
////        //主队ID
////        var homeTeamId = subTeamId(tds[3].select("a")[1].attr("href"))
////        //主队名称
////        var homeTeamName =getTeamName(tds[3].select("a")[1].attr("title"))
////
////        if(tds[3].select("a").size>2){
////            homeTeamId = subTeamId(tds[3].select("a")[2].attr("href"))
////            homeTeamName =getTeamName(tds[3].select("a")[2].attr("title"))
////        }
////
////        //客队ID
////        val awayTeamId = subTeamId(tds[3].select("a")[0].attr("href"))
////        //客队名称
////        val awayTeamName = getTeamName( tds[3].select("a")[0].attr("title"))
////        //分析URL
////        val fenxiUrl = tds[7].select("a")[0].attr("href")
////
////        println("主队：${homeTeamName}----客队：${awayTeamName}")
////        //获取赛事ID http://odds.500.com/lq/shuju.php?id=134528&r=1
////        //println(fenxiUrl)
////        var matchId = fenxiUrl.substring(fenxiUrl.indexOf("id=") + 3)
////        matchId = matchId.substring(0, matchId.length - 4)
////
//////        var shujuDoc: Document // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//////
//////        try {
//////            shujuDoc = Jsoup.connect(fenxiUrl).timeout(10 * 1000).get()
//////        } catch (e: Exception) {
//////            e.printStackTrace()
//////            shujuDoc = Jsoup.connect(fenxiUrl).timeout(10 * 1000).get()
//////        }
////
////        //获取近期比赛数据：http://odds.500.com/lq/shuju_ajax.php?num=10&id=134528&teamid=892&t=1539852223975
////
////        //==================================主队近期数据统计=============================================
////        val homeLastDateString = "http://odds.500.com/lq/shuju_ajax.php?num=${matchNum}&id=${matchId}&teamid=${homeTeamId}"
////        var homeDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
////        try {
////            homeDateDoc = Jsoup.connect(homeLastDateString)
////                    .header("Accept", "*/*")
////                    .header("Accept-Encoding", "gzip, deflate")
////                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
////                    .header("Content-Type", "application/json;charset=UTF-8")
////                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
////                    .timeout(10000).ignoreContentType(true).execute();
////        } catch (e: Exception) {
////            e.printStackTrace()
////            homeDateDoc = Jsoup.connect(homeLastDateString)
////                    .header("Accept", "*/*")
////                    .header("Accept-Encoding", "gzip, deflate")
////                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
////                    .header("Content-Type", "application/json;charset=UTF-8")
////                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
////                    .timeout(10000).ignoreContentType(true).execute();
////        }
////        // println(homeDateDoc.body())
////
////        val homeMap = JSON.parse(homeDateDoc.body()) as Map<*, *>
////        //println(homeMap.get("content"))
////        val homeDoc = Jsoup.parse(homeMap.get("content").toString())
////
////        //println(homeDoc.html())
////        //近期所有比赛
////        val homeNearMatchs = homeDoc.select("div.lq_toolTips")
////        //println(homeTeamName)
////        var homeAllScore = 0
////        val homeNearScoreArray= arrayListOf<Int>()
////        homeNearMatchs.forEachIndexed { index, element ->
////            //println("${index}======${element.attr("awayscore")}")
////
////            //客队名称
////            val homeNear_awayTeam = element.attr("awayteamname")
////            //主队名称
////            val homeNear_homeTeam = element.attr("hometeamname")
////
////            println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
////            //当场得分
////            var score = 0
////            if (homeTeamName == homeNear_homeTeam) {
////                score = element.attr("homescore").toInt()
////            }
////            if (homeTeamName == homeNear_awayTeam) {
////                score = element.attr("awayscore").toInt()
////            }
////            homeAllScore += score
////
////            if(index<nearNum){
////                homeNearScoreArray.add(score)
////            }
////        }
////
////        val homeAvgScore = NumberUtil.formatDouble2Num(homeAllScore.div(matchNum).toDouble())
////        resultMap.put("主队名称", homeTeamName)
////        resultMap.put("主队近【${matchNum}场平均分】", NumberUtil.formatDouble2Num(homeAllScore.div(matchNum).toDouble()))
////        resultMap.put("主队近【${nearNum}场得分】", homeNearScoreArray)
////
////
////        //统计主队近期在主队的比分  http://odds.500.com/lq/shuju_ajax.php?hoa=1&id=134528&teamid=892&t=1539917880075
////        val home_HomeDateString = "http://odds.500.com/lq/shuju_ajax.php?hoa=1&id=${matchId}&teamid=${homeTeamId}"
////        var home_HomeDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
////        try {
////            home_HomeDateDoc = Jsoup.connect(home_HomeDateString)
////                    .header("Accept", "*/*")
////                    .header("Accept-Encoding", "gzip, deflate")
////                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
////                    .header("Content-Type", "application/json;charset=UTF-8")
////                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
////                    .timeout(10000).ignoreContentType(true).execute();
////        } catch (e: Exception) {
////            e.printStackTrace()
////            home_HomeDateDoc = Jsoup.connect(home_HomeDateString)
////                    .header("Accept", "*/*")
////                    .header("Accept-Encoding", "gzip, deflate")
////                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
////                    .header("Content-Type", "application/json;charset=UTF-8")
////                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
////                    .timeout(10000).ignoreContentType(true).execute();
////        }
////
////        val home_HomeMap = JSON.parse(home_HomeDateDoc.body()) as Map<*, *>
////        //println(homeMap.get("content"))
////        val home_HomeDoc = Jsoup.parse(home_HomeMap.get("content").toString())
////
////        //println(home_HomeDoc.html())
////        //近期所有比赛
////        val home_HomeNearMatchs = home_HomeDoc.select("div.lq_toolTips")
////        var home_HomeAllScore = 0
////        val home_HomeNearScoreArray= arrayListOf<Int>()
////        home_HomeNearMatchs.forEachIndexed { index, element ->
////            //println("${index}======${element.attr("awayscore")}")
////
////            //客队名称
////            val homeNear_awayTeam = element.attr("awayteamname")
////            //主队名称
////            val homeNear_homeTeam = element.attr("hometeamname")
////
////            println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
////            //当场在主队得分
////            var score = 0
////            score =element.attr("homescore").toInt()
////            home_HomeAllScore +=  score
////            if(index<nearNum){
////                home_HomeNearScoreArray.add(score)
////            }
////        }
////        resultMap.put("主队近10场【主场作战】平均分", NumberUtil.formatDouble2Num(home_HomeAllScore.div(10).toDouble()))
////        resultMap.put("主队近10场【主场作战】得分", home_HomeNearScoreArray)
////
////        //==================================主队近期数据统计END=============================================
////        resultMap.put("=============", "=================")
////        //==================================客队近期数据统计START=============================================
////
////        val awayLastDateString = "http://odds.500.com/lq/shuju_ajax.php?num=${matchNum}&id=${matchId}&teamid=${awayTeamId}"
////        var awayDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
////        try {
////            awayDateDoc = Jsoup.connect(awayLastDateString)
////                    .header("Accept", "*/*")
////                    .header("Accept-Encoding", "gzip, deflate")
////                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
////                    .header("Content-Type", "application/json;charset=UTF-8")
////                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
////                    .timeout(10000).ignoreContentType(true).execute();
////        } catch (e: Exception) {
////            e.printStackTrace()
////            awayDateDoc = Jsoup.connect(awayLastDateString)
////                    .header("Accept", "*/*")
////                    .header("Accept-Encoding", "gzip, deflate")
////                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
////                    .header("Content-Type", "application/json;charset=UTF-8")
////                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
////                    .timeout(10000).ignoreContentType(true).execute();
////        }
////        // println(homeDateDoc.body())
////
////        val awayMap = JSON.parse(awayDateDoc.body()) as Map<*, *>
////        //println(awayMap.get("content"))
////        val awayDoc = Jsoup.parse(awayMap.get("content").toString())
////
////        //println(homeDoc.html())
////        //近期所有比赛
////        val awayNearMatchs = awayDoc.select("div.lq_toolTips")
////
////        var awayAllScore = 0
////        val awayNearScoreArray= arrayListOf<Int>()
////        awayNearMatchs.forEachIndexed { index, element ->
////            //println("${index}======${element.attr("awayteamname")}")
////            //客队名称
////            val homeNear_awayTeam = element.attr("awayteamname")
////            //主队名称
////            val homeNear_homeTeam = element.attr("hometeamname")
////
////            println("客队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
////            //当场得分
////            var score = 0
////            if (awayTeamName == homeNear_homeTeam) {
////                score = element.attr("homescore").toInt()
////            }
////            if (awayTeamName == homeNear_awayTeam) {
////                score = element.attr("awayscore").toInt()
////            }
////            awayAllScore += score
////            if(index<nearNum){
////                awayNearScoreArray.add(score)
////            }
////        }
////        resultMap.put("客队名称", awayTeamName)
////        val awayAvgScore = NumberUtil.formatDouble2Num(awayAllScore.div(matchNum).toDouble())
////        resultMap.put("客队近【${matchNum}场平均分】", awayAvgScore)
////        resultMap.put("客队近【${nearNum}场得分】", awayNearScoreArray)
////
////        //统计主队近期在主队的比分  http://odds.500.com/lq/shuju_ajax.php?hoa=2&id=134528&teamid=892&t=1539917880075
////        val away_awayDateString = "http://odds.500.com/lq/shuju_ajax.php?hoa=2&id=${matchId}&teamid=${awayTeamId}"
////        var away_awayDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
////        try {
////            away_awayDateDoc = Jsoup.connect(away_awayDateString)
////                    .header("Accept", "*/*")
////                    .header("Accept-Encoding", "gzip, deflate")
////                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
////                    .header("Content-Type", "application/json;charset=UTF-8")
////                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
////                    .timeout(10000).ignoreContentType(true).execute();
////        } catch (e: Exception) {
////            e.printStackTrace()
////            away_awayDateDoc = Jsoup.connect(away_awayDateString)
////                    .header("Accept", "*/*")
////                    .header("Accept-Encoding", "gzip, deflate")
////                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
////                    .header("Content-Type", "application/json;charset=UTF-8")
////                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
////                    .timeout(10000).ignoreContentType(true).execute();
////        }
////
////        val away_awayMap = JSON.parse(away_awayDateDoc.body()) as Map<*, *>
////        //println(away_awayMap.get("content"))
////        val away_awayeDoc = Jsoup.parse(away_awayMap.get("content").toString())
////
////        //println(away_awayeDoc.html())
////        //近期所有比赛
////        val away_awayNearMatchs = away_awayeDoc.select("div.lq_toolTips")
////        var away_awayAllScore = 0
////        val awayawayNearScoreArray= arrayListOf<Int>()
////        away_awayNearMatchs.forEachIndexed { index, element ->
////            //println("${index}======${element.attr("awayscore")}")
////
////            //客队名称
////            val homeNear_awayTeam = element.attr("awayteamname")
////            //主队名称
////            val homeNear_homeTeam = element.attr("hometeamname")
////
////            println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
////            //当场在主队得分
////            var score = 0
////            score =element.attr("homescore").toInt()
////            away_awayAllScore +=  score
////            if(index<nearNum){
////                awayawayNearScoreArray.add(score)
////            }
////        }
////        resultMap.put("客队近10场【客场作战】平均分", NumberUtil.formatDouble2Num(away_awayAllScore.div(10).toDouble()))
////        resultMap.put("客队近10场【客场作战】得分", awayawayNearScoreArray)
////
////        //==================================客队近期数据统计END============================================
////
////        resultMap.put("=================================", "")
////        resultMap.put("双方平均进球总和", homeAvgScore + awayAvgScore)
////        for ( i in 0..nearNum-1){
////            resultMap.put("双方最近进球总和【${i}】",awayNearScoreArray[i]+homeNearScoreArray[i])
////        }
////
////        idx += 1
////        resultList.add(resultMap)
////        //break
////    }
////
////    println(JSON.toJSONString(resultList))
////
////    println("=============下载欧赔完成==================")
////}
//
///**
// * 篮球数据下载
// */
//
//fun main3(args: Array<String>) {
//    val riqi: String? ="2019-05-07"
//
//    val matchNum = 15
//    val nearNum = 10
//    val resultList = arrayListOf<Map<*, *>>()
//    var downloadurl = "http://trade.500.com/jclq/index.php"
//    riqi?.let {
//        downloadurl += "?date=${riqi}"
//    }
//    println("=========================启动篮球任务${downloadurl}==========================")
//    val doc: Document = Jsoup.connect(downloadurl).get()
//    val matchs: Elements = doc.select("tr.bet-tb-tr")
//    var idx = 0
//    //println(matchs.size)
//    while (idx < matchs.size) {
//        val resultMap = linkedMapOf<String, Any>()
//        val fid = matchs[idx].attr("data-id")
//        //println(fid)
//        if (fid.isNullOrBlank()) {
//            continue
//        }
//        val tds: Elements = matchs[idx].select("td")
//
////        tds.forEachIndexed { index, el ->
////            //println("${index}===${el.html()}")
////        }
//        //比赛编号
//        val matchIdx = SimpleDateFormat("yyyyMMdd").format(Date()) + tds[0].select("a").text()
//        //比赛时间
//        val matchTime = tds[2].text()
//        //对阵双方
//        val matchTeam = tds[3].select("a")[0].text() + "VS" + tds[3].select("a")[1].text()
//
//        //主队ID
//        var homeTeamId = subTeamId(tds[3].select("a")[1].attr("href"))
//        //主队名称
//        var homeTeamName =getTeamName(tds[3].select("a")[1].attr("title"))
//
//        if(tds[3].select("a").size>2){
//            homeTeamId = subTeamId(tds[3].select("a")[2].attr("href"))
//            homeTeamName =getTeamName(tds[3].select("a")[2].attr("title"))
//        }
//
//        //客队ID
//        val awayTeamId = subTeamId(tds[3].select("a")[0].attr("href"))
//        //客队名称
//        val awayTeamName = getTeamName( tds[3].select("a")[0].attr("title"))
//        //分析URL
//        val fenxiUrl = tds[7].select("a")[0].attr("href")
//
//        println("主队：${homeTeamName}----客队：${awayTeamName}")
//        //获取赛事ID http://odds.500.com/lq/shuju.php?id=134528&r=1
//        //println(fenxiUrl)
//        var matchId = fenxiUrl.substring(fenxiUrl.indexOf("id=") + 3)
//        matchId = matchId.substring(0, matchId.length - 4)
//
////        var shujuDoc: Document // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
////
////        try {
////            shujuDoc = Jsoup.connect(fenxiUrl).timeout(10 * 1000).get()
////        } catch (e: Exception) {
////            e.printStackTrace()
////            shujuDoc = Jsoup.connect(fenxiUrl).timeout(10 * 1000).get()
////        }
//
//        //获取近期比赛数据：http://odds.500.com/lq/shuju_ajax.php?num=10&id=134528&teamid=892&t=1539852223975
//
//        //==================================主队近期数据统计=============================================
//        val homeLastDateString = "http://odds.500.com/lq/shuju_ajax.php?num=${matchNum}&id=${matchId}&teamid=${homeTeamId}"
//        var homeDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//        try {
//            homeDateDoc = Jsoup.connect(homeLastDateString)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/json;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute();
//        } catch (e: Exception) {
//            e.printStackTrace()
//            homeDateDoc = Jsoup.connect(homeLastDateString)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/json;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute();
//        }
//        // println(homeDateDoc.body())
//
//        val homeMap = JSON.parse(homeDateDoc.body()) as Map<*, *>
//        //println(homeMap.get("content"))
//        val homeDoc = Jsoup.parse(homeMap.get("content").toString())
//
//        //println(homeDoc.html())
//        //近期所有比赛
//        val homeNearMatchs = homeDoc.select("div.lq_toolTips")
//        //println(homeTeamName)
//        var homeAllScore = 0
//        val homeNearScoreArray= arrayListOf<Int>()
//        homeNearMatchs.forEachIndexed { index, element ->
//            //println("${index}======${element.attr("awayscore")}")
//
//            //客队名称
//            val homeNear_awayTeam = element.attr("awayteamname")
//            //主队名称
//            val homeNear_homeTeam = element.attr("hometeamname")
//
//            //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
//            //当场得分
//            var score = 0
//            if (homeTeamName == homeNear_homeTeam) {
//                score = element.attr("homescore").toInt()
//            }
//            if (homeTeamName == homeNear_awayTeam) {
//                score = element.attr("awayscore").toInt()
//            }
//            homeAllScore += score
//
//            if(index<nearNum){
//                homeNearScoreArray.add(score)
//            }
//        }
//
//        val homeAvgScore = NumberUtil.formatDouble2Num(homeAllScore.div(matchNum).toDouble())
//        resultMap.put("主队名称", homeTeamName)
//        resultMap.put("主队近【${nearNum}场得分】", homeNearScoreArray)
//        resultMap.put("主队近【${matchNum}场平均分】", NumberUtil.formatDouble2Num(homeAllScore.div(matchNum).toDouble()))
//
//
//
//        //统计主队近期在主队的比分  http://odds.500.com/lq/shuju_ajax.php?hoa=1&id=134528&teamid=892&t=1539917880075
//        val home_HomeDateString = "http://odds.500.com/lq/shuju_ajax.php?hoa=1&id=${matchId}&teamid=${homeTeamId}"
//        var home_HomeDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//        try {
//            home_HomeDateDoc = Jsoup.connect(home_HomeDateString)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/json;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute();
//        } catch (e: Exception) {
//            e.printStackTrace()
//            home_HomeDateDoc = Jsoup.connect(home_HomeDateString)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/json;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute();
//        }
//
//        val home_HomeMap = JSON.parse(home_HomeDateDoc.body()) as Map<*, *>
//        //println(homeMap.get("content"))
//        val home_HomeDoc = Jsoup.parse(home_HomeMap.get("content").toString())
//
//        //println(home_HomeDoc.html())
//        //近期所有比赛
//        val home_HomeNearMatchs = home_HomeDoc.select("div.lq_toolTips")
//        var home_HomeAllScore = 0
//        val home_HomeNearScoreArray= arrayListOf<Int>()
//        home_HomeNearMatchs.forEachIndexed { index, element ->
//            //println("${index}======${element.attr("awayscore")}")
//
//            //客队名称
//            val homeNear_awayTeam = element.attr("awayteamname")
//            //主队名称
//            val homeNear_homeTeam = element.attr("hometeamname")
//
//            //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
//            //当场在主队得分
//            var score = 0
//            score =element.attr("homescore").toInt()
//            home_HomeAllScore +=  score
//            if(index<nearNum){
//                home_HomeNearScoreArray.add(score)
//            }
//        }
//        resultMap.put("主队近10场【主场作战】平均分", NumberUtil.formatDouble2Num(home_HomeAllScore.div(10).toDouble()))
//        resultMap.put("主队近10场【主场作战】得分", home_HomeNearScoreArray)
//
//        //==================================主队近期数据统计END=============================================
//        resultMap.put("=============", "=================")
//        //==================================客队近期数据统计START=============================================
//
//        val awayLastDateString = "http://odds.500.com/lq/shuju_ajax.php?num=${matchNum}&id=${matchId}&teamid=${awayTeamId}"
//        var awayDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//        try {
//            awayDateDoc = Jsoup.connect(awayLastDateString)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/json;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute();
//        } catch (e: Exception) {
//            e.printStackTrace()
//            awayDateDoc = Jsoup.connect(awayLastDateString)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/json;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute();
//        }
//        // println(homeDateDoc.body())
//
//        val awayMap = JSON.parse(awayDateDoc.body()) as Map<*, *>
//        //println(awayMap.get("content"))
//        val awayDoc = Jsoup.parse(awayMap.get("content").toString())
//
//        //println(homeDoc.html())
//        //近期所有比赛
//        val awayNearMatchs = awayDoc.select("div.lq_toolTips")
//
//        var awayAllScore = 0
//        val awayNearScoreArray= arrayListOf<Int>()
//        awayNearMatchs.forEachIndexed { index, element ->
//            //println("${index}======${element.attr("awayteamname")}")
//            //客队名称
//            val homeNear_awayTeam = element.attr("awayteamname")
//            //主队名称
//            val homeNear_homeTeam = element.attr("hometeamname")
//
//            //println("客队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
//            //当场得分
//            var score = 0
//            if (awayTeamName == homeNear_homeTeam) {
//                score = element.attr("homescore").toInt()
//            }
//            if (awayTeamName == homeNear_awayTeam) {
//                score = element.attr("awayscore").toInt()
//            }
//            awayAllScore += score
//            if(index<nearNum){
//                awayNearScoreArray.add(score)
//            }
//        }
//        resultMap.put("客队名称", awayTeamName)
//        val awayAvgScore = NumberUtil.formatDouble2Num(awayAllScore.div(matchNum).toDouble())
//        resultMap.put("客队近【${matchNum}场平均分】", awayAvgScore)
//        resultMap.put("客队近【${nearNum}场得分】", awayNearScoreArray)
//
//        //统计主队近期在主队的比分  http://odds.500.com/lq/shuju_ajax.php?hoa=2&id=134528&teamid=892&t=1539917880075
//        val away_awayDateString = "http://odds.500.com/lq/shuju_ajax.php?hoa=2&id=${matchId}&teamid=${awayTeamId}"
//        var away_awayDateDoc: Connection.Response  // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//        try {
//            away_awayDateDoc = Jsoup.connect(away_awayDateString)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/json;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute();
//        } catch (e: Exception) {
//            e.printStackTrace()
//            away_awayDateDoc = Jsoup.connect(away_awayDateString)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/json;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute();
//        }
//
//        val away_awayMap = JSON.parse(away_awayDateDoc.body()) as Map<*, *>
//        //println(away_awayMap.get("content"))
//        val away_awayeDoc = Jsoup.parse(away_awayMap.get("content").toString())
//
//        //println(away_awayeDoc.html())
//        //近期所有比赛
//        val away_awayNearMatchs = away_awayeDoc.select("div.lq_toolTips")
//        var away_awayAllScore = 0
//        val awayawayNearScoreArray= arrayListOf<Int>()
//        away_awayNearMatchs.forEachIndexed { index, element ->
//            //println("${index}======${element.attr("awayscore")}")
//
//            //客队名称
//            val homeNear_awayTeam = element.attr("awayteamname")
//            //主队名称
//            val homeNear_homeTeam = element.attr("hometeamname")
//
//            //println("主队近期比赛：-----主队：${homeNear_awayTeam}----客队：${homeNear_homeTeam}")
//            //当场在主队得分
//            var score = 0
//            score =element.attr("homescore").toInt()
//            away_awayAllScore +=  score
//            if(index<nearNum){
//                awayawayNearScoreArray.add(score)
//            }
//        }
//        resultMap.put("客队近10场【客场作战】平均分", NumberUtil.formatDouble2Num(away_awayAllScore.div(10).toDouble()))
//        resultMap.put("客队近10场【客场作战】得分", awayawayNearScoreArray)
//
//        //==================================客队近期数据统计END============================================
//
//        resultMap.put("=================================", "")
//        resultMap.put("双方平均进球总和", homeAvgScore + awayAvgScore)
//        for ( i in 0..nearNum-1){
//            resultMap.put("双方最近进球总和【${i}】",awayNearScoreArray[i]+homeNearScoreArray[i])
//        }
//
//        idx += 1
//        resultList.add(resultMap)
//        //break
//    }
//
//    println(JSON.toJSONString(resultList))
//
//    println("=============下载欧赔完成==================")
//}
//
//fun subTeamId(teamId: String): String {
//    var homeTeamId = teamId.substring(teamId.indexOf("team/") + 5)
//    homeTeamId = homeTeamId.substring(0, homeTeamId.length - 1)
//    return homeTeamId
//}
//
//
////fun main(args: Array<String>) {
////
////    var pageDoc = jsoupConnect("http://odds.500.com/fenxi1/ouzhi.php?id=767619&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1")
//////            try {
//////                pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1").timeout(10 * 1000).get()
//////            } catch (e: Exception) {
//////                e.printStackTrace()
//////                pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1").timeout(10 * 1000).get()
//////            }
////
////    var pageRates: Elements = pageDoc.select(".quancheng")
////    var nums: Elements = pageDoc.select("td")
////    var trs: Elements = pageDoc.select("a[href]")
////    val value = trs[0].attr("href")?.let {
////        it.substring(it.indexOf("cid=") + 4)
////    }
////    println(value)
////    //println(trs.size)
////
////
////}
//
//
//fun getTeamName(teamName: String): String {
//    val map = mapOf<String, String>(
//            "达鲁萨发卡" to "达鲁萨法卡",
//            "伊斯坦布尔埃菲斯" to "艾菲斯皮尔森",
//            "莫斯科希姆基" to "其姆奇",
//            "巴斯克尼亚" to "沙萨基",
//            "米兰" to "米兰阿玛尼",
//            "布鲁克林篮网" to "布鲁克林篮网队",
//            "印第安那步行者" to "印第安纳步行者",
//            "休斯敦火箭" to "休斯顿火箭",
//            "克利夫兰骑士" to "克里夫兰骑士",
//            "波德戈里察未来" to "布杜克诺斯特"
//    )
//
//    if (map.get(teamName) != null) {
//        return map.get(teamName).toString()
//    }
//
//    return teamName
//}
//
//
//@Component
//class LqScheduledTasks(val resultService: ResultService, val ouzhiService: OuzhiService, val rangQiuZhiService: RangQiuZhiService, val computerService: ComputerService) {
//
//    val log = LogFactory.getLog(LqScheduledTasks::class.java)!!
//
//    private val dateFormat = SimpleDateFormat("HH:mm:ss")
//
//
//    //@Scheduled(fixedRate = (60 * 1000 * 120).toLong(),initialDelay=1000)
//    fun downloadOuzhi(riqi: String? = null) {
//        var downloadurl = "http://trade.500.com/jclq/index.php"
//        riqi?.let {
//            downloadurl += "?date=${riqi}"
//        }
//        println("=========================启动篮球任务${downloadurl}==========================")
//        val doc: Document = Jsoup.connect(downloadurl).get()
//        println(doc.toString())
//        val matchs: Elements = doc.select("tr.bet-tb-tr")
//        var idx = 0
//        val objList = ArrayList<Ouzhi>()
//        while (idx < matchs.size) {
//            val fid = matchs[idx].attr("data-id")
//            println(fid)
//            if (fid.isNullOrBlank()) {
//                continue
//            }
//            val tds: Elements = matchs[idx].select("td")
//            val matchIdx = SimpleDateFormat("yyyyMMdd").format(Date()) + tds[0].select("label").text()
//            println("===下载中-${matchIdx}===")
//            val matchType = tds[1].select("a").text()
//            val matchTime = tds[3].text()
//            val matchTeam = tds[4].select("a").text() + "VS" + tds[6].select("a").text()
//            val matchScore = tds[5].select("span").text()
//            if (matchScore.isNotBlank() && riqi == null) {
//                idx += 2
//                continue
//            }
//            println("===继续下载中-${matchIdx}===")
//            //获取首页30条
//            var ouzhiDoc: Document // Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10*1000).get()
//
//            try {
//                ouzhiDoc = Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10 * 1000).get()
//            } catch (e: Exception) {
//                e.printStackTrace()
//                ouzhiDoc = Jsoup.connect("http://odds.500.com/fenxi/ouzhi-$fid.shtml").timeout(10 * 1000).get()
//            }
//
//
//            val rates: Elements = ouzhiDoc.select("#datatb [ttl=zy]")
//            var maxSeq = ouzhiService.getMaxRateSeq(fid.toInt())
//            maxSeq = if (maxSeq == null) 0 else maxSeq
//            if (maxSeq == 0) {
//                //获取一次初始凯利值
//                rates.forEach {
//                    var data = Ouzhi()
//                    data.matchCode = fid.toInt()
//                    data.matchIdx = matchIdx
//                    data.matchType = matchType
//                    data.matchTime = matchTime
//                    data.matchTeam = matchTeam
//                    val tds: Elements = it.select("td")
//                    data.company = tds[1].attr("title")
//                    data.oddsWin = tds[3].text().toDouble()
//                    data.oddsDraw = tds[4].text().toDouble()
//                    data.oddsLose = tds[5].text().toDouble()
//
//                    data.probWin = tds[10].text()
//                    data.probDraw = tds[11].text()
//                    data.probLose = tds[12].text()
//
//                    data.returnRates = tds[17].text()
//
//                    data.klWin = tds[20].text().toDouble()
//                    data.klDraw = tds[21].text().toDouble()
//                    data.klLose = tds[22].text().toDouble()
//                    objList.add(data)
//                }
//            }
//            rates.forEach {
//                var data = Ouzhi()
//                data.matchCode = fid.toInt()
//                data.matchIdx = matchIdx
//                data.matchType = matchType
//                data.matchTime = matchTime
//                data.matchTeam = matchTeam
//                val tds: Elements = it.select("td")
//                data.company = tds[1].attr("title")
//                data.rateSeq = maxSeq!!.plus(1)
//                data.oddsWin = tds[6].text().toDouble()
//                data.oddsDraw = tds[7].text().toDouble()
//                data.oddsLose = tds[8].text().toDouble()
//
//                data.probWin = tds[13].text()
//                data.probDraw = tds[14].text()
//                data.probLose = tds[15].text()
//
//                data.returnRates = tds[18].text()
//
//                data.klWin = tds[23].text().toDouble()
//                data.klDraw = tds[24].text().toDouble()
//                data.klLose = tds[25].text().toDouble()
//                objList.add(data)
//            }
//            //翻页查询
//            var pageDoc: Document //= Jsoup.connect("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1").timeout(10*1000).get()
//            try {
//                pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1").timeout(10 * 1000).get()
//            } catch (e: Exception) {
//                e.printStackTrace()
//                pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1").timeout(10 * 1000).get()
//            }
//
//            var pageRates: Elements = pageDoc.select(".quancheng")
//            var nums: Elements = pageDoc.select("td")
//            var seq = 60
//            while (pageRates.size > 0) {
//                if (maxSeq == 0) {
//                    for ((index, value) in pageRates.withIndex()) {
//                        var data = Ouzhi()
//                        data.matchCode = fid.toInt()
//                        data.matchIdx = matchIdx
//                        data.matchType = matchType
//                        data.matchTime = matchTime
//                        data.matchTeam = matchTeam
//                        data.company = value.text()
//                        data.oddsWin = nums[index * 20 + 0].text().toDouble()
//                        data.oddsDraw = nums[index * 20 + 1].text().toDouble()
//                        data.oddsLose = nums[index * 20 + 2].text().toDouble()
//
//                        data.probWin = nums[index * 20 + 6].text()
//                        data.probDraw = nums[index * 20 + 7].text()
//                        data.probLose = nums[index * 20 + 8].text()
//
//                        data.returnRates = nums[index * 20 + 12].text()
//
//                        data.klWin = nums[index * 20 + 14].text().toDouble()
//                        data.klDraw = nums[index * 20 + 15].text().toDouble()
//                        data.klLose = nums[index * 20 + 16].text().toDouble()
//                        objList.add(data)
//                    }
//                }
//                for ((index, value) in pageRates.withIndex()) {
//                    var data = Ouzhi()
//                    data.matchCode = fid.toInt()
//                    data.matchIdx = matchIdx
//                    data.matchType = matchType
//                    data.matchTime = matchTime
//                    data.matchTeam = matchTeam
//                    data.company = value.text()
//                    data.rateSeq = maxSeq!!.plus(1)
//                    data.oddsWin = nums[index * 20 + 3].text().toDouble()
//                    data.oddsDraw = nums[index * 20 + 4].text().toDouble()
//                    data.oddsLose = nums[index * 20 + 5].text().toDouble()
//
//                    data.probWin = nums[index * 20 + 9].text()
//                    data.probDraw = nums[index * 20 + 10].text()
//                    data.probLose = nums[index * 20 + 11].text()
//
//                    data.returnRates = nums[index * 20 + 13].text()
//
//                    data.klWin = nums[index * 20 + 17].text().toDouble()
//                    data.klDraw = nums[index * 20 + 18].text().toDouble()
//                    data.klLose = nums[index * 20 + 19].text().toDouble()
//                    objList.add(data)
//                }
//                try {
//                    pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1").timeout(10 * 1000).get()
//                    //println("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1")
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1").timeout(10 * 1000).get()
//                    //println("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1")
//                }
//                pageRates = pageDoc.select(".quancheng")
//                nums = pageDoc.select("td")
//                seq += 30
//            }
//            idx += 2
//        }
//        ouzhiService.save(objList)
//        println("=============下载欧赔完成==================")
//    }
//
//    /**
//     * 下载让球指数
//     */
//    //@Scheduled(cron="0 36 16 * * ? ")
//    //每120分钟执行一次
//    //@Scheduled(fixedRate = (60 * 1000 * 120).toLong(),initialDelay=1000)
//    fun downloadRangQiu(riqi: String? = null) {
//        var downloadurl = "http://odds.500.com/"
//        riqi?.let {
//            downloadurl += "index_jczq_${riqi}.shtml"
//        }
//        println("=========================启动让球定时任务${downloadurl}==========================")
//        val doc: Document = Jsoup.connect(downloadurl).get()
//        val matchs: Elements = doc.select("#main-tbody tr")
//        var idx = 0
//        val objList = ArrayList<RangQiuZhi>()
//        while (idx < matchs.size) {
//            val fid = matchs[idx].attr("data-fid")
//            val tds: Elements = matchs[idx].select("td")
//            val matchIdx = tds[0].select("label").text()
//            val matchType = tds[1].select("a").text()
//            val matchTime = tds[3].text()
//            val matchTeam = tds[4].select("a").text() + "VS" + tds[6].select("a").text()
//            println("===下载让球中-${matchIdx}===")
//            val matchScore = tds[5].select("span").text()
//            if (matchScore.isNotBlank() && riqi == null) {
//                idx += 2
//                continue
//            }
//            //获取首页30条
//            var ouzhiDoc: Document //= Jsoup.connect("http://odds.500.com/fenxi/rangqiu-$fid.shtml").timeout(10*1000).get()
//
//            try {
//                ouzhiDoc = Jsoup.connect("http://odds.500.com/fenxi/rangqiu-$fid.shtml").timeout(10 * 1000).get()
//            } catch (e: Exception) {
//                println("=====================$fid===出现异常，271行=================")
//                e.printStackTrace()
//                ouzhiDoc = Jsoup.connect("http://odds.500.com/fenxi/rangqiu-$fid.shtml").timeout(10 * 1000).get()
//            }
//
//
//            val rates: Elements = ouzhiDoc.select("#datatb [ttl=zy]")
//            var maxSeq = rangQiuZhiService.getMaxRateSeq(fid.toInt())
//            maxSeq = if (maxSeq == null) 0 else maxSeq
//            if (maxSeq == 0) {
//                rates.forEach {
//                    var data = RangQiuZhi()
//                    data.matchCode = fid.toInt()
//                    data.matchIdx = matchIdx
//                    data.matchType = matchType
//                    data.matchTime = matchTime
//                    data.matchTeam = matchTeam
//                    val tds: Elements = it.select("td")
//                    data.company = tds[1].attr("title")
//                    data.rangNum = tds[2].text().toDouble()
//
//                    data.oddsWin = tds[4].text().toDouble()
//                    data.oddsDraw = tds[5].text().toDouble()
//                    data.oddsLose = tds[6].text().toDouble()
//
//                    data.probWin = tds[11].text()
//                    data.probDraw = tds[12].text()
//                    data.probLose = tds[13].text()
//
//                    data.returnRates = tds[18].text()
//
//                    data.klWin = tds[21].text().toDouble()
//                    data.klDraw = tds[22].text().toDouble()
//                    data.klLose = tds[23].text().toDouble()
//                    objList.add(data)
//                }
//            }
//            rates.forEach {
//                var data = RangQiuZhi()
//                data.matchCode = fid.toInt()
//                data.matchIdx = matchIdx
//                data.matchType = matchType
//                data.matchTime = matchTime
//                data.matchTeam = matchTeam
//                val tds: Elements = it.select("td")
//                data.company = tds[1].attr("title")
//                data.rateSeq = maxSeq!!.plus(1)
//                data.rangNum = tds[2].text().toDouble()
//
//                data.oddsWin = tds[7].text().toDouble()
//                data.oddsDraw = tds[8].text().toDouble()
//                data.oddsLose = tds[9].text().toDouble()
//
//                data.probWin = tds[14].text()
//                data.probDraw = tds[15].text()
//                data.probLose = tds[16].text()
//
//                data.returnRates = tds[19].text()
//
//                data.klWin = tds[24].text().toDouble()
//                data.klDraw = tds[25].text().toDouble()
//                data.klLose = tds[26].text().toDouble()
//                objList.add(data)
//            }
//            //翻页查询
//            var pageDoc: Document //= Jsoup.connect("http://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1&lot=all").timeout(10*1000).get()
//            try {
//                pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1&lot=all").timeout(10 * 1000).get()
//            } catch (e: Exception) {
//                e.printStackTrace()
//                pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1&lot=all").timeout(10 * 1000).get()
//            }
//
//            var pageRates: Elements = pageDoc.select(".quancheng")
//            var nums: Elements = pageDoc.select("td")
//            var seq = 60
//            while (pageRates.size > 0) {
//                val p = Pattern.compile("</p> (\\-|\\+)?\\d+(\\.\\d+)?")
//                val m = p.matcher(pageDoc.toString())
//                val list = ArrayList<String>()
//                while (m.find()) {
//                    val fid = m.group(0)
//                    list.add(fid.substring(5, fid.length))
//                }
//                if (maxSeq == 0) {
//                    for ((index, value) in pageRates.withIndex()) {
//                        var data = RangQiuZhi()
//                        data.matchCode = fid.toInt()
//                        data.matchIdx = matchIdx
//                        data.matchType = matchType
//                        data.matchTime = matchTime
//                        data.matchTeam = matchTeam
//                        data.company = value.text()
//
//                        data.rangNum = list[index].toDouble()
//
//                        data.oddsWin = nums[index * 20 + 0].text().toDouble()
//                        data.oddsDraw = nums[index * 20 + 1].text().toDouble()
//                        data.oddsLose = nums[index * 20 + 2].text().toDouble()
//
//                        data.probWin = nums[index * 20 + 6].text()
//                        data.probDraw = nums[index * 20 + 7].text()
//                        data.probLose = nums[index * 20 + 8].text()
//
//                        data.returnRates = nums[index * 20 + 12].text()
//
//                        data.klWin = nums[index * 20 + 14].text().toDouble()
//                        data.klDraw = nums[index * 20 + 15].text().toDouble()
//                        data.klLose = nums[index * 20 + 16].text().toDouble()
//                        objList.add(data)
//                    }
//                }
//                for ((index, value) in pageRates.withIndex()) {
//                    var data = RangQiuZhi()
//                    data.matchCode = fid.toInt()
//                    data.matchIdx = matchIdx
//                    data.matchType = matchType
//                    data.matchTime = matchTime
//                    data.matchTeam = matchTeam
//                    data.company = value.text()
//                    data.rateSeq = maxSeq!!.plus(1)
//
//                    data.rangNum = list[index].toDouble()
//
//                    data.oddsWin = nums[index * 20 + 3].text().toDouble()
//                    data.oddsDraw = nums[index * 20 + 4].text().toDouble()
//                    data.oddsLose = nums[index * 20 + 5].text().toDouble()
//
//                    data.probWin = nums[index * 20 + 9].text()
//                    data.probDraw = nums[index * 20 + 10].text()
//                    data.probLose = nums[index * 20 + 11].text()
//
//                    data.returnRates = nums[index * 20 + 13].text()
//
//                    data.klWin = nums[index * 20 + 17].text().toDouble()
//                    data.klDraw = nums[index * 20 + 18].text().toDouble()
//                    data.klLose = nums[index * 20 + 19].text().toDouble()
//                    objList.add(data)
//                }
//                //pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1&lot=all").timeout(10*1000).get()
//
//                try {
//                    pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1&lot=all").timeout(10 * 1000).get()
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    pageDoc = Jsoup.connect("http://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1&lot=all").timeout(10 * 1000).get()
//                }
//                pageRates = pageDoc.select(".quancheng")
//                nums = pageDoc.select("td")
//                seq += 30
//            }
//            idx += 2
//        }
//        rangQiuZhiService.save(objList)
//        println("=============下载让球欧赔完成==================")
//    }
//
//
//    /**
//     * 自动分析，延迟1秒启动
//     */
//    //@Scheduled(cron=" 0 0 2,4,6,8,10,12,14,16,18,20,23 * * ?")//fixedRate = (60 * 1000 * 240).toLong(),initialDelay=1000*60*60
//    //@Scheduled(cron = "0 0 * * * ? ")//fixedRate = (60 * 1000 * 240).toLong(),initialDelay=1000*60*60
//    fun autoComputer() {
//        println("======================自动分析${Date()}========================")
//        //下载数据
//        this.downloadOuzhi()
//        this.downloadRangQiu()
//        //自动分析
//        val resultNo = SimpleDateFormat("yyyyMMddHHmmss").format(Date())
//        val matchIdx = SimpleDateFormat("MMdd").format(Date())
//        computerService.computerResult(resultNo, matchIdx)//" "+getWeekDay()
//    }
//
//
//}
