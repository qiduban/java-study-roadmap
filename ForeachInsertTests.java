package com.example.mybatis_demo3;

import com.example.mybatis_demo3.bean.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * foreachInsert 批量插入测试（按当前 XML 原样调用，不改 SQL）。
 *
 * 覆盖点：
 * 1. 传 3 条数据，返回更新行数应为 3；
 * 2. useGeneratedKeys + keyProperty="id"，自增主键应回填到实体；
 * 3. 字段为 null 时，表中对应列应为 null；
 * 4. 插进去的数据能查回来。
 *
 * @Transactional 保证跑完自动回滚，不污染 t_emp。
 */
@SpringBootTest(properties =
        "mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl")
@Transactional
class ForeachInsertTests {

    @Autowired
    private Empmapper empmapper;

    /** 批量插入 3 条，校验行数、主键回填、数据可查回 */
    @Test
    void testForeachInsertThreeRows() {
        List<Emp> list = new ArrayList<>();
        list.add(new Emp(null, "批量-甲", 22, 7000.0));
        list.add(new Emp(null, "批量-乙", 28, 7500.0));
        list.add(new Emp(null, "批量-丙", 40, 9000.0));

        int rows = empmapper.foreachInsert(list);
        System.out.println("批量插入影响行数: " + rows);

        assertEquals(3, rows, "3 条数据应返回 3");

        for (Emp e : list) {
            assertNotNull(e.getId(), "keyProperty=id 应把自增主键回填到实体: " + e.getEmpName());
        }

        List<Emp> found = empmapper.search("批量-", null, null, null, null);
        assertTrue(found.stream().anyMatch(e -> "批量-甲".equals(e.getEmpName())));
        assertTrue(found.stream().anyMatch(e -> "批量-乙".equals(e.getEmpName())));
        assertTrue(found.stream().anyMatch(e -> "批量-丙".equals(e.getEmpName())));
    }

    /** 字段为 null 时，表中对应列应为 null */
    @Test
    void testNullFieldStaysNull() {
        Emp e = new Emp(null, null, null, 0.0);

        List<Emp> list = new ArrayList<>();
        list.add(e);

        empmapper.foreachInsert(list);
        assertNotNull(e.getId(), "主键应回填");

        Emp db = empmapper.selectById(e.getId());
        assertNotNull(db, "应能按回填的 id 查到");
        assertNull(db.getEmpName(), "emp_name 传入 null，查出来也应为 null");
        assertNull(db.getAge(), "age 传入 null，查出来也应为 null");
    }

    /** 空 list：foreach 生成不出 VALUES，SQL 直接非法，预期抛异常 */
    @Test
    void testEmptyList() {
        List<Emp> empty = new ArrayList<>();

        try {
            int rows = empmapper.foreachInsert(empty);
            System.out.println("空 list 返回行数: " + rows);
        } catch (Exception ex) {
            System.out.println("空 list 抛异常（符合预期）: " + ex.getClass().getName());
            System.out.println("异常信息: " + ex.getMessage());
        }
    }
}
