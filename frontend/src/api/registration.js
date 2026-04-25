import request from './request'

const registrationApi = {
  getByActivity(activityId, status) {
    let url = `/registrations?activityId=${activityId}`
    if (status) {
      url += `&status=${status}`
    }
    return request({
      url,
      method: 'get'
    })
  },

  getByUser(userId) {
    return request({
      url: `/registrations?userId=${userId}`,
      method: 'get'
    })
  },

  getById(id) {
    return request({
      url: `/registrations/${id}`,
      method: 'get'
    })
  },

  create(activityId, userId, motivation, skills) {
    let url = `/registrations?activityId=${activityId}&userId=${userId}`
    if (motivation) url += `&motivation=${encodeURIComponent(motivation)}`
    if (skills) url += `&skills=${encodeURIComponent(skills)}`
    return request({
      url,
      method: 'post'
    })
  },

  approve(id, comments) {
    let url = `/registrations/${id}/approve`
    if (comments) url += `?comments=${encodeURIComponent(comments)}`
    return request({
      url,
      method: 'put'
    })
  },

  reject(id, comments) {
    let url = `/registrations/${id}/reject`
    if (comments) url += `?comments=${encodeURIComponent(comments)}`
    return request({
      url,
      method: 'put'
    })
  },

  cancel(id, userId) {
    return request({
      url: `/registrations/${id}/cancel?userId=${userId}`,
      method: 'put'
    })
  }
}

export default registrationApi
