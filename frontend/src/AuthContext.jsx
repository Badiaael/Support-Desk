import { createContext, useContext, useEffect, useState } from 'react'
import { getMe, login, logout, setUnauthorizedHandler } from './api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    setUnauthorizedHandler(() => setUser(null))
    getMe()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  async function signIn(username, password) {
    const me = await login(username, password)
    setUser(me)
    return me
  }

  async function signOut() {
    await logout()
    setUser(null)
  }

  const role = user?.role
  const value = {
    user,
    loading,
    signIn,
    signOut,
    isAdmin: role === 'ADMIN',
    isClient: role === 'CLIENT',
    isStaff: role === 'TECHNICIAN' || role === 'ADMIN',
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}