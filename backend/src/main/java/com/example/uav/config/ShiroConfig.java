package com.example.uav.config;

import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.apache.shiro.web.session.mgt.DefaultWebSessionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 *                        ShiroConfig —— Shiro 安全框架配置类
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 【这个类是干什么的？】
 *   配置 Apache Shiro 安全框架，用它来保护你的网站。
 *   Shiro 就像是你网站的"保安"，负责：
 *     1. 拦截所有请求 → 判断这个人有没有登录（认证）
 *     2. 判断这个人有没有权限访问某个页面（授权）
 *     3. 管理用户的登录状态（会话/Session）
 *
 * 【为什么要用它？】
 *   如果没有安全框架，任何人都可以直接访问你的网站后台，那太危险了！
 *   → 类比：就像你家的门锁，没有锁的话谁都能进来，有了锁只有有钥匙的人才能进。
 *   Shiro 就是帮你装"门锁"和"保安"的工具。
 *
 *   这里用纯注解方式配置，不需要写任何 XML 文件，代码更清爽。
 *
 * 【怎么用？】
 *   不需要你手动调用！Spring Boot 启动时会自动加载这个配置。
 *   你只需要理解下面的"过滤器链"规则，就知道哪些页面需要登录、哪些不需要。
 *
 * 【一句话总结】
 *   这个类就是网站的"安保系统控制台"，配置了哪些页面需要保护、登录页在哪、会话多久过期。
 * ═══════════════════════════════════════════════════════════════════════════════
 */

// @Configuration → 告诉 Spring："这是一个配置类，启动时请帮我处理"
@Configuration
public class ShiroConfig {

    /**
     * 配置 Shiro 的"过滤器链"——这是整个安保系统的核心规则表！
     *
     * → 类比：就像商场的安保规则牌：
     *   - 一楼大厅（静态资源）→ 任何人都能进
     *   - 办公区域（/uav/**）→ 必须刷卡（登录）才能进
     *   - 未授权的人 → 引导到 403 页面
     *
     * @param securityManager 安全管理器（Shiro 的大脑，下面会创建它）
     * @return ShiroFilterFactoryBean 过滤器工厂（Spring 会用它生成实际的过滤器）
     */
    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager) {
        ShiroFilterFactoryBean factoryBean = new ShiroFilterFactoryBean();

        // → 把"保安队长"（安全管理器）交给过滤器，这样过滤器才知道听谁的
        factoryBean.setSecurityManager(securityManager);

        // → 设置登录页面的 URL：当用户没登录就访问受保护页面时，会被跳转到这个地址
        //   前后端分离模式下，后端不再返回页面，而是返回 401 状态码
        factoryBean.setLoginUrl("/api/unauthorized");

        // → 设置未授权页面的 URL：用户登录了但没有权限时，会跳转到这个地址
        factoryBean.setUnauthorizedUrl("/api/forbidden");

        // 下面开始配置"过滤器链"——定义每个 URL 路径需要什么级别的保护
        // → 使用 LinkedHashMap 是因为它能保证顺序！规则从上往下匹配，先匹配到的先生效
        Map<String, String> filterChainMap = new LinkedHashMap<>();

        // --- 以下路径不需要登录就能访问（anon = anonymous，匿名可访问）---
        filterChainMap.put("/static/**", "anon");   // → 静态资源（图片、字体等），任何人都能看
        filterChainMap.put("/css/**", "anon");       // → CSS 样式文件
        filterChainMap.put("/js/**", "anon");        // → JavaScript 文件
        filterChainMap.put("/favicon.ico", "anon");  // → 网站图标（浏览器标签页上的小图标）
        filterChainMap.put("/druid/**", "anon");     // → Druid 数据库监控页面（开发调试用）

        // --- 前后端分离模式下，登录和退出接口不需要认证 ---
        filterChainMap.put("/api/login", "anon");    // → 登录接口：用户还没登录，当然不能要求登录才能登录！
        filterChainMap.put("/api/logout", "anon");   // → 退出接口：退出也不需要验证身份

        // --- 以下路径需要特殊处理 ---
        filterChainMap.put("/logout", "logout");     // → 退出登录：访问这个地址会自动清除登录状态

        // --- 以下路径必须登录才能访问（authc = authenticated，已认证）---
        filterChainMap.put("/api/**", "authc");      // → API 接口，必须登录
        filterChainMap.put("/**", "authc");          // → 兜底规则：其他所有路径都需要登录

        // → 把规则表交给过滤器工厂
        factoryBean.setFilterChainDefinitionMap(filterChainMap);
        return factoryBean;
    }

    /**
     * 配置"安全管理器"——Shiro 的大脑！
     *
     * → 类比：保安队长。他负责协调所有保安的工作。
     *   - 他手下有一个"身份核实员"（Realm），负责验证用户身份
     *   - 他还管着一个"会话管理员"（SessionManager），负责管理用户登录状态
     *
     * @param realm 自定义的 Realm（就是 UavUserRealm，负责验证用户名密码的那个类）
     * @return SecurityManager 安全管理器
     */
    @Bean
    public DefaultWebSecurityManager securityManager(AuthorizingRealm realm) {
        DefaultWebSecurityManager manager = new DefaultWebSecurityManager();

        // → 把"身份核实员"（Realm）交给保安队长
        manager.setRealm(realm);

        // → 把"会话管理员"也交给保安队长，这样就能管理登录超时等问题
        manager.setSessionManager(sessionManager());

        return manager;
    }

    /**
     * 配置"会话管理器"——管理用户的登录状态（Session）。
     *
     * → 类比：就像你办了一张会员卡，会员卡有有效期。
     *   - 你登录成功 → 办了一张会员卡
     *   - 你在有效期内的每次操作 → 刷会员卡，保安一看就知道你是自己人
     *   - 有效期过了 → 会员卡失效，你需要重新登录（重新办卡）
     *
     * @return DefaultWebSessionManager 会话管理器
     */
    @Bean
    public DefaultWebSessionManager sessionManager() {
        DefaultWebSessionManager sessionManager = new DefaultWebSessionManager();

        // → 设置会话超时时间：30 分钟（单位是毫秒，所以 30 * 60 * 1000 = 1,800,000 毫秒）
        // → 意思是：用户登录后 30 分钟没操作，就自动退出登录
        sessionManager.setGlobalSessionTimeout(30 * 60 * 1000L);

        // → 设置会话失效后自动删除：过期了就清理掉，不占用服务器内存
        sessionManager.setDeleteInvalidSessions(true);

        return sessionManager;
    }
}
