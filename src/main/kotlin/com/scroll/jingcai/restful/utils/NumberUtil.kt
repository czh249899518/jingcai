package com.scroll.jingcai.restful.utils

import java.math.BigDecimal

object  NumberUtil {


    fun divideDouble(first: Double, second: Double): String {
        val b1 = BigDecimal(first.toString() + "")
        val b2 = BigDecimal(second.toString() + "")
        var rs = formatDouble2Num(b1.divide(b2, 4, BigDecimal.ROUND_DOWN).toDouble() * 100)
        return "${rs}%"
    }
    fun divideDouble100(first: Double,  second: Double): Double {
        var sec = second
        if(sec==0.0){
            sec = 1.0
        }
        val b1 = BigDecimal(first.toString() + "")
        val b2 = BigDecimal(sec.toString() + "")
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

    fun formatDouble6Num(d: Double?): Double {
        var d = d
        if (d == null) {
            d = 0.0
        }
        try {
            return BigDecimal(d.toString() + "").setScale(6, BigDecimal.ROUND_DOWN).toDouble()
        } catch (e: Exception) {
            return 0.0
        }

    }

}