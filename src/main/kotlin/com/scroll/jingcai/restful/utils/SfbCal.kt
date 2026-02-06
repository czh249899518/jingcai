package com.scroll.jingcai.restful.utils

import jxl.read.biff.BiffException

import jxl.Workbook;
import java.math.BigDecimal
import kotlin.math.absoluteValue
import java.io.*
import java.util.*

class SfbCal{
    private val EXCEL_XLS = "xls"
    private val EXCEL_XLSX = "xlsx"

    public var tmp_lisan = 0.0
    public var top = 40

    fun divideDouble(first: Double, second: Double): String {
        val b1 = BigDecimal(first.toString() + "")
        val b2 = BigDecimal(second.toString() + "")
        var rs = formatDouble2Num(b1.divide(b2, 4, BigDecimal.ROUND_DOWN).toDouble() * 100)
        return "${rs}%"
    }
    fun divideDouble100(first: Double, second: Double): Double {
        val b1 = BigDecimal(first.toString() + "")
        val b2 = BigDecimal(second.toString() + "")
        var rs = formatDouble2Num(b1.divide(b2, 4, BigDecimal.ROUND_DOWN).toDouble() * 100)
        return rs
    }



    fun divideDouble2(first: Double, second: Double): Double {
        val b1 = BigDecimal(first.toString() + "")
        val b2 = BigDecimal(second.toString() + "")
        var rs = formatDouble2Num(b1.divide(b2, 4, BigDecimal.ROUND_DOWN).toDouble())
        return rs
    }

    fun formatDouble2Num(d: Double?): Double {
        var d = d
        if (d == null) {
            d = 0.0
        }
        try {
            return BigDecimal(d.toString() + "").setScale(2, BigDecimal.ROUND_DOWN).toDouble()
        } catch (e: Exception) {
            return 0.0
        }

    }

    fun readExcelPeilv(file: File) {
        //初胜平负赔率
        val chupan_pei_sheng = mutableListOf<Double>()
        val chupan_pei_ping = mutableListOf<Double>()
        val chupan_pei_fu = mutableListOf<Double>()

        //即时胜平负赔率
        val jishi_pei_sheng = mutableListOf<Double>()
        val jishi_pei_ping = mutableListOf<Double>()
        val jishi_pei_fu = mutableListOf<Double>()

        // jxl提供的Workbook类
        val wb = Workbook.getWorkbook(file.inputStream())
        val sheet = wb.getSheet(1)


        var tmp_bili = 0.0
        var tmp_bili_chupan = 0.0
        for (i in 0 until sheet.getRows()) {
            val innerList = ArrayList<String>()
            //i,j,k为胜负平的凯利指数,H为返还率,从第10行开始起
            if (i > 5) {
                chupan_pei_sheng.add(sheet.getCell(1, i).contents.toDouble())
                chupan_pei_ping.add(sheet.getCell(2, i).contents.toDouble())
                chupan_pei_fu.add(sheet.getCell(3, i).contents.toDouble())
                jishi_pei_sheng.add(sheet.getCell(11, i).contents.toDouble())
                jishi_pei_ping.add(sheet.getCell(12, i).contents.toDouble())
                jishi_pei_fu.add(sheet.getCell(13, i).contents.toDouble())
            }
        }

        jishi_pei_sheng.forEachIndexed { index, sheng ->
            if (chupan_pei_sheng[0] > chupan_pei_fu[0]) {
                tmp_bili += formatDouble2Num(divideDouble2(jishi_pei_sheng[index], jishi_pei_fu[index]))
                tmp_bili_chupan += formatDouble2Num(divideDouble2(chupan_pei_sheng[index], chupan_pei_fu[index]))
            } else {
                tmp_bili += formatDouble2Num(divideDouble2(jishi_pei_fu[index], jishi_pei_sheng[index]))
                tmp_bili_chupan += formatDouble2Num(divideDouble2(chupan_pei_fu[index], chupan_pei_sheng[index]))
            }

        }
        var tmp_chupan_bi = formatDouble2Num(tmp_bili_chupan / jishi_pei_sheng.size)
        var tmp_jishi_bi = formatDouble2Num(tmp_bili / jishi_pei_sheng.size)


        println("【平均初盘胜负比例:${tmp_chupan_bi}-------胜赔：${sheet.getCell(1, 4).contents.toDouble()},平赔：${sheet.getCell(2, 4).contents.toDouble()},负赔：${sheet.getCell(3, 4).contents.toDouble()}】")
        println("【平均即时胜负比例:${tmp_jishi_bi}-------胜赔：${sheet.getCell(11, 4).contents.toDouble()},平赔：${sheet.getCell(12, 4).contents.toDouble()},负赔：${sheet.getCell(13, 4).contents.toDouble()}】")
        //println("【变盘幅度:${tmp_jishi_bi}-------胜赔：${sheet.getCell(11, 4).contents.toDouble()},平赔：${sheet.getCell(12, 4).contents.toDouble()},负赔：${sheet.getCell(13, 4).contents.toDouble()}】】")
        println("【平均比例变盘指数:${formatDouble2Num((tmp_chupan_bi - tmp_jishi_bi) / tmp_chupan_bi * 100)}%-------" +
                "胜赔：${formatDouble2Num((sheet.getCell(11, 4).contents.toDouble() - sheet.getCell(1, 4).contents.toDouble()) * 100 / sheet.getCell(1, 4).contents.toDouble())}%," +
                "平赔：${formatDouble2Num((sheet.getCell(12, 4).contents.toDouble() - sheet.getCell(2, 4).contents.toDouble()) * 100 / sheet.getCell(2, 4).contents.toDouble())}%," +
                "负赔：${formatDouble2Num((sheet.getCell(13, 4).contents.toDouble() - sheet.getCell(3, 4).contents.toDouble()) * 100 / sheet.getCell(3, 4).contents.toDouble())}%】")
    }

