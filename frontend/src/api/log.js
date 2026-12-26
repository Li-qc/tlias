import request from '@/utils/request'

// 获取日志列表
export const queryLogApi = (page, pageSize) => request.get(`/log/page?page=${page}&pageSize=${pageSize}`)