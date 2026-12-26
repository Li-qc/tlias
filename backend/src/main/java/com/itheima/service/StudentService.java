package com.itheima.service;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.Student;
import com.itheima.pojo.StudentQueryParam;

import java.util.List;

public interface StudentService {
    /**
     * 条件分页查询
     */
    PageResult<Student> page(StudentQueryParam studentQueryParam);

    /**
     * 新增员工
     */
    void save(Student student);

    /**
     * 根据ID查询学生
     */
    Student getInfo(Integer id);

    /**
     * 修改学生
     */
    void update(Student student);

    /**
     * 批量删除学员信息
     */
    void delete(List<Integer> ids);

    /**
     * 违纪处理
     */
    void violationHandle(Integer id, Integer score);
}
