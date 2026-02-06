package com.scroll.jingcai.restful.biz

import com.psjy.api.exception.SimpleException
import com.scroll.jingcai.restful.entity.Result
import com.scroll.jingcai.restful.utils.NumberUtil
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.text.SimpleDateFormat
import kotlin.math.absoluteValue

interface SfcComputerService {

    /**
     *  开始计算结果,传入结果批次参数
     *  matchTime:08-22
     *  year:2018年
     */
    fun computerResult(resultNo: String, matchIdx: String): MutableList<Map<String, String>>
}


@Service
class SfcComputerServiceImpl(
    private var resultService: ResultService,
    private var sfcouzhiService: SfcOuzhiService,
    private var otherService: OtherService,
    private var sfcRangQiuZhiService: SfcRangQiuZhiService,
    private var companyService: CompanyService,
    private var newComputerService: NewComputerService
) : SfcComputerService {

    public var tmp_lisan = 105.0

    //public var tmp_top = 40
    public var rq_tmp_lisan = 100.0

    override fun computerResult(resultNo: String, matchIdx: String): MutableList<Map<String, String>> {
        //查询该场次是否已经计算
        if (resultService.findByResultNo(resultNo).isNotEmpty()) {
            //计算则返回
            throw SimpleException("999", "该批次已经运行！")
        }
        val resultList = mutableListOf<Map<String, String>>()

        //查询所有比赛
        val matches = otherService.querySfcMatchByMatchIdx(matchIdx)
        matches.forEach {
            val resultMap = linkedMapOf<String, String>()

            //统计该场比赛,获取该场比赛值
            //及时最大值
            val jishiReq = sfcouzhiService.getMaxRateSeq(it.get("match_code")!!) ?: 1
            //获取欧赔指数
            val oupeiList = sfcouzhiService.findByMatchCodeAndRateSeq(it.get("match_code")!!, jishiReq)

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


//        //死水盘最终结果胜平负
//        var ssp_result_sheng = 0.0
//        var ssp_result_ping = 0.0
//        var ssp_result_fu = 0.0


            //凯利值浮动
            var klfudong_sheng = 0.0
            var klfudong_ping = 0.0
            var klfudong_fu = 0.0


            //最大异常凯利
            val maxErrKl_sheng = sfcouzhiService.getMaxKlWin(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
            val maxErrKl_ping = sfcouzhiService.getMaxKlDraw(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
            val maxErrKl_fu = sfcouzhiService.getMaxKlLose(tmp_lisan / 100, jishiReq, it.get("match_code")!!)

            //平均异常凯利
            val avgErrKl_sheng = sfcouzhiService.getAvgKlWin(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
            val avgErrKl_ping = sfcouzhiService.getAvgKlDraw(tmp_lisan / 100, jishiReq, it.get("match_code")!!)
            val avgErrKl_fu = sfcouzhiService.getAvgKlLose(tmp_lisan / 100, jishiReq, it.get("match_code")!!)

            //最终结果入库
            val zuizhongResult = Result()
            zuizhongResult.resultNo = resultNo
            zuizhongResult.matchCode = it.get("match_code")!!
            zuizhongResult.matchTeams = it.get("match_team")!!
            zuizhongResult.matchIdx = it.get("match_idx")!!

            //即时凯利值异常数据结果统计
            zuizhongResult.klAlarmWin = sfcouzhiService.countByKlWinGreaterThanAndRateSeqAndMatchCode(
                tmp_lisan / 100,
                jishiReq,
                it.get("match_code")!!
            )
            zuizhongResult.klAlarmDraw = sfcouzhiService.countByKlDrawGreaterThanAndRateSeqAndMatchCode(
                tmp_lisan / 100,
                jishiReq,
                it.get("match_code")!!
            )
            zuizhongResult.klAlarmLose = sfcouzhiService.countByKlLoseGreaterThanAndRateSeqAndMatchCode(
                tmp_lisan / 100,
                jishiReq,
                it.get("match_code")!!
            )

            //TOP40凯利预警
            var errkl_shengTop40 = 0
            var errkl_pingTop40 = 0
            var errkl_fuTop40 = 0

            var maxErrKl_shengTop40 = 0.0
            var maxErrKl_pingTop40 = 0.0
            var maxErrKl_fuTop40 = 0.0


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
            resultMap.put("比赛时间", oupeiList.get(0).matchTime)
            resultMap.put("数据更新时间", SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(oupeiList.get(0).createDate))
            if ((zuizhongResult.klAlarmWin + zuizhongResult.klAlarmDraw + zuizhongResult.klAlarmLose) > 0) {
                var jishiKlAlarm = ""
                if (zuizhongResult.klAlarmWin > 0) {
                    jishiKlAlarm += "【胜：${zuizhongResult.klAlarmWin}家，最大值：${
                        maxErrKl_sheng?.times(100)?.toInt()
                    }，平均值：${NumberUtil.formatDouble2Num(avgErrKl_sheng?.times(100))}】，"
                }
                if (zuizhongResult.klAlarmDraw > 0) {
                    jishiKlAlarm += "【平：${zuizhongResult.klAlarmDraw}家，最大值：${
                        maxErrKl_ping?.times(100)?.toInt()
                    }，平均值：${NumberUtil.formatDouble2Num(avgErrKl_ping?.times(100))}】，"
                }

                if (zuizhongResult.klAlarmLose > 0) {
                    jishiKlAlarm += "【负：${zuizhongResult.klAlarmLose}家，最大值：${
                        maxErrKl_fu?.times(100)?.toInt()
                    }，平均值：${NumberUtil.formatDouble2Num(avgErrKl_fu?.times(100))}】，"
                }
                resultMap.put("【凯利值预警提醒】超过${tmp_lisan}的凯利统计", jishiKlAlarm)
                zuizhongResult.klAlarmDesc = jishiKlAlarm
            }

            //===================开始计算=======================
            oupeiList.forEachIndexed { index, ouzhi ->
                var rqgsflag = false
                //获取官方数据
                if (ouzhi.company == "威廉希尔") {
                    zuizhongResult.jcplWin = ouzhi.oddsWin
                    zuizhongResult.jcplDraw = ouzhi.oddsDraw
                    zuizhongResult.jcplLose = ouzhi.oddsLose
                    resultMap.put("【竞彩赔率】", "胜：${ouzhi.oddsWin}--平：${ouzhi.oddsDraw}--负：${ouzhi.oddsLose}")
                }
                //获取该公司该场比赛的初始数据
                val chushi_oupeilist =
                    sfcouzhiService.findByMatchCodeAndRateSeqAndCompany(ouzhi.matchCode, 0, ouzhi.company)
                if (chushi_oupeilist.isNotEmpty()) {
                    val chushi_oupei = chushi_oupeilist[0]
                    chushi_oupei.also {
                        if (chushi_oupei.oddsDraw == ouzhi.oddsDraw && chushi_oupei.oddsWin == ouzhi.oddsWin && chushi_oupei.oddsLose == ouzhi.oddsLose) {
                            return@forEachIndexed
                        }
                    }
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

                if (fu != sheng || sheng != ping || fu != ping) {
                    //计算最接近返还率
                    val jiejinfhl_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                    val jiejinfhl_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                    val jiejinfhl_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv))
                    //计算数据
                    val chartmp = arrayOf(
                        jiejinfhl_sheng.toDouble().absoluteValue,
                        jiejinfhl_ping.toDouble().absoluteValue,
                        jiejinfhl_fu.toDouble().absoluteValue
                    )
                    chartmp.sort()
                    //凯利值小于离散并且凯利值不得低于返还率的80%
                    klfudong_sheng += jiejinfhl_sheng.toDouble().absoluteValue
                    klfudong_ping += jiejinfhl_ping.toDouble().absoluteValue
                    klfudong_fu += jiejinfhl_fu.toDouble().absoluteValue

                    val minQuanzhong = 1.0
                    val jiejinQuanzhogn = 1.0

                    if (jiejinfhl_sheng.toDouble().absoluteValue == chartmp[0]) {
                        result_sheng += jiejinQuanzhogn

                        if (companyList.stream().filter { it.company.equals(ouzhi.company) }.count() > 0) {
                            top40_result_sheng += jiejinQuanzhogn
                        }

                        if (rqgsflag) {
                            rqgs_result_sheng += jiejinQuanzhogn
                        }
                    }
                    if (jiejinfhl_ping.toDouble().absoluteValue == chartmp[0]) {
                        result_ping += jiejinQuanzhogn
                        if (companyList.stream().filter { it.company.equals(ouzhi.company) }.count() > 0) {
                            top40_result_ping += jiejinQuanzhogn
                        }
                        if (rqgsflag) {
                            rqgs_result_ping += jiejinQuanzhogn
                        }
                    }
                    if (jiejinfhl_fu.toDouble().absoluteValue == chartmp[0]) {
                        result_fu += jiejinQuanzhogn
                        if (companyList.stream().filter { it.company.equals(ouzhi.company) }.count() > 0) {
                            top40_result_fu += jiejinQuanzhogn
                        }
                        if (rqgsflag) {
                            rqgs_result_fu += jiejinQuanzhogn
                        }
                    }
                    //计算最小值
                    tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
                    tmp.sort()
                    if (sheng.toDouble() == tmp[0] && sheng.toDouble() < tmp_lisan) {
                        result_sheng += minQuanzhong
                        if (companyList.stream().filter { it.company.equals(ouzhi.company) }.count() > 0) {
                            top40_result_sheng += minQuanzhong
                        }
                        if (rqgsflag) {
                            rqgs_result_sheng += minQuanzhong
                        }
                    }
                    if (ping.toDouble() == tmp[0] && ping.toDouble() < tmp_lisan) {
                        result_ping += minQuanzhong
                        if (companyList.stream().filter { it.company.equals(ouzhi.company) }.count() > 0) {
                            top40_result_ping += minQuanzhong
                        }

                        if (rqgsflag) {
                            rqgs_result_ping += minQuanzhong
                        }
                    }
                    if (fu.toDouble() == tmp[0] && fu.toDouble() < tmp_lisan) {
                        result_fu += minQuanzhong
                        if (companyList.stream().filter { it.company.equals(ouzhi.company) }.count() > 0) {
                            top40_result_fu += minQuanzhong
                        }
                        if (rqgsflag) {
                            rqgs_result_fu += minQuanzhong
                        }
                    }
                    //=======TOP40=凯利预警计算===========
                    //if (index < tmp_top) {
                    if (companyList.stream().filter { it.company.equals(ouzhi.company) }.count() > 0) {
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
                resultMap.put(
                    "【最终统计占比】",
                    "胜：${zuizhongResult.zztjzbWin}--平：${zuizhongResult.zztjzbDraw}--负：${zuizhongResult.zztjzbLose}"
                )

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
                if(top40_allcount>0){
                    zuizhongResult.zztj40Win = top40_result_sheng.toInt()
                    zuizhongResult.zztj40Draw = top40_result_ping.toInt()
                    zuizhongResult.zztj40Lose = top40_result_fu.toInt()

                    zuizhongResult.zztjzb40Win = NumberUtil.divideDouble100(top40_result_sheng, top40_allcount)
                    zuizhongResult.zztjzb40Draw = NumberUtil.divideDouble100(top40_result_ping, top40_allcount)
                    zuizhongResult.zztjzb40Lose = NumberUtil.divideDouble100(top40_result_fu, top40_allcount)
                    resultMap.put("【TOP40最终统计】", "胜：${top40_result_sheng}--平：${top40_result_ping}--负：${top40_result_fu}")
                    resultMap.put(
                            "【TOP40最终统计占比】",
                            "胜：${zuizhongResult.zztjzb40Win}%--平：${zuizhongResult.zztjzb40Draw}%--负：${zuizhongResult.zztjzb40Lose}%"
                    )
                    resultMap.put("======================TOP40和百家统计合计=====================", "")
                    val hj_allcount = top40_allcount + allcount
                    zuizhongResult.total40Win = NumberUtil.formatDouble2Num(
                            NumberUtil.divideDouble100(top40_result_sheng, top40_allcount)
                                    .plus(NumberUtil.divideDouble100(result_sheng, allcount))
                    )
                    zuizhongResult.total40Draw = NumberUtil.formatDouble2Num(
                            NumberUtil.divideDouble100(top40_result_ping, top40_allcount)
                                    .plus(NumberUtil.divideDouble100(result_ping, allcount))
                    )
                    zuizhongResult.total40Lose = NumberUtil.formatDouble2Num(
                            NumberUtil.divideDouble100(top40_result_fu, top40_allcount)
                                    .plus(NumberUtil.divideDouble100(result_fu, allcount))
                    )
                    resultMap.put(
                            "【合计最终统计占比】",
                            "胜：${zuizhongResult.total40Win}%-- 平：${zuizhongResult.total40Draw}%-- 负：${zuizhongResult.total40Lose}%"
                    )
                    resultMap.put(
                            "【凯利浮动合计】",
                            "胜：${NumberUtil.formatDouble2Num(klfudong_sheng)}-- 平：${NumberUtil.formatDouble2Num(klfudong_ping)}-- 负：${
                            NumberUtil.formatDouble2Num(klfudong_fu)
                            }"
                    )
                }

                //计算该比赛的争议值
                //val zyzmap = newComputerService.getallcompany(zuizhongResult.matchCode)
                //resultMap.put("【争议值统计】", "胜：${zyzmap.get("【胜】争议值")}-- 平：${zyzmap.get("【平】争议值")}-- 负：${zyzmap.get("【负】争议值")}")
                //=================================非让球统计完成=====================================================

                //TODO 获取初始欧赔指数,计算初始数据
                //val chuShiOupeiList = ouzhiService.findByMatchCodeAndRateSeq(it.get("match_code")!!,0)

                //================================让球公司胜平负统计==============================================


                //=================================让球统计开始=====================================================
                val rqJishiReq = sfcRangQiuZhiService.getMaxRateSeq(it.get("match_code")!!) ?: 1
                //获取让球欧赔指数
                val rangqiu_oupeiList =
                    sfcRangQiuZhiService.findByMatchCodeAndRateSeq(it.get("match_code")!!, rqJishiReq)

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
                resultMap.put(
                    "======================让球数据统计【数据长度：${rangqiu_oupeiList.size},比赛编号：${it.get("match_code")},队列号：${rqJishiReq}】=====================",
                    ""
                )
                //查询比赛让球
                if (rangqiu_oupeiList.size > 0) {
                    val weilianxierOuzhi = oupeiList.filter { it.company == "威廉希尔" }.get(0)
                    if (weilianxierOuzhi.oddsWin >= weilianxierOuzhi.oddsLose) {
                        tmp_rangqiu = 1.0
                    } else {
                        tmp_rangqiu = -1.0
                    }
                    val jcrangqiu =
                        rangqiu_oupeiList.filter { (it.company == "威廉希尔"  || it.company == "Bet365")  && it.rangNum == tmp_rangqiu  }.get(0)
                    zuizhongResult.rqNum = tmp_rangqiu.toInt()
                    zuizhongResult.rqplWin = jcrangqiu.oddsWin
                    zuizhongResult.rqplDraw = jcrangqiu.oddsDraw
                    zuizhongResult.rqplLose = jcrangqiu.oddsLose
                }
                rangqiu_oupeiList.forEachIndexed { index, rangqiu ->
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

                                val chartmp = arrayOf(
                                    cha_sheng.toDouble().absoluteValue,
                                    cha_ping.toDouble().absoluteValue,
                                    cha_fu.toDouble().absoluteValue
                                )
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
                        if (rangqiu.rangNum == -tmp_rangqiu) {
                            if (fu != sheng || sheng != ping || fu != ping) {
                                //计算最接近返还率
                                val cha_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                                val cha_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                                val cha_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv)).abs()

                                val chartmp = arrayOf(
                                    cha_sheng.toDouble().absoluteValue,
                                    cha_ping.toDouble().absoluteValue,
                                    cha_fu.toDouble().absoluteValue
                                )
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
                    zuizhongResult.rqzztjzbWin =
                        NumberUtil.divideDouble100(rq_result_sheng.toDouble(), rq_allcount.toDouble())
                    zuizhongResult.rqzztjzbDraw =
                        NumberUtil.divideDouble100(rq_result_ping.toDouble(), rq_allcount.toDouble())
                    zuizhongResult.rqzztjzbLose =
                        NumberUtil.divideDouble100(rq_result_fu.toDouble(), rq_allcount.toDouble())
                    resultMap.put(
                        "【竞彩让球(${zuizhongResult.rqNum})最终统计】",
                        "胜：${rq_result_sheng}--平：${rq_result_ping}--负：${rq_result_fu}"
                    )
                    resultMap.put(
                        "【竞彩让球(${zuizhongResult.rqNum})最终统计占比】",
                        "胜：${NumberUtil.divideDouble100(rq_result_sheng.toDouble(), rq_allcount.toDouble())}%，" +
                                "平：${NumberUtil.divideDouble100(rq_result_ping.toDouble(), rq_allcount.toDouble())}%，" +
                                "负：${NumberUtil.divideDouble100(rq_result_fu.toDouble(), rq_allcount.toDouble())}%"
                    )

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

                    zuizhongResult.frqzztjzbWin =
                        NumberUtil.divideDouble100(frq_result_sheng.toDouble(), frq_allcount.toDouble())
                    zuizhongResult.frqzztjzbDraw =
                        NumberUtil.divideDouble100(frq_result_ping.toDouble(), frq_allcount.toDouble())
                    zuizhongResult.frqzztjzbLose =
                        NumberUtil.divideDouble100(frq_result_fu.toDouble(), frq_allcount.toDouble())

                    resultMap.put(
                        "【竞彩反让球(${zuizhongResult.frqNum})最终统计】",
                        "胜：${frq_result_sheng}--平：${frq_result_ping}--负：${frq_result_fu}"
                    )
                    resultMap.put(
                        "【竞彩反让球(${zuizhongResult.frqNum})最终统计占比】",
                        "胜：${NumberUtil.divideDouble(frq_result_sheng.toDouble(), frq_allcount.toDouble())}，" +
                                "平：${NumberUtil.divideDouble(frq_result_ping.toDouble(), frq_allcount.toDouble())}，" +
                                "负：${NumberUtil.divideDouble(frq_result_fu.toDouble(), frq_allcount.toDouble())}"
                    )
                }
                //println(JSON.toJSONString(resultMap))
            }
            println("================${it.get("match_idx")} is finished===============")
            val rateSeqMax = sfcouzhiService.getMaxRateSeq(zuizhongResult.matchCode.toString())
            newComputerService.lisanSfcAllCompany(zuizhongResult.matchCode, rateSeqMax)
            resultService.save(zuizhongResult)
            newComputerService.putSfcResult(zuizhongResult.matchCode)
        }
        //加入结果集
        return resultList
    }


}