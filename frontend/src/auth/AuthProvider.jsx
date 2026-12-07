
import { useEffect, useMemo, useState } from 'react'
import { AuthContext } from './AuthContext'
import { apiRequest } from '../api/http'

const TOKEN_KEY = 'devcollab_token'

export function AuthProvider({ children }) {
  const [token, setToken] = useState(null)
  const [user, setUser] = useState(null)
  const [isInitializing, setIsInitializing] = useState(true)

  // Restore an existing session when the application loads.
  useEffect(() => {
    let active = true

    async function restoreSession() {
      const savedToken = sessionStorage.getItem(TOKEN_KEY)

      if (!savedToken) {
        if (active) setIsInitializing(false)
        return
      }

      try {
        const profile = await apiRequest('/me', {
          token: savedToken,
        })

        if (active) {
          setToken(savedToken)
          setUser(profile)
        }
      } catch {
        sessionStorage.removeItem(TOKEN_KEY)

        if (active) {
          setToken(null)
          setUser(null)
        }
      } finally {
        if (active) setIsInitializing(false)
      }
    }

    restoreSession()

    return () => {
      active = false
    }
  }, [])

  async function login(email, password) {
    const result = await apiRequest('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    })

    if (!result?.token) {
      throw new Error('The server did not return an authentication token.')
    }

    try {
      const profile = await apiRequest('/me', {
        token: result.token,
      })

      sessionStorage.setItem(TOKEN_KEY, result.token)
      setToken(result.token)
      setUser(profile)

      return profile
    } catch (error) {
      sessionStorage.removeItem(TOKEN_KEY)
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
    sessionStorage.removeItem(TOKEN_KEY)
    setToken(null)
    setUser(null)
  }

  const value = useMemo(
    () => ({
      token,
      user,
      isInitializing,
      login,
      register,
      logout,
    }),
    [token, user, isInitializing],
  )

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}
