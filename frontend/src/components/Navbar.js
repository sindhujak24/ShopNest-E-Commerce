import { Link, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";

export default function Navbar() {
  const { user, logout, isAdmin } = useAuth();
  const { itemCount } = useCart();
  const { pathname } = useLocation();
  const navigate = useNavigate();
  const inAdmin = pathname === "/admin" && isAdmin;
  return (
    <header className="masthead">
      <a className="skip-link" href="#main-content">Skip to content</a>
      <Link className={inAdmin ? "admin-brand" : "wordmark"} to="/" aria-label="Shopnest home">
        {!inAdmin && <span className="brand-stamp" aria-hidden="true">S</span>}
        Shopnest{inAdmin && " / Admin"}
      </Link>
      <nav aria-label="Main navigation">
        <Link to="/shop">Shop</Link>
        {!inAdmin && <Link to="/collections">Collections</Link>}
        {!inAdmin && <Link to="/about">About</Link>}
        {user && <Link to="/orders">Orders</Link>}
        {user && <Link to="/cart">Cart{itemCount > 0 && " (" + itemCount + ")"}</Link>}
        {isAdmin && !inAdmin && <Link to="/admin">Admin</Link>}
        {user ? <button onClick={() => { logout(); navigate("/login"); }}>Sign out</button> : <Link to="/login">Sign in</Link>}
      </nav>
    </header>
  );
}
