import request from './request'
//调用后端的接口合集
// 用户认证
export const login = (data) => request.post('/api/login', null, { params: data })
export const logout = () => request.post('/api/logout')

// 无人机 CRUD
export const getUavList = (params) => request.get('/api/uav/list', { params })
export const getUavById = (id) => request.get(`/api/uav/${id}`)
export const createUav = (data) => request.post('/api/uav', data)
export const updateUav = (id, data) => request.put(`/api/uav/${id}`, data)
export const deleteUav = (id) => request.delete(`/api/uav/${id}`)

// AI 智能生成
export const aiGenerate = (model) => request.get('/api/uav/ai-generate', { params: { model } })
