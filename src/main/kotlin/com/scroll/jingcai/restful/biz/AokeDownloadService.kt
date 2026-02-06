package com.scroll.jingcai.restful.biz

import org.jsoup.Jsoup
import org.jsoup.UncheckedIOException
import org.jsoup.nodes.Document
import org.springframework.stereotype.Service

/**
 * @author : windy
 * @version :1.0
 * @date : 2021/7/23 9:00
 * @mobile : 17756595878
 */
@Service
class AokeDownloadService {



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
        val res = Jsoup.connect(url).timeout(5 * 1000).maxBodySize(0).headers(headmap).followRedirects(false).ignoreContentType(true).execute()
        val html = "<html> <head></head><body> <table><tbody>"+res.body()+"</tbody></table></body></html>"
        pageDoc=  Jsoup.parseBodyFragment( html)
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