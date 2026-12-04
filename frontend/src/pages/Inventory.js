import { useEffect, useState } from "react";
import { getCategories } from "../services/categoryService";
import { createProduct, deleteProduct } from "../services/productService";
import { getProductImageUrl } from "../utils/productImage";
import useProductPage from "../hooks/useProductPage";

function AddProductForm({ onCreated }) {
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  useEffect(() => {
    let current = true;
    getCategories().then(rows => { if (current) setCategories(rows); })
      .catch(() => { if (current) setError("Couldn’t load categories. Close and reopen the form to retry."); });
    return () => { current = false; };
  }, []);
  async function submit(event) {
    event.preventDefault();
    const values = Object.fromEntries(new FormData(event.currentTarget));
    setSaving(true);
    setError("");
    try {
      await createProduct({ ...values, categoryId: Number(values.categoryId), price: Number(values.price),
        stockQuantity: Number(values.stockQuantity) });
      onCreated();
    } catch {
      setSaving(false);
      setError("Couldn’t add the product. Check the fields and try again.");
    }
  }
  return <form className="admin-form" onSubmit={submit}>
    <label>Name<input className="field" name="name" required /></label>
    <label>Description<input className="field" name="description" /></label>
    <label>Price (₹)<input className="field" name="price" type="number" min="0.01" step="0.01" required /></label>
    <label>Stock<input className="field" name="stockQuantity" type="number" min="0" step="1" required /></label>
    <label>Category<select className="field" name="categoryId" required defaultValue="">
      <option value="" disabled>Select category</option>
      {categories.map(c => <option value={c.id} key={c.id}>{c.name}</option>)}
    </select></label>
    <button className="btn btn-primary" disabled={saving}>{saving ? "Saving…" : "Save product"}</button>
    {error && <p role="alert">{error}</p>}
  </form>;
}

export default function Inventory() {
  const [keyword, setKeyword] = useState("");
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [adding, setAdding] = useState(false);
  const [failure, setFailure] = useState("");
  const [removing, setRemoving] = useState(null);
  const { data, loading, error } = useProductPage(keyword, "", page, revision);

  async function remove(product) {
    if (!window.confirm("Remove " + product.name + " from the catalog?")) return;
    setRemoving(product.id);
    setFailure("");
    try {
      await deleteProduct(product.id);
      if (data.content.length === 1 && page) setPage(page - 1);
      setRevision(r => r + 1);
    } catch { setFailure("Couldn’t remove the product. Try again."); }
    finally { setRemoving(null); }
  }

  return <section aria-label="Inventory">
    <label className="inventory-search">
      <span aria-hidden="true" className="search-symbol" />
      <input type="search" aria-label="Search inventory" placeholder="Search inventory" value={keyword}
        onChange={e => { setKeyword(e.target.value); setPage(0); }} />
    </label>
    {loading && <p role="status">Loading inventory…</p>}
    {error && <p role="alert">Couldn’t load inventory. <button onClick={() => setRevision(r => r + 1)}>Try again</button></p>}
    {failure && <p role="alert">{failure}</p>}
    {data && <table className="inventory-table"><thead><tr><th scope="col">Product</th><th scope="col">Stock</th></tr></thead>
      <tbody>{data.content.map(p => <tr key={p.id}><td>
        <div className="inventory-product"><img src={getProductImageUrl(p)} alt="" width="100" height="100" />
          <details><summary>{p.name}</summary><div className="inventory-actions">
            <span>{p.categoryName} · ₹{p.price}</span>
            <button disabled={removing === p.id} onClick={() => remove(p)}>Remove product</button>
          </div></details>
        </div></td><td className={p.stockQuantity <= 5 ? "scarce" : ""}>{p.stockQuantity}
          {p.stockQuantity <= 5 && <small>{p.stockQuantity === 0 ? "Out of stock" : "Low stock"}</small>}
        </td></tr>)}</tbody></table>}
    {data && !data.content.length && <p className="empty-state">No products found.</p>}
    {data?.totalPages > 1 && <div className="pagination">
      <button className="btn btn-secondary" disabled={!page} onClick={() => setPage(page - 1)}>Previous</button>
      <span>{page + 1} / {data.totalPages}</span>
      <button className="btn btn-secondary" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
    </div>}
    <button className="btn btn-secondary inventory-add" onClick={() => setAdding(!adding)} aria-expanded={adding}>
      {adding ? "Close form" : "Add product"}
    </button>
    {adding && <AddProductForm onCreated={() => { setAdding(false); setKeyword(""); setPage(0); setRevision(r => r + 1); }} />}
  </section>;
}
