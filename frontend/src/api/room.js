import request from './request'

export function getRooms() {
  return request.get('/rooms')
}

export function getRoomDetail(id) {
  return request.get(`/rooms/${id}`)
}

export function getSeatStatus(id, dayOffset) {
  return request.get(`/rooms/${id}/seats`, { params: { dayOffset } })
}
