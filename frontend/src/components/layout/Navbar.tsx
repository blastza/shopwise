import { useEffect, useState } from 'react'
import { Link, NavLink, useNavigate, useSearchParams } from 'react-router-dom'
import { Menu, Search, X } from 'lucide-react'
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
  const [searchParams] = useSearchParams()
  const [searchTerm, setSearchTerm] = useState(searchParams.get('q') || '')
  const [mobileOpen, setMobileOpen] = useState(false)
  const user = getAuthenticatedUser()

  useEffect(() => {
    setSearchTerm(searchParams.get('q') || '')
  }, [searchParams])

  function handleSearchSubmit(event: React.FormEvent) {
    event.preventDefault()
    const trimmed = searchTerm.trim()
    setMobileOpen(false)
    if (trimmed) {
      navigate(`/products?q=${encodeURIComponent(trimmed)}&page=1`)
    } else {
      navigate('/products')
    }
  }

  function handleLogout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setMobileOpen(false)
    navigate('/login')
  }

  return (
    <header className="sticky top-0 z-10 bg-white shadow-sm">
      <nav className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-4 sm:px-6 lg:px-8">
        <Link
          to="/"
          onClick={() => setMobileOpen(false)}
          className="text-xl font-bold text-blue-600"
        >
          ShopWise
        </Link>

        <form onSubmit={handleSearchSubmit} className="hidden w-full max-w-md md:flex">
          <div className="relative w-full">
            <input
              type="search"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Search for product..."
              className="w-full rounded-lg border border-slate-300 py-2 pl-4 pr-10 text-sm outline-none transition focus:border-blue-600 focus:ring-2 focus:ring-blue-100"
            />
            <button
              type="submit"
              aria-label="Search"
              className="absolute right-2.5 top-1/2 -translate-y-1/2 text-slate-400 hover:text-blue-600"
            >
              <Search size={18} />
            </button>
          </div>
        </form>

        {/* Desktop navigation */}
        <div className="hidden items-center gap-6 md:flex">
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
              <span className="text-sm font-medium text-slate-700">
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

        {/* Mobile right controls */}
        <div className="flex items-center gap-3 md:hidden">
          <Link
            to="/cart"
            onClick={() => setMobileOpen(false)}
            className="text-sm font-medium text-slate-700"
          >
            Cart ({cartCount})
          </Link>
          <button
            type="button"
            onClick={() => setMobileOpen((prev) => !prev)}
            aria-label="Toggle menu"
            className="rounded-lg border border-slate-200 p-2 text-slate-700 hover:bg-slate-100"
          >
            {mobileOpen ? <X size={20} /> : <Menu size={20} />}
          </button>
        </div>
      </nav>

      {/* Mobile dropdown menu */}
      {mobileOpen && (
        <div className="border-t border-slate-200 bg-white px-4 py-4 md:hidden">
          <form onSubmit={handleSearchSubmit} className="mb-4">
            <div className="relative w-full">
              <input
                type="search"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                placeholder="Search for product..."
                className="w-full rounded-lg border border-slate-300 py-2 pl-4 pr-10 text-sm outline-none focus:border-blue-600"
              />
              <button
                type="submit"
                aria-label="Search"
                className="absolute right-2.5 top-1/2 -translate-y-1/2 text-slate-400 hover:text-blue-600"
              >
                <Search size={18} />
              </button>
            </div>
          </form>

          <ul className="space-y-3">
            {links.map(({ to, label }) => (
              <li key={to}>
                <NavLink
                  to={to}
                  end={to === '/'}
                  onClick={() => setMobileOpen(false)}
                  className={({ isActive }) =>
                    `block text-sm font-medium ${
                      isActive ? 'text-blue-600' : 'text-slate-700'
                    }`
                  }
                >
                  {label === 'Cart' ? `Cart (${cartCount})` : label}
                </NavLink>
              </li>
            ))}
          </ul>

          <div className="mt-4 border-t border-slate-200 pt-4">
            {user ? (
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-slate-700">
                  Hi, {user.firstName || user.email}
                </span>
                <button
                  type="button"
                  onClick={handleLogout}
                  className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
                >
                  Logout
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-3">
                <Link
                  to="/login"
                  onClick={() => setMobileOpen(false)}
                  className="w-1/2 rounded-lg border border-slate-300 py-2 text-center text-sm font-medium text-slate-700 hover:bg-slate-100"
                >
                  Login
                </Link>
                <Link
                  to="/register"
                  onClick={() => setMobileOpen(false)}
                  className="w-1/2 rounded-lg bg-blue-600 py-2 text-center text-sm font-semibold text-white hover:bg-blue-700"
                >
                  Register
                </Link>
              </div>
            )}
          </div>
        </div>
      )}
    </header>
  )
}

export default Navbar