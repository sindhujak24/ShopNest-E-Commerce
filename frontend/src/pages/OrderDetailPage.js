import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { getOrderById } from "../services/orderService";

const STATUS_STEPS = ["PENDING", "CONFIRMED", "SHIPPED", "DELIVERED"];

export default function OrderDetailPage() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);

  useEffect(() => {
    setOrder(null);
    getOrderById(id).then(setOrder).catch(() => {});
  }, [id]);

  if (!order) return <div className="page page-narrow"><div className="skeleton" style={{ height: 260 }} /></div>;

  const currentStepIndex = STATUS_STEPS.indexOf(order.status);

  return (
    <div className="page page-narrow">
      <h1>Order #{order.id}</h1>
      <p className="hint">Placed {new Date(order.placedAt).toLocaleString()}</p>
      <p>Shipping to {order.shippingAddress}</p>

      {order.status === "CANCELLED" ? (
        <span className="badge badge-status-cancelled">Cancelled</span>
      ) : (
        <div className="status-track">
          {STATUS_STEPS.map((step, i) => (
            <span key={step} className={`status-step ${i <= currentStepIndex ? "active" : ""}`}>{step}</span>
          ))}
        </div>
      )}

      <div className="form-card" style={{ marginTop: "1rem" }}>
        <h3>Items</h3>
        {order.items.map((item, idx) => (
          <div key={idx} className="summary-row">
            <span>{item.productName} × {item.quantity}</span>
            <span>Rs. {item.subtotal}</span>
          </div>
        ))}
        <div className="summary-total"><span>Total</span><span>Rs. {order.totalAmount}</span></div>
      </div>
    </div>
  );
}