    // 去读Excel的方法readExcel，该方法的入口参数为一个File对象
    fun readExcel(file: File): Map<String, Double>? {

        //println(file.name)
        try {
            // 创建输入流，读取Excel
            val `is` = FileInputStream(file.absolutePath)
            // jxl提供的Workbook类
            val wb = Workbook.getWorkbook(`is`)
            // Excel的页签数量
            val sheet_size = wb.getNumberOfSheets()

            //
            var result_sheng = 0.0;
            var result_ping = 0.0;
            var result_fu = 0.0;

            //凯利值异常数据结果
            var errkl_sheng = 0.0;
            var errkl_ping = 0.0;
            var errkl_fu = 0.0;

            //最大异常凯利
            var maxErrKl_sheng = 0.0
            var maxErrKl_ping = 0.0
            var maxErrKl_fu = 0.0


            val outerList = ArrayList<List<*>>()
            // 每个页签创建一个Sheet对象
            val sheet = wb.getSheet(1)
            // sheet.getRows()返回该页的总行数


            //获取表格中的平局凯利,用于计算凯利方差
            var avgkaili_sheng = sheet.getCell(8, 4).contents.replace("%", "").toDouble()
            var avgkaili_ping = sheet.getCell(9, 4).contents.replace("%", "").toDouble()
            var avgkaili_fu = sheet.getCell(10, 4).contents.replace("%", "").toDouble()

            avgkaili_sheng = BigDecimal(avgkaili_sheng).multiply(BigDecimal("100")).toDouble()
            avgkaili_ping = BigDecimal(avgkaili_ping).multiply(BigDecimal("100")).toDouble()
            avgkaili_fu = BigDecimal(avgkaili_fu).multiply(BigDecimal("100")).toDouble()

            //统计凯利方差值
            val fangchaList_sheng = mutableListOf<Double>()
            val fangchaList_ping = mutableListOf<Double>()
            val fangchaList_fu = mutableListOf<Double>()



            for (i in 0 until sheet.getRows()) {
                val innerList = ArrayList<String>()
                //i,j,k为胜负平的凯利指数,H为返还率,从第10行开始起
                if (i > 5) {


                    //返还率
                    val fanhuanlv = sheet.getCell(7, i).contents.replace("%", "")
                    //胜
                    var sheng = sheet.getCell(8, i).contents
                    sheng = BigDecimal(sheng).multiply(BigDecimal("100")).toString()
                    //平
                    var ping = sheet.getCell(9, i).contents
                    ping = BigDecimal(ping).multiply(BigDecimal("100")).toString()
                    //负
                    var fu = sheet.getCell(10, i).contents
                    fu = BigDecimal(fu).multiply(BigDecimal("100")).toString()

                    var tmp = emptyArray<Double>()
                    if (fu != sheng || sheng != ping || fu != ping) {
                        //计算最接近返还率
                        val cha_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                        val cha_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                        val cha_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv)).abs()

                        val chartmp = arrayOf(cha_sheng.toDouble().absoluteValue, cha_ping.toDouble().absoluteValue, cha_fu.toDouble().absoluteValue)
                        chartmp.sort()

                        if (cha_sheng.toDouble().absoluteValue == chartmp[0] && cha_sheng.toDouble() < 8) {
                            result_sheng += 1
                        }
                        if (cha_ping.toDouble().absoluteValue == chartmp[0] && cha_ping.toDouble() < 8) {
                            result_ping += 1
                        }
                        if (cha_fu.toDouble().absoluteValue == chartmp[0] && cha_fu.toDouble() < 8) {
                            result_fu += 1
                        }
                        //println("--差值：-胜：${cha_sheng}--平：${cha_ping}--负：${cha_fu}----最小值：${chartmp[0]}")
                        //计算最小值
                        tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
                        tmp.sort()
                        if (sheng.toDouble() == tmp[0] && sheng.toDouble() < tmp_lisan) {
                            result_sheng += 1
                        }
                        if (ping.toDouble() == tmp[0] && ping.toDouble() < tmp_lisan) {
                            result_ping += 1
                        }
                        if (fu.toDouble() == tmp[0] && fu.toDouble() < tmp_lisan) {
                            result_fu += 1
                        }

                    }
                    if (tmp.isNotEmpty()) {
                        var errorMsg = ""
                        if (fu.toDouble() > tmp_lisan || sheng.toDouble() > tmp_lisan || ping.toDouble() > tmp_lisan) {
                            errorMsg += "警告：公司【${sheet.getCell(0, i - 1).contents}】给出以下凯利值：返还率：【${fanhuanlv}】，最小值：${tmp[0]}，"
                        }
                        if (sheng.toDouble() > tmp_lisan) {
                            errorMsg += "【胜：${sheng}】--"
                            errkl_sheng += 1

                            if (maxErrKl_sheng < sheng.toDouble()) {
                                maxErrKl_sheng = sheng.toDouble()
                            }
                        }
                        if (ping.toDouble() > tmp_lisan) {
                            errorMsg += "【平：${ping}】--"
                            errkl_ping += 1
                            if (maxErrKl_ping < ping.toDouble()) {
                                maxErrKl_ping = ping.toDouble()
                            }
                        }
                        if (fu.toDouble() > tmp_lisan) {
                            errorMsg += "【负：${fu}】--"
                            errkl_fu += 1
                            if (maxErrKl_fu < fu.toDouble()) {
                                maxErrKl_fu = fu.toDouble()
                            }
                        }
                        if (errorMsg.isNotBlank()) {
                            //System.err.println(errorMsg)
                        }
                    }
                    //计算凯利值离散,凯利方差
                    fangchaList_sheng.add((avgkaili_sheng - sheng.toDouble()) * (avgkaili_sheng - sheng.toDouble()))
                    fangchaList_ping.add((avgkaili_ping - ping.toDouble()) * (avgkaili_ping - ping.toDouble()))
                    fangchaList_fu.add((avgkaili_fu - fu.toDouble()) * (avgkaili_fu - fu.toDouble()))

                    if (fanhuanlv.isEmpty()) {
                        continue
                    }
                }
                outerList.add(i, innerList)

            }



