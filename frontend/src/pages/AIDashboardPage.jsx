import { useState, useEffect } from 'react'
import { fetchDashboardStats, fetchPredictions, fetchAnomalies, sendChatMessage } from '../api'

function AIDashboardPage() {
  const [stats, setStats] = useState(null)
  const [predictions, setPredictions] = useState([])
  const [anomalies, setAnomalies] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [activeTab, setActiveTab] = useState('dashboard')
  const [chatMessages, setChatMessages] = useState([])
  const [chatInput, setChatInput] = useState('')
  const [chatLoading, setChatLoading] = useState(false)

  useEffect(() => {
    const loadData = async () => {
      try {
        setLoading(true)
        setError(null)
        const [statsData, predictionsData, anomaliesData] = await Promise.all([
          fetchDashboardStats(),
          fetchPredictions(),
          fetchAnomalies()
        ])
        setStats(statsData)
        setPredictions(predictionsData)
        setAnomalies(anomaliesData)
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }
    loadData()
  }, [])

  const handleChat = async (e) => {
    e.preventDefault()
    if (!chatInput.trim()) return
    const question = chatInput.trim()
    setChatMessages(prev => [...prev, { role: 'user', text: question }])
    setChatInput('')
    setChatLoading(true)
    try {
      const res = await sendChatMessage(question)
      setChatMessages(prev => [...prev, { role: 'ai', text: res.answer, orderId: res.relatedOrderId }])
    } catch (err) {
      setChatMessages(prev => [...prev, { role: 'ai', text: 'Sorry, something went wrong. Please try again.' }])
    } finally {
      setChatLoading(false)
    }
  }

  if (loading) return <div className="loading">Loading AI Dashboard...</div>
  if (error) return <div className="error">{error}</div>

  return (
    <div>
      <div className="page-header">
        <h1>AI Dashboard</h1>
      </div>

      <div className="tab-bar">
        {['dashboard', 'predictions', 'anomalies', 'chat'].map(tab => (
          <button key={tab} className={`tab-btn ${activeTab === tab ? 'tab-active' : ''}`}
            onClick={() => setActiveTab(tab)}>
            {tab === 'dashboard' ? 'Overview' : tab === 'predictions' ? 'Delivery Predictions' : tab === 'anomalies' ? 'Anomaly Detection' : 'AI Chat'}
          </button>
        ))}
      </div>

      {activeTab === 'dashboard' && stats && (
        <div>
          <div className="stats-grid">
            <div className="stat-card stat-card-blue">
              <div className="stat-value">{stats.totalOrders}</div>
              <div className="stat-label">Total Orders</div>
            </div>
            <div className="stat-card stat-card-purple">
              <div className="stat-value">{stats.totalShipments}</div>
              <div className="stat-label">Total Shipments</div>
            </div>
            <div className="stat-card stat-card-yellow">
              <div className="stat-value">{stats.pendingCount}</div>
              <div className="stat-label">Pending</div>
            </div>
            <div className="stat-card stat-card-green">
              <div className="stat-value">{stats.deliveredCount}</div>
              <div className="stat-label">Delivered</div>
            </div>
          </div>
          <div className="card" style={{ marginTop: '1rem' }}>
            <div className="card-title">Delivery Performance</div>
            <div className="card-meta" style={{ marginTop: '0.5rem' }}>{stats.averageDeliveryMessage}</div>
            <div style={{ display: 'flex', gap: '1.5rem', marginTop: '1rem', flexWrap: 'wrap' }}>
              <div><span className="badge badge-SHIPPED">{stats.shippedCount} Shipped</span></div>
              <div><span className="badge badge-IN_TRANSIT">{stats.inTransitCount} In Transit</span></div>
              <div><span className="badge badge-DELIVERED">{stats.deliveredCount} Delivered</span></div>
            </div>
          </div>
        </div>
      )}

      {activeTab === 'predictions' && (
        <div>
          {predictions.length === 0 ? (
            <div className="empty-state">No active orders to predict. All orders are delivered!</div>
          ) : (
            predictions.map((p, i) => (
              <div className="card" key={i}>
                <div className="card-row">
                  <div>
                    <span className="card-title">Order #{p.orderId} - {p.itemName}</span>
                    <div className="card-meta" style={{ marginTop: '0.2rem' }}>{p.shippingAddress}</div>
                  </div>
                  <span className={`badge ${p.confidence === 'HIGH' ? 'badge-DELIVERED' : p.confidence === 'MEDIUM' ? 'badge-PENDING' : 'badge-CREATED'}`}>
                    {p.confidence}
                  </span>
                </div>
                <div style={{ marginTop: '0.5rem', fontWeight: 500 }}>
                  Estimated: {p.estimatedDays} days
                </div>
                <div className="card-meta">{p.message}</div>
              </div>
            ))
          )}
        </div>
      )}

      {activeTab === 'anomalies' && (
        <div>
          {anomalies.length === 0 ? (
            <div className="empty-state" style={{ color: '#15803d' }}>No anomalies detected! All shipments are progressing normally.</div>
          ) : (
            anomalies.map((a, i) => (
              <div className={`card ${a.severity === 'HIGH' ? 'card-danger' : a.severity === 'MEDIUM' ? 'card-warning' : ''}`} key={i}>
                <div className="card-row">
                  <div>
                    <span className="card-title">Order #{a.orderId} &middot; Shipment #{a.shipmentId}</span>
                    <div className="card-meta" style={{ marginTop: '0.2rem' }}>Stuck in {a.status} for {a.stuckDays} days</div>
                  </div>
                  <span className={`badge ${a.severity === 'HIGH' ? 'badge-danger' : a.severity === 'MEDIUM' ? 'badge-PENDING' : 'badge-CREATED'}`}>
                    {a.severity}
                  </span>
                </div>
                <div className="card-meta" style={{ marginTop: '0.4rem' }}>{a.message}</div>
              </div>
            ))
          )}
        </div>
      )}

      {activeTab === 'chat' && (
        <div>
          <div className="chat-container">
            {chatMessages.length === 0 && (
              <div className="empty-state" style={{ padding: '2rem' }}>
                Ask me anything about your orders!<br />
                Try: "Where is order 1?", "How many orders?", "Show status summary"
              </div>
            )}
            {chatMessages.map((msg, i) => (
              <div key={i} className={`chat-msg ${msg.role === 'user' ? 'chat-user' : 'chat-ai'}`}>
                <div className="chat-label">{msg.role === 'user' ? 'You' : 'AI Assistant'}</div>
                <div className="chat-text">{msg.text}</div>
                {msg.orderId && <div className="card-meta">Related to Order #{msg.orderId}</div>}
              </div>
            ))}
            {chatLoading && <div className="chat-msg chat-ai"><div className="chat-text">Thinking...</div></div>}
          </div>
          <form onSubmit={handleChat} className="chat-input-bar">
            <input value={chatInput} onChange={(e) => setChatInput(e.target.value)}
              placeholder="Ask about orders, deliveries, status..." className="chat-input" />
            <button type="submit" className="btn btn-primary" disabled={chatLoading}>Send</button>
          </form>
        </div>
      )}
    </div>
  )
}

export default AIDashboardPage
