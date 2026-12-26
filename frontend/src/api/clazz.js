import request from '@/utils/request'

// 查询班级列表
export const queryPageClazzApi = (name,begin,end,page,pageSize) => 
    request.get(`/clazzs?name=${name}&begin=${begin}&end=${end}&page=${page}&pageSize=${pageSize}`)

// 查询全部员工
export const queryAllEmpApi = () => request.get(`/emps/list`)

// 新增班级
export const addClazzApi = (clazz) => request.post('/clazzs',clazz)

// 根据id查询班级
export const queryByIdClazzApi = (id) => request.get(`/clazzs/${id}`)

// 修改班级
export const updateClazzApi = (clazz) => request.put(`/clazzs`,clazz)

// 删除班级
export const deleteClazzApi = (id) => request.delete(`/clazzs/${id}`)
