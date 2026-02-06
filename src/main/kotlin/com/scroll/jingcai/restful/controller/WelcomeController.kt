package com.scroll.jingcai.restful.controller

import com.scroll.jingcai.restful.biz.*
import org.hibernate.SQLQuery
import org.hibernate.transform.Transformers
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.stream.Collectors
import javax.persistence.EntityManager
import kotlin.streams.toList

/**
 * @author : windy
 * @version :1.0
 * @date : 2021/6/16 14:22
 * @mobile : 17756595878
 */
@RestController
@RequestMapping("computer")
class WelcomeController(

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

    /**
     * 统计凯丽值偏向赛果的公司
     */
    @GetMapping(value = ["/tongji"])
    fun computer(): WebResponse {
        //先查询目前已经打出的赛果
        val allResult = matchResultService.findAll()

        //最小的公司
        val minCompanysList = arrayListOf<HashMap<String, Any>>()
        //大于80最小的公司
        val min80CompanysList = arrayListOf<HashMap<String, String>>()

        //循环所有赛果
        allResult.forEach { matchRs ->
            //判断当前比赛结果做为后续查询字段
            var column = "kl_win"
            if (matchRs.descResult == ("主负")) {
                column = "kl_lose"
            } else if (matchRs.descResult == "平") {
                column = "kl_draw"
            }
            val tempMatchCode = matchRs.matchCode

            //查询当前比赛中的凯丽值最小的公司
            val minSql =
                "select $column as minkl ,company from  ouzhi where  $column  / return_rates * 100 = (select min( $column / return_rates * 100 ) from ouzhi where match_code = '$tempMatchCode' and $column > 0.8) and match_code = '$tempMatchCode'  group by company"
            val query = em.createNativeQuery(minSql)
            query.unwrap(SQLQuery::class.java).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP)
            val rs = query.resultList as MutableList<MutableMap<String, String>>
            if (rs.isNotEmpty()) {

                rs.forEach { temprs ->
                    if (temprs["company"] != null) {
                        //过滤查看list中是否存在该公司，不存在则加入
                        val filterCompany = minCompanysList.stream().filter { it["公司名称"] == temprs["company"] }
                            .collect(Collectors.toList())
                        println("比赛：" + tempMatchCode + "====>>>" + temprs["company"] + "=====凯莉值:" + temprs["minkl"].toString())

                        if (filterCompany.size > 0) {
                            filterCompany.forEach {
                                it["最小命中次数"] = (it["最小命中次数"]!!.toString().toInt() + 1).toString()
                            }
                        } else {
                            //初始化一个数字
                            minCompanysList.add(createRs(temprs["company"]!!, "1"))
                        }
                    }
                }
            }
        }

        minCompanysList.sortBy { it["最小命中次数"].toString().toInt() }
        return WebResponse.success(
            mapOf(
                "最小公司列表" to minCompanysList
            )
        )
    }


    fun createRs(companyName: String, minCount: String): HashMap<String, Any> {
        return hashMapOf(
            "公司名称" to companyName,
            "最小命中次数" to minCount.toInt()
        )
    }


    @GetMapping(value = ["/tongjidaan"])
    fun tongjidaan(): WebResponse {
        //先查询目前已经打出的赛果
        val allResult = matchResultService.findAll()
        allResult.forEach { matchRs ->





        }

        return WebResponse.success()
    }


}