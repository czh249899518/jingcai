package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.LisanResult
import com.scroll.jingcai.restful.entity.Result
import com.scroll.jingcai.restful.entity.RqLisanResult
import com.scroll.jingcai.restful.utils.NumberUtil
import org.springframework.cache.annotation.CachePut
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import kotlin.math.absoluteValue

interface NewComputerService {

    /**
     *  参照公司
     *  matchTime:08-22
     *  year:2018年
     */
    fun newComputerResult(company: String, matchCode: String): Map<String, String>

    fun newComputerResult2(company: String, matchCode: String): Map<String, Double>

    fun getallcompany(matchCode: String): Map<String, String>
    fun getallcompanycomputer(company: String, matchCode: String): MutableList<Map<String, String>>

    /**
     * 赔率离散值计算
     */
    fun lisanAllCompany(matchCode: String, matchSeq: Int?): Map<String, String>


    /**
     * 胜负彩-赔率离散值计算
     */
    fun lisanSfcAllCompany(matchCode: String, matchSeq: Int?): Map<String, String>

    /**
     * 让球赔率离散值计算
     */
    fun rqlisanAllCompany(matchCode: String, matchSeq: Int?): Map<String, String>


    fun putResult(matchCode: String): List<Result>
    fun getResult(matchCode: String): List<Result>
    fun getSfcResult(matchCode: String): List<Result>
    fun putSfcResult(matchCode: String): List<Result>

}


@Service
class NewComputerServiceImpl(
    private var resultService: ResultService,
    private var ouzhiService: OuzhiService,
    private var otherService: OtherService,
    private var lisanResultService: LisanResultService,
    private var rqLisanResultService: RqLisanResultService,
    private var sfcOuzhiService: SfcOuzhiService,
    private var rangQiuZhiService: RangQiuZhiService
) : NewComputerService {

    @CachePut(cacheNames = ["COMPUTER_RESULT"], key = "'result:'+#matchCode")
    override fun putResult(matchCode: String): List<Result> {
        val results = resultService.findByMatchCodeAndMatchIdxLikeOrderByResultNo(matchCode, "%周%")
        return results
    }

    @CachePut(cacheNames = ["SFC_COMPUTER_RESULT"], key = "'sfcresult:'+#matchCode")
    override fun putSfcResult(matchCode: String): List<Result> {
        val results = resultService.findByMatchCodeAndMatchIdxLikeOrderByResultNo(matchCode, "%-%")
        return results
    }

    @Cacheable(cacheNames = ["COMPUTER_RESULT"], key = "'result:'+#matchCode")
    override fun getResult(matchCode: String): List<Result> {
        val results = resultService.findByMatchCodeAndMatchIdxLikeOrderByResultNo(matchCode, "%周%")
        return results
    }

    @Cacheable(cacheNames = ["SFC_COMPUTER_RESULT"], key = "'sfcresult:'+#matchCode")
    override fun getSfcResult(matchCode: String): List<Result> {
        val results = resultService.findByMatchCodeAndMatchIdxLikeOrderByResultNo(matchCode, "%-%")
        return results
    }

    override fun newComputerResult(company: String, matchCode: String): Map<String, String> {
        //查询最新数据SEQ
        val matchSeq = ouzhiService.getMaxRateSeq(matchCode.toInt()) ?: 0
        //查询该公司的ouzhi数据
        val companyOuzhilist = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode.toInt(), matchSeq, company)

        if (companyOuzhilist.isEmpty()) {
            return hashMapOf()
        }
        val companyOuzhi = companyOuzhilist.get(0)
        var company_gailv_sheng = formatPercent(companyOuzhi.probWin)
        var company_gailv_ping = formatPercent(companyOuzhi.probDraw)
        var company_gailv_fu = formatPercent(companyOuzhi.probLose)
        //查询该欧赔列表
        val ouzhlist = ouzhiService.findByMatchCodeAndRateSeq(matchCode.toInt(), matchSeq)

        var res_sheng = 0
        var res_ping = 0
        var res_fu = 0

        var res_zhichilidu_sheng = 0.0
        var res_zhichilidu_ping = 0.0
        var res_zhichilidu_fu = 0.0
        ouzhlist.forEach {
            var tmp_gailv_sheng = formatPercent(it.probWin)
            var tmp_gailv_ping = formatPercent(it.probDraw)
            var tmp_gailv_fu = formatPercent(it.probLose)

            if (tmp_gailv_sheng >= company_gailv_sheng) {
                res_sheng += 1

                res_zhichilidu_sheng += NumberUtil.formatDouble2Num((tmp_gailv_sheng - company_gailv_sheng) / tmp_gailv_sheng)

            }
            if (tmp_gailv_ping >= company_gailv_ping) {
                res_ping += 1
                res_zhichilidu_ping += NumberUtil.formatDouble2Num((tmp_gailv_ping - company_gailv_ping) / tmp_gailv_ping)
            }
            if (tmp_gailv_fu >= company_gailv_fu) {
                res_fu += 1
                res_zhichilidu_fu += NumberUtil.formatDouble2Num((tmp_gailv_fu - company_gailv_fu) / tmp_gailv_fu)
            }

        }
        return linkedMapOf(
                "参照公司" to company,
                "比赛名称" to companyOuzhi.matchIdx + "--" + companyOuzhi.matchIdx,
                "支持胜的公司" to res_sheng.toString(),
                "支持胜力度" to NumberUtil.formatDouble2Num(res_zhichilidu_sheng).toString(),
                "支持平的公司" to res_ping.toString(),
                "支持平力度" to NumberUtil.formatDouble2Num(res_zhichilidu_ping).toString(),
                "支持负的公司" to res_fu.toString(),
                "支持负力度" to NumberUtil.formatDouble2Num(res_zhichilidu_fu).toString()
        )
    }


