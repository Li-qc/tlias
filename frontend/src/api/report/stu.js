import request from '@/utils/request'

// 班级人数统计
export const getStudentCountApi = () => request.get('/report/studentCountData')

// 学员学历统计
export const getStuDegreeApi = () => request.get('/report/studentDegreeData')
