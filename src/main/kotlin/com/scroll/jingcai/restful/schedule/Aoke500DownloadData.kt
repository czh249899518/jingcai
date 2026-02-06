package com.scroll.jingcai.restful.schedule

import com.scroll.jingcai.restful.biz.*
import com.scroll.jingcai.restful.entity.MatchList
import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.schedule.aoke.AokeDowanloadSchedule
import com.scroll.jingcai.restful.utils.JingcaiConstant
import com.scroll.jingcai.restful.utils.NumberUtil
import com.scroll.jingcai.restful.utils.dateToStamp
import com.scroll.jingcai.restful.utils.getYear
import org.apache.commons.lang3.time.DateUtils
import org.apache.commons.logging.LogFactory
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.text.SimpleDateFormat
import java.util.*


@Component

class Aoke500DownloadData(
    val resultService: ResultService,
    val ouzhiService: OuzhiService,
    val rangQiuZhiService: RangQiuZhiService,
    val computerService: ComputerService,
    val aokeDowanloadSchedule: AokeDowanloadSchedule,
    val matchListService: MatchListService,
    val redisTemplate: RedisTemplate<String, Any>
) {

    val log = LogFactory.getLog(ScheduledTasks::class.java)!!

    private val dateFormat = SimpleDateFormat("HH:mm:ss")

    fun downloadOuzhi(riqi: String? = null) {
        var downloadurl = "https://odds.500.com/"
        riqi?.let {
            downloadurl += "index_jczq_${riqi}.shtml"
        }
        log.info("=========================启动欧赔定时任务${downloadurl}==========================")
        val doc: Document = DownloadUtils.jsoupConnect(downloadurl)
        val matchs: Elements = doc.select("#main-tbody tr")
        var idx = 0
        val objList = ArrayList<Ouzhi>()
        while (idx < matchs.size) {
            val fid = matchs[idx].attr("data-fid")
            val tds: Elements = matchs[idx].select("td")
            val matchIdx = SimpleDateFormat("yyyyMMdd").format(Date()) + " " + tds[0].select("label").text()
            log.info("===下载中-${matchIdx}===")
            val matchType = tds[1].select("a").text()
            val matchTime = tds[3].text()
            val matchTeam =
                tds[4].select("a").attr("title").replace(" ", "").trim() + "VS" + tds[6].select("a").attr("title")
                    .replace(" ", "")
            val matchScore = tds[5].select("span").text()

            val matchTime2 = getYear() + "-" + matchTime
            if (Date().after(dateToStamp(matchTime2)) && riqi.isNullOrBlank()) {
                idx += 2
                continue
            }
            //2天后开赛的比赛，并且比赛数量大于20，则开始控制。
            if (DateUtils.addDays(Date(), 2)
                    .before(dateToStamp(matchTime2)) && riqi.isNullOrBlank() && matchs.size > 20
            ) {
                idx += 2
                log.info("===开赛时间大于两天，暂不下载-${matchIdx}===" + matchTeam)
                continue
            }

            if (matchScore.isNotBlank() && riqi == null && riqi.isNullOrBlank()) {
                idx += 2
                continue
            }
            log.info("===继续下载中-${matchIdx}===")
            //获取首页30条
            val ouzhiDoc = DownloadUtils.jsoupConnect("https://odds.500.com/fenxi/ouzhi-$fid.shtml")

            val rates: Elements = ouzhiDoc.select("#datatb [ttl=zy]")
            var maxSeq = ouzhiService.getMaxRateSeq(fid.toInt())
            maxSeq = if (maxSeq == null) 0 else maxSeq
            if (maxSeq == 0) {
                //获取一次初始凯利值
                rates.forEach {
                    val data = Ouzhi()
                    data.matchCode = fid.toInt()
                    data.matchIdx = matchIdx
                    data.matchType = matchType
                    data.matchTime = matchTime
                    data.matchTeam = matchTeam
                    val tds: Elements = it.select("td")
                    data.company = tds[1].attr("title")
                    data.oddsWin = tds[3].text().toDouble()
                    data.oddsDraw = tds[4].text().toDouble()
                    data.oddsLose = tds[5].text().toDouble()
                    data.cid = it.attr("id")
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
                var data = Ouzhi()
                data.matchCode = fid.toInt()
                data.matchIdx = matchIdx
                data.matchType = matchType
                data.matchTime = matchTime
                data.matchTeam = matchTeam

                val tds: Elements = it.select("td")
                data.company = tds[1].attr("title")
                data.cid = it.attr("id")
                data.rateSeq = maxSeq.plus(1)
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

            if (objList.size > 0) {
                val matchObjcheck = matchListService.findByMatchCodeAndMatchIdx(fid.toInt(), matchIdx)
                if (matchObjcheck == null) {
                    var matchobj = MatchList().apply {
                        this.cid = objList[0].cid
                        this.matchCode = fid.toInt()
                        this.matchIdx = matchIdx
                        this.matchType = matchType
                        this.matchTime = matchTime
                        this.matchTeam = matchTeam
                    }
                    matchListService.save(matchobj)
                }
            }

            //翻页查询
            val tempurl = "https://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1"
            var pageDoc = DownloadUtils.jsoupConnectFenye(tempurl)
            var pageRates: Elements = pageDoc.select(".quancheng")
            var nums: Elements = pageDoc.select("td")
            var seq = 60
            while (pageRates.size > 0) {
                val trs: Elements = pageDoc.select("a[href]")
                val trsUpdate = pageDoc.select("[data-time]")
                if (maxSeq == 0) {
                    for ((index, value) in pageRates.withIndex()) {
                        val data = Ouzhi()
                        data.matchCode = fid.toInt()
                        data.matchIdx = matchIdx
                        data.matchType = matchType
                        data.matchTime = matchTime
                        data.matchTeam = matchTeam
                        data.company = value.text()
                        data.oddsWin = nums[index * 27 + 3].text().toDouble()
                        data.oddsDraw = nums[index * 27 + 4].text().toDouble()
                        data.oddsLose = nums[index * 27 + 5].text().toDouble()
                        data.cid = trs[index * 3 + 2].attr("href").let {
                            val tem_tr = it.substring(it.indexOf("cid=") + 4)
                            tem_tr.substring(0, tem_tr.indexOf("&"))
                        }
                        data.probWin = nums[index * 27 + 10].text()
                        data.probDraw = nums[index * 27 + 11].text()
                        data.probLose = nums[index * 27 + 12].text()

                        data.returnRates = nums[index * 27 + 15].text()

//                        data.klWin = nums[index * 27 + 20].text().toDouble()
//                        data.klDraw = nums[index * 27 + 21].text().toDouble()
//                        data.klLose = nums[index * 27 + 22].text().toDouble()
                        objList.add(data)
                    }
                }
                for ((index, value) in pageRates.withIndex()) {
                    val updateTime = trsUpdate[index].attr("data-time")
                    //获取最新更新时间，时间过长则放弃下载
                    val shijiancha = Date().time - dateToStamp(updateTime).time
                    //超过5天则不再处理
                    if (shijiancha > 5 * 24 * 60 * 60 * 1000) {
                        //log.info("时间过长，不予处理，最后一次更新时间：$updateTime" + "公司名称：" + value.text())
                        continue
                    }
                    var data = Ouzhi()
                    data.matchCode = fid.toInt()
                    data.matchIdx = matchIdx
                    data.matchType = matchType
                    data.matchTime = matchTime
                    data.matchTeam = matchTeam
                    data.company = value.text()
                    data.rateSeq = maxSeq!!.plus(1)
                    data.oddsWin = nums[index * 27 + 6].text().toDouble()
                    data.oddsDraw = nums[index * 27 + 7].text().toDouble()
                    data.oddsLose = nums[index * 27 + 8].text().toDouble()
                    data.cid = trs[index * 3 + 2].attr("href").let {
                        val tem_tr = it.substring(it.indexOf("cid=") + 4)
                        tem_tr.substring(0, tem_tr.indexOf("&"))
                    }
                    data.probWin = nums[index * 27 + 13].text()
                    data.probDraw = nums[index * 27 + 14].text()
                    data.probLose = nums[index * 27 + 15].text()

                    data.returnRates = nums[index * 27 + 18].text()

//                    data.klWin = nums[index * 27 + 23].text().toDouble()
//                    data.klDraw = nums[index * 27 + 24].text().toDouble()
//                    data.klLose = nums[index * 27 + 25].text().toDouble()
                    objList.add(data)

                }
                pageDoc =
                    DownloadUtils.jsoupConnectFenye("https://odds.500.com/fenxi1/ouzhi.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1")
                pageRates = pageDoc.select(".quancheng")
                nums = pageDoc.select("td")
                seq += 30
            }
            idx += 2
        }

        //进行数据清理======黑名单公司，代表重复数据，再webConfig中添加
        val blacklist = JingcaiConstant.blacklist
        //删除黑名单
        objList.removeAll(objList.filter {
            it.company in blacklist
        })

        val groupList = objList.groupBy { it.matchCode.toString() + "-" + it.rateSeq }

        var zuizhongList = ArrayList<Ouzhi>()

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
        ouzhiService.saveAll<Ouzhi>(zuizhongList)
        log.info("=============下载欧赔完成==================")
    }


    /**
     * 自动分析，延迟1秒启动
     */
    //TODO 因被封闭，暂时停止自动下载！关闭自动下载
    //@Scheduled(cron = "0 20,50 * * * ?")//fixedRate = (60 * 1000 * 240).toLong(),initialDelay=1000*60*60
    //@Scheduled(fixedRate = (60 * 1000 * 30).toLong(), initialDelay = 1000 * 3)
    fun autoComputer() {
        log.info("======================自动分析${Date()}========================")

        //首先获取一个代理
//        val jsoupGetProxy = DownloadUtils.jsoupGetProxy()
//        val proxyip = jsoupGetProxy.get("proxy").toString().split(":").get(0)
//        val proxyport = jsoupGetProxy.get("proxy").toString().split(":").get(1)
//
//        redisTemplate.opsForValue().set("proxyip",proxyip)
//        redisTemplate.opsForValue().set("proxyport",proxyport)

        //下载数据
        this.downloadOuzhi()
        try {
            aokeDowanloadSchedule.downloadRangqiumatch()
        } catch (e: Exception) {
            e.printStackTrace()
            log.info("======================下载让球数据异常，可能cookie已经过期========================" + e.localizedMessage)
        }
        //自动分析
        val resultNo = SimpleDateFormat("yyyyMMddHHmmss").format(Date())
        val matchIdx = SimpleDateFormat("yyyyMMdd").format(Date())
        computerService.computerResult(resultNo, matchIdx)
    }


}



