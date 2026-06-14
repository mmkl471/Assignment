package com.example.uav.mapper;

import com.example.uav.domain.entity.Uav;
import com.example.uav.domain.query.UavQuery;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 无人机数据访问层接口（MyBatis Mapper）。
 *
 * 规则：所有 SQL 都写在 resources/mapper/UavMapper.xml 里
 *       这里只定义方法，不写 SQL
 *
 * 为什么这样做？
 * → 接口只负责"声明要做什么"，XML 负责"具体怎么做"
 * → 初学者更容易理解：找 SQL 就去 XML 文件里找
 */
@Mapper
public interface UavMapper {

    /**
     * 按条件分页查询无人机列表。
     */
    List<Uav> selectList(UavQuery query);

    /**
     * 根据 ID 查询单条无人机。
     */
    Uav selectById(Long id);

    /**
     * 根据注册编号查询无人机（用于唯一性校验）。
     */
    Uav selectByUavCode(String uavCode);

    /**
     * 新增无人机记录。
     */
    int insert(Uav uav);

    /**
     * 根据 ID 更新无人机信息。
     */
    int updateById(Uav uav);

    /**
     * 逻辑删除无人机（设置 deleted=1）。
     */
    int deleteById(Long id);
}
