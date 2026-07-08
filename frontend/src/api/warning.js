import request from './request'

export function getWarnings() {
  return request.get('/warnings')
}
