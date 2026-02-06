package com.scroll.jingcai.restful.schedule.aoke

import com.scroll.jingcai.restful.biz.*
import com.scroll.jingcai.restful.entity.MatchList
import com.scroll.jingcai.restful.entity.MatchResult
import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.RangQiuZhi
import java.util.*
import com.scroll.jingcai.restful.utils.dateToStamp
import org.jsoup.select.Elements
import org.springframework.beans.BeanUtils
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.text.SimpleDateFormat

/**
 * 通过下载澳客表格进行数据下载
 * @author : windy
 * @version :1.0
 * @date : 2021/7/26 14:51
 * @mobile : 17756595878
 */
@Component
class AokeXlsDowanloadSchedule(
        val resultService: ResultService,
        val ouzhiService: OuzhiService,
        val rangQiuZhiService: RangQiuZhiService,
        val matchResultService: MatchResultService,
        val computerService: ComputerService,
        private final val redisTemplate: RedisTemplate<String, Any>,
        val matchListService: MatchListService
) {
    /**
     * 从澳客下载比赛列表和赛果,每20分钟扫描一次
     */
    //TODO 暂时未使用
    fun downloadMatch() {
        println("========================下载比赛列表=========================")
        val zhuye = "https://jingcai.okooo.com"
        val zhuyeDoc = AokeDownloadUtils.jsoupConnect(zhuye,"1",0)
        val allMatchList = zhuyeDoc.select("div[class=touzhu_1]")
        val matchList = mutableListOf<MatchList>()
        val matchResultList = mutableListOf<MatchResult>()
        if (allMatchList.size > 0) {
            allMatchList.forEach { matchElement ->
                val matchId = matchElement.attr("data-mid")
                val matchIdx = matchElement.attr("data-ordercn")

                println("遍历数据："+matchIdx)
                //不做去重处理
//                matchListService.findByMatchCode(matchId.toInt())?.also {
//                    return@forEach
//                }
                val matchType = matchElement.select("a.saiming").text()
                var rangqiuNum = matchElement.select("span[class=rangqiuzhen]").text()
                if (rangqiuNum == "") {
                    rangqiuNum = matchElement.select("span[class=rangqiu]").text()
                }
                val teamZhu = matchElement.select("div[class=zhum fff hui_colo]")[0].text()
                val teamKe = matchElement.select("div[class=zhum fff hui_colo]")[1].text()
                val matchTime = matchElement.select("div[class=shijian]").attr("title")
                val peilvList = matchElement.select("div[class=peilv fff hui_colo red_colo]")
                val oddsWin = peilvList[0].text()
                val oddsDraw = peilvList[1].text()
                val oddsLose = peilvList[2].text()
                val rangqiuWin = peilvList[3].text()
                val rangqiuDraw = peilvList[4].text()
                val rangqiuLose = peilvList[5].text()
                val matchResultElement = matchElement.select("p[class=p1]")
                var matchResult = ""
                if (matchResultElement.size > 1) {
                    matchResult = matchResultElement[matchResultElement.size - 1].text()
                } else {
                    matchResult = matchResultElement.text()
                }
                if(matchResult.indexOf(":")<0){
                    matchResult=""
                }

                //获取比赛信息
                val match = MatchList().apply {
                    this.cid = "1"
                    this.createDate = Date()
                    this.matchCode = matchId.toInt()
                    this.matchDate = dateToStamp(matchTime.replace("比赛时间:", ""))
                    this.matchTime = matchTime.replace("比赛时间:", "").substring(5, 16)
                    this.matchIdx =  SimpleDateFormat("yyyyMMdd").format(Date())+ " $matchIdx"
                    this.matchTeam = teamZhu + "VS" + teamKe
                    this.matchType = matchType
                }
                matchList.add(match)
                //获取比赛结果
                matchResult=matchResult.replace("世","").trim()
                if (matchResult != "") {
                    if (matchResultService.findByMatchCode(matchId) == null) {
                        val matchResultObj = MatchResult().apply {
                            val matchFormat = matchResult.split(":")
                            var resultDesc = "主胜"
                            if (matchFormat[0].toInt() == matchFormat[1].toInt()) {
                                resultDesc = "平"
                            }
                            if (matchFormat[0].toInt() < matchFormat[1].toInt()) {
                                resultDesc = "主负"
                            }
                            BeanUtils.copyProperties(match, this)
                            this.createDate = Date()
                            this.descResult = resultDesc
                            this.matchCode = matchId
                            this.pl_win = oddsWin.toDouble()
                            this.pl_draw = oddsDraw.toDouble()
                            this.pl_lose = oddsLose.toDouble()
                            this.rangqiuNum = rangqiuNum.toDouble()
                            this.rq_pl_win = rangqiuWin.toDouble()
                            this.rq_pl_draw = rangqiuDraw.toDouble()
                            this.rq_pl_lose = rangqiuLose.toDouble()
                            this.scoreDesc = matchResult
                            this.scoreZhu = matchFormat[0]
                            this.scoreKe = matchFormat[1]
                        }
                        matchResultList.add(matchResultObj)
                    }
                }
            }
            matchListService.saveAll<MatchList>(matchList)
            matchResultService.saveAll<MatchResult>(matchResultList)
        }
    }



    //下载澳客欧指数据
    fun downloadAoKeOuzhi(matchCode: Int) {
        var page = 0
        var trnum = 0
        var matchRsList = matchListService.findAllByMatchCode(matchCode)!!
        var match = matchRsList.last()

        println("========================下载比赛$matchCode-欧指=========================")
        var rate_seq = ouzhiService.getMaxRateSeq(matchCode) ?: 1
        var companyList = Elements() //
        val ouzhilist = mutableListOf<Ouzhi>()
        //下载xls到本地服务器

        ouzhiService.saveAll<Ouzhi>(ouzhilist)
    }


    //TODO 已经暂停使用
    fun downLoadRqouzhi(matchCode: Int) {
        var page = 0
        var trnum = 0
        println("========================下载比赛$matchCode-让球欧指=========================")
        var matchRsList = matchListService.findAllByMatchCode(matchCode)!!
        var match = matchRsList.last()
        var rate_seq = ouzhiService.getMaxRateSeq(matchCode) ?: 1
        var companyList = Elements()

        var resultList = mutableListOf<RangQiuZhi>()

        //竞彩让球数
        var jcRangqiuNum = 0.0
        //反让球数
        var jcFrqNum = 0.0
        do {
            val downloadUrl =
                    "https://www.okooo.com/soccer/match/$matchCode/hodds/ajax/?page=$page&trnum=$trnum&companytype=BaijiaBooks&type=0"
            val downLoadDoc = AokeDownloadUtils.jsoupConnectFenye(downloadUrl)
            companyList = downLoadDoc.select("tr.fTrObj")

            companyList.forEach { company ->
                val spansList = company.select("span")
                if (company.attr("data-pname") == "竞彩官方") {
                    jcRangqiuNum = spansList[2].text().toDouble()
                    jcFrqNum = -jcRangqiuNum
                }
                var rqOuzhiObj = RangQiuZhi().apply {
                    this.rangNum = spansList[2].text().toDouble()
                    //只找竞彩让球数据
                    if (this.rangNum != jcRangqiuNum && this.rangNum != jcFrqNum) {
                        return@forEach
                    }
                    this.matchCode = matchCode
                    this.matchIdx = match.matchIdx
                    this.matchTeam = match.matchTeam
                    this.matchTime = match.matchTime
                    this.matchType = match.matchType
                    this.matchDate = match.matchDate
                    this.oddsWin = spansList[6].text().toDouble()
                    this.oddsWin = spansList[7].text().toDouble()
                    this.oddsWin = spansList[8].text().toDouble()
                    this.company = stringFormat(company.attr("data-pname"))

                    this.probWin = "" + spansList[9].text().toDouble() * 100 + "%"
                    this.probDraw = "" + spansList[10].text().toDouble() * 100 + "%"
                    this.probLose = "" + spansList[11].text().toDouble() * 100 + "%"

                    this.klWin = spansList[12].text().toDouble()
                    this.klDraw = spansList[13].text().toDouble()
                    this.klLose = spansList[14].text().toDouble()
                    this.returnRates = "" + spansList[15].text().toDouble() * 100 + "%"
                    this.rateSeq = rate_seq + 1
                }
                resultList.add(rqOuzhiObj)

            }
            page++
            trnum += 30
        } while (companyList.size > 0)
        rangQiuZhiService.saveAll<RangQiuZhi>(resultList)
    }


    fun stringFormat(str: String): String {
        var result = str.replace("<span style='font-size:0;'>!</span>", "")
        result = result.replace("<span style='font-size:0;'>#</span>", "")
        return result
    }


    //@Scheduled(cron = "0 20,50 * * * ?")
    //测试，3秒后执行
    //@Scheduled(fixedRate = (60 * 1000 * 30).toLong(), initialDelay = 3000)
    //每个20分钟，50分钟执行
    //@Scheduled(cron = "0 20,50 * * * ?")
    //TODO 暂时未使用
    fun downloadOuzhiJob() {
        //下载比赛
        this.downloadMatch()

        //下载让球等数据
        val zhuye = "https://jingcai.okooo.com"
        val zhuyeDoc = AokeDownloadUtils.jsoupConnect(zhuye,"1",0)
        val allMatchList = zhuyeDoc.select("div[class=touzhu_1]")
        if (allMatchList.size > 0) {
            allMatchList.forEach { matchElement ->
                //只有比赛结果等于空才下载
                if (matchResultService.findByMatchCode(matchElement.attr("data-mid")) == null) {
                    //TODO 下载欧指-暂未完成
                    //this.downloadAoKeOuzhi(matchElement.attr("data-mid").toInt())
                    //下载让球指数
                    this.downLoadRqouzhi(matchElement.attr("data-mid").toInt())
                    Thread.sleep(3000)
                }
            }
            //下载完后进行计算
            val resultNo = SimpleDateFormat("yyyyMMddHHmmss").format(Date())
            val matchIdx = SimpleDateFormat("yyyyMMdd").format(Date())
            computerService.computerResult(resultNo, matchIdx)//" "+getWeekDay()
        }
    }


}


