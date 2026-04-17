import { useState, useEffect } from 'react'
import { fetchRatings, fetchRatingStats, submitRating } from '../api'

function RatingsPage() {
  const [ratings, setRatings] = useState([])
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [form, setForm] = useState({ orderId: '', stars: 5, comment: '' })
  const [submitting, setSubmitting] = useState(false)

  const loadData = async () => {
    try {
      setLoading(true)
      setError(null)
      const [ratingsData, statsData] = await Promise.all([fetchRatings(), fetchRatingStats()])
      setRatings(ratingsData)
      setStats(statsData)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { loadData() }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      setSubmitting(true)
      setError(null)
      await submitRating({ orderId: parseInt(form.orderId), stars: form.stars, comment: form.comment })
      setForm({ orderId: '', stars: 5, comment: '' })
      setShowModal(false)
      loadData()
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  const renderStars = (count) => {
    return Array.from({ length: 5 }, (_, i) => (
      <span key={i} style={{ color: i < count ? '#f59e0b' : '#d1d5db', fontSize: '1.1rem' }}>*</span>
    )).join('').replace(/./g, (_, i) => i < count ? '\u2605' : '\u2606')
  }

  return (
    <div>
      <div className="page-header">
        <h1>Ratings & Feedback</h1>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Submit Rating</button>
      </div>

      {error && <div className="error">{error}</div>}

      {stats && (
        <div className="card" style={{ marginBottom: '1.5rem' }}>
          <div className="card-title" style={{ marginBottom: '0.75rem' }}>Rating Statistics</div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(120px, 1fr))', gap: '1rem' }}>
            <div className="stat-box">
              <div className="stat-value">{stats.totalRatings}</div>
              <div className="stat-label">Total Ratings</div>
            </div>
            <div className="stat-box">
              <div className="stat-value">{stats.averageStars ? stats.averageStars.toFixed(1) : '0.0'}</div>
              <div className="stat-label">Average Stars</div>
            </div>
            <div className="stat-box">
              <div className="stat-value">{stats.fiveStarCount || 0}</div>
              <div className="stat-label">5-Star</div>
            </div>
            <div className="stat-box">
              <div className="stat-value">{stats.oneStarCount || 0}</div>
              <div className="stat-label">1-Star</div>
            </div>
          </div>
        </div>
      )}

      {loading ? (
        <div className="loading">Loading ratings...</div>
      ) : ratings.length === 0 ? (
        <div className="empty-state">No ratings yet. Submit a rating for a delivered order!</div>
      ) : (
        ratings.map((r) => (
          <div className="card" key={r.id}>
            <div className="card-row">
              <div>
                <span className="card-title">Order #{r.orderId}</span>
                <span className="card-meta"> &middot; {r.createdAt ? new Date(r.createdAt).toLocaleString() : '-'}</span>
              </div>
              <span className="badge badge-DELIVERED">{'★'.repeat(r.stars)}{'☆'.repeat(5 - r.stars)}</span>
            </div>
            {r.comment && <div className="card-meta" style={{ marginTop: '0.4rem', fontStyle: 'italic' }}>"{r.comment}"</div>}
          </div>
        ))
      )}

      {showModal && (
        <div className="modal-backdrop" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2>Submit Rating</h2>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Order ID</label>
                <input type="number" min="1" value={form.orderId} onChange={(e) => setForm({ ...form, orderId: e.target.value })} placeholder="e.g. 1" required />
              </div>
              <div className="form-group">
                <label>Stars (1-5)</label>
                <div style={{ display: 'flex', gap: '0.5rem', marginTop: '0.25rem' }}>
                  {[1, 2, 3, 4, 5].map((s) => (
                    <button key={s} type="button" onClick={() => setForm({ ...form, stars: s })}
                      style={{ fontSize: '1.5rem', background: 'none', border: 'none', cursor: 'pointer', color: s <= form.stars ? '#f59e0b' : '#d1d5db' }}>
                      {s <= form.stars ? '\u2605' : '\u2606'}
                    </button>
                  ))}
                </div>
              </div>
              <div className="form-group">
                <label>Comment (optional)</label>
                <input value={form.comment} onChange={(e) => setForm({ ...form, comment: e.target.value })} placeholder="e.g. Fast delivery!" />
              </div>
              <div className="form-actions">
                <button type="button" className="btn btn-outline" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>{submitting ? 'Submitting...' : 'Submit Rating'}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default RatingsPage
