package com.itheima.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.mapper.EmpExprMapper;
import com.itheima.mapper.EmpMapper;
import com.itheima.pojo.*;
import com.itheima.service.EmpLogService;
import com.itheima.service.EmpService;
import com.itheima.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {
    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExprMapper empExprMapper;
    @Autowired
    private EmpLogService empLogService;

//    /**
//     *原始分页查询
//     * @param page  页码
//     * @param pageSize  每页记录数
//     */
//    @Override
//    public PageResult<Emp> page(Integer page, Integer pageSize) {
//
//        //1.调用Mapper接口，查询总记录数
//        Long total = empMapper.count();
//        //2.调用Mapper接口，查询结果列表
//        Integer start = (page - 1)*pageSize;
//        List<Emp> rows = empMapper.list(start, pageSize);
//        //3.封装结果PageResult
//        return new PageResult<Emp>(total,rows);
//    }

//        @Override
//    public PageResult<Emp> page(Integer page, Integer pageSize , String name, Integer gender, LocalDateTime begin, LocalDateTime end) {
//            //1.设置分页参数（PageHelper）
//            PageHelper.startPage(page,pageSize);
//
//            //2.执行查询
//            List<Emp> empList = empMapper.list(name, gender, begin, end);
//
//            //3.解析查询结果，并封装
//            Page<Emp> p = (Page<Emp>) empList;
//            return new PageResult<Emp>(p.getTotal(),p.getResult());
//        }

    @Override
    public PageResult<Emp> page(EmpQueryParam empQueryParam) {
        //1.设置分页参数（PageHelper）
        PageHelper.startPage(empQueryParam.getPage(),empQueryParam.getPageSize());

        //2.执行查询
        List<Emp> empList = empMapper.list (empQueryParam);

        //3.解析查询结果，并封装
        Page<Emp> p = (Page<Emp>) empList;
        return new PageResult<Emp>(p.getTotal(),p.getResult());
    }

    /**
     * 新增员工
     */
    @Transactional(rollbackFor = { Exception.class })  //事务管理
    @Override
    public void save(Emp emp) {
        try {
            //1.保存员工基本信息
            emp.setCreateTime(LocalDateTime.now());
            emp.setUpdateTime(LocalDateTime.now());
            empMapper.insert(emp);


            //2.保存员工工作经历信息
            List<EmpExpr> exprList = emp.getExprList();
            if(!CollectionUtils.isEmpty(exprList)){
                //遍历集合，为empID赋值
                exprList.forEach(empExpr -> {
                            empExpr.setEmpId(emp.getId());
                });
                empExprMapper.insertBatch(exprList);
            }
        } finally {
            //3.记录操作日志
            EmpLog empLog = new EmpLog(null,LocalDateTime.now(),"新增员工" + emp);
            empLogService.insertLog(empLog);
        }

    }

    /**
     *批量删除员工
     */
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void delete(List<Integer> ids) {
        //1.批量删除员工基本信息
        empMapper.deleteByIds(ids);
        //2.批量删除员工工作经历
        empExprMapper.deleteByEmpIds(ids);
    }

    /**
     * 根据id查询员工
     */
    @Override
    public Emp getInfo(Integer id) {

        return empMapper.getById(id);
    }

    /**
     * 修改员工
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Emp emp) {
        //1.根据id修改员工基本信息
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.updateById(emp);

        //2.根据id修改员工工作经历
        //2.1先根据id删除原有的员工工作经历
        empExprMapper.deleteByEmpIds(Arrays.asList(emp.getId()));
        //2.2再重新添加新的全部工作经历
        List<EmpExpr> exprList = emp.getExprList();
        if(!CollectionUtils.isEmpty(exprList)){
            exprList.forEach(empExpr -> empExpr.setEmpId(emp.getId())); //为empId赋值
            empExprMapper.insertBatch(exprList);
        }
    }

    /**
     * 查询所有的员工
     */
    @Override
    public List<Emp> list() {
        return empMapper.findAll();
    }

    /**
     * 员工登录
     */
    @Override
    public LoginInfo login(Emp emp) {
        Emp e = empMapper.selectByUsernameAndPassword(emp);

        //判断是否存在该员工
        if(e != null){
            log.info("登录成功，员工信息：{}",e);

            //生成JWT令牌
            Map<String,Object> claims = new HashMap<>();
            claims.put("id",e.getId());
            claims.put("username",e.getUsername());
            String jwt = JwtUtils.generateJwt(claims);

            return new LoginInfo(e.getId(),e.getUsername(),e.getName(),jwt);
        }
        return null;
    }
}
