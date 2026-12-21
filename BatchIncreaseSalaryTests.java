package com.example.mybatis_demo3;

import com.example.mybatis_demo3.bean.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 员工薪资批量调整 —— 自定义动态 SQL 验证。
 *
 * 两个关键点：
 * 1. @Transactional 让每个测试方法跑完后自动回滚，不会真的改掉 t_emp 里的工资；
 * 2. 打开 log-impl 后控制台能看到真正执行的 SQL，用来核对动态条件到底拼成什么样。
 */
@SpringBootTest(properties =
        "mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl")
@Transactional
class BatchIncreaseSalaryTests {

    @Autowired
    private Empmapper empmapper;

    /** 题目要求的三个场景，原样打印更新行数 */
    @Test
    void testBatchIncreaseSalary() {
        // 场景 1：给 20-30 岁、薪资 < 9000 的员工加薪 500
        int rows = empmapper.batchIncreaseSalary(20, 30, 9000.0, 500.0);
        System.out.println("场景1：更新了 " + rows + " 行");

        // 场景 2：不限年龄，给薪资 < 8000 的员工加薪 1000
        rows = empmapper.batchIncreaseSalary(null, null, 8000.0, 1000.0);
        System.out.println("场景2：更新了 " + rows + " 行");

        // 场景 3：给 25-35 岁、薪资 < 10000 的员工加薪 800
        rows = empmapper.batchIncreaseSalary(25, 35, 10000.0, 800.0);
        System.out.println("场景3：更新了 " + rows + " 行");
    }

    /** 年龄上下限都传：只有区间内且薪资达标的被加薪 */
    @Test
    void testAgeRangeBothBounds() {
        Emp in1 = seed("测试-22岁", 22, 7000.0);
        Emp in2 = seed("测试-28岁", 28, 7500.0);
        Emp out = seed("测试-40岁", 40, 7600.0);

        int rows = empmapper.batchIncreaseSalary(20, 30, 8000.0, 500.0);
        System.out.println("区间 20-30：更新了 " + rows + " 行");

        assertTrue(rows >= 2, "至少应命中测试造的 2 条");
        assertEquals(7500.0, empmapper.selectById(in1.getId()).getEmpSalary(), 1e-6);
        assertEquals(8000.0, empmapper.selectById(in2.getId()).getEmpSalary(), 1e-6);
        assertEquals(7600.0, empmapper.selectById(out.getId()).getEmpSalary(), 1e-6,
                "40 岁超出区间，不该被加薪");
    }

    /** 两个年龄都传 null：年龄条件整段消失，只剩薪资上限 */
    @Test
    void testAgeIsOptional() {
        Emp e1 = seed("测试-22岁", 22, 7000.0);
        Emp e2 = seed("测试-28岁", 28, 7500.0);
        Emp e3 = seed("测试-40岁", 40, 7600.0);

        int rows = empmapper.batchIncreaseSalary(null, null, 8000.0, 1000.0);
        System.out.println("不限年龄：更新了 " + rows + " 行");

        assertTrue(rows >= 3, "应命中测试造的 3 条");
        assertEquals(8000.0, empmapper.selectById(e1.getId()).getEmpSalary(), 1e-6);
        assertEquals(8500.0, empmapper.selectById(e2.getId()).getEmpSalary(), 1e-6);
        assertEquals(8600.0, empmapper.selectById(e3.getId()).getEmpSalary(), 1e-6);
    }

    /** 只传下限 */
    @Test
    void testOnlyMinAge() {
        Emp young = seed("测试-22岁", 22, 7000.0);
        Emp old = seed("测试-40岁", 40, 7600.0);

        int rows = empmapper.batchIncreaseSalary(30, null, 8000.0, 500.0);
        System.out.println("只限 30 岁以上：更新了 " + rows + " 行");

        assertEquals(7000.0, empmapper.selectById(young.getId()).getEmpSalary(), 1e-6,
                "22 岁不满足 age >= 30");
        assertEquals(8100.0, empmapper.selectById(old.getId()).getEmpSalary(), 1e-6);
    }

    /** 只传上限 */
    @Test
    void testOnlyMaxAge() {
        Emp young = seed("测试-22岁", 22, 7000.0);
        Emp old = seed("测试-40岁", 40, 7600.0);

        int rows = empmapper.batchIncreaseSalary(null, 25, 8000.0, 500.0);
        System.out.println("只限 25 岁以下：更新了 " + rows + " 行");

        assertEquals(7500.0, empmapper.selectById(young.getId()).getEmpSalary(), 1e-6);
        assertEquals(7600.0, empmapper.selectById(old.getId()).getEmpSalary(), 1e-6,
                "40 岁不满足 age <= 25");
    }

    /** 造一条测试数据，返回带主键的实体 */
    private Emp seed(String name, int age, double salary) {
        Emp emp = new Emp(null, name, age, salary);
        empmapper.insert(emp);
        return emp;
    }
}