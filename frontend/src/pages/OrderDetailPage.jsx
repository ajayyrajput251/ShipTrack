import { useState, useEffect } from 'react'
import { useParams, Link } from 'react-router-dom'
import { fetchOrder } from '../api'

function OrderDetailPage() {
  const { id } = useParams()
  const [order, setOrder] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true)
        const data = await fetchOrder(id)
        setOrder(data)
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [id])

  if (loading) return <div className="loading">Loading order...</div>
  if (error) return <div className="error">{error}</div>
  if (!order) return <div className="empty-state">Order not found</div>

  const fmt = (d) => d ? new Date(d).toLocaleString() : '-'

  return (
    <div>
      <Link to="/" className="back-link">&larr; Back to Orders</Link>

      <div className="card">
        <div className="card-row">
          <span className="card-title">Order #{order.id} - {order.itemName}</span>
          <span className={`badge badge-${order.status}`}>{order.status}</span>
        </div>
        <div className="card-detail">
          <p><label>Quantity:</label>{order.quantity}</p>
          <p><label>Address:</label>{order.shippingAddress}</p>
          <p><label>Created:</label>{fmt(order.createdAt)}</p>
          <p><label>Updated:</label>{fmt(order.updatedAt)}</p>
        </div>
      </div>

      <h2 className="section-title">Shipment</h2>
      {order.shipment ? (
        <div className="card">
          <div className="card-row">
            <span className="card-title">Shipment #{order.shipment.id}</span>
            <span className={`badge badge-${order.shipment.status}`}>{order.shipment.status}</span>
          </div>
          <div className="card-detail">
            <p><label>Address:</label>{order.shipment.shippingAddress}</p>
            <p><label>Created:</label>{fmt(order.shipment.createdAt)}</p>
            <p><label>Updated:</label>{fmt(order.shipment.updatedAt)}</p>
          </div>
        </div>
      ) : (
        <div className="empty-state">Shipment not yet created. It will appear shortly.</div>
      )}
    </div>
  )
}

export default OrderDetailPage
