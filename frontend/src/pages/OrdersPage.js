import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getMyOrders } from "../services/orderService";

export default function OrdersPage() {
  const [orders, setOrders] = useState(null);

  useEffect(() => {
    getMyOrders().then(setOrders).catch(() => {});
  }, []);

  return (
    <div className="page page-narrow">
      <h1>My Orders</h1>

      {!orders && (
        <>
          <div className="skeleton" style={{ height: 72, marginBottom: 12 }} />
          <div className="skeleton" style={{ height: 72 }} />
        </>
      )}

      {orders && orders.length === 0 && (
        <div className="empty-state">
          <h3>No orders yet</h3>
          <p><Link to="/shop">Browse the catalog</Link> to place your first order.</p>
        </div>
      )}

      {orders && orders.map((order) => (
        <Link key={order.id} to={`/orders/${order.id}`} className="order-card">
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <strong>Order #{order.id}</strong>
            <span className={`badge badge-status-${order.status.toLowerCase()}`}>{order.status}</span>
          </div>
          <p style={{ margin: "0.4rem 0 0" }}>
            Rs. {order.totalAmount} · {new Date(order.placedAt).toLocaleDateString()}
          </p>
        </Link>
      ))}
    </div>
  );
}
