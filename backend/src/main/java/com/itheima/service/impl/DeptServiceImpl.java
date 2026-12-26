package com.itheima.service.impl;

import com.itheima.mapper.DeptMapper;
import com.itheima.pojo.Dept;
import com.itheima.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeptServiceImpl implements DeptService {
    @Autowired
    private DeptMapper deptMapper;
    /**
     *查询所有部门
     */
    @Override
    public List<Dept> findAll(){
       return deptMapper.findAll();
    }

    /**
     * 根据id删除部门
     */
    @Override
    public void deleteById(Integer id){
        if(deptMapper.countEmpById(id) > 0)
            throw new RuntimeException("部门下有员工，不能删除");
        deptMapper.deleteById(id);
    }

    /**
     * 新增部门
     */
    @Override
    public void add(Dept dept) {
        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());

        deptMapper.insert(dept);
    }

    /**
     * 根据ID查询部门
     */
    @Override
    public Dept getInfo(Integer id) {
        return deptMapper.getById(id);
    }

    /**
     * 修改部门
     */
    @Override
    public void update(Dept dept) {
        dept.setUpdateTime(LocalDateTime.now());

        deptMapper.update(dept);
    }
}