            if ((errkl_sheng + errkl_ping + errkl_fu) > 0) {
                var yujing = "【凯利值预警提醒】超过${tmp_lisan}的凯利统计："
                if (errkl_sheng > 0) {
                    yujing += "【胜：${errkl_sheng.toInt()}家，最大值：${maxErrKl_sheng}】，"
                }

                if (errkl_ping > 0) {
                    yujing += "【平：${errkl_ping.toInt()}家，最大值：${maxErrKl_ping}】，"
                }

                if (errkl_fu > 0) {
                    yujing += "【负：${errkl_fu.toInt()}家，最大值：${maxErrKl_fu}】，"
                }
                println(yujing)
            }
            println("【--竞彩赔率--】：胜：${sheet.getCell(1, 11).contents}--平：${sheet.getCell(2, 11).contents}--负：${sheet.getCell(3, 11).contents}")

            //==============循环结束==================计算凯利方差平均值
            var avg_fangcha_sheng_rs = 0.0
            fangchaList_sheng.forEach {
                avg_fangcha_sheng_rs += it
            }

            var avg_fangcha_ping_rs = 0.0
            fangchaList_ping.forEach {
                avg_fangcha_ping_rs += it
            }

            var avg_fangcha_fu_rs = 0.0
            fangchaList_fu.forEach {
                avg_fangcha_fu_rs += it
            }

            println("【最终凯利方差】：胜：${formatDouble2Num(avg_fangcha_sheng_rs / fangchaList_sheng.size)}，平：${formatDouble2Num(avg_fangcha_ping_rs / fangchaList_ping.size)}，负：${formatDouble2Num(avg_fangcha_fu_rs / fangchaList_fu.size)}")
            val allcount = result_sheng + result_ping + result_fu
            println("【--最终统计--】：胜：${result_sheng}--平：${result_ping}--负：${result_fu}")
            println("【最终统计占比】：胜：${divideDouble(result_sheng, allcount)}，平：${divideDouble(result_ping, allcount)}，负：${divideDouble(result_fu, allcount)}")



