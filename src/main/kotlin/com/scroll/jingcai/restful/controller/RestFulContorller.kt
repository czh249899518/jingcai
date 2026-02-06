package com.scroll.jingcai.restful.controller

import com.google.gson.Gson
import com.scroll.jingcai.restful.biz.ResultService
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping(value = ["/rest"])
@ResponseBody
class RestFulContorller(val resultService: ResultService) {

    @GetMapping(value = ["/"])
    fun index(): String {
        return "index"
    }

    @GetMapping(value=["/getAll"])
    fun listAll(model: Model): String {
        val results = resultService.findAll()
        model.addAttribute("results", results)
        return Gson().toJson(results)
    }
}