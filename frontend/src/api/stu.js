import request from '@/utils/request'

// 搜索所有班级
export const queryAllClazzApi = () => request.get('/clazzs/list')

// 搜索学员表单
export const queryStuApi = (name, degree, clazzId, page, pageSize) => request.get(`/students?name=${name}&degree=${degree}&clazzId=${clazzId}&page=${page}&pageSize=${pageSize}`)

// 新增学员
export const addStuApi = (stu) => request.post('/students', stu)

// 根据id查询学员
export const queryStuByIdApi = (id) => request.get(`/students/${id}`)

// 修改学员
export const updateStuApi = (stu) => request.put('/students', stu)

// 删除学员
export const deleteStuApi = (ids) => request.delete(`/students/${ids}`)

// 违纪处理
export const handleViolationApi = (id, score) => request.put(`/students/violation/${id}/${score}`)
