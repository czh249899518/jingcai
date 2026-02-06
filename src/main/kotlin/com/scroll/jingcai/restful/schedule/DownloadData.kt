package com.scroll.jingcai.restful.schedule

import com.scroll.jingcai.restful.biz.*
import com.scroll.jingcai.restful.entity.MatchList
import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.RangQiuZhi
import com.scroll.jingcai.restful.utils.JingcaiConstant
import com.scroll.jingcai.restful.utils.NumberUtil
import com.scroll.jingcai.restful.utils.dateToStamp
import com.scroll.jingcai.restful.utils.getYear
import org.apache.commons.lang3.time.DateUtils
import org.apache.commons.logging.LogFactory
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

@Component
class ScheduledTasks(
    val resultService: ResultService,
    val ouzhiService: OuzhiService,
    val rangQiuZhiService: RangQiuZhiService,
    val computerService: ComputerService,
    val matchListService: MatchListService
) {

    val log = LogFactory.getLog(ScheduledTasks::class.java)!!

    private val dateFormat = SimpleDateFormat("HH:mm:ss")


//    @Scheduled(cron="0 36 16 * * *")
//    fun CalData() {
//        val dir = "d:/data/"
//        val tmp = "20180816\\2130\\"
//        // val tmp = "历史数据\\20180802\\1840\\"
//        //val tmp = "1030\\"
//        val sfbcal = SfbCal()
//        sfbcal.tmp_lisan = 100.0
//
//        var dirfile = File(dir + tmp)
//        //循环该路径下所有文件
//        if (dirfile.isDirectory) {
//            val filelist = dirfile.listFiles()
//            var tmp_filename = ""
////            var res = Result()
////            res.avgChangeIdx = ""
//            filelist.forEach {
//                if (it.isFile) {
//                    if (tmp_filename == it.name.substring(0, it.name.indexOf("("))) {
//
//                    } else {
//                        tmp_filename = it.name.substring(0, it.name.indexOf("("))
//                        println()
//                        println()
//                        println("==================" + it.name.substring(0, it.name.indexOf("(")) + "========================")
//                    }
//                    if (it.name.indexOf("(让球指数)") < 0) {
//                        var allmap = sfbcal.readExcel(it)
//                        sfbcal.readExcelPeilv(it)
//                        println("--------------TOP40家凯利分析--------------")
//                        var top40Map = sfbcal.readExcelTop40(it)
//
//                        println("【TOP40和百家统计合计】：胜：${sfbcal.formatDouble2Num(allmap!!.get("result_sheng")!!.plus(top40Map!!.get("result_sheng")!!))}%，平：${sfbcal.formatDouble2Num(allmap.get("result_ping")!!.plus(top40Map.get("result_ping")!!))}%，负：${sfbcal.formatDouble2Num(allmap.get("result_fu")!!.plus(top40Map.get("result_fu")!!))}%")
//                        println("--------------初始凯利分析--------------")
//                        sfbcal . readExcelChushi (it)
//
//
//                    } else {
//                        //代表为让球
//                        println("----以下为让球数据----")
//                        sfbcal.readExcelRangqiu(it)
//                        println("----以下为反让球数据----")
//                        sfbcal.readExcelFanRangqiu(it)
//                    }
//                }
//            }
//        }
//    }

    //@Scheduled(fixedRate = (60 * 1000 * 120).toLong(),initialDelay=1000)
    fun downloadOuzhi(riqi: String? = null) {
        println("======================获取近期开盘公司全称========================")
        val companysName = ouzhiService.queryAllCompany()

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
                val companyNameList = companysName.toMutableList()
                rates.forEach {
                    val data = Ouzhi()
                    data.matchCode = fid.toInt()
                    data.matchIdx = matchIdx
                    data.matchType = matchType
                    data.matchTime = matchTime
                    data.matchTeam = matchTeam
                    val tds: Elements = it.select("td")
                    //data.company = tds[1].attr("title")
                    data.company = removeWithPriority(companyNameList, tds[1].attr("title"),isRemove = true)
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
            val companyNameList = companysName.toMutableList()
            rates.forEach {
                var data = Ouzhi()
                data.matchCode = fid.toInt()
                data.matchIdx = matchIdx
                data.matchType = matchType
                data.matchTime = matchTime
                data.matchTeam = matchTeam

                val tds: Elements = it.select("td")
                //data.company = tds[1].attr("title")
                data.company = removeWithPriority(companyNameList, tds[1].attr("title"),isRemove = true)
                data.cid = it.attr("aid")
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
                    val companyNameList = companysName.toMutableList()
                    for ((index, value) in pageRates.withIndex()) {
                        val data = Ouzhi()
                        data.matchCode = fid.toInt()
                        data.matchIdx = matchIdx
                        data.matchType = matchType
                        data.matchTime = matchTime
                        data.matchTeam = matchTeam
                        //data.company = value.text()
                        data.company = removeWithPriority(companyNameList, value.text(),isRemove = true)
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
                val companyNameList = companysName.toMutableList()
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
                    //data.company = value.text()
                    data.company = removeWithPriority(companyNameList, value.text(),isRemove = true)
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
     * 下载让球指数
     */
    //@Scheduled(cron="0 36 16 * * ? ")
    //每120分钟执行一次
    //@Scheduled(fixedRate = (60 * 1000 * 120).toLong(),initialDelay=1000)
    fun downloadRangQiu(riqi: String? = null) {
        var downloadurl = "https://odds.500.com/"
        riqi?.let {
            downloadurl += "index_jczq_${riqi}.shtml"
        }
        println("======================获取近期开盘公司全称========================")
        val companysName = rangQiuZhiService.queryAllCompany()
        println(companysName)
        println("=========================启动让球定时任务${downloadurl}==========================")
        val doc = DownloadUtils.jsoupConnect(downloadurl)
        val matchs: Elements = doc.select("#main-tbody tr")
        var idx = 0
        val objList = ArrayList<RangQiuZhi>()
        while (idx < matchs.size) {
            val fid = matchs[idx].attr("data-fid")
            val tds: Elements = matchs[idx].select("td")
            val matchIdx = tds[0].select("label").text()
            val matchType = tds[1].select("a").text()
            val matchTime = tds[3].text()
            val matchTeam = tds[4].select("a").text() + "VS" + tds[6].select("a").text()
            println("===下载让球中-${matchIdx}===")
            val matchScore = tds[5].select("span").text()

            val matchTime2 = getYear() + "-" + matchTime
            if (Date().after(dateToStamp(matchTime2))) {
                idx += 2
                continue
            }
            if (DateUtils.addDays(Date(), 1).before(dateToStamp(matchTime2))) {
                println(dateToStamp(matchTime2))
                idx += 2
                continue
            }

            if (matchScore.isNotBlank() && riqi == null) {
                idx += 2
                continue
            }
            //获取首页30条
            var ouzhiDoc =
                DownloadUtils.jsoupConnect("https://odds.500.com/fenxi/rangqiu-$fid.shtml?lot=all")//Document //= Jsoup.connect("https://odds.500.com/fenxi/rangqiu-$fid.shtml").timeout(10*1000).get()

//            try {
//               .timeout(10 * 1000).get()
//            } catch (e: Exception) {
//                println("=====================$fid===出现异常，271行=================")
//                e.printStackTrace()
//                ouzhiDoc = Jsoup.connect("https://odds.500.com/fenxi/rangqiu-$fid.shtml").timeout(10 * 1000).get()
//            }
            val rates: Elements = ouzhiDoc.select("#datatb [ttl=zy]")
            var maxSeq = rangQiuZhiService.getMaxRateSeq(fid.toInt())
            maxSeq = if (maxSeq == null) 0 else maxSeq
            var tmpFlag = true
            if (maxSeq == 0) {
                val companyNameList = companysName.toMutableList()
                val ratesIteraor = rates.listIterator()
                while(ratesIteraor.hasNext()){
                    val it = ratesIteraor.next()
                    val next = if (ratesIteraor.hasNext()) rates[ratesIteraor.nextIndex()] else null//获取下一个元素，判断公司结束
                    var data = RangQiuZhi()
                    data.matchCode = fid.toInt()
                    data.matchIdx = matchIdx
                    data.matchType = matchType
                    data.matchTime = matchTime
                    data.matchTeam = matchTeam
                    //当前让球数
                    val tds: Elements = it.select("td")
                    data.rangNum = tds[2].text().toDouble()
                    //下一个让球数
                    var isRemove = false
                    if(next != null) {
                        val nextTds: Elements = next!!.select("td")
                        isRemove = nextTds[2].text().toDouble() <= data.rangNum
                    }else{
                        isRemove = true
                    }
                    //data.company = tds[1].attr("title")
                    data.company = removeWithPriority(companyNameList, tds[1].attr("title"), isRemove)

                    if (data.company.isBlank() && tmpFlag) {
                        data.company = "竞彩官方"
                        tmpFlag = false
                    } else if (data.company.isBlank() && !tmpFlag) {
                        data.company = "立博"
                    }

                    data.oddsWin = tds[4].text().toDouble()
                    data.oddsDraw = tds[5].text().toDouble()
                    data.oddsLose = tds[6].text().toDouble()

                    data.probWin = tds[11].text()
                    data.probDraw = tds[12].text()
                    data.probLose = tds[13].text()

                    data.returnRates = tds[18].text()

                    data.klWin = tds[21].text().toDouble()
                    data.klDraw = tds[22].text().toDouble()
                    data.klLose = tds[23].text().toDouble()
                    objList.add(data)
                }
            }
            val companyNameList = companysName.toMutableList()
            val ratesIteraor = rates.listIterator()
            while(ratesIteraor.hasNext()){
                val it = ratesIteraor.next()
                val next = if (ratesIteraor.hasNext()) rates[ratesIteraor.nextIndex()] else null//获取下一个元素，判断公司结束
                var data = RangQiuZhi()
                data.matchCode = fid.toInt()
                data.matchIdx = matchIdx
                data.matchType = matchType
                data.matchTime = matchTime
                data.matchTeam = matchTeam
                val tds: Elements = it.select("td")
                //当前让球数
                data.rangNum = tds[2].text().toDouble()
                //下一个让球数
                var isRemove = false
                if(next != null) {
                    val nextTds: Elements = next!!.select("td")
                    isRemove = nextTds[2].text().toDouble() <= data.rangNum
                }else{
                    isRemove = true
                }
                //data.company = tds[1].attr("title")
                data.company = removeWithPriority(companyNameList, tds[1].attr("title"), isRemove)
                if (data.company.isBlank() && tmpFlag) {
                    data.company = "竞彩官方"
                    tmpFlag = false
                } else if (data.company.isBlank() && !tmpFlag) {
                    data.company = "立博"
                }
                data.rateSeq = maxSeq!!.plus(1)

                data.oddsWin = tds[7].text().toDouble()
                data.oddsDraw = tds[8].text().toDouble()
                data.oddsLose = tds[9].text().toDouble()

                data.probWin = tds[14].text()
                data.probDraw = tds[15].text()
                data.probLose = tds[16].text()

                data.returnRates = tds[19].text()

                data.klWin = tds[24].text().toDouble()
                data.klDraw = tds[25].text().toDouble()
                data.klLose = tds[26].text().toDouble()
                objList.add(data)
            }
            //翻页查询
            var pageDoc: Document //= Jsoup.connect("https://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1&lot=all").timeout(10*1000).get()
            pageDoc =
                DownloadUtils.jsoupConnect("https://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=30&r=1&style=0&guojia=0&chupan=1")

            var pageRates: Elements = pageDoc.select(".quancheng")
            var nums: Elements = pageDoc.select("td")
            var seq = 60
            while (pageRates.size > 0) {
                val p = Pattern.compile("</p> (\\-|\\+)?\\d+(\\.\\d+)?")
                val m = p.matcher(pageDoc.toString())
                val list = ArrayList<String>()
                while (m.find()) {
                    val fid = m.group(0)
                    list.add(fid.substring(5, fid.length))
                }
                if (maxSeq == 0) {
                    val companyNameList = companysName.toMutableList()
                   for ((index, value) in pageRates.withIndex()) {
                        var data = RangQiuZhi()
                        data.matchCode = fid.toInt()
                        data.matchIdx = matchIdx
                        data.matchType = matchType
                        data.matchTime = matchTime
                        data.matchTeam = matchTeam
                        data.rangNum = list[index].toDouble()
                        val isRemove = if(index+1 == list.size) true else list[index+1].toDouble() <= data.rangNum
                        //data.company = value.text()
                        data.company = removeWithPriority(companyNameList, value.text(), isRemove)

                        data.oddsWin = nums[index * 20 + 0].text().toDouble()
                        data.oddsDraw = nums[index * 20 + 1].text().toDouble()
                        data.oddsLose = nums[index * 20 + 2].text().toDouble()

                        data.probWin = nums[index * 20 + 6].text()
                        data.probDraw = nums[index * 20 + 7].text()
                        data.probLose = nums[index * 20 + 8].text()

                        data.returnRates = nums[index * 20 + 12].text()

                        data.klWin = nums[index * 20 + 14].text().toDouble()
                        data.klDraw = nums[index * 20 + 15].text().toDouble()
                        data.klLose = nums[index * 20 + 16].text().toDouble()
                        objList.add(data)
                    }
                }
                val companyNameList = companysName.toMutableList()
                for ((index, value) in pageRates.withIndex()) {
                    var data = RangQiuZhi()
                    data.matchCode = fid.toInt()
                    data.matchIdx = matchIdx
                    data.matchType = matchType
                    data.matchTime = matchTime
                    data.matchTeam = matchTeam
                    data.rangNum = list[index].toDouble()
                    val isRemove = if(index+1 == list.size) true else list[index+1].toDouble() <= data.rangNum
                    //data.company = value.text()
                    data.company = removeWithPriority(companyNameList, value.text(), isRemove)
                    data.rateSeq = maxSeq.plus(1)

                    data.oddsWin = nums[index * 20 + 3].text().toDouble()
                    data.oddsDraw = nums[index * 20 + 4].text().toDouble()
                    data.oddsLose = nums[index * 20 + 5].text().toDouble()

                    data.probWin = nums[index * 20 + 9].text()
                    data.probDraw = nums[index * 20 + 10].text()
                    data.probLose = nums[index * 20 + 11].text()

                    data.returnRates = nums[index * 20 + 13].text()

                    data.klWin = nums[index * 20 + 17].text().toDouble()
                    data.klDraw = nums[index * 20 + 18].text().toDouble()
                    data.klLose = nums[index * 20 + 19].text().toDouble()
                    objList.add(data)
                }

                //pageDoc = jsoupConnect("https://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1&lot=jczq")
                pageDoc =
                    DownloadUtils.jsoupConnect("https://odds.500.com/fenxi1/rangqiu.php?id=$fid&ctype=1&start=$seq&r=1&style=0&guojia=0&chupan=1&lot=all")
                pageRates = pageDoc.select(".quancheng")
                nums = pageDoc.select("td")
                seq += 30
            }
            idx += 2
        }
        rangQiuZhiService.saveAll<RangQiuZhi>(objList)
        println("=============下载让球欧赔完成==================")
    }


    /**
     * 自动分析，延迟1秒启动
     */
    //@Scheduled(cron = "0 20,50 * * * ?")//fixedRate = (60 * 1000 * 240).toLong(),initialDelay=1000*60*60
    //@Scheduled(fixedRate = (60 * 1000 * 60).toLong(), initialDelay = 1000 * 60 * 30)
    @Scheduled(fixedRate = (60 * 1000 * 30).toLong(), initialDelay = 1000 * 3)
    fun autoComputer() {
        println("======================自动分析${Date()}========================")

        //下载数据
        this.downloadOuzhi()
        this.downloadRangQiu()
        //放血算法
        //Tester().cal()
        //自动分析
        val resultNo = SimpleDateFormat("yyyyMMddHHmmss").format(Date())
        val matchIdx = SimpleDateFormat("yyyyMMdd").format(Date())
        computerService.computerResult(resultNo, matchIdx)//" "+getWeekDay()
    }

}

/*
    * 查找匹配的公司，优先开头匹配，其次模糊匹配
    * */
fun removeWithPriority(list: MutableList<String>, search: String, isRemove: Boolean): String {
    /**
    // 优先匹配开头
    val startIndex = list.indexOfFirst { it.startsWith(search.replace("*","")) }
    if (startIndex != -1){
        if(isRemove) {
            val s = list.removeAt(startIndex)
            return s
        }else{
            return list.get(startIndex)
        }
    }

    // 其次匹配包含
    val containIndex = list.indexOfFirst { it.contains(search.replace("*","")) }
    if (containIndex != -1){
        if(isRemove) {
            val s = list.removeAt(containIndex)
            return s
        }else{
            return list.get(containIndex)
        }

    */
    //正则
    // 构建正则表达式
    val regexPattern = buildRegexPattern(search)
    // 查找匹配项的下标
    val regIndex = list.indexOfFirst { it.matches(regexPattern) }
    if (regIndex != -1){
        if(isRemove) {
            val s = list.removeAt(regIndex)
            return s
        }else{
            return list.get(regIndex)
        }
    }
    return search
}

fun buildRegexPattern(patternStr: String): Regex {
    // 将原始模式字符串中的特殊字符转义
    //var escapedPattern = Regex.escape(patternStr)

    // 将转义后的"\\*"替换回"*"，以便后续处理
    //escapedPattern = escapedPattern.replace("\\*", "*")

    // 将"*"转换为正则表达式中的"."，匹配任意字符
    val regexPattern = patternStr.replace("*", ".")

    return Regex("^$regexPattern$", RegexOption.IGNORE_CASE)
}