import { Link, NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../auth'

const links = [
  { to: '/hospital/doctors', label: 'Doctors', section: 'Hospital', roles: ['ADMIN', 'STAFF'] },
  { to: '/hospital/nurses', label: 'Nurses', section: 'Hospital', roles: ['ADMIN', 'STAFF'] },
  { to: '/hospital/branches', label: 'Branches', section: 'Hospital', roles: ['ADMIN'] },
  { to: '/hospital/invite-code', label: 'Invite Code', section: 'Hospital', roles: ['ADMIN'] },
  { to: '/patients', label: 'Patients', section: 'Main', roles: ['ADMIN', 'STAFF'] },
  { to: '/notifications', label: 'Notifications', section: 'Main', roles: ['ADMIN', 'STAFF'] },
  { to: '/analytics', label: 'Analytics', section: 'Main', roles: ['ADMIN'] },
]

export function AppShell() {
  const { roles, userName, logout } = useAuth()
  const visibleLinks = links.filter((link) => link.roles.some((role) => roles.includes(role)))
  const hospitalLinks = visibleLinks.filter((link) => link.section === 'Hospital')
  const mainLinks = visibleLinks.filter((link) => link.section === 'Main')
  return (
    <div className="min-h-screen md:flex">
      <aside className="w-full border-b bg-white p-4 md:min-h-screen md:w-60 md:border-b-0 md:border-r">
        <Link to="/" className="mb-4 block text-lg font-semibold">Hospital Management</Link>
        <p className="mb-4 text-sm text-gray-600">{userName || roles.join(', ')}</p>
        <p className="mb-1 text-sm font-semibold">Hospital</p>
        <nav className="mb-4 flex flex-wrap gap-2 md:flex-col">
          {hospitalLinks.map(({ to, label }) => <NavLink key={to} to={to} className={({ isActive }) => `rounded px-3 py-2 ${isActive ? 'bg-gray-200 font-medium' : 'hover:bg-gray-100'}`}>{label}</NavLink>)}
        </nav>
        <nav className="flex flex-wrap gap-2 md:flex-col">
          {mainLinks.map(({ to, label }) => <NavLink key={to} to={to} className={({ isActive }) => `rounded px-3 py-2 ${isActive ? 'bg-gray-200 font-medium' : 'hover:bg-gray-100'}`}>{label}</NavLink>)}
        </nav>
        <button onClick={() => void logout()} className="mt-4 rounded border px-3 py-2">Sign out</button>
      </aside>
      <main className="min-w-0 flex-1 p-4 md:p-8"><Outlet /></main>
    </div>
  )
}
