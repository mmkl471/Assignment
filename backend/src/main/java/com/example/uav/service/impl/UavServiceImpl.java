package com.example.uav.service.impl;

import com.example.uav.common.Constants;
import com.example.uav.common.PageResult;
import com.example.uav.domain.dto.UavCreateRequest;
import com.example.uav.domain.dto.UavDTO;
import com.example.uav.domain.dto.UavUpdateRequest;
import com.example.uav.domain.entity.Uav;
import com.example.uav.domain.query.UavQuery;
import com.example.uav.exception.BusinessException;
import com.example.uav.mapper.UavMapper;
import com.example.uav.service.UavService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * 【无人机信息管理 —— 业务服务实现类（Service Implementation）】
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * 这个类是干什么的？
 *   → 它是 UavService 接口的"真正干活的人"
 *   → 接口只是"菜单"（列出能做什么），这个类才是真正的"厨师"（真正做菜）
 *   → 所有的数据库操作、业务逻辑判断都在这里完成
 *
 * 为什么要用它？
 *   → 把业务逻辑集中在一个地方，方便维护和修改
 *   → Controller 只负责接收请求，Service 负责处理逻辑，Mapper 负责操作数据库
 *   → 这就是经典的"三层架构"，各司其职
 *
 * 怎么用？
 *   → 不需要直接 new 这个类，Spring 会自动创建它的实例并注入到需要的地方
 *   → Controller 里写 private final UavService uavService; 就能直接用了
 *
 * 这个类用到的关键技术：
 *   - PageHelper：MyBatis 的分页插件，一行代码就能实现分页查询
 *   - @Transactional：事务管理，保证数据库操作的"原子性"（要么全成功，要么全失败）
 *   - UavMapper：MyBatis 的 Mapper 接口，负责执行 SQL 语句
 *
 * ═══════════════════════════════════════════════════════════════════════════════
 */

@Slf4j // → Lombok 注解，自动生成一个名为 log 的日志对象
       //   就像给你配了一个"记录员"，你可以用 log.info() 记录信息，log.error() 记录错误
@Service // → 告诉 Spring："这个类是一个业务服务，请帮我管理它"
         //   Spring 启动时会自动创建这个类的实例，放到"容器"里，谁需要就给谁用
@RequiredArgsConstructor // → Lombok 注解，自动为所有 final 字段生成构造函数
                          //   这样就不需要手写 @Autowired 了，Spring 会通过构造函数注入依赖
public class UavServiceImpl implements UavService { // → implements 表示"实现"UavService 接口里定义的所有方法

    // → 日期时间格式化器，用来把 LocalDateTime 转成字符串
    //   比如把 2024-01-15T10:30:00 转成 "2024-01-15 10:30:00"
    //   Constants.DATETIME_FORMAT 里定义了具体的格式（比如 "yyyy-MM-dd HH:mm:ss"）
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern(Constants.DATETIME_FORMAT);

    // → UavMapper 是"数据库操作员"，负责执行 SQL 语句
    //   比如 selectList() 对应 SELECT 查询，insert() 对应 INSERT 插入
    //   MyBatis 会自动把 SQL 结果映射成 Java 对象
    private final UavMapper uavMapper;     //注入依赖

    /**
     * 分页查询无人机列表。
     * → 流程：设置分页参数 → 查询数据库 → 转换为 DTO → 返回分页结果
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @Override // → 表示这个方法实现了接口中定义的同名方法
    public PageResult<UavDTO> listUav(UavQuery query) {
        // → PageHelper.startPage() 是分页插件的"魔法"
        //   它会自动拦截下一条 SQL，加上 LIMIT 分页语句
        //   比如：SELECT * FROM uav 会变成 SELECT * FROM uav LIMIT 0, 10
        PageHelper.startPage(query.getPageNum(), query.getPageSize());

        List<Uav> list = uavMapper.selectList(query); // → 执行查询，返回实体对象列表

        // → PageInfo 是分页插件的分页信息对象，包含总条数、总页数等
        PageInfo<Uav> pageInfo = new PageInfo<>(list);

        // → 把实体对象（Uav）转换成 DTO（UavDTO）
        //   实体对象直接对应数据库表，DTO 是给前端用的"精简版"
        //   stream().map() 是 Java 8 的流式写法，相当于 for 循环 + 转换
        List<UavDTO> dtoList = list.stream()
                .map(this::toDTO) // → this::toDTO 是方法引用，等价于 uav -> toDTO(uav)
                .collect(Collectors.toList()); // → 把转换后的结果收集成一个列表

        // → 创建 DTO 的分页信息，并把原始分页数据（总条数、总页数）复制过来
        PageInfo<UavDTO> dtoPage = new PageInfo<>(dtoList);
        dtoPage.setTotal(pageInfo.getTotal()); // → 总记录数
        dtoPage.setPages(pageInfo.getPages()); // → 总页数

        return PageResult.of(dtoPage); // → 转换成统一的分页返回格式
    }

    /**
     * 根据 ID 查询无人机详情。
     * → 从数据库里查出这台无人机，如果不存在就抛异常
     *
     * @param id 无人机主键
     * @return 无人机 DTO
     * @throws BusinessException 当无人机不存在时抛出
     */
    @Override
    public UavDTO getUavById(Long id) {
        Uav uav = uavMapper.selectById(id); // → 根据 id 从数据库里查一条记录
        if (uav == null) {
            // → 如果查不到，说明这台无人机不存在，抛出业务异常
            //   404 是 HTTP 状态码，表示"找不到"
            throw new BusinessException(404, "无人机不存在，id=" + id);
        }
        return toDTO(uav); // → 转成 DTO 返回给前端
    }

