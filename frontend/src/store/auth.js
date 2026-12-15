import { reactive } from 'vue'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('cl_user') || 'null')
  } catch (e) {
    return null
  }
}

export const authState = reactive({
  token: localStorage.getItem('cl_token') || '',
  user: readUser()
})

export function setAuth(token, user) {
  authState.token = token
  authState.user = user
  localStorage.setItem('cl_token', token)
  localStorage.setItem('cl_user', JSON.stringify(user))
}

export function clearAuth() {
  authState.token = ''
  authState.user = null
  localStorage.removeItem('cl_token')
  localStorage.removeItem('cl_user')
}

export function isAdmin() {
  return authState.user?.role === 'ADMIN'
}
