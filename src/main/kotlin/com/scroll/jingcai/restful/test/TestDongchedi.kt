//package com.scroll.jingcai.restful.test
//
//import com.scroll.jingcai.restful.schedule.DownloadUtils
//import java.text.SimpleDateFormat
//import java.util.*
//
///**
// * 下载赛果
// */
//class TestDongchedi() {
//
//    private val dateFormat = SimpleDateFormat("HH:mm:ss")
//
//
//}
//
//fun main(args: Array<String>) {
//
//    repeat(100) {
//        Thread.sleep(1000) // 暂停1秒
//        var cookie =
//            "tt_webid=7353638302060955170; ttcid=eca47b29bb0f4d67bf050bccad068f0939; csrftoken=68fd9582386042662ad63a113e508526; _ga=GA1.1.1239504084.1712152354; n_mh=4MmEyHqHds4TFRH5BC0vmtOd-2WETnvV4XEnUPyh5xw; store-region=cn-ah; store-region-src=uid; _tea_utm_cache_1300={%22utm_source%22:%22copy_link%22%2C%22utm_medium%22:%22toutiao_android%22%2C%22utm_campaign%22:%22client_share%22}; s_v_web_id=verify_lwyvp8k9_UURAyp0Z_1RaH_4PlJ_A9ka_ZmNtqjTaQwKo; passport_csrf_token=6800fd93b2371bd44c3252c2f0f0b10b; passport_csrf_token_default=6800fd93b2371bd44c3252c2f0f0b10b; sso_uid_tt=7b0d32955ed95e90ad038364543a8564; toutiao_sso_user=1d80a5992bcdb9d6165532e7041ea23f; sid_ucp_sso_v1=1.0.0-KGM5YTJlZThhOTAyNzM5YWZhNWZiZDg3MDlhNDBlMjU3YTJjYWM3N2YKHwjzurCU7MyaARCOz_ayBhjPCSAMMIzRsKsGOAZA9AcaAmhsIiAxZDgwYTU5OTJiY2RiOWQ2MTY1NTMyZTcwNDFlYTIzZg; local_city_cache=%E5%90%88%E8%82%A5; sso_auth_status_ss=825d18fc1e8c0f7ccaffc2eedebafb02; sso_uid_tt_ss=4c84dbf1e926538cf1b09ac6f3d580d7; toutiao_sso_user_ss=03b24e7cee2a91f1d6592cf809860f91; ssid_ucp_sso_v1=1.0.0-KGFjNWIyMTc0MDkwZWUxNGE3OTAwNDhlYTY3N2JjOWUxMTZkMDhjOGUKHwiQl4Dxw43kAhC0m_izBhivDiAMML77kIYGOAJA8QcaAmhsIiAwM2IyNGU3Y2VlMmE5MWYxZDY1OTJjZjgwOTg2MGY5MQ; passport_auth_status=5c20cd31609295b6404ebe85ee130b53%2C2dfb69e41a8db35a735c7202d3e698ca; passport_auth_status_ss=5c20cd31609295b6404ebe85ee130b53%2C2dfb69e41a8db35a735c7202d3e698ca; uid_tt=57e202d6a94e8511423691389b74de1b; uid_tt_ss=57e202d6a94e8511423691389b74de1b; sid_tt=5d2674fafe625bad2e450fd54a578459; sessionid=5d2674fafe625bad2e450fd54a578459; sessionid_ss=5d2674fafe625bad2e450fd54a578459; _tea_utm_cache_24={%22utm_source%22:%22weixin%22%2C%22utm_medium%22:%22toutiao_ios%22%2C%22utm_campaign%22:%22client_share%22}; _tea_utm_cache_2018={%22utm_source%22:%22weixin%22%2C%22utm_medium%22:%22toutiao_ios%22%2C%22utm_campaign%22:%22client_share%22}; _ga_QEHZPBE5HH=deleted; _ga_QEHZPBE5HH=deleted; gfkadpd=24,6457; sid_guard=5d2674fafe625bad2e450fd54a578459%7C1719894392%7C5184000%7CSat%2C+31-Aug-2024+04%3A26%3A32+GMT; sid_ucp_v1=1.0.0-KDQ3MmIzMTNkYjZmYTlhMTNiNjhmYjU1ZjRmN2UyZDFjNTgxYjZjZDQKGAiQl4Dxw43kAhD4go60BhgYIAw4AkDxBxoCbHEiIDVkMjY3NGZhZmU2MjViYWQyZTQ1MGZkNTRhNTc4NDU5; ssid_ucp_v1=1.0.0-KDQ3MmIzMTNkYjZmYTlhMTNiNjhmYjU1ZjRmN2UyZDFjNTgxYjZjZDQKGAiQl4Dxw43kAhD4go60BhgYIAw4AkDxBxoCbHEiIDVkMjY3NGZhZmU2MjViYWQyZTQ1MGZkNTRhNTc4NDU5; msToken=G9wSysm6HB7aJKQrGsjj5EW3G25X5zW9ffqbxKBvhXpNPWSZS9ORLkf5eQYP__oVRU3rkwra8wDjrdqFiJ6FTmBK-YbTWIJJ7wqGsNLX; odin_tt=81b747e6b98831eb979cf32d67bda622a571f671c933d5fa3255e6d137abfdfc0aedf8881bd3171fe559ba48bfed463c; csrf_session_id=8876afa3b88d288ad96caf74853e904f; _ga_QEHZPBE5HH=GS1.1.1719894394.68.1.1719895579.0.0.0; tt_anti_token=8YWR4OHp4YVx1MyJ-a575093224d055beead65effa71b816436c396b911c16abd76ab6c41f19ba0b5; ttwid=1%7CRNWvL7COO_49-aUr1n71TpGYNjdUP15m9vYryRFZjTI%7C1719895578%7Cfd58b21909729cf36f33a20756be7527d9fee9c52c0363e49a9625f87554e3ef; tt_scid=rlWn0oW0A1e9rld6rRLdYDaTLUP6XJcbL5H5GqUn2G3z57WCh310q.WOwl6xyuh720f3"
//
//        var contentid = "1803366078666752"
//        val currentTimeMillis = System.currentTimeMillis()
//
//        //var downloadurl = "https://www.toutiao.com/w/$contentid/?log_from="
//        var downloadurl = "https://www.toutiao.com/c/user/token/MS4wLjABAAAA8P2qHkuvt5QUtF0ebsnYMrbWXyBKcu1A9fNOvJBQwViUbODHwyiuLDdfNEDG5p7s/?source=profile"
//        //downloadurl += generateRandomHexString() + "_" + currentTimeMillis
//
//        println(downloadurl)
//        val doc = DownloadUtils.dcdjsoupConnect(downloadurl, cookie)
//        println(doc.text())
//    }
//}
//
//fun generateRandomHexString(length: Int = 16): String {
//    // UUID是一个128位的数字，通常用16进制表示，其中包含了足够的随机性。
//    // 我们可以从中截取一部分来满足16位的需求。
//    val uuid = UUID.randomUUID()
//    val hexString = uuid.toString().replace("-", "") // 移除UUID中的"-"符号
//    return hexString.substring(0, length) // 取前16位作为结果
//}