    /**
     * 新增无人机信息，校验注册编号唯一性。
     * → 流程：检查编号是否重复 → 构建实体对象 → 存入数据库
     *
     * @param request 新增请求
     * @throws BusinessException 当注册编号已存在时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // → 事务注解：如果方法执行过程中抛出任何异常，就自动回滚（撤销所有数据库操作）
                                                   //   就像"后悔药"，出了问题就当什么都没发生过
    public void createUav(UavCreateRequest request) {
        // 校验注册编号唯一性 → 就像办身份证，号码不能重复
        Uav existing = uavMapper.selectByUavCode(request.getUavCode());
        if (existing != null) {
            throw new BusinessException("注册编号 " + request.getUavCode() + " 已存在");
        }

        LocalDateTime now = LocalDateTime.now(); // → 获取当前时间，用于记录创建时间和更新时间

        // → 使用 Builder 模式构建 Uav 实体对象
        //   Builder 模式就像"搭积木"，一个一个设置属性，最后 .build() 组装完成
        Uav uav = Uav.builder()
                .uavCode(request.getUavCode())         // → 注册编号（唯一标识）
                .model(request.getModel())             // → 型号（比如 "大疆 Mavic 3"）
                .manufacturer(request.getManufacturer()) // → 制造商（比如 "大疆创新"）
                .maxPayload(request.getMaxPayload())   // → 最大载重（千克）
                .maxAltitude(request.getMaxAltitude()) // → 最大飞行高度（米）
                .maxFlightTime(request.getMaxFlightTime()) // → 最大飞行时间（分钟）
                .maxSpeed(request.getMaxSpeed())       // → 最大飞行速度（千米/小时）
                .wingspan(request.getWingspan())       // → 翼展（米）
                .weight(request.getWeight())           // → 重量（千克）
                .status(Constants.STATUS_NORMAL)       // → 状态（正常）
                .remark(request.getRemark())           // → 备注
                .aiGenerated(Constants.AI_MANUAL)      // → 标记为"手动创建"（非 AI 生成）
                .createdAt(now)                        // → 创建时间
                .updatedAt(now)                        // → 更新时间
                .build();

        uavMapper.insert(uav); // → 执行 INSERT 语句，把数据存入数据库
        log.info("新增无人机成功，id={}, uavCode={}", uav.getId(), uav.getUavCode()); // → 记录日志
    }

    /**
     * 修改无人机信息。
     * → 流程：检查无人机是否存在 → 构建更新对象 → 更新数据库
     *
     * @param request 修改请求（含 id）
     * @throws BusinessException 当无人机不存在时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // → 事务保护：更新过程中出错就回滚
    public void updateUav(UavUpdateRequest request) {
        // → 先检查要修改的无人机是否存在
        Uav existing = uavMapper.selectById(request.getId());
        if (existing == null) {
            throw new BusinessException(404, "无人机不存在，id=" + request.getId());
        }

        // → 构建更新对象（只需要设置要更新的字段）
        Uav uav = Uav.builder()
                .id(request.getId())                     // → 主键（告诉数据库更新哪条记录）
                .model(request.getModel())
                .manufacturer(request.getManufacturer())
                .maxPayload(request.getMaxPayload())
                .maxAltitude(request.getMaxAltitude())
                .maxFlightTime(request.getMaxFlightTime())
                .maxSpeed(request.getMaxSpeed())
                .wingspan(request.getWingspan())
                .weight(request.getWeight())
                .status(request.getStatus())
                .remark(request.getRemark())
                .updatedAt(LocalDateTime.now())
                // → SQLite 不支持 ON UPDATE CURRENT_TIMESTAMP，所以手动设置更新时间
                .build();

        uavMapper.updateById(uav); // → 执行 UPDATE 语句
        log.info("修改无人机成功，id={}", request.getId());
    }

    /**
     * 逻辑删除无人机。
     * → 不是真的 DELETE，而是把状态改为"已删除"
     * → 这样数据还在数据库里，只是查询时会被过滤掉
     *
     * @param id 无人机主键
     * @throws BusinessException 当无人机不存在时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // → 事务保护
    public void deleteUav(Long id) {
        Uav existing = uavMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "无人机不存在，id=" + id);
        }
        uavMapper.deleteById(id); // → 执行逻辑删除（实际是 UPDATE 语句，把状态改为"已删除"）
        log.info("逻辑删除无人机成功，id={}", id);
    }

    /**
     * 将实体对象转换为 DTO。
     * → 这是一个"私有工具方法"，只在类内部使用
     * → 实体对象（Uav）和 DTO（UavDTO）的字段基本一样，但 DTO 里时间字段是字符串格式
     *
     * @param uav 实体对象（从数据库查出来的）
     * @return DTO 对象（返回给前端的）
     */
    private UavDTO toDTO(Uav uav) {
        return UavDTO.builder()
                .id(uav.getId())
                .uavCode(uav.getUavCode())
                .model(uav.getModel())
                .manufacturer(uav.getManufacturer())
                .maxPayload(uav.getMaxPayload())
                .maxAltitude(uav.getMaxAltitude())
                .maxFlightTime(uav.getMaxFlightTime())
                .maxSpeed(uav.getMaxSpeed())
                .wingspan(uav.getWingspan())
                .weight(uav.getWeight())
                .status(uav.getStatus())
                .remark(uav.getRemark())
                .aiGenerated(uav.getAiGenerated())
                // → 时间字段需要格式化：LocalDateTime → String
                //   三元运算符：如果时间不为空就格式化，为空就返回 null
                .createdAt(uav.getCreatedAt() != null ? uav.getCreatedAt().format(FORMATTER) : null)
                .updatedAt(uav.getUpdatedAt() != null ? uav.getUpdatedAt().format(FORMATTER) : null)
                .build();
    }
}
