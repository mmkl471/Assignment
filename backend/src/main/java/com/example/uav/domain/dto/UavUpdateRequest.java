package com.example.uav.domain.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  【修改无人机请求 DTO】—— UavUpdateRequest
 * ═══════════════════════════════════════════════════════════════════════
 *
 *  这个类是干什么的？
 *  → 它是"前端提交修改无人机信息"时，后端用来接收数据的"表单"。
 *  → 和 UavCreateRequest 类似，但多了一个 id 字段（告诉后端改哪一架）。
 *
 *  为什么要用它？
 *  → 修改和新增需要的字段不完全一样：
 *    - 修改必须有 id（你要改哪架无人机？）
 *    - 修改没有 uavCode（注册编号创建后一般不允许修改）
 *    - 修改多了 status（可以停用/启用无人机）
 *  → 所以需要一个专门的 Request 类来接收修改请求。
 *
 *  怎么用？
 *  → 前端把要修改的无人机 id 和新的信息一起提交。
 *  → 后端根据 id 找到数据库中对应的记录，然后更新字段。
 *
 *  和 UavCreateRequest 的区别？
 *  → Update 多了 id（必填）和 status（可以切换启用/停用状态）。
 *  → Update 没有 uavCode（注册编号创建后不可修改）。
 * ═══════════════════════════════════════════════════════════════════════
 */
@Data                          // → 自动生成 getter/setter
public class UavUpdateRequest {

    /** 主键，必填
     *  → @NotNull：不能为 null，也就是说必须告诉后端你要修改哪架无人机
     *  → 注意这里用 @NotNull 而不是 @NotBlank，因为 id 是 Long 类型（数字），不是字符串 */
    @NotNull(message = "ID不能为空")
    private Long id;

    /** 型号，不能为空
     *  → 修改时型号也是必填的 */
    @NotBlank(message = "型号不能为空")
    @Size(max = 100, message = "型号最大100个字符")
    private String model;

    /** 制造商
     *  → 选填，最多100个字符 */
    @Size(max = 100, message = "制造商最大100个字符")
    private String manufacturer;

    /** 最大载重（kg）
     *  → 最小值为0，不能为负数 */
    @Min(value = 0, message = "最大载重不能为负数")
    private Double maxPayload;

    /** 最大飞行高度（m）
     *  → 最小值为0 */
    @Min(value = 0, message = "最大飞行高度不能为负数")
    private Integer maxAltitude;

    /** 最大续航时长（min）
     *  → 最小值为0 */
    @Min(value = 0, message = "最大续航时长不能为负数")
    private Integer maxFlightTime;

    /** 最大速度（m/s）
     *  → 最小值为0 */
    @Min(value = 0, message = "最大速度不能为负数")
    private Double maxSpeed;

    /** 翼展（cm）
     *  → 最小值为0 */
    @Min(value = 0, message = "翼展不能为负数")
    private Double wingspan;

    /** 自重（kg）
     *  → 最小值为0 */
    @Min(value = 0, message = "自重不能为负数")
    private Double weight;

    /** 状态：1-正常，0-停用
     *  → 修改时可以切换无人机的状态，比如从"正常"改为"停用"（送去维修了）
     *  → 注意这里没有校验注解，说明是选填的，不传就不改 */
    private Integer status;

    /** 备注
     *  → 选填，最多500个字符 */
    @Size(max = 500, message = "备注最大500个字符")
    private String remark;
}
