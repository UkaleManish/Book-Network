// small auth helpers
export function saveToken(token){
  localStorage.setItem('token', token)
}

export function getToken(){
  return localStorage.getItem('token')
}

export function logout(){
  localStorage.removeItem('token')
  window.location.href = '/login'
}

export function getUsernameFromToken(){
  const token = getToken()
  if (!token) return null
  try{
    const payload = JSON.parse(atob(token.split('.')[1]))
    return payload.sub || payload.username || null
  }catch(e){ return null }
}
