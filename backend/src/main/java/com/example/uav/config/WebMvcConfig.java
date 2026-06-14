package com.example.uav.config;

import com.example.uav.interceptor.RequestLoggingInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 *                      WebMvcConfig —— Spring MVC Web 配置类
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 【这个类是干什么的？】
 *   配置 Spring MVC（Spring 的 Web 层框架），主要做两件事：
 *     1. 注册"拦截器"（Interceptor）→ 在每个请求处理前后做一些额外的事情（比如记录日志）
 *     2. 配置"静态资源映射"→ 告诉服务器去哪里找图片、CSS、JS 等静态文件
 *
 * 【为什么要用它？】
 *   - 拦截器：你想要在每次请求时自动记录日志（谁在什么时间访问了哪个页面），
 *     如果没有拦截器，你就得在每个 Controller 方法里手动写日志代码，太麻烦了！
 *     → 类比：就像小区门口的"访客登记系统"，每个人进出都会被自动记录，
 *       不需要每个住户自己拿本子记。
 *
 *   - 静态资源映射：Spring Boot 默认知道去哪里找静态资源，
 *     但有时候你需要自定义路径规则，这时候就需要这个配置。
 *     → 类比：告诉快递员"所有标着 /static/ 的包裹，都去 classpath:/static/ 这个仓库找"。
 *
 * 【怎么用？】
 *   不需要你手动调用！Spring Boot 启动时会自动加载这个配置。
 *   如果你想添加新的拦截器或修改静态资源路径，直接在这个类里改就行。
 *
 * 【一句话总结】
 *   这个类是 Web 层的"总调度室"，负责安排拦截器（自动记录日志）和静态文件的去向。
 * ═══════════════════════════════════════════════════════════════════════════════
 */

// @Configuration → 告诉 Spring："这是一个配置类，启动时请帮我处理"
@Configuration

// implements WebMvcConfigurer → 实现 Spring MVC 的配置接口
// → 这个接口提供了很多方法让你自定义 Web 行为，我们这里用到了其中两个：
//   1. addInterceptors() → 添加拦截器
//   2. addResourceHandlers() → 配置静态资源
public class WebMvcConfig implements WebMvcConfigurer {

    // → 拦截器：负责在每次请求时记录日志
    // → 这个拦截器是在 RequestLoggingInterceptor 类中定义的，Spring 会自动注入进来
    private final RequestLoggingInterceptor requestLoggingInterceptor;

    /**
     * 构造方法 —— 通过"构造器注入"的方式把拦截器传进来。
     *
     * → 为什么用构造器注入而不是 @Autowired 直接写在字段上？
     *   因为构造器注入是 Spring 官方推荐的方式，好处是：
     *   1. 可以把字段声明为 final（不可变），更安全
     *   2. 方便单元测试（可以直接 new 这个类并传入 mock 对象）
     * → 类比：就像你入职时，公司直接把工牌和门禁卡发到你手上（构造器注入），
     *   而不是你先坐在工位上，然后有人跑过来把工牌塞给你（字段注入）。
     *
     * @param requestLoggingInterceptor 请求日志拦截器（Spring 自动从容器中获取）
     */
    @Autowired
    public WebMvcConfig(RequestLoggingInterceptor requestLoggingInterceptor) {
        this.requestLoggingInterceptor = requestLoggingInterceptor;
    }

    /**
     * 注册拦截器 —— 告诉 Spring："在处理每个请求时，先经过这个拦截器"。
     *
     * → 类比：就像在小区每个入口安排了一个保安，每个人进来都要先过他这一关。
     *   但有些人是快递员、送外卖的（静态资源），不需要登记，直接放行。
     *
     * @param registry 拦截器注册表（Spring 提供的，用来管理所有拦截器）
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // → 注册拦截器，并配置规则：
        registry.addInterceptor(requestLoggingInterceptor)
                .addPathPatterns("/**")          // → 拦截所有路径（/** 表示匹配所有 URL）
                .excludePathPatterns(            // → 但排除以下路径（这些不需要拦截）：
                        "/static/**",            //    → 静态资源文件
                        "/css/**",               //    → CSS 样式文件
                        "/js/**",                //    → JavaScript 文件
                        "/images/**",            //    → 图片文件
                        "/favicon.ico",          //    → 网站图标
                        "/druid/**"              //    → Druid 数据库监控页面
                );
        // → 为什么要排除静态资源？
        //   因为静态资源（图片、CSS、JS）每次加载页面都会请求很多次，
        //   如果每个都记录日志，日志文件会爆炸式增长，而且没什么用。
    }

    /**
     * 配置静态资源映射 —— 告诉 Spring："当浏览器请求 /static/xxx 时，去哪里找这个文件"。
     *
     * → 类比：就像在商场里挂指示牌："洗手间在 3 楼"。
     *   浏览器问："我要 /static/logo.png"，Spring 就知道去 classpath:/static/ 下面找。
     *
     * @param registry 静态资源注册表（Spring 提供的，用来管理静态资源路径映射）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // → 当浏览器请求 /static/** 路径时，去 classpath:/static/ 目录下找对应的文件
        // → classpath:/static/ 指的是项目 src/main/resources/static/ 这个文件夹
        // → 比如：浏览器请求 /static/css/style.css → 实际去找 src/main/resources/static/css/style.css
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }

    /**
     * 配置跨域访问 —— 允许前端开发服务器访问后端 API。
     *
     * → 类比：就像你家小区原本只让本小区业主进出，现在你给快递员开了个绿色通道，
     *   让他可以进来送快递。这里我们给前端开发服务器（http://localhost:5173）开了绿色通道。
     *
     * → 为什么要配置跨域？
     *   因为前后端分离后，前端和后端运行在不同的端口上（前端 5173，后端 8080），
     *   浏览器出于安全考虑，默认不允许跨域访问，所以需要手动配置允许。
     *
     * @param registry 跨域注册表（Spring 提供的，用来管理跨域规则）
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // → 允许所有 /api/** 路径的跨域请求
        registry.addMapping("/api/**")
                // → 允许前端开发服务器地址（5173-5175 覆盖常见端口）
                .allowedOrigins("http://localhost:5173", "http://localhost:5174", "http://localhost:5175")
                // → 允许的 HTTP 方法
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // → 允许携带的请求头
                .allowedHeaders("*")
                // → 允许携带 Cookie（因为 Shiro 使用 Session 机制）
                .allowCredentials(true)
                // → 预检请求缓存时间（1 小时）
                .maxAge(3600);
    }
}
