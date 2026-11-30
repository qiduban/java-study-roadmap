package com.qiduban.base.jdbc;

import com.alibaba.druid.pool.DruidDataSource;
import org.junit.Test;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

public class JDBCOperationTest_Druid_H {
/*
硬编码:将连接池的配置信息和aVa代码構合在一起。
1、创建DruidDataSource接池对象。
2、设置连接池的配置信息【必须|非必须】
3、通过连接池获取连接对象
4、回收连接【不是释放连接，而是将连接归还给连接池，给其他线程进行复用】
    */
    @Test
    public void testQuerySingleRowAndCol() throws Exception {
        String url = "jdbc:mysql://127.0.0.1:3307/lyt";
        // 创建druiddatabase对象
        DruidDataSource druidDataSource = new DruidDataSource();

        // 配置必要的连接信息
        druidDataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        druidDataSource.setUrl(url);
        druidDataSource.setUsername("root");
        druidDataSource.setPassword("123456");

        // 非必要连接信息
        druidDataSource.setInitialSize(10);
        druidDataSource.setMaxActive(20);

        //链接连接池
        Connection connection = druidDataSource.getConnection();

        PreparedStatement preparedStatement = connection.prepareStatement(
                "select id, name, salary from employee where name = ?");
        // 测试不读 System.in（IDEA 的测试运行控制台只读，没法输入），直接写死已知存在的姓名
        preparedStatement.setString(1, "王梦燊");
        ResultSet resultSet = preparedStatement.executeQuery();
        TablePrinter.print(resultSet);

        resultSet.close();
        preparedStatement.close();
        connection.close();
    }

    @Test
    public void testInsert() throws Exception{
        String url = "jdbc:mysql://127.0.0.1:3307/lyt";
        Connection connection = DriverManager.getConnection(url, "root", "123456");
        PreparedStatement ps = connection.prepareStatement(
                "insert into employee\n" +
                        "    (name, first_name, last_name, email, department, dept_id, manager_id, salary, commission, age, cretime)\n" +
                        "values\n" +
                        "    (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)\n");
        ps.setString(1, "张三");
        ps.setString(2, "三");
        ps.setString(3, "张");
        ps.setString(4, "zhangsan@example.com");
        ps.setString(5, "IT_PROG");                 // enum 直接传字符串
        ps.setInt(6, 1);                            // dept_id 必须是 department 表里存在的值
        ps.setNull(7, Types.INTEGER);               // manager_id 可空
        ps.setBigDecimal(8, new BigDecimal("8000.00"));  // 金额用 BigDecimal
        ps.setNull(9, Types.DECIMAL);               // commission 可空
        ps.setInt(10, 28);
        ps.setTimestamp(11, Timestamp.valueOf(LocalDateTime.now()));
        int result = ps.executeUpdate();
        if (result == 1){
            System.out.println("成功:)");
        }else {
            System.out.println("失败:(");
        }
        ps.close();
        connection.close();

    };

    @Test
    public void testUpdate() throws Exception{
        String url = "jdbc:mysql://127.0.0.1:3307/lyt";
        Connection connection = DriverManager.getConnection(url, "root", "123456");
        PreparedStatement ps = connection.prepareStatement(
                "update employee set email = ?, department = ?, dept_id = ?, manager_id = ?, salary = ?, commission = ?, age = ?, cretime = ? where id = ?"
        );
        ps.setString(1, "zhangsan@example.com");
        ps.setString(2, "IT_PROG");
        ps.setInt(3, 1);
        ps.setNull(4, Types.INTEGER);
        ps.setBigDecimal(5, new BigDecimal("9000.00"));
        ps.setNull(6, Types.DECIMAL);
        ps.setInt(7, 29);
        ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
        ps.setInt(9, 156);
        int result = ps.executeUpdate();
        if(result == 1){
            System.out.println("成功:)");
        }else{
            System.out.println("失败:(");
        }
    };

    @Test
    public void testDelete() throws Exception{
        String url = "jdbc:mysql://127.0.0.1:3307/lyt";
        Connection connection = DriverManager.getConnection(url, "root", "123456");
        PreparedStatement ps = connection.prepareStatement(
                "delete from employee where name = ?"
        );
        // 删除 testInsert 造出来的测试数据；想按 id 删就把 where 换成 id = ?
        ps.setString(1, "张三");
        int result = ps.executeUpdate();   // 删除的行数，0 表示没匹配到，不代表出错
        if (result > 0){
            System.out.println("成功:) 删除了 " + result + " 行");
        }else {
            System.out.println("没有匹配的记录");
        }
        ps.close();
        connection.close();
    };
}