package com.example.mybatis_demo3;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.mybatis_demo3.bean.AgeGroupStat;
import com.example.mybatis_demo3.bean.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 实战题 2 的验收测试：任务 1~4。
 *
 * - @SpringBootTest：起 Spring 容器，拿到真正的 Empmapper（走 MP + XML）
 * - @Transactional：每个测试方法跑完自动回滚，造的数据和改动都不会留在库里
 * - properties 里打开 SQL 日志：控制台能看到真正执行的 SQL，复习时对着看最直观
 *
 * 跑法：mvn -o -Dtest=EmpSearchTests test
 */
@SpringBootTest(properties =
        "mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl")
@Transactional
class EmpSearchTests {

    @Autowired
    private Empmapper empmapper;

    // ==================== 任务 1 · 多条件动态查询 ====================

    /** 五个条件全 null：<where> 不输出 WHERE，等价于查全部 */
    @Test
    void testSearchAllNull() {
        List<Emp> all = empmapper.search(null, null, null, null, null);
        assertEquals(empmapper.selectCount(null).intValue(), all.size());
        // ORDER BY id 生效
        for (int i = 1; i < all.size(); i++) {
            assertTrue(all.get(i - 1).getId() < all.get(i).getId());
        }
    }

    /** 姓名模糊匹配 */
    @Test
    void testSearchByEmpName() {
        List<Emp> result = empmapper.search("张", null, null, null, null);
        long expect = empmapper.selectCount(Wrappers.<Emp>lambdaQuery().like(Emp::getEmpName, "张"));
        assertEquals(expect, result.size());
        result.forEach(e -> assertTrue(e.getEmpName().contains("张")));
    }

    /** 纯空格当作“不传”，不能拼出 LIKE '%   %' */
    @Test
    void testSearchBlankNameIgnored() {
        int all = empmapper.search(null, null, null, null, null).size();
        assertEquals(all, empmapper.search("   ", null, null, null, null).size());
    }

    /** 区间倒挂：BETWEEN 30 AND 20 天然空集，不报错 */
    @Test
    void testSearchReversedAgeRange() {
        assertTrue(empmapper.search(null, 30, 20, null, null).isEmpty());
        assertTrue(empmapper.search(null, null, null, 9000.0, 8000.0).isEmpty());
    }

    /** 只传下限：每条结果都要满足 */
    @Test
    void testSearchSingleSidedConditions() {
        List<Emp> result = empmapper.search(null, 28, null, 9000.0, null);
        assertFalse(result.isEmpty());
        result.forEach(e -> {
            assertTrue(e.getAge() >= 28);
            assertTrue(e.getEmpSalary() >= 9000.0);
        });
    }

    // ==================== 任务 2 · foreach 批量插入 ====================

    /** 一条 INSERT 插 3 条，id 必须回填 */
    @Test
    void testBatchInsert() {
        long before = empmapper.selectCount(null);

        List<Emp> list = Arrays.asList(
                new Emp(null, "批量-甲", 26, 8000.0),
                new Emp(null, "批量-乙", 27, 8100.0),
                new Emp(null, "批量-丙", 28, 8200.0)
        );
        int rows = empmapper.foreachInsert(list);

        assertEquals(3, rows);
        assertEquals(before + 3, empmapper.selectCount(null).longValue());
        list.forEach(e -> assertNotNull(e.getId(), "id 应被 useGeneratedKeys 回填"));
        assertNotNull(empmapper.selectById(list.get(0).getId()));
    }

    /** 空集合 / null：返回 0，一条 SQL 都不执行（日志里看不到 Preparing） */
    @Test
    void testBatchInsertEmpty() {
        long before = empmapper.selectCount(null);
        assertEquals(0, empmapper.foreachInsert(Collections.emptyList()));
        assertEquals(0, empmapper.foreachInsert(null));
        assertEquals(before, empmapper.selectCount(null).longValue());
    }

    /** age 为 null 能正常插进去（Integer 允许 null） */
    @Test
    void testBatchInsertNullAge() {
        Emp noAge = new Emp(null, "批量-无年龄", null, 7000.0);
        assertEquals(1, empmapper.foreachInsert(Collections.singletonList(noAge)));
        assertNotNull(noAge.getId());
        assertEquals(null, empmapper.selectById(noAge.getId()).getAge());
    }

    // ==================== 任务 3 · 年龄段统计 ====================

