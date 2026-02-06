package com.scroll.jingcai.restful.repository

import com.scroll.jingcai.restful.entity.ApplayShuangsq
import com.scroll.jingcai.restful.entity.BodanPeilv
import com.scroll.jingcai.restful.entity.Ouzhi
import com.scroll.jingcai.restful.entity.Shuangseqiu
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import javax.transaction.Transactional

@Repository
interface BodanPeilvRepository : CrudRepository<BodanPeilv, Long> {
    @Modifying
    @Transactional
    fun deleteAllByMatchCode(code:Int)
}
