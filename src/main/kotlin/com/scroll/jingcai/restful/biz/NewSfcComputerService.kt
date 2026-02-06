package com.scroll.jingcai.restful.biz

import com.psjy.api.exception.SimpleException
import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.Result
import com.scroll.jingcai.restful.utils.NumberUtil
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.text.SimpleDateFormat
import kotlin.math.absoluteValue

interface NewSfcComputerService {

    /**
     *  参照公司
     *  matchTime:08-22
     *  year:2018年
     */
    fun newComputerResult(company: String, matchCode: String): Map<String, String>
    fun newComputerResult2(company: String, matchCode: String): Map<String, Double>

    fun getallcompany(matchCode: String): Map<String, String>
    fun getallcompanycomputer(company: String,matchCode: String): MutableList<Map<String, String>>
}


@Service
class NewSfcComputerServiceImpl(
        private var resultService: ResultService,
        private var sfcOuzhiService: SfcOuzhiService,
        private var otherService: OtherService,
        private var rangQiuZhiService: RangQiuZhiService
) : NewSfcComputerService {


//    override fun newComputerResult(company: String, matchCode: String): Map<String, String> {
//        //查询最新数据SEQ
//        val matchSeq = ouzhiService.getMaxRateSeq(matchCode) ?: 0
//        //查询该公司的ouzhi数据
//        val companyOuzhi = ouzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, matchSeq, company)
//
//        var company_gailv_sheng = formatPercent(companyOuzhi.probWin)
//        var company_gailv_ping = formatPercent(companyOuzhi.probDraw)
//        var company_gailv_fu = formatPercent(companyOuzhi.probLose)
//        //查询该欧赔列表
//        val ouzhlist = ouzhiService.findByMatchCodeAndRateSeq(matchCode, matchSeq)
//
//        var res_sheng = 0
//        var res_ping = 0
//        var res_fu = 0
//
//        var res_zhichilidu_sheng = 0.0
//        var res_zhichilidu_ping = 0.0
//        var res_zhichilidu_fu = 0.0
//        ouzhlist.forEach {
//            var tmp_gailv_sheng = formatPercent(it.probWin)
//            var tmp_gailv_ping = formatPercent(it.probDraw)
//            var tmp_gailv_fu = formatPercent(it.probLose)
//
//            if (tmp_gailv_sheng >= company_gailv_sheng) {
//                res_sheng += 1
//
//                res_zhichilidu_sheng += NumberUtil.formatDouble2Num((tmp_gailv_sheng - company_gailv_sheng) / tmp_gailv_sheng)
//
//            }
//            if (tmp_gailv_ping >= company_gailv_ping) {
//                res_ping += 1
//                res_zhichilidu_ping += NumberUtil.formatDouble2Num((tmp_gailv_ping - company_gailv_ping) / tmp_gailv_ping)
//            }
//            if (tmp_gailv_fu >= company_gailv_fu) {
//                res_fu += 1
//                res_zhichilidu_fu += NumberUtil.formatDouble2Num((tmp_gailv_fu - company_gailv_fu) / tmp_gailv_fu)
//            }
//
//        }
//        return linkedMapOf(
//                "参照公司" to company,
//                "比赛名称" to companyOuzhi.matchIdx + "--" + companyOuzhi.matchIdx,
//                "支持胜的公司" to res_sheng.toString(),
//                "支持胜力度" to NumberUtil.formatDouble2Num(res_zhichilidu_sheng).toString(),
//                "支持平的公司" to res_ping.toString(),
//                "支持平力度" to NumberUtil.formatDouble2Num(res_zhichilidu_ping).toString(),
//                "支持负的公司" to res_fu.toString(),
//                "支持负力度" to NumberUtil.formatDouble2Num(res_zhichilidu_fu).toString()
//        )
//    }


    override fun newComputerResult(company: String, matchCode: String): Map<String, String> {
        //查询最新数据SEQ
        val matchSeq = sfcOuzhiService.getMaxRateSeq(matchCode) ?: 0
        //查询该公司的ouzhi数据
        println(matchSeq)
        val companyOuzhiList = sfcOuzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, matchSeq, company)
        if(companyOuzhiList.isEmpty()){
            return mapOf()
        }
        val companyOuzhi=companyOuzhiList[0]

        var company_gailv_sheng = formatPercent(companyOuzhi.probWin)
        var company_gailv_ping = formatPercent(companyOuzhi.probDraw)
        var company_gailv_fu = formatPercent(companyOuzhi.probLose)
        //查询该欧赔列表
        val ouzhlist = sfcOuzhiService.findByMatchCodeAndRateSeq(matchCode, matchSeq)

        var res_sheng = 0

        //赔率看法升降比,----预计大于实际，代表降比，代表公司担心该结果，反之不担心该结果-----担心波动值越大越容易打出，不担心波动值越大越打不出
        var res_shengbi_sheng=0.0
        var res_jiangbi_sheng=0.0

        var res_shengbi_ping=0.0
        var res_jiangbi_ping=0.0

        var res_shengbi_fu=0.0
        var res_jiangbi_fu=0.0


        var res_ping = 0
        var res_fu = 0

//        val res_zhichilidu_sheng = 0.0
//        val res_zhichilidu_ping = 0.0
//        val res_zhichilidu_fu = 0.0
        ouzhlist.forEach {

            //预计对比参照公司的实开赔率
            val tmp_yjpl_sheng = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probWin))
            val tmp_yjpl_ping = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probDraw))
            val tmp_yjpl_fu = NumberUtil.divideDouble2(formatPercent(it.returnRates), formatPercent(companyOuzhi.probLose))

            val bili_sheng = NumberUtil.formatDouble2Num((tmp_yjpl_sheng - it.oddsWin) / it.oddsWin)
            val bili_ping = NumberUtil.formatDouble2Num((tmp_yjpl_ping - it.oddsDraw) / it.oddsDraw)
            val bili_fu = NumberUtil.formatDouble2Num((tmp_yjpl_fu - it.oddsLose) / it.oddsLose)

            res_jiangbi_sheng+=bili_sheng

            res_jiangbi_ping+=bili_ping

            res_jiangbi_fu+=bili_fu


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
        return linkedMapOf(
                "参照公司" to company,
                "队伍名称" to companyOuzhi.matchTeam,
                "比赛编码" to companyOuzhi.matchCode,
                "比赛名称" to companyOuzhi.matchIdx + "--" + companyOuzhi.matchIdx,
                "比赛赔率" to   "胜：${companyOuzhi.oddsWin}--平：${companyOuzhi.oddsDraw}--负：${companyOuzhi.oddsLose}" ,
                //"赛果" to result
                "【胜】争议值" to NumberUtil.formatDouble2Num(res_jiangbi_sheng*100).toString(),
                //"【胜】升比总数-代表公司不担心该结果" to NumberUtil.formatDouble2Num(res_shengbi_sheng*100).toString(),
                "【平】争议值" to NumberUtil.formatDouble2Num(res_jiangbi_ping*100).toString(),
                //"【平】升比总数-代表公司不担心该结果" to NumberUtil.formatDouble2Num(res_shengbi_ping*100).toString(),
                "【负】争议值" to NumberUtil.formatDouble2Num(res_jiangbi_fu*100).toString()
                //"【负】升比总数-代表公司不担心该结果" to NumberUtil.formatDouble2Num(res_shengbi_fu*100).toString()
        )

    }







    override fun newComputerResult2(company: String, matchCode: String): Map<String, Double> {
        //查询最新数据SEQ
        val matchSeq = sfcOuzhiService.getMaxRateSeq(matchCode) ?: 0
        //查询该公司的ouzhi数据
        val companyOuzhiList = sfcOuzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, matchSeq, company)
        if(companyOuzhiList.isEmpty()){
            return mapOf()
        }
        val companyOuzhi=companyOuzhiList[0]
        var company_gailv_sheng = formatPercent(companyOuzhi.probWin)
        var company_gailv_ping = formatPercent(companyOuzhi.probDraw)
        var company_gailv_fu = formatPercent(companyOuzhi.probLose)
        //查询该欧赔列表
        val ouzhlist = sfcOuzhiService.findByMatchCodeAndRateSeq(matchCode, matchSeq)

        var res_sheng = 0

        //赔率看法升降比,----预计大于实际，代表降比，代表公司担心该结果，反之不担心该结果-----担心波动值越大越容易打出，不担心波动值越大越打不出
        var res_shengbi_sheng=0.0
        var res_jiangbi_sheng=0.0

        var res_shengbi_ping=0.0
        var res_jiangbi_ping=0.0

        var res_shengbi_fu=0.0
        var res_jiangbi_fu=0.0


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

            res_jiangbi_sheng+=bili_sheng

            res_jiangbi_ping+=bili_ping

            res_jiangbi_fu+=bili_fu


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

    fun returnResult(array: Array<Int>):String{
        val sheng=array[0]
        val ping=array[1]
        val fu=array[2]
        array.sortDescending()
        if(array[0]==sheng){
            return "胜"
        }
        if(array[0]==ping){
            return "平"
        }
        if(array[0]==fu){
            return "负"
        }
        return ""
    }
    override fun getallcompany(matchCode: String): Map<String, String> {
        val companys = sfcOuzhiService.queryCompany(matchCode)
        val resultList = mutableListOf<Map<String, String>>()

        var rs_sheng = 0.0
        var rs_ping = 0.0
        var rs_fu= 0.0

        companys.forEach {
            val result = newComputerResult2(it, matchCode)
            //val tmp = arrayOf(result.get("sheng"), result.get("ping"), result.get("fu"))
            //tmp.sort()
            rs_sheng+=result.get("sheng")!!.absoluteValue
            rs_ping+=result.get("ping")!!.absoluteValue
            rs_fu+=result.get("fu")!!.absoluteValue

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
        val companyOuzhiList =  sfcOuzhiService.findByMatchCodeAndRateSeqAndCompany(matchCode, 0, companys[0])
        if(companyOuzhiList.isEmpty()){
            return mapOf()
        }
        val companyOuzhi=companyOuzhiList[0]
        companyOuzhi?.also {
            return linkedMapOf(
                    "公司名称" to companys[0],
                    "队伍名称" to companyOuzhi.matchTeam,
                    "比赛编码" to companyOuzhi.matchCode,
                    "比赛名称" to companyOuzhi.matchIdx + "--" + companyOuzhi.matchIdx,
                    "比赛赔率" to   "胜：${companyOuzhi.oddsWin}--平：${companyOuzhi.oddsDraw}--负：${companyOuzhi.oddsLose}" ,
                    "【胜】争议值" to NumberUtil.formatDouble2Num(rs_sheng).toString(),
                    "【平】争议值" to NumberUtil.formatDouble2Num(rs_ping).toString(),
                    "【负】争议值" to NumberUtil.formatDouble2Num(rs_fu).toString()
            )
        }
        return linkedMapOf()

    }

    override fun getallcompanycomputer(company: String,resultNo: String): MutableList<Map<String, String>> {
       val companys = resultService.findByResultNo(resultNo)
      val resultList = mutableListOf<Map<String, String>>()
        companys.forEach {
            var rs= getallcompany(it.matchCode)
            resultList.add(rs)
            println(rs.toString())
        }
        return resultList
    }

    fun formatPercent(content: String): Double {
        return content.replace("%", "").toDouble()
    }

}