package com.scroll.jingcai.restful.schedule.aoke

import com.scroll.jingcai.restful.biz.*
import com.scroll.jingcai.restful.entity.*
import com.scroll.jingcai.restful.repository.BodanPeilvRepository
import com.scroll.jingcai.restful.utils.NumberUtil
import com.scroll.jingcai.restful.utils.dateToStamp
import com.scroll.jingcai.restful.utils.getYear
import com.scroll.jingcai.restful.utils.minus
import nl.fountain.xelem.excel.Workbook
import nl.fountain.xelem.lex.ExcelReader
import org.apache.commons.lang3.StringUtils
import org.apache.commons.lang3.time.DateUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import javax.transaction.Transactional
import kotlin.math.absoluteValue


/**
 * 只下载让球并修复到500的matchcode---最新下载让球XLS进行数据存储
 * @author : windy
 * @version :1.0
 * @date : 2021/7/26 14:51
 * @mobile : 17756595878
 */
@Component
@Transactional
class AokeDowanloadSchedule(
        val resultService: ResultService,
        val ouzhiService: OuzhiService,
        val rangQiuZhiService: RangQiuZhiService,
        val redisTemplate: RedisTemplate<String, String>,
        val computerService: ComputerService,
        val bodanPeilvRepository: BodanPeilvRepository,
        val sfcOuzhiService: SfcOuzhiService,
        val sfcRangQiuZhiService: SfcRangQiuZhiService,
        val matchListService: MatchListService
) {
    val log: Logger = LoggerFactory.getLogger(AokeDowanloadSchedule::class.java)
    fun downLoadRqouzhi(matchCode: Int, real500Match: MatchList) {
        Thread.sleep(10000)
        log.info("========================下载比赛$matchCode-让球欧指${real500Match.matchTeam}--${real500Match.matchIdx}=========================")
        val rate_seq = ouzhiService.getMaxRateSeq(real500Match.matchCode!!) ?: 1

        //下载文档
        val rqxlsurl = "https://www.okooo.com/soccer/match/$matchCode/hodds/download/"

        val fileName = "$matchCode-" + SimpleDateFormat("yyyyMMddHHmmss").format(Date()) + ".xls"

        //传入token
        val token = redisTemplate.opsForValue().get("aoketoken")

        //redis中获取proxyip，以及proxyport

        //获取代理IP
//        val proxyip =  redisTemplate.opsForValue().get("proxyip")
//        val proxyport= redisTemplate.opsForValue().get("proxyport").toInt()

        //val filePath = AokeDownloadUtils.downloadAokeXls(rqxlsurl, fileName, token,proxyip,proxyport)
        val filePath = AokeDownloadUtils.downloadAokeXls(rqxlsurl, fileName, token!!)
        val xlsFile = File(filePath)
        //文件不存在则返回
        if (!xlsFile.exists()) {
            return
        }
        //竞彩让球数
        var jcRangqiuNum = 0.0

        val workbook: Workbook = ExcelReader().getWorkbook(filePath)
        //默认取第一个
        val sheet = workbook.worksheets.get(0)

        val rows = sheet.rows.toList()
        val resultList = mutableListOf<RangQiuZhi>()

        var prob_sum_win = 0.00;
        var prob_sum_draw = 0.00;
        var prob_sum_lose = 0.00;
        var prob_cout = 0;


        var frq_prob_sum_win = 0.00;
        var frq_prob_sum_draw = 0.00;
        var frq_prob_sum_lose = 0.00;
        var frq_prob_cout = 0;

        for (index in 5..rows.size - 1) {
            val curRow = rows.get(index)
            //当前行让球数
            val curRqs = curRow.getCellAt(3).data.toString().toDouble()
            if ("竞彩官方".equals(curRow.getCellAt(2).data.toString())) {
                jcRangqiuNum = curRqs
            }
            if ("单场官方".equals(curRow.getCellAt(2).data.toString())) {
                continue
            }
//            //两个绝对值不想等则跳过
//            if (curRqs.absoluteValue != jcRangqiuNum.absoluteValue) {
//                continue
//            }

            //排除错误数据
            if ("Stanleybet".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            if ("Veikkaus".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            if ("必发".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            if ("NetBet".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            if ("Osterreichische Lotterien".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            if ("Fivebet.it".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }


            var rqOuzhiObj = RangQiuZhi().apply {
                this.rangNum = curRqs
                //只找竞彩让球数据
                this.company = companyFormat(curRow.getCellAt(2).data.toString())
                this.matchCode = real500Match.matchCode!!
                this.matchIdx = real500Match.matchIdx
                this.matchTeam = real500Match.matchTeam
                this.matchTime = real500Match.matchTime
                this.matchType = real500Match.matchType
                this.matchDate = real500Match.matchDate
                this.oddsWin = curRow.getCellAt(7).data.toString().toDouble()
                this.oddsDraw = curRow.getCellAt(8).data.toString().toDouble()
                this.oddsLose = curRow.getCellAt(9).data.toString().toDouble()

                this.probWin = "" + curRow.getCellAt(10).data.toString()
                this.probDraw = "" + curRow.getCellAt(11).data.toString()
                this.probLose = "" + curRow.getCellAt(12).data.toString()


                //凯莉值计算方式：用市场平均的概率乘以某一家公司的赔率，此处暂时不存，重新计算。
//                this.klWin = curRow.getCellAt(13).data.toString().toDouble()
//                this.klDraw = curRow.getCellAt(14).data.toString().toDouble()
//                this.klLose = curRow.getCellAt(15).data.toString().toDouble()
                this.returnRates = "" + curRow.getCellAt(16).data.toString().toDouble() * 100
                this.rateSeq = rate_seq + 1
            }
            resultList.add(rqOuzhiObj)
        }

        //进行数据清洗。将非竞彩让球的数据进行删除
        val it = resultList.iterator()
        while (it.hasNext()) {
            val dqit = it.next();
            //不等于让球的数据直接删除
//            if (dqit.rangNum.absoluteValue != jcRangqiuNum.absoluteValue) {
//                it.remove()
//            } else {
            //计算两轮数据,第一轮为等于竞猜让球，第二轮为反让球
            if (dqit.rangNum == jcRangqiuNum) {
                prob_sum_win += dqit.probWin.toDouble()
                prob_sum_draw += dqit.probDraw.toDouble()
                prob_sum_lose += dqit.probLose.toDouble()
                prob_cout += 1;
            } else if (jcRangqiuNum.absoluteValue > 1) {
                //当大于1时，需要将反让球数据修改成让1球数据，
                var tempRqNum = 1.0
                if (jcRangqiuNum < 0) {
                    tempRqNum = -1.0
                }
                if (dqit.rangNum == tempRqNum) {
                    frq_prob_sum_win += dqit.probWin.toDouble()
                    frq_prob_sum_draw += dqit.probDraw.toDouble()
                    frq_prob_sum_lose += dqit.probLose.toDouble()
                    frq_prob_cout += 1
                } else {
                    //无效数据删除
                    it.remove()
                }
            } else if (dqit.rangNum == -jcRangqiuNum) {
                //竞彩反让球计算。
                frq_prob_sum_win += dqit.probWin.toDouble()
                frq_prob_sum_draw += dqit.probDraw.toDouble()
                frq_prob_sum_lose += dqit.probLose.toDouble()
                frq_prob_cout += 1
            } else {
                it.remove()
            }
//            }
        }

        resultList.forEach {
            //等于竞猜让球用竞猜让球进行计算，否则用反让球计算
            if (it.rangNum == jcRangqiuNum) {
                it.klWin = NumberUtil.divideDouble2(prob_sum_win.div(prob_cout).times(it.oddsWin), 100.0)
                it.klDraw = NumberUtil.divideDouble2(prob_sum_draw.div(prob_cout).times(it.oddsDraw), 100.0)
                it.klLose = NumberUtil.divideDouble2(prob_sum_lose.div(prob_cout).times(it.oddsLose), 100.0)
            } else if (jcRangqiuNum.absoluteValue > 1) {
                var tempRqNum = 1.0
                if (jcRangqiuNum < 0) {
                    tempRqNum = -1.0
                }
                if (it.rangNum == tempRqNum) {
                    it.klWin =
                            NumberUtil.divideDouble2(frq_prob_sum_win.div(frq_prob_cout).times(it.oddsWin), 100.0)
                    it.klDraw =
                            NumberUtil.divideDouble2(frq_prob_sum_draw.div(frq_prob_cout).times(it.oddsDraw), 100.0)
                    it.klLose =
                            NumberUtil.divideDouble2(frq_prob_sum_lose.div(frq_prob_cout).times(it.oddsLose), 100.0)
                }
            } else if (it.rangNum == -jcRangqiuNum) {
                it.klWin = NumberUtil.divideDouble2(frq_prob_sum_win.div(frq_prob_cout).times(it.oddsWin), 100.0)
                it.klDraw = NumberUtil.divideDouble2(frq_prob_sum_draw.div(frq_prob_cout).times(it.oddsDraw), 100.0)
                it.klLose = NumberUtil.divideDouble2(frq_prob_sum_lose.div(frq_prob_cout).times(it.oddsLose), 100.0)
            }
        }
        rangQiuZhiService.saveAll<RangQiuZhi>(resultList)
    }

    //下载澳客波胆数据
    @Transactional
    fun downloadBodan(matchCode: Int, real500Match: MatchList) {
        //删除数据波胆
        bodanPeilvRepository.deleteAllByMatchCode(real500Match.matchCode!!)
        Thread.sleep(10000)
        log.info("========================下载比赛$matchCode-【波胆赔率】${real500Match.matchTeam}--${real500Match.matchIdx}=========================")
        val rate_seq = ouzhiService.getMaxRateSeq(real500Match.matchCode!!) ?: 1

        //下载文档
        val rqxlsurl = "https://www.okooo.com/soccer/match/$matchCode/cs/download/"

        val fileName = "$matchCode-" + SimpleDateFormat("yyyyMMddHHmmss").format(Date()) + "-bodan.xls"
        //传入token
        val token = redisTemplate.opsForValue().get("aoketoken")
        //redis中获取proxyip，以及proxyport
        //获取代理IP
//        val proxyip =  redisTemplate.opsForValue().get("proxyip")
//        val proxyport= redisTemplate.opsForValue().get("proxyport").toInt()
        //val filePath = AokeDownloadUtils.downloadAokeXls(rqxlsurl, fileName, token,proxyip,proxyport)
        val filePath = AokeDownloadUtils.downloadAokeXls(rqxlsurl, fileName, token!!)
        val xlsFile = File(filePath)
        //文件不存在则返回
        if (!xlsFile.exists()) {
            return
        }
        val workbook: Workbook = ExcelReader().getWorkbook(filePath)
        //默认取第一个
        val sheet = workbook.worksheets.get(0)

        val rows = sheet.rows.toList()
        val resultList = mutableListOf<BodanPeilv>()

        for (index in 5..rows.size - 1) {
            val curRow = rows.get(index)
            //当前行让球数
            val bodan = BodanPeilv().apply {
                this.matchCode = real500Match.matchCode!!
                this.matchIdx = real500Match.matchIdx
                this.matchTeam = real500Match.matchTeam
                this.matchTime = real500Match.matchTime
                this.matchType = real500Match.matchType
                this.matchDate = real500Match.matchDate

                this.company = curRow.getCellAt(2).`data$`.toString()
                this.bd10 = getObjtoDouble(curRow.getCellAt(3).`data$`)
                this.bd20 = getObjtoDouble(curRow.getCellAt(4).`data$`)
                this.bd21 = getObjtoDouble(curRow.getCellAt(5).`data$`)
                this.bd30 = getObjtoDouble(curRow.getCellAt(6).`data$`)
                this.bd31 = getObjtoDouble(curRow.getCellAt(7).`data$`)
                this.bd32 = getObjtoDouble(curRow.getCellAt(8).`data$`)
                this.bd40 = getObjtoDouble(curRow.getCellAt(9).`data$`)
                this.bd41 = getObjtoDouble(curRow.getCellAt(10).`data$`)
                this.bd42 = getObjtoDouble(curRow.getCellAt(11).`data$`)
                this.bd00 = getObjtoDouble(curRow.getCellAt(13).`data$`)
                this.bd11 = getObjtoDouble(curRow.getCellAt(14).`data$`)
                this.bd22 = getObjtoDouble(curRow.getCellAt(15).`data$`)
                this.bd33 = getObjtoDouble(curRow.getCellAt(16).`data$`)
                this.bd44 = getObjtoDouble(curRow.getCellAt(17).`data$`)
                this.bd24 = getObjtoDouble(curRow.getCellAt(19).`data$`)
                this.bd14 = getObjtoDouble(curRow.getCellAt(20).`data$`)
                this.bd04 = getObjtoDouble(curRow.getCellAt(21).`data$`)
                this.bd23 = getObjtoDouble(curRow.getCellAt(22).`data$`)
                this.bd13 = getObjtoDouble(curRow.getCellAt(23).`data$`)
                this.bd03 = getObjtoDouble(curRow.getCellAt(24).`data$`)
                this.bd12 = getObjtoDouble(curRow.getCellAt(25).`data$`)
                this.bd02 = getObjtoDouble(curRow.getCellAt(26).`data$`)
                this.bd01 = getObjtoDouble(curRow.getCellAt(27).`data$`)
                this.rateSeq = rate_seq + 1
            }
            resultList.add(bodan)
        }


        bodanPeilvRepository.saveAll<BodanPeilv>(resultList)
    }


    /**
     * 下载比赛并只下载让球数据
     */
    fun downloadRangqiumatch() {
        log.info("========================下载让球比赛列表=========================")

        //获取代理IP
        //val proxyip =  redisTemplate.opsForValue().get("proxyip")
        //val proxyport= redisTemplate.opsForValue().get("proxyport").toInt()
        val zhuye = "https://jingcai.okooo.com"
        //val zhuyeDoc = AokeDownloadUtils.jsoupConnect(zhuye,proxyip,proxyport)
        val zhuyeDoc = AokeDownloadUtils.jsoupConnect(zhuye)
        val allMatchList = zhuyeDoc.select("div[class=touzhu_1]")
        val matchList = mutableListOf<MatchList>()
        if (allMatchList.size > 0) {
            allMatchList.forEach { matchElement ->
                val matchId = matchElement.attr("data-mid")
                val matchIdx = matchElement.attr("data-ordercn")
                val teamZhu = matchElement.select("div[class=zhum fff hui_colo]")[0].text()
                val teamKe = matchElement.select("div[class=zhum fff hui_colo]")[1].text()
                //获取比赛信息
                val match = MatchList().apply {
                    this.cid = "1"
                    this.createDate = Date()
                    this.matchCode = matchId.toInt()
                    this.matchIdx = SimpleDateFormat("yyyyMMdd").format(Date()) + " $matchIdx"
                    this.matchTeam =
                            "%" + getTeamName(teamZhu).trim().substring(0, 1) + "%VS%" + getTeamName(teamKe).trim()
                                    .substring(0, 1) + "%"
                    //暂存比赛Team完整版，不进入存储环节
                    this.matchType = teamZhu.trim() + "VS" + teamKe.trim()
                }
                matchList.add(match)
            }

            //不存储
            //matchListService.save(matchList)
            matchList.forEach {
                //500比赛信息
                val real500Match = matchListService.findTopByMatchTeamLikeAndMatchIdxLikeOrderByIdDesc(
                        it.matchTeam,
                        it.matchIdx
                )
                //查询昨天是否包含，如果昨天也不包含再报错
                val realLast500Match = matchListService.findTopByMatchTeamLikeAndMatchIdxLike(
                        it.matchTeam,
                        SimpleDateFormat("yyyyMMdd").format(Date().minus(1)) + "%"
                )



                if (real500Match == null && realLast500Match == null) {
                    log.info("【警告】当前比赛查询不到，需要人工干预：" + it.matchType)
                }

                real500Match?.let { match ->
                    val matchTime2 = getYear() + "-" + match.matchTime


                    //比赛时间为两天才下载。
                    if (DateUtils.addDays(Date(), 2).before(dateToStamp(matchTime2)) && matchList.size > 20) {
                        log.info("======让球下载====开赛时间大于两天，暂不下载-${match.matchIdx}===" + match.matchTeam + "-----" + matchTime2)
                    } else {
                        if (!Date().after(dateToStamp(matchTime2))) {
                            //比赛开始前才下载,,等明天再移走。比赛结束后不在下载。
                            //log.info("下载澳客让球：" + match.matchTeam)
                            //TODO 测试阶段，暂时关闭让球，测试波胆数据下载
                            this.downLoadRqouzhi(it.matchCode!!, match)
                            //下载比赛波胆数据
                            //this.downloadBodan(it.matchCode!!, match)
                            //下载比赛半全场数据

                        }
                    }


                }
            }
        }
    }

    //=============================下载胜负彩==========================================
    /**
     * 下载比赛并只下载让球数据
     */
    fun downloadSfcRangqiumatch(cq: String) {
        log.info("========================下载让球比赛列表=========================")
        val zhuye = "https://www.okooo.com/zucai/" + cq
        //val zhuyeDoc = AokeDownloadUtils.jsoupConnect(zhuye,proxyip,proxyport)
        val zhuyeDoc = AokeDownloadUtils.jsoupConnect(zhuye)
        var allMatchList = zhuyeDoc.select("tr[class=alltrObj  endMacthObj]")
        if (allMatchList.isEmpty()) {
            allMatchList = zhuyeDoc.select("tr[class=alltrObj ]")
        }
        if (allMatchList.isEmpty()) {
            allMatchList = zhuyeDoc.select("tr[class=alltrObj]")
        }
        val matchList = mutableListOf<MatchList>()
        if (allMatchList.size > 0) {
            //查询所有比赛
            val okooMatchCodeList = zhuyeDoc.getElementById("MatchIDArray")
            println()
            val matchcodeArrays = okooMatchCodeList.attr("value").split(",")
            allMatchList.forEachIndexed { index, matchElement ->
                val matchIdx = matchElement.attr("data-ordercn")
                val teamZhu = matchElement.select("span[class=homenameobj homename]")[0].text()
                val teamKe = matchElement.select("span[class=awaynameobj awayname]")[0].text()
                //获取比赛信息
                val match = MatchList().apply {
                    this.cid = "1"
                    this.createDate = Date()
                    this.matchCode = matchcodeArrays.get(index).toInt()
                    this.matchIdx = SimpleDateFormat("yyyyMMdd").format(Date()) + " $matchIdx"
                    this.matchTeam =
                            "%" + getTeamName(teamZhu).trim().substring(0, 1) + "%VS%" + getTeamName(teamKe).trim()
                                    .substring(0, 1) + "%"
                    //暂存比赛Team完整版，不进入存储环节
                    this.matchType = teamZhu.trim() + "VS" + teamKe.trim()

                }
                matchList.add(match)
            }
            //不存储
            //matchListService.save(matchList)
            matchList.forEach {
                //500比赛信息，与500查询比赛对应信息
                val real500Match = sfcOuzhiService.getMatch(it.matchTeam)
                if (real500Match == null) {
                    log.info("【警告】当前比赛查询不到，需要人工干预：" + it.matchType)
                    return@forEach
                }
                val jingcaiMatch = matchListService.findTopByMatchCode(real500Match?.matchCode!!.toInt())
                if (jingcaiMatch != null) {
                    println("===当前【胜负彩让球】-${jingcaiMatch.matchIdx}===在竞彩中已下载，跳过=====${jingcaiMatch.matchTeam}")
                    return@forEach
                }

                real500Match?.let { match ->
                    val matchTime2 = getYear() + "-" + match.matchTime
                    //比赛时间为两天才下载。
                    if (DateUtils.addDays(Date(), 2).before(dateToStamp(matchTime2)) && matchList.size > 20) {
                        log.info("======让球下载====开赛时间大于两天，暂不下载-${match.matchIdx}===" + match.matchTeam + "-----" + matchTime2)
                    } else {
                        if (!Date().after(dateToStamp(matchTime2))) {
                            //比赛开始前才下载,,等明天再移走。比赛结束后不在下载。
                            //TODO 测试阶段，暂时关闭让球，测试波胆数据下载
                            this.downLoadSfcRqouzhi(it.matchCode!!, match)
                        }
                    }
                }
            }
        }
    }


    fun downLoadSfcRqouzhi(matchCode: Int, real500Match: SfcOuzhi) {
        Thread.sleep(5000)
        log.info("========================下载【胜负彩-让球】比赛$matchCode-让球欧指${real500Match.matchTeam}--${real500Match.matchIdx}=========================")
        val rate_seq = sfcOuzhiService.getMaxRateSeq(real500Match.matchCode) ?: 1
        //下载文档
        val rqxlsurl = "https://www.okooo.com/soccer/match/$matchCode/hodds/download/"
        val fileName = "$matchCode-" + SimpleDateFormat("yyyyMMddHHmmss").format(Date()) + ".xls"
        //传入token
        val token = redisTemplate.opsForValue().get("aoketoken")

        //开始下载
        val filePath = AokeDownloadUtils.downloadAokeXls(rqxlsurl, fileName, token!!)
        val xlsFile = File(filePath)
        //文件不存在则返回
        if (!xlsFile.exists()) {
            return
        }
        //威廉希尔让球数
        var jcRangqiuNum = 0.0
        //根据赔率自动判断让球数
        if (real500Match.oddsWin >= real500Match.oddsLose) {
            jcRangqiuNum = 1.0
        } else {
            jcRangqiuNum = -1.0
        }

        val workbook: Workbook = ExcelReader().getWorkbook(filePath)
        //默认取第一个
        val sheet = workbook.worksheets.get(0)

        val rows = sheet.rows.toList()
        val resultList = mutableListOf<SfcRangQiuZhi>()

        var prob_sum_win = 0.00;
        var prob_sum_draw = 0.00;
        var prob_sum_lose = 0.00;
        var prob_cout = 0;


        var frq_prob_sum_win = 0.00;
        var frq_prob_sum_draw = 0.00;
        var frq_prob_sum_lose = 0.00;
        var frq_prob_cout = 0;

        for (index in 5..rows.size - 1) {
            val curRow = rows.get(index)
            //当前行让球数
            val curRqs = curRow.getCellAt(3).data.toString().toDouble()
            //设定威廉希尔为让球方

            if ("单场官方".equals(curRow.getCellAt(2).data.toString())) {
                continue
            }
            //排除错误数据
            if ("Stanleybet".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            if ("Veikkaus".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            if ("必发".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            if ("NetBet".equals(companyFormat(curRow.getCellAt(2).data.toString()))) {
                continue
            }
            val rqOuzhiObj = SfcRangQiuZhi().apply {
                this.rangNum = curRqs
                //只找竞彩让球数据
                this.company = companyFormat(curRow.getCellAt(2).data.toString())
                this.matchCode = real500Match.matchCode
                this.matchIdx = real500Match.matchIdx
                this.matchTeam = real500Match.matchTeam
                this.matchTime = real500Match.matchTime
                this.matchType = real500Match.matchType
                this.matchDate = real500Match.matchDate
                this.oddsWin = curRow.getCellAt(7).data.toString().toDouble()
                this.oddsDraw = curRow.getCellAt(8).data.toString().toDouble()
                this.oddsLose = curRow.getCellAt(9).data.toString().toDouble()

                this.probWin = "" + curRow.getCellAt(10).data.toString()
                this.probDraw = "" + curRow.getCellAt(11).data.toString()
                this.probLose = "" + curRow.getCellAt(12).data.toString()
                //凯莉值计算方式：用市场平均的概率乘以某一家公司的赔率，此处暂时不存，重新计算。
                this.returnRates = "" + curRow.getCellAt(16).data.toString().toDouble() * 100
                this.rateSeq = rate_seq + 1
            }
            resultList.add(rqOuzhiObj)
        }
        //进行数据清洗。将非竞彩让球的数据进行删除
        val it = resultList.iterator()
        while (it.hasNext()) {
            val dqit = it.next();
            if (dqit.rangNum.absoluteValue != jcRangqiuNum.absoluteValue) {
                it.remove()
            } else {
                //计算两轮数据,第一轮为等于竞猜让球，第二轮为反让球
                if (dqit.rangNum == jcRangqiuNum) {
                    prob_sum_win += dqit.probWin.toDouble()
                    prob_sum_draw += dqit.probDraw.toDouble()
                    prob_sum_lose += dqit.probLose.toDouble()
                    prob_cout += 1;
                } else if (dqit.rangNum == -jcRangqiuNum) {
                    frq_prob_sum_win += dqit.probWin.toDouble()
                    frq_prob_sum_draw += dqit.probDraw.toDouble()
                    frq_prob_sum_lose += dqit.probLose.toDouble()
                    frq_prob_cout += 1
                }
            }
        }
        resultList.forEach {
            //等于竞猜让球用竞猜让球进行计算，否则用反让球计算
            if (it.rangNum == jcRangqiuNum) {
                it.klWin = NumberUtil.divideDouble2(prob_sum_win.div(prob_cout).times(it.oddsWin), 100.0)
                it.klDraw = NumberUtil.divideDouble2(prob_sum_draw.div(prob_cout).times(it.oddsDraw), 100.0)
                it.klLose = NumberUtil.divideDouble2(prob_sum_lose.div(prob_cout).times(it.oddsLose), 100.0)
            } else if (it.rangNum == -jcRangqiuNum) {
                it.klWin = NumberUtil.divideDouble2(frq_prob_sum_win.div(frq_prob_cout).times(it.oddsWin), 100.0)
                it.klDraw = NumberUtil.divideDouble2(frq_prob_sum_draw.div(frq_prob_cout).times(it.oddsDraw), 100.0)
                it.klLose = NumberUtil.divideDouble2(frq_prob_sum_lose.div(frq_prob_cout).times(it.oddsLose), 100.0)
            }
        }
        sfcRangQiuZhiService.saveAll<SfcRangQiuZhi>(resultList)
    }


    //企业信息转换
    fun companyFormat(company: String): String {
        val map = mapOf<String, String>(
                "竞彩官方" to "竞彩官方",
                "威廉.希尔" to "威廉希尔",
                "立博" to "立博",
                "Bet365" to "Bet365",
                "Interwetten" to "Interwetten",
                "SNAI" to "SNAI",
                "bwin" to "Bwin",
                "香港马会" to "香港马会",
                "伟德国际" to "伟德",
                "易胜博" to "易胜博",
                "Unibet" to "Unibet (优胜客)",
                "博天堂" to "SportingBet (博天堂)",
                "必发" to "必发",
                "澳门彩票" to "澳门",
                "Coral" to "Coral",
                "Skybet" to "Skybet",
                "STS" to "STS",
                "Sweden" to "Sweden",
                "Mansion 88" to "Mansion88 (明升)",
                "利记" to "利记",
                "10Bet" to "10BET",
                "12bet.com" to "12BET (壹貳博)",
                "18Bet" to "18Bet",
                "1xbet" to "1xBet",
                "bet-at-home" to "Bet-at-home",
                "betcity" to "Betcity",
                "Betfair ES" to "Betfair ES Sportsbook",
                "Betfair UK" to "Betfair UK Sportsbook",
                "Betfair Exchange" to "Betfair SB",
                "Betfred" to "Betfred (博发)",
                "BetssonSportsb" to "Betsson Sportsbook",
                "better.it" to "Better.it",
                "Betway" to "Betway(必威)",
                "bwin.es" to "Bwin.es",
                "BWin.fr" to "Bwin.fr",
                "Dafabet" to "Dafabet (大发)",
                "Fortuna" to "IFortuna.eu",
                "francepari" to "France-pari.fr",
                "iFortuna.eu" to "IFortuna.eu",
                "iFortuna.sk" to "IFortuna.sk",
                "Gioco.it" to "Giocodigitale.it",
                "interwetten.es" to "Interwetten.es",
                "Intralot" to "Intralot (因特拉洛)",
                "Marathonbet" to "Marathon(马博)",
                "NetBet" to "Netbet.fr",
                "Pinnacle" to "Pinnacle平博",
                "SB" to "SBG Global",
                "wewbet" to "Wewbet (盈禾)",
                "Winamax.fr" to "Winamax",
                "stoiximan" to "Stoiximan"
        )

        if (map.get(company) != null) {
            return map.get(company)!!
        }
        return company
    }


    //okoo->500
    fun getTeamName(teamName: String): String {
        val map = mapOf<String, String>(
                "葡萄牙体育" to "里斯本",
                "克维伊" to "奎维利",
                "西联" to "西部联",
                "布里斯托" to " 布城",
                "阿尔梅里亚" to "阿梅里亚",
                "巴拉多利德" to "巴利亚",
                "�~卡斯托" to "纽喷射",
                "国际城" to "圣胡安城际",
                "弗利特伍德" to "福利特",
                "AEK拉纳卡" to "拉尔纳",
                "凯泽斯劳滕" to "凯泽",
                "桑德豪森" to "桑德豪",
                "费耶诺德" to "费耶诺",
                "顿矿工" to "矿工",
                "佐加顿斯" to "佐加顿",
                "波兹南" to "波兹南",
                "1" to "2"
        )

        if (map.get(teamName) != null) {
            return map.get(teamName).toString()
        }

        return teamName
    }

    fun getObjtoDouble(o: String): Double {
        if (StringUtils.isNotBlank(o.toString())) {
            return o.toString().replace(",", "").toDouble()
        }
        return 0.00
    }
}
//
//fun main() {
//
//}
















