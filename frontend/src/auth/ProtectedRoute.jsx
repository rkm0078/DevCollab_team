
import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from './AuthContext'

export default function ProtectedRoute() {
  const { token, user, isInitializing } = useAuth()
  const location = useLocation()

  // Do not redirect while checking whether a saved session is valid.
  if (isInitializing) {
    return (
      <main className="auth-layout">
        <p>Restoring your session...</p>
      </main>
    )
  }

  if (!token || !user) {
    return (
      <Navigate
        to="/login"
        replace
        state={{ from: location }}
      />
    )
  }

  return <Outlet />
}
