package com.scroll.jingcai.restful.controller

import com.scroll.jingcai.restful.biz.*
import org.aspectj.weaver.Iterators.array
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import javax.persistence.EntityManager

/**
 * 全新足球接口
 * @author : windy
 * @version :1.0
 * @date : 2021/7/8 16:56
 * @mobile : 17756595878
 */
@RestController
@RequestMapping("/newzq")
class NewZqController(
        private final val ouzhiService: OuzhiService,
        private final val computerService: ComputerService,
        private final val sfcComputerService: SfcComputerService,
        private final val resultService: ResultService,
        private final val sfcOuzhiService: SfcOuzhiService,
        private var lisanResultService: LisanResultService,
        private var matchListService: MatchListService,
        private final val rangQiuZhiService: RangQiuZhiService,
        private final val sfcRangQiuZhiService: SfcRangQiuZhiService,
        private final val marksService: MarksService,
        private final val companyService: CompanyService,
        private final val otherService: OtherService,
        private final val matchResultService: MatchResultService,
        private final val newComputerService: NewComputerService,
        private final val em: EntityManager
) {

    @GetMapping(value = ["/queryResultByCode"])
    fun queryResultByCode(matchCode: String): WebResponse {
        val results = newComputerService.getResult(matchCode)
        //获取结果。进行封装表头
        val headers = arrayListOf<Map<String,String>>()
        val resultlist = arrayListOf<HashMap<String,String>>()

        headers[0] = mapOf("fieldvalue" to "#","fieldkey" to "columnkey")
        results.forEachIndexed { index, element ->
            headers[index+1] = mapOf("fieldvalue" to element.resultNo,"fieldkey" to "field_"+index)
        }

        val klzyujing = hashMapOf<String, String>()
        klzyujing.put("columnkey","【凯利值预警提醒】超过100.0的凯利统计")
        results.forEachIndexed { index, element ->
            var columnrs = ""
            klzyujing.put("field_"+index,columnrs)
        }
        resultlist.add(klzyujing)

        val rsmap = mapOf(
                "headers" to headers,
                "result" to resultlist
        )
        return WebResponse.success(rsmap)
    }


    fun zhuanhua(win:String,draw:String,lose:String):Map<String,String>{
        return mapOf()
    }
}