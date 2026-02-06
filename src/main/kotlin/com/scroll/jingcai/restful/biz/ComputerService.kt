package com.scroll.jingcai.restful.biz

import com.alibaba.fastjson.JSON
import com.psjy.api.exception.SimpleException
import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.Result
import com.scroll.jingcai.restful.schedule.DownloadUtils
import com.scroll.jingcai.restful.utils.NumberUtil
import com.scroll.jingcai.restful.utils.dateToStamp
import com.scroll.jingcai.restful.utils.getWeekDay
import com.scroll.jingcai.restful.utils.getYear
import org.apache.commons.lang3.time.DateUtils
import org.jsoup.UncheckedIOException
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.net.SocketTimeoutException
import java.text.SimpleDateFormat
import java.util.*
import java.util.stream.Collectors
import kotlin.math.absoluteValue

interface ComputerService {

    /**
     *  开始计算结果,传入结果批次参数
     *  matchTime:08-22
     *  year:2018年
     */
    fun computerResult(resultNo: String, matchIdx: String): MutableList<Map<String, String>>

    fun pipei(matchCode: String): MutableList<Map<String, String>>

    //热度计算
    fun rdcomputer(matchCode: String): Map<String, String>

    //获取即时凯莉
    fun getJskl(matchCode: String): MutableList<Map<String, String>>
    fun getrqJskl(matchCode: String): MutableList<Map<String, String>>

    //计算制定公司群体的凯莉值
    fun computerKl(matchCode: String): MutableList<MutableMap<String, String>>

    //交叉盘统计
    fun jiaochapan(matchIdx: String): MutableMap<String, MutableList<MutableList<Map<String, String>>>>

}


