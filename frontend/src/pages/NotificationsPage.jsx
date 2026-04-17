import { useState, useEffect } from 'react'
import { fetchNotifications, markNotificationRead, markAllNotificationsRead } from '../api'

function NotificationsPage() {
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  const loadNotifications = async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await fetchNotifications()
      setNotifications(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { loadNotifications() }, [])

  const handleMarkRead = async (id) => {
    try {
      await markNotificationRead(id)
      loadNotifications()
    } catch (err) {
      setError(err.message)
    }
  }

  const handleMarkAllRead = async () => {
    try {
      await markAllNotificationsRead()
      loadNotifications()
    } catch (err) {
      setError(err.message)
    }
  }

  const unreadCount = notifications.filter(n => !n.read).length

  const getTypeIcon = (type) => {
    switch (type) {
      case 'ORDER_CREATED': return 'NEW'
      case 'ORDER_SHIPPED': return 'SHIP'
      case 'ORDER_IN_TRANSIT': return 'MOVE'
      case 'ORDER_DELIVERED': return 'DONE'
      default: return 'INFO'
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Notifications {unreadCount > 0 && <span className="badge badge-PENDING">{unreadCount} unread</span>}</h1>
        <div style={{ display: 'flex', gap: '0.5rem' }}>
          {unreadCount > 0 && (
            <button className="btn btn-primary btn-sm" onClick={handleMarkAllRead}>Mark All Read</button>
          )}
          <button className="btn btn-outline btn-sm" onClick={loadNotifications}>Refresh</button>
        </div>
      </div>

      {error && <div className="error">{error}</div>}

      {loading ? (
        <div className="loading">Loading notifications...</div>
      ) : notifications.length === 0 ? (
        <div className="empty-state">No notifications yet. Create an order to see notifications!</div>
      ) : (
        notifications.map((n) => (
          <div className={`card ${!n.read ? 'card-unread' : ''}`} key={n.id}>
            <div className="card-row">
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                <span className={`badge badge-${n.type === 'ORDER_CREATED' ? 'CREATED' : n.type === 'ORDER_SHIPPED' ? 'SHIPPED' : n.type === 'ORDER_IN_TRANSIT' ? 'IN_TRANSIT' : 'DELIVERED'}`}>
                  {getTypeIcon(n.type)}
                </span>
                <div>
                  <div className={!n.read ? 'card-title' : ''}>{n.message}</div>
                  <div className="card-meta">Order #{n.orderId} &middot; {n.createdAt ? new Date(n.createdAt).toLocaleString() : '-'}</div>
                </div>
              </div>
              {!n.read && (
                <button className="btn btn-outline btn-sm" onClick={() => handleMarkRead(n.id)}>Mark Read</button>
              )}
            </div>
          </div>
        ))
      )}
    </div>
  )
}

export default NotificationsPage
