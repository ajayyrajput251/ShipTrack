import { Routes, Route, NavLink } from 'react-router-dom'
import OrdersPage from './pages/OrdersPage'
import OrderDetailPage from './pages/OrderDetailPage'
import ShipmentsPage from './pages/ShipmentsPage'
import NotificationsPage from './pages/NotificationsPage'
import RatingsPage from './pages/RatingsPage'
import AIDashboardPage from './pages/AIDashboardPage'
import './App.css'

function App() {
  return (
    <div className="app">
      <nav className="navbar">
        <div className="nav-brand">ShipTrack</div>
        <div className="nav-links">
          <NavLink to="/" end>Orders</NavLink>
          <NavLink to="/shipments">Shipments</NavLink>
          <NavLink to="/notifications">Notifications</NavLink>
          <NavLink to="/ratings">Ratings</NavLink>
          <NavLink to="/ai">AI Dashboard</NavLink>
        </div>
      </nav>
      <main className="main-content">
        <Routes>
          <Route path="/" element={<OrdersPage />} />
          <Route path="/orders/:id" element={<OrderDetailPage />} />
          <Route path="/shipments" element={<ShipmentsPage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route path="/ratings" element={<RatingsPage />} />
          <Route path="/ai" element={<AIDashboardPage />} />
        </Routes>
      </main>
    </div>
  )
}

export default App
