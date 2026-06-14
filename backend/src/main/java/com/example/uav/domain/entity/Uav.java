package com.example.uav.domain.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  【无人机信息实体类】—— Uav
 * ═══════════════════════════════════════════════════════════════════════
 *
 *  这个类是干什么的？
 *  → 它是"无人机"在 Java 世界里的"身份证"。
 *  → 每一架无人机在系统里都对应一个 Uav 对象，里面存着这架无人机的所有信息。
 *  → 它和数据库里的 t_uav 表是一一对应的，表里一行数据 = 这里一个 Uav 对象。
 *
 *  为什么要用它？
 *  → 程序不能直接操作数据库表，需要用 Java 对象来"搬运"数据。
 *  → 就像你填了一张"无人机登记表"，这张表就是 Uav 类的一个实例。
 *
 *  怎么用？
 *  → 通常不需要手动 new，MyBatis/JPA 等框架会自动帮你把数据库数据转成 Uav 对象。
 *  → 用 @Builder 可以链式创建：Uav uav = Uav.builder().model("大疆M300").build();
 * ═══════════════════════════════════════════════════════════════════════
 */
@Data                          // → Lombok 注解：自动生成 getter/setter/toString/equals/hashCode，省得你手写一堆模板代码
@NoArgsConstructor             // → Lombok 注解：自动生成一个"无参数构造函数"，就像 new Uav() 这样用
@AllArgsConstructor            // → Lombok 注解：自动生成一个"全参数构造函数"，所有字段都要传值
@Builder                       // → Lombok 注解：生成"建造者模式"，可以像搭积木一样一行一行地设置属性
public class Uav {

    /** 主键 → 数据库里每条记录的唯一编号，就像人的身份证号，全局唯一 */
    private Long id;

    /** 注册编号（唯一） → 这架无人机在系统里的"车牌号"，不能重复 */
    private String uavCode;

    /** 型号 → 比如"大疆M300"、"大疆M30T"，就像手机的型号 */
    private String model;

    /** 制造商 → 谁造的这架无人机，比如"大疆创新" */
    private String manufacturer;

    /** 最大载重（kg） → 这架无人机最多能挂载多重的设备，单位是千克 */
    private Double maxPayload;

    /** 最大飞行高度（m） → 这架无人机最高能飞多少米 */
    private Integer maxAltitude;

    /** 最大续航时长（min） → 电池满电最多能飞多少分钟 */
    private Integer maxFlightTime;

    /** 最大速度（m/s） → 这架无人机最快能飞多少米每秒 */
    private Double maxSpeed;

    /** 翼展（cm） → 无人机两个翅膀尖之间的距离，单位厘米 */
    private Double wingspan;

    /** 自重（kg） → 无人机本身的重量（不含挂载设备），单位千克 */
    private Double weight;

    /** 状态：1-正常，0-停用 → 1 表示这架无人机可以正常使用，0 表示已停飞/维修中 */
    private Integer status;

    /** 备注 → 自由填写的补充说明，比如"左旋翼更换过" */
    private String remark;

    /** 是否 AI 生成：0-手动，1-AI 生成 → 标记这条记录是人工录入的还是 AI 自动生成的 */
    private Integer aiGenerated;

    /** 创建时间 → 这条记录是什么时候创建的，数据库自动填充 */
    private LocalDateTime createdAt;

    /** 更新时间 → 这条记录最后一次修改是什么时候，数据库自动更新 */
    private LocalDateTime updatedAt;

    /** 逻辑删除：0-正常，1-已删除 → 注意！这不是真的从数据库删掉，只是标记为"已删除"，数据还在 */
    private Integer deleted;
}
