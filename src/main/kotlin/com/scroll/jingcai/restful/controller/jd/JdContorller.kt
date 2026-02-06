package com.scroll.jingcai.restful.controller.jd//package com.scroll.jingcai.restful.controller
//
//import com.alibaba.fastjson.JSONObject
//import com.scroll.jingcai.restful.biz.LqComputerService
//import org.jsoup.Connection
//import org.jsoup.Jsoup
//import org.jsoup.UncheckedIOException
//import org.springframework.web.bind.annotation.RequestMapping
//import org.springframework.web.bind.annotation.RestController
//import java.io.IOException
//import java.text.SimpleDateFormat
//import java.util.*
//
//
//@RestController
//@RequestMapping(value = "/jd")
//class JdContorller(
//        private final val lqComputerService: LqComputerService) {
//
//
//}
//
//
//fun main444(args: Array<String>) {
//    //产品ID
//    val productid = "117201429"
//    //最大金额
//    val MAX_MONEY = 15
//
//    val cookie="mba_muid=15670834138171207708078; pt_key=AAJdZ8vDADDwb2zZ-rPOnk7tDCMcbndeVtybL1G8dDMHywV3o64xf9_7-HB9dEDf5BrpB_bNCos; pt_pin=jd_vaBqfbuEYcGc; pt_token=lvztz91m; pwdt_id=jd_vaBqfbuEYcGc; 3AB9D23F7A4B3C9B=2FMZCNBMDNAN4PNVTJQ2NLQRKIZNHCA2YL4FKS3D7TMQVPOSVC6MHOE3SGA37TO5ACQI55SOA35ERA7V6C3RCPUPZU; shshshfp=9385268108d490a1eafbd61ca1b402c9; shshshfpa=2e5164c1-b72d-98a9-cb03-23a184e0a6fb-1569219339; areaId=14; ipLoc-djd=14-1116-3432-0; shshshfpb=gwyKjHRCczsXB8A5wyN%20phw%3D%3D; __jda=104464258.15670834138171207708078.1567083413.1567083413.1569296321.2; __jdc=104464258; __jdv=104464258|direct|-|none|-|1569296320947; __tak=a5789698066b3619dcf30e85345d1b944a908cd2881cb187f0db0cf4c0d81567944aa62526b33eeae6d43f6f83a0384dd878a85a15b6abba09bc8a3e88a58f35c943260231f1d78916be8d0b076d1d00; _c_id=d6s4yiamjy63um9eu281569296366286fkia; pin=jd_vaBqfbuEYcGc; unick=%E6%80%92%E6%9B%B0%E6%88%91%E6%9C%8D; thor=862B0943923C8AD9F1A1A2BE2CF5A6F0BEFCC43C8A81954917667CA5123CF1B7DE9C28AD32337F6B0207D905176CD0E3F3BD16184F60853378CEFA4B2CAEAAB0AE53B9E60503FCC2476727AC8689E14CE7AFA4807204A2FD07D778619FE38C5C0138918EEA2DD72C412B693FE0AC664A0087FA1392D1319EE1CC70806308B12A1D11A62B8A7A89923CCD5F12D8B14FE040D66FF63CAFA5D58F7064D10B985370; __jdb=104464258.20.15670834138171207708078|2.1569296321"
//    val detail_url = "https://used-api.jd.com/auctionRecord/batchCurrentInfo?auctionId=${productid}&callback="
//    //查询商品历史成交价
//    val historyUrl = "https://used-api.jd.com/auction/detail?callback=&auctionId=${productid}"
//    val historyDoc = jsoupConnectResponse2(historyUrl)
//    val historyRs=historyDoc.body()
//    val historyMesg = historyRs.substring(5, historyRs.length - 2)
//    val historyJsonObj = JSONObject.parseObject(historyMesg)
//
//
//    //查询商品信息
//    val goosinfo=historyJsonObj.getJSONObject("data").getJSONObject("auctionInfo")
//
//    val curdate = Date().time
//    val endtime = goosinfo["endTime"].toString().toLong()
//
//
//    println("当前商品为【${goosinfo["id"]}】：【${goosinfo["productName"]}】===结束时间：${SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date(goosinfo["endTime"].toString().toLong()))}")
//    println("【新品价格：${goosinfo["cappedPrice"]}==当前价格：${goosinfo["currentPrice"]}===最高可拍价格：${goosinfo["maxPrice"]}】")
//
//    //历史价格
//    val hisRecords = historyJsonObj.getJSONObject("data").getJSONArray("historyRecord")
//    hisRecords.forEach {
//        val record = JSONObject.parseObject(it.toString())
//        println("历史成交金额：${record["offerPrice"]}======购买时间：${ SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date(record["endTime"].toString().toLong()))}======获拍人：${record["userNickname"]}")
//    }
//    println("============历史成交价===================")
//    val timeDef = (endtime-curdate)
//    println("距离结束还差${timeDef/1000}秒")
//    if(timeDef>0){
//        Thread.sleep(timeDef-2000)
//    }else{
//        println("已经结束")
//    }
//    //京东查询商品价格
//    for (i in 1..100) {
//        val detailDoc = jsoupConnectResponse2(detail_url)
//        val result= detailDoc.body()
//        val detailjsonMesg = result.substring(5, result.length - 2)
//        //println(detailjsonMesg)
//        val detailresponse = JSONObject.parseObject(detailjsonMesg, JdDetailResponse::class.java)
//        val detailMap = JSONObject.parseObject(detailresponse.data!!.get(productid))
//        val currentPrice = detailMap["currentPrice"].toString().toDouble()
//        val bidderNickName=detailMap["bidderNickName"].toString()
//        println("当前第【${i}】次查询最高价为：${currentPrice}，出价人:${bidderNickName}")
//        //判断是否为自己。如果不是再出价
//        if(!"怒***服".equals(bidderNickName)){
//            //出价
//            if(currentPrice<=MAX_MONEY){
//                println("开始抢标，抢标金额：${(currentPrice+1).toInt()}")
//                priceBuy(productid,"${(currentPrice+1).toInt()}","p0120003dbdlogo",cookie)
//            }else{
//                println("价格太高，放弃抢标！")
//                break
//            }
//        }else{
//            println("当前自己中标，不继续加码")
//        }
//        //Thread.sleep(1000*60*30)
//    }
//}
//
//
//fun hsitory(productid:String){
//    val historyUrl = "https://used-api.jd.com/auction/detail?callback=&auctionId=${productid}"
//    val historyDoc = jsoupConnectResponse2(historyUrl)
//    val historyRs=historyDoc.body()
//    val historyMesg = historyRs.substring(5, historyRs.length - 2)
//
//    val historyJsonObj = JSONObject.parseObject(historyMesg)
//    val hisRecords = historyJsonObj.getJSONObject("data").getJSONArray("historyRecord")
//    hisRecords.forEach {
//        val record = JSONObject.parseObject(it.toString())
//        println("历史成交金额：${record["offerPrice"]}====${ SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date(record["endTime"].toString().toLong()))}")
//    }
//
//}
//fun jsoupList(url: String): Connection.Response {
//    //println(url)
//    var pageDoc: Connection.Response
//    try {
//        pageDoc = Jsoup.connect(url)
//                .header("Accept", "*/*")
//                .header("Accept-Encoding", "gzip, deflate")
//                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                .header("Referer", "https://paipai.m.jd.com/m/dblists.html?shareFrom=paipaiApp&showhead=")
//                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36")
//                .timeout(10000).ignoreContentType(true).execute()
//    } catch (e: Exception) {
//        //e.printStackTrace()
//        //println("===>>>自动重连===${url}")
//        pageDoc = jsoupList(url)
//    } catch (e: UncheckedIOException) {
//        println("===>>>遇到文件流错误===${url}")
//        pageDoc = jsoupList(url)
//    }
//    return pageDoc
//}
//
//fun jsoupConnectResponse2(url: String): Connection.Response {
//    //println(url)
//    var pageDoc: Connection.Response
//    try {
//        pageDoc = Jsoup.connect(url)
//                .header("Accept", "*/*")
//                .header("Accept-Encoding", "gzip, deflate")
//                .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                .header("Content-Type", "application/javascript;charset=UTF-8")
//                .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                .timeout(10000).ignoreContentType(true).execute()
//    } catch (e: Exception) {
//        //e.printStackTrace()
//        //println("===>>>自动重连===${url}")
//        pageDoc = jsoupConnectResponse2(url)
//    } catch (e: UncheckedIOException) {
//        println("===>>>遇到文件流错误===${url}")
//        pageDoc = jsoupConnectResponse2(url)
//    }
//    return pageDoc
//}
//
//
//fun priceBuy(productid: String, price: String,  entryid: String,cookie:String) {
//    try {
//
//        val response = Jsoup.connect("https://used-api.jd.com/auctionRecord/offerPrice")
//                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36")
//                .header("Cookie", cookie)
//                .header("Referer", "https://paipai.jd.com/auction-detail/${productid}?entryid=${entryid}")
//                .header("Origin", "https://paipai.jd.com")
//                .header("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8")
//                .timeout(10 * 1000)
//                .method(Connection.Method.POST)
//                .data("auctionId", productid)
//                .data("price", price)
//                .data("entryid", entryid)
//                .data("trackId", "5f1440991d0b5efc60708739df623b2d")
//                .data("eid", "2FMZCNBMDNAN4PNVTJQ2NLQRKIZNHCA2YL4FKS3D7TMQVPOSVC6MHOE3SGA37TO5ACQI55SOA35ERA7V6C3RCPUPZU")
//                .data("token", "wg3akgw96yfxdxxkh5815644764007041sbs~NmZdTnNcdENTcH59clNaEGFmXkslRGxTUnRxeXBWWwZ9dAAIY0R6UwYlI29+QxZuby1ETjgRMy1BextvIgABQSgYFRQNRD8CFSg3JRhDV25vIlZUIgMKU08dZSUhAgVWKBgVAio6dBkCMTUiIAQxEHcfaxo3BzoCBh1lYRhDC1MhN1Jkc0oKUwUgKz4hPU8eEWZRWT0VMy1BHGsRZgIFWyMxVmRzXApTFzMyKBhDQW5vJ19RPxE/LUF7G28wExhXEWYbZHMWJBgNIi8RZls2bm8oWFk1Mj8cBjIbb2g9T1E+LWsafTp0EBMxG29oPU9AOCpDUTwDClM+bRtvNBMEXC4sRU0NRGwqPm0bbyAEBFwuK2saazp0BRE0IhFmTTEQPShbXQ1EbC1BchtvaD1PXiwhR2RzXApTBSArPiE9T09hGBVcPhQzLUF7G29hU19VPytCSBgCc0NRZHQMdVFdAn10Ah1mImkUDTU1NC0FUEJ9dQUIYVZlFQElKyIjDjEQYRgVUDgKMy1BextvdT1PHhFmUWRzXApTUCMhK3xSXgZ5IARZY1M1QVAlfngmVVtWe3FRXjQCZUYXLC16GENBbm8tRFUNRGwtQScmITcEMRAwZhsaNAIyAgRjfW8mCQxDb2gVWyJEbFMOcTF9KxtUWCEuU0k+DGYJVXd0K3UUG1Y4LEcLIw9vQ1V4IShmTU9Rb34VTjAMPAsZJSgnIAwaXywjVF1mV2dEVXN/fHFQWAd1fQVRYlA5U09jIz4qQ1cQJT5BQCdXZBBBbWUkN0NXEHxmSg==|~1564476405015~1~20190627~eyJkZWhhIjoiOWVkMGVjOTg2MzNkZjEwMmNmMzA3YjY2OTVkYWFmZjkiLCJ2aXdlIjoiMCIsImJhaW4iOnsiaWMiOiIxIiwibGUiOiIxMDAiLCJjdCI6IjAiLCJkdCI6ImkifX0=|1d2c-re,bv;1dl-r6,br;1d2p-ps,b3;1d5-po,b1;1dj-pa,av;1da-p6,at;1d1n-o2,ad;1dk-ns,a7;1dg-ni,a3;1di-ne,a1;1df-n8,9x;1dx-n8,a1;1dg-ne,ab;1di-nq,ar;1dg-o4,b9;1dg-oo,bt;1dm-p6,c9;1du-pi,cn;1d1-pk,ct;1df-pk,cv;1dg-pi,d5;1dg-pg,dd;1dh-pe,dj;1di-pe,dl;1dk-pe,dn;1dc-pe,dr;1di-pe,dv;1df-pc,e1;1dh-pc,eb;1dg-pa,en;1di-pa,f5;1df-pa,fh;1di-pa,fp;1dg-p8,fx;1dh-p8,g1;1dh-p8,g5;1di-p6,g9;1df-p6,gf;1dh-p4,gj;1dh-p2,gr;1dh-p0,gx;1df-p0,h3;1di-p0,h5;1dh-p0,h7;1d5a-p0,h5;1df-oy,h3;1dg-oy,h1;1du-oy,gx;1de-oy,gv;1dh-oy,gt;1di-ow,gt;1df-ow,gr;1dn-ow,gp;1d1c-ow,gn;1do-ow,gl;1d1d-ow,gj;1ddp-ow,gh;2dio;bd1ag-ow,gh;doei:,1,1,0,0,1,1000,-1000,1000,-1000;dmei:,1,1,1,1000,-1000,1000,-1000,1000,-1000;emc:,d:57;emcf:,d:57;ivli:;iivl:;ivcvj:;scvje:;1564476400698,1564476405012,0,0,59,59,0,0,0,0,0;r9i1")
//                .ignoreContentType(true)
//                .execute()
//
//        //parse the document from response
//        //val document = response.parse()
//        println(response.body())
//    } catch (ioe: IOException) {
//        println("Exception: $ioe")
//        priceBuy(productid, price,  entryid,cookie)
//    }
//
//}
//
