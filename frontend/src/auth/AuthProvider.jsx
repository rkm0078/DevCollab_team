import { useMemo, useState } from 'react'
import { AuthContext } from './AuthContext'
import { apiRequest } from '../api/http'

export function AuthProvider({ children }) {
  const [token, setToken] = useState(null)
  const [user, setUser] = useState(null)

  async function login(email, password) {
    const result = await apiRequest('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    })

    if (!result?.token) {
      throw new Error('The server did not return an authentication token.')
    }

    setToken(result.token)

    try {
      const profile = await apiRequest('/me', {
        token: result.token,
      })
      setUser(profile)
      return profile
    } catch (error) {
      setToken(null)
      setUser(null)
      throw error
    }
  }

  async function register(name, email, password) {
    return apiRequest('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ name, email, password }),
    })
  }

  function logout() {
    setToken(null)
    setUser(null)
  }

  const value = useMemo(
    () => ({ token, user, login, register, logout }),
    [token, user],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
