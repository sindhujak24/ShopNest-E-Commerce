import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { getAddresses, addAddress } from "../services/addressService";
import { checkout } from "../services/orderService";
import { useCart } from "../context/CartContext";

export default function CheckoutPage() {
  const { cart, clearAfterCheckout } = useCart();
  const [addresses, setAddresses] = useState([]);
  const [selectedAddressId, setSelectedAddressId] = useState("");
  const [showAddressForm, setShowAddressForm] = useState(false);
  const [newAddress, setNewAddress] = useState({ line1: "", city: "", pincode: "" });
  const [error, setError] = useState("");
  const [placing, setPlacing] = useState(false);
  const navigate = useNavigate();

  const loadAddresses = () => getAddresses().then(setAddresses).catch(() => {});

  useEffect(() => { loadAddresses(); }, []);

  const handleAddAddress = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const created = await addAddress(newAddress);
      setAddresses([...addresses, created]);
      setSelectedAddressId(created.id);
      setNewAddress({ line1: "", city: "", pincode: "" });
      setShowAddressForm(false);
    } catch (err) {
      setError(err.response?.data?.message || "Could not save address");
    }
  };

  const handlePlaceOrder = async () => {
    if (!selectedAddressId) {
      setError("Select or add a shipping address first");
      return;
    }
    setError("");
    setPlacing(true);
    try {
      const order = await checkout(selectedAddressId);
      clearAfterCheckout();
      navigate(`/orders/${order.id}`);
    } catch (err) {
      setError(err.response?.data?.message || "Checkout failed");
      setPlacing(false);
    }
  };

  if (!cart) return <div className="page page-narrow"><div className="skeleton" style={{ height: 200 }} /></div>;

  return (
    <div className="page page-narrow">
      <h1>Checkout</h1>
      {error && <div className="form-error">{error}</div>}

      <div className="form-card" style={{ marginBottom: "1.5rem" }}>
        <h3>Order summary</h3>
        {cart.items.map((item) => (
          <div key={item.id} className="summary-row">
            <span>{item.productName} × {item.quantity}</span>
            <span>Rs. {item.subtotal}</span>
          </div>
        ))}
        <div className="summary-total"><span>Total</span><span>Rs. {cart.totalAmount}</span></div>
      </div>

      <h3>Shipping address</h3>
      {addresses.map((a) => (
        <label
          key={a.id}
          className={`address-option ${String(selectedAddressId) === String(a.id) ? "selected" : ""}`}
        >
          <input
            type="radio"
            name="address"
            checked={String(selectedAddressId) === String(a.id)}
            onChange={() => setSelectedAddressId(a.id)}
          />
          <span>{a.line1}, {a.city} - {a.pincode}</span>
        </label>
      ))}

      {!showAddressForm ? (
        <button className="btn btn-secondary btn-sm" onClick={() => setShowAddressForm(true)}>
          + Add a new address
        </button>
      ) : (
        <form onSubmit={handleAddAddress} className="form-card" style={{ marginTop: "0.75rem" }}>
          <div className="field-group">
            <input className="field" placeholder="Address line" value={newAddress.line1}
                   onChange={(e) => setNewAddress({ ...newAddress, line1: e.target.value })} required />
          </div>
          <div className="field-group">
            <input className="field" placeholder="City" value={newAddress.city}
                   onChange={(e) => setNewAddress({ ...newAddress, city: e.target.value })} required />
          </div>
          <div className="field-group">
            <input className="field" placeholder="Pincode" value={newAddress.pincode}
                   onChange={(e) => setNewAddress({ ...newAddress, pincode: e.target.value })} required />
          </div>
          <button type="submit" className="btn btn-primary btn-sm">Save address</button>
        </form>
      )}

      <button onClick={handlePlaceOrder} disabled={placing} className="btn btn-primary btn-block" style={{ marginTop: "1.5rem" }}>
        {placing ? <span className="spinner" /> : "Place Order"}
      </button>
    </div>
  );
}
