package com.itheima.controller;

import com.itheima.anno.Log;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Result;
import com.itheima.pojo.Student;
import com.itheima.pojo.StudentQueryParam;
import com.itheima.service.StudentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学员Controller
 */
@Slf4j
@RequestMapping("/students")
@RestController
public class StudentController {

    @Autowired
    private StudentService studentService;

    /**
     * 条件分页查询
     */
    @GetMapping
    public Result page(StudentQueryParam studentQueryParam){
        log.info("分页查询结果：{}",studentQueryParam);
        PageResult<Student> pageResult =studentService.page(studentQueryParam);
        return Result.success(pageResult);
    }

    /**
     * 新增学生
     */
    @Log
    @PostMapping
    public Result save(@RequestBody Student student){
        log.info("新增学生：{}",student);
        studentService.save(student);
        return Result.success();
    }

    /**
     * 根据ID查询学生
     */
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id){
        log.info("根据ID查询学生：{}",id);
        Student student = studentService.getInfo(id);
        return Result.success(student);
    }

    /**
     * 修改学生
     */
    @Log
    @PutMapping
    public Result update(@RequestBody Student student){
        log.info("修改学生：{}",student);
        studentService.update(student);
        return Result.success();
    }

    /**
     * 批量删除学员信息
     */
    @Log
    @DeleteMapping("/{ids}")
    public Result delete(@PathVariable List<Integer> ids){
        log.info("批量删除学员信息：{}",ids);
        studentService.delete(ids);
        return Result.success();
    }

    /**
     * 违纪处理
     */
    @Log
    @PutMapping("/violation/{id}/{score}")
    public Result violationHandle(@PathVariable Integer id,@PathVariable Integer score){
        studentService.violationHandle(id, score);
        return Result.success();
    }


}
