package com.scroll.jingcai.restful.schedule.aoke

import com.scroll.jingcai.restful.schedule.stringFormat
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.jsoup.UncheckedIOException
import org.jsoup.nodes.Document
import java.io.*
import java.text.SimpleDateFormat
import java.util.*


/**
 * @author : windy
 * @version :1.0
 * @date : 2021/7/26 14:52
 * @mobile : 17756595878
 */
class AokeDownloadUtils {
    companion object {

        //private const val downloadPath="D:/aokedata/"
        private const val downloadPath="/aokedata/"

        fun jsoupConnect(url: String,proxyIp:String,proxyPort:Int): Document {
            //println(url)
            var pageDoc: Document

            val headmap = hashMapOf<String, String>(
                "Cookie" to "_ga=GA1.2.746028747.1669195872; LastUrl=; __bid_n=184a3d3c1cf63019314207; FirstURL=www.okooo.com; FirstOKURL=https%3A//jingcai.okooo.com/; First_Source=www.okooo.com; FPTOKEN=30\$15nwN4r2AZhZ2KA5dzJ3V8Ig+LZR9xZyPyeftqwuwsTygcdXALjUid/6HC2XLfl4aI2Up/kcNCR6j4Ww2nPyEFBXgcnkFHBmXXhhGrYlsbn4QGL8AOqIN9bnLPnc0kHR/KxbgBgTY1WQ5Vk+tiWdvhT+6omyi6HcvmNYDTEb5ltjP5WcZf52xAfc8xqQJDx4ruhLSdt8nCGSQe9e+QFl1HwwZoxGYhEoOGs7X/3o2dKHBV4fwogy6pQLsYdM0Xkem65f/KUqihQ16sW0jT/Ef2zodmKNXu28dtEv3WIsFCw8Awy2i25RPQcjYnQ5seP9EFQWU1U+jSykDMkXuI+CyZPFuHXo1X+tA3AgIcESKX4vmUU9qG5w5hJUuS/0xXrP|NNcFZpNFXhNitR4qTQ9y3IIgD6hBzKc93MYTvlM2hpQ=|10|c9a942fb145d861e0a84b6d52605ab7a; FEID=v10-18b6aefc3aec5777e7d0c464a3ff1f157bc08e8c; __xaf_fpstarttimer__=1671680093932; __xaf_thstime__=1671680093968; __xaf_fptokentimer__=1671680093996; OkTouchAutoUuid=98de6c3dba7f41ef3c158a735e028625; OkTouchMsIndex=2; M_UserName=%22ok_174430194177%22; M_UserID=30169082; M_Ukey=3bbdea1b16b50abd5193703309d505fd; __utmz=56961525.1673091524.8.5.utmcsr=baidu|utmccn=(organic)|utmcmd=organic; __utmc=56961525; Hm_lvt_213d524a1d07274f17dfa17b79db318f=1671680094,1673066571,1673614801; pm=; PHPSESSID=f681ad05de2ceff6d91d03ae46943d30d1efe706; acw_tc=2f624a1016736221003772963e202156a2123f427070532f661eb3589fb98a; __utma=56961525.746028747.1669195872.1673614801.1673622100.11; LStatus=N; LoginStr=%7B%22welcome%22%3A%22%u60A8%u597D%uFF0C%u6B22%u8FCE%u60A8%22%2C%22login%22%3A%22%u767B%u5F55%22%2C%22register%22%3A%22%u6CE8%u518C%22%2C%22TrustLoginArr%22%3A%7B%22alipay%22%3A%7B%22LoginCn%22%3A%22%u652F%u4ED8%u5B9D%22%7D%2C%22tenpay%22%3A%7B%22LoginCn%22%3A%22%u8D22%u4ED8%u901A%22%7D%2C%22weibo%22%3A%7B%22LoginCn%22%3A%22%u65B0%u6D6A%u5FAE%u535A%22%7D%2C%22renren%22%3A%7B%22LoginCn%22%3A%22%u4EBA%u4EBA%u7F51%22%7D%2C%22baidu%22%3A%7B%22LoginCn%22%3A%22%u767E%u5EA6%22%7D%2C%22snda%22%3A%7B%22LoginCn%22%3A%22%u76DB%u5927%u767B%u5F55%22%7D%7D%2C%22userlevel%22%3A%22%22%2C%22flog%22%3A%22hidden%22%2C%22UserInfo%22%3A%22%22%2C%22loginSession%22%3A%22___GlobalSession%22%7D; FPTOKEN=zNV2+9h6r4bJrJGwqhnIuey8Qjz26zU5bn37qIp4zx7stQ7VH6zlmSw+t0uSA3pOfnt5GLIsRav9SCQ5ohOGGADUPrqB23U3v+Me50J11fL6aVylgXuiPMGMJuO+prNZsnf4UyFMio0D/6NNbf6t34kH+FQvYYjXvm4fuX8zxqwtFhdlASKhDiEDpnhrM8U/bdI1Tr8RCEKPUJUwnkpOZl7HmHvm9nvZFX4o/zis5SdmaVHo1bSKjE9hJlBb3mlT4cLFl/CrbUAGtDzIO8PtR+MQ5TcRIBEfUVQB43Lwx73MlmF/43aSF/SIFrqIAmQMFx5CBcKP2U+ekv7biJU9g2GjfJiZchRLbuXnzA5vsJoewblUq4ryFNnwOc0nNHCquG6wDAHV6wmiuySo8EbjWg==|SC+VhGvp2wbQpUq3n3/H6mAUNcKrfv4DBSLq5m67rK0=|10|49d88846b0e9c7b0bd03671a68d547f3; Hm_lpvt_213d524a1d07274f17dfa17b79db318f=1673622189; __utmb=56961525.6.8.1673622189368",
                "User-Agent" to "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/50.0.2661.87 Safari/537.36 OPR/37.0.2178.32",
                "referer" to "https://www.okooo.com/"
            )
            Thread.sleep(1000)
            try {
                pageDoc = Jsoup.connect(url).timeout(5 * 1000).proxy(proxyIp,proxyPort)
                    .userAgent("Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/50.0.2661.87 Safari/537.36 OPR/37.0.2178.32")
                    .maxBodySize(0).headers(headmap).get()
            } catch (e: Exception) {
                //e.printStackTrace()
                Thread.sleep(2000)
                println("===>>>自动重连===${url}")
                pageDoc = jsoupConnect(url,proxyIp,proxyPort)
            } catch (e: UncheckedIOException) {
                Thread.sleep(2000)
                println("===>>>遇到文件流错误===${url}")
                pageDoc = jsoupConnect(url,proxyIp,proxyPort)
            }
            return pageDoc
        }



        //无代理
        fun jsoupConnect(url: String): Document {
            //println(url)
            var pageDoc: Document

            val headmap = hashMapOf<String, String>(
                "Cookie" to "_ga=GA1.2.746028747.1669195872; LastUrl=; __bid_n=184a3d3c1cf63019314207; FirstURL=www.okooo.com; FirstOKURL=https%3A//jingcai.okooo.com/; First_Source=www.okooo.com; FPTOKEN=30\$15nwN4r2AZhZ2KA5dzJ3V8Ig+LZR9xZyPyeftqwuwsTygcdXALjUid/6HC2XLfl4aI2Up/kcNCR6j4Ww2nPyEFBXgcnkFHBmXXhhGrYlsbn4QGL8AOqIN9bnLPnc0kHR/KxbgBgTY1WQ5Vk+tiWdvhT+6omyi6HcvmNYDTEb5ltjP5WcZf52xAfc8xqQJDx4ruhLSdt8nCGSQe9e+QFl1HwwZoxGYhEoOGs7X/3o2dKHBV4fwogy6pQLsYdM0Xkem65f/KUqihQ16sW0jT/Ef2zodmKNXu28dtEv3WIsFCw8Awy2i25RPQcjYnQ5seP9EFQWU1U+jSykDMkXuI+CyZPFuHXo1X+tA3AgIcESKX4vmUU9qG5w5hJUuS/0xXrP|NNcFZpNFXhNitR4qTQ9y3IIgD6hBzKc93MYTvlM2hpQ=|10|c9a942fb145d861e0a84b6d52605ab7a; FEID=v10-18b6aefc3aec5777e7d0c464a3ff1f157bc08e8c; __xaf_fpstarttimer__=1671680093932; __xaf_thstime__=1671680093968; __xaf_fptokentimer__=1671680093996; OkTouchAutoUuid=98de6c3dba7f41ef3c158a735e028625; OkTouchMsIndex=2; M_UserName=%22ok_174430194177%22; M_UserID=30169082; M_Ukey=3bbdea1b16b50abd5193703309d505fd; __utmz=56961525.1673091524.8.5.utmcsr=baidu|utmccn=(organic)|utmcmd=organic; __utmc=56961525; Hm_lvt_213d524a1d07274f17dfa17b79db318f=1671680094,1673066571,1673614801; pm=; PHPSESSID=f681ad05de2ceff6d91d03ae46943d30d1efe706; acw_tc=2f624a1016736221003772963e202156a2123f427070532f661eb3589fb98a; __utma=56961525.746028747.1669195872.1673614801.1673622100.11; LStatus=N; LoginStr=%7B%22welcome%22%3A%22%u60A8%u597D%uFF0C%u6B22%u8FCE%u60A8%22%2C%22login%22%3A%22%u767B%u5F55%22%2C%22register%22%3A%22%u6CE8%u518C%22%2C%22TrustLoginArr%22%3A%7B%22alipay%22%3A%7B%22LoginCn%22%3A%22%u652F%u4ED8%u5B9D%22%7D%2C%22tenpay%22%3A%7B%22LoginCn%22%3A%22%u8D22%u4ED8%u901A%22%7D%2C%22weibo%22%3A%7B%22LoginCn%22%3A%22%u65B0%u6D6A%u5FAE%u535A%22%7D%2C%22renren%22%3A%7B%22LoginCn%22%3A%22%u4EBA%u4EBA%u7F51%22%7D%2C%22baidu%22%3A%7B%22LoginCn%22%3A%22%u767E%u5EA6%22%7D%2C%22snda%22%3A%7B%22LoginCn%22%3A%22%u76DB%u5927%u767B%u5F55%22%7D%7D%2C%22userlevel%22%3A%22%22%2C%22flog%22%3A%22hidden%22%2C%22UserInfo%22%3A%22%22%2C%22loginSession%22%3A%22___GlobalSession%22%7D; FPTOKEN=zNV2+9h6r4bJrJGwqhnIuey8Qjz26zU5bn37qIp4zx7stQ7VH6zlmSw+t0uSA3pOfnt5GLIsRav9SCQ5ohOGGADUPrqB23U3v+Me50J11fL6aVylgXuiPMGMJuO+prNZsnf4UyFMio0D/6NNbf6t34kH+FQvYYjXvm4fuX8zxqwtFhdlASKhDiEDpnhrM8U/bdI1Tr8RCEKPUJUwnkpOZl7HmHvm9nvZFX4o/zis5SdmaVHo1bSKjE9hJlBb3mlT4cLFl/CrbUAGtDzIO8PtR+MQ5TcRIBEfUVQB43Lwx73MlmF/43aSF/SIFrqIAmQMFx5CBcKP2U+ekv7biJU9g2GjfJiZchRLbuXnzA5vsJoewblUq4ryFNnwOc0nNHCquG6wDAHV6wmiuySo8EbjWg==|SC+VhGvp2wbQpUq3n3/H6mAUNcKrfv4DBSLq5m67rK0=|10|49d88846b0e9c7b0bd03671a68d547f3; Hm_lpvt_213d524a1d07274f17dfa17b79db318f=1673622189; __utmb=56961525.6.8.1673622189368",
                "User-Agent" to "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/50.0.2661.87 Safari/537.36 OPR/37.0.2178.32",
                "referer" to "https://www.okooo.com/"
            )
            Thread.sleep(1000)
            try {
                pageDoc = Jsoup.connect(url).timeout(5 * 1000)
                    .userAgent("Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/50.0.2661.87 Safari/537.36 OPR/37.0.2178.32")
                    .maxBodySize(0).headers(headmap).get()
            } catch (e: Exception) {
                //e.printStackTrace()
                Thread.sleep(2000)
                println("===>>>自动重连===${url}")
                pageDoc = jsoupConnect(url)
            } catch (e: UncheckedIOException) {
                Thread.sleep(2000)
                println("===>>>遇到文件流错误===${url}")
                pageDoc = jsoupConnect(url)
            }
            return pageDoc
        }


        fun downloadAokeXls(url:String,fileName:String,token:String,proxyIp:String,proxyPort:Int):String {
            val headmap = hashMapOf<String, String>(
                    "Cookie" to token,
                    "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36",
                    "content-type" to "application/force-download",
                    "referer" to "https://www.okooo.com/"
            )
            Thread.sleep(3000)
            try {
                val response = Jsoup.connect(url).timeout(5 * 10000).proxy(proxyIp,proxyPort).maxBodySize(0).headers(headmap).method(Connection.Method.GET).followRedirects(false).ignoreContentType(true).execute()
                val bufferedInputStream: BufferedInputStream = response.bodyStream()
                return saveFile(bufferedInputStream,  fileName)//保存文件的地址
            } catch (e: Exception) {
                println("===>>>下载链接异常，请检查===${url}")
                e.printStackTrace()
                return ""
            }
        }

        //无代理
        fun downloadAokeXls(url:String,fileName:String,token:String):String {
            val headmap = hashMapOf<String, String>(
                "Cookie" to token,
                "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36",
                "content-type" to "application/force-download",
                "referer" to "https://www.okooo.com/"
            )
            Thread.sleep(3000)
            try {
                val response = Jsoup.connect(url).timeout(5 * 10000).maxBodySize(0).headers(headmap).method(Connection.Method.GET).followRedirects(false).ignoreContentType(true).execute()
                val bufferedInputStream: BufferedInputStream = response.bodyStream()
                return saveFile(bufferedInputStream,  fileName)//保存文件的地址
            } catch (e: Exception) {
                println("===>>>下载链接异常，请检查===${url}")
                e.printStackTrace()
                return ""
            }
        }

        /**
         * 保存文件到本地
         * @param bufferedInputStream
         * @param savePath
         */
        fun saveFile(bufferedInputStream: BufferedInputStream, filename: String?):String { //一次最多读取1k
            val buffer = ByteArray(1024*4)
            //实际读取的长度
            var readLenghth: Int
            //根据文件保存地址，创建文件输出流

            val curdate = SimpleDateFormat("yyyy-MM-dd").format(Date())
            val filedir = File("$downloadPath$curdate/")
            if(!filedir.exists()){
                filedir.mkdirs()
            }
            val file = File("$downloadPath$curdate/",filename).writeBytes(bufferedInputStream.readBytes())
            bufferedInputStream.close()
            return "$downloadPath$curdate/$filename"
        }



        fun jsoupConnectFenye(url: String): Document {
            var pageDoc: Document
            val headmap = hashMapOf<String, String>(
                "Cookie" to "LastUrl=; FirstURL=www.okooo.com/jingcai/shuju/peilv/2021-07-11/; FirstOKURL=https%3A//www.okooo.com/soccer/match/1125226/odds/stat/42/%3Ftype%3Dstart%26range%3Dall; First_Source=www.okooo.com; Hm_lvt_213d524a1d07274f17dfa17b79db318f=1626226246; __utmc=56961525; pm=; PHPSESSID=8e0c6a513543af9bb0a2ee159d1ac47b474f299d; OKSID=7ffd70f12e46b1b9a8dc9fa0b7fe1f80e8c0f400; _ga=GA1.2.637440385.1626145421; acw_tc=2f624a4916272817729704288e60108c70e554109997bc430a114203fd6b4f; __utma=56961525.637440385.1626145421.1627002998.1627281774.5; __utmz=56961525.1627281774.5.5.utmcsr=baidu|utmccn=(organic)|utmcmd=organic; LStatus=N; LoginStr=%7B%22welcome%22%3A%22%u60A8%u597D%uFF0C%u6B22%u8FCE%u60A8%22%2C%22login%22%3A%22%u767B%u5F55%22%2C%22register%22%3A%22%u6CE8%u518C%22%2C%22TrustLoginArr%22%3A%7B%22alipay%22%3A%7B%22LoginCn%22%3A%22%u652F%u4ED8%u5B9D%22%7D%2C%22tenpay%22%3A%7B%22LoginCn%22%3A%22%u8D22%u4ED8%u901A%22%7D%2C%22weibo%22%3A%7B%22LoginCn%22%3A%22%u65B0%u6D6A%u5FAE%u535A%22%7D%2C%22renren%22%3A%7B%22LoginCn%22%3A%22%u4EBA%u4EBA%u7F51%22%7D%2C%22baidu%22%3A%7B%22LoginCn%22%3A%22%u767E%u5EA6%22%7D%2C%22snda%22%3A%7B%22LoginCn%22%3A%22%u76DB%u5927%u767B%u5F55%22%7D%7D%2C%22userlevel%22%3A%22%22%2C%22flog%22%3A%22hidden%22%2C%22UserInfo%22%3A%22%22%2C%22loginSession%22%3A%22___GlobalSession%22%7D; times=2; __utmb=56961525.28.8.1627282063654",
                "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36",
                "referer" to "https://www.okooo.com/"
            )
            Thread.sleep(1000)
            try {
                val res = Jsoup.connect(url).timeout(5 * 1000).maxBodySize(0).headers(headmap).followRedirects(false).ignoreContentType(true).execute()
                val html = "<html> <head></head><body> <table><tbody>"+ stringFormat(res.body()) +"</tbody></table></body></html>"
                pageDoc=  Jsoup.parseBodyFragment( html)
            } catch (e: Exception) {
                //e.printStackTrace()
                println("===>>>自动重连分页===${url}")
                Thread.sleep(2000)
                pageDoc = jsoupConnectFenye(url)
            } catch (e: UncheckedIOException) {
                Thread.sleep(2000)
                println("===>>>遇到文件流错误===${url}")
                pageDoc = jsoupConnectFenye(url)
            }
            return pageDoc
        }

        fun stringFormat(str: String): String {
            var result = str.replace("<span style='font-size:0;'>!</span>", "")
            result = result.replace("<span style='font-size:0;'>#</span>", "")
            return result
        }

    }

}