            return mapOf("result_sheng" to divideDouble100(result_sheng, allcount), "result_ping" to divideDouble100(result_ping, allcount), "result_fu" to divideDouble100(result_fu, allcount))
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: BiffException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }

        return null
    }


    // 初始凯利值分析，查看是否有大量矛盾
    fun readExcelChushi(file: File): List<*>? {

        //println(file.name)
        try {
            // 创建输入流，读取Excel
            val `is` = FileInputStream(file.absolutePath)
            // jxl提供的Workbook类
            val wb = Workbook.getWorkbook(`is`)
            // Excel的页签数量
            val sheet_size = wb.getNumberOfSheets()

            //
            var result_sheng = 0.0;
            var result_ping = 0.0;
            var result_fu = 0.0;

            //凯利值异常数据结果
            var errkl_sheng = 0.0;
            var errkl_ping = 0.0;
            var errkl_fu = 0.0;

            //最大异常凯利
            var maxErrKl_sheng = 0.0
            var maxErrKl_ping = 0.0
            var maxErrKl_fu = 0.0


            val outerList = ArrayList<List<*>>()
            // 每个页签创建一个Sheet对象
            val sheet = wb.getSheet(1)
            // sheet.getRows()返回该页的总行数


            //获取表格中的平局凯利,用于计算凯利方差
            var avgkaili_sheng = sheet.getCell(18, 4).contents.replace("%", "").toDouble()
            var avgkaili_ping = sheet.getCell(19, 4).contents.replace("%", "").toDouble()
            var avgkaili_fu = sheet.getCell(20, 4).contents.replace("%", "").toDouble()

            avgkaili_sheng = BigDecimal(avgkaili_sheng).multiply(BigDecimal("100")).toDouble()
            avgkaili_ping = BigDecimal(avgkaili_ping).multiply(BigDecimal("100")).toDouble()
            avgkaili_fu = BigDecimal(avgkaili_fu).multiply(BigDecimal("100")).toDouble()

            //统计凯利方差值
            val fangchaList_sheng = mutableListOf<Double>()
            val fangchaList_ping = mutableListOf<Double>()
            val fangchaList_fu = mutableListOf<Double>()



            for (i in 0 until sheet.getRows()) {
                val innerList = ArrayList<String>()
                //i,j,k为胜负平的凯利指数,H为返还率,从第10行开始起
                if (i > 5) {


                    //返还率
                    val fanhuanlv = sheet.getCell(17, i).contents.replace("%", "")
                    //胜
                    var sheng = sheet.getCell(18, i).contents
                    sheng = BigDecimal(sheng).multiply(BigDecimal("100")).toString()
                    //平
                    var ping = sheet.getCell(19, i).contents
                    ping = BigDecimal(ping).multiply(BigDecimal("100")).toString()
                    //负
                    var fu = sheet.getCell(20, i).contents
                    fu = BigDecimal(fu).multiply(BigDecimal("100")).toString()

                    var tmp = emptyArray<Double>()
                    if (fu != sheng || sheng != ping || fu != ping) {
                        //计算最接近返还率
                        val cha_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                        val cha_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                        val cha_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv)).abs()

                        val chartmp = arrayOf(cha_sheng.toDouble().absoluteValue, cha_ping.toDouble().absoluteValue, cha_fu.toDouble().absoluteValue)
                        chartmp.sort()

                        if (cha_sheng.toDouble().absoluteValue == chartmp[0] && cha_sheng.toDouble() < 8) {
                            result_sheng += 1
                        }
                        if (cha_ping.toDouble().absoluteValue == chartmp[0] && cha_ping.toDouble() < 8) {
                            result_ping += 1
                        }
                        if (cha_fu.toDouble().absoluteValue == chartmp[0] && cha_fu.toDouble() < 8) {
                            result_fu += 1
                        }
                        //println("--差值：-胜：${cha_sheng}--平：${cha_ping}--负：${cha_fu}----最小值：${chartmp[0]}")
                        //计算最小值
                        tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
                        tmp.sort()
                        if (sheng.toDouble() == tmp[0] && sheng.toDouble() < tmp_lisan) {
                            result_sheng += 1
                        }
                        if (ping.toDouble() == tmp[0] && ping.toDouble() < tmp_lisan) {
                            result_ping += 1
                        }
                        if (fu.toDouble() == tmp[0] && fu.toDouble() < tmp_lisan) {
                            result_fu += 1
                        }

                    }
                    if (tmp.isNotEmpty()) {
                        var errorMsg = ""
                        if (fu.toDouble() > tmp_lisan || sheng.toDouble() > tmp_lisan || ping.toDouble() > tmp_lisan) {
                            errorMsg += "警告：公司【${sheet.getCell(0, i - 1).contents}】给出以下凯利值：返还率：【${fanhuanlv}】，最小值：${tmp[0]}，"
                        }
                        if (sheng.toDouble() > tmp_lisan) {
                            errorMsg += "【胜：${sheng}】--"
                            errkl_sheng += 1

                            if (maxErrKl_sheng < sheng.toDouble()) {
                                maxErrKl_sheng = sheng.toDouble()
                            }
                        }
                        if (ping.toDouble() > tmp_lisan) {
                            errorMsg += "【平：${ping}】--"
                            errkl_ping += 1
                            if (maxErrKl_ping < ping.toDouble()) {
                                maxErrKl_ping = ping.toDouble()
                            }
                        }
                        if (fu.toDouble() > tmp_lisan) {
                            errorMsg += "【负：${fu}】--"
                            errkl_fu += 1
                            if (maxErrKl_fu < fu.toDouble()) {
                                maxErrKl_fu = fu.toDouble()
                            }
                        }
                        if (errorMsg.isNotBlank()) {
                            //System.err.println(errorMsg)
                        }
                    }
                    //计算凯利值离散,凯利方差
                    fangchaList_sheng.add((avgkaili_sheng - sheng.toDouble()) * (avgkaili_sheng - sheng.toDouble()))
                    fangchaList_ping.add((avgkaili_ping - ping.toDouble()) * (avgkaili_ping - ping.toDouble()))
                    fangchaList_fu.add((avgkaili_fu - fu.toDouble()) * (avgkaili_fu - fu.toDouble()))

                    if (fanhuanlv.isEmpty()) {
                        continue
                    }
                }
                outerList.add(i, innerList)

            }



            if ((errkl_sheng + errkl_ping + errkl_fu) > 0) {
                var yujing = "【凯利值预警提醒】超过${tmp_lisan}的凯利统计："
                if (errkl_sheng > 0) {
                    yujing += "【胜：${errkl_sheng.toInt()}家，最大值：${maxErrKl_sheng}】，"
                }

                if (errkl_ping > 0) {
                    yujing += "【平：${errkl_ping.toInt()}家，最大值：${maxErrKl_ping}】，"
                }

                if (errkl_fu > 0) {
                    yujing += "【负：${errkl_fu.toInt()}家，最大值：${maxErrKl_fu}】，"
                }
                println(yujing)
            }
            //println("【--竞彩赔率--】：胜：${sheet.getCell(1, 11).contents}--平：${sheet.getCell(2, 11).contents}--负：${sheet.getCell(3, 11).contents}")

            //==============循环结束==================计算凯利方差平均值
            var avg_fangcha_sheng_rs = 0.0
            fangchaList_sheng.forEach {
                avg_fangcha_sheng_rs += it
            }

            var avg_fangcha_ping_rs = 0.0
            fangchaList_ping.forEach {
                avg_fangcha_ping_rs += it
            }

            var avg_fangcha_fu_rs = 0.0
            fangchaList_fu.forEach {
                avg_fangcha_fu_rs += it
            }

            println("【最终凯利方差】：胜：${formatDouble2Num(avg_fangcha_sheng_rs / fangchaList_sheng.size)}，平：${formatDouble2Num(avg_fangcha_ping_rs / fangchaList_ping.size)}，负：${formatDouble2Num(avg_fangcha_fu_rs / fangchaList_fu.size)}")
            val allcount = result_sheng + result_ping + result_fu
            println("【--最终统计--】：胜：${result_sheng}--平：${result_ping}--负：${result_fu}")
            println("【最终统计占比】：胜：${divideDouble(result_sheng, allcount)}，平：${divideDouble(result_ping, allcount)}，负：${divideDouble(result_fu, allcount)}")

            return outerList
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: BiffException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }

        return null
    }


    // 去读Excel的方法readExcel，该方法的入口参数为一个File对象
    fun readExcelRangqiu(file: File): List<*>? {
        try {
            // 创建输入流，读取Excel
            val `is` = FileInputStream(file.absolutePath)
            // jxl提供的Workbook类
            val wb = Workbook.getWorkbook(`is`)
            // Excel的页签数量
            val sheet_size = wb.getNumberOfSheets()

            //最终统计结果
            var result_sheng = 0.0;
            var result_ping = 0.0;
            var result_fu = 0.0;


            //凯利值异常数据结果
            var errkl_sheng = 0.0;
            var errkl_ping = 0.0;
            var errkl_fu = 0.0;


            //最大异常凯利
            var maxErrKl_sheng = 0.0
            var maxErrKl_ping = 0.0
            var maxErrKl_fu = 0.0
            val outerList = ArrayList<List<*>>()
            // 每个页签创建一个Sheet对象
            val sheet = wb.getSheet(1)


            //让球数
            val rangqiucount = sheet.getCell(1, 2).contents.toDouble()
            //println("=======竞彩让球数字：${rangqiucount}========")
            // sheet.getRows()返回该页的总行数
            for (i in 0 until sheet.getRows()) {
                val innerList = ArrayList<String>()
                //i,j,k为胜负平的凯利指数,H为返还率,从第2行开始起
                if (i > 1) {
                    //返还率
                    val fanhuanlv = sheet.getCell(18, i).contents.replace("%", "")
                    if (fanhuanlv.isEmpty()) {
                        continue
                    }
                    val rangqiucount_tmp = sheet.getCell(1, i).contents.toDouble()
                    if (rangqiucount_tmp != rangqiucount) {
                        continue
                    }
                    //胜
                    var sheng = sheet.getCell(19, i).contents
                    sheng = BigDecimal(sheng).multiply(BigDecimal("100")).toString()
                    //平
                    var ping = sheet.getCell(20, i).contents
                    ping = BigDecimal(ping).multiply(BigDecimal("100")).toString()
                    //负
                    var fu = sheet.getCell(21, i).contents
                    fu = BigDecimal(fu).multiply(BigDecimal("100")).toString()

                    var tmp = emptyArray<Double>()

                    if (fu != sheng || sheng != ping || fu != ping) {
                        //计算最接近返还率
                        val cha_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                        val cha_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                        val cha_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv)).abs()

                        val chartmp = arrayOf(cha_sheng.toDouble().absoluteValue, cha_ping.toDouble().absoluteValue, cha_fu.toDouble().absoluteValue)
                        chartmp.sort()


                        if (cha_sheng.toDouble().absoluteValue == chartmp[0] && cha_sheng.toDouble() < 10) {
                            result_sheng += 1
                        }
                        if (cha_ping.toDouble().absoluteValue == chartmp[0] && cha_ping.toDouble() < 10) {
                            result_ping += 1
                        }
                        if (cha_fu.toDouble().absoluteValue == chartmp[0] && cha_fu.toDouble() < 10) {
                            result_fu += 1
                        }
                        //println("--差值：-胜：${cha_sheng}--平：${cha_ping}--负：${cha_fu}----最小值：${chartmp[0]}")
                        //计算最小值
                        tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
                        tmp.sort()
                        if (sheng.toDouble() == tmp[0] && sheng.toDouble() < tmp_lisan) {
                            result_sheng += 1
                        }
                        if (ping.toDouble() == tmp[0] && ping.toDouble() < tmp_lisan) {
                            result_ping += 1
                        }
                        if (fu.toDouble() == tmp[0] && fu.toDouble() < tmp_lisan) {
                            result_fu += 1
                        }

                    }
                    if (tmp.isNotEmpty()) {
                        var errorMsg = ""
                        if (fu.toDouble() > tmp_lisan || sheng.toDouble() > tmp_lisan || ping.toDouble() > tmp_lisan) {
                            errorMsg += "警告：公司【${sheet.getCell(0, i - 1).contents}】给出以下凯利值：返还率：【${fanhuanlv}】，最小值：${tmp[0]}，"
                        }
                        if (sheng.toDouble() > tmp_lisan) {
                            errorMsg += "【胜：${sheng}】--"
                            errkl_sheng += 1

                            if (maxErrKl_sheng < sheng.toDouble()) {
                                maxErrKl_sheng = sheng.toDouble()
                            }
                        }
                        if (ping.toDouble() > tmp_lisan) {
                            errorMsg += "【平：${ping}】--"
                            errkl_ping += 1
                            if (maxErrKl_ping < ping.toDouble()) {
                                maxErrKl_ping = ping.toDouble()
                            }
                        }
                        if (fu.toDouble() > tmp_lisan) {
                            errorMsg += "【负：${fu}】--"
                            errkl_fu += 1
                            if (maxErrKl_fu < fu.toDouble()) {
                                maxErrKl_fu = fu.toDouble()
                            }
                        }
                        if (errorMsg.isNotBlank()) {
                            //System.err.println(errorMsg)
                        }
                    }
                    //println()
                }
                //outerList.add(i, innerList)
            }
            if ((errkl_sheng + errkl_ping + errkl_fu) > 0) {
                var yujing = "【竞彩让球(${rangqiucount})凯利值预警提醒】超过${tmp_lisan}的凯利统计："
                if (errkl_sheng > 0) {
                    yujing += "【胜：${errkl_sheng.toInt()}，最大值：${maxErrKl_sheng}】，"
                }

                if (errkl_ping > 0) {
                    yujing += "【平：${errkl_ping.toInt()}，最大值：${maxErrKl_ping}】，"
                }

                if (errkl_fu > 0) {
                    yujing += "【负：${errkl_fu.toInt()}，最大值：${maxErrKl_fu}】，"
                }
                println(yujing)
            }
            println("【竞彩让球(${rangqiucount})赔率---】：胜：${sheet.getCell(12, 2).contents}--平：${sheet.getCell(13, 2).contents}--负：${sheet.getCell(14, 2).contents}")
            println("【竞彩让球(${rangqiucount})最终统计】：胜：${result_sheng}--平：${result_ping}--负：${result_fu}")
            val allcount = result_sheng + result_ping + result_fu
            println("【竞彩让球(${rangqiucount})最终统计占比】：胜：${divideDouble(result_sheng, allcount)}，平：${divideDouble(result_ping, allcount)}，负：${divideDouble(result_fu, allcount)}")
            //println("【竞彩让球(${rangqiucount})最终统计占比】：胜：${String.format("%.2f", result_sheng/allcount)}，平：${String.format("%.2f", result_ping/allcount)}，负：${String.format("%.2f", result_fu/allcount)}")

            return outerList
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: BiffException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }

        return null
    }


    // 去读Excel的方法readExcel，该方法的入口参数为一个File对象
    fun readExcelFanRangqiu(file: File): List<*>? {

        try {
            // 创建输入流，读取Excel
            val `is` = FileInputStream(file.absolutePath)
            // jxl提供的Workbook类
            val wb = Workbook.getWorkbook(`is`)
            // Excel的页签数量
            val sheet_size = wb.getNumberOfSheets()

            //
            var result_sheng = 0;
            var result_ping = 0;
            var result_fu = 0;

            val outerList = ArrayList<List<*>>()
            // 每个页签创建一个Sheet对象
            val sheet = wb.getSheet(1)

            //凯利值异常数据结果
            var errkl_sheng = 0;
            var errkl_ping = 0;
            var errkl_fu = 0;


            //最大异常凯利
            var maxErrKl_sheng = 0.0
            var maxErrKl_ping = 0.0
            var maxErrKl_fu = 0.0
            //让球数
            val rangqiucount = 0 - sheet.getCell(1, 2).contents.toDouble()
            //println("=======竞彩让球数字：${rangqiucount}========")
            // sheet.getRows()返回该页的总行数
            for (i in 0 until sheet.getRows()) {
                val innerList = ArrayList<String>()
                //i,j,k为胜负平的凯利指数,H为返还率,从第2行开始起
                if (i > 1) {
                    //返还率
                    val fanhuanlv = sheet.getCell(18, i).contents.replace("%", "")
                    if (fanhuanlv.isEmpty()) {
                        continue
                    }
                    val rangqiucount_tmp = sheet.getCell(1, i).contents.toDouble()
                    if (rangqiucount_tmp != rangqiucount) {
                        continue
                    }
                    //胜
                    var sheng = sheet.getCell(19, i).contents
                    sheng = BigDecimal(sheng).multiply(BigDecimal("100")).toString()
                    //平
                    var ping = sheet.getCell(20, i).contents
                    ping = BigDecimal(ping).multiply(BigDecimal("100")).toString()
                    //负
                    var fu = sheet.getCell(21, i).contents
                    fu = BigDecimal(fu).multiply(BigDecimal("100")).toString()

                    var tmp = emptyArray<Double>()

                    if (fu != sheng || sheng != ping || fu != ping) {
                        //计算最接近返还率
                        val cha_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                        val cha_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                        val cha_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv)).abs()

                        val chartmp = arrayOf(cha_sheng.toDouble().absoluteValue, cha_ping.toDouble().absoluteValue, cha_fu.toDouble().absoluteValue)
                        chartmp.sort()


                        if (cha_sheng.toDouble().absoluteValue == chartmp[0] && cha_sheng.toDouble() < 10) {
                            result_sheng += 1
                        }
                        if (cha_ping.toDouble().absoluteValue == chartmp[0] && cha_ping.toDouble() < 10) {
                            result_ping += 1
                        }
                        if (cha_fu.toDouble().absoluteValue == chartmp[0] && cha_fu.toDouble() < 10) {
                            result_fu += 1
                        }
                        //println("--差值：-胜：${cha_sheng}--平：${cha_ping}--负：${cha_fu}----最小值：${chartmp[0]}")
                        //计算最小值
                        tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
                        tmp.sort()
                        if (sheng.toDouble() == tmp[0] && sheng.toDouble() < tmp_lisan) {
                            result_sheng += 1
                        }
                        if (ping.toDouble() == tmp[0] && ping.toDouble() < tmp_lisan) {
                            result_ping += 1
                        }
                        if (fu.toDouble() == tmp[0] && fu.toDouble() < tmp_lisan) {
                            result_fu += 1
                        }

                    }
                    if (tmp.isNotEmpty()) {
                        var errorMsg = ""
                        if (fu.toDouble() > tmp_lisan || sheng.toDouble() > tmp_lisan || ping.toDouble() > tmp_lisan) {
                            errorMsg += "警告：公司【${sheet.getCell(0, i - 1).contents}】给出以下凯利值：返还率：【${fanhuanlv}】，最小值：${tmp[0]}，"
                        }
                        if (sheng.toDouble() > tmp_lisan) {
                            errorMsg += "【胜：${sheng}】--"
                            errkl_sheng += 1

                            if (maxErrKl_sheng < sheng.toDouble()) {
                                maxErrKl_sheng = sheng.toDouble()
                            }
                        }
                        if (ping.toDouble() > tmp_lisan) {
                            errorMsg += "【平：${ping}】--"
                            errkl_ping += 1
                            if (maxErrKl_ping < ping.toDouble()) {
                                maxErrKl_ping = ping.toDouble()
                            }
                        }
                        if (fu.toDouble() > tmp_lisan) {
                            errorMsg += "【负：${fu}】--"
                            errkl_fu += 1
                            if (maxErrKl_fu < fu.toDouble()) {
                                maxErrKl_fu = fu.toDouble()
                            }
                        }
                        if (errorMsg.isNotBlank()) {
                            //System.err.println(errorMsg)
                        }
                    }
                    //println()
                }
                //outerList.add(i, innerList)
            }
            if ((errkl_sheng + errkl_ping + errkl_fu) > 0) {
                var yujing = "【竞彩让球(${rangqiucount})凯利值预警提醒】超过${tmp_lisan}的凯利统计："
                if (errkl_sheng > 0) {
                    yujing += "【胜：${errkl_sheng.toInt()}家，最大值：${maxErrKl_sheng}】，"
                }

                if (errkl_ping > 0) {
                    yujing += "【平：${errkl_ping.toInt()}家，最大值：${maxErrKl_ping}】，"
                }

                if (errkl_fu > 0) {
                    yujing += "【负：${errkl_fu.toInt()}家，最大值：${maxErrKl_fu}】，"
                }
                println(yujing)
            }
            println("【反让球(${rangqiucount})最终统计】：胜：${result_sheng}--平：${result_ping}--负：${result_fu}")
            return outerList
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: BiffException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }

        return null
    }


    // 去读Excel的方法readExcel，该方法的入口参数为一个File对象
    fun readExcelTop40(file: File): Map<String, Double>?{
        //println(file.name)
        try {
            // 创建输入流，读取Excel
            val `is` = FileInputStream(file.absolutePath)
            // jxl提供的Workbook类
            val wb = Workbook.getWorkbook(`is`)
            // Excel的页签数量
            val sheet_size = wb.getNumberOfSheets()

            //
            var result_sheng = 0.0;
            var result_ping = 0.0;
            var result_fu = 0.0;

            //凯利值异常数据结果
            var errkl_sheng = 0.0;
            var errkl_ping = 0.0;
            var errkl_fu = 0.0;

            //最大异常凯利
            var maxErrKl_sheng = 0.0
            var maxErrKl_ping = 0.0
            var maxErrKl_fu = 0.0
            val outerList = ArrayList<List<*>>()
            // 每个页签创建一个Sheet对象
            val sheet = wb.getSheet(0)
            // sheet.getRows()返回该页的总行数

            //获取表格中的平局凯利,用于计算凯利方差
//            var avgkaili_sheng = sheet.getCell(8, 4).contents.replace("%", "").toDouble()
//            var avgkaili_ping = sheet.getCell(9, 4).contents.replace("%", "").toDouble()
//            var avgkaili_fu = sheet.getCell(10, 4).contents.replace("%", "").toDouble()
//
//            avgkaili_sheng = BigDecimal(avgkaili_sheng).multiply(BigDecimal("100")).toDouble()
//            avgkaili_ping = BigDecimal(avgkaili_ping).multiply(BigDecimal("100")).toDouble()
//            avgkaili_fu = BigDecimal(avgkaili_fu).multiply(BigDecimal("100")).toDouble()

            //统计凯利方差值
            val fangchaList_sheng = mutableListOf<Double>()
            val fangchaList_ping = mutableListOf<Double>()
            val fangchaList_fu = mutableListOf<Double>()


            var avgkaili_sheng = 0.0
            var avgkaili_ping = 0.0
            var avgkaili_fu = 0.0
            var count = 0
            for (i in 0 until top + 9) {
                if (i > 9) {
                    if (i % 2 != 0) {
                        avgkaili_sheng += BigDecimal(sheet.getCell(8, i).contents).multiply(BigDecimal("100")).toDouble()
                        avgkaili_ping += BigDecimal(sheet.getCell(9, i).contents).multiply(BigDecimal("100")).toDouble()
                        avgkaili_fu += BigDecimal(sheet.getCell(10, i).contents).multiply(BigDecimal("100")).toDouble()
                        count++
                    }
                }
            }

            avgkaili_sheng = formatDouble2Num(avgkaili_sheng / count)
            avgkaili_ping = formatDouble2Num(avgkaili_ping / count)
            avgkaili_fu = formatDouble2Num(avgkaili_fu / count)



            for (i in 0 until top + 9) {
                val innerList = ArrayList<String>()
                //i,j,k为胜负平的凯利指数,H为返还率,从第10行开始起
                if (i > 9) {
                    if (i % 2 != 0) {
                        //返还率
                        val fanhuanlv = sheet.getCell(7, i).contents.replace("%", "")
                        //胜
                        var sheng = sheet.getCell(8, i).contents
                        sheng = BigDecimal(sheng).multiply(BigDecimal("100")).toString()
                        //平
                        var ping = sheet.getCell(9, i).contents
                        ping = BigDecimal(ping).multiply(BigDecimal("100")).toString()
                        //负
                        var fu = sheet.getCell(10, i).contents
                        fu = BigDecimal(fu).multiply(BigDecimal("100")).toString()


                        var tmp = emptyArray<Double>()

                        if (fu != sheng || sheng != ping || fu != ping) {
                            //计算最接近返还率
                            val cha_sheng = BigDecimal(sheng).minus(BigDecimal(fanhuanlv))
                            val cha_ping = BigDecimal(ping).minus(BigDecimal(fanhuanlv))
                            val cha_fu = BigDecimal(fu).minus(BigDecimal(fanhuanlv)).abs()

                            val chartmp = arrayOf(cha_sheng.toDouble().absoluteValue, cha_ping.toDouble().absoluteValue, cha_fu.toDouble().absoluteValue)
                            chartmp.sort()


                            if (cha_sheng.toDouble().absoluteValue == chartmp[0] && cha_sheng.toDouble() < 8) {
                                result_sheng += 1
                            }
                            if (cha_ping.toDouble().absoluteValue == chartmp[0] && cha_ping.toDouble() < 8) {
                                result_ping += 1
                            }
                            if (cha_fu.toDouble().absoluteValue == chartmp[0] && cha_fu.toDouble() < 8) {
                                result_fu += 1
                            }
                            //println("--差值：-胜：${cha_sheng}--平：${cha_ping}--负：${cha_fu}----最小值：${chartmp[0]}")
                            //计算最小值
                            tmp = arrayOf(sheng.toDouble(), ping.toDouble(), fu.toDouble())
                            tmp.sort()
                            if (sheng.toDouble() == tmp[0] && sheng.toDouble() < 110) {
                                result_sheng += 1
                            }
                            if (ping.toDouble() == tmp[0] && ping.toDouble() < 110) {
                                result_ping += 1
                            }
                            if (fu.toDouble() == tmp[0] && fu.toDouble() < 110) {
                                result_fu += 1
                            }

                        }
                        if (tmp.isNotEmpty()) {
                            var errorMsg = ""
                            if (fu.toDouble() > tmp_lisan || sheng.toDouble() > tmp_lisan || ping.toDouble() > tmp_lisan) {
                                errorMsg += "警告：公司【${sheet.getCell(0, i - 1).contents}】给出以下凯利值：返还率：【${fanhuanlv}】，最小值：${tmp[0]}，"
                            }
                            if (sheng.toDouble() > tmp_lisan) {
                                errorMsg += "【胜：${sheng}】--"
                                errkl_sheng += 1

                                if (maxErrKl_sheng < sheng.toDouble()) {
                                    maxErrKl_sheng = sheng.toDouble()
                                }
                            }
                            if (ping.toDouble() > tmp_lisan) {
                                errorMsg += "【平：${ping}】--"
                                errkl_ping += 1
                                if (maxErrKl_ping < ping.toDouble()) {
                                    maxErrKl_ping = ping.toDouble()
                                }
                            }
                            if (fu.toDouble() > tmp_lisan) {
                                errorMsg += "【负：${fu}】--"
                                errkl_fu += 1
                                if (maxErrKl_fu < fu.toDouble()) {
                                    maxErrKl_fu = fu.toDouble()
                                }
                            }
                            if (errorMsg.isNotBlank()) {
                                //System.err.println(errorMsg)
                            }
                        }
                        //计算凯利值离散,凯利方差
                        fangchaList_sheng.add((avgkaili_sheng - sheng.toDouble()) * (avgkaili_sheng - sheng.toDouble()))
                        fangchaList_ping.add((avgkaili_ping - ping.toDouble()) * (avgkaili_ping - ping.toDouble()))
                        fangchaList_fu.add((avgkaili_fu - fu.toDouble()) * (avgkaili_fu - fu.toDouble()))

                        if (fanhuanlv.isEmpty()) {
                            continue
                        }

                    } else {
                        //初盘凯利值
                        //print(sheet.getCell(0, i).contents)
                    }
                }
                outerList.add(i, innerList)

            }

            if ((errkl_sheng + errkl_ping + errkl_fu) > 0) {
                var yujing = "【凯利值预警提醒】超过${tmp_lisan}的凯利统计："
                if (errkl_sheng > 0) {
                    yujing += "【胜：${errkl_sheng.toInt()}家，最大值：${maxErrKl_sheng}】，"
                }

                if (errkl_ping > 0) {
                    yujing += "【平：${errkl_ping.toInt()}家，最大值：${maxErrKl_ping}】，"
                }

                if (errkl_fu > 0) {
                    yujing += "【负：${errkl_fu.toInt()}家，最大值：${maxErrKl_fu}】，"
                }
                println(yujing)
            }

            //println("【--竞彩赔率--】：胜：${sheet.getCell(1, 11).contents}--平：${sheet.getCell(2, 11).contents}--负：${sheet.getCell(3, 11).contents}")
            //==============循环结束==================计算凯利方差平均值
            var avg_fangcha_sheng_rs = 0.0
            fangchaList_sheng.forEach {
                avg_fangcha_sheng_rs += it
            }

            var avg_fangcha_ping_rs = 0.0
            fangchaList_ping.forEach {
                avg_fangcha_ping_rs += it
            }

            var avg_fangcha_fu_rs = 0.0
            fangchaList_fu.forEach {
                avg_fangcha_fu_rs += it
            }

            println("【最终凯利方差】：胜：${formatDouble2Num(avg_fangcha_sheng_rs / fangchaList_sheng.size)}，平：${formatDouble2Num(avg_fangcha_ping_rs / fangchaList_ping.size)}，负：${formatDouble2Num(avg_fangcha_fu_rs / fangchaList_fu.size)}")
            println("【--最终统计--】：胜：${result_sheng}--平：${result_ping}--负：${result_fu}")
            val allcount = result_sheng + result_ping + result_fu
            println("【最终统计占比】：胜：${divideDouble(result_sheng, allcount)}，平：${divideDouble(result_ping, allcount)}，负：${divideDouble(result_fu, allcount)}")

            return mapOf("result_sheng" to divideDouble100(result_sheng, allcount), "result_ping" to divideDouble100(result_ping, allcount), "result_fu" to divideDouble100(result_fu, allcount))
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: BiffException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }

        return null
    }
}