@Service
class ComputerServiceImpl(
        private var resultService: ResultService,
        private var ouzhiService: OuzhiService,
        private var otherService: OtherService,
        private var companyService: CompanyService,
        private var newComputerService: NewComputerService,
        private var matchResultService: MatchResultService,
        private var rangQiuZhiService: RangQiuZhiService
) : ComputerService {

    /**
     * 获取即时凯莉
     */
//    override fun getJskl(matchCode: String): MutableList<Map<String, String>> {
//
//        val resultList = mutableListOf<Map<String, String>>()
//
//        var pageDoc = DownloadUtils.jsoupConnect("http://odds.500.com/fenxi1/json/ouzhi.php?fid=970089&cid=217&r=1&time=2021-06-20+13%3A45%3A00&type=kelly")
//
//
//        return resultList;
//    }


        override fun getJskl(matchCode: String): MutableList<Map<String, String>> {
        val companyList = companyService.findByIsshow("1")
        val resultList = mutableListOf<Map<String, String>>()
        companyList.forEach {
            val klUrl = "http://odds.500.com/fenxi1/json/ouzhi.php?fid=${matchCode}&cid=${it.companyid}&r=1&type=kelly"
            val plUrl = "http://odds.500.com/fenxi1/json/ouzhi.php?fid=${matchCode}&cid=${it.companyid}&r=1&type=europe"
            val klDoc = DownloadUtils.jsoupConnectResponse(klUrl)
            val plDoc = DownloadUtils.jsoupConnectResponse(plUrl)
            var list: List<List<*>>
            var pllist: List<List<*>>
            try {
                list = JSON.parse(klDoc.body()) as List<List<*>>
                pllist = JSON.parse(plDoc.body()) as List<List<*>>
            } catch (e: SocketTimeoutException) {
                list = JSON.parse(klDoc.body()) as List<List<*>>
                pllist = JSON.parse(plDoc.body()) as List<List<*>>
            } catch (e: UncheckedIOException) {
                e.printStackTrace()
                return@forEach
            }

            if (list.isNotEmpty() && pllist.isNotEmpty()) {
                resultList.add(mapOf(
                        "company" to it.company,
                        "pl_sheng" to pllist.get(0)[0].toString(),
                        "pl_ping" to pllist.get(0)[1].toString(),
                        "pl_fu" to pllist.get(0)[2].toString(),
                        "return_rates" to pllist.get(0)[3].toString(),
                        "sheng_kl" to list.get(0)[0].toString(),
                        "ping_kl" to list.get(0)[1].toString(),
                        "fu_kl" to list.get(0)[2].toString(),
                        "last_date" to list.get(0)[3].toString()
                ))
            }

        }

        return resultList
    }
    override fun getrqJskl(matchCode: String): MutableList<Map<String, String>> {
        val companyList = companyService.findByIsshow("1")
        val resultList = mutableListOf<Map<String, String>>()

        val klUrl = "http://odds.500.com/fenxi1/rangqiu.php?id=${matchCode}&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1&lot=jczq"

        companyList.forEach {
            //http://odds.500.com/fenxi1/rangqiu.php?id=793975&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1&lot=all

            val plUrl = "http://odds.500.com/fenxi1/json/ouzhi.php?fid=${matchCode}&cid=${it.companyid}&r=1&type=europe"
            val klDoc = DownloadUtils.jsoupConnectResponse(klUrl)
            val plDoc = DownloadUtils.jsoupConnectResponse(plUrl)
            var list: List<List<*>>
            var pllist: List<List<*>>
            try {
                list = JSON.parse(klDoc.body()) as List<List<*>>
                pllist = JSON.parse(plDoc.body()) as List<List<*>>
            } catch (e: SocketTimeoutException) {
                list = JSON.parse(klDoc.body()) as List<List<*>>
                pllist = JSON.parse(plDoc.body()) as List<List<*>>
            } catch (e: UncheckedIOException) {
                e.printStackTrace()
                return@forEach
            }

            if (list.isNotEmpty() && pllist.isNotEmpty()) {
                resultList.add(mapOf(
                        "company" to it.company,
                        "pl_sheng" to pllist.get(0)[0].toString(),
                        "pl_ping" to pllist.get(0)[1].toString(),
                        "pl_fu" to pllist.get(0)[2].toString(),
                        "return_rates" to pllist.get(0)[3].toString(),
                        "sheng_kl" to list.get(0)[0].toString(),
                        "ping_kl" to list.get(0)[1].toString(),
                        "fu_kl" to list.get(0)[2].toString(),
                        "last_date" to list.get(0)[3].toString()
                ))
            }

        }

        return resultList
    }

    override fun computerKl(matchCode: String): MutableList<MutableMap<String, String>> {
        val companyList = companyService.findByKltjshow("1")
        val resultList = mutableListOf<MutableMap<String, String>>()
        companyList.forEach {
            val klUrl = "http://odds.500.com/fenxi1/json/ouzhi.php?fid=${matchCode}&cid=${it.companyid}&r=1&type=kelly"
            val plUrl = "http://odds.500.com/fenxi1/json/ouzhi.php?fid=${matchCode}&cid=${it.companyid}&r=1&type=europe"
            val klDoc = DownloadUtils.jsoupConnectResponse(klUrl)
            val plDoc = DownloadUtils.jsoupConnectResponse(plUrl)
            var list: List<List<*>>
            var pllist: List<List<*>>
            try {
                list = JSON.parse(klDoc.body()) as List<List<*>>
                pllist = JSON.parse(plDoc.body()) as List<List<*>>
            } catch (e: SocketTimeoutException) {
                list = JSON.parse(klDoc.body()) as List<List<*>>
                pllist = JSON.parse(plDoc.body()) as List<List<*>>
            } catch (e: UncheckedIOException) {
                e.printStackTrace()
                return@forEach
            }

            if (list.isNotEmpty() && pllist.isNotEmpty()) {
                resultList.add(mutableMapOf(
                        "company" to it.company,
                        "pl_sheng" to pllist.get(0)[0].toString(),
                        "pl_ping" to pllist.get(0)[1].toString(),
                        "pl_fu" to pllist.get(0)[2].toString(),
                        "return_rates" to pllist.get(0)[3].toString(),
                        //"sheng_kl" to list.get(0)[0].toString(),
                        //"ping_kl" to list.get(0)[1].toString(),
                        //"fu_kl" to list.get(0)[2].toString(),
                        "last_date" to list.get(0)[3].toString()
                ))
            }
        }

        //赔率平均值
        var avgSheng: Double = 0.0
        var avgPing: Double = 0.0
        var avgFu: Double = 0.0

        //赔率综合
        var allSheng: Double = 0.0
        var allPing: Double = 0.0
        var allFu: Double = 0.0


        resultList.forEach {
            allSheng = +it.get("pl_sheng")!!.toDouble()
            allPing = +it.get("pl_ping")!!.toDouble()
            allFu = +it.get("pl_fu")!!.toDouble()

            it.put("gl_sheng", "${1.div(it.get("pl_sheng")!!.toDouble())}")
        }
        avgSheng = allSheng.div(resultList.size)
        avgPing = allPing.div(resultList.size)
        avgFu = allFu.div(resultList.size)

        //NumberUtil.formatDouble2Num
        resultList.forEach {
            it.put("sheng_kl", NumberUtil.formatDouble2Num(0.00).toString())
        }


        return resultList
    }


    override fun rdcomputer(matchCode: String): Map<String, String> {
        val jishiReq = ouzhiService.getMaxRateSeq(matchCode.toInt()) ?: 1
        val oupeiList = ouzhiService.findByMatchCodeAndRateSeq(matchCode.toInt(), jishiReq)


        var allcount = 0
        var allcount_sheng = 0
        var allcount_ping = 0
        var allcount_fu = 0
        oupeiList.forEach {
            val away_awayDateString = "http://odds.500.com/fenxi1/json/ouzhi.php?fid=${it.matchCode}&cid=${it.cid}&r=1&type=europe"
            val away_awayDateDoc = DownloadUtils.jsoupConnectResponse(away_awayDateString)
            var list: List<List<*>>
            try {
                list = JSON.parse(away_awayDateDoc.body()) as List<List<*>>
            } catch (e: SocketTimeoutException) {
                list = JSON.parse(away_awayDateDoc.body()) as List<List<*>>
            } catch (e: UncheckedIOException) {
                //list = JSON.parse(away_awayDateDoc.body()) as List<List<*>>
                return mapOf()
            }

            var sheng_count_jia = 0
            var sheng_count_jian = 0
            var ping_count_jia = 0
            var ping_count_jian = 0
            var fu_count_jia = 0
            var fu_count_jian = 0
            //println(list)
            list.forEach {
                if (it[5] == 1) {
                    sheng_count_jia++
                } else if (it[5] == -1) {
                    sheng_count_jian++
                }
                if (it[6] == 1) {
                    ping_count_jia++
                } else if (it[6] == -1) {
                    ping_count_jian++
                }
                if (it[7] == 1) {
                    fu_count_jia++
                } else if (it[7] == -1) {
                    fu_count_jian++
                }
            }

            if (list.size > 10) {
                allcount += list.size
                allcount_sheng += sheng_count_jia + sheng_count_jian
                allcount_ping += ping_count_jia + ping_count_jian
                allcount_fu += fu_count_jia + fu_count_jian
            }

            if (list.size > 11150) {
                println("【${it.company}调整次数】：" + list.size)
                println("【胜】赔率上调次数：" + sheng_count_jia)
                println("【胜】赔率下调次数：" + sheng_count_jian)
                println("【胜】赔率调节总和：${sheng_count_jia + sheng_count_jian}")
                println("==========================")
                println("【平】赔率上调次数：" + ping_count_jia)
                println("【平】赔率下调次数：" + ping_count_jian)
                println("【平】赔率调节总和：${ping_count_jia + ping_count_jian}")
                println("==========================")
                println("【负】赔率上调次数：" + fu_count_jia)
                println("【负】赔率下调次数：" + fu_count_jian)
                println("【负】赔率调节总和：${fu_count_jia + fu_count_jian}")
                println(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>")
            }
            println("${it.company}计算完成")
        }


        return mapOf(
                "比赛名称" to "${oupeiList[0].matchIdx}--${oupeiList[0].matchTeam}",
                "总调整次数" to "${allcount}",
                "【胜】调整次数" to "${allcount_sheng}",
                "【平】调整次数" to "${allcount_ping}",
                "【负】调整次数" to "${allcount_fu}"
        )
    }

    public var tmp_lisan = 104.5
    public var rq_tmp_lisan = 104.5
    //关闭前40算法，采用重点公司结果集算法，2021-07-15
    //public var tmp_top = 40

    override fun computerResult(resultNo: String, matchIdx: String): MutableList<Map<String, String>> {
        //查询该场次是否已经计算
        if (resultService.findByResultNo(resultNo).isNotEmpty()) {
            //计算则返回
            throw SimpleException("999", "该批次已经运行！")
        }
        val resultList = mutableListOf<Map<String, String>>()
        otherService.putMatchByMatchIdx(matchIdx, getWeekDay(matchIdx))
        //查询所有比赛
        val matches = otherService.queryMatchByMatchIdxNocache(matchIdx)

        matches.forEach {
            Thread(Runnable {
                // 回款处理
                computerMatch(it, resultNo)?.let {
                    resultList.add(it)
                }
            }).start()
        }
        println("=======================================计算完成========================================")
        return resultList
    }

    fun computerMatch(it: Map<String, String>, resultNo: String): LinkedHashMap<String, String>? {
        val resultMap = linkedMapOf<String, String>()
        matchResultService.findByMatchCode(it.get("match_code")!!)?.let {
            return null
        }
        //统计该场比赛,获取该场比赛值
        //及时最大值
        val jishiReq = ouzhiService.getMaxRateSeq(it.get("match_code")!!.toInt()) ?: 1
        //获取欧赔指数
        val oupeiList = ouzhiService.findByMatchCodeAndRateSeq(it.get("match_code")!!.toInt(), jishiReq)

        //查询所有重点公司,重点公司在统计表中-company表   2021-07-15
        val companyList = companyService.findByKltjshow("1")

//            //最终结果胜平负
        var result_sheng = 0.0
        var result_ping = 0.0
        var result_fu = 0.0

        //TOP40最终结果胜平负
        var top40_result_sheng = 0.0
        var top40_result_ping = 0.0
        var top40_result_fu = 0.0


        //让球公司最终结果胜平负
        var rqgs_result_sheng = 0.0
        var rqgs_result_ping = 0.0
        var rqgs_result_fu = 0.0


        //死水盘最终结果胜平负
        var ssp_result_sheng = 0.0
        var ssp_result_ping = 0.0
        var ssp_result_fu = 0.0


        //凯利值浮动
        var klfudong_sheng = 0.0
        var klfudong_ping = 0.0
        var klfudong_fu = 0.0


        //最大异常凯利
        val maxErrKl_sheng = ouzhiService.getMaxKlWin(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
        val maxErrKl_ping = ouzhiService.getMaxKlDraw(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
        val maxErrKl_fu = ouzhiService.getMaxKlLose(tmp_lisan / 100, jishiReq, it.get("match_code")!!)

        //平均异常凯利
        val avgErrKl_sheng = ouzhiService.getAvgKlWin(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
        val avgErrKl_ping = ouzhiService.getAvgKlDraw(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
        val avgErrKl_fu = ouzhiService.getAvgKlLose(tmp_lisan / 100, jishiReq, it.get("match_code")!!)

        //最终结果入库
        val zuizhongResult = Result()
        zuizhongResult.resultNo = resultNo
        zuizhongResult.matchCode = it.get("match_code")!!
        zuizhongResult.matchTeams = it.get("match_team")!!
        zuizhongResult.matchIdx = it.get("match_idx")!!

        //即时凯利值异常数据结果统计
        zuizhongResult.klAlarmWin = ouzhiService.getCountByKlWinGreaterThanAndRateSeqAndMatchCode(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
        zuizhongResult.klAlarmDraw = ouzhiService.getCountByKlDrawGreaterThanAndRateSeqAndMatchCode(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
        zuizhongResult.klAlarmLose = ouzhiService.getCountByKlLoseGreaterThanAndRateSeqAndMatchCode(tmp_lisan / 100, jishiReq, it.get("match_code")!!)

        //TOP40凯利预警
        var errkl_shengTop40 = 0
        var errkl_pingTop40 = 0
        var errkl_fuTop40 = 0
        //TOP40凯利预警最大值
        var maxErrKl_shengTop40 = 0.0
        var maxErrKl_pingTop40 = 0.0
        var maxErrKl_fuTop40 = 0.0

        //死水盘凯利预警
        var errkl_sheng_ssp = 0
        var errkl_ping_ssp = 0
        var errkl_fu_ssp = 0
        //死水盘凯利预警最大值
        var maxErrKl_sheng_ssp = 0.0
        var maxErrKl_ping_ssp = 0.0
        var maxErrKl_fu_ssp = 0.0

        //让球公司凯利预警
        var errkl_sheng_rqgs = 0
        var errkl_ping_rqgs = 0
        var errkl_fu_rqgs = 0
        //让球公司凯利预警最大值
        var maxErrKl_sheng_rqgs = 0.0
        var maxErrKl_ping_rqgs = 0.0
        var maxErrKl_fu_rqgs = 0.0

        resultMap.put("比赛名称", it.get("match_idx")!! + "-【${it.get("match_team")!!}】")
        resultMap.put("比赛编码", it.get("match_code")!!)
        if(oupeiList.size>0){
            resultMap.put("比赛时间", oupeiList.get(0).matchTime)
            resultMap.put("赛果", matchResultService.findByMatchCode(it.get("match_code")!!)?.scoreDesc ?: "")
            resultMap.put("数据更新时间", SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(oupeiList.get(0).createDate))
            //判断比赛时间

        }else{
            println("当前数据异常"+it.get("match_code")+"rateseq-->"+jishiReq)
        }
        val matchTime = getYear() + "-" + oupeiList.get(0).matchTime
        //比赛开始后不计算
        if (DateUtils.addMinutes(Date(), -60).after(dateToStamp(matchTime))) {
            return null
        }
        //比赛时间超过24小时不予计算11-01 > 10-31,不予计算   1104<1104 10点
//        if (DateUtils.addDays(Date(), 1).before(dateToStamp(matchTime))) {
//            return null
//        }


        if ((zuizhongResult.klAlarmWin + zuizhongResult.klAlarmDraw + zuizhongResult.klAlarmLose) > 0) {
            var jishiKlAlarm = ""
            if (zuizhongResult.klAlarmWin > 0) {
                jishiKlAlarm += "【胜：${zuizhongResult.klAlarmWin}家，最大值：${maxErrKl_sheng?.times(100)?.toInt()}，平均值：${NumberUtil.formatDouble2Num(avgErrKl_sheng?.times(100))}】，"
            }
            if (zuizhongResult.klAlarmDraw > 0) {
                jishiKlAlarm += "【平：${zuizhongResult.klAlarmDraw}家，最大值：${maxErrKl_ping?.times(100)?.toInt()}，平均值：${NumberUtil.formatDouble2Num(avgErrKl_ping?.times(100))}】，"
            }

            if (zuizhongResult.klAlarmLose > 0) {
                jishiKlAlarm += "【负：${zuizhongResult.klAlarmLose}家，最大值：${maxErrKl_fu?.times(100)?.toInt()}，平均值：${NumberUtil.formatDouble2Num(avgErrKl_fu?.times(100))}】，"
            }
            resultMap.put("【凯利值预警提醒】超过${tmp_lisan}的凯利统计", jishiKlAlarm)
            zuizhongResult.klAlarmDesc = jishiKlAlarm
        }

        //===================开始计算=======================
        oupeiList.forEachIndexed { index, ouzhi ->
            //获取官方数据
            if (ouzhi.company == "竞彩官方") {
                zuizhongResult.jcplWin = ouzhi.oddsWin
                zuizhongResult.jcplDraw = ouzhi.oddsDraw
                zuizhongResult.jcplLose = ouzhi.oddsLose
                resultMap.put("【竞彩赔率】", "胜：${ouzhi.oddsWin}--平：${ouzhi.oddsDraw}--负：${ouzhi.oddsLose}")
            }
            //返还率
            val fanhuanlv = ouzhi.returnRates.replace("%", "")
            //胜-凯利值
            val sheng = BigDecimal(ouzhi.klWin).multiply(BigDecimal("100")).toString()
            //平-凯利值
            val ping = BigDecimal(ouzhi.klDraw).multiply(BigDecimal("100")).toString()
            //负-凯利值
            val fu = BigDecimal(ouzhi.klLose).multiply(BigDecimal("100")).toString()

            var tmp = emptyArray<Double>()

            //计算最接近返还率
            val jiejinfhl_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
            val jiejinfhl_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
            val jiejinfhl_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv))
            //计算数据
            val chartmp = arrayOf(jiejinfhl_sheng.toDouble().absoluteValue, jiejinfhl_ping.toDouble().absoluteValue, jiejinfhl_fu.toDouble().absoluteValue)
            chartmp.sort()

            val minRateSeq = ouzhiService.getMinRateSeq(ouzhi.matchCode) ?: 0

            //获取该公司该场比赛的初始数据
            val chushi_oupeilist = ouzhiService.findByMatchCodeAndRateSeqAndCompany(ouzhi.matchCode, minRateSeq, ouzhi.company)

            //============================僵尸公司数据记录========================================
            //判断是否是死水盘
            var sspFlag = false
            if (chushi_oupeilist.isNotEmpty()) {
                val chushi_oupei = chushi_oupeilist[0]

                chushi_oupei.also {
                    if (chushi_oupei.oddsDraw == ouzhi.oddsDraw && chushi_oupei.oddsWin == ouzhi.oddsWin && chushi_oupei.oddsLose == ouzhi.oddsLose) {
                        sspFlag = true
                        //return@forEachIndexed
                    }
                }
            }
            //============================僵尸公司数据记录END========================================

            //============================让球公司数据记录START==========================================
            var rqgsflag = false
            if (rangQiuZhiService.findOneByMatchCodeAndCompany(it.get("match_code").toString().toInt(), ouzhi.company).isNotEmpty()) {
                rqgsflag = true
            }
            //============================让球公司数据记录END==========================================

            //凯利值小于离散并且凯利值不得低于返还率的80%
            klfudong_sheng += jiejinfhl_sheng.toDouble().absoluteValue
            klfudong_ping += jiejinfhl_ping.toDouble().absoluteValue
            klfudong_fu += jiejinfhl_fu.toDouble().absoluteValue

            val minQuanzhong = 1.0
            val jiejinQuanzhogn = 1.0

            if (jiejinfhl_sheng.toDouble().absoluteValue == chartmp[0]) {
                result_sheng += jiejinQuanzhogn

                //TOP40计算，现改成重点大公司计算
//                if (index < tmp_top) {
//                    top40_result_sheng += minQuanzhong
//                }
                if ( companyList.stream().filter{it.company.equals(ouzhi.company)}.count()>0) {
                    top40_result_sheng += jiejinQuanzhogn
                }
                if (sspFlag) {
                    ssp_result_sheng += jiejinQuanzhogn
                }
                if (rqgsflag) {
                    rqgs_result_sheng += jiejinQuanzhogn
                }
            }
            if (jiejinfhl_ping.toDouble().absoluteValue == chartmp[0]) {
                result_ping += jiejinQuanzhogn
//                if (index < tmp_top) {
//                    top40_result_ping += minQuanzhong
//                }
                if ( companyList.stream().filter{it.company.equals(ouzhi.company)}.count()>0) {
                    top40_result_ping += jiejinQuanzhogn
                }
                if (sspFlag) {
                    ssp_result_ping += jiejinQuanzhogn
                }
                if (rqgsflag) {
                    rqgs_result_ping += jiejinQuanzhogn
                }
            }
            if (jiejinfhl_fu.toDouble().absoluteValue == chartmp[0]) {
                result_fu += jiejinQuanzhogn
//                if (index < tmp_top) {
//                    top40_result_fu += minQuanzhong
//                }
                if ( companyList.stream().filter{it.company.equals(ouzhi.company)}.count()>0) {
                    top40_result_fu += jiejinQuanzhogn
                }
                if (sspFlag) {
                    ssp_result_fu += jiejinQuanzhogn
                }
                if (rqgsflag) {
                    rqgs_result_fu += jiejinQuanzhogn
                }
            }
            //println("--差值：-胜：${cha_sheng}--平：${cha_ping}--负：${cha_fu}----最小值：${chartmp[0]}")
            //计算最小值
            tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
            tmp.sort()
            if (sheng.toDouble() == tmp[0] && sheng.toDouble() < tmp_lisan) {
                result_sheng += minQuanzhong
//                if (index < tmp_top) {
//                    top40_result_sheng += jiejinQuanzhogn
//                }
                if ( companyList.stream().filter{it.company.equals(ouzhi.company)}.count()>0) {
                    top40_result_sheng += minQuanzhong
                }
                if (sspFlag) {
                    ssp_result_sheng += minQuanzhong
                }
                if (rqgsflag) {
                    rqgs_result_sheng += minQuanzhong
                }
            }
            if (ping.toDouble() == tmp[0] && ping.toDouble() < tmp_lisan) {
                result_ping += minQuanzhong
//                if (index < tmp_top) {
//                    top40_result_ping += jiejinQuanzhogn
//                }
                if ( companyList.stream().filter{it.company.equals(ouzhi.company)}.count()>0) {
                    top40_result_ping += minQuanzhong
                }

                if (sspFlag) {
                    ssp_result_ping += minQuanzhong
                }
                if (rqgsflag) {
                    rqgs_result_ping += minQuanzhong
                }
            }
            if (fu.toDouble() == tmp[0] && fu.toDouble() < tmp_lisan) {
                result_fu += minQuanzhong
//                if (index < tmp_top) {
//                    top40_result_fu += jiejinQuanzhogn
//                }
                if ( companyList.stream().filter{it.company.equals(ouzhi.company)}.count()>0) {
                    top40_result_fu += minQuanzhong
                }

                if (sspFlag) {
                    ssp_result_fu += minQuanzhong
                }
                if (rqgsflag) {
                    rqgs_result_fu += minQuanzhong
                }
            }
            //=======TOP40=凯利预警计算===========
            //if (index < tmp_top) {
            if ( companyList.stream().filter{it.company.equals(ouzhi.company)}.count()>0) {
                if (tmp.isNotEmpty()) {
                    //TOP40计算凯利值异常情况
                    if (sheng.toDouble() > tmp_lisan) {
                        errkl_shengTop40 += 1
                        if (maxErrKl_shengTop40 < sheng.toDouble()) {
                            maxErrKl_shengTop40 = sheng.toDouble()
                        }
                    }
                    if (ping.toDouble() > tmp_lisan) {
                        errkl_pingTop40 += 1
                        if (maxErrKl_pingTop40 < ping.toDouble()) {
                            maxErrKl_pingTop40 = ping.toDouble()
                        }
                    }
                    if (fu.toDouble() > tmp_lisan) {
                        errkl_fuTop40 += 1
                        if (maxErrKl_fuTop40 < fu.toDouble()) {
                            maxErrKl_fuTop40 = fu.toDouble()
                        }
                    }
                }
            }
            //=======死水盘=凯利预警计算===========
            if (sspFlag) {
                if (tmp.isNotEmpty()) {
                    //TOP40计算凯利值异常情况
                    if (sheng.toDouble() > tmp_lisan) {
                        errkl_sheng_ssp += 1
                        if (maxErrKl_sheng_ssp < sheng.toDouble()) {
                            maxErrKl_sheng_ssp = sheng.toDouble()
                        }
                    }
                    if (ping.toDouble() > tmp_lisan) {
                        errkl_ping_ssp += 1
                        if (maxErrKl_ping_ssp < ping.toDouble()) {
                            maxErrKl_ping_ssp = ping.toDouble()
                        }
                    }
                    if (fu.toDouble() > tmp_lisan) {
                        errkl_fu_ssp += 1
                        if (maxErrKl_fu_ssp < fu.toDouble()) {
                            maxErrKl_fu_ssp = fu.toDouble()
                        }
                    }
                }
            }
            //=======让球公司=凯利预警计算===========
            if (rqgsflag) {
                if (tmp.isNotEmpty()) {
                    if (sheng.toDouble() > tmp_lisan) {
                        errkl_sheng_rqgs += 1
                        if (maxErrKl_sheng_rqgs < sheng.toDouble()) {
                            maxErrKl_sheng_rqgs = sheng.toDouble()
                        }
                    }
                    if (ping.toDouble() > tmp_lisan) {
                        errkl_ping_rqgs += 1
                        if (maxErrKl_ping_rqgs < ping.toDouble()) {
                            maxErrKl_ping_rqgs = ping.toDouble()
                        }
                    }
                    if (fu.toDouble() > tmp_lisan) {
                        errkl_fu_rqgs += 1
                        if (maxErrKl_fu_rqgs < fu.toDouble()) {
                            maxErrKl_fu_rqgs = fu.toDouble()
                        }
                    }
                }
            }
            //}
        }
        //===================结束计算=======================
        //最终统计
        val allcount = result_sheng + result_ping + result_fu
        zuizhongResult.zztjWin = result_sheng.toInt()
        zuizhongResult.zztjDraw = result_ping.toInt()
        zuizhongResult.zztjLose = result_fu.toInt()
        zuizhongResult.zztjzbWin = NumberUtil.divideDouble100(result_sheng, allcount)
        zuizhongResult.zztjzbDraw = NumberUtil.divideDouble100(result_ping, allcount)
        zuizhongResult.zztjzbLose = NumberUtil.divideDouble100(result_fu, allcount)

        resultMap.put("【最终统计】", "胜：${result_sheng}--平：${result_ping}--负：${result_fu}")
        resultMap.put("【最终统计占比】", "胜：${zuizhongResult.zztjzbWin}--平：${zuizhongResult.zztjzbDraw}--负：${zuizhongResult.zztjzbLose}")

        resultMap.put("=========================TOP40统计========================", "")
        //TOP40统计预警
        if ((errkl_shengTop40 + errkl_pingTop40 + errkl_fuTop40) > 0) {
            var yujing = ""
            if (errkl_shengTop40 > 0) {
                zuizhongResult.klAlarm40Win = errkl_shengTop40.toInt()
                yujing += "【胜：${errkl_shengTop40.toInt()}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_shengTop40)}】，"
            }

            if (errkl_pingTop40 > 0) {
                zuizhongResult.klAlarm40Draw = errkl_pingTop40
                yujing += "【平：${errkl_pingTop40.toInt()}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_pingTop40)}】，"
            }

            if (errkl_fuTop40 > 0) {
                zuizhongResult.klAlarm40Lose = errkl_fuTop40
                yujing += "【负：${errkl_fuTop40}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_fuTop40)}】，"
            }

            resultMap.put("【TOP40凯利值预警提醒】超过${tmp_lisan}的凯利统计", yujing)
            zuizhongResult.klAlarm40Desc = yujing
        }
        //TOP40最终统计
        val top40_allcount = top40_result_sheng + top40_result_ping + top40_result_fu
        zuizhongResult.zztj40Win = top40_result_sheng.toInt()
        zuizhongResult.zztj40Draw = top40_result_ping.toInt()
        zuizhongResult.zztj40Lose = top40_result_fu.toInt()

        zuizhongResult.zztjzb40Win = NumberUtil.divideDouble100(top40_result_sheng, top40_allcount)
        zuizhongResult.zztjzb40Draw = NumberUtil.divideDouble100(top40_result_ping, top40_allcount)
        zuizhongResult.zztjzb40Lose = NumberUtil.divideDouble100(top40_result_fu, top40_allcount)
        resultMap.put("【TOP40最终统计】", "胜：${top40_result_sheng}--平：${top40_result_ping}--负：${top40_result_fu}")
        resultMap.put("【TOP40最终统计占比】", "胜：${zuizhongResult.zztjzb40Win}%--平：${zuizhongResult.zztjzb40Draw}%--负：${zuizhongResult.zztjzb40Lose}%")


        resultMap.put("=========================死水盘公司统计========================", "")
        //死水盘统计预警
        if ((errkl_sheng_ssp + errkl_ping_ssp + errkl_fu_ssp) > 0) {
            var yujing = ""
            if (errkl_sheng_ssp > 0) {
                zuizhongResult.klAlarmSspWin = errkl_sheng_ssp.toInt()
                yujing += "【胜：${errkl_sheng_ssp}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_sheng_ssp)}】，"
            }

            if (errkl_ping_ssp > 0) {
                zuizhongResult.klAlarmSspDraw = errkl_ping_ssp
                yujing += "【平：${errkl_ping_ssp}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_ping_ssp)}】，"
            }

            if (errkl_fu_ssp > 0) {
                zuizhongResult.klAlarmSspLose = errkl_fu_ssp
                yujing += "【负：${errkl_fu_ssp}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_fu_ssp)}】，"
            }

            resultMap.put("【死水盘凯利值预警提醒】超过${tmp_lisan}的凯利统计", yujing)
            zuizhongResult.klAlarmSspDesc = yujing
        }
        //死水盘最终统计
        val ssp_allcount = ssp_result_sheng + ssp_result_ping + ssp_result_fu
        zuizhongResult.zztjSspWin = ssp_result_sheng.toInt()
        zuizhongResult.zztjSspDraw = ssp_result_ping.toInt()
        zuizhongResult.zztjSspLose = ssp_result_fu.toInt()

        if (ssp_allcount > 0) {
            zuizhongResult.zztjzbSspWin = NumberUtil.divideDouble100(ssp_result_sheng, ssp_allcount)
            zuizhongResult.zztjzbSspDraw = NumberUtil.divideDouble100(ssp_result_ping, ssp_allcount)
            zuizhongResult.zztjzbSspLose = NumberUtil.divideDouble100(ssp_result_fu, ssp_allcount)
            resultMap.put("【死水盘最终统计】", "胜：${ssp_result_sheng}--平：${ssp_result_ping}--负：${ssp_result_fu}")
            resultMap.put("【死水盘最终统计占比】", "胜：${zuizhongResult.zztjzbSspWin}%--平：${zuizhongResult.zztjzbSspDraw}%--负：${zuizhongResult.zztjzbSspLose}%")
        }

        resultMap.put("=========================让球公司统计========================", "")
        //统计预警
        if ((errkl_sheng_rqgs + errkl_ping_rqgs + errkl_fu_rqgs) > 0) {
            var yujing = ""
            if (errkl_sheng_rqgs > 0) {
                zuizhongResult.klAlarmRqgsWin = errkl_sheng_rqgs.toInt()
                yujing += "【胜：${errkl_sheng_rqgs}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_sheng_rqgs)}】，"
            }

            if (errkl_ping_rqgs > 0) {
                zuizhongResult.klAlarmRqgsDraw = errkl_ping_rqgs
                yujing += "【平：${errkl_ping_rqgs}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_ping_rqgs)}】，"
            }

            if (errkl_fu_rqgs > 0) {
                zuizhongResult.klAlarmRqgsLose = errkl_fu_rqgs
                yujing += "【负：${errkl_fu_rqgs}家，最大值：${NumberUtil.formatDouble2Num(maxErrKl_fu_rqgs)}】，"
            }

            resultMap.put("【让球公司凯利值预警提醒】超过${tmp_lisan}的凯利统计", yujing)
            zuizhongResult.klAlarmRqgsDesc = yujing
        }
        //死水盘最终统计
        val rqgs_allcount = rqgs_result_sheng + rqgs_result_ping + rqgs_result_fu
        zuizhongResult.zztjRqgsWin = rqgs_result_sheng.toInt()
        zuizhongResult.zztjRqgsDraw = rqgs_result_ping.toInt()
        zuizhongResult.zztjRqgsLose = rqgs_result_fu.toInt()

        if (rqgs_allcount > 0) {
            zuizhongResult.zztjzbRqgsWin = NumberUtil.divideDouble100(rqgs_result_sheng, rqgs_allcount)
            zuizhongResult.zztjzbRqgsDraw = NumberUtil.divideDouble100(rqgs_result_ping, rqgs_allcount)
            zuizhongResult.zztjzbRqgsLose = NumberUtil.divideDouble100(rqgs_result_fu, rqgs_allcount)
            resultMap.put("【让球公司最终统计】", "胜：${rqgs_result_sheng}--平：${rqgs_result_ping}--负：${rqgs_result_fu}")
            resultMap.put("【让球公司最终统计占比】", "胜：${zuizhongResult.zztjzbRqgsWin}%--平：${zuizhongResult.zztjzbRqgsDraw}%--负：${zuizhongResult.zztjzbRqgsLose}%")
        }

        resultMap.put("======================TOP40和百家统计合计=====================", "")
        val hj_allcount = top40_allcount + allcount
        zuizhongResult.total40Win = NumberUtil.formatDouble2Num(NumberUtil.divideDouble100(top40_result_sheng, top40_allcount).plus(NumberUtil.divideDouble100(result_sheng, allcount)))
        zuizhongResult.total40Draw = NumberUtil.formatDouble2Num(NumberUtil.divideDouble100(top40_result_ping, top40_allcount).plus(NumberUtil.divideDouble100(result_ping, allcount)))
        zuizhongResult.total40Lose = NumberUtil.formatDouble2Num(NumberUtil.divideDouble100(top40_result_fu, top40_allcount).plus(NumberUtil.divideDouble100(result_fu, allcount)))
        resultMap.put("【合计最终统计占比】", "胜：${zuizhongResult.total40Win}%-- 平：${zuizhongResult.total40Draw}%-- 负：${zuizhongResult.total40Lose}%")
        resultMap.put("【凯利浮动合计】", "胜：${NumberUtil.formatDouble2Num(klfudong_sheng)}-- 平：${NumberUtil.formatDouble2Num(klfudong_ping)}-- 负：${NumberUtil.formatDouble2Num(klfudong_fu)}")
        //计算该比赛的争议值
        //val zyzmap = newComputerService.getallcompany(zuizhongResult.matchCode)
        //resultMap.put("【争议值统计】", "胜：${zyzmap.get("【胜】争议值")}-- 平：${zyzmap.get("【平】争议值")}-- 负：${zyzmap.get("【负】争议值")}")
        //=================================非让球统计完成=====================================================

        //TODO 获取初始欧赔指数,计算初始数据
        //val chuShiOupeiList = ouzhiService.findByMatchCodeAndRateSeq(it.get("match_code")!!,0)

        //================================让球公司胜平负统计==============================================


        //=================================让球统计开始=====================================================
        val rqJishiReq = rangQiuZhiService.getMaxRateSeq(it.get("match_code")!!.toInt()) ?: 1
        //获取让球欧赔指数
        val rangqiu_oupeiList = rangQiuZhiService.findByMatchCodeAndRateSeq(it.get("match_code")!!.toInt(), rqJishiReq)


        //让球结果统计
        var rq_result_sheng = 0
        var rq_result_ping = 0
        var rq_result_fu = 0

        //反竞彩让球结果统计
        var frq_result_sheng = 0
        var frq_result_ping = 0
        var frq_result_fu = 0

        //让球凯利预警
        var rq_errkl_sheng = 0
        var rq_errkl_ping = 0
        var rq_errkl_fu = 0

        var frq_errkl_sheng = 0
        var frq_errkl_ping = 0
        var frq_errkl_fu = 0


        //预警最大值
        var rq_maxErrKl_sheng = 0.0
        var rq_maxErrKl_ping = 0.0
        var rq_maxErrKl_fu = 0.0

        //预警最大值
        var frq_maxErrKl_sheng = 0.0
        var frq_maxErrKl_ping = 0.0
        var frq_maxErrKl_fu = 0.0
        //获取官方数据
        var tmp_rangqiu = 0.0
        var tmp_frq_num=1.0

        resultMap.put("======================让球数据统计【数据长度：${rangqiu_oupeiList.size},比赛编号：${it.get("match_code")},队列号：${rqJishiReq}】=====================", "")
        //查询比赛让球
        if(rangqiu_oupeiList.size>0){
            val jcrangqiu = rangqiu_oupeiList.filter { it.company=="竞彩官方"}.get(0) //.stream().filter("官方".equals(RangQiuZhi::company)).findFirst().get()
            zuizhongResult.rqNum = jcrangqiu.rangNum.toInt()
            zuizhongResult.rqplWin = jcrangqiu.oddsWin
            zuizhongResult.rqplDraw = jcrangqiu.oddsDraw
            zuizhongResult.rqplLose = jcrangqiu.oddsLose
            tmp_rangqiu= jcrangqiu.rangNum

            //当竞彩让球大于1时间，2，3等，，反让球数据采用1球数据
            if(tmp_rangqiu.absoluteValue>1){
                if (tmp_rangqiu < 0 ) {
                    tmp_frq_num = -1.0
                }
            }else{
                tmp_frq_num=-tmp_rangqiu
            }


        }
        rangqiu_oupeiList.forEachIndexed { index, rangqiu ->
//            if (rangqiu.company == "官方") {
//                resultMap.put("【竞彩让球(${rangqiu.rangNum})赔率】", "胜：${rangqiu.oddsWin}--平：${rangqiu.oddsDraw}--负：${rangqiu.oddsLose}")
//                tmp_rangqiu = rangqiu.rangNum
//            }

            if (tmp_rangqiu != 0.0) {
                //让球进行统计
                //返还率
                val fanhuanlv = rangqiu.returnRates.replace("%", "")
                //胜-凯利值
                val sheng = BigDecimal(rangqiu.klWin).multiply(BigDecimal("100")).toString()
                //平-凯利值
                val ping = BigDecimal(rangqiu.klDraw).multiply(BigDecimal("100")).toString()
                //负-凯利值
                val fu = BigDecimal(rangqiu.klLose).multiply(BigDecimal("100")).toString()

                var tmp = emptyArray<Double>()

                //竞彩让球统计
                if (rangqiu.rangNum == tmp_rangqiu) {
                    if (fu != sheng || sheng != ping || fu != ping) {
                        //计算最接近返还率
                        val cha_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                        val cha_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                        val cha_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv)).abs()

                        val chartmp = arrayOf(cha_sheng.toDouble().absoluteValue, cha_ping.toDouble().absoluteValue, cha_fu.toDouble().absoluteValue)
                        chartmp.sort()

                        if (cha_sheng.toDouble().absoluteValue == chartmp[0] && cha_sheng.toDouble() < 8) {
                            rq_result_sheng += 1
                        }
                        if (cha_ping.toDouble().absoluteValue == chartmp[0] && cha_ping.toDouble() < 8) {
                            rq_result_ping += 1

                        }
                        if (cha_fu.toDouble().absoluteValue == chartmp[0] && cha_fu.toDouble() < 8) {
                            rq_result_fu += 1
                        }
                        //计算最小值
                        tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
                        tmp.sort()
                        if (sheng.toDouble() == tmp[0] && sheng.toDouble() < tmp_lisan) {
                            rq_result_sheng += 1
                        }
                        if (ping.toDouble() == tmp[0] && ping.toDouble() < tmp_lisan) {
                            rq_result_ping += 1
                        }
                        if (fu.toDouble() == tmp[0] && fu.toDouble() < tmp_lisan) {
                            rq_result_fu += 1
                        }
                    }

                    //凯利预警
                    if (tmp.isNotEmpty()) {
                        if (sheng.toDouble() > rq_tmp_lisan) {
                            rq_errkl_sheng += 1
                            if (rq_maxErrKl_sheng < sheng.toDouble()) {
                                rq_maxErrKl_sheng = sheng.toDouble()
                            }
                        }
                        if (ping.toDouble() > rq_tmp_lisan) {
                            rq_errkl_ping += 1
                            if (rq_maxErrKl_ping < ping.toDouble()) {
                                rq_maxErrKl_ping = ping.toDouble()
                            }
                        }
                        if (fu.toDouble() > rq_tmp_lisan) {
                            rq_errkl_fu += 1
                            if (rq_maxErrKl_fu < fu.toDouble()) {
                                rq_maxErrKl_fu = fu.toDouble()
                            }
                        }
                    }

                }

                //反让球
                if (rangqiu.rangNum == tmp_frq_num) {
                    if (fu != sheng || sheng != ping || fu != ping) {
                        //计算最接近返还率
                        val cha_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                        val cha_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                        val cha_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv)).abs()

                        val chartmp = arrayOf(cha_sheng.toDouble().absoluteValue, cha_ping.toDouble().absoluteValue, cha_fu.toDouble().absoluteValue)
                        chartmp.sort()

                        if (cha_sheng.toDouble().absoluteValue == chartmp[0] && cha_sheng.toDouble() < 8) {
                            frq_result_sheng += 1
                        }
                        if (cha_ping.toDouble().absoluteValue == chartmp[0] && cha_ping.toDouble() < 8) {
                            frq_result_ping += 1

                        }
                        if (cha_fu.toDouble().absoluteValue == chartmp[0] && cha_fu.toDouble() < 8) {
                            frq_result_fu += 1
                        }
                        //println("--差值：-胜：${cha_sheng}--平：${cha_ping}--负：${cha_fu}----最小值：${chartmp[0]}")
                        //计算最小值

                        tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
                        tmp.sort()
                        if (sheng.toDouble() == tmp[0] && sheng.toDouble() < rq_tmp_lisan) {
                            frq_result_sheng += 1
                        }
                        if (ping.toDouble() == tmp[0] && ping.toDouble() < rq_tmp_lisan) {
                            frq_result_ping += 1
                        }
                        if (fu.toDouble() == tmp[0] && fu.toDouble() < rq_tmp_lisan) {
                            frq_result_fu += 1
                        }
                    }

                    //凯利预警
                    if (tmp.isNotEmpty()) {

                        if (sheng.toDouble() > rq_tmp_lisan) {
                            frq_errkl_sheng += 1
                            if (frq_maxErrKl_sheng < sheng.toDouble()) {
                                frq_maxErrKl_sheng = sheng.toDouble()
                            }
                        }
                        if (ping.toDouble() > rq_tmp_lisan) {
                            frq_errkl_ping += 1
                            if (frq_maxErrKl_ping < ping.toDouble()) {
                                frq_maxErrKl_ping = ping.toDouble()
                            }
                        }
                        if (fu.toDouble() > rq_tmp_lisan) {
                            frq_errkl_fu += 1
                            if (frq_maxErrKl_fu < fu.toDouble()) {
                                frq_maxErrKl_fu = fu.toDouble()
                            }
                        }
                    }
                }

            }
        }
        //让球凯利预警
        if ((rq_errkl_sheng + rq_errkl_ping + rq_errkl_fu) > 0) {
            var yujing = ""
            if (rq_errkl_sheng > 0) {
                yujing += "【胜：${rq_errkl_sheng.toInt()}，最大值：${rq_maxErrKl_sheng.toInt()}】，"
            }

            if (rq_errkl_ping > 0) {
                yujing += "【平：${rq_errkl_ping.toInt()}，最大值：${rq_maxErrKl_ping.toInt()}】，"
            }

            if (rq_errkl_fu > 0) {
                yujing += "【负：${rq_errkl_fu.toInt()}，最大值：${rq_maxErrKl_fu.toInt()}】，"
            }
            zuizhongResult.rqklyj = yujing
            resultMap.put("【竞彩让球(${zuizhongResult.rqNum})凯利值预警】超过${rq_tmp_lisan}的凯利统计", yujing)
        }
        //让球最终统计
        zuizhongResult.rqzztjWin = rq_result_sheng
        zuizhongResult.rqzztjDraw = rq_result_ping
        zuizhongResult.rqzztjLose = rq_result_fu
        val rq_allcount = rq_result_sheng + rq_result_ping + rq_result_fu
        //让球占比
        if (rq_allcount > 0) {
            zuizhongResult.rqzztjzbWin = NumberUtil.divideDouble100(rq_result_sheng.toDouble(), rq_allcount.toDouble())
            zuizhongResult.rqzztjzbDraw = NumberUtil.divideDouble100(rq_result_ping.toDouble(), rq_allcount.toDouble())
            zuizhongResult.rqzztjzbLose = NumberUtil.divideDouble100(rq_result_fu.toDouble(), rq_allcount.toDouble())
            resultMap.put("【竞彩让球(${zuizhongResult.rqNum})最终统计】", "胜：${rq_result_sheng}--平：${rq_result_ping}--负：${rq_result_fu}")
            resultMap.put("【竞彩让球(${zuizhongResult.rqNum})最终统计占比】", "胜：${NumberUtil.divideDouble100(rq_result_sheng.toDouble(), rq_allcount.toDouble())}%，" +
                    "平：${NumberUtil.divideDouble100(rq_result_ping.toDouble(), rq_allcount.toDouble())}%，" +
                    "负：${NumberUtil.divideDouble100(rq_result_fu.toDouble(), rq_allcount.toDouble())}%")

        }

        //=====================反让球=========================
        resultMap.put("======================反让球数据统计=====================", "")
        zuizhongResult.frqNum = -zuizhongResult.rqNum
        //反让球预警
        if ((frq_errkl_sheng + frq_errkl_ping + frq_errkl_fu) > 0) {
            var yujing = ""
            if (frq_errkl_sheng > 0) {
                yujing += "【胜：${frq_errkl_sheng.toInt()}，最大值：${frq_maxErrKl_sheng.toInt()}】，"
            }

            if (rq_errkl_ping > 0) {
                yujing += "【平：${frq_errkl_ping.toInt()}，最大值：${frq_maxErrKl_ping.toInt()}】，"
            }

            if (rq_errkl_fu > 0) {
                yujing += "【负：${frq_errkl_fu.toInt()}，最大值：${frq_maxErrKl_fu.toInt()}】，"
            }
            zuizhongResult.frqklyj = yujing
            resultMap.put("【竞彩反让球(${zuizhongResult.frqNum})凯利值预警】超过${rq_tmp_lisan}的凯利统计", yujing)
        }

        val frq_allcount = frq_result_sheng + frq_result_ping + frq_result_fu
        if (frq_allcount > 0) {
            zuizhongResult.frqzztjWin = frq_result_sheng
            zuizhongResult.frqzztjDraw = frq_result_ping
            zuizhongResult.frqzztjLose = frq_result_fu

            zuizhongResult.frqzztjzbWin = NumberUtil.divideDouble100(frq_result_sheng.toDouble(), frq_allcount.toDouble())
            zuizhongResult.frqzztjzbDraw = NumberUtil.divideDouble100(frq_result_ping.toDouble(), frq_allcount.toDouble())
            zuizhongResult.frqzztjzbLose = NumberUtil.divideDouble100(frq_result_fu.toDouble(), frq_allcount.toDouble())

            resultMap.put("【竞彩反让球(${zuizhongResult.frqNum})最终统计】", "胜：${frq_result_sheng}--平：${frq_result_ping}--负：${frq_result_fu}")
            resultMap.put("【竞彩反让球(${zuizhongResult.frqNum})最终统计占比】", "胜：${NumberUtil.divideDouble(frq_result_sheng.toDouble(), frq_allcount.toDouble())}，" +
                    "平：${NumberUtil.divideDouble(frq_result_ping.toDouble(), frq_allcount.toDouble())}，" +
                    "负：${NumberUtil.divideDouble(frq_result_fu.toDouble(), frq_allcount.toDouble())}")
        }
        println("================${it.get("match_idx")} is finished===============")
        //println(JSON.toJSONString(resultMap))

        val rateseqlist = ouzhiService.getSeqByMatchcode(zuizhongResult.matchCode.toInt())
        rateseqlist.forEach {
            //println("=====${zuizhongResult.matchCode}===========${it}")
            newComputerService.lisanAllCompany(zuizhongResult.matchCode, it)
        }

//            val rqrateseqlist = rangQiuZhiService.getSeqByMatchcode(zuizhongResult.matchCode, tmp_rangqiu)
//            rateseqlist.forEach {
//                newComputerService.rqlisanAllCompany(zuizhongResult.matchCode, it)
//            }

        //newComputerService.lisanAllCompany(zuizhongResult.matchCode,jishiReq)
        resultService.save(zuizhongResult)
        //加入结果集
        newComputerService.putResult(zuizhongResult.matchCode)
        return resultMap
    }


    override fun pipei(matchCode: String): MutableList<Map<String, String>> {


        val resultList = mutableListOf<Map<String, String>>()



        return resultList
    }


    fun createJcpResult(ouzhi: Ouzhi): MutableMap<String, String> {

        var result = mutableMapOf<String, String>()
        result.put("match_code", ouzhi.matchCode.toString())
        result.put("team", ouzhi.matchTeam)
        result.put("matchidx", ouzhi.matchIdx)
        result.put("matchtype", ouzhi.matchType)
        result.put("oddsWin", ouzhi.oddsWin.toString())
        result.put("oddsDraw", ouzhi.oddsDraw.toString())
        result.put("oddsLose", ouzhi.oddsLose.toString())

        //查询让球数据
        var rqzhiList = rangQiuZhiService.findByMatchCodeAndRateSeqAndCompany(ouzhi.matchCode, ouzhi.rateSeq, ouzhi.company)
        if (rqzhiList.isNotEmpty()) {

            result.put("rq_oddsWin", rqzhiList[0].oddsWin.toString())
            result.put("rq_oddsDraw", rqzhiList[0].oddsDraw.toString())
            result.put("rq_oddsLose", rqzhiList[0].oddsLose.toString())
            result.put("rqnum", rqzhiList[0].rangNum.toInt().toString())
        }
        //查询比分
        val matchResult = matchResultService.findByMatchCode(ouzhi.matchCode.toString())
        matchResult?.let {
            result.put("scroe", it.scoreDesc)
        }
        return result

    }

    override fun jiaochapan(matchIdx: String): MutableMap<String, MutableList<MutableList<Map<String, String>>>> {
        val cpresultList = mutableListOf<MutableList<Map<String, String>>>()
        val jspresultList = mutableListOf<MutableList<Map<String, String>>>()
        var resultMap = mutableMapOf<String, MutableList<MutableList<Map<String, String>>>>()

        //查询该日期下比赛
        val matchList = otherService.queryMatchByMatchIdx(matchIdx + " " + getWeekDay(matchIdx))

        //初盘和即时盘赔率列表
        val chupanList = mutableListOf<Ouzhi>()
        val jspanList = mutableListOf<Ouzhi>()
        matchList.forEach {
            val matchcode = it.get("match_code")!!.toInt()
            //查询初盘-当日竞彩赔率
            val tmp_cplist = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchcode, 0, "竞彩官方")
            if (tmp_cplist.isNotEmpty()) {
                chupanList.add(tmp_cplist[0])
            }
            val jishiReq = ouzhiService.getMaxRateSeq(matchcode) ?: 1
            val tmp_jishi_cplist = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchcode, jishiReq, "竞彩官方")
            if (tmp_jishi_cplist.isNotEmpty()) {
                jspanList.add(tmp_jishi_cplist[0])
            }
        }

        val chushipanResult = mutableListOf<MutableMap<String, String>>()
        val jishipanResult = mutableListOf<MutableMap<String, String>>()

        val xs_min = 0.95
        val xs_max = 1.05

        //复制临时数据表
        var copyList = chupanList
        //初盘
        var iterator = copyList.iterator()
        while (iterator.hasNext()) {
            val tmp_cp = iterator.next()
            var tmp_result_list = mutableListOf<Map<String, String>>()
            tmp_result_list.add(createJcpResult(tmp_cp))
            iterator.remove()
            val copyList2 = copyList

            //查询当前比赛让球数据,初盘让球
            val jishiRqReq = rangQiuZhiService.getMaxRateSeq(tmp_cp.matchCode) ?: 1
            val tmp_rq_js = rangQiuZhiService.findByMatchCodeAndRateSeqAndCompany(tmp_cp.matchCode, jishiRqReq, "竞彩官方")
            for (tmp_cp2 in copyList2) {
                if (tmp_cp.id != tmp_cp2.id) {
                    val tmp_cp_pl_win_min = tmp_cp.oddsWin * xs_min
                    val tmp_cp_pl_win_max = tmp_cp.oddsWin * xs_max

                    val tmp_cp_pl_draw_min = tmp_cp.oddsDraw * xs_min
                    val tmp_cp_pl_draw_max = tmp_cp.oddsDraw * xs_max

                    val tmp_cp_pl_lose_min = tmp_cp.oddsLose * xs_min
                    val tmp_cp_pl_lose_max = tmp_cp.oddsLose * xs_max

                    if (tmp_cp_pl_win_max > tmp_cp2.oddsWin && tmp_cp2.oddsWin > tmp_cp_pl_win_min) {
                        if (tmp_cp_pl_draw_max > tmp_cp2.oddsDraw && tmp_cp2.oddsDraw > tmp_cp_pl_draw_min) {
                            if (tmp_cp_pl_lose_max > tmp_cp2.oddsLose && tmp_cp2.oddsLose > tmp_cp_pl_lose_min) {
                                tmp_result_list.add(createJcpResult(tmp_cp2))
                            }
                        }
                    } else if (tmp_cp_pl_win_max > tmp_cp2.oddsLose && tmp_cp2.oddsLose > tmp_cp_pl_win_min) {
                        if (tmp_cp_pl_draw_max > tmp_cp2.oddsDraw && tmp_cp2.oddsDraw > tmp_cp_pl_draw_min) {
                            if (tmp_cp_pl_lose_max > tmp_cp2.oddsWin && tmp_cp2.oddsWin > tmp_cp_pl_lose_min) {
                                tmp_result_list.add(createJcpResult(tmp_cp2))
                            }
                        }
                    }

                    //查询让球数据是否有交叉
                    val jishiRqReq2 = rangQiuZhiService.getMaxRateSeq(tmp_cp2.matchCode) ?: 1
                    val tmp_rq_cp2 = rangQiuZhiService.findByMatchCodeAndRateSeqAndCompany(tmp_cp2.matchCode, jishiRqReq2, "竞彩官方")
                    if (tmp_rq_cp2.isNotEmpty() && tmp_rq_js.isNotEmpty()) {
                        val tmp_cp_rq_pl_win_min = tmp_rq_js.get(0).oddsWin * xs_min
                        val tmp_cp_rq_pl_win_max = tmp_rq_js.get(0).oddsWin * xs_max

                        val tmp_cp_rq_pl_draw_min = tmp_rq_js.get(0).oddsDraw * xs_min
                        val tmp_cp_rq_pl_draw_max = tmp_rq_js.get(0).oddsDraw * xs_max

                        val tmp_cp_rq_pl_lose_min = tmp_rq_js.get(0).oddsLose * xs_min
                        val tmp_cp_rq_pl_lose_max = tmp_rq_js.get(0).oddsLose * xs_max

                        val tmp2_rqzhi = tmp_rq_cp2.get(0)
                        if (tmp_cp_rq_pl_win_max > tmp2_rqzhi.oddsWin && tmp2_rqzhi.oddsWin > tmp_cp_rq_pl_win_min) {
                            if (tmp_cp_rq_pl_draw_max > tmp2_rqzhi.oddsDraw && tmp2_rqzhi.oddsDraw > tmp_cp_rq_pl_draw_min) {
                                if (tmp_cp_rq_pl_lose_max > tmp2_rqzhi.oddsLose && tmp2_rqzhi.oddsLose > tmp_cp_rq_pl_lose_min) {
                                    tmp_result_list.add(createJcpResult(tmp_cp2))
                                }
                            }
                        } else if (tmp_cp_rq_pl_win_max > tmp2_rqzhi.oddsLose && tmp2_rqzhi.oddsLose > tmp_cp_rq_pl_win_min) {
                            if (tmp_cp_rq_pl_draw_max > tmp2_rqzhi.oddsDraw && tmp2_rqzhi.oddsDraw > tmp_cp_rq_pl_draw_min) {
                                if (tmp_cp_rq_pl_lose_max > tmp2_rqzhi.oddsWin && tmp2_rqzhi.oddsWin > tmp_cp_rq_pl_lose_min) {
                                    tmp_result_list.add(createJcpResult(tmp_cp2))
                                }
                            }
                        }
                    }

                }
            }
            if (tmp_result_list.size > 1) {
                tmp_result_list = tmp_result_list.stream().distinct().collect(Collectors.toList());
                cpresultList.add(tmp_result_list)
            }
        }
        resultMap.put("chupan", cpresultList)

        copyList = jspanList
        iterator = copyList.iterator()
        //即时盘
        while (iterator.hasNext()) {
            val tmp_js = iterator.next()
            var tmp_result_list = mutableListOf<Map<String, String>>()
            tmp_result_list.add(createJcpResult(tmp_js))
            iterator.remove()
            var copyList2 = copyList

            //查询当前比赛让球数据,即时让球
            val tmp_rq_js = rangQiuZhiService.findByMatchCodeAndRateSeqAndCompany(tmp_js.matchCode, 0, "竞彩官方")
            for (tmp_cp2 in copyList2) {
                if (tmp_js.id != tmp_cp2.id) {
                    val tmp_cp_pl_win_min = tmp_js.oddsWin * xs_min
                    val tmp_cp_pl_win_max = tmp_js.oddsWin * xs_max

                    val tmp_cp_pl_draw_min = tmp_js.oddsDraw * xs_min
                    val tmp_cp_pl_draw_max = tmp_js.oddsDraw * xs_max

                    val tmp_cp_pl_lose_min = tmp_js.oddsLose * xs_min
                    val tmp_cp_pl_lose_max = tmp_js.oddsLose * xs_max

                    if (tmp_cp_pl_win_max > tmp_cp2.oddsWin && tmp_cp2.oddsWin > tmp_cp_pl_win_min) {
                        if (tmp_cp_pl_draw_max > tmp_cp2.oddsDraw && tmp_cp2.oddsDraw > tmp_cp_pl_draw_min) {
                            if (tmp_cp_pl_lose_max > tmp_cp2.oddsLose && tmp_cp2.oddsLose > tmp_cp_pl_lose_min) {
                                tmp_result_list.add(createJcpResult(tmp_cp2))
                            }
                        }
                    } else if (tmp_cp_pl_win_max > tmp_cp2.oddsLose && tmp_cp2.oddsLose > tmp_cp_pl_win_min) {
                        if (tmp_cp_pl_draw_max > tmp_cp2.oddsDraw && tmp_cp2.oddsDraw > tmp_cp_pl_draw_min) {
                            if (tmp_cp_pl_lose_max > tmp_cp2.oddsWin && tmp_cp2.oddsWin > tmp_cp_pl_lose_min) {
                                tmp_result_list.add(createJcpResult(tmp_cp2))
                            }
                        }
                    }

                    //查询让球数据是否有交叉
                    val tmp_rq_cp2 = rangQiuZhiService.findByMatchCodeAndRateSeqAndCompany(tmp_cp2.matchCode, 0, "竞彩官方")
                    if (tmp_rq_cp2.isNotEmpty() && tmp_rq_js.isNotEmpty()) {
                        val tmp_cp_rq_pl_win_min = tmp_rq_js.get(0).oddsWin * xs_min
                        val tmp_cp_rq_pl_win_max = tmp_rq_js.get(0).oddsWin * xs_max

                        val tmp_cp_rq_pl_draw_min = tmp_rq_js.get(0).oddsDraw * xs_min
                        val tmp_cp_rq_pl_draw_max = tmp_rq_js.get(0).oddsDraw * xs_max

                        val tmp_cp_rq_pl_lose_min = tmp_rq_js.get(0).oddsLose * xs_min
                        val tmp_cp_rq_pl_lose_max = tmp_rq_js.get(0).oddsLose * xs_max

                        val tmp2_rqzhi = tmp_rq_cp2.get(0)
                        if (tmp_cp_rq_pl_win_max > tmp2_rqzhi.oddsWin && tmp2_rqzhi.oddsWin > tmp_cp_rq_pl_win_min) {
                            if (tmp_cp_rq_pl_draw_max > tmp2_rqzhi.oddsDraw && tmp2_rqzhi.oddsDraw > tmp_cp_rq_pl_draw_min) {
                                if (tmp_cp_rq_pl_lose_max > tmp2_rqzhi.oddsLose && tmp2_rqzhi.oddsLose > tmp_cp_rq_pl_lose_min) {
                                    tmp_result_list.add(createJcpResult(tmp_cp2))
                                }
                            }
                        } else if (tmp_cp_rq_pl_win_max > tmp2_rqzhi.oddsLose && tmp2_rqzhi.oddsLose > tmp_cp_rq_pl_win_min) {
                            if (tmp_cp_rq_pl_draw_max > tmp2_rqzhi.oddsDraw && tmp2_rqzhi.oddsDraw > tmp_cp_rq_pl_draw_min) {
                                if (tmp_cp_rq_pl_lose_max > tmp2_rqzhi.oddsWin && tmp2_rqzhi.oddsWin > tmp_cp_rq_pl_lose_min) {
                                    tmp_result_list.add(createJcpResult(tmp_cp2))
                                }
                            }
                        }
                    }

                }
            }
            if (tmp_result_list.size > 1) {
                tmp_result_list = tmp_result_list.stream().distinct().collect(Collectors.toList());
                jspresultList.add(tmp_result_list)
            }
        }
        resultMap.put("jspan", jspresultList)
        return resultMap
    }


}