//    override fun newComputerResult(company: String, matchCode: String): Map<String, String> {
//        //查询最新数据SEQ
//        val matchSeq = ouzhiService.getMaxRateSeq(matchCode) ?: 0
//        //查询该公司的ouzhi数据
//        println(matchSeq)
//        val companyOuzhilist = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, matchSeq, company)
//
//        if(companyOuzhilist.isEmpty()){
//             return hashMapOf()
//        }
//        val companyOuzhi= companyOuzhilist[0]
//        return companyOuzhi.let {
//            var company_gailv_sheng = formatPercent(companyOuzhi.probWin)
//            var company_gailv_ping = formatPercent(companyOuzhi.probDraw)
//            var company_gailv_fu = formatPercent(companyOuzhi.probLose)
//            //查询该欧赔列表
//            val ouzhlist = ouzhiService.findByMatchCodeAndRateSeq(matchCode, matchSeq)
//
//            var res_sheng = 0
//
//            //赔率看法升降比,----预计大于实际，代表降比，代表公司担心该结果，反之不担心该结果-----担心波动值越大越容易打出，不担心波动值越大越打不出
//            var res_shengbi_sheng=0.0
//            var res_jiangbi_sheng=0.0
//
//            var res_shengbi_ping=0.0
//            var res_jiangbi_ping=0.0
//
//            var res_shengbi_fu=0.0
//            var res_jiangbi_fu=0.0
//
//
//            var res_ping = 0
//            var res_fu = 0
//
////        val res_zhichilidu_sheng = 0.0
////        val res_zhichilidu_ping = 0.0
////        val res_zhichilidu_fu = 0.0
//            ouzhlist.forEach {
//
//                //预计对比参照公司的实开赔率
//                val tmp_yjpl_sheng = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probWin))
//                val tmp_yjpl_ping = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probDraw))
//                val tmp_yjpl_fu = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probLose))
//
//                val bili_sheng = NumberUtil.formatDouble2Num((tmp_yjpl_sheng - it.oddsWin) / it.oddsWin)
//                val bili_ping = NumberUtil.formatDouble2Num((tmp_yjpl_ping - it.oddsDraw) / it.oddsDraw)
//                val bili_fu = NumberUtil.formatDouble2Num((tmp_yjpl_fu - it.oddsLose) / it.oddsLose)
//
//                res_jiangbi_sheng+=bili_sheng
//
//                res_jiangbi_ping+=bili_ping
//
//                res_jiangbi_fu+=bili_fu
//
//
//                val tmp = arrayOf(bili_sheng, bili_ping, bili_fu)
//                //println("排序前==胜：${tmp[0]}==平：${tmp[1]}==负：${tmp[2]}")
//                tmp.sortDescending()
//                //println("排序后==${tmp[0]}==${tmp[1]}==${tmp[2]}")
//                if (bili_sheng == tmp[0]) {
//                    res_sheng += 1
//                }
//                if (bili_ping == tmp[0]) {
//                    res_ping += 1
//                }
//                if (bili_fu == tmp[0]) {
//                    res_fu += 1
//                }
//
//            }


    //计算初始赔率
