import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";

export default function Navbar() {
  const { user, logout, isAdmin } = useAuth();
  const { itemCount, bump } = useCart();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-brand">ShopNest</Link>
      <div className="navbar-links">
        <Link to="/" className="navbar-link">Products</Link>
        {user && <Link to="/orders" className="navbar-link">My Orders</Link>}
        {user && (
          <Link to="/cart" className="navbar-link navbar-cart">
            Cart
            {itemCount > 0 && (
              <span className={`cart-badge ${bump ? "bump" : ""}`}>{itemCount}</span>
            )}
          </Link>
        )}
        {isAdmin && <Link to="/admin" className="navbar-link">Admin</Link>}
        {user ? (
          <>
            <span className="navbar-user">{user.fullName}</span>
            <button onClick={handleLogout} className="btn btn-secondary btn-sm">Logout</button>
          </>
        ) : (
          <>
            <Link to="/login" className="navbar-link">Login</Link>
            <Link to="/register" className="btn btn-primary btn-sm">Register</Link>
          </>
        )}
      </div>
    </nav>
  );
}
