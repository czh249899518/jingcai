package com.scroll.jingcai.restful.schedule

import org.jsoup.Jsoup
import org.jsoup.UncheckedIOException
import org.jsoup.nodes.Document
import java.text.SimpleDateFormat
import java.util.*


/**
 * 篮球数据下载
 */
//fun main(args: Array<String>) {
////    val riqi: String? = "2019-04-27"
////    //https://ews.500.com/score/lq/info?vtype=jclq&expect=2019-04-26
////    val matchUrl = "https://ews.500.com/score/lq/info?vtype=jclq&expect=${riqi}"
////    var matchDateDoc: Connection.Response
////    try {
////        matchDateDoc = jsoupConnectResponse(matchUrl)
////    } catch (e: Exception) {
////        e.printStackTrace()
////        matchDateDoc =  jsoupConnectResponse(matchUrl)
////    }
////
////    val matchObject = JSON.parseObject(matchDateDoc.body(), ReturnResponse::class.java)
////    //println(JSON.toJSONString(matchObject))
////    //大小分初盘
////    //https://ews.500.com/score/lq/oneodds?fid=143932&cid=3&vtype=zongfen&round=1&matchdate=2019-04-28%2007:30:00
////    //println(matchObject.data!!.get("matches"))
////    matchObject.data?.also {
////        val  matchList= JSON.parse(it.get("matches")) as List<Map<*,*>>
////        matchList.forEach {
////            //println(it)
////            var matchDate =it.get("matchdate").toString()+":00"
////            LqResult().apply {
////                this.matchCode=it.get("fid").toString()
////                this.homeScore=it.get("homescore").toString().toDouble()
////                this.homeTeamName=it.get("hometeamname").toString()
////                this.awayScore=it.get("awayscore").toString().toDouble()
////                this.awayTeamName=it.get("awayteamname").toString()
////                this.matchTeams=this.homeTeamName +" VS " +this.awayTeamName
////                this.allScore=it.get("total").toString().toDouble()
////                this.homeTeamId=it.get("homeid").toString()
////                this.awayTeamId=it.get("awayid").toString()
////                this.matchDate=matchDate
////
////                var pankouUrl = "https://ews.500.com/score/lq/oneodds?fid=${this.matchCode}&cid=3&vtype=zongfen&round=1&matchdate=${matchDate}"
////                var matchPankouDoc: Connection.Response
////                try {
////                    matchPankouDoc = jsoupConnectResponse(pankouUrl)
////                } catch (e: Exception) {
////                    e.printStackTrace()
////                    matchPankouDoc =  jsoupConnectResponse(pankouUrl)
////                }
////                var scoreObject = JSON.parseObject(matchPankouDoc.body(), ReturnListResponse    ::class.java)
////                println(scoreObject.data)
////                this.allScoreCp=scoreObject.data?.last()?.get("handi")?.toDouble()
////                this.allScoreZp=scoreObject.data?.first()?.get("handi")?.toDouble()
////            }
////        }
////    }
//
//    var startdate = Date()-365
//
//    for (i in 0 ..365){
//        startdate=startdate+1
//        println(startdate.stringFormat())
//    }
//
//}
fun Date.stringFormat():String{
    return SimpleDateFormat("yyyy-MM-dd").format(this)
}
class Lqfenxi() {
    fun subTeamId(teamId: String): String {
        var homeTeamId = teamId.substring(teamId.indexOf("team/") + 5)
        homeTeamId = homeTeamId.substring(0, homeTeamId.length - 1)
        return homeTeamId
    }

    fun jsoupConnect(url: String): Document {
        //println(url)
        var pageDoc: Document
        try {
            pageDoc = Jsoup.connect(url).timeout(1 * 1000).get()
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

//fun main(args: Array<String>) {
//
//    var pageDoc = jsoupConnect("https://odds.500.com/fenxi1/ouzhi.php?id=767619&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1")
////            try {
////                pageDoc = Jsoup.connect("https://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1").timeout(10 * 1000).get()
////            } catch (e: Exception) {
////                e.printStackTrace()
////                pageDoc = Jsoup.connect("https://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1").timeout(10 * 1000).get()
////            }
//
//    var pageRates: Elements = pageDoc.select(".quancheng")
//    var nums: Elements = pageDoc.select("td")
//    var trs: Elements = pageDoc.select("a[href]")
//    val value = trs[0].attr("href")?.let {
//        it.substring(it.indexOf("cid=") + 4)
//    }
//    println(value)
//    //println(trs.size)
//
//
//}


    fun getTeamName(teamName: String): String {
        val map = mapOf<String, String>(
                "达鲁萨发卡" to "达鲁萨法卡",
                "伊斯坦布尔埃菲斯" to "艾菲斯皮尔森",
                "莫斯科希姆基" to "其姆奇",
                "巴斯克尼亚" to "沙萨基",
                "米兰" to "米兰阿玛尼",
                "布鲁克林篮网" to "布鲁克林篮网队",
                "印第安那步行者" to "印第安纳步行者",
                "休斯敦火箭" to "休斯顿火箭",
                "克利夫兰骑士" to "克里夫兰骑士",
                "波德戈里察未来" to "布杜克诺斯特"
        )

        if (map.get(teamName) != null) {
            return map.get(teamName).toString()
        }

        return teamName
    }


}