    /**
     * 边界数据 + 分组校验：
     * 造 24/25/34/35/40 五个卡在分段边界上的年龄，以及 1 条 age=null。
     */
    @Test
    void testStatByAgeGroup() {
        seedBoundary();

        double minSalary = 1000.0;
        List<AgeGroupStat> stats = empmapper.statByAgeGroup(minSalary);

        // ① 各段人数之和 == 满足条件的总人数（这条最狠：CASE WHEN / NULL 处理错了就对不上）
        long sum = stats.stream().mapToLong(AgeGroupStat::getCount).sum();
        assertEquals(expectCount(w -> w.ge(Emp::getEmpSalary, minSalary)), sum);

        // ② 每段的 max >= avg >= min，且 count 一定 > 0（人数为 0 的段不返回）
        stats.forEach(s -> {
            assertTrue(s.getCount() > 0);
            assertTrue(s.getMaxSalary() >= s.getAvgSalary());
            assertTrue(s.getAvgSalary() >= s.getMinSalary());
        });

        // ③ 分成三段的判定结果要和用 Wrapper 单独算的一致
        assertEquals(expectCount(w -> w.lt(Emp::getAge, 25).ge(Emp::getEmpSalary, minSalary)),
                countOf(stats, "青年"));
        assertEquals(expectCount(w -> w.between(Emp::getAge, 25, 34).ge(Emp::getEmpSalary, minSalary)),
                countOf(stats, "中坚"));
        assertEquals(expectCount(w -> w.ge(Emp::getAge, 35).ge(Emp::getEmpSalary, minSalary)),
                countOf(stats, "资深"));

        // ④ 造的那条 age=null 没有被算进任何一段：
        //    总和只等于「age 非空」的人数，而库里确实存在 age 为空的人
        long nullAgeCount = empmapper.selectCount(Wrappers.<Emp>lambdaQuery()
                .isNull(Emp::getAge)
                .ge(Emp::getEmpSalary, minSalary));
        assertTrue(nullAgeCount >= 1, "seedBoundary 里造了一条 age=null");
        assertEquals(sum, empmapper.selectCount(Wrappers.<Emp>lambdaQuery()
                .isNotNull(Emp::getAge)
                .ge(Emp::getEmpSalary, minSalary)).longValue(),
                "各段人数之和只能等于 age 非空的人数，null 年龄不能进任何一段");

        stats.forEach(System.out::println);
    }

    /** minSalary 不传：统计全部（age 非空）的人 */
    @Test
    void testStatByAgeGroupWithoutSalaryFilter() {
        List<AgeGroupStat> stats = empmapper.statByAgeGroup(null);
        assertEquals(expectCount(w -> {
        }), stats.stream().mapToLong(AgeGroupStat::getCount).sum());
    }

    // ==================== 任务 4 · TopN + 排序白名单 ====================

    /** 按薪资倒序，同薪按 id 升序（造两条同薪数据验证 tie-break） */
    @Test
    void testTopNBySalary() {
        Emp same1 = new Emp(null, "同薪-1", 30, 9000.0);
        Emp same2 = new Emp(null, "同薪-2", 31, 9000.0);
        empmapper.foreachInsert(Arrays.asList(same1, same2));

        List<Emp> top = empmapper.topN("salary", 5);
        assertEquals(5, top.size());
        for (int i = 1; i < top.size(); i++) {
            assertTrue(top.get(i - 1).getEmpSalary() >= top.get(i).getEmpSalary());
            if (top.get(i - 1).getEmpSalary() == top.get(i).getEmpSalary()) {
                assertTrue(top.get(i - 1).getId() < top.get(i).getId());
            }
        }
    }

    /** 大小写/空格不敏感；age 倒序、name 正序 */
    @Test
    void testTopNByAgeAndName() {
        List<Emp> byAge = empmapper.topN("  AGE  ", 4);
        assertEquals(4, byAge.size());
        for (int i = 1; i < byAge.size(); i++) {
            assertTrue(byAge.get(i - 1).getAge() >= byAge.get(i).getAge());
        }

        List<Emp> byName = empmapper.topN("name", 4);
        for (int i = 1; i < byName.size(); i++) {
            assertTrue(byName.get(i - 1).getEmpName().compareTo(byName.get(i).getEmpName()) <= 0);
        }
    }

    /** 注入字符串：不报错、走默认 id 排序、表还在 */
    @Test
    void testTopNInjectionSafe() {
        List<Emp> result = empmapper.topN("emp_salary desc; drop table t_emp;--", 5);

        assertEquals(5, result.size());
        for (int i = 1; i < result.size(); i++) {
            assertTrue(result.get(i - 1).getId() < result.get(i).getId(), "应回落到 id 升序");
        }
        // 表还在
        assertTrue(empmapper.selectCount(null) > 0);
    }

    /** limit 边界：null 按 10，<=0 返回空集合 */
    @Test
    void testTopNLimitBoundary() {
        assertEquals(10, empmapper.topN(null, null).size());
        assertTrue(empmapper.topN("salary", 0).isEmpty());
        assertTrue(empmapper.topN("salary", -5).isEmpty());
    }

    // ==================== 工具方法 ====================

    /** 造任务 3 需要的边界数据：24/25/34/35/40 岁各一条，再加一条 age=null */
    private void seedBoundary() {
        double salary = 5000.0;
        empmapper.foreachInsert(Arrays.asList(
                new Emp(null, "边界-24", 24, salary),
                new Emp(null, "边界-25", 25, salary),
                new Emp(null, "边界-34", 34, salary),
                new Emp(null, "边界-35", 35, salary),
                new Emp(null, "边界-40", 40, salary),
                new Emp(null, "边界-无年龄", null, salary)
        ));
    }

    /** age 非空 + 额外条件的人数 */
    private long expectCount(Consumer<LambdaQueryWrapper<Emp>> extra) {
        LambdaQueryWrapper<Emp> w = Wrappers.lambdaQuery();
        w.isNotNull(Emp::getAge);
        extra.accept(w);
        return empmapper.selectCount(w);
    }

    private long countOf(List<AgeGroupStat> stats, String ageGroup) {
        return stats.stream()
                .filter(s -> ageGroup.equals(s.getAgeGroup()))
                .mapToLong(AgeGroupStat::getCount)
                .sum();
    }
}