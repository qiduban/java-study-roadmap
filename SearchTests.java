package com.example.mybatis_demo3;

import com.example.mybatis_demo3.bean.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * search(5 个 @Param 参数) 自定义动态 SQL 验证。
 *
 * 参数顺序：empName, minAge, maxAge, minSalary, maxSalary
 * null 表示这个条件不传；五个全 null 等价于查全部。
 *
 * @Transactional 保证每个测试方法跑完自动回滚，不会污染 t_emp。
 */
@SpringBootTest(properties =
        "mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl")
@Transactional
class SearchTests {

    @Autowired
    private Empmapper empmapper;

    /** 五个条件全 null：不带 WHERE，查全部 */
    @Test
    void testAllNullReturnsAll() {
        seed("查询-甲", 22, 7000.0);
        seed("查询-乙", 28, 7500.0);
        seed("查询-丙", 40, 9000.0);

        List<Emp> list = empmapper.search(null, null, null, null, null);

        assertTrue(list.size() >= 3, "全空条件应查出全部，至少包含造的 3 条");
        assertTrue(list.stream().anyMatch(e -> "查询-甲".equals(e.getEmpName())));
    }

    /** empName 模糊匹配 + 空串应按“没传”处理 */
    @Test
    void testNameLike() {
        seed("查询-张三", 22, 7000.0);
        seed("查询-张四", 28, 7500.0);
        seed("查询-李五", 40, 9000.0);

        List<Emp> list = empmapper.search("张", null, null, null, null);

        assertTrue(list.size() >= 2);
        assertTrue(list.stream().anyMatch(e -> "查询-张三".equals(e.getEmpName())));
        assertTrue(list.stream().anyMatch(e -> "查询-张四".equals(e.getEmpName())));
        assertFalse(list.stream().anyMatch(e -> "查询-李五".equals(e.getEmpName())));

        int all = empmapper.search(null, null, null, null, null).size();
        int emptyName = empmapper.search("", null, null, null, null).size();
        assertEquals(all, emptyName, "空串不应产生 LIKE '%%' 条件");
    }

    /** 年龄上下限都传 -> BETWEEN */
    @Test
    void testAgeBetween() {
        seed("查询-22岁", 22, 7000.0);
        seed("查询-28岁", 28, 7500.0);
        seed("查询-40岁", 40, 9000.0);

        List<Emp> list = empmapper.search(null, 20, 30, null, null);

        assertTrue(list.stream().anyMatch(e -> e.getAge() == 22));
        assertTrue(list.stream().anyMatch(e -> e.getAge() == 28));
        assertFalse(list.stream().anyMatch(e -> e.getAge() == 40));
    }

    /** 只传年龄下限 */
    @Test
    void testOnlyMinAge() {
        seed("查询-22岁", 22, 7000.0);
        seed("查询-40岁", 40, 9000.0);

        List<Emp> list = empmapper.search(null, 30, null, null, null);

        assertFalse(list.stream().anyMatch(e -> e.getAge() == 22));
        assertTrue(list.stream().anyMatch(e -> e.getAge() == 40));
    }

    /** 只传年龄上限 */
    @Test
    void testOnlyMaxAge() {
        seed("查询-22岁", 22, 7000.0);
        seed("查询-40岁", 40, 9000.0);

        List<Emp> list = empmapper.search(null, null, 25, null, null);

        assertTrue(list.stream().anyMatch(e -> e.getAge() == 22));
        assertFalse(list.stream().anyMatch(e -> e.getAge() == 40));
    }

    /** 薪资区间，且与姓名、年龄组合 */
    @Test
    void testSalaryAndCombined() {
        seed("查询-组合甲", 25, 6000.0);
        seed("查询-组合乙", 27, 8000.0);
        seed("查询-组合丙", 29, 12000.0);

        List<Emp> list = empmapper.search(null, null, null, 6000.0, 9000.0);

        assertTrue(list.stream().anyMatch(e -> "查询-组合甲".equals(e.getEmpName())));
        assertTrue(list.stream().anyMatch(e -> "查询-组合乙".equals(e.getEmpName())));
        assertFalse(list.stream().anyMatch(e -> "查询-组合丙".equals(e.getEmpName())));

        list = empmapper.search("组合", 26, 28, 6000.0, 9000.0);

        assertEquals(1, list.size());
        assertEquals("查询-组合乙", list.get(0).getEmpName());
    }

    private Emp seed(String name, int age, double salary) {
        Emp emp = new Emp(null, name, age, salary);
        empmapper.insert(emp);
        return emp;
    }
}
