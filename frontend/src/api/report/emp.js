import request from '@/utils/request'

// 员工职位统计
export const getPositionEmpApi = () => request.get('/report/empJobData')

// 员工性别统计
export const getGenderEmpApi = () => request.get('/report/empGenderData')