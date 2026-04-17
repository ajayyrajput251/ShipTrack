import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { fetchOrders, createOrder } from '../api'

function OrdersPage() {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [form, setForm] = useState({ itemName: '', quantity: 1, shippingAddress: '' })
  const [submitting, setSubmitting] = useState(false)

  const loadOrders = async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await fetchOrders()
      setOrders(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { loadOrders() }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      setSubmitting(true)
      await createOrder(form)
      setForm({ itemName: '', quantity: 1, shippingAddress: '' })
      setShowModal(false)
      loadOrders()
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Orders</h1>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ New Order</button>
      </div>

      {error && <div className="error">{error}</div>}

      {loading ? (
        <div className="loading">Loading orders...</div>
      ) : orders.length === 0 ? (
        <div className="empty-state">No orders yet. Create your first order!</div>
      ) : (
        orders.map((order) => (
          <Link to={`/orders/${order.id}`} key={order.id} style={{ display: 'block' }}>
            <div className="card">
              <div className="card-row">
                <div>
                  <span className="card-title">#{order.id} - {order.itemName}</span>
                  <span className="card-meta"> &middot; Qty: {order.quantity}</span>
                </div>
                <span className={`badge badge-${order.status}`}>{order.status}</span>
              </div>
              <div className="card-meta" style={{ marginTop: '0.3rem' }}>{order.shippingAddress}</div>
            </div>
          </Link>
        ))
      )}

      {showModal && (
        <div className="modal-backdrop" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2>Create New Order</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Item Name</label>
                <input value={form.itemName} onChange={(e) => setForm({ ...form, itemName: e.target.value })} placeholder="e.g. Laptop" required />
              </div>
              <div className="form-group">
                <label>Quantity</label>
                <input type="number" min="1" value={form.quantity} onChange={(e) => setForm({ ...form, quantity: parseInt(e.target.value) || 1 })} required />
              </div>
              <div className="form-group">
                <label>Shipping Address</label>
                <input value={form.shippingAddress} onChange={(e) => setForm({ ...form, shippingAddress: e.target.value })} placeholder="e.g. 123 Main St" required />
              </div>
              <div className="form-actions">
                <button type="button" className="btn btn-outline" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>{submitting ? 'Creating...' : 'Create Order'}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default OrdersPage
