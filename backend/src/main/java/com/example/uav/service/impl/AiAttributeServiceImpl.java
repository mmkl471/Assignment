package com.example.uav.service.impl;

import com.example.uav.domain.dto.UavDTO;
import com.example.uav.service.AiAttributeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 【AI 属性自动生成 —— 服务实现类（规则策略版）】
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 这个类是干什么的？
 *   → 它是 AiAttributeService 接口的实现类，负责真正"生成"无人机属性
 *   → 目前使用的是"规则策略"：根据关键词判断无人机等级，然后在合理范围内随机生成参数
 *   → 就像一个"经验丰富的工程师"，听到"工业级"就知道大概需要什么参数范围
 *
 * 为什么要用它？
 *   → 帮用户省去手动填写参数的麻烦
 *   → 虽然现在用的是简单规则，但架构设计好了，将来可以轻松替换成真正的 AI（比如调用 ChatGPT API）
 *   → 只需要修改这个类的 generateAttributes() 方法就行，其他代码不用动
 *
 * 怎么用？
 *   → 不需要直接调用，Controller 会通过接口间接调用
 *   → 用户在前端输入型号描述 → Controller 调用接口 → 最终执行到这里
 *
 * 支持的无人机等级：
 *   - 消费级（默认）：比如大疆 Mavic，参数较小
 *   - 工业级：比如用于测绘、巡检的无人机，参数中等
 *   - 军用级：比如侦察、打击无人机，参数最大
 *
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Slf4j
@Service
public class AiAttributeServiceImpl implements AiAttributeService {

    // → 随机数生成器，用来在合理范围内生成随机参数
    //   就像掷骰子，每次生成的值都在指定范围内
    private static final Random RANDOM = new Random();

    /**
     * 根据无人机型号关键词生成属性。
     * → 整体流程：分析关键词 → 判断等级 → 在等级对应的范围内随机生成参数
     *
     * @param model 无人机型号描述（比如 "消费级四旋翼"）
     * @return 填充了属性字段的 UavDTO（id 为 null，表示草稿）
     */
    @Override
    public UavDTO generateAttributes(String model) {
        log.info("AI 属性生成，型号={}", model); // → 记录日志，方便调试
        UavGrade grade = detectGrade(model);    // → 第一步：根据关键词判断无人机等级
        return buildDto(model, grade);          // → 第二步：根据等级生成随机参数
    }

    /**
     * 根据型号关键词推断无人机等级。
     * → 这是一个"分类器"，通过关键词匹配来判断无人机属于哪个等级
     * → 如果关键词里包含"军用"或"military"，就判定为军用级，以此类推
     *
     * @param model 型号描述
     * @return 无人机等级（CONSUMER / INDUSTRIAL / MILITARY）
     */
    private UavGrade detectGrade(String model) {
        if (model == null) {
            return UavGrade.CONSUMER; // → 没有输入描述，默认按消费级处理
        }
        String lower = model.toLowerCase(); // → 转成小写，方便匹配（不区分大小写）
        // → 检查是否包含军用级关键词
        if (lower.contains("军用") || lower.contains("military") || lower.contains("combat")) {
            return UavGrade.MILITARY;
        }
        // → 检查是否包含工业级关键词
        if (lower.contains("工业") || lower.contains("industrial") || lower.contains("enterprise")) {
            return UavGrade.INDUSTRIAL;
        }
        // → 都不匹配，默认消费级
        return UavGrade.CONSUMER;
    }

    /**
     * 根据等级在合理范围内随机生成属性。
     * → 每个等级都定义了各参数的最小值和最大值
     * → 在这个范围内随机取值，生成"看起来合理"的参数
     *
     * @param model 型号描述
     * @param grade 无人机等级（决定了参数的范围）
     * @return UavDTO 包含所有生成的属性
     */
    private UavDTO buildDto(String model, UavGrade grade) {
        return UavDTO.builder()
                .model(model)                                    // → 型号描述（用户输入的原文）
                .manufacturer("AI 自动生成")                      // → 制造商标记为 AI 生成
                .maxPayload(randomDouble(grade.minPayload, grade.maxPayload))       // → 最大载重（千克）
                .maxAltitude(randomInt(grade.minAltitude, grade.maxAltitude))       // → 最大飞行高度（米）
                .maxFlightTime(randomInt(grade.minFlightTime, grade.maxFlightTime)) // → 最大飞行时间（分钟）
                .maxSpeed(randomDouble(grade.minSpeed, grade.maxSpeed))             // → 最大飞行速度（千米/小时）
                .wingspan(randomDouble(grade.minWingspan, grade.maxWingspan))       // → 翼展（米）
                .weight(randomDouble(grade.minWeight, grade.maxWeight))             // → 重量（千克）
                .status(1)                                      // → 状态：1 表示正常
                .aiGenerated(1)                                 // → 标记：1 表示 AI 生成
                .remark("由 AI 规则引擎自动生成，等级：" + grade.label) // → 备注说明
                .build();
    }

