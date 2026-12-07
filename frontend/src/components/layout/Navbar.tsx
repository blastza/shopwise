import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useCart } from '../../context/CartContext'

const links = [
  { to: '/', label: 'Home' },
  { to: '/products', label: 'Products' },
  { to: '/cart', label: 'Cart' },
]

function getAuthenticatedUser() {
  const token = localStorage.getItem('token')
  if (!token) return null

  try {
    const payload = JSON.parse(atob(token.split('.')[1]))
    if (payload.exp && payload.exp * 1000 < Date.now()) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      return null
    }
    const storedUser = JSON.parse(localStorage.getItem('user') || 'null')
    return storedUser || { email: payload.email || payload.sub }
  } catch {
    return null
  }
}

function Navbar() {
  const { cartCount } = useCart()
  const navigate = useNavigate()
  const user = getAuthenticatedUser()

  function handleLogout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    navigate('/login')
  }

  return (
    <header className="sticky top-0 z-10 bg-white shadow-sm">
      <nav className="mx-auto flex max-w-7xl items-center justify-between gap-6 px-6 py-4 lg:px-8">
        <Link to="/" className="text-xl font-bold text-blue-600">
          ShopWise
        </Link>

        <input
          type="search"
          placeholder="Search for product..."
          className="hidden w-full max-w-md rounded-lg border border-slate-300 px-4 py-2 text-sm outline-none transition focus:border-blue-600 focus:ring-2 focus:ring-blue-100 md:block"
        />

        <div className="flex items-center gap-6">
          <ul className="flex items-center gap-6">
            {links.map(({ to, label }) => (
              <li key={to}>
                <NavLink
                  to={to}
                  end={to === '/'}
                  className={({ isActive }) =>
                    `text-sm font-medium transition hover:text-blue-600 ${
                      isActive ? 'text-blue-600' : 'text-slate-700'
                    }`
                  }
                >
                  {label === 'Cart' ? `Cart (${cartCount})` : label}
                </NavLink>
              </li>
            ))}
          </ul>

          {user ? (
            <div className="flex items-center gap-4 border-l border-slate-200 pl-4">
              <span className="hidden text-sm font-medium text-slate-700 sm:inline">
                Hi, {user.firstName || user.email}
              </span>
              <button
                type="button"
                onClick={handleLogout}
                className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 transition hover:bg-slate-100"
              >
                Logout
              </button>
            </div>
          ) : (
            <div className="flex items-center gap-3 border-l border-slate-200 pl-4">
              <Link
                to="/login"
                className="text-sm font-medium text-slate-700 transition hover:text-blue-600"
              >
                Login
              </Link>
              <Link
                to="/register"
                className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-blue-700"
              >
                Register
              </Link>
            </div>
          )}
        </div>
      </nav>
    </header>
  )
}

export default Navbar