package com.example.mybatis_demo2.bean;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface Empmapper {

    int insert(Emp emp);

    int deleteById(Integer id);

    int update(Emp emp);

    Emp selectById(Integer id);

    List<Emp> selectAll();
}