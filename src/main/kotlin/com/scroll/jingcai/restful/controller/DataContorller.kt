package com.scroll.jingcai.restful.controller

import com.alibaba.fastjson.JSON
import com.scroll.jingcai.restful.Application
import com.scroll.jingcai.restful.biz.*
import com.scroll.jingcai.restful.entity.Marks
import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.schedule.Aoke500DownloadData
import com.scroll.jingcai.restful.schedule.DownloadResult
import com.scroll.jingcai.restful.schedule.ScheduledTasks
import com.scroll.jingcai.restful.schedule.aoke.AokeDowanloadSchedule
import com.scroll.jingcai.restful.utils.NumberUtil
import com.scroll.jingcai.restful.utils.getWeekDay
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.hibernate.SQLQuery
import org.hibernate.transform.Transformers
import org.springframework.boot.SpringApplication
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import javax.persistence.EntityManager
import kotlin.math.absoluteValue


@Tag(name="主接口")
@RestController
@RequestMapping(value = ["/rest"])
@CrossOrigin
class DataContorller(
        private final val ouzhiService: OuzhiService,
        private final val computerService: ComputerService,
        private final val sfcComputerService: SfcComputerService,
        private final val resultService: ResultService,
        private final val sfcOuzhiService: SfcOuzhiService,
        private final val lisanResultService: LisanResultService,
        private final val matchListService: MatchListService,
        private final val rangQiuZhiService: RangQiuZhiService,
        private final val sfcRangQiuZhiService: SfcRangQiuZhiService,
        private final val marksService: MarksService,
        private final val companyService: CompanyService,
        private final val otherService: OtherService,
        private final val matchResultService: MatchResultService,
        private final val redisTemplate: RedisTemplate<String, Any>,
        private final val newComputerService: NewComputerService,
        private final val aokeDowanloadSchedule: AokeDowanloadSchedule,
        private final val em: EntityManager
) {

    @GetMapping(value = ["/matchs"])
    fun matchs(matchIdx: String): WebResponse {

        val  rsother = otherService.queryMatchByMatchIdx(matchIdx + " " + getWeekDay(matchIdx)) as MutableList<MutableMap<String, String>>
        return WebResponse.success(rsother)

//        var results = otherService.queryMatchByMatchIdx(matchIdx + " " + getWeekDay(matchIdx)) as MutableList<MutableMap<String, String>>
//        if(results.size<15){
//           val  rsother = otherService.queryMatchByMatchIdx(matchIdx)
//            return WebResponse.success(rsother)
//        }
//        return WebResponse.success(results)
    }

    @GetMapping(value = ["/jiaochapan"])
    fun jiaochapan(matchIdx: String): WebResponse {

        val result = redisTemplate.opsForValue().get("jiaochapan:match:$matchIdx")
        if (result != null) {
            return WebResponse.success(result)
        } else {
            val results = computerService.jiaochapan(matchIdx)
            //存入缓存中
            redisTemplate.opsForValue().set(
                    "jiaochapan:match:$matchIdx",
                    results,
                    60,
                    TimeUnit.DAYS
            )
            return WebResponse.success(results)
        }
    }

    @GetMapping(value = ["/companys"])
    fun companys(matchIdx: String): WebResponse {
//        val results = otherService.queryMatchByMatchIdx(getWeekDay())
        return WebResponse.success(companyService.findAll())
    }

    @GetMapping(value = ["ouzhibycompany"])
    fun ouzhibycompany(matchcode: String, company: String): WebResponse {

        var result = ouzhiService.findByMatchCodeAndCompanyOrderByIdAsc(matchcode.toInt(), company)
        if (result.isEmpty()) {
            return WebResponse.success(sfcOuzhiService.findByMatchCodeAndCompanyOrderByIdAsc(matchcode, company))
        }
        return WebResponse.success(result)
    }


    @GetMapping(value = ["rqouzhibycompany"])
    fun rqouzhibycompany(matchcode: String, company: String): WebResponse {
        val list = rangQiuZhiService.findByMatchCodeAndCompanyOrderByIdAsc(matchcode.toInt(), "竞彩官方")
        list.isNotEmpty().also {
            return WebResponse.success(
                    rangQiuZhiService.findByMatchCodeAndCompanyAndRangNumOrderByIdAsc(
                            matchcode.toInt(),
                            company,
                            list[0].rangNum
                    )
            )
        }
        return WebResponse.success()
    }


    //即时凯利
    @GetMapping(value = ["jskl"])
    fun jishikaili(matchcode: String): WebResponse {
        return WebResponse.success(computerService.getJskl(matchcode))
    }


    @GetMapping(value = ["app/matchs"])
    fun appmatchs(matchIdx: String): WebResponse {
        val results = otherService.queryMatchByMatchIdx(matchIdx + " " + getWeekDay(matchIdx))

        val allresult = arrayListOf<Map<String, String>>()

        results.forEach {
            val oz_req = ouzhiService.getMaxRateSeq(it.get("match_code")!!.toInt()) ?: 1
            val rq_req = rangQiuZhiService.getMaxRateSeq(it.get("match_code")!!.toInt()) ?: 1
            val matchResult = matchResultService.findByMatchCode(it.get("match_code").toString())
            val ouzhi = ouzhiService.findByMatchCodeAndRateSeq(it.get("match_code").toString().toInt(), oz_req)[0]
            val rqouzhi = rangQiuZhiService.findByMatchCodeAndRateSeqAndCompany(
                    it.get("match_code").toString().toInt(),
                    rq_req,
                    "竞彩官方"
            ).let {
                if (it.isNotEmpty()) {
                    it[0]
                } else {
                    null
                }
            }
            val obj = it.toMutableMap()
            obj.put("ouzhi_win", ouzhi.oddsWin.toString())
            obj.put("ouzhi_draw", ouzhi.oddsDraw.toString())
            obj.put("ouzhi_lose", ouzhi.oddsLose.toString())
            rqouzhi?.let {
                obj.put("rq_num", rqouzhi.rangNum.toInt().toString())
                obj.put("company", rqouzhi.company.toString())
                obj.put("rq_win", rqouzhi.oddsWin.toString())
                obj.put("rq_draw", rqouzhi.oddsDraw.toString())
                obj.put("rq_lose", rqouzhi.oddsLose.toString())
            }
            matchResult?.let {
                obj.put("match_result", matchResult.scoreDesc)
            }
            allresult.add(obj)
        }
        return WebResponse.success(allresult)
    }

    @GetMapping(value = ["/sfcmatchs"])
    fun sfcmatchs(matchIdx: String): WebResponse {
//        val maxIdx = sfcOuzhiService.getMaxIdx()
        val results = otherService.querySfcMatchByMatchIdx(matchIdx)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/sfccq"])
    fun sfccq(): WebResponse {
        val results = otherService.querySfccq()
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/jisuan"])
    fun jisuan(resultNo: String, matchIdx: String): WebResponse {
        val results = computerService.computerResult(resultNo, matchIdx)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/sfc/jisuan"])
    fun sfcjisuan(resultNo: String, matchIdx: String): WebResponse {
        val results = sfcComputerService.computerResult(resultNo, matchIdx)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/queryOuzhiByCode"])
    fun queryOuzhiByCode(matchCode: String): WebResponse {
        val results = ouzhiService.findByMatchCode(matchCode.toInt())
        return WebResponse.success(results)
    }


    @GetMapping(value = ["/queryLisanByCode"])
    fun queryLisanBycode(matchCode: String): WebResponse {
        val results = lisanResultService.findByMatchCode(matchCode)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/queryRQOuzhiByCode"])
    fun queryRQOuzhiByCode(matchCode: String): WebResponse {
        val results = rangQiuZhiService.findByMatchCode(matchCode.toInt())
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/querySfcOuzhiByCode"])
    fun querySfcOuzhiByCode(matchCode: String): WebResponse {
        val results = sfcOuzhiService.findByMatchCode(matchCode)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/querySfcRQOuzhiByCode"])
    fun querySfcRQOuzhiByCode(matchCode: String): WebResponse {
        val results = sfcRangQiuZhiService.findByMatchCode(matchCode)
        return WebResponse.success(results)
    }


    @GetMapping(value = ["/downloadouzhi"])
    fun downloadouzhi(riqi: String? = null): WebResponse {
        //val results = computerService.computerResult(resultNo,matchIdx)
        val sche = ScheduledTasks(resultService, ouzhiService, rangQiuZhiService, computerService, matchListService)
        //下载数据
        if (riqi != null) {
            sche.downloadOuzhi(riqi)
            sche.downloadRangQiu(riqi)
            val resultsche = DownloadResult(matchResultService, computerService, ouzhiService, rangQiuZhiService)
            resultsche.downloadMatchResult(riqi)
        } else {
            sche.downloadOuzhi()
        }
        //sche.downloadRangQiu()
        return WebResponse.success("下载完成")
    }


    @GetMapping(value = ["/downloadrangqiu"])
    fun downloadrangqiu(riqi: String? = null): WebResponse {
        //val results = computerService.computerResult(resultNo,matchIdx)
        val sche = ScheduledTasks(resultService, ouzhiService, rangQiuZhiService, computerService, matchListService)
        //下载数据
        if (riqi != null) {
            sche.downloadRangQiu(riqi)
        } else {
            sche.downloadRangQiu()
        }

        return WebResponse.success("下载完成")
    }

    @GetMapping(value = ["/queryResultByCode"])
    fun queryResultByCode(matchCode: String): WebResponse {
        val results = newComputerService.getResult(matchCode)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/querySfcResultByCode"])
    fun querySfcResultByCode(matchCode: String): WebResponse {
        val results = newComputerService.getResult(matchCode)
        if(results.isEmpty()){
            return WebResponse.success(newComputerService.getSfcResult(matchCode))
        }
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/saveMarks"])
    fun saveMarks(
            recommend: String,
            conservative: String,
            dashen: String,
            reason: String,
            tag: String,
            matchCode: String,
            seq: Int
    ): WebResponse {
        val mark: Marks = Marks()
        mark.conservative = conservative
        mark.dashen = dashen
        mark.matchCode = matchCode
        mark.reason = reason
        mark.recommend = recommend
        mark.seq = seq
        mark.tag = tag
        marksService.save(mark)
        return WebResponse.success("保存成功")
    }

    @GetMapping(value = ["/queryRecommends"])
    fun queryRecommends(dashen: String, matchIdx: String): WebResponse {
        val results = otherService.queryRecommends(matchIdx + " " + getWeekDay(matchIdx), dashen)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/queryDashen"])
    fun queryDashen(matchIdx: String): WebResponse {
        val results = otherService.queryDashen(matchIdx)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/querySfcRecommends"])
    fun querySfcRecommends(dashen: String, matchIdx: String): WebResponse {
        val results = otherService.querySfcRecommends(matchIdx, dashen)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/querySfcDashen"])
    fun querySfcDashen(matchIdx: String): WebResponse {
        val results = otherService.querySfcDashen(matchIdx)
        return WebResponse.success(results)
    }

    @GetMapping(value = ["/autojisuan"])
    fun autojisuan(): WebResponse {
        val sche = Aoke500DownloadData(resultService, ouzhiService, rangQiuZhiService, computerService, aokeDowanloadSchedule, matchListService, redisTemplate)
        sche.autoComputer()
        return WebResponse.success()
    }

//    @GetMapping(value = "sfc/autojisuan")
//    fun sfcautojisuan(): WebResponse {
//        val sche = DownloadSfcData(sfcOuzhiService, sfcRangQiuZhiService, sfcComputerService)
//        sche.autoComputer()
//        return WebResponse.success()
//    }


    @GetMapping(value = ["/testnew"])
    fun testnew(company: String, matchcode: String): WebResponse {
        return WebResponse.success(newComputerService.newComputerResult(company, matchcode))
    }


    @GetMapping(value = ["/testnew2"])
    fun testnew2(company: String, matchcode: String): WebResponse {
        return WebResponse.success(newComputerService.getallcompanycomputer(company, matchcode))
    }

    @GetMapping(value = ["zyz/test"])
    fun testzyz(company: String, matchcode: String): WebResponse {
        return WebResponse.success(newComputerService.newComputerResult(company, matchcode))
    }

    @GetMapping(value = ["/testnew3"])
    fun testnew3(matchcode: String): WebResponse {
        return WebResponse.success(newComputerService.getallcompany(matchcode))
    }

    @GetMapping(value = ["/pipei"])
    fun pipei(matchcode: String): WebResponse {
        val list = resultService.findByMatchCodeAndResultNoLikeOrderByIdDesc(matchcode)
        val resultLast = list.last()

        val xishu = 0.95

        val resultList = mutableListOf<Map<String, String>>()
        val pipeilist = resultService.queryPipei(
                resultLast.rqNum,
                (resultLast.zztjzbWin * xishu),
                (resultLast.zztjzbDraw * xishu),
                (resultLast.zztjzbLose * xishu),
                (resultLast.zztjzb40Win * xishu),
                (resultLast.zztjzb40Draw * xishu),
                (resultLast.zztjzb40Lose * xishu),
                (resultLast.total40Win * xishu),
                (resultLast.total40Draw * xishu),
                (resultLast.total40Lose * xishu)
        )

        pipeilist.forEach {
            val result = linkedMapOf<String, String>()
            result.put("比赛名称", it.matchTeams)
            result.put("比赛编码", it.matchCode)
            result.put("比赛IDX", it.matchIdx)
            result.put("数据比对时间", SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(it.createDate))
            result.put("让球", it.rqNum.toString())
            //查询赛果
            val matchResult = matchResultService.findByMatchCode(it.matchCode)
            result.put("比赛赛果", matchResult?.scoreDesc ?: "")
            result.put("百家-胜占比", it.zztjzbWin.toString() + "%")
            result.put("百家-平占比", it.zztjzbDraw.toString() + "%")
            result.put("百家-负占比", it.zztjzbLose.toString() + "%")
            result.put("===========TOP40=================", "")
            result.put("TOP40-胜占比", it.zztjzb40Win.toString() + "%")
            result.put("TOP40-平占比", it.zztjzb40Draw.toString() + "%")
            result.put("TOP40-负占比", it.zztjzb40Lose.toString() + "%")
            result.put("===========合计占比=================", "")
            result.put("合计-胜占比", it.total40Win.toString() + "%")
            result.put("合计-平占比", it.total40Draw.toString() + "%")
            result.put("合计-负占比", it.total40Lose.toString() + "%")
            result.put("===========让球占比(${it.rqNum})=================", "")
            result.put("让球-胜占比", it.rqzztjzbWin.toString() + "%")
            result.put("让球-平占比", it.rqzztjzbDraw.toString() + "%")
            result.put("让球-负占比", it.rqzztjzbLose.toString() + "%")
            result.put("===========凯利预警=================", "")
            result.put("凯利预警", it.klAlarmDesc)
            result.put("TOP40凯利预警", it.klAlarm40Desc)
            result.put("让球${it.rqNum}预警", it.rqklyj)
            resultList.add(result)
        }
        return WebResponse.success(resultList)
    }

    @GetMapping(value = ["/testklls"])
    fun testklls(matchcode: String): WebResponse {
        //查询当前比赛
        val list = resultService.findByMatchCodeAndResultNoLikeOrderByIdAsc(matchcode)
        val tmp = list.size
        var start = 0
        //判断最后15次的结果预测离散
        if (list.size > tmp) {
            start = list.size - tmp
        }

        var sheng_tmp = 0.0
        var ping_tmp = 0.0
        var fu_tmp = 0.0
        list.forEachIndexed { index, result ->
            if (index >= start) {
                sheng_tmp += result.zztjzb40Win
                ping_tmp += result.zztjzb40Draw
                fu_tmp += result.zztjzb40Lose
            }
        }

        val avg_sheng = sheng_tmp.div(tmp)
        val avg_ping = ping_tmp.div(tmp)
        val avg_fu = fu_tmp.div(tmp)

        var ls_sheng = 0.0
        var ls_ping = 0.0
        var ls_fu = 0.0
        list.forEachIndexed { index, result ->
            if (index >= start) {
                //println("---->${result.zztjzbWin}-----<<${avg_sheng}")
                ls_sheng += (result.zztjzb40Win - avg_sheng).absoluteValue
                //println((result.zztjzbWin-avg_sheng).absoluteValue)
                ls_ping += (result.zztjzb40Draw - avg_ping).absoluteValue
                ls_fu += (result.zztjzb40Lose - avg_fu).absoluteValue
            }
        }
        val matchResult = matchResultService.findByMatchCode(matchcode)


        return WebResponse.success(
                mapOf(
                        "比赛名称" to list[0].matchTeams,
                        "赛果" to matchResult?.scoreDesc,
                        "曲线离散-胜" to NumberUtil.formatDouble2Num(ls_sheng),
                        "曲线离散-平" to NumberUtil.formatDouble2Num(ls_ping),
                        "曲线离散-负" to NumberUtil.formatDouble2Num(ls_fu),

                        "==========" to "=============",
                        "平均值-胜" to "${avg_sheng}%",
                        "平均值-平" to "${avg_ping}%",
                        "平均值-负" to "${avg_fu}%",
                        "===========" to "=============",
                        "让球数" to list.first().rqNum,
                        "初赔" to "胜：[${list.first().jcplWin}]，平：[${list.first().jcplDraw}]，负：[${list.first().jcplLose}]",
                        "临赔" to "胜：[${list.last().jcplWin}]，平：[${list.last().jcplDraw}]，负：[${list.last().jcplLose}]"
                )
        )
    }

    @GetMapping(value = ["/pipeipeilv"])
    fun pipeipipeipeilv(matchcode: String): WebResponse {
        val list = resultService.findByMatchCodeAndResultNoLikeOrderByIdDesc(matchcode)
        val resultLast = list.first()

        val resultList = mutableListOf<Map<String, String>>()
        var pipeilist = resultService.queryPipeiPeilv(
                (resultLast.jcplWin * 0.98),
                (resultLast.jcplDraw * 0.98),
                (resultLast.jcplLose * 0.98),
                resultLast.rqNum.toInt(), -resultLast.rqNum.toInt()
        )

        val matchOuzhi = ouzhiService.findByMatchCode(matchcode.toInt()).first()

        pipeilist.forEach {
            val tmp = it

            val tmp_ouzhilist = ouzhiService.findByMatchCode(tmp.matchCode.toInt())
            if (tmp_ouzhilist.isEmpty()) {
                return@forEach
            }
            val tmp_ouzhi = tmp_ouzhilist.first()
            if (!matchOuzhi.matchType.equals(tmp_ouzhi.matchType)) {
                return@forEach
            }
            val result = linkedMapOf<String, String>()
            result.put("比赛名称", it.matchTeams)
            result.put("比赛编码", it.matchCode)
            result.put("比赛类型", tmp_ouzhi.matchType)
            result.put("比赛IDX", it.matchIdx)
            result.put("数据比对时间", SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(it.createDate))
            result.put("让球", it.rqNum.toString())
            result.put("竞彩赔率", "【胜：${it.jcplWin}】-【平：${it.jcplDraw}】-【负：${it.jcplLose}】")
            result.put("竞彩让球(${it.rqNum})赔率", "【胜：${it.rqplWin}】-【平：${it.rqplDraw}】-【负：${it.rqplLose}】")
            //查询赛果
            val matchResult = matchResultService.findByMatchCode(it.matchCode)
            result.put("比赛赛果", matchResult?.scoreDesc ?: "")
            result.put("===========合计占比=================", "")
            result.put("合计-胜占比", it.total40Win.toString() + "%")
            result.put("合计-平占比", it.total40Draw.toString() + "%")
            result.put("合计-负占比", it.total40Lose.toString() + "%")
            result.put("===========让球占比(${it.rqNum})=================", "")
            result.put("让球-胜占比", it.rqzztjzbWin.toString() + "%")
            result.put("让球-平占比", it.rqzztjzbDraw.toString() + "%")
            result.put("让球-负占比", it.rqzztjzbLose.toString() + "%")


            var flag = true

            resultList.forEach {
                if (it.get("比赛编码") == tmp.matchCode) {
                    flag = false
                }
            }
            if (matchResult != null && flag) {
                resultList.add(result)
            }
        }
        return WebResponse.success(resultList)
    }


    @GetMapping(value = ["/downloadresult"])
    fun downloadResult(riqi: String? = null): WebResponse {
        //val results = computerService.computerResult(resultNo,matchIdx)
        val sche = DownloadResult(matchResultService, computerService, ouzhiService, rangQiuZhiService)
        //下载数据
        if (riqi != null) {
            sche.downloadMatchResult(riqi)
        } else {
            sche.downloadMatchResult()
        }
        return WebResponse.success("下载完成")
    }

    @GetMapping(value = ["/downloadresultnew"])
    fun downloadResultNew(): WebResponse {
        //val results = computerService.computerResult(resultNo,matchIdx)
        val sche = DownloadResult(matchResultService, computerService, ouzhiService, rangQiuZhiService)
        //下载数据

        for (i: Int in 1..31) {
            var tmp = ""
            if (i < 10) {
                tmp = "0${i}"
            } else {
                tmp = "${i}"
            }
            sche.downloadMatchResult("2018-08-${tmp}")
            sche.downloadMatchResult("2018-09-${tmp}")
            sche.downloadMatchResult("2018-10-${tmp}")
            sche.downloadMatchResult("2018-11-${tmp}")
            sche.downloadMatchResult("2018-12-${tmp}")
            sche.downloadMatchResult("2019-01-${tmp}")
            sche.downloadMatchResult("2019-02-${tmp}")
            sche.downloadMatchResult("2019-03-${tmp}")
            sche.downloadMatchResult("2019-04-${tmp}")
        }

        return WebResponse.success("下载完成")
    }


    @GetMapping(value = ["/matchResult"])
    fun matchResult(matchCode: String): WebResponse {
        val matchResult = matchResultService.findByMatchCode(matchCode)
        return WebResponse.success(matchResult)
    }

    @GetMapping(value = ["/lisan"])
    fun lisan(matchCode: String, rateseq: Int? = null): WebResponse {
        val result = newComputerService.lisanAllCompany(matchCode, rateseq)
        return WebResponse.success(result)
    }


    @GetMapping(value = ["/rdfx"])
    fun lisan(matchIdx: String): WebResponse {
        //查询所有比赛
        val matches = otherService.queryMatchByMatchIdx(matchIdx)
        val list = ArrayList<Map<String, String>>()
        matches.forEach {
            list.add(computerService.rdcomputer(it.get("match_code").toString()))
        }
        return WebResponse.success(list)
    }


    @GetMapping(value = ["/rdfxdc"])
    fun rdfxdc(matchCode: String): WebResponse {
        return WebResponse.success(computerService.rdcomputer(matchCode))
    }

    @GetMapping(value = ["/lisan/fupan"])
    fun lisanComputer(matchCode: String): WebResponse {
        //val result = newComputerService.lisanAllCompany(matchCode,rateseq)
        //查询当前比赛的所有seq
        val rateseqlist = ouzhiService.getSeqByMatchcode(matchCode.toInt())
        rateseqlist.forEach {
            newComputerService.lisanAllCompany(matchCode, it)
        }

        val rangqiuJc = rangQiuZhiService.findOneByMatchCodeAndCompany(matchCode.toInt(), "竞彩官方")[0]
        val rqrateseqlist = rangQiuZhiService.getSeqByMatchcode(matchCode.toInt(), rangqiuJc.rangNum)
        rateseqlist.forEach {
            newComputerService.rqlisanAllCompany(matchCode, it)
        }
        return WebResponse.success()
    }


    /**
     * 获取当日比赛赔率差
     */
    @GetMapping(value = ["/matchsCha"])
    fun computerPlcha(matchIdx: String): WebResponse {
        val results =
                otherService.queryMatchByMatchIdx(matchIdx + " " + getWeekDay(matchIdx)) as MutableList<MutableMap<String, String>>
        val allresultList = mutableListOf<Any>()
        results.forEach {
            val resultMap = mutableMapOf<String, Any>()
            val matchCode = it["match_code"]!!.toInt()
            //获取当前比赛赔率
            //获取最大rateSeq
            val maxReq = ouzhiService.getMaxRateSeq(matchCode)
            val resultList = mutableListOf<Any>()
            //竞彩赔率
            val jc_ouzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, maxReq ?: 0, "竞彩官方")
            val vb_ouzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, maxReq ?: 0, "VBet")
            val pb_ouzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, maxReq ?: 0, "Pinnacle平博")
            val odd_ouzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, maxReq ?: 0, "Oddset")
            val am_ouzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, maxReq ?: 0, "澳门")
            val mh_ouzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, maxReq ?: 0, "香港马会")
            if (jc_ouzhi.isNotEmpty()) {
                val jc_sheng = jc_ouzhi[0].oddsWin
                val jc_ping = jc_ouzhi[0].oddsDraw
                val jc_fu = jc_ouzhi[0].oddsLose
                val jc_fhl = jc_ouzhi[0].returnRates.replace("%", "")

                //100返还率下竞彩的赔率
                val jc_sheng_100 = NumberUtil.formatDouble2Num(jc_sheng * 100.div(jc_fhl.toDouble()))
                val jc_ping_100 = NumberUtil.formatDouble2Num(jc_ping * 100.div(jc_fhl.toDouble()))
                val jc_fu_100 = NumberUtil.formatDouble2Num(jc_fu * 100.div(jc_fhl.toDouble()))

                resultList.add(
                        mapOf(
                                "竞彩公司赔率" to "胜：【" + jc_ouzhi[0].oddsWin + "】-平：【" + jc_ouzhi[0].oddsDraw + "】-负：【" + jc_ouzhi[0].oddsLose + "】-返还率：" + jc_ouzhi[0].returnRates,
                                "竞彩100返还率下赔率" to "胜：【" + NumberUtil.formatDouble2Num(jc_sheng_100) + "】-平：【" + NumberUtil.formatDouble2Num(
                                        jc_ping_100
                                ) + "】-负：【" + NumberUtil.formatDouble2Num(jc_fu_100) + "】"
                        )
                )

                if (vb_ouzhi.isNotEmpty()) {
                    resultList.add(comCha(jc_ouzhi[0], vb_ouzhi[0]))
                }
                if (pb_ouzhi.isNotEmpty()) {
                    resultList.add(comCha(jc_ouzhi[0], pb_ouzhi[0]))
                }
                if (odd_ouzhi.isNotEmpty()) {
                    resultList.add(comCha(jc_ouzhi[0], odd_ouzhi[0]))
                }
                if (mh_ouzhi.isNotEmpty()) {
                    resultList.add(comCha(jc_ouzhi[0], mh_ouzhi[0]))
                }
                if (am_ouzhi.isNotEmpty()) {
                    resultList.add(comCha(jc_ouzhi[0], am_ouzhi[0]))
                }
                resultMap.put("比赛编号", matchCode)
                resultMap.put("比赛名称", it["match_idx"] + it["match_team"])
                resultMap.put("赔率差", resultList)
                allresultList.add(resultMap)
            }

        }
        return WebResponse.success(allresultList)
    }

    fun comCha(jcOuzhi: Ouzhi, comCouzhi: Ouzhi): Map<String, String> {
        val jc_sheng = jcOuzhi.oddsWin
        val jc_ping = jcOuzhi.oddsDraw
        val jc_fu = jcOuzhi.oddsLose
        val jc_fhl = jcOuzhi.returnRates.replace("%", "")

        val com_fhl = comCouzhi.returnRates.replace("%", "").toDouble()

        //100返还率下竞彩的赔率
        val jc_sheng_100 = NumberUtil.formatDouble2Num(jc_sheng * 100.div(jc_fhl.toDouble()))
        val jc_ping_100 = NumberUtil.formatDouble2Num(jc_ping * 100.div(jc_fhl.toDouble()))
        val jc_fu_100 = NumberUtil.formatDouble2Num(jc_fu * 100.div(jc_fhl.toDouble()))


        //100返还率下公司的赔率
        val com_sheng_100 = NumberUtil.formatDouble2Num(comCouzhi.oddsWin * 100.div(com_fhl.toDouble()))
        val com_ping_100 = NumberUtil.formatDouble2Num(comCouzhi.oddsDraw * 100.div(com_fhl.toDouble()))
        val com_fu_100 = NumberUtil.formatDouble2Num(comCouzhi.oddsLose * 100.div(com_fhl.toDouble()))


        //同公司返还率下的赔率
        val jc_sheng_com = NumberUtil.formatDouble2Num(jc_sheng * com_fhl.div(jc_fhl.toDouble()))
        val jc_ping_com = NumberUtil.formatDouble2Num(jc_ping * com_fhl.div(jc_fhl.toDouble()))
        val jc_fu_com = NumberUtil.formatDouble2Num(jc_fu * com_fhl.div(jc_fhl.toDouble()))


        return mapOf(
                "公司名称" to comCouzhi.company,
                "公司赔率" to "胜：【" + NumberUtil.formatDouble2Num(comCouzhi.oddsWin) + "】-平：【" + NumberUtil.formatDouble2Num(
                        comCouzhi.oddsDraw
                ) + "】-负：【" + NumberUtil.formatDouble2Num(comCouzhi.oddsLose) + "】-返还率：【" + comCouzhi.returnRates + "】",
                "公司100返还率下赔率" to "胜：【" + NumberUtil.formatDouble2Num(com_sheng_100) + "】-平：【" + NumberUtil.formatDouble2Num(
                        com_ping_100
                ) + "】-负：【" + NumberUtil.formatDouble2Num(com_fu_100) + "】",
                "同返还率偏离" to "胜：【" + NumberUtil.formatDouble2Num(comCouzhi.oddsWin - jc_sheng_com) + "】-平：【" + NumberUtil.formatDouble2Num(
                        (comCouzhi.oddsDraw - jc_ping_com)
                ) + "】-负：【" + NumberUtil.formatDouble2Num((comCouzhi.oddsLose - jc_fu_com)) + "】",
                "100还率偏离" to "胜：【" + NumberUtil.formatDouble2Num(com_sheng_100 - jc_sheng_100) + "】-平：【" + NumberUtil.formatDouble2Num(
                        com_ping_100 - jc_ping_100
                ) + "】-负：【" + NumberUtil.formatDouble2Num(com_fu_100 - jc_fu_100) + "】",
                "100还率偏离比例" to "胜：【" + NumberUtil.formatDouble2Num((com_sheng_100 - jc_sheng_100).div(com_sheng_100) * 100)
                        + "】-平：【" + NumberUtil.formatDouble2Num((com_ping_100 - jc_ping_100).div(com_ping_100) * 100)
                        + "】-负：【" + NumberUtil.formatDouble2Num((com_fu_100 - jc_fu_100).div(com_fu_100) * 100) + "】",
                "公司凯利值" to "胜：【" + NumberUtil.formatDouble2Num(comCouzhi.klWin) + "】-平：【" + NumberUtil.formatDouble2Num(
                        comCouzhi.klDraw
                ) + "】-负：【" + NumberUtil.formatDouble2Num(comCouzhi.klLose) + "】"

        )

    }


    @Operation(method="历史同赔率曲线")
    @GetMapping(value = ["/historytp"])
    fun historytp(matchCode: Int): WebResponse {
        val keyName = "history:tongpei:$matchCode"

        val maxReq = ouzhiService.getMaxRateSeq(matchCode) ?: 0
        //查询范围
        val temp_qujian = 0.05
        //查询竞猜最新数据
        val matchResult = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, maxReq, "竞彩官方")
        if (matchResult.size > 0) {
            var pipeilist = mutableListOf<MutableMap<String, Any>>()
            if (redisTemplate.opsForValue().get(keyName) != null) {
                pipeilist = redisTemplate.opsForValue().get(keyName) as MutableList<MutableMap<String, Any>>
            }else {
                //判断当前是否开了胜平负盘
                if (matchResult[0].oddsWin > 0) {
                    //胜平负的查询区间
                    var winmax = matchResult[0].oddsWin * (1 + temp_qujian)
                    var winmin = matchResult[0].oddsWin * (1 - temp_qujian)
                    var drawmax = matchResult[0].oddsDraw * (1 + temp_qujian)
                    var drawmin = matchResult[0].oddsDraw * (1 - temp_qujian)
                    var losemax = matchResult[0].oddsLose * (1 + temp_qujian)
                    var losemin = matchResult[0].oddsLose * (1 - temp_qujian)

                    var sql =
                            "SELECT a.match_code ,a.match_team,a.match_idx,b.pl_win as odds_win,b.pl_draw as  odds_draw,b.pl_lose as odds_lose,a.match_type,a.kl_win,a.kl_draw,a.kl_lose ,b.score_desc " +
                                    "FROM `match_result` b LEFT JOIN ouzhi a ON a.`match_code`=b.`match_code`  " +
                                    "WHERE (pl_win BETWEEN $winmin AND $winmax OR pl_lose BETWEEN $winmin AND $winmax ) " +
                                    "      AND pl_draw BETWEEN $drawmin AND $drawmax " +
                                    "      AND (pl_win BETWEEN $losemin AND $losemax OR pl_lose BETWEEN $losemin AND $losemax ) " +
                                    "      AND a.company = '竞彩官方' " +
                                    "      AND a.rate_seq = (select max(c.rate_seq) from ouzhi c  where c.match_code = b.match_code )" +
                                    // "      AND a.match_code !='$matchCode' " +
                                    "      GROUP BY match_code  "
                    val rsquery = em.createNativeQuery(sql)
                    rsquery.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
                    pipeilist = rsquery.resultList as MutableList<MutableMap<String, Any>>
                    redisTemplate.opsForValue().set(
                            keyName,
                            pipeilist,
                            1,
                            TimeUnit.HOURS
                    )
                }
            }

            val model = mutableMapOf<Double, MutableList<Int>>()
            pipeilist.forEach {
                val klList = listOf(it["kl_win"].toString().toDouble(),it["kl_draw"].toString().toDouble(),it["kl_lose"].toString().toDouble())
                val score = it["score_desc"]
                if(!score.toString().isBlank() && klList.isNotEmpty()) {
                    val sc = score!!.toString().split(":")
                    val zhu = sc[0].toInt()
                    val ke = sc[1].toInt()
                    var pos = -1;
                    if(zhu > ke){
                        pos = findPosition(it["kl_win"]!!.toString().toDouble(), klList)
                    }
                    else if(zhu == ke){
                        pos = findPosition(it["kl_draw"]!!.toString().toDouble(), klList)
                    }
                    else if(zhu < ke){
                        pos = findPosition(it["kl_lose"]!!.toString().toDouble(), klList)
                    }
                    //离散系数
                    val lsxs = calculateCoefficient(klList)
                    model.getOrPut(lsxs){ mutableListOf() }.add(pos)
                }
            }
            //离散系数
            val currentKlist = listOf(matchResult[0].klWin,matchResult[0].klDraw,matchResult[0].klLose)
            val currentLsxs = calculateCoefficient(currentKlist)
            val detectAr = intArrayOf(0,0,0,0)
            model.forEach {
                if(it.key >= currentLsxs*0.7 && it.key <= currentLsxs*1.3){
                    it.value.forEach {
                        detectAr[0]++;
                        detectAr[it]++
                    }
                }
            }
            val res = arrayOf("胜","平","负")
            //最小出概率
            val minPer = detectAr[1]/detectAr[0].toDouble()
            val minRes = res[currentKlist.indexOf(currentKlist.min())]
            //最大出概率
            val maxPer = detectAr[2]/detectAr[0].toDouble()
            val maxRes = res[currentKlist.indexOf(currentKlist.max())]
            //中间出概率
            var midPer = detectAr[3]/detectAr[0].toDouble()
            val dup = findDuplicates(currentKlist)
            var idxData = currentKlist.min()
            if(currentKlist.filter { it != currentKlist.min() && it != currentKlist.max() }.isNotEmpty()){
                idxData = currentKlist.filter { it != currentKlist.min() && it != currentKlist.max() }.first()
            }
            var midRes = res[currentKlist.indexOf(idxData)]
            var yuce = "该比赛从"+detectAr[0]+"场比赛总结赔率模型"+currentKlist+"，赛果推荐分布为："+"%.2f".format(minPer)+"概率为"+minRes+","+"%.2f".format(maxPer)+"概率为"+maxRes+","+"%.2f".format(midPer)+"概率为"+midRes
            if(dup != 0.0){
                if(dup == currentKlist.min()){
                    midPer = detectAr[3]/detectAr[0].toDouble() + minPer
                    midRes = "胜平负".replace(maxRes, "")
                    yuce = "该比赛从"+detectAr[0]+"场比赛总结赔率模型"+currentKlist+"，赛果推荐分布为："+"%.2f".format(maxPer)+"概率为"+maxRes+","+"%.2f".format(midPer)+"概率为"+midRes
                } else if (dup == currentKlist.max()){
                    midPer = detectAr[3]/detectAr[0].toDouble() + maxPer
                    midRes = "胜平负".replace(minRes, "")
                    yuce = "该比赛从"+detectAr[0]+"场比赛总结赔率模型"+currentKlist+"，赛果推荐分布为："+"%.2f".format(minPer)+"概率为"+minRes+","+"%.2f".format(midPer)+"概率为"+midRes
                }
            }
            val result = mapOf<String, Any>(
                    "yuce" to yuce,
                    "pipeilist" to pipeilist
            )
            return WebResponse.success(result)
        }
        return WebResponse.success()
    }

    fun findPosition(number: Double, dataset: List<Double>): Int {
        val min = dataset.min()
        val max = dataset.max()
        var middle = min
        if(!dataset.filter { it != min && it != max }.isEmpty()) middle = dataset.filter { it != min && it != max }.first()
        return when {
            number == min -> 1
            number == max -> 2
            number == middle -> 3
            else -> -1
        }
    }

    fun calculateCoefficient(dataset: List<Double>): Double {
        val mean = dataset.average()
        val discrete = calculateStandardDeviation(dataset)
        return discrete / mean
    }

    fun calculateStandardDeviation(dataSet: List<Double>): Double {
        // 计算平均值
        val average = dataSet.average()
        // 计算方差
        val variance = dataSet.map { Math.pow(it - average, 2.0) }.sum() / dataSet.size
        // 计算标准差
        val standardDeviation = Math.sqrt(variance)
        return standardDeviation
    }

    fun findDuplicates(list: List<Double>): Double {
        for (i in 0 until list.size - 1) {
            for (j in i + 1 until list.size) {
                if (list[i] == list[j]) {
                    return list[i]
                }
            }
        }
        return 0.0
    }
}
