import { Link, useLocation } from 'react-router-dom'
import { CheckCircle } from 'lucide-react'
import { formatPrice } from '../../utils/formatPrice'

function OrderConfirmation() {
  const { state } = useLocation()
  const order = state?.order

  if (!order) {
    return (
      <main className="mx-auto max-w-3xl px-6 py-16 text-center">
        <h1 className="text-2xl font-bold">No order to show</h1>
        <Link to="/products" className="mt-4 inline-block text-blue-600">
          Continue shopping
        </Link>
      </main>
    )
  }

  return (
    <main className="mx-auto max-w-3xl px-6 py-16">
      <div className="text-center">
        <CheckCircle size={56} className="mx-auto text-green-600" />
        <h1 className="mt-4 text-3xl font-bold text-slate-900">Order placed</h1>
        <p className="mt-2 text-slate-500">Order reference: {order.id}</p>
        <p className="text-slate-500">Status: {order.status}</p>
      </div>

      <div className="mt-8 rounded-xl border border-slate-200 p-6">
        {order.items.map(item => (
          <div key={item.productId} className="flex justify-between py-2 text-sm">
            <span>{item.productName} × {item.quantity}</span>
            <span>{formatPrice(item.subtotal)}</span>
          </div>
        ))}
        <div className="mt-4 flex justify-between border-t pt-4 font-bold">
          <span>Total</span>
          <span>{formatPrice(order.totalAmount)}</span>
        </div>
        <p className="mt-4 text-sm text-slate-500">Shipping to: {order.shippingAddress}</p>
      </div>

      <div className="mt-8 text-center">
        <Link to="/products" className="text-blue-600 hover:text-blue-700">
          Continue shopping
        </Link>
      </div>
    </main>
  )
}

export default OrderConfirmation