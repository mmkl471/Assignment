package com.example.uav.config;

import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.springframework.stereotype.Component;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 *                      UavUserRealm —— 用户身份验证与授权类
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 【这个类是干什么的？】
 *   这是 Shiro 安全框架的"身份核实员"（Realm），负责两件事：
 *     1. 认证（Authentication）→ 验证"你是谁"（用户名和密码对不对）
 *     2. 授权（Authorization）→ 验证"你能干什么"（你有什么角色和权限）
 *
 * 【为什么要用它？】
 *   Shiro 框架本身不知道你的用户数据存在哪里（数据库？文件？还是写死的？），
 *   所以你需要写一个 Realm 来告诉它："去这里查用户信息，用这种方式验证"。
 *   → 类比：Shiro 是保安队长，但他不认识每个人。Realm 就是人事部的花名册，
 *     保安队长拿着花名册来核实来访者的身份。
 *
 *   注意：当前版本使用的是"写死的"演示账号（admin/admin123），
 *   真正上线时应该改成从数据库查询用户信息！
 *
 * 【怎么用？】
 *   不需要你手动调用！Shiro 在用户登录时会自动调用这个类的方法。
 *   流程是这样的：
 *     用户提交用户名密码 → Shiro 拦截 → 调用 doGetAuthenticationInfo() 验证
 *     用户访问某个页面 → Shiro 拦截 → 调用 doGetAuthorizationInfo() 检查权限
 *
 * 【一句话总结】
 *   这个类就是"人事部花名册"，告诉保安（Shiro）谁有资格进来、谁有什么权限。
 * ═══════════════════════════════════════════════════════════════════════════════
 */

// @Component → 告诉 Spring："这是一个组件，请帮我创建并管理它的实例"
// → 这样 ShiroConfig 就能自动拿到这个类的实例来使用了
@Component

// extends AuthorizingRealm → 继承 Shiro 提供的"授权领域"基类
// → 这个基类已经帮你搭好了框架，你只需要填入自己的验证逻辑就行
public class UavUserRealm extends AuthorizingRealm {

    // ═══════════════════════════════════════════════════════════════════════════
    //  演示用的固定账号（仅供学习测试用！）
    //  ⚠️ 生产环境一定要替换成从数据库查询用户信息！
    // ═══════════════════════════════════════════════════════════════════════════

    /** 演示用的用户名 */
    private static final String DEMO_USERNAME = "admin";

    /** 演示用的密码 */
    private static final String DEMO_PASSWORD = "admin123";

    /**
     * 授权方法 —— 回答"这个用户能干什么？"
     *
     * 当用户登录成功后，访问某个需要权限的页面时，Shiro 会自动调用这个方法。
     * → 类比：用户刷门禁卡进大楼后，到了某个房间门口，保安要查一下
     *   "这张卡有没有权限开这个房间的门？"
     *
     * @param principals 身份信息集合（里面包含当前登录用户的信息，比如用户名）
     * @return 授权信息（包含用户的角色和权限列表）
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        // → 创建一个"权限信息"对象，用来装这个用户的角色和权限
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();

        // → 给这个用户分配角色："admin"（管理员）
        // → 类比：给这个人发了一个"管理员"的胸牌
        info.addRole("admin");

        // → 给这个用户分配权限："uav:*"（对无人机模块的所有操作权限）
        // → * 是通配符，表示"所有"。比如 uav:add、uav:delete、uav:update 都包含在内
        // → 类比：给这个管理员发了万能钥匙，无人机相关的所有房间都能开
        info.addStringPermission("uav:*");

        return info;
    }

    /**
     * 认证方法 —— 回答"这个人是谁？密码对不对？"
     *
     * 当用户在登录页面输入用户名和密码点击"登录"时，Shiro 会自动调用这个方法。
     * → 类比：有人来到大楼门口说要进去，保安要核对他的身份证（用户名）
     *   和密码（口令），确认无误后才放行。
     *
     * @param token 登录凭证（里面包含了用户在登录页面输入的用户名和密码）
     * @return 认证信息（如果验证通过，返回包含用户身份信息的对象）
     * @throws AuthenticationException 如果用户名不存在或密码错误，会抛出异常
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        // → 把传入的 token 转换成"用户名密码令牌"，这样才能取出用户名和密码
        // → 类比：把来访者的"访客登记表"拿出来，方便查看上面的信息
        UsernamePasswordToken upToken = (UsernamePasswordToken) token;

        // → 获取用户输入的用户名
        String username = upToken.getUsername();

        // → 检查用户名是否存在（和写死的演示账号对比）
        if (!DEMO_USERNAME.equals(username)) {
            // → 用户名不存在，抛出"未知账号"异常
            // → Shiro 会捕获这个异常，然后在前端显示"用户不存在"的提示
            throw new UnknownAccountException("用户不存在");
        }

        // → 用户名存在！返回认证信息
        // → SimpleAuthenticationInfo 的参数说明：
        //   参数1：username  → 当前用户的身份标识（登录后可以用 Subject.getPrincipal() 获取）
        //   参数2：DEMO_PASSWORD → 这个用户的正确密码（Shiro 会自动拿它和用户输入的密码比对！）
        //   参数3：getName()  → 这个 Realm 的名字（用于多 Realm 时区分）
        // → 类比：保安查了花名册，确认有这个人，然后把正确的口令告诉门禁系统去比对
        return new SimpleAuthenticationInfo(username, DEMO_PASSWORD, getName());
    }
}
