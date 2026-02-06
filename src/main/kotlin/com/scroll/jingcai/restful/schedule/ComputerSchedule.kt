package com.scroll.jingcai.restful.schedule

import com.alibaba.fastjson.JSON
import com.scroll.jingcai.restful.biz.*
import com.scroll.jingcai.restful.utils.minus
import com.yfjr.constants.SessionFeilds
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@Component
class ComputerSchedule(val resultService: ResultService,
                       val ouzhiService: OuzhiService,
                       val rangQiuZhiService: RangQiuZhiService,
                       val computerService: ComputerService,
                       private final val redisTemplate: RedisTemplate<String, Any>,
                       val matchListService: MatchListService
) {


    /**
     * 自动分析交叉盘，延迟1秒启动
     */
    //@Scheduled(cron = "0 20,50 * * * ?")//fixedRate = (60 * 1000 * 240).toLong(),initialDelay=1000*60*60
    //60分钟一次
    @Scheduled(fixedRate = (60 * 1000 * 60).toLong(), initialDelay = 1000)
    fun autoComputer() {
        println("======================计算交叉盘========================")
        //存放60天
        val matchIdx = SimpleDateFormat("yyyyMMdd").format(Date())
        val results = computerService.jiaochapan(matchIdx)
        //存入缓存中
        redisTemplate.opsForValue().set(
                "jiaochapan:match:$matchIdx",
                results ,
                60,
                TimeUnit.DAYS
        )
        //修复昨日交叉盘数据
        val zuori_matchIdx = SimpleDateFormat("yyyyMMdd").format(Date().minus(1))
        val zuori_results = computerService.jiaochapan(zuori_matchIdx)
        //存入缓存中
        redisTemplate.opsForValue().set(
                "jiaochapan:match:$zuori_matchIdx",
                zuori_results ,
                60,
                TimeUnit.DAYS
        )
    }


}
