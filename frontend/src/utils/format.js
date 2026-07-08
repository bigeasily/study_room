export function formatDate(t) {
  if (!t) return ''
  return t.slice(0, 16).replace('T', ' ')
}
