package com.itheima.mapper;

import com.itheima.pojo.Student;
import com.itheima.pojo.StudentQueryParam;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    /**
     * 条件分页查询
     */
    List<Student> list(StudentQueryParam studentQueryParam);

    /**
     * 新增学生
     */
    @Insert("insert into student(name, no, gender, phone, id_card, is_college, address, degree, graduation_date, clazz_id, create_time, update_time) " +
            "values(#{name}, #{no}, #{gender}, #{phone}, #{idCard}, #{isCollege}, #{address}, #{degree}, #{graduationDate}, #{clazzId}, #{createTime}, #{updateTime})")
    void insert(Student student);

    /**
     * 根据ID查询学生
     */
    @Select("select * from student where id = #{id}")
    Student getById(Integer id);

    /**
     * 修改学生
     */
    void update(Student student);

    /**
     * 批量删除学员信息
     */
    void deleteByIds(List<Integer> ids);

    /**
     * 违纪处理
     */
    void updateViolation(Integer id, Integer score);

    /**
     * 统计学生学历信息
     */
    List<Map<String, Object>> countStudentDegreeData();

    /**
     * 统计班级人数
     */
    List<Map<String, Object>> studentCountData();
}
