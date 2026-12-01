package com.example.demo.bean;

/**
 * 员工实体类 —— 对应数据库表：mybatis-example.t_emp
 *
 * 【知识点】实体类(JavaBean) <-> 数据表的映射关系：
 *   1. 类名 Emp          <-> 表名 t_emp：两者不必同名，由 Mapper 里的 SQL 建立关联；
 *   2. 属性名 empName     <-> 列名 emp_name：下划线命名转换成驼峰命名，
 *      可通过 configuration.map-underscore-to-camel-case=true 自动完成，或用 resultMap 手动映射；
 *   3. 属性类型           <-> 列类型：int -> Integer、char -> String、double -> Double；
 *   4. MyBatis 通过“反射 + 无参构造”创建对象，再调用 setter 赋值，所以必须提供无参构造和 getter/setter。
 */
public class Emp {

    /** 【知识点】主键列 id：int NOT NULL AUTO_INCREMENT -> Integer（包装类型可避免默认值 0 的歧义） */
    private Integer id;

    /** 【知识点】emp_name char(100) -> String；emp_name 转驼峰即 empName */
    private String empName;

    /** 【知识点】age int -> Integer；包装类型可表示 NULL，动态 SQL 中也便于用 != null 判断 */
    private Integer age;

    /** 【知识点】emp_salary double(10,5) -> Double */
    private Double empSalary;

    /** 【知识点】MyBatis 反射实例化实体时，必须有无参构造方法 */
    public Emp() {
    }

    public Emp(Integer id, String empName, Integer age, Double empSalary) {
        this.id = id;
        this.empName = empName;
        this.age = age;
        this.empSalary = empSalary;
    }

    // ===== 以下 getter/setter 供 MyBatis 通过反射读写属性，也供业务代码使用 =====

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getEmpName() {
        return empName;
    }

    public void setEmpName(String empName) {
        this.empName = empName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Double getEmpSalary() {
        return empSalary;
    }

    public void setEmpSalary(Double empSalary) {
        this.empSalary = empSalary;
    }

    @Override
    public String toString() {
        return "Emp{" +
                "id=" + id +
                ", empName='" + empName + '\'' +
                ", age=" + age +
                ", empSalary=" + empSalary +
                '}';
    }
}
