package com.scroll.jingcai.restful.schedule

import com.scroll.jingcai.restful.biz.MatchListService
import com.scroll.jingcai.restful.biz.SfcComputerService
import com.scroll.jingcai.restful.biz.SfcOuzhiService
import com.scroll.jingcai.restful.biz.SfcRangQiuZhiService
import com.scroll.jingcai.restful.entity.SfcOuzhi
import com.scroll.jingcai.restful.schedule.aoke.AokeDowanloadSchedule
import com.scroll.jingcai.restful.utils.JingcaiConstant
import com.scroll.jingcai.restful.utils.NumberUtil
import com.scroll.jingcai.restful.utils.dateToStamp
import com.scroll.jingcai.restful.utils.getYear
import org.apache.commons.logging.LogFactory
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

@Component
class DownloadSfcData(
    val sfcOuzhiService: SfcOuzhiService,
    val sfcRangQiuZhiService: SfcRangQiuZhiService,
    val matchListService: MatchListService,
    val aokeDowanloadSchedule: AokeDowanloadSchedule,
    val sfcComputerService: SfcComputerService
) {

    val df = DecimalFormat("0000")

    val log = LogFactory.getLog(DownloadSfcData::class.java)!!

    var dqsfccq = ""


    fun downloadSfcOuzhi() {
        log.info("=========================启动【胜负彩】任务==========================")
        val doc: Document = jsoupConnect("http://odds.500.com/index_sfc.shtml")
        val matchs: Elements = doc.select("#main-tbody tr")
        //判断当前期数
        var cq = ""
        doc.select("#select-expect option").forEach {
            if (it.hasAttr("selected"))
                cq = it.text()
        }
        var idx = 0
        val objList = ArrayList<SfcOuzhi>()
        dqsfccq = cq
        while (idx < matchs.size) {
            val fid = matchs[idx].attr("data-fid")
            val tds: Elements = matchs[idx].select("td")
            val matchIdx = cq + "-" + df.format(Integer.parseInt(tds[0].select("label").text()))
            val matchType = tds[1].select("a").text()
            val matchTime = tds[3].text()
            val matchTeam = tds[4].select("a").text() + "VS" + tds[6].select("a").text()
            log.info("===继续下载中-${matchIdx}========${matchTeam}")

            //比赛开始后，不在下载
            val matchTime2 = getYear() + "-" + matchTime
            if (Date().after(dateToStamp(matchTime2))) {
                idx += 2
                continue
            }
            //判断当前matchCode是否在竞彩中已经下载并跳过
            val jingcaiMatch = matchListService.findTopByMatchCode(fid.toInt())

            //先下载第一次
            val tmpsfcouzhi = sfcOuzhiService.findByMatchCode(fid)
            if(jingcaiMatch!=null && !tmpsfcouzhi.isEmpty()){
                log.info("===当前【胜负彩】-${matchIdx}===在竞彩中已经下载并计算，跳过=====${matchTeam}")
                idx += 2
                continue
            }

            //获取首页30条
            val ouzhiDoc: Document = jsoupConnect("http://odds.500.com/fenxi/ouzhi-$fid.shtml")
            val rates: Elements = ouzhiDoc.select("#datatb [ttl=zy]")
            var maxSeq = sfcOuzhiService.getMaxRateSeq(fid.toString())
            maxSeq = if (maxSeq == null) 0 else maxSeq
            if (maxSeq == 0) {
                rates.forEach {
                    var data = SfcOuzhi()
                    data.matchCode = fid
                    data.matchIdx = matchIdx
                    data.matchType = matchType
                    data.matchTime = matchTime
                    data.matchTeam = matchTeam
                    val tds: Elements = it.select("td")
                    data.company = tds[1].attr("title")
                    data.oddsWin = tds[3].text().toDouble()
                    data.oddsDraw = tds[4].text().toDouble()
                    data.oddsLose = tds[5].text().toDouble()
                    data.probWin = tds[10].text()
                    data.probDraw = tds[11].text()
                    data.probLose = tds[12].text()
                    data.returnRates = tds[17].text()
//                    data.klWin = tds[20].text().toDouble()
//                    data.klDraw = tds[21].text().toDouble()
//                    data.klLose = tds[22].text().toDouble()
                    objList.add(data)
                }
            }
            rates.forEach {
                var data = SfcOuzhi()
                data.matchCode = fid
                data.matchIdx = matchIdx
                data.matchType = matchType
                data.matchTime = matchTime
                data.matchTeam = matchTeam
                val tds: Elements = it.select("td")
                data.company = tds[1].attr("title")
                data.rateSeq = maxSeq!!.plus(1)
                data.oddsWin = tds[6].text().toDouble()
                data.oddsDraw = tds[7].text().toDouble()
                data.oddsLose = tds[8].text().toDouble()

                data.probWin = tds[13].text()
                data.probDraw = tds[14].text()
                data.probLose = tds[15].text()

                data.returnRates = tds[18].text()

//                data.klWin = tds[23].text().toDouble()
//                data.klDraw = tds[24].text().toDouble()
//                data.klLose = tds[25].text().toDouble()
                objList.add(data)
            }
            //翻页查询
            var pageDoc: Document =
                jsoupConnect("https://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1")
            var pageRates: Elements = pageDoc.select(".quancheng")
            var nums: Elements = pageDoc.select("td")
            var seq = 60
            while (pageRates.size > 0) {
                if (maxSeq == 0) {
                    for ((index, value) in pageRates.withIndex()) {
                        var data = SfcOuzhi()
                        data.matchCode = fid
                        data.matchIdx = matchIdx
                        data.matchType = matchType
                        data.matchTime = matchTime
                        data.matchTeam = matchTeam
                        data.company = value.text()
                        data.oddsWin = nums[index * 20 + 0].text().toDouble()
                        data.oddsDraw = nums[index * 20 + 1].text().toDouble()
                        data.oddsLose = nums[index * 20 + 2].text().toDouble()

                        data.probWin = nums[index * 20 + 6].text()
                        data.probDraw = nums[index * 20 + 7].text()
                        data.probLose = nums[index * 20 + 8].text()

                        data.returnRates = nums[index * 20 + 12].text()

//                        data.klWin = nums[index * 20 + 14].text().toDouble()
//                        data.klDraw = nums[index * 20 + 15].text().toDouble()
//                        data.klLose = nums[index * 20 + 16].text().toDouble()
                        objList.add(data)
                    }
                }
                for ((index, value) in pageRates.withIndex()) {
                    var data = SfcOuzhi()
                    data.matchCode = fid
                    data.matchIdx = matchIdx
                    data.matchType = matchType
                    data.matchTime = matchTime
                    data.matchTeam = matchTeam
                    data.company = value.text()
                    data.rateSeq = maxSeq!!.plus(1)
                    data.oddsWin = nums[index * 20 + 3].text().toDouble()
                    data.oddsDraw = nums[index * 20 + 4].text().toDouble()
                    data.oddsLose = nums[index * 20 + 5].text().toDouble()

                    data.probWin = nums[index * 20 + 9].text()
                    data.probDraw = nums[index * 20 + 10].text()
                    data.probLose = nums[index * 20 + 11].text()

                    data.returnRates = nums[index * 20 + 13].text()

//                    data.klWin = nums[index * 20 + 17].text().toDouble()
//                    data.klDraw = nums[index * 20 + 18].text().toDouble()
//                    data.klLose = nums[index * 20 + 19].text().toDouble()
                    objList.add(data)
                }
                pageDoc =
                    jsoupConnect("http://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1")
                pageRates = pageDoc.select(".quancheng")
                nums = pageDoc.select("td")
                seq += 30
            }
            idx += 2
        }

        //获取当前黑名单
        val blacklist = JingcaiConstant.blacklist
        //删除黑名单
        objList.removeAll(objList.filter {
            it.company in blacklist
        })
        //进行分组
        val groupList = objList.groupBy { it.matchCode.toString() + "-" + it.rateSeq }
        val zuizhongList = ArrayList<SfcOuzhi>()
        groupList.forEach { t, fenzuOuzhilist ->
            var prob_sum_win = 0.00
            var prob_sum_draw = 0.00
            var prob_sum_lose = 0.00
            val prob_cout = fenzuOuzhilist.size
            //先进行循环得出平均值
            //println("当前分组数据:" + t + "======" + fenzuOuzhilist.size)
            fenzuOuzhilist.forEach { oz ->
                prob_sum_win += oz.probWin.replace("%", "").toDouble()
                prob_sum_draw += oz.probDraw.replace("%", "").toDouble()
                prob_sum_lose += oz.probLose.replace("%", "").toDouble()
            }
            //第二次循环，计算凯丽值
            fenzuOuzhilist.forEach { oz ->
                oz.probWin = oz.probWin.replace("%", "")
                oz.probDraw = oz.probDraw.replace("%", "")
                oz.probLose = oz.probLose.replace("%", "")
                oz.klWin = NumberUtil.divideDouble2(prob_sum_win.div(prob_cout).times(oz.oddsWin), 100.0)
                oz.klDraw = NumberUtil.divideDouble2(prob_sum_draw.div(prob_cout).times(oz.oddsDraw), 100.0)
                oz.klLose = NumberUtil.divideDouble2(prob_sum_lose.div(prob_cout).times(oz.oddsLose), 100.0)
                zuizhongList.add(oz)
            }
        }
        sfcOuzhiService.saveAll<SfcOuzhi>(zuizhongList)
        println("==========================下载胜负彩欧赔完成=======================")
    }

    fun jsoupConnect(url: String): Document {
        return DownloadUtils.jsoupConnect(url)
    }


    /**
     * 自动分析，延迟1秒启动
     */
    //@Scheduled(cron="0 30 * * * ?")//fixedRate = (60 * 1000 * 240).toLong(),initialDelay=1000*60*60
    // @Scheduled(fixedRate = (60 * 1000 * 30).toLong(), initialDelay = 1000 * 1)
    fun autoComputer() {
        println("======================【胜负彩】自动分析${Date()}========================")
        //判断截至时间&expect=$matchIdx
        val doc: Document = jsoupConnect("http://trade.500.com/sfc/index.php?lotid=1&playid=1")
        val lastTime: String = doc.select(".zcfilter-endtime").text()
        if (lastTime.isNotBlank()) {
            val endDate = getYear() + "-" + lastTime.replace("官方售彩截止时间：", "") + ":00"
            println("======>>>>胜负彩截至时间：$endDate")
            if (Date().after(dateToStamp(endDate))) {
                println("======>>>>胜负彩已经截止")
                return
            } else {
                //下载数据
                this.downloadSfcOuzhi()
                //下载让球
                aokeDowanloadSchedule.downloadSfcRangqiumatch(dqsfccq)
                //自动分析
                val resultNo = "SFC-" + SimpleDateFormat("yyyyMMddHHmmss").format(Date())
                val matchIdx = sfcOuzhiService.getMaxIdx()
                sfcComputerService.computerResult(resultNo, matchIdx)
            }
        }
    }

}
