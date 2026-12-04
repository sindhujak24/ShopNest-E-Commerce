import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { getCategories } from "../services/categoryService";
import ProductCard from "../components/ProductCard";
import useProductPage from "../hooks/useProductPage";

export default function ProductsPage() {
  const [params, setParams] = useSearchParams();
  const keyword = params.get("q") || "";
  const categoryId = params.get("category") || "";
  const rawPage = Number(params.get("page") || 0);
  const page = Number.isSafeInteger(rawPage) && rawPage >= 0 ? rawPage : 0;
  const [categories, setCategories] = useState([]);
  const [revision, setRevision] = useState(0);
  const { data, error, loading } = useProductPage(keyword, categoryId, page, revision);

  function change(key, value) {
    const next = new URLSearchParams(params);
    if (key !== "page") next.delete("page");
    if (value) next.set(key, value); else next.delete(key);
    setParams(next, { replace: key === "q" });
  }
  useEffect(() => {
    let current = true;
    getCategories().then(rows => { if (current) setCategories(rows); }).catch(() => {});
    return () => { current = false; };
  }, [revision]);

  return <section className="page"><h1>Shop</h1>
    <div className="toolbar">
      <input className="field" type="search" aria-label="Search products" placeholder="Search products" value={keyword}
        onChange={e => change("q", e.target.value)} />
      <select className="field" aria-label="Department" value={categoryId} onChange={e => change("category", e.target.value)}>
        <option value="">All departments</option>{categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
      </select>
    </div>
    {loading && <p role="status">Loading products…</p>}
    {error && <p role="alert">Couldn’t load the catalog. <button onClick={() => setRevision(revision + 1)}>Try again</button></p>}
    {data && (data.content.length ? <div className="product-grid">{data.content.map(p => <ProductCard key={p.id} product={p} />)}</div>
      : <p>No products match this selection.</p>)}
    {data && (data.totalPages > 1 || page > 0) && <div className="pagination">
      <button className="btn btn-secondary" disabled={!page} onClick={() => change("page", page - 1)}>Previous</button>
      <span>Page {page + 1}</span>
      <button className="btn btn-secondary" disabled={page + 1 >= data.totalPages} onClick={() => change("page", page + 1)}>Next</button>
    </div>}
  </section>;
}
