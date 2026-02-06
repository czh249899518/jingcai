//package com.scroll.jingcai.restful.controller
//
//import com.alibaba.fastjson.JSON
//import com.alibaba.fastjson.JSONObject
//import com.scroll.jingcai.restful.schedule.DownloadUtils
//import org.jsoup.Connection
//import org.jsoup.Jsoup
//import org.jsoup.UncheckedIOException
//import java.net.URLEncoder
//import java.text.SimpleDateFormat
//import java.util.*
//
//object JdListContorller {
//
//    private val static_token = "nwma5m6qogeqh02w4x21588931330038wzjr~NmZeSyVEbFNSdH91fVhaAH59Ag9oRHpTBiUjb35DFm5vLUROOBEzLUF7G28iAAFBKBgVFA1EPwIVKDclGENXbm8iVlQiAwpTTx1lKSsTCG5vfmsabAgjHQ8dZWEYQwtub35rGjADNEdQeXN7d1JZVnoiUghiXm8QVXh3fiBTXFYrIlYBJV86Az9jaxFmCB5fEWYNZHMSJAQGHWVhGEMFQTkYFQINRCYQCjEmJGoMQ1gpalRXPDp0XT9jNyMYQ1dub2tHSDUEMl4TICAoN04JWz8hVEwTEy9eByQzLC0NQm5vaGsaIRIKU1kdZSUwFR1BdxgVFA1EJhg/Y30RZlBdHnx8Gw99VnpBT3dzEWYcTx5vIVNcIgF0S0E7cX59Q0EQLjcVAnMVYQBTdDE9LARaXjd2BF4nEzwaCypxJi4OH1E+dUFXaQciAg1ja28nQ1cQfHQAUCgENxcIeCAjPAkFBD13QwlkXm5IUHB0fnRRXgooKFpKc0p0FRAvZXdmVl5FfHRGVylEelMKMmV3ZlBPHm8uXltzXHRIWnh+bzk=|~1588997239606~1~20200318~eyJ2aXdlIjoiMCIsImJhaW4iOnt9fQ==~1~-429~eplf|doei:,1,0,0,0,0,1000,-1000,1000,-1000;dmei:,1,0,0,1000,-1000,1000,-1000,1000,-1000;emc:;emmm:;emcf:;ivli:;iivl:;ivcvj:;scvje:;ewhi:;1588997239576,1588997239605,0,0,0,0,0,0,0,0,0;88ye"
//
//    fun hsitory(productid: String) {
//        val map = mutableMapOf<String, Any>()
//        map.put("auctionId","${productid}")
//        map.put("auctionProductType","1000009")
//        map.put("p",2)
//        map.put("mpSource",1)
//        //map.put("groupId","1000009")
//        //手机通讯
//        //map.put("groupId","1000006")
//        map.put("client","H5")
//        //map.put("token","nwma5m6qogeqh02w4x21588931330038wzjr~NmZeSyVEbFNSdH91fVhbC3x9BQFnRHpTBiUjb35DFm5vLUROOBEzLUF7G28iAAFBKBgVFA1EPwIVKDclGENXbm8iVlQiAwpTTx1lKSsTCG5vfmsaKAkjE1AdZWEYQwtub35rGjADNEdQeXN7d1JZVnoiUghiXm8QVXh3fiBTXFYrIlYBJV86Az9jaxFmCB5fEWYNZHMSJAQGHWVhGEMFQTkYFQINRCYQCjEmJGoMQ1gpalRXPDp0XT9jNyMYQ1dub2tHSDUEMl4TICAoN04JWz8hVEwTEy9eByQzLC0NQm5vaGsaIRIKU1kdZSUwFR1BdxgVFA1EJhg/Y30RZlBdHnx8Gw99VnpBT3dzEWYcTx5vIVNcIgF0S0E1cX59Q0EQLjcVAnMeZAERLi05LFMEWzc3Vk4yVTQBUzsrPT0QBEs/dlRROgQyAhpja28nQ1cQfHQAUCgENxcIeCAjPAkFBD13QwlkXm5IUHB0fnRRXgooKFpKc0p0FRAvZXdmC1tFOHRGVylEelMKMmV3ZlBPHm8uXltzXHRIWnh+bzk=|~1588996919325~1~20200318~eyJ2aXdlIjoiMCIsImJhaW4iOnt9fQ==~1~-482~5plk|doei:,1,0,0,0,0,1000,-1000,1000,-1000;dmei:,1,0,0,1000,-1000,1000,-1000,1000,-1000;emc:;emmm:;emcf:;ivli:;iivl:;ivcvj:;scvje:;ewhi:;1588996919290,1588996919324,0,0,0,0,0,0,0,0,0;88yj")
//        map.put("token",static_token)
//        map.put("ts",Date().time)
//        val body = JSON.toJSONString(map)
//
//        val historyUrl = "https://api.m.jd.com/client.action?functionId=paipai.auction.detail&appid=paipai_h5&body=${URLEncoder.encode(body, "UTF-8")}"
//        val historyDoc = jsoupList(historyUrl)
//        val historyRs = historyDoc.body()
//
//        println(historyRs)
//        val historyJsonObj = JSONObject.parseObject(historyRs)
//
//        println(historyJsonObj)
//        val hisRecords = historyJsonObj.getJSONObject("result").getJSONObject("data").getJSONArray("historyRecord")
//
//        hisRecords?.forEach {
//            val record = JSONObject.parseObject(it.toString())
//            println("历史成交金额：${record["offerPrice"]}====${SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date(record["endTime"].toString().toLong()))}======获拍人：${record["userNickname"]}")
//        }
//
//    }
//
//    fun jsoupList(url: String): Connection.Response {
//        //println(url)
//        var pageDoc: Connection.Response
//        try {
//            pageDoc = Jsoup.connect(url)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Referer", "https://paipai.m.jd.com/m/dblists.html?shareFrom=paipaiApp&showhead=")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/74.0.3729.169 Safari/537.36")
//                    .header("cookie", "shshshfpa=9c065e3e-8232-d78b-2398-769959281794-1574576437; shshshfpb=tpaNvPUpvKwX%20fU1GWKYD2w%3D%3D; unick=%E6%82%B2%E5%89%A7%E7%9A%84%E5%93%A5; _tp=OTcQluswQhaiiN0SH%2B2bmA%3D%3D; _pst=czh8487888; __jdu=736847947; user-key=8ca57111-4033-4f23-a732-6fbfae1bcab4; unpl=V2_ZzNtbUJXF0YnWhYHek4IV2ILQl4RUUtGcg5GB39ODgZvBRZVclRCFnQUR1FnGl0UZwMZXkBcQRRFCEdkeBBVAWMDE1VGZxBFLV0CFSNGF1wjU00zQwBBQHcJFF0uSgwDYgcaDhFTQEJ2XBVQL0oMDDdRFAhyZ0AVRQhHZH0bWwxiBRpYRGdzEkU4dlN9EVwMbzMTbUNnAUEpCkJcchFUSGEBFVRHUUsQczhHZHg%3d; mt_xid=V2_52007VwUQVVRdVFIaTykJDWEEFVFeCk5aFh5MQABjVhpOVApSXwNLSlkGNQEQBVQNVVkvShhfBHsCF05eUUNaH0IbWQ5mBiJSbVhiWhdMEV0BZgsTW21aVlsd; cn=1; shshshfp=81cd0ba8f19c192a869644e528621a56; TrackID=1Go3bwnqOGUBdDOiZtDxeuS7XcwMhzF5C78MY-ZwnSzQ8-GopONdkYa24_X0GBsWHx7VhZDW4m52rAZGo4gzWzzWNQj1_KDo0UAkla6xbF0M; pinId=C5rczkrRvq2YvE07b-B1Pw; pin=czh8487888; 3AB9D23F7A4B3C9B=B2CWOF6OPBNHO3FBZW2BCBQ4OKW4E447JJSDJY6OTTO3QLGJKH7UUKCKQCYB3D24J2L3RLXZPUE2BY62F4ARXQWN44; __jda=148612534.736847947.1574576435.1588931213.1588931224.119; __jdv=148612534|baidu|-|organic|not set|1588931224362; __jdc=148612534; __tak=aa958e7176a1856245c50840da4224dbcf6b7db0955dfc219ea3ec6d3b9398bf8b1f7cf465ee4f77371551aa8b413958c3176ed8bad07c75d29da095ebf374ee067a24e4b55ac86e9d504505a2465596; mba_muid=736847947; mba_sid=15889313213514103711606007874.6; __jdb=148612534.9.736847947|119.1588931224")
//                    .timeout(10000).ignoreContentType(true).execute()
//        } catch (e: Exception) {
//            //e.printStackTrace()
//            //println("===>>>自动重连===${url}")
//            pageDoc = DownloadUtils.jsoupConnectResponse(url)
//        } catch (e: UncheckedIOException) {
//            println("===>>>遇到文件流错误===${url}")
//            pageDoc = DownloadUtils.jsoupConnectResponse(url)
//        }
//        return pageDoc
//    }
//
//    fun jsoupConnectResponse2(url: String): Connection.Response {
//        //println(url)
//        var pageDoc: Connection.Response
//        try {
//            pageDoc = Jsoup.connect(url)
//                    .header("Accept", "*/*")
//                    .header("Accept-Encoding", "gzip, deflate")
//                    .header("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3")
//                    .header("Content-Type", "application/javascript;charset=UTF-8")
//                    .header("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:48.0) Gecko/20100101 Firefox/48.0")
//                    .timeout(10000).ignoreContentType(true).execute()
//        } catch (e: Exception) {
//            //e.printStackTrace()
//            //println("===>>>自动重连===${url}")
//            pageDoc = DownloadUtils.jsoupConnectResponse(url)
//        } catch (e: UncheckedIOException) {
//            println("===>>>遇到文件流错误===${url}")
//            pageDoc = DownloadUtils.jsoupConnectResponse(url)
//        }
//        return pageDoc
//    }
//
//
//}
//
//fun main(args: Array<String>) {
//    //搜索关键字
//    val keyword = "小米"
//
//    for (i in 1..30) {
//        val map = mutableMapOf<String, String>()
//        map.put("pageNo","${i}")
//        map.put("pageSize","50")
//        map.put("brandList","")
//        map.put("qualityList","")
//        map.put("status","-1")
//        //电子数码
//        //map.put("groupId","1000009")
//        //手机通讯
//        //map.put("groupId","1000006")
//        map.put("client","H5")
//
//        val body = JSON.toJSONString(map)//"{\"pageNo\":${i},\"pageSize\":50,\"brandList\":\"\",\"qualityList\":\"\",\"status\":-1,\"groupId\":1000005,\"topAuctionId\":null,\"client\":\"H5\"}"
//        val listUrl = "https://api.m.jd.com/client.action?functionId=paipai.auction.list&body=${URLEncoder.encode(body, "UTF-8")}&appid=paipai_h5"
//        val listDoc = JdListContorller.jsoupList(listUrl)
//        val listRs = listDoc.body()
//        val listJsonObj = JSONObject.parseObject(listRs)
//        val allGoods = listJsonObj.getJSONObject("result").getJSONObject("data").getJSONArray("auctionInfos")
//        allGoods.forEach {
//            val record = JSONObject.parseObject(it.toString())
//            val productName = record["productName"].toString()
//            if (keyword.length > 0) {
//                if (productName.indexOf(keyword) >= 0) {
//                    println("当前商品为【${record["id"]}】：【${record["productName"]}】【${record["quality"]}】===结束时间：${SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date(record["endTime"].toString().toLong()))}")
//                    println("【新品价格：${record["cappedPrice"]}==当前价格：${record["currentPrice"]}===最高可拍价格：${record["maxPrice"]}】")
//                    JdListContorller.hsitory(record["id"].toString())
//                    println("=================================================================================================")
//                }
//            } else {
//                println("当前商品为【${record["id"]}】：【${record["productName"]}】【${record["quality"]}】===结束时间：${SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date(record["endTime"].toString().toLong()))}")
//                println("【新品价格：${record["cappedPrice"]}==当前价格：${record["currentPrice"]}===最高可拍价格：${record["maxPrice"]}】")
//                JdListContorller.hsitory(record["id"].toString())
//                println("=================================================================================================")
//            }
//        }
//    }
//
//
//}