import { Link } from "react-router-dom";
import { getProductImageUrl } from "../utils/productImage";

export default function ProductCard({ product }) {
  const inStock = product.stockQuantity > 0;
  const lowStock = inStock && product.stockQuantity <= 5;

  return (
    <Link to={`/products/${product.id}`} className="product-card">
      <div className="product-card-image-wrap">
        <img
          className="product-card-image"
          src={getProductImageUrl(product)}
          alt={product.name}
          loading="lazy"
        />
      </div>
      <div className="product-card-body">
        <span className="product-card-category">{product.categoryName}</span>
        <h3 className="product-card-name">{product.name}</h3>
        <div className="product-card-footer">
          <span className="price-sm">Rs. {product.price}</span>
          {!inStock && <span className="badge badge-outofstock">Out of stock</span>}
          {inStock && lowStock && <span className="badge badge-low">Only {product.stockQuantity} left</span>}
          {inStock && !lowStock && <span className="badge badge-instock">In stock</span>}
        </div>
      </div>
    </Link>
  );
}
