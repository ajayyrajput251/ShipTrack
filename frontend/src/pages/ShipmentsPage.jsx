import { useState, useEffect } from 'react'
import { fetchShipments, updateShipmentStatus } from '../api'

const STATUS_FLOW = ['PENDING', 'SHIPPED', 'IN_TRANSIT', 'DELIVERED']

function ShipmentsPage() {
  const [shipments, setShipments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const loadShipments = async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await fetchShipments()
      setShipments(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { loadShipments() }, [])

  const handleStatusUpdate = async (id, status) => {
    try {
      setError(null)
      await updateShipmentStatus(id, status)
      loadShipments()
    } catch (err) {
      setError(err.message)
    }
  }

  const getNextStatuses = (current) => {
    const idx = STATUS_FLOW.indexOf(current)
    if (idx === -1 || idx >= STATUS_FLOW.length - 1) return []
    return STATUS_FLOW.slice(idx + 1)
  }

  return (
    <div>
      <div className="page-header">
        <h1>Shipments</h1>
        <button className="btn btn-outline btn-sm" onClick={loadShipments}>Refresh</button>
      </div>

      {error && <div className="error">{error}</div>}

      {loading ? (
        <div className="loading">Loading shipments...</div>
      ) : shipments.length === 0 ? (
        <div className="empty-state">No shipments yet. Create an order first!</div>
      ) : (
        shipments.map((s) => (
          <div className="card" key={s.id}>
            <div className="card-row">
              <div>
                <span className="card-title">Shipment #{s.id}</span>
                <span className="card-meta"> &middot; Order #{s.orderId}</span>
              </div>
              <span className={`badge badge-${s.status}`}>{s.status}</span>
            </div>
            <div className="card-meta" style={{ marginTop: '0.3rem' }}>{s.shippingAddress}</div>
            {getNextStatuses(s.status).length > 0 && (
              <div className="status-actions">
                {getNextStatuses(s.status).map((next) => (
                  <button key={next} className="btn btn-outline btn-sm" onClick={() => handleStatusUpdate(s.id, next)}>
                    Mark {next.replace('_', ' ')}
                  </button>
                ))}
              </div>
            )}
          </div>
        ))
      )}
    </div>
  )
}

export default ShipmentsPage
