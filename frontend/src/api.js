const BASE = '/api';

// ==================== ORDER API ====================
export async function fetchOrders() {
  const res = await fetch(`${BASE}/orders`);
  if (!res.ok) throw new Error('Failed to fetch orders');
  return res.json();
}

export async function fetchOrder(id) {
  const res = await fetch(`${BASE}/orders/${id}`);
  if (!res.ok) throw new Error('Failed to fetch order');
  return res.json();
}

export async function createOrder(data) {
  const res = await fetch(`${BASE}/orders`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('Failed to create order');
  return res.json();
}

// ==================== SHIPMENT API ====================
export async function fetchShipments() {
  const res = await fetch(`${BASE}/shipments`);
  if (!res.ok) throw new Error('Failed to fetch shipments');
  return res.json();
}

export async function updateShipmentStatus(id, status) {
  const res = await fetch(`${BASE}/shipments/${id}/status?status=${status}`, {
    method: 'PUT',
  });
  if (!res.ok) throw new Error('Failed to update shipment status');
  return res.json();
}

// ==================== NOTIFICATION API ====================
export async function fetchNotifications() {
  const res = await fetch(`${BASE}/notifications`);
  if (!res.ok) throw new Error('Failed to fetch notifications');
  return res.json();
}

export async function fetchUnreadNotifications() {
  const res = await fetch(`${BASE}/notifications/unread`);
  if (!res.ok) throw new Error('Failed to fetch unread notifications');
  return res.json();
}

export async function markNotificationRead(id) {
  const res = await fetch(`${BASE}/notifications/${id}/read`, { method: 'PUT' });
  if (!res.ok) throw new Error('Failed to mark notification as read');
  return res.json();
}

export async function markAllNotificationsRead() {
  const res = await fetch(`${BASE}/notifications/read-all`, { method: 'PUT' });
  if (!res.ok) throw new Error('Failed to mark all notifications as read');
}

// ==================== RATING API ====================
export async function fetchRatings() {
  const res = await fetch(`${BASE}/ratings`);
  if (!res.ok) throw new Error('Failed to fetch ratings');
  return res.json();
}

export async function fetchRatingStats() {
  const res = await fetch(`${BASE}/ratings/stats`);
  if (!res.ok) throw new Error('Failed to fetch rating stats');
  return res.json();
}

export async function submitRating(data) {
  const res = await fetch(`${BASE}/ratings`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('Failed to submit rating');
  return res.json();
}

// ==================== AI API ====================
export async function fetchDashboardStats() {
  const res = await fetch(`${BASE}/ai/dashboard`);
  if (!res.ok) throw new Error('Failed to fetch dashboard stats');
  return res.json();
}

export async function fetchPredictions() {
  const res = await fetch(`${BASE}/ai/predict`);
  if (!res.ok) throw new Error('Failed to fetch predictions');
  return res.json();
}

export async function fetchPrediction(orderId) {
  const res = await fetch(`${BASE}/ai/predict/${orderId}`);
  if (!res.ok) throw new Error('Failed to fetch prediction');
  return res.json();
}

export async function fetchAnomalies() {
  const res = await fetch(`${BASE}/ai/anomalies`);
  if (!res.ok) throw new Error('Failed to fetch anomalies');
  return res.json();
}

export async function sendChatMessage(question) {
  const res = await fetch(`${BASE}/ai/chat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ question }),
  });
  if (!res.ok) throw new Error('Failed to send chat message');
  return res.json();
}
