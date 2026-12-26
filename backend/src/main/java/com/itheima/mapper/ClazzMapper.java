package com.itheima.mapper;

import com.itheima.pojo.Clazz;
import com.itheima.pojo.ClazzQueryParam;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClazzMapper {
    /**
     * 条件分页查询
     */
    List<Clazz> list(ClazzQueryParam clazzQueryParam);

    /**
     * 查询全部班级
     */
    @Select("select * from clazz")
    List<Clazz> findAll();

    /**
     * 添加班级
     */
    @Insert("insert into clazz (name, room, begin_date, end_date, master_id, subject, create_time, update_time) " +
            "values (#{name}, #{room}, #{beginDate}, #{endDate}, #{masterId}, #{subject}, #{createTime}, #{updateTime});")
    void insert(Clazz clazz);

    /**
     * 根据ID查询班级
     */
    @Select("select * from clazz where id = #{id}")
    Clazz getById(Integer id);

    /**
     * 根据id修改班级信息
     */
    void update(Clazz clazz);

    /**
     * 根据id删除班级
     */
    @Delete("delete from clazz where id = #{id}")
    void delete(Integer id);

    /**
     * 根据班级id查询学生数量
     */
    @Select("select count(*) from student where clazz_id = #{id}")
    int countStudentsByClazzId(Integer id);
}
