package com.example.uav.service;

import com.example.uav.common.PageResult;
import com.example.uav.domain.dto.UavCreateRequest;
import com.example.uav.domain.dto.UavDTO;
import com.example.uav.domain.dto.UavUpdateRequest;
import com.example.uav.domain.query.UavQuery;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 【无人机信息管理 —— 业务服务接口（Service Interface）】
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 这个接口是干什么的？
 *   → 它定义了无人机管理系统的"业务功能清单"
 *   → 就像餐厅的"菜单"一样，列出了这个系统能做的所有事情：
 *     - 查询无人机列表（分页）
 *     - 根据 ID 查询单台无人机
 *     - 新增无人机
 *     - 修改无人机信息
 *     - 删除无人机
 *
 * 为什么要用它？
 *   → 这是 Java 中"面向接口编程"的思想
 *   → Controller（控制器）只依赖这个接口，不依赖具体实现
 *   → 就像你用 USB 接口充电，不管什么牌子的充电器都能用
 *   → 将来如果要换一种实现方式（比如从本地数据库改成远程 API），
 *     Controller 的代码完全不用改
 *
 * 怎么用？
 *   → 这个接口本身不能直接使用，需要有一个"实现类"（UavServiceImpl）来真正干活
 *   → Controller 里通过 @Autowired 或构造函数注入这个接口，Spring 会自动注入实现类
 *
 * ═══════════════════════════════════════════════════════════════════════════════
 */
public interface UavService {

    /**
     * 分页查询无人机列表。
     * → 根据条件查询无人机，并且分页返回（比如每页 10 条，返回第 1 页）
     * → 支持按型号、注册编号、状态等条件筛选
     *
     * @param query 查询条件（型号、注册编号、状态、分页参数）
     *              → 就像你在淘宝搜索时输入的关键词 + 选择第几页
     * @return 分页结果 → 包含数据列表、总条数、总页数等信息
     */
    PageResult<UavDTO> listUav(UavQuery query);

    /**
     * 根据 ID 查询无人机详情。
     * → 传入一个 id，返回这台无人机的所有信息
     *
     * @param id 无人机主键 → 数据库里每条记录的唯一编号
     * @return 无人机 DTO（数据传输对象），不存在则抛出 BusinessException
     *         → DTO = Data Transfer Object，就是用来在不同层之间传递数据的"快递盒"
     */
    UavDTO getUavById(Long id);

    /**
     * 新增无人机信息。
     * → 把一台新的无人机信息存入数据库
     * → 会自动校验注册编号是否重复
     *
     * @param request 新增请求（包含注册编号、型号等字段）
     *                → 就像填一张"新无人机登记表"
     */
    void createUav(UavCreateRequest request);

    /**
     * 修改无人机信息。
     * → 根据传入的 id 找到对应的无人机，然后更新它的信息
     *
     * @param request 修改请求（必须包含 id，否则不知道改哪条记录）
     */
    void updateUav(UavUpdateRequest request);

    /**
     * 逻辑删除无人机信息。
     * → 注意：不是真的删除数据，而是打个"已删除"的标记
     * → 就像把文件扔进"回收站"而不是直接"彻底删除"
     * → 这样做的好处是数据可以恢复，也保留了历史记录
     *
     * @param id 无人机主键
     */
    void deleteUav(Long id);
}