    /**
     * 在 [min, max] 范围内生成一个随机 double 值，保留一位小数。
     * → 比如 randomDouble(5.0, 30.0) 可能返回 17.3
     *
     * @param min 最小值
     * @param max 最大值
     * @return 随机值（保留一位小数）
     */
    private double randomDouble(double min, double max) {
        // → RANDOM.nextDouble() 生成 [0.0, 1.0) 的随机数
        //   乘以 (max - min) 再加上 min，就得到了 [min, max) 范围内的随机数
        //   Math.round(... * 10.0) / 10.0 是四舍五入保留一位小数
        return Math.round((min + RANDOM.nextDouble() * (max - min)) * 10.0) / 10.0;
    }

    /**
     * 在 [min, max] 范围内生成一个随机 int 值。
     * → 比如 randomInt(20, 60) 可能返回 42
     *
     * @param min 最小值（包含）
     * @param max 最大值（包含）
     * @return 随机整数值
     */
    private int randomInt(int min, int max) {
        // → RANDOM.nextInt(n) 生成 [0, n) 的随机整数
        //   加上 min 后就得到了 [min, max] 范围内的随机整数
        return min + RANDOM.nextInt(max - min + 1);
    }

    /**
     * ═══════════════════════════════════════════════════════════════════════════
     * 【无人机等级枚举（Enum）】
     * ═══════════════════════════════════════════════════════════════════════════
     *
     * 这个枚举是干什么的？
     *   → 定义了三种无人机等级，每种等级对应一组参数范围
     *   → 就像一个"参数配置表"，告诉系统：
     *     - 消费级无人机的载重大概在 0.5~5 千克
     *     - 工业级无人机的载重大概在 5~30 千克
     *     - 军用级无人机的载重大概在 30~200 千克
     *
     * 为什么用枚举？
     *   → 枚举比普通常量更安全、更易读
     *   → 每个等级的参数都绑定在一起，不会搞混
     *
     * ═══════════════════════════════════════════════════════════════════════════
     */
    private enum UavGrade {
        // → 每个枚举值都定义了该等级下各参数的最小值和最大值
        //   参数顺序：label, minPayload, maxPayload, minAltitude, maxAltitude,
        //            minFlightTime, maxFlightTime, minSpeed, maxSpeed,
        //            minWingspan, maxWingspan, minWeight, maxWeight
        CONSUMER("消费级",  0.5,  5.0,  100, 3000,   20, 60,  8,  25,  30, 120,   0.5, 3.0),
        INDUSTRIAL("工业级", 5.0, 30.0, 2000, 6000,   40, 120, 15, 50,  80, 250,   3.0, 15.0),
        MILITARY("军用级", 30.0, 200.0, 5000, 20000, 120, 480, 50, 300, 150, 600, 15.0, 80.0);

        final String label; // → 等级名称（中文），比如"消费级"
        final double minPayload, maxPayload;         // → 最大载重范围（千克）
        final int minAltitude, maxAltitude;           // → 最大飞行高度范围（米）
        final int minFlightTime, maxFlightTime;       // → 最大飞行时间范围（分钟）
        final double minSpeed, maxSpeed;              // → 最大飞行速度范围（千米/小时）
        final double minWingspan, maxWingspan;        // → 翼展范围（米）
        final double minWeight, maxWeight;            // → 重量范围（千克）

        /**
         * 枚举的构造函数。
         * → 在定义枚举值时自动调用，把参数绑定到对应的字段上
         *   比如 CONSUMER("消费级", 0.5, 5.0, ...) 会把 "消费级" 赋给 label，
         *   0.5 赋给 minPayload，5.0 赋给 maxPayload，以此类推
         */
        UavGrade(String label,
                 double minPayload, double maxPayload,
                 int minAltitude, int maxAltitude,
                 int minFlightTime, int maxFlightTime,
                 double minSpeed, double maxSpeed,
                 double minWingspan, double maxWingspan,
                 double minWeight, double maxWeight) {
            this.label = label;
            this.minPayload = minPayload; this.maxPayload = maxPayload;
            this.minAltitude = minAltitude; this.maxAltitude = maxAltitude;
            this.minFlightTime = minFlightTime; this.maxFlightTime = maxFlightTime;
            this.minSpeed = minSpeed; this.maxSpeed = maxSpeed;
            this.minWingspan = minWingspan; this.maxWingspan = maxWingspan;
            this.minWeight = minWeight; this.maxWeight = maxWeight;
        }
    }
}
