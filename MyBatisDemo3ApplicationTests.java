package com.example.mybatis_demo3;

import com.example.mybatis_demo3.bean.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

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
        int result = empmapper.update(emp);
        System.out.println("更新行数: " + result);
    }

    @Test
    void testDeleteById() {
        int result = empmapper.deleteById(1);
        System.out.println("删除行数: " + result);
    }

}
