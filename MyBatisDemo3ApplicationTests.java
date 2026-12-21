package com.example.mybatis_demo3;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.mybatis_demo3.bean.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * 原有测试类，已改为使用 BaseMapper 的方法签名。
 * 完整的 MyBatis-Plus 测试请见 {@link EmpMapperPlusTests}。
 */
@SpringBootTest
class MyBatisDemo3ApplicationTests {

    @Autowired
    private Empmapper empmapper;

    @Test
    void contextLoads() {
    }

    @Test
    void testInsert() {
        Emp emp = new Emp();
        emp.setEmpName("张三");
        emp.setAge(25);
        emp.setEmpSalary(8000.0);
        int result = empmapper.insert(emp);
        System.out.println("插入行数: " + result);
        System.out.println("生成的ID: " + emp.getId());
    }

    @Test
    void testSelectById() {
        Emp emp = empmapper.selectById(1);
        System.out.println(emp);
    }

    @Test
    void testSelectAll() {
        List<Emp> emps = empmapper.selectAll();
        emps.forEach(System.out::println);
    }

    @Test
    void testUpdate() {
        Emp emp = new Emp();
        emp.setId(1);
        emp.setEmpName("李四");
        emp.setAge(30);
        emp.setEmpSalary(9000.0);
        int result = empmapper.updateById(emp);
        System.out.println("更新行数: " + result);
    }

    @Test
    void testUpdateQuery(){
        // 创建更新对象（SET 部分：非空字段会被更新）
        Emp emp = new Emp();
        // 书写 update 语句：要更新的字段
        emp.setEmpSalary(9999.99);  // 改为合理范围内的值

        // 书写更新条件（WHERE 部分）
        UpdateWrapper<Emp> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("emp_name", "张三");   // WHERE emp_name = '张三'

        // 执行更新：emp 提供 SET 值，updateWrapper 提供 WHERE 条件
        int rows = empmapper.update(emp, updateWrapper);
        System.out.println("更新行数: " + rows);
    }

    @Test
    void testUpdateQuery1(){
        // 书写更新条件（WHERE 部分）
        UpdateWrapper<Emp> updateWrapper = new UpdateWrapper<>();
        updateWrapper.setSql("emp_salary = emp_salary - 100")
                .in("id",1,2,4);   // WHERE id IN (1, 2, 4)

        // 执行更新：emp 提供 SET 值，updateWrapper 提供 WHERE 条件
        int rows = empmapper.update(null, updateWrapper);
        System.out.println("更新行数: " + rows);
    }

    @Test
    void testLambdaUpdateQuery(){
        // 使用 LambdaUpdateWrapper：SET 和 WHERE 都用方法引用（类型安全）
        LambdaUpdateWrapper<Emp> lambdaUpdateWrapper = Wrappers.lambdaUpdate(Emp.class)
                .set(Emp::getEmpSalary, 8888.88)        // SET emp_salary = 8888.88
                .eq(Emp::getEmpName, "张三");            // WHERE emp_name = '张三'

        // 执行更新：第一个参数传 null，SET 值已在 wrapper 中
        int rows = empmapper.update(null, lambdaUpdateWrapper);
        System.out.println("Lambda 更新行数: " + rows);
    }

    @Test
    void testDeleteById() {
        int result = empmapper.deleteById(1);
        System.out.println("删除行数: " + result);
    }
    @Test
    void testQueryWrapper(){
        // 1. 构建查询条件：查询名字含"张"、薪资>=1300 的员工，只返回 id/emp_name/age
        QueryWrapper<Emp> empQueryWrapper = new QueryWrapper<Emp>()
                .select("id", "emp_name","age")
                .like("emp_name","张")
                .ge("emp_salary",1300);

        // 2. 调用 Mapper 执行查询
        List<Emp> emps = empmapper.selectList(empQueryWrapper);

        // 3. 打印结果
        System.out.println("查询到 " + emps.size() + " 条记录:");
        emps.forEach(System.out::println);
    }

    @Test
    void testLambdaQueryWrapper(){
        // 1. 使用 Lambda 写法构建查询条件（类型安全，字段名用方法引用）
        LambdaQueryWrapper<Emp> lambdaQueryWrapper = Wrappers.lambdaQuery(Emp.class)
                .select(Emp::getId, Emp::getEmpName, Emp::getAge)  // 指定查询字段
                .like(Emp::getEmpName, "张")                       // emp_name LIKE '%张%'
                .ge(Emp::getEmpSalary, 1300);                      // emp_salary >= 1300

        // 2. 调用 Mapper 执行查询
        List<Emp> emps = empmapper.selectList(lambdaQueryWrapper);

        // 3. 打印结果
        System.out.println("Lambda 查询到 " + emps.size() + " 条记录:");
        emps.forEach(System.out::println);
    }

}