//        val chushiouzhlist = ouzhiService.findByMatchCodeAndRateSeq(matchCode, 0)
//        companyOuzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, 0, company)
//
//        chushiouzhlist.forEach {
//
//            //预计对比参照公司的实开赔率
//            val tmp_yjpl_sheng = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probWin))
//            val tmp_yjpl_ping = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probDraw))
//            val tmp_yjpl_fu = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probLose))
//
//            val bili_sheng = NumberUtil.formatDouble2Num((tmp_yjpl_sheng - it.oddsWin) / it.oddsWin)
//            val bili_ping = NumberUtil.formatDouble2Num((tmp_yjpl_ping - it.oddsDraw) / it.oddsDraw)
//            val bili_fu = NumberUtil.formatDouble2Num((tmp_yjpl_fu - it.oddsLose) / it.oddsLose)
//
//            val tmp = arrayOf(bili_sheng, bili_ping, bili_fu)
//            tmp.sortDescending()
//            if (bili_sheng == tmp[0]) {
//                res_sheng += 1
//
//            }
//            if (bili_ping == tmp[0]) {
//                res_ping += 1
//            }
//            if (bili_fu == tmp[0]) {
//                res_fu += 1
//            }
//
//        }
//        val resArray=arrayOf(res_sheng, res_ping, res_fu)
//        val result =  returnResult(resArray)
//            return linkedMapOf(
//                    "参照公司" to company,
//                    "队伍名称" to companyOuzhi.matchTeam,
//                    "比赛编码" to companyOuzhi.matchCode,
//                    "比赛名称" to companyOuzhi.matchIdx + "--" + companyOuzhi.matchIdx,
//                    "比赛赔率" to   "胜：${companyOuzhi.oddsWin}--平：${companyOuzhi.oddsDraw}--负：${companyOuzhi.oddsLose}" ,
//                    //"赛果" to result
//                    "【胜】争议值" to NumberUtil.formatDouble2Num(res_jiangbi_sheng*100).toString(),
//                    //"【胜】升比总数-代表公司不担心该结果" to NumberUtil.formatDouble2Num(res_shengbi_sheng*100).toString(),
//                    "【平】争议值" to NumberUtil.formatDouble2Num(res_jiangbi_ping*100).toString(),
//                    //"【平】升比总数-代表公司不担心该结果" to NumberUtil.formatDouble2Num(res_shengbi_ping*100).toString(),
//                    "【负】争议值" to NumberUtil.formatDouble2Num(res_jiangbi_fu*100).toString()
//                    //"【负】升比总数-代表公司不担心该结果" to NumberUtil.formatDouble2Num(res_shengbi_fu*100).toString()
//            )
//        }
//
//    }


    override fun newComputerResult2(company: String, matchCode: String): Map<String, Double> {
        //查询最新数据SEQ
        val matchSeq = ouzhiService.getMaxRateSeq(matchCode.toInt()) ?: 0
        //查询该公司的ouzhi数据
        //println("${matchCode}--${company}--${matchSeq}")
        val companyOuzhilist = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode.toInt(), matchSeq, company)
        if (companyOuzhilist.isEmpty()) {
            return hashMapOf()
        }
        val companyOuzhi = companyOuzhilist[0]
        return companyOuzhi.let {
            var company_gailv_sheng = formatPercent(companyOuzhi.probWin)
            var company_gailv_ping = formatPercent(companyOuzhi.probDraw)
            var company_gailv_fu = formatPercent(companyOuzhi.probLose)
            //查询该欧赔列表
            val ouzhlist = ouzhiService.findByMatchCodeAndRateSeq(matchCode.toInt(), matchSeq)

            var res_sheng = 0

            //赔率看法升降比,----预计大于实际，代表降比，代表公司担心该结果，反之不担心该结果-----担心波动值越大越容易打出，不担心波动值越大越打不出
            var res_shengbi_sheng = 0.0
            var res_jiangbi_sheng = 0.0

            var res_shengbi_ping = 0.0
            var res_jiangbi_ping = 0.0

            var res_shengbi_fu = 0.0
            var res_jiangbi_fu = 0.0


            var res_ping = 0
            var res_fu = 0

            ouzhlist.forEach {

                //预计对比参照公司的实开赔率
                val tmp_yjpl_sheng = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probWin))
                val tmp_yjpl_ping = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probDraw))
                val tmp_yjpl_fu = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probLose))

                val bili_sheng = NumberUtil.formatDouble2Num((tmp_yjpl_sheng - it.oddsWin) / it.oddsWin)
                val bili_ping = NumberUtil.formatDouble2Num((tmp_yjpl_ping - it.oddsDraw) / it.oddsDraw)
                val bili_fu = NumberUtil.formatDouble2Num((tmp_yjpl_fu - it.oddsLose) / it.oddsLose)

                res_jiangbi_sheng += bili_sheng

                res_jiangbi_ping += bili_ping

                res_jiangbi_fu += bili_fu


                val tmp = arrayOf(bili_sheng, bili_ping, bili_fu)
                //println("排序前==胜：${tmp[0]}==平：${tmp[1]}==负：${tmp[2]}")
                tmp.sortDescending()
                //println("排序后==${tmp[0]}==${tmp[1]}==${tmp[2]}")
                if (bili_sheng == tmp[0]) {
                    res_sheng += 1
                }
                if (bili_ping == tmp[0]) {
                    res_ping += 1
                }
                if (bili_fu == tmp[0]) {
                    res_fu += 1
                }

            }

            return linkedMapOf(
                    "sheng" to NumberUtil.formatDouble2Num(res_jiangbi_sheng),
                    "ping" to NumberUtil.formatDouble2Num(res_jiangbi_ping),
                    "fu" to NumberUtil.formatDouble2Num(res_jiangbi_fu)
            )
        }

    }

    fun returnResult(array: Array<Int>): String {
        val sheng = array[0]
        val ping = array[1]
        val fu = array[2]
        array.sortDescending()
        if (array[0] == sheng) {
            return "胜"
        }
        if (array[0] == ping) {
            return "平"
        }
        if (array[0] == fu) {
            return "负"
        }
        return ""
    }

    override fun getallcompany(matchCode: String): Map<String, String> {
        val companys = ouzhiService.queryCompany(matchCode)
        val resultList = mutableListOf<Map<String, String>>()

        var rs_sheng = 0.0
        var rs_ping = 0.0
        var rs_fu = 0.0

        companys.forEach {
            val result = newComputerResult2(it, matchCode)
            //val tmp = arrayOf(result.get("sheng"), result.get("ping"), result.get("fu"))
            //tmp.sort()
            rs_sheng += result.get("sheng")!!.absoluteValue
            rs_ping += result.get("ping")!!.absoluteValue
            rs_fu += result.get("fu")!!.absoluteValue

//            if(tmp[0]==result.get("sheng")){
//                rs_sheng+=tmp[0]!!
//            }
//            if(tmp[0]==result.get("ping")){
//                rs_ping+=tmp[0]!!
//            }
//            if(tmp[0]==result.get("fu")){
//                rs_fu+=tmp[0]!!
//            }
//
//            if(tmp[1]==result.get("sheng")){
//                rs_sheng+=tmp[1]!!
//            }
//            if(tmp[1]==result.get("ping")){
//                rs_ping+=tmp[1]!!
//            }
//            if(tmp[1]==result.get("fu")){
//                rs_fu+=tmp[1]!!
//            }
        }
        if (companys.isEmpty()) {
            return hashMapOf()
        }
        val companyOuzhilist = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode.toInt(), 0, companys[0])

        if (companyOuzhilist.isEmpty()) {
            return hashMapOf()
        }
        val companyOuzhi = companyOuzhilist[0]
        companyOuzhi.also {
            return linkedMapOf(
                    "公司名称" to companys[0],
                    "队伍名称" to companyOuzhi.matchTeam,
                    "比赛编码" to companyOuzhi.matchCode.toString(),
                    "比赛名称" to companyOuzhi.matchIdx + "--" + companyOuzhi.matchIdx,
                    "比赛赔率" to "胜：${companyOuzhi.oddsWin}--平：${companyOuzhi.oddsDraw}--负：${companyOuzhi.oddsLose}",
                    "【胜】争议值" to NumberUtil.formatDouble2Num(rs_sheng).toString(),
                    "【平】争议值" to NumberUtil.formatDouble2Num(rs_ping).toString(),
                    "【负】争议值" to NumberUtil.formatDouble2Num(rs_fu).toString()
            )
        }
        return linkedMapOf()

    }

    override fun getallcompanycomputer(company: String, resultNo: String): MutableList<Map<String, String>> {
        val companys = resultService.findByResultNo(resultNo)
        val resultList = mutableListOf<Map<String, String>>()
        companys.forEach {
            var rs = getallcompany(it.matchCode)
            resultList.add(rs)
            println(rs.toString())
        }
        return resultList
    }

    fun formatPercent(content: String): Double {
        return content.replace("%", "").toDouble()
    }



    override fun lisanAllCompany(matchCode: String, matchSeq: Int?): Map<String, String> {
        var tmp_matchSeq = matchSeq
        if (tmp_matchSeq == null) {
            tmp_matchSeq = ouzhiService.getMaxRateSeq(matchCode.toInt()) ?: 0
        }

        lisanResultService.findByMatchCodeAndRateSeq(matchCode, tmp_matchSeq)?.also {
            return mapOf<String, String>(
                    "离散最大公司-胜" to it.tjWin.toString(),
                    "离散最大公司-平" to it.tjDraw.toString(),
                    "离散最大公司-负" to it.tjLose.toString(),
                    "离散值-胜" to it.lszWin.toString(),
                    "离散值-平" to it.lszDraw.toString(),
                    "离散值-负" to it.lszLose.toString()
            )
        }
        //查询该欧赔列表
        val ouzhlist = ouzhiService.getByMatchCodeAndRateSeq(matchCode.toInt(), tmp_matchSeq)

        //println("=============${tmp_matchSeq}===========")
        //查询-胜平负平均值
        val avg_sheng = ouzhiService.getAvgWinOdds(matchCode, tmp_matchSeq) ?: 0.0
        val avg_ping = ouzhiService.getAvgDrawOdds(matchCode, tmp_matchSeq) ?: 0.0
        val avg_fu = ouzhiService.getAvgLoseOdds(matchCode, tmp_matchSeq) ?: 0.0


        //离散值
        var lsz_sheng = 0.0
        var lsz_ping = 0.0
        var lsz_fu = 0.0


        //离散结果匹配
        var result_sheng = 0
        var result_ping = 0
        var result_fu = 0
        var count = 0
        ouzhlist.forEach {
//            if (count < maxcount) {
//                count++
//            } else {
//                return@forEach
//            }
            val tmp_lsz_sheng = NumberUtil.formatDouble6Num((it.oddsWin - avg_sheng).absoluteValue.div(avg_sheng))//.div(it.oddsWin))
            val tmp_lsz_ping = NumberUtil.formatDouble6Num((it.oddsDraw - avg_ping).absoluteValue.div(avg_ping))//.div(it.oddsDraw))
            val tmp_lsz_fu = NumberUtil.formatDouble6Num((it.oddsLose - avg_fu).absoluteValue.div(avg_fu))//.div(it.oddsLose))
            val tmp = arrayOf(tmp_lsz_sheng, tmp_lsz_ping, tmp_lsz_fu)
            tmp.sort()

            //println("${matchCode}-----"+JSON.toJSONString(tmp))
            if (tmp_lsz_sheng == tmp[2]) {
                result_sheng += 1
            }
            if (tmp_lsz_ping == tmp[2]) {
                result_ping += 1
            }
            if (tmp_lsz_fu == tmp[2]) {
                result_fu += 1
            }

            if (tmp_lsz_sheng == tmp[1]) {
                result_sheng += 1
            }
            if (tmp_lsz_ping == tmp[1]) {
                result_ping += 1
            }
            if (tmp_lsz_fu == tmp[1]) {
                result_fu += 1
            }
            lsz_sheng += tmp_lsz_sheng
            lsz_ping += tmp_lsz_ping
            lsz_fu += tmp_lsz_fu
        }
        lisanResultService.save(LisanResult().apply {
            this.lszWin = NumberUtil.formatDouble2Num(lsz_sheng)
            this.lszDraw = NumberUtil.formatDouble2Num(lsz_ping)
            this.lszLose = NumberUtil.formatDouble2Num(lsz_fu)
            this.matchCode = matchCode
            this.rateSeq = tmp_matchSeq
            if(ouzhlist.isNotEmpty()){
                this.createDate=ouzhlist[0].createDate
            }
            this.tjWin = result_sheng
            this.tjDraw = result_ping
            this.tjLose = result_fu
        })
        return mapOf<String, String>(
            "离散最大公司-胜" to result_sheng.toString(),
            "离散最大公司-平" to result_ping.toString(),
            "离散最大公司-负" to result_fu.toString(),
            "离散值-胜" to lsz_sheng.toString(),
            "离散值-平" to lsz_ping.toString(),
            "离散值-负" to lsz_fu.toString()
        )
    }


    override fun lisanSfcAllCompany(matchCode: String, matchSeq: Int?): Map<String, String> {
        var tmp_matchSeq = matchSeq
        if (tmp_matchSeq == null) {
            tmp_matchSeq = sfcOuzhiService.getMaxRateSeq(matchCode) ?: 0
        }
        lisanResultService.findByMatchCodeAndRateSeq(matchCode, tmp_matchSeq)?.also {
            return mapOf<String, String>(
                "离散最大公司-胜" to it.tjWin.toString(),
                "离散最大公司-平" to it.tjDraw.toString(),
                "离散最大公司-负" to it.tjLose.toString(),
                "离散值-胜" to it.lszWin.toString(),
                "离散值-平" to it.lszDraw.toString(),
                "离散值-负" to it.lszLose.toString()
            )
        }
        //查询该欧赔列表
        val ouzhlist = sfcOuzhiService.getByMatchCodeAndRateSeq(matchCode, tmp_matchSeq)

        //println("=============${tmp_matchSeq}===========")
        //查询-胜平负平均值
        val avg_sheng = sfcOuzhiService.getAvgWinOdds(matchCode, tmp_matchSeq) ?: 0.0
        val avg_ping = sfcOuzhiService.getAvgDrawOdds(matchCode, tmp_matchSeq) ?: 0.0
        val avg_fu = sfcOuzhiService.getAvgLoseOdds(matchCode, tmp_matchSeq) ?: 0.0


        //离散值
        var lsz_sheng = 0.0
        var lsz_ping = 0.0
        var lsz_fu = 0.0


        //离散结果匹配
        var result_sheng = 0
        var result_ping = 0
        var result_fu = 0
        var count = 0
        ouzhlist.forEach {
//            if (count < maxcount) {
//                count++
//            } else {
//                return@forEach
//            }
            val tmp_lsz_sheng =
                NumberUtil.formatDouble6Num((it.oddsWin - avg_sheng).absoluteValue.div(avg_sheng))//.div(it.oddsWin))
            val tmp_lsz_ping =
                NumberUtil.formatDouble6Num((it.oddsDraw - avg_ping).absoluteValue.div(avg_ping))//.div(it.oddsDraw))
            val tmp_lsz_fu =
                NumberUtil.formatDouble6Num((it.oddsLose - avg_fu).absoluteValue.div(avg_fu))//.div(it.oddsLose))
            val tmp = arrayOf(tmp_lsz_sheng, tmp_lsz_ping, tmp_lsz_fu)
            tmp.sort()

            //println("${matchCode}-----"+JSON.toJSONString(tmp))
            if (tmp_lsz_sheng == tmp[2]) {
                result_sheng += 1
            }
            if (tmp_lsz_ping == tmp[2]) {
                result_ping += 1
            }
            if (tmp_lsz_fu == tmp[2]) {
                result_fu += 1
            }

            if (tmp_lsz_sheng == tmp[1]) {
                result_sheng += 1
            }
            if (tmp_lsz_ping == tmp[1]) {
                result_ping += 1
            }
            if (tmp_lsz_fu == tmp[1]) {
                result_fu += 1
            }
            lsz_sheng += tmp_lsz_sheng
            lsz_ping += tmp_lsz_ping
            lsz_fu += tmp_lsz_fu
        }
        lisanResultService.save(LisanResult().apply {
            this.lszWin = NumberUtil.formatDouble2Num(lsz_sheng)
            this.lszDraw = NumberUtil.formatDouble2Num(lsz_ping)
            this.lszLose = NumberUtil.formatDouble2Num(lsz_fu)
            this.matchCode = matchCode
            this.rateSeq = tmp_matchSeq
            if (ouzhlist.isNotEmpty()) {
                this.createDate = ouzhlist[0].createDate
            }
            this.tjWin = result_sheng
            this.tjDraw = result_ping
            this.tjLose = result_fu
        })
        return mapOf<String, String>(
            "离散最大公司-胜" to result_sheng.toString(),
            "离散最大公司-平" to result_ping.toString(),
            "离散最大公司-负" to result_fu.toString(),
            "离散值-胜" to lsz_sheng.toString(),
            "离散值-平" to lsz_ping.toString(),
            "离散值-负" to lsz_fu.toString()
        )
    }

    override fun rqlisanAllCompany(matchCode: String, matchSeq: Int?): Map<String, String> {
        val maxcount = 20

        var tmp_matchSeq = matchSeq
        if (tmp_matchSeq == null) {
            tmp_matchSeq = rangQiuZhiService.getMaxRateSeq(matchCode.toInt()) ?: 0
        }


        rqLisanResultService.findByMatchCodeAndRateSeq(matchCode, tmp_matchSeq)?.also {
            return mapOf<String, String>(
                    "离散最大公司-胜" to it.tjWin.toString(),
                    "离散最大公司-平" to it.tjDraw.toString(),
                    "离散最大公司-负" to it.tjLose.toString(),
                    "离散值-胜" to it.lszWin.toString(),
                    "离散值-平" to it.lszDraw.toString(),
                    "离散值-负" to it.lszLose.toString()
            )
        }
        //获取竞彩让球数据
        val rangqiuJc = rangQiuZhiService.findOneByMatchCodeAndCompany(matchCode.toInt(),"竞彩官方")[0]


        //查询该欧赔列表
        val ouzhlist = rangQiuZhiService.findByMatchCodeAndRateSeqAndRangNum(matchCode.toInt(), tmp_matchSeq,rangqiuJc.rangNum)

        //println("=============${tmp_matchSeq}===========")
        //查询-胜平负平均值
        val avg_sheng = rangQiuZhiService.getAvgWinOdds(matchCode, tmp_matchSeq,rangqiuJc.rangNum,maxcount) ?: 0.0
        val avg_ping = rangQiuZhiService.getAvgDrawOdds(matchCode, tmp_matchSeq,rangqiuJc.rangNum,maxcount) ?: 0.0
        val avg_fu = rangQiuZhiService.getAvgLoseOdds(matchCode, tmp_matchSeq,rangqiuJc.rangNum,maxcount) ?: 0.0


        //离散值
        var lsz_sheng = 0.0
        var lsz_ping = 0.0
        var lsz_fu = 0.0


        //离散结果匹配
        var result_sheng = 0
        var result_ping = 0
        var result_fu = 0
        var count = 0
        ouzhlist.forEach {
            if (count < maxcount) {
                count++
            } else {
                return@forEach
            }
            val tmp_lsz_sheng = NumberUtil.formatDouble2Num((it.oddsWin - avg_sheng).absoluteValue.div(avg_sheng))//.div(it.oddsWin))
            val tmp_lsz_ping = NumberUtil.formatDouble2Num((it.oddsDraw - avg_ping).absoluteValue.div(avg_ping))//.div(it.oddsDraw))
            val tmp_lsz_fu = NumberUtil.formatDouble2Num((it.oddsLose - avg_fu).absoluteValue.div(avg_fu))//.div(it.oddsLose))
            val tmp = arrayOf(tmp_lsz_sheng, tmp_lsz_ping, tmp_lsz_fu)
            tmp.sort()

            //println("${matchCode}-----"+JSON.toJSONString(tmp))
            if (tmp_lsz_sheng == tmp[2]) {
                result_sheng += 1
            }
            if (tmp_lsz_ping == tmp[2]) {
                result_ping += 1
            }
            if (tmp_lsz_fu == tmp[2]) {
                result_fu += 1
            }

            if (tmp_lsz_sheng == tmp[1]) {
                result_sheng += 1
            }
            if (tmp_lsz_ping == tmp[1]) {
                result_ping += 1
            }
            if (tmp_lsz_fu == tmp[1]) {
                result_fu += 1
            }
            lsz_sheng += tmp_lsz_sheng
            lsz_ping += tmp_lsz_ping
            lsz_fu += tmp_lsz_fu
        }
        if(ouzhlist.isNotEmpty()){
            rqLisanResultService.save(RqLisanResult().apply {
                this.lszWin = NumberUtil.formatDouble2Num(lsz_sheng)
                this.rqNum=rangqiuJc.rangNum
                this.lszDraw = NumberUtil.formatDouble2Num(lsz_ping)
                this.lszLose = NumberUtil.formatDouble2Num(lsz_fu)
                this.matchCode = matchCode
                this.rateSeq = tmp_matchSeq
                this.createDate=ouzhlist[0].createDate
                this.tjWin = result_sheng
                this.tjDraw = result_ping
                this.tjLose = result_fu
            })
        }

        return mapOf<String, String>(
                "离散最大公司-胜" to result_sheng.toString(),
                "离散最大公司-平" to result_ping.toString(),
                "离散最大公司-负" to result_fu.toString(),
                "离散值-胜" to lsz_sheng.toString(),
                "离散值-平" to lsz_ping.toString(),
                "离散值-负" to lsz_fu.toString()
        )
    }

}