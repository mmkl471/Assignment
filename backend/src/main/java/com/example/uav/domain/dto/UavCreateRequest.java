package com.example.uav.domain.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  【新增无人机请求 DTO】—— UavCreateRequest
 * ═══════════════════════════════════════════════════════════════════════
 *
 *  这个类是干什么的？
 *  → 它是"前端提交新增无人机"时，后端用来接收数据的"表单"。
 *  → 前端填好无人机的各种信息，点"提交"，数据就封装成这个对象传到后端。
 *
 *  为什么要用它？
 *  → 你可能会问：为什么不直接用 Uav 实体类接收？
 *  → 因为新增时不需要填 id（数据库自动生成）、不需要填 createdAt（自动填充）、
 *    不需要填 deleted（默认是0）。
 *  → 用专门的 Request 类，只接收前端需要填的字段，更安全、更清晰。
 *  → 而且这个类上有"校验注解"，可以自动检查前端传的数据合不合法。
 *
 *  怎么用？
 *  → 在 Controller 的方法参数上加 @Valid 注解，Spring 就会自动校验。
 *  → 如果校验不通过，直接返回错误信息给前端，比如"注册编号不能为空"。
 *
 *  和 UavUpdateRequest 的区别？
 *  → Create 没有 id（新增时还没有ID）和 status（新增默认正常）。
 *  → Update 必须有 id（告诉后端改哪一架）。
 * ═══════════════════════════════════════════════════════════════════════
 */
@Data                          // → 自动生成 getter/setter
public class UavCreateRequest {

    /** 注册编号，不能为空，最大64字符
     *  → @NotBlank：不能是空字符串或纯空格，相当于"必填"
     *  → @Size(max=64)：最多只能输入64个字符，防止有人输入超长文本捣乱 */
    @NotBlank(message = "注册编号不能为空")
    @Size(max = 64, message = "注册编号最大64个字符")
    private String uavCode;

    /** 型号，不能为空
     *  → 这是必填项，没有型号的无人机是不允许录入的 */
    @NotBlank(message = "型号不能为空")
    @Size(max = 100, message = "型号最大100个字符")
    private String model;

    /** 制造商
     *  → 注意：这里没有 @NotBlank，说明制造商是"选填"的
     *  → 但如果填了，最多100个字符 */
    @Size(max = 100, message = "制造商最大100个字符")
    private String manufacturer;

    /** 最大载重（kg），不能为负数
     *  → @Min(0)：最小值是0，负数没有意义（载重不可能是负的） */
    @Min(value = 0, message = "最大载重不能为负数")
    private Double maxPayload;

    /** 最大飞行高度（m），不能为负数
     *  → 飞行高度也不可能为负 */
    @Min(value = 0, message = "最大飞行高度不能为负数")
    private Integer maxAltitude;

    /** 最大续航时长（min），不能为负数
     *  → 续航时间也不可能为负 */
    @Min(value = 0, message = "最大续航时长不能为负数")
    private Integer maxFlightTime;

    /** 最大速度（m/s），不能为负数
     *  → 速度也不可能为负 */
    @Min(value = 0, message = "最大速度不能为负数")
    private Double maxSpeed;

    /** 翼展（cm），不能为负数
     *  → 翼展也不可能为负 */
    @Min(value = 0, message = "翼展不能为负数")
    private Double wingspan;

    /** 自重（kg），不能为负数
     *  → 重量也不可能为负 */
    @Min(value = 0, message = "自重不能为负数")
    private Double weight;

    /** 备注，最大500字符
     *  → 选填，但如果填了最多500字，防止备注写太长 */
    @Size(max = 500, message = "备注最大500个字符")
    private String remark;
}
