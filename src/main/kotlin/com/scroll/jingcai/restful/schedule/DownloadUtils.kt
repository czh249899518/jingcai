package com.scroll.jingcai.restful.schedule

import com.alibaba.fastjson.JSONObject
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.jsoup.UncheckedIOException
import org.jsoup.nodes.Document

class DownloadUtils() {

    companion object {

        fun dcdjsoupConnect(url: String,cookie:String): Document {
            //println(url)
            var pageDoc: Document

            val headmap = hashMapOf<String, String>(
                "Cookie" to cookie,
                "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36",
                "referer" to "https://odds.500.com/",
                "Accept-Encoding" to "gzip",
                "Connection" to "keep-alive",
                "Accept" to "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7",
                "Accept-Language" to "zh-CN,zh;q=0.9",
                "Cache-Control" to "max-age=0",
                "Sec-Ch-Ua" to "\"Google Chrome\";v=\"123\", \"Not:A-Brand\";v=\"8\", \"Chromium\";v=\"123\"",
                "Sec-Ch-Ua-Mobile" to "?0"
            )
            try {
                pageDoc = Jsoup.connect(url).timeout(5 * 1000).maxBodySize(0).headers(headmap).get()
            } catch (e: Exception) {
                e.printStackTrace()
                println("===>>>自动重连===${url}")
                pageDoc = jsoupConnect(url)
            } catch (e: UncheckedIOException) {
                println("===>>>遇到文件流错误===${url}")
                pageDoc = jsoupConnect(url)
            }

            return pageDoc
        }



        fun jsoupConnect(url: String): Document {
            //println(url)
            var pageDoc: Document

            val headmap = hashMapOf<String, String>(
                "Host" to "odds.500.com",
                "Cookie" to "tgw_l7_route=23c805a46ebe6fab245f54d4d4d201e4; Hm_lvt_4f816d475bb0b9ed640ae412d6b42cab=1667786905; Hm_lpvt_4f816d475bb0b9ed640ae412d6b42cab=1667786905; WT_FPC=id=undefined:lv=1667786905045:ss=1667786905045; sdc_session=1667786905047; sdc_userflag=1667786905047::1667786905047::1; _jzqa=1.93114087775036020.1667786905.1667786905.1667786905.1; _jzqc=1; _jzqckmp=1; _qzja=1.583549276.1667786905118.1667786905118.1667786905118.1667786905118.1667786905118.0.0.0.1.1; _qzjc=1; _qzjto=1.1.0; _jzqb=1.1.10.1667786905.1; _qzjb=1.1667786905118.1.0.0.0; __utma=63332592.60215825.1667786906.1667786906.1667786906.1; __utmc=63332592; __utmz=63332592.1667786906.1.1.utmcsr=(direct)|utmccn=(direct)|utmcmd=(none); __utmt=1; __utmb=63332592.1.10.1667786906; CLICKSTRN_ID=183.60.161.82-1667786905.154106::1FF2DCD7E12FA833EA4689449C1F6693; motion_id=1667786910459_0.21152479183552986",
                "User-Agent" to "PostmanRuntime/7.28.2",
                "referer" to "https://odds.500.com/",
                "content-type" to "application/x-www-form-urlencoded",
                "Accept-Encoding" to "gzip, deflate, br",
                "Connection" to "keep-alive"
            )
            try {
                pageDoc = Jsoup.connect(url).timeout(5 * 1000).maxBodySize(0).headers(headmap).get()
            } catch (e: Exception) {
                e.printStackTrace()
                println("===>>>自动重连===${url}")
                pageDoc = jsoupConnect(url)
            } catch (e: UncheckedIOException) {
                println("===>>>遇到文件流错误===${url}")
                pageDoc = jsoupConnect(url)
            }

            return pageDoc
        }

        fun jsoupConnectFenye(url: String): Document {
            var pageDoc: Document
            val headmap = hashMapOf<String, String>(
                "Host" to "odds.500.com",
                "Cookie" to "_jzqy=1.1565766950.1565766950.1.jzqsr=baidu.-; __utmz=63332592.1565766951.1.1.utmcsr=baidu|utmccn=(organic)|utmcmd=organic; bdshare_firstime=1565838773273; ck_RegFromUrl=http%3A//odds.500.com/; sdc_session=1569573213111; Hm_lvt_4f816d475bb0b9ed640ae412d6b42cab=1568015702,1568212273,1568879172,1569573213; _jzqa=1.3681100308149450000.1565766950.1568879172.1569573213.6; _jzqc=1; _jzqckmp=1; _qzjc=1; motion_id=1569573234276_0.12106659745148396; __utma=63332592.555593782.1565766951.1568879173.1569573269.6; __utmc=63332592; __utmt=1; WT_FPC=id=undefined:lv=1569573777745:ss=1569573213109; sdc_userflag=1569573213112::1569573777747::2; Hm_lpvt_4f816d475bb0b9ed640ae412d6b42cab=1569573778; _qzja=1.327693585.1565838773282.1568879171804.1569573213294.1569573213294.1569573777828.0.0.0.12.5; _qzjb=1.1569573213294.2.0.0.0; _qzjto=2.1.0; _jzqb=1.2.10.1569573213.1; CLICKSTRN_ID=36.57.137.58-1537148934.6531::4B16837B68650AA3E21352F18D4EB430; __utmb=63332592.2.10.1569573269",
                "User-Agent" to "PostmanRuntime/7.28.2",
                "referer" to "https://odds.500.com",
                "content-type" to "application/x-www-form-urlencoded",
                "Accept-Encoding" to "gzip, deflate, br",
                "cache-control" to "no-cache",
                "Connection" to "keep-alive"
            )
            try {
                val res = Jsoup.connect(url).timeout(5 * 1000).maxBodySize(0).headers(headmap).followRedirects(false)
                    .ignoreContentType(true).execute()
                val html = "<html> <head></head><body> <table><tbody>" + res.body() + "</tbody></table></body></html>"
                pageDoc = Jsoup.parseBodyFragment(html)
            } catch (e: Exception) {
                //e.printStackTrace()
                println("===>>>自动重连分页===${url}")
                pageDoc = jsoupConnectFenye(url)
            } catch (e: UncheckedIOException) {
                println("===>>>遇到文件流错误===${url}")
                pageDoc = jsoupConnectFenye(url)
            }
            return pageDoc
        }


        fun jsoupConnectResponse(url: String): Connection.Response {
            //println(url)
            var pageDoc: Connection.Response
            try {
                pageDoc = Jsoup.connect(url)
                    .header("Accept", "*/*")
                    .header(
                        "Cookie",
                        "__utmz=63332592.1667786906.1.1.utmcsr=(direct)|utmccn=(direct)|utmcmd=(none); ck_RegFromUrl=https%3A//odds.500.com/; sdc_session=1674963383532; Hm_lvt_4f816d475bb0b9ed640ae412d6b42cab=1672413197,1672506570,1673615106,1674963384; _qzjc=1; _jzqc=1; _jzqckmp=1; __utmc=63332592; _jzqa=1.93114087775036020.1667786905.1674963384.1674984940.11; __utma=63332592.60215825.1667786906.1674963385.1674984941.11; __utmt=1; motion_id=1674984942214_0.33181300423977533; tgw_l7_route=628762f1b9e8827437e55a8d19ba77dd; _qzja=1.583549276.1667786905118.1674963383886.1674984939754.1674984943774.1674984951698.0.0.0.25.11; _qzjb=1.1674984939754.3.0.0.0; _qzjto=4.2.0; _jzqb=1.3.10.1674984940.1; Hm_lpvt_4f816d475bb0b9ed640ae412d6b42cab=1674984952; WT_FPC=id=undefined:lv=1674984951771:ss=1674984939703; sdc_userflag=1674984939705::1674984951774::3; __utmb=63332592.3.10.1674984941; CLICKSTRN_ID=183.60.161.82-1667786905.154106::1FF2DCD7E12FA833EA4689449C1F6693"
                    )
                    .header("Accept-Encoding", "gzip, deflate")
                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
                    .header("Content-Type", "application/json;charset=UTF-8")
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
                    .header("Referer", "https://odds.500.com/")
                    .timeout(1000).ignoreContentType(true).execute()
            } catch (e: Exception) {
                //e.printStackTrace()
                println("===>>>自动重连===${url}")
                pageDoc = jsoupConnectResponse(url)
            } catch (e: UncheckedIOException) {
                println("===>>>遇到文件流错误===${url}")
                pageDoc = jsoupConnectResponse(url)
            }

            return pageDoc
        }

        //获取代理池
        fun jsoupGetProxy(): JSONObject {
            val response = Jsoup.connect("http://demo.spiderpy.cn/get/?type=https")
                .header("Accept", "*/*")
                .timeout(5000).header("Content-Type", "application/json;charset=UTF-8").ignoreContentType(true).get()
            val json = JSONObject.parseObject(response.body().text())
            return json
        }

    }

}