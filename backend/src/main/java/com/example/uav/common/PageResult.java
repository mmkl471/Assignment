package com.example.uav.common;

import com.github.pagehelper.PageInfo;
import lombok.Getter;

import java.util.List;

/**
 * ═══════════════════════════════════════════════════════════════
 *  分页结果封装类
 * ═══════════════════════════════════════════════════════════════
 *
 *  这个类是干什么的？
 *  → 把分页查询的结果包装成统一格式，返回给前端
 *
 *  返回格式长这样：
 *  {
 *      "total": 100,       ← 总共有多少条数据
 *      "rows": [...],      ← 当前页的数据列表
 *      "pages": 10,        ← 总共有多少页
 *      "pageNum": 1,       ← 当前是第几页
 *      "pageSize": 10      ← 每页显示多少条
 *  }
 *
 *  就像你在淘宝搜索商品：
 *  → "共 100 件商品"        = total
 *  → "第 1/10 页"          = pageNum / pages
 *  → 每页显示 10 件         = pageSize
 *  → 下面列出的商品列表     = rows
 *
 *  @Getter 是什么？
 *  → Lombok 注解，自动生成 getter 方法
 * ═══════════════════════════════════════════════════════════════
 *
 * @param <T> 列表数据的类型（比如 UavDTO 表示无人机数据）
 */
@Getter
public class PageResult<T> {

    /** 总记录数：一共有多少条数据（比如数据库里有 100 条无人机记录） */
    private final long total;

    /** 当前页的数据列表：这一页要显示的数据（比如第 1 页的 10 条） */
    private final List<T> rows;

    /** 总页数：一共能分多少页（100 条 ÷ 每页 10 条 = 10 页） */
    private final int pages;

    /** 当前页码：现在是第几页（比如第 1 页） */
    private final int pageNum;

    /** 每页条数：每页显示多少条（比如 10 条） */
    private final int pageSize;

    /**
     * 私有构造方法 → 只能通过 of() 方法创建对象
     */
    private PageResult(long total, List<T> rows, int pages, int pageNum, int pageSize) {
        this.total = total;
        this.rows = rows;
        this.pages = pages;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    /**
     * 从 PageHelper 的分页结果构建 PageResult。
     *
     * PageHelper 是什么？
     * → 一个分页插件，帮我们自动计算总条数、总页数等
     * → 它查询完数据库后会返回一个 PageInfo 对象
     * → 我们把 PageInfo 转换成 PageResult 返回给前端
     *
     * 用法：PageResult.of(pageInfo)
     *
     * @param pageInfo PageHelper 插件提供的分页信息
     * @return 封装好的分页结果
     */
    public static <T> PageResult<T> of(PageInfo<T> pageInfo) {
        return new PageResult<>(
                pageInfo.getTotal(),    // 总条数
                pageInfo.getList(),     // 当前页数据
                pageInfo.getPages(),    // 总页数
                pageInfo.getPageNum(),  // 当前页码
                pageInfo.getPageSize()  // 每页条数
        );
    }
}
