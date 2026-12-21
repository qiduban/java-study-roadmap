package com.example.mybatis_demo3;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.junit.jupiter.api.Test;

/**
 * 雪花算法（Snowflake）演示：生成 ID 并拆解其二进制结构。
 * 不加载 Spring 上下文，纯工具类调用，可快速运行。
 */
class SnowflakeDemoTests {

    @Test
    void generateAndDecompose() {
        // 1. 连续生成 5 个 ID
        System.out.println("===== 连续生成的雪花 ID =====");
        for (int i = 0; i < 5; i++) {
            System.out.println(IdWorker.getId());
        }

        // 2. 拆解二进制结构
        long id = IdWorker.getId();
        System.out.println("\n===== 结构拆解 =====");
        System.out.println("十进制: " + id);
        String bin = String.format("%64s", Long.toBinaryString(id)).replace(' ', '0');
        System.out.println("二进制(64位): " + bin);

        // 3. 按位反推各组成部分
        // MyBatis-Plus Sequence 结构: 1位符号 | 41位时间戳 | 5位数据中心 | 5位机器 | 12位序列
        long twepoch = 1288834974657L; // MyBatis-Plus 起始纪元: 2010-11-04
        long timestamp = (id >> 22) + twepoch;
        long datacenterId = (id >> 17) & 0x1F;
        long workerId = (id >> 12) & 0x1F;
        long sequence = id & 0xFFF;

        System.out.println("时间戳部分 -> 实际生成时间: " + new java.util.Date(timestamp));
        System.out.println("数据中心ID: " + datacenterId);
        System.out.println("机器ID: " + workerId);
        System.out.println("毫秒内序列号: " + sequence);

        // 4. 观察同一毫秒内序列号递增
        System.out.println("\n===== 连续 3 个 ID 的序列号部分 =====");
        long a = IdWorker.getId(), b = IdWorker.getId(), c = IdWorker.getId();
        System.out.println("序列号: " + (a & 0xFFF) + " -> " + (b & 0xFFF) + " -> " + (c & 0xFFF));
    }
}
