import request from './request'

const activityApi = {
  getAll() {
    return request({
      url: '/activities',
      method: 'get'
    })
  },

  getAvailable() {
    return request({
      url: '/activities/available',
      method: 'get'
    })
  },

  getById(id) {
    return request({
      url: `/activities/${id}`,
      method: 'get'
    })
  },

  getByOrganizer(organizerId) {
    return request({
      url: `/activities/organizer/${organizerId}`,
      method: 'get'
    })
  },

  create(data, organizerId) {
    return request({
      url: `/activities?organizerId=${organizerId}`,
      method: 'post',
      data
    })
  },

  update(id, data) {
    return request({
      url: `/activities/${id}`,
      method: 'put',
      data
    })
  },

  publish(id) {
    return request({
      url: `/activities/${id}/publish`,
      method: 'put'
    })
  },

  cancel(id) {
    return request({
      url: `/activities/${id}/cancel`,
      method: 'put'
    })
  },

  complete(id) {
    return request({
      url: `/activities/${id}/complete`,
      method: 'put'
    })
  },

  delete(id) {
    return request({
      url: `/activities/${id}`,
      method: 'delete'
    })
  }
}

export default activityApi
