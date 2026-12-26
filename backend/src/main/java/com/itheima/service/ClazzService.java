package com.itheima.service;

import com.itheima.pojo.Clazz;
import com.itheima.pojo.ClazzQueryParam;
import com.itheima.pojo.PageResult;

import java.util.List;

public interface ClazzService {
    /**
     * 条件分页查询
     */
    PageResult<Clazz> page(ClazzQueryParam clazzQueryParam);

    /**
     * 查询全部班级
     */
    List<Clazz> findAll();

    /**
     * 添加班级
     */
    void save(Clazz clazz);

    /**
     * 根据ID查询班级
     */
    Clazz getInfo(Integer id);

    /**
     * 根据id修改班级信息
     */
    void update(Clazz clazz);

    /**
     * 根据id删除班级
     */
    void delete(Integer id);
}
