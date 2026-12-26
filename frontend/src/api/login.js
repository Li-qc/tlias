import {request} from '@/utils/request'

export const loginApi = async (data) => request.post('/login',data)