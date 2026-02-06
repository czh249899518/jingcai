//package com.scroll.jingcai.restful
//
//import com.alibaba.fastjson.JSON
//import com.scroll.jingcai.restful.Application
//import com.scroll.jingcai.restful.biz.*
//import org.junit.Test
//import org.junit.runner.RunWith
//import org.springframework.beans.factory.annotation.Autowired
//import org.springframework.boot.test.context.SpringBootTest
//import org.springframework.data.redis.core.RedisTemplate
//import org.springframework.test.context.ActiveProfiles
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner
//import org.springframework.test.context.junit4.SpringRunner
//import org.springframework.test.context.web.WebAppConfiguration
//import javax.persistence.EntityManager
//
///**
// * @author : windy
// * @version :1.0
// * @date : 2021/7/28 16:26
// * @mobile : 17756595878
// */
//@RunWith(SpringJUnit4ClassRunner::class)
//@SpringBootTest
//@ActiveProfiles("home")
//@WebAppConfiguration
//class TestSevice {
//    @Autowired
//    private lateinit var ouzhiService: OuzhiService
//    @Autowired
//    private  lateinit var  computerService: ComputerService
//    @Autowired
//    private  lateinit var  sfcComputerService: SfcComputerService
//    @Autowired
//    private  lateinit var  resultService: ResultService
//    @Autowired
//    private  lateinit var  sfcOuzhiService: SfcOuzhiService
//    @Autowired
//    private lateinit var lisanResultService: LisanResultService
//    @Autowired
//    private lateinit var matchListService: MatchListService
//    @Autowired
//    private  lateinit var  rangQiuZhiService: RangQiuZhiService
//    @Autowired
//    private  lateinit var  sfcRangQiuZhiService: SfcRangQiuZhiService
//    @Autowired
//    private  lateinit var  marksService: MarksService
//    @Autowired
//    private  lateinit var  companyService: CompanyService
//    @Autowired
//    private  lateinit var  otherService: OtherService
//    @Autowired
//    private  lateinit var  matchResultService: MatchResultService
//    @Autowired
//    private  lateinit var  redisTemplate: RedisTemplate<String, Any>
//    @Autowired
//    private  lateinit var  newComputerService: NewComputerService
//
//    @Test
//    fun test1() {
//       println(JSON.toJSONString(ouzhiService.findAll()))
//    }
//
//}
