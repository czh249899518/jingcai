package com.scroll.jingcai.restful.biz

import com.scroll.jingcai.restful.entity.TjResult
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param

interface TjResultService : CrudRepository<TjResult, Long> {



    fun findByMatchCode(matchCode: String): Iterable<TjResult>
    fun findByResultNo(resultNo: String): MutableList<TjResult>
    fun findByMatchCodeAndMatchIdxLikeOrderByResultNo(matchCode: String, matchIdx: String): List<TjResult>

    @Query(" from #{#entityName} t where " +
            "  rqNum = :rqNum" +
            "    AND zztjzbWin > :zztjzbWin" +
            "    AND zztjzbDraw >:zztjzbDraw" +
            "    AND zztjzbLose > :zztjzbLose" +
            "    AND zztjzb40Win > :zztjzb40win" +
            "    AND zztjzb40Draw > :zztjzb40draw" +
            "    AND zztjzb40Lose > :zztjzb40lose" +
            "    AND total40Win > :total40win" +
            "    AND total40Draw > :total40draw" +
            "    AND total40Lose > :total40lose")
    fun queryPipei(@Param("rqNum")rqNum:Int ,
                   @Param("zztjzbWin")zztjzbWin:Double ,
                   @Param("zztjzbDraw")zztjzbDraw:Double ,
                   @Param("zztjzbLose")zztjzbLose:Double ,
                   @Param("zztjzb40win")zztjzb40win:Double ,
                   @Param("zztjzb40draw")zztjzb40draw:Double ,
                   @Param("zztjzb40lose")zztjzb40lose:Double ,
                   @Param("total40win")total40win:Double ,
                   @Param("total40draw")total40draw:Double ,
                   @Param("total40lose")total40lose:Double
    ): List<TjResult>



    @Query(" from #{#entityName} t where " +
            "     jcplWin > :jcplWin" +
            "    AND jcplDraw >:jcplDraw" +
            "    AND jcplLose > :jcplLose order by createDate desc" )
    fun queryPipeiPeilv(
                   @Param("jcplWin")jcplWin:Double ,
                   @Param("jcplDraw")jcplDraw:Double ,
                   @Param("jcplLose")jcplLose:Double
    ): List<TjResult>
}

