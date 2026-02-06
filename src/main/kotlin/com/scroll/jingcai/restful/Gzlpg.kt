//package com.scroll.jingcai.restful
//
//import java.math.RoundingMode
//import java.text.DecimalFormat
//
///**
// * @author        : Windy
// * @since         : 2020/11/4 9:14
// * @phone       : 17756595878
// * @version       :1.0
// */
//class Gzlpg {
//
//
//}
//
//
//fun main(args: Array<String>) {
//
//
//    val format = DecimalFormat("0.##")
//    //未保留小数的舍弃规则，RoundingMode.FLOOR表示直接舍弃。
//    format.roundingMode = RoundingMode.FLOOR
//
//
//    //信息流量费  元/条
//    val baseJine = 35.0
//
//    //金融机构LIST
//    val jrjglist = arrayListOf<Map<String, String>>(
////            mapOf<String, String>("company" to "中国人寿财产保险股份有限公司合肥市中心支公司", "jine" to "48233.26", "tiaoshu" to "301"),
////            mapOf<String, String>("company" to "浙商财险安徽分公司", "jine" to "65298.66", "tiaoshu" to "236"),
////            mapOf<String, String>("company" to "天安财险宿州中支", "jine" to "1668.21", "tiaoshu" to "54"),
////            mapOf<String, String>("company" to "中国平安财险宣城中支", "jine" to "77634.59", "tiaoshu" to "509"),
////            mapOf<String, String>("company" to "安诚财险安徽分公司", "jine" to "48898.52", "tiaoshu" to "177"),
////            mapOf<String, String>("company" to "永安财险安徽分公司", "jine" to "35148.69", "tiaoshu" to "121")
//            mapOf<String, String>("company" to "投标保证保险", "jine" to "119798", "tiaoshu" to "614")
//    )
//
//    jrjglist.forEach {
//
//        //实施系数s
//        var ssxs = 0.2
//        //维护系数w
//        var whxs = 0.40
//
//        //维护人数
//        var peopleCount = 1.0;
//        //人均维护金额
//        val rjwhjine = 100000.0
//
//
//        if (Math.rint(it.get("jine")!!.toDouble().div(rjwhjine)) > 1) {
//            peopleCount = Math.rint(it.get("jine")!!.toDouble().div(rjwhjine))
//        }
//        //println("${it.get("company")}实际需要维护人数："+peopleCount)
//
//
//        //维护人数每增加basePeople人，则实施系数增加0.05，维护系数：运维人数/basePeople *0.05 不足0.2的按照0.2计算
//        val basePeople = 2
//        var tmp_ssxs = Math.rint(peopleCount / basePeople).times(0.05)
//        ssxs += tmp_ssxs
//        //println("${it.get("company")}实际需要实施系数："+ssxs)
//
//        //维护人数每增加baseWhxsPeople人，维护系数增加0.05
//        val baseWhxsPeople = 2
//
//        var tmp_whxs = Math.rint(peopleCount / baseWhxsPeople).times(0.05)
//        whxs += tmp_whxs
//        //println("${it.get("company")}实际需要维护系数："+whxs)
//
//        //计算结算差额=实际分得保费-流量费总计
//        val jsce = it.get("jine")!!.toDouble().minus(it.get("tiaoshu")!!.toInt().times(baseJine))
//        //反推出工作量D
//        var ftgzl = jsce.div(1 + ssxs).div(whxs).div(peopleCount)
//
//
//        val res_ftgzl = format.format(ftgzl)
//        val res_ssxs = format.format(ssxs)
//        val res_whxs = format.format(whxs)
//
//
//        println("【${it.get("company")}】平均个人工作量：$res_ftgzl，实施系数：$res_ssxs，维护系数：$res_whxs，维护人数：$peopleCount")
//    }
//
//}