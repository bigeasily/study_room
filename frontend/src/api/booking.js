import request from './request'

export function getMyBookings() {
  return request.get('/bookings')
}

export function createBooking(data) {
  return request.post('/bookings', data)
}

export function cancelBooking(id) {
  return request.delete(`/bookings/${id}`)
}

export function signIn(data) {
  return request.post('/bookings/sign', data)
}

export function finishSeat(id) {
  return request.post(`/bookings/${id}/finish`)
}

export function leaveSeat(id) {
  return request.post(`/bookings/${id}/leave`)
}

export function backToSeat(id) {
  return request.post(`/bookings/${id}/back`)
}

export function getCurrentStudy() {
  return request.get('/bookings/current')
}

export function getCurrentCode() {
  return request.get('/bookings/current-code')
}
