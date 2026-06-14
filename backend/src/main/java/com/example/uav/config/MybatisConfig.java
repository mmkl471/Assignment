package com.example.uav.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 *                        MybatisConfig —— MyBatis 配置类
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 【这个类是干什么的？】
 *   告诉 Spring Boot："嘿，去 com.example.uav.mapper 这个包里找所有的 Mapper 接口！"
 *   Mapper 接口就是用来操作数据库的"翻译官"——你写 Java 方法，它帮你翻译成 SQL 语句。
 *
 * 【为什么要用它？】
 *   如果没有这个配置，Spring 就不知道你的 Mapper 接口在哪里，也就没法帮你自动生成实现类。
 *   → 类比：就像你去一个大楼里找人，你得先知道他在哪个楼层（包路径），否则只能瞎找。
 *
 *   另外，把它单独抽成一个配置类（而不是写在主启动类上），是为了在写单元测试时
 *   避免因为扫描 Mapper 而导致缺少数据库依赖的问题。
 *   → 类比：把"需要数据库"的配置和"不需要数据库"的配置分开装，测试的时候就不会被拖累。
 *
 * 【怎么用？】
 *   不需要你手动调用它！Spring Boot 启动时会自动读取这个类并执行配置。
 *   你只需要确保你的 Mapper 接口都放在 com.example.uav.mapper 包下面就行了。
 *
 * 【一句话总结】
 *   这个类就是给 MyBatis 指路的地图，告诉它 Mapper 接口在哪个包里。
 * ═══════════════════════════════════════════════════════════════════════════════
 */

// @Configuration → 告诉 Spring："这是一个配置类，启动时请帮我处理里面的配置"
@Configuration

// @MapperScan("com.example.uav.mapper") → 告诉 MyBatis："去这个包下面扫描所有的 Mapper 接口"
// Mapper 接口就是定义数据库操作方法的地方，比如 addUser()、findUserById() 之类的
@MapperScan("com.example.uav.mapper")
public class MybatisConfig {
    // 这个类里面不需要写任何代码，注解已经把活干完了
    // → 就像你在快递单上填好了地址，快递员就知道往哪送了，不需要你再做别的事
}
