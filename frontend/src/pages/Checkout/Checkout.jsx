
import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useCart } from '../../context/CartContext'
import { formatPrice } from '../../utils/formatPrice'
import { placeOrder } from '../../services/api'

function Checkout() {
    const { cartItems, cartTotal, clearCart } = useCart()

    const [shippingAddress, setShippingAddress] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    const navigate = useNavigate()

    async function handleSubmit(event) {
        event.preventDefault()

        setError('')
        setLoading(true)

        try {
            const orderRequest = {
                shippingAddress,
                orderItems: cartItems.map(item => ({
                    productId: item.id,
                    quantity: item.quantity
                }))
            }

            const orderResponse = await placeOrder(orderRequest)

            clearCart()

            navigate('/order-confirmation', {
                state: { order: orderResponse }
            })

        } catch (error) {
            setError(error.message)
        } finally {
            setLoading(false)
        }
    }

    if (cartItems.length === 0) {
        return (
            <main className="mx-auto max-w-3xl px-6 py-16 text-center">
                <h1 className="text-2xl font-bold">
                    Your cart is empty
                </h1>

                <Link to="/products" className="mt-4 inline-block text-blue-600">
                    Continue shopping
                </Link>
            </main>
        )
    }

    return (
        <main className="mx-auto max-w-7xl px-6 py-12">
            <h1 className="text-3xl font-bold text-slate-900">
                Checkout
            </h1>

            <div className="mt-8 grid gap-10 lg:grid-cols-3">

                <form onSubmit={handleSubmit}
                    className="space-y-6 lg:col-span-2">

                    <div>
                        <label
                            htmlFor="shippingAddress"
                            className="mb-2 block text-sm font-medium text-slate-700"
                        >
                            Shipping Address
                        </label>

                        <textarea
                            id="shippingAddress"
                            value={shippingAddress}
                            onChange={event => setShippingAddress(event.target.value)}
                            placeholder="Enter your full delivery address"
                            required
                            rows={4}
                            className="w-full rounded-lg border border-slate-300 p-4 text-sm focus:border-blue-600 focus:outline-none"
                        />
                    </div>

                    {error && (
                        <p className="rounded-lg bg-red-50 p-4 text-sm text-red-600">
                            {error}
                        </p>
                    )}

                    <button
                        type="submit"
                        disabled={loading || cartItems.length === 0}
                        className="w-full rounded-lg bg-blue-600 px-6 py-3 font-semibold text-white hover:bg-blue-700 disabled:opacity-60"
                    >
                        {loading ? 'Placing order...' : 'Place Order'}
                    </button>
                </form>

                <aside className="h-fit rounded-xl border border-slate-200 p-6">
                    <h2 className="text-lg font-bold">
                        Order Summary
                    </h2>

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
