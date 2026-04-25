import request from './request'

const serviceRecordApi = {
  getByUser(userId) {
    return request({
      url: `/service-records?userId=${userId}`,
      method: 'get'
    })
  },

  getByActivity(activityId) {
    return request({
      url: `/service-records?activityId=${activityId}`,
      method: 'get'
    })
  },

  getById(id) {
    return request({
      url: `/service-records/${id}`,
      method: 'get'
    })
  },

  getStats(userId) {
    return request({
      url: `/service-records/stats?userId=${userId}`,
      method: 'get'
    })
  },

  create(activityId, userId, hours, remarks) {
    let url = `/service-records?activityId=${activityId}&userId=${userId}&hours=${hours}`
    if (remarks) url += `&remarks=${encodeURIComponent(remarks)}`
    return request({
      url,
      method: 'post'
    })
  },

  downloadCertificate(id) {
    return request({
      url: `/service-records/${id}/certificate`,
      method: 'get',
      responseType: 'blob'
    })
  },

  checkIn(id) {
    return request({
      url: `/service-records/${id}/checkin`,
      method: 'put'
    })
  },

  checkOut(id) {
    return request({
      url: `/service-records/${id}/checkout`,
      method: 'put'
    })
  }
}

export default serviceRecordApi
