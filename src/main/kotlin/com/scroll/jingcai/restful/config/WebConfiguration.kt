package com.scroll.jingcai.restful.config

import com.scroll.jingcai.restful.authority.AuthorityInterceptor
import com.scroll.jingcai.restful.utils.JingcaiConstant
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter

@Configuration
class WebAppConfig : WebMvcConfigurerAdapter() {
    /**
     * 设置拦截器
     */
    override fun addInterceptors(registry: InterceptorRegistry) {
        println("====================添加拦截器=======================")
        registry!!.addInterceptor(AuthorityInterceptor()).addPathPatterns("/**")
        super.addInterceptors(registry)

        //添加黑名单，启动添加黑名单
        JingcaiConstant.blacklist.add("Unibet (优胜客)")
        JingcaiConstant.blacklist.add("BetClic.it")
        JingcaiConstant.blacklist.add("BetClic")
        JingcaiConstant.blacklist.add("BetClick.fr")
        JingcaiConstant.blacklist.add("Bwin.es")
        JingcaiConstant.blacklist.add("Sportium")
        JingcaiConstant.blacklist.add("Sprotstab")
        JingcaiConstant.blacklist.add("威廉希尔.it")
        JingcaiConstant.blacklist.add("Betsson Sportsbook")
        JingcaiConstant.blacklist.add("Dansk Tipstjeneste")
        JingcaiConstant.blacklist.add("Stoiximan.gr")
        JingcaiConstant.blacklist.add("Tipsport.sk")
        JingcaiConstant.blacklist.add("金宝博")
        JingcaiConstant.blacklist.add("Intralot.it")
        JingcaiConstant.blacklist.add("Leon.ru")
        JingcaiConstant.blacklist.add("Betflag.it")
        JingcaiConstant.blacklist.add("Bovada.lv")
        JingcaiConstant.blacklist.add("BoDog (博狗)")
        JingcaiConstant.blacklist.add("iFortuna.cz")
        JingcaiConstant.blacklist.add("iFortuna.eu")
        JingcaiConstant.blacklist.add("Winamax.fr")
        JingcaiConstant.blacklist.add("Betfair Exchange")
        JingcaiConstant.blacklist.add("Polla")
        JingcaiConstant.blacklist.add("PMU")
        JingcaiConstant.blacklist.add("Unibet.fr")
        JingcaiConstant.blacklist.add("Osterreichische Lotterien")
        println("====================黑名单添加成功：共计${JingcaiConstant.blacklist.size}=======================")

    }
}