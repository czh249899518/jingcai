
package com.scroll.jingcai.restful.test

import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.WebDriver
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions

fun main1() {

    // 头条首页
    val urls = listOf(
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html",
        "https://club.autohome.com.cn/bbs/thread/7fbdf491d93074a2/110756066-1.html"

    )

    // 设置ChromeDriver路径
    System.setProperty("webdriver.chrome.driver", "D:/chromedriver/chromedriver.exe")
    val options = ChromeOptions()
//    options.addArguments("--no-proxy-server")
//    // options.addArguments("--headless")  // 启用无头模式
//    options.addArguments("--disable-gpu")  // 禁用GPU加速（某些系统可能需要）
//    options.addArguments("--window-size=1920x1080")  // 设置窗口大小
//    options.addArguments("--start-minimized")  // 启动时最小化到任务栏
//    options.addArguments("--disable-blink-features=AutomationControlled")  // 减少自动化工具的控制
//    options.addArguments("--disable-infobars")  // 禁用信息栏

    // 初始化WebDriver实例
    val driver: WebDriver = ChromeDriver(options)
    val mainWindowHandle = driver.windowHandle

    try {
        // 访问页面
        driver.get(urls[0])
        val jsExecutor = driver as JavascriptExecutor
        for (i in 1..2000) {
            urls.forEach { url ->
                // 使用JavaScript来新建标签页并导航到指定网址
                jsExecutor.executeScript("window.open('$url');")
                driver.switchTo().window(driver.windowHandles.last())
                Thread.sleep(2000)
            }

            // 关闭所有新打开的标签页，保留主窗口
            driver.windowHandles.forEach { handle ->
                if (handle != mainWindowHandle) {
                    driver.switchTo().window(handle)
                    driver.close()
                }
            }
            // 切换回主窗口
            driver.switchTo().window(mainWindowHandle)
        }
    } finally {
        // 关闭浏览器
        driver.quit()
    }
}