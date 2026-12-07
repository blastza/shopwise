import { useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import { useCart } from '../../context/CartContext'
import { formatPrice } from '../../utils/formatPrice'
import { placeOrder, initializePayment } from '../../services/api'

function getEmailFromToken() {
  try {
    const token = localStorage.getItem('token')
    if (!token) return ''
    const payload = JSON.parse(atob(token.split('.')[1]))
    return payload.email || payload.sub || ''
  } catch {
    return ''
  }
}

function Checkout() {
  const { cartItems, cartTotal, clearCart } = useCart()
  const [shippingAddress, setShippingAddress] = useState('')
  const [email, setEmail] = useState(() => getEmailFromToken())
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (!localStorage.getItem('token')) {
    return <Navigate to="/login" replace />
  }

  if (cartItems.length === 0) {
    return (
      <main className="mx-auto max-w-3xl px-6 py-16 text-center">
        <h1 className="text-2xl font-bold">Your cart is empty</h1>
        <Link to="/products" className="mt-4 inline-block text-blue-600">
          Continue shopping
        </Link>
      </main>
    )
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)

    try {
      const order = await placeOrder({
        shippingAddress,
        orderItems: cartItems.map(item => ({
          productId: item.id,
          quantity: item.quantity,
        })),
      })

      const payment = await initializePayment(order.id, email)

      clearCart()
      window.location.href = payment.authorizationUrl
    } catch (err) {
      setError(err.message)
      setLoading(false)
    }
  }

  return (
    <main className="mx-auto max-w-7xl px-6 py-12">
      <h1 className="text-3xl font-bold text-slate-900">Checkout</h1>

      <div className="mt-8 grid gap-10 lg:grid-cols-3">
        <form onSubmit={handleSubmit} className="space-y-6 lg:col-span-2">
          <div>
            <label htmlFor="email" className="mb-2 block text-sm font-medium text-slate-700">
              Receipt Email
            </label>
            <input
              id="email"
              type="email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              placeholder="you@example.com"
              required
              className="w-full rounded-lg border border-slate-300 p-4 text-sm focus:border-blue-600 focus:outline-none"
            />
          </div>

          <div>
            <label htmlFor="shippingAddress" className="mb-2 block text-sm font-medium text-slate-700">
              Shipping Address
            </label>
            <textarea
              id="shippingAddress"
              value={shippingAddress}
              onChange={e => setShippingAddress(e.target.value)}
              placeholder="Enter your full delivery address"
              required
              rows={4}
              className="w-full rounded-lg border border-slate-300 p-4 text-sm focus:border-blue-600 focus:outline-none"
            />
          </div>

          {error && (
            <p className="rounded-lg bg-red-50 p-4 text-sm text-red-600">{error}</p>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-lg bg-blue-600 px-6 py-3 font-semibold text-white hover:bg-blue-700 disabled:opacity-60"
          >
            {loading ? 'Redirecting to Paystack...' : 'Pay with Paystack'}
          </button>
        </form>

        <aside className="h-fit rounded-xl border border-slate-200 p-6">
          <h2 className="text-lg font-bold">Order Summary</h2>
          <div className="mt-6 space-y-4">
            {cartItems.map(item => (
              <div key={item.id} className="flex justify-between gap-4 text-sm">
                <span>{item.name} × {item.quantity}</span>
                <span>{formatPrice(item.price * item.quantity)}</span>
              </div>
            ))}
          </div>
          <div className="mt-6 flex justify-between border-t pt-4 font-bold">
            <span>Total</span>
            <span>{formatPrice(cartTotal)}</span>
          </div>
        </aside>
      </div>
    </main>
  )
}

export default Checkout