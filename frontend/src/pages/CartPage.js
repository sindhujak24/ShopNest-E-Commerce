import { Link, useNavigate } from "react-router-dom";
import { useState } from "react";
import { useCart } from "../context/CartContext";
import { getProductImageUrl } from "../utils/productImage";

export default function CartPage() {
  const { cart, updateItem, removeItem } = useCart();
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const handleQuantityChange = async (productId, quantity) => {
    setError("");
    try {
      await updateItem(productId, quantity);
    } catch (err) {
      setError(err.response?.data?.message || "Could not update quantity");
    }
  };

  if (!cart) {
    return (
      <div className="page page-narrow">
        <div className="skeleton" style={{ height: 90, marginBottom: 12 }} />
        <div className="skeleton" style={{ height: 90 }} />
      </div>
    );
  }

  return (
    <div className="page page-narrow">
      <h1>Your Cart</h1>
      {error && <div className="form-error">{error}</div>}

      {cart.items.length === 0 && (
        <div className="empty-state">
          <h3>Your cart is empty</h3>
          <p><Link to="/">Browse the catalog</Link> to find something you like.</p>
        </div>
      )}

      {cart.items.map((item) => (
        <div key={item.id} className="line-item">
          <img
            className="line-item-thumb"
            src={getProductImageUrl({ id: item.productId })}
            alt={item.productName}
          />
          <div className="line-item-body">
            <div className="line-item-name">{item.productName}</div>
            <div className="line-item-meta">Rs. {item.unitPrice} each</div>
          </div>
          <input
            className="field qty-input"
            type="number"
            min="1"
            value={item.quantity}
            onChange={(e) => handleQuantityChange(item.productId, Number(e.target.value))}
          />
          <span className="price-sm" style={{ width: 90, textAlign: "right" }}>Rs. {item.subtotal}</span>
          <button className="btn btn-danger btn-sm" onClick={() => removeItem(item.productId)}>Remove</button>
        </div>
      ))}

      {cart.items.length > 0 && (
        <>
          <div className="summary-total">
            <span>Total</span>
            <span>Rs. {cart.totalAmount}</span>
          </div>
          <button onClick={() => navigate("/checkout")} className="btn btn-primary btn-block" style={{ marginTop: "1.2rem" }}>
            Proceed to Checkout
          </button>
        </>
      )}
    </div>
  );
}
