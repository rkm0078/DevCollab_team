
import { useEffect, useState } from 'react'
import { AuthContext } from './AuthContext'
import { apiRequest } from '../api/http'

const TOKEN_KEY = 'devcollab_token'

export function AuthProvider({ children }) {
  const [token, setToken] = useState(null)
  const [user, setUser] = useState(null)

  // Remove any token saved by the previous sessionStorage implementation.
  useEffect(() => {
    sessionStorage.removeItem(TOKEN_KEY)
  }, [])

  async function login(email, password) {
    const result = await apiRequest('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    })

    if (!result?.token) {
      throw new Error('The server did not return an authentication token.')
    }

    const profile = await apiRequest('/me', {
      token: result.token,
    })

    // Token exists only in React memory.
    setToken(result.token)
    setUser(profile)

    return profile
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

  const value = {
    token,
    user,
    isInitializing: false,
    login,
    register,
    logout,
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}
