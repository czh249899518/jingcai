package com.scroll.jingcai.restful.controller

//@ApiModel("通用响应模型")
open class WebResponse protected constructor(
        //@ApiModelProperty("响应码，0:成功，9999: 通用错误码, 其他: 见接口说明")
        var code: Int = SUCCESS,
        //@ApiModelProperty("错误信息")
        var message: String? = null,
        //@ApiModelProperty("服务器响应时间(时间戳)")
        var timestamp: Long = System.currentTimeMillis()

) {
    companion object {
        protected const val SUCCESS = 0
        private const val ERROR = 9999

        fun success() = WebResponse(SUCCESS)

        fun <T> success(data: T?, code: Int = SUCCESS) = DataResponse(data, code)

        fun <T> success(list: MutableList<T>?, totalNumber: Long, code: Int = SUCCESS) =
                PagingResponse(list, totalNumber, code)

        fun error(message: String? = null, code: Int = ERROR) = WebResponse(code, message)
    }
}

//@ApiModel("数据响应模型")
class DataResponse<out T>(
        //@ApiModelProperty("响应数据，详见具体接口说明")
        val data: T?,
        code: Int
) : WebResponse(code)

//@ApiModel("分页数据响应")
class PagingResponse<T>(
        //@ApiModelProperty("分页数据，元素字段详见接口说明")
        val list: MutableList<T>?,
        //@ApiModelProperty("总记录数")
        val totalNumber: Long,
        code: Int
) : WebResponse(code)