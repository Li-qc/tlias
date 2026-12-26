package com.itheima.mapper;

import com.itheima.pojo.LogQueryParam;
import com.itheima.pojo.OperateLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;

import java.util.List;

@Mapper
public interface LogMapper {
    /**
     * 分页查询操作日志
     */
    @Select("select op.*,emp.name operateEmpName from operate_log op left join emp on op.operate_emp_id=emp.id")
    List<OperateLog> list(LogQueryParam logQueryParam);
}
