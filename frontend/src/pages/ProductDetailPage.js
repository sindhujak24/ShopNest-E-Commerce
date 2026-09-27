import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { getProductById } from "../services/productService";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";
import { getProductImageUrl } from "../utils/productImage";

export default function ProductDetailPage() {
  const { id } = useParams();
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [adding, setAdding] = useState(false);
  const { user } = useAuth();
  const { addItem } = useCart();
  const navigate = useNavigate();

  useEffect(() => {
    setProduct(null);
    getProductById(id).then(setProduct).catch(() => {});
  }, [id]);

  const handleAddToCart = async () => {
    if (!user) {
      navigate("/login");
      return;
    }
    setError("");
    setMessage("");
    setAdding(true);
    try {
      await addItem(product.id, quantity);
      setMessage("Added to cart.");
    } catch (err) {
      setError(err.response?.data?.message || "Could not add to cart");
    } finally {
      setAdding(false);
    }
  };

  if (!product) {
    return (
      <div className="page">
        <div className="product-detail">
          <div className="skeleton" style={{ aspectRatio: "1 / 1", borderRadius: "16px" }} />
          <div>
            <div className="skeleton" style={{ height: 32, width: "60%", marginBottom: 12 }} />
            <div className="skeleton" style={{ height: 16, width: "90%", marginBottom: 8 }} />
            <div className="skeleton" style={{ height: 16, width: "80%" }} />
          </div>
        </div>
      </div>
    );
  }

  const inStock = product.stockQuantity > 0;

  return (
    <div className="page">
      <div className="product-detail">
        <img className="product-detail-image" src={getProductImageUrl(product, 700)} alt={product.name} />
        <div>
          <span className="product-card-category">{product.categoryName}</span>
          <h1>{product.name}</h1>
          <p>{product.description}</p>
          <p className="price">Rs. {product.price}</p>

          {inStock ? (
            <span className="badge badge-instock" style={{ marginBottom: "1.2rem", display: "inline-flex" }}>
              {product.stockQuantity} in stock
            </span>
          ) : (
            <span className="badge badge-outofstock" style={{ marginBottom: "1.2rem", display: "inline-flex" }}>
              Out of stock
            </span>
          )}

          {error && <div className="form-error">{error}</div>}
          {message && <div className="form-success">{message}</div>}

          <div style={{ display: "flex", gap: "0.6rem", alignItems: "center", marginTop: "0.5rem" }}>
            <input
              className="field qty-input"
              type="number"
              min="1"
              max={product.stockQuantity}
              value={quantity}
              onChange={(e) => setQuantity(Number(e.target.value))}
              disabled={!inStock}
            />
            <button onClick={handleAddToCart} disabled={!inStock || adding} className="btn btn-primary">
              {adding ? <span className="spinner" /> : "Add to Cart"}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
