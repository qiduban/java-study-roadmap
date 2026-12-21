package com.example.mybatis_demo3;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mybatis_demo3.bean.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

/**
 * 使用 MyBatis-Plus BaseMapper 进行 CRUD 的完整测试类
 */
@SpringBootTest
class                                                    EmpMapperPlusTests {

    @Autowired
    private Empmapper empmapper;

    // ==================== 新增 ====================

    /**
     * 插入一条数据（id 自增，回填到实体）
     */
    @Test
    void testInsert() {
        Emp emp = new Emp();
        emp.setEmpName("张三");
        emp.setAge(25);
        emp.setEmpSalary(8000.0);
        int rows = empmapper.insert(emp);
        System.out.println("插入行数: " + rows);
        System.out.println("回填主键: " + emp.getId());
    }

    /**
     * 批量插入（逐条 insert）
     */
    @Test
    void testInsertBatch() {
        List<Emp> emps = Arrays.asList(
                new Emp(null, "李四", 28, 9000.0),
                new Emp(null, "王五", 30, 10000.0),
                new Emp(null, "赵六", 26, 8500.0)
        );
        emps.forEach(emp -> empmapper.insert(emp));
        emps.forEach(e -> System.out.println("已插入: " + e));
    }

    // ==================== 删除 ====================

    /**
     * 根据 ID 删除
     */
    @Test
    void testDeleteById() {
        int rows = empmapper.deleteById(1);
        System.out.println("删除行数: " + rows);
    }

    /**
     * 根据 ID 批量删除
     */
    @Test
    void testDeleteByIds() {
        int rows = empmapper.deleteByIds(Arrays.asList(2, 3, 4));
        System.out.println("删除行数: " + rows);
    }

    /**
     * 条件删除：删除 salary 大于 12000 的员工
     */
    @Test
    void testDeleteByWrapper() {
        QueryWrapper<Emp> wrapper = Wrappers.query();
        wrapper.gt("emp_salary", 12000.0);
        int rows = empmapper.delete(wrapper);
        System.out.println("删除行数: " + rows);
    }

    // ==================== 修改 ====================

    /**
     * 根据 ID 修改（非空字段才更新）
     */
    @Test
    void testUpdateById() {
        Emp emp = new Emp();
        emp.setId(1);
        emp.setEmpName("李四");
        emp.setAge(30);
        emp.setEmpSalary(9000.0);
        int rows = empmapper.updateById(emp);
        System.out.println("更新行数: " + rows);
    }

    /**
     * 条件更新：使用 UpdateWrapper 设置字段并加条件
     */
    @Test
    void testUpdateWrapper() {
        UpdateWrapper<Emp> wrapper = Wrappers.update();
        wrapper.set("emp_salary", 9500.0)
               .eq("id", 1);
        int rows = empmapper.update(null, wrapper);
        System.out.println("更新行数: " + rows);
    }

    /**
     * Lambda 条件更新：薪资低于 9000 的涨薪 500
     */
    @Test
    void testLambdaUpdate() {
        LambdaUpdateWrapper<Emp> wrapper = Wrappers.lambdaUpdate();
        wrapper.setSql("emp_salary = emp_salary + 500")
               .lt(Emp::getEmpSalary, 9000.0);
        int rows = empmapper.update(null, wrapper);
        System.out.println("更新行数: " + rows);
    }

    // ==================== 查询 ====================

    /**
     * 根据 ID 查询
     */
    @Test
    void testSelectById() {
        Emp emp = empmapper.selectById(1);
        System.out.println(emp);
    }

    /**
     * 根据 ID 批量查询
     */
    @Test
    void testSelectByIds() {
        List<Emp> emps = empmapper.selectByIds(Arrays.asList(1, 2, 3));
        emps.forEach(System.out::println);
    }

    /**
     * 查询所有
     */
    @Test
    void testSelectAll() {
        List<Emp> emps = empmapper.selectList(null);
        emps.forEach(System.out::println);
    }

    /**
     * 条件查询：年龄在 25~30 之间
     */
    @Test
    void testQueryWrapper() {
        QueryWrapper<Emp> wrapper = Wrappers.query();
        wrapper.between("age", 25, 30)
               .orderByAsc("age");
        List<Emp> emps = empmapper.selectList(wrapper);
        emps.forEach(System.out::println);
    }

    /**
     * Lambda 条件查询：薪资大于 9000，按薪资降序
     */
    @Test
    void testLambdaQuery() {
        LambdaQueryWrapper<Emp> wrapper = Wrappers.lambdaQuery();
        wrapper.gt(Emp::getEmpSalary, 9000.0)
               .orderByDesc(Emp::getEmpSalary);
        List<Emp> emps = empmapper.selectList(wrapper);
        emps.forEach(System.out::println);
    }

    /**
     * 条件查询单个：查询名字为"张三"的员工（limit 1 防止多条时报错）
     */
    @Test
    void testSelectOne() {
        LambdaQueryWrapper<Emp> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Emp::getEmpName, "张三")
               .last("limit 1");
        Emp emp = empmapper.selectOne(wrapper);
        System.out.println(emp);
    }

    /**
     * 查询总数
     */
    @Test
    void testCount() {
        Long count = empmapper.selectCount(null);
        System.out.println("员工总数: " + count);
    }

    /**
     * 条件统计：薪资大于 9000 的人数
     */
    @Test
    void testCountByWrapper() {
        LambdaQueryWrapper<Emp> wrapper = Wrappers.lambdaQuery();
        wrapper.gt(Emp::getEmpSalary, 9000.0);
        Long count = empmapper.selectCount(wrapper);
        System.out.println("薪资大于9000的人数: " + count);
    }

    /**
     * 分页查询：第 1 页，每页 2 条
     */
    @Test
    void testSelectPage() {
        Page<Emp> page = new Page<>(1, 2);
        Page<Emp> result = empmapper.selectPage(page, null);
        System.out.println("总记录数: " + result.getTotal());
        System.out.println("总页数: " + result.getPages());
        result.getRecords().forEach(System.out::println);
    }
}
