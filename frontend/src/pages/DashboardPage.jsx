import { useAuth } from '../auth/AuthContext'

export default function DashboardPage() {
  const { user, logout } = useAuth()

  return (
    <main className="dashboard">
      <header className="dashboard-header">
        <span className="brand">DevCollab<span>.</span></span>
        <button className="logout-button" onClick={logout}>
          Sign out
        </button>
      </header>

      <section className="dashboard-content">
        <p className="eyebrow">YOUR WORKSPACE</p>
        <h1>Welcome, {user?.name}</h1>
        <p>You are signed in to DevCollab.</p>
        <div className="dashboard-panel">
          <h2>Projects</h2>
          <p>Project listing will be connected to the backend next.</p>
        </div>
      </section>
    </main>
  )
}
