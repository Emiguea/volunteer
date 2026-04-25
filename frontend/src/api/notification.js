import request from './request'

const notificationApi = {
  getByUser(userId) {
    return request({
      url: `/notifications/user/${userId}`,
      method: 'get'
    })
  },

  getUnread(userId) {
    return request({
      url: `/notifications/user/${userId}/unread`,
      method: 'get'
    })
  },

  getUnreadCount(userId) {
    return request({
      url: `/notifications/user/${userId}/unread/count`,
      method: 'get'
    })
  },

  getById(id) {
    return request({
      url: `/notifications/${id}`,
      method: 'get'
    })
  },

  create(userId, title, content) {
    return request({
      url: `/notifications?userId=${userId}&title=${encodeURIComponent(title)}&content=${encodeURIComponent(content)}`,
      method: 'post'
    })
  },

  markAsRead(id) {
    return request({
      url: `/notifications/${id}/read`,
      method: 'put'
    })
  },

  markAllAsRead(userId) {
    return request({
      url: `/notifications/user/${userId}/read-all`,
      method: 'put'
    })
  }
}

export default notificationApi
