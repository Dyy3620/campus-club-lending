import http from './http'

export const authApi = {
  login(data) {
    return http.post('/auth/login', data)
  },
  register(data) {
    return http.post('/auth/register', data)
  },
  me() {
    return http.get('/auth/me')
  }
}

export const categoryApi = {
  list() {
    return http.get('/categories')
  }
}

export const equipmentApi = {
  list(params) {
    return http.get('/equipment', { params })
  },
  latest() {
    return http.get('/equipment/latest')
  },
  detail(id) {
    return http.get(`/equipment/${id}`)
  }
}

export const statsApi = {
  overview() {
    return http.get('/stats/overview')
  }
}

export const borrowApi = {
  create(data) {
    return http.post('/borrow-requests', data)
  },
  my(params) {
    return http.get('/borrow-requests/my', { params })
  },
  cancel(id) {
    return http.put(`/borrow-requests/${id}/cancel`)
  }
}

export const adminApi = {
  equipmentList(params) {
    return http.get('/admin/equipment', { params })
  },
  createEquipment(data) {
    return http.post('/admin/equipment', data)
  },
  updateEquipment(id, data) {
    return http.put(`/admin/equipment/${id}`, data)
  },
  deleteEquipment(id) {
    return http.delete(`/admin/equipment/${id}`)
  },
  borrowList(params) {
    return http.get('/admin/borrow-requests', { params })
  },
  review(id, data) {
    return http.put(`/admin/borrow-requests/${id}/review`, data)
  },
  pickup(id) {
    return http.put(`/admin/borrow-requests/${id}/pickup`)
  },
  returnEquipment(id) {
    return http.put(`/admin/borrow-requests/${id}/return`)
  }
}
