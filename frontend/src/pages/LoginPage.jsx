import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)

    try {
      await login(email.trim(), password)
      setPassword('')
      const destination = location.state?.from?.pathname || '/dashboard'
navigate(destination, { replace: true })
    } catch (err) {
      setError(
        err.status === 401
          ? 'Invalid email or password.'
          : err.message || 'Unable to sign in. Please try again.',
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="auth-layout">
      <section className="auth-card">
        <Link to="/login" className="brand">DevCollab<span>.</span></Link>
        <p className="eyebrow">WELCOME BACK</p>
        <h1>Sign in to DevCollab</h1>
        <p className="auth-description">
          Continue working with your team.
        </p>

        {location.state?.message && (
          <p className="form-success" role="status">
            {location.state.message}
          </p>
        )}

        {error && <p className="form-error" role="alert">{error}</p>}

        <form onSubmit={handleSubmit}>
          <label htmlFor="email">Email address</label>
          <input
            id="email"
            type="email"
            autoComplete="email"
            placeholder="you@example.com"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
          />

          <label htmlFor="password">Password</label>
          <input
            id="password"
            type="password"
            autoComplete="current-password"
            placeholder="Enter your password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
          />

          <button type="submit" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <p className="auth-footer">
          New to DevCollab? <Link to="/register">Create an account</Link>
        </p>
      </section>
    </main>
  )
}
