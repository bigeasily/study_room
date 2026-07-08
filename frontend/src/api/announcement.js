import request from './request'

export function getAnnouncements() {
  return request.get('/announcements')
}
