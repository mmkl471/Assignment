package com.example.uav.controller;

import com.example.uav.common.PageResult;
import com.example.uav.common.R;
import com.example.uav.domain.dto.UavCreateRequest;
import com.example.uav.domain.dto.UavDTO;
import com.example.uav.domain.dto.UavUpdateRequest;
import com.example.uav.domain.query.UavQuery;
import com.example.uav.service.AiAttributeService;
import com.example.uav.service.UavService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 【无人机信息管理 —— REST API 控制器（Controller）】
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 这个类是干什么的？
 *   → 它是整个系统的"API 网关" / "接口提供者"
 *   → 前端（Vue/React/Angular 等）通过 HTTP 请求调用这里的接口
 *   → 它负责接收请求，然后安排 Service（业务逻辑层）去干活，最后把结果以 JSON 格式返回
 *
 * 为什么要用它？
 *   → 把"接收请求"和"处理业务"分开，代码结构清晰
 *   → 前后端分离架构下，后端只负责提供数据，前端负责渲染页面
 *
 * 怎么用？
 *   → 这个类不需要你手动调用，Spring 会自动管理它
 *   → 前端只需要调用对应的 URL，Spring 就会自动把请求路由到对应的方法
 *   → 比如：GET http://localhost:8080/api/uav/list 就会返回 JSON 格式的无人机列表
 *
 * ═══════════════════════════════════════════════════════════════════════════════
 */

@RestController // → 告诉 Spring："这个类是一个 REST 控制器，所有方法都返回 JSON"
                 //   相当于 @Controller + @ResponseBody 的组合
@CrossOrigin(origins = "http://localhost:5173") // → 允许前端开发服务器跨域访问
@RequiredArgsConstructor // → Lombok 注解，自动生成构造函数
                          //   效果：自动为所有 final 字段生成构造函数，实现依赖注入
                          //   就像自动帮你把需要的"工具"（Service）装配好，不用手写构造函数
public class UavController {

    // → 这两个 Service 就像是控制器的"左膀右臂"
    //   uavService：负责无人机信息的增删改查（核心业务）
    //   aiAttributeService：负责 AI 自动生成无人机属性（智能辅助）
    private final UavService uavService;
    private final AiAttributeService aiAttributeService;

    /**
     * 分页查询无人机列表。
     * → 前端通过 GET 请求调用这个接口，获取 JSON 格式的分页数据
     *
     * @param query 查询条件（URL 参数绑定）
     *              → 比如用户搜索"大疆"，query 里就会带上搜索条件
     *              → Spring 会自动把 URL 里的参数转换成 UavQuery 对象
     * @return 分页数据（包装在 R 对象里，包含状态码、消息、数据）
     */
    @GetMapping("/api/uav/list") // → 当用户用 GET 方式访问 /api/uav/list 时，调用此方法
    public R<PageResult<UavDTO>> apiList(UavQuery query) {
        return R.ok(uavService.listUav(query)); // → R.ok() 表示成功，把数据包在统一格式里返回
    }

    /**
     * 根据 ID 查询无人机详情。
     * → 前端传入一个 id，后端返回这台无人机的详细信息
     *
     * @param id 无人机主键
     * @return 无人机详情（JSON 格式）
     */
    @GetMapping("/api/uav/{id}")
    public R<UavDTO> getById(@PathVariable Long id) {
        return R.ok(uavService.getUavById(id));
    }

    /**
     * 新增无人机。
     * → 前端把表单数据转成 JSON，通过 POST 请求发送到这里
     * → 后端校验数据没问题后，存入数据库
     *
     * @param request 新增请求（JSON 格式）
     *                → @RequestBody 告诉 Spring：把请求体里的 JSON 自动转成 UavCreateRequest 对象
     *                → @Valid 告诉 Spring：按照 UavCreateRequest 类里的校验规则检查数据
     * @return 操作结果（成功或失败的提示信息）
     */
    @PostMapping("/api/uav")
    public R<Void> create(@Valid @RequestBody UavCreateRequest request) {
        uavService.createUav(request); // → 调用 Service 完成新增
        return R.ok("新增成功", null); // → 返回成功消息
    }

    /**
     * 修改无人机。
     * → 前端把修改后的数据转成 JSON，通过 PUT 请求发送到这里
     *
     * @param id      无人机主键 → 从 URL 路径中提取
     * @param request 修改请求（JSON 格式）
     * @return 操作结果
     */
    @PutMapping("/api/uav/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UavUpdateRequest request) {
        request.setId(id); // → 把 URL 里的 id 设置到请求对象里，确保修改的是正确的记录
        uavService.updateUav(request);
        return R.ok("修改成功", null);
    }

    /**
     * 逻辑删除无人机。
     * → 注意：这里是"逻辑删除"，不是真的从数据库里删掉记录
     * → 只是给记录打个"已删除"的标记，数据还在数据库里，方便以后恢复
     *
     * @param id 无人机主键
     * @return 操作结果
     */
    @DeleteMapping("/api/uav/{id}")
    public R<Void> delete(@PathVariable Long id) {
        uavService.deleteUav(id);
        return R.ok("删除成功", null);
    }

    /**
     * AI 自动生成无人机属性。
     * → 用户输入一个型号描述（比如"工业级四旋翼"），AI 会自动生成合理的属性参数
     * → 生成的数据只是"草稿"，用户确认后才会真正保存
     *
     * @param model 型号描述（URL 参数）→ 比如 ?model=工业级四旋翼
     * @return 生成的属性 DTO（JSON 格式）
     */
    @GetMapping("/api/uav/ai-generate")
    public R<UavDTO> aiGenerate(@RequestParam String model) {
        UavDTO dto = aiAttributeService.generateAttributes(model); // → 调用 AI 服务生成属性
        return R.ok(dto);
    }

    /**
     * 登录接口。
     * → 前端把用户名和密码通过 POST 请求发送到这里
     * → 使用 Apache Shiro 框架进行身份认证
     * → 返回 JSON 格式的登录结果，前端根据结果决定是否跳转页面
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录结果（JSON 格式，包含 token 或错误信息）
     */
    @PostMapping("/api/login")
    public R<Map<String, Object>> login(String username, String password) {
        try {
            // → SecurityUtils.getSubject() 获取当前用户（就像拿到当前登录者的"身份卡"）
            // → .login() 尝试用用户名和密码登录
            // → UsernamePasswordToken 是 Shiro 的"登录凭证"，相当于你的"门禁卡"
            org.apache.shiro.SecurityUtils.getSubject()
                    .login(new org.apache.shiro.authc.UsernamePasswordToken(username, password));

            // → 登录成功，返回用户信息给前端
            Map<String, Object> result = new HashMap<>();
            result.put("username", username);
            result.put("message", "登录成功");
            return R.ok("登录成功", result);
        } catch (org.apache.shiro.authc.AuthenticationException e) {
            // → 登录失败（用户名或密码错误），返回错误信息
            return R.fail("用户名或密码错误");
        }
    }

    /**
     * 登出接口。
     * → 前端调用此接口，清除当前用户的登录状态
     *
     * @return 登出结果
     */
    @PostMapping("/api/logout")
    public R<Void> logout() {
        org.apache.shiro.SecurityUtils.getSubject().logout();
        return R.ok("登出成功", null);
    }
}
