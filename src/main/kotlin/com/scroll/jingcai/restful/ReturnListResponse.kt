package com.scroll.jingcai.restful

//@ApiModel("通用响应模型")
open class ReturnListResponse (
        //@ApiModelProperty("响应码，0:成功，9999: 通用错误码, 其他: 见接口说明")
        var status: String = "0",
        //@ApiModelProperty("错误信息")
        var message: String? = null,
        //@ApiModelProperty("服务器响应时间(时间戳)")
        var data: List<Map<String,String>>?=null

)