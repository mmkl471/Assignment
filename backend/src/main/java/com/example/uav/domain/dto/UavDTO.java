package com.example.uav.domain.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  【无人机信息响应 DTO】—— UavDTO
 * ═══════════════════════════════════════════════════════════════════════
 *
 *  这个类是干什么的？
 *  → 它是"返回给前端"的无人机数据格式。
 *  → 当前端请求"查看无人机列表"或"查看无人机详情"时，后端就用这个类来装数据返回。
 *
 *  为什么要用它？不能直接用 Uav 实体类吗？
 *  → 好问题！Uav 实体类和数据库表一模一样，里面有些字段（比如 deleted、逻辑删除标记）
 *    是不需要给前端看的。
 *  → 用 DTO（Data Transfer Object，数据传输对象）可以把"数据库里的样子"和"前端看到的样子"分开。
 *  → 就像你不会把身份证上的所有信息都告诉别人，只会告诉对方"姓名、电话"这些必要信息。
 *  → 另外注意：这里的时间字段是 String 类型（格式化后的字符串），而不是 LocalDateTime，
 *    因为前端更容易处理字符串格式的时间。
 *
 *  怎么用？
 *  → 在 Service 层把 Uav 实体转成 UavDTO，然后返回给 Controller 层。
 *  → 前端收到的 JSON 数据结构就和这个类一模一样。
 * ═══════════════════════════════════════════════════════════════════════
 */
@Data                          // → 自动生成 getter/setter 等方法
@NoArgsConstructor             // → 自动生成无参构造函数
@AllArgsConstructor            // → 自动生成全参构造函数
@Builder                       // → 支持建造者模式，链式创建对象
public class UavDTO {

    /** 主键 → 无人机的数据库ID，前端用来标识是哪一架 */
    private Long id;

    /** 注册编号 → 无人机的"车牌号"，前端展示用 */
    private String uavCode;

    /** 型号 → 比如"大疆M300" */
    private String model;

    /** 制造商 → 比如"大疆创新" */
    private String manufacturer;

    /** 最大载重（kg） → 最多能挂载多重 */
    private Double maxPayload;

    /** 最大飞行高度（m） → 最高能飞多高 */
    private Integer maxAltitude;

    /** 最大续航时长（min） → 电池最多撑多久 */
    private Integer maxFlightTime;

    /** 最大速度（m/s） → 最快能飞多快 */
    private Double maxSpeed;

    /** 翼展（cm） → 翅膀有多宽 */
    private Double wingspan;

    /** 自重（kg） → 机身多重 */
    private Double weight;

    /** 状态：1-正常，0-停用 → 前端可以根据这个值显示"正常"或"已停用"的标签 */
    private Integer status;

    /** 备注 → 补充说明文字 */
    private String remark;

    /** 是否 AI 生成：0-手动，1-AI 生成 → 前端可以显示一个小标签标明来源 */
    private Integer aiGenerated;

    /** 创建时间（格式化字符串） → 注意这里是 String 不是 LocalDateTime！
     *  → 因为返回给前端时已经格式化成 "2024-01-01 12:00:00" 这样的字符串了，
     *    前端直接展示就行，不用再转换。 */
    private String createdAt;

    /** 更新时间（格式化字符串） → 同上，格式化后的时间字符串 */
    private String updatedAt;
}
