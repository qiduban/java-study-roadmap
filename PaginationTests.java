package com.example.mybatis_demo3;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mybatis_demo3.bean.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * 分页插件测试
 */
@SpringBootTest
class PaginationTests {

    @Autowired
    private Empmapper empmapper;

    /**
     * 测试基本分页：查询第 1 页，每页 3 条
     */
    @Test
    void testPagination() {
        // 1. 创建分页对象：第 1 页，每页 3 条
        Page<Emp> page = new Page<>(1, 3);

        // 2. 执行分页查询
        Page<Emp> result = empmapper.selectPage(page, null);

        // 3. 打印分页信息
        System.out.println("===== 分页信息 =====");
        System.out.println("当前页码: " + result.getCurrent());
        System.out.println("每页大小: " + result.getSize());
        System.out.println("总记录数: " + result.getTotal());
        System.out.println("总页数: " + result.getPages());
        System.out.println("是否有上一页: " + result.hasPrevious());
        System.out.println("是否有下一页: " + result.hasNext());

        System.out.println("\n===== 当前页数据 =====");
        result.getRecords().forEach(System.out::println);
    }

    /**
     * 测试带条件的分页：查询名字含"张"的员工，第 1 页，每页 2 条
     */
    @Test
    void testPaginationWithCondition() {
        // 1. 创建分页对象
        Page<Emp> page = new Page<>(1, 2);

        // 2. 构建查询条件
        LambdaQueryWrapper<Emp> wrapper = Wrappers.lambdaQuery(Emp.class)
                .like(Emp::getEmpName, "张")
                .orderByDesc(Emp::getEmpSalary);

        // 3. 分页查询
        Page<Emp> result = empmapper.selectPage(page, wrapper);

        // 4. 打印结果
        System.out.println("===== 条件分页结果 =====");
        System.out.println("总记录数: " + result.getTotal());
        System.out.println("总页数: " + result.getPages());
        System.out.println("当前页数据:");
        result.getRecords().forEach(System.out::println);
    }

    /**
     * 测试超过最大页数：查询第 100 页（实际可能只有 3 页）
     */
    @Test
    void testPaginationOverflow() {
        Page<Emp> page = new Page<>(100, 3);  // 故意查询不存在的页码
        Page<Emp> result = empmapper.selectPage(page, null);

        System.out.println("===== 页码溢出测试 =====");
        System.out.println("请求页码: 100");
        System.out.println("实际返回数据条数: " + result.getRecords().size());
        System.out.println("总页数: " + result.getPages());
    }

    /**
     * 测试分页 + 排序 + 部分字段
     */
    @Test
    void testPaginationWithSelectAndOrder() {
        Page<Emp> page = new Page<>(1, 3);

        LambdaQueryWrapper<Emp> wrapper = Wrappers.lambdaQuery(Emp.class)
                .select(Emp::getId, Emp::getEmpName, Emp::getEmpSalary)  // 只查 3 个字段
                .gt(Emp::getEmpSalary, 8000)                             // 薪资 > 8000
                .orderByDesc(Emp::getEmpSalary);                         // 按薪资降序

        Page<Emp> result = empmapper.selectPage(page, wrapper);

        System.out.println("===== 分页 + 条件 + 排序 =====");
        System.out.println("薪资>8000 的员工，按薪资降序，第 1 页:");
        result.getRecords().forEach(System.out::println);
    }
}
