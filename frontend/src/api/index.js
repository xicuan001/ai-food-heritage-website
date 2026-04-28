import request from './request'

export const loginApi = (payload) => request.post('/api/auth/login', payload)
export const registerApi = (payload) => request.post('/api/auth/register', payload)
export const getCurrentUser = () => request.get('/api/auth/me')
export const updateProfileApi = (payload) => request.put('/api/user/profile', payload)
export const getMyFavoritesApi = () => request.get('/api/user/favorites')
export const getMyRecognitionsApi = () => request.get('/api/user/recognitions')

export const getCategoriesApi = () => request.get('/api/category/list')
export const saveCategoryApi = (payload) => request.post('/api/category/save', payload)
export const deleteCategoryApi = (id) => request.delete(`/api/category/${id}`)

export const getArchivesApi = (params) => request.get('/api/archive/list', { params })
export const getArchiveDetailApi = (id) => request.get(`/api/archive/detail/${id}`)
export const saveArchiveApi = (payload) => request.post('/api/archive/save', payload)
export const deleteArchiveApi = (id) => request.delete(`/api/archive/${id}`)
export const favoriteArchiveApi = (id) => request.post(`/api/archive/favorite/${id}`)
export const unfavoriteArchiveApi = (id) => request.delete(`/api/archive/favorite/${id}`)

export const recognizeFoodApi = (formData) =>
  request.post('/api/ai-recognition/recognize', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
export const addRecognitionToArchiveApi = (recordId) => request.post(`/api/ai-recognition/archive/${recordId}`)

export const getShopsApi = (params) => request.get('/api/shop/list', { params })
export const getShopDetailApi = (id) => request.get(`/api/shop/detail/${id}`)
export const getMapPointsApi = () => request.get('/api/shop/map-points')
export const saveShopApi = (payload) => request.post('/api/shop/save', payload)
export const deleteShopApi = (id) => request.delete(`/api/shop/${id}`)

export const getCommentsApi = (shopId) => request.get(`/api/comment/list/${shopId}`)
export const addCommentApi = (payload) => request.post('/api/comment/add', payload)
export const getAdminCommentsApi = () => request.get('/api/comment/admin/list')
export const deleteAdminCommentApi = (id) => request.delete(`/api/comment/admin/${id}`)

export const uploadImageApi = (formData) =>
  request.post('/api/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })

export const uploadAudioApi = (formData) =>
  request.post('/api/upload/audio', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })

export const getAdminOverviewApi = () => request.get('/api/admin/overview')
export const getAdminUsersApi = () => request.get('/api/admin/users')
export const getAdminRecognitionsApi = () => request.get('/api/admin/recognitions')
