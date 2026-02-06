package com.scroll.jingcai.restful.schedule.download

import com.scroll.jingcai.restful.entity.Ouzhi
import org.springframework.stereotype.Service

/**
 * @author : windy
 * @version :1.0
 * @date : 2023/2/27 14:11
 * @mobile : 17756595878
 */



interface Download500Service {

    fun downLoadOuzhiByList():List<Ouzhi>

}





@Service
class Download500ServiceImpl(
):Download500Service{



    override fun downLoadOuzhiByList(): List<Ouzhi> {
       var resultList = ArrayList<Ouzhi>()

        return resultList
    }

}