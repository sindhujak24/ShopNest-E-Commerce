import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getCategories } from "../services/categoryService";
import { getProducts } from "../services/productService";
import { readingDeskProducts } from "../utils/productImage";
import ProductCard from "../components/ProductCard";

const departmentOrder = { Electronics: 0, Books: 1, Clothing: 2 };

function Departments() {
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState(false);
  useEffect(() => {
    let current = true;
    getCategories().then(rows => {
      const ordered = [...rows].sort((a, b) =>
        (departmentOrder[a.name] ?? 3) - (departmentOrder[b.name] ?? 3) || a.name.localeCompare(b.name));
      if (current) setCategories(ordered);
    })
      .catch(() => { if (current) setError(true); });
    return () => { current = false; };
  }, []);
  return <nav className="departments" aria-label="Shop by department">
    {categories.map(c => <Link key={c.id} to={"/shop?category=" + c.id}>{c.name}</Link>)}
    {!categories.length && <Link to="/shop">{error ? "Browse the shop" : "Shop all products"}</Link>}
  </nav>;
}

export default function HomePage() {
  return <div className="home">
    <section className="home-intro" aria-labelledby="reading-title">
      <h1 id="reading-title">The reading desk</h1>
      <Link className="edit-button" to="/collections/reading-desk">Shop the edit</Link>
    </section>
    <img className="hero-photo" src={process.env.PUBLIC_URL + "/images/reading-desk.webp"}
      width="1672" height="941" fetchpriority="high"
      alt="Brown headphones, a linen-bound book, and folded denim on a sunlit oak desk" />
    <Departments />
  </div>;
}

export function CollectionsPage() {
  return <section className="page collections">
    <h1>Collections</h1>
    <Link className="collection-feature" to="/collections/reading-desk">
      <img src={process.env.PUBLIC_URL + "/images/reading-desk.webp"} alt="" />
      <span>The reading desk <span aria-hidden="true">↗</span></span>
    </Link>
    <Departments />
  </section>;
}

export function ReadingDeskPage() {
  const [products, setProducts] = useState(null);
  const [error, setError] = useState(false);
  const [retry, setRetry] = useState(0);
  useEffect(() => {
    let current = true;
    setError(false);
    setProducts(null);
    Promise.all(readingDeskProducts.map(keyword => getProducts({ keyword, size: 100 })
      .then(page => page.content.find(p => p.name.toLowerCase() === keyword.toLowerCase()))))
      .then(rows => { if (current) setProducts(rows.filter(Boolean)); })
      .catch(() => { if (current) setError(true); });
    return () => { current = false; };
  }, [retry]);
  return <section className="page">
    <Link className="backlink" to="/collections">← Collections</Link>
    <h1>The reading desk</h1>
    {error ? <p role="alert">Couldn’t load this collection. <button onClick={() => setRetry(retry + 1)}>Try again</button></p>
      : !products ? <p role="status">Loading products…</p>
      : products.length ? <div className="product-grid">{products.map(p => <ProductCard key={p.id} product={p} />)}</div>
      : <p>This edit is currently empty. <Link to="/shop">Browse all products</Link></p>}
  </section>;
}

export function AboutPage() {
  return <section className="page about"><h1>About Shopnest</h1>
    <p>Shopnest brings books, electronics, and clothing into one shop. Explore a collection or browse the full catalog by department.</p>
    <Link className="edit-button" to="/shop">Explore the shop</Link>
  </section>;
}
