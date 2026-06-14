package com.example.uav;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 【无人机信息管理系统 —— 启动类】
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 这个类是干什么的？
 *   → 它是整个项目的"总开关" / "发动机启动按钮"
 *   → 就像你买了一个新手机，按一下电源键就能开机一样，
 *     运行这个类的 main 方法，整个无人机管理系统就启动起来了
 *
 * 为什么要用它？
 *   → Spring Boot 框架需要一个入口点来启动整个应用程序
 *   → 没有它，你的项目就只是一堆代码文件，无法运行
 *
 * 怎么用？
 *   → 在 IDE（比如 IDEA）里右键点击这个类 → Run
 *   → 或者在命令行执行：mvn spring-boot:run
 *   → 启动成功后，浏览器访问 http://localhost:8080 就能看到系统了
 *
 * ═══════════════════════════════════════════════════════════════════════════════
 */

@SpringBootApplication // → 告诉 Spring Boot："这是一个 Spring Boot 应用，请帮我自动配置一切！"
                        //   就像住酒店时说"帮我安排好一切"，Spring Boot 会自动配置数据库、Web 服务器等
@MapperScan("com.example.uav.mapper") // → 告诉 Spring："去 com.example.uav.mapper 这个包里找所有的 Mapper 接口"
                                        //   Mapper 接口就是"数据库操作员"，负责和数据库打交道
                                        //   这个注解相当于给 Spring 一张地图，让它知道去哪里找这些操作员
public class UavManagementApplication {

    /**
     * main 方法 —— 程序的起点
     * → 就像马拉松的起跑线，所有代码从这里开始执行
     *
     * @param args 命令行参数（一般用不到，但 Java 规定 main 方法必须有这个参数）
     */
    public static void main(String[] args) {
        // → SpringApplication.run() 就是真正启动项目的方法
        //   第一个参数：传入这个类本身，让 Spring Boot 知道从哪里开始扫描组件
        //   第二个参数：命令行参数
        //   启动成功后，控制台会打印一大堆日志，最后告诉你端口号（默认 8080）
        SpringApplication.run(UavManagementApplication.class, args);
    }
}
