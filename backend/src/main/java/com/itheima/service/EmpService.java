package com.itheima.service;

import com.itheima.pojo.Emp;
import com.itheima.pojo.EmpQueryParam;
import com.itheima.pojo.LoginInfo;
import com.itheima.pojo.PageResult;

import java.util.List;

public interface EmpService {
//    /**
//     *分页查询
//     * @param page  页码
//     * @param pageSize  每页记录数
//     */
//    PageResult<Emp> page(Integer page, Integer pageSize , String name, Integer gender, LocalDateTime begin, LocalDateTime end);

    /**
     *分页查询
     */
    PageResult<Emp> page(EmpQueryParam empQueryParam);

    /**
     *新增员工
     */
    void save(Emp emp);

    /**
     *批量删除员工
     */
    void delete(List<Integer> ids);

    /**
     * 根据id查询员工
     *
     * @return
     */
    Emp getInfo(Integer id);

    /**
     * 修改员工
     */
    void update(Emp emp);

    /**
     * 查询所有的员工
     */
    List<Emp> list();

    /**
     * 员工登录
     */
    LoginInfo login(Emp emp);
}
