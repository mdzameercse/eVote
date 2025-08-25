import jwtDecode from 'jwt-decode'

export function saveToken(token){
  localStorage.setItem('evote_token', token)
}

export function getToken(){ return localStorage.getItem('evote_token') }

export function logout(){ localStorage.removeItem('evote_token') }

export function getMeFromToken(){
  const t = getToken()
  if(!t) return null
  try{
    const decoded = jwtDecode(t)
    return { username: decoded.sub || decoded.username, role: (decoded.roles && decoded.roles[0]) || null }
  }catch(e){ return null }
}